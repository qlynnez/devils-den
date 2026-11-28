# A lista da B4: as máscaras do mar, das lagoas e dos rios, e a reserva dos lagos

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente B4 da rota nova (o invólucro `pedidos/B4.md`; o pedido na seção "B4" do `plano.md`, 3.2): a medida do mundo de hoje, as três contas puras (o mar, as lagoas, o corredor dos rios), a ligação no jogo, as contas refeitas no teste, o teste dos povoados no mar, a reserva dos lagos, o `/dd aguas`, as rodadas ANTES e DEPOIS, as provas, os docs e as fotos do mapa para a P21

> O que está aqui é **PROPOSTA do agente** (os nomes, os números das lagoas e dos rios, os lugares das fotos), salvo o pedido do dono
> ("onde havia oceano fica o fundo do oceano", `docs/design/01-capitulo-1-ambientacao.md:838-840`) e o que o plano manda. As famílias
> travadas: **T-lagos**, **Rc-agua** e **Dev-agua** (`familia.sh toma B4 T-lagos Rc-agua Dev-agua`, 28/11/2026 00:28). Nenhuma água
> gerada: a B4 só prepara as máscaras; ninguém de hoje as lê, e o mundo fica igual.

**⚑ Uma escolha técnica, PROPOSTA (vai ao integrador):** as três contas puras ficam na **Terra** (o pacote novo
`com.devilsden.terra.agua`), e não nas Ruínas como diz o plano (3.2, "As três contas puras nas Ruínas"). O porquê: a 10.1 faz o relevo
das águas por "a classe de densidade da lagoa" na Terra, "pela geometria da B4" (plano 3.5), e a Terra não pode ler as Ruínas (a regra 14
da 3.0; o javadoc do `TerrenoReservado`). É o molde do vulcão: o `Vulcoes` mora na Terra e as Ruínas o leem. Nas Ruínas ficam os testes que
precisam dos povoados (o mar refeito e a contagem). Se o integrador preferir as Ruínas, a troca é mecânica (o pacote e os imports).

## 1. A medida do mundo de hoje (o ANTES, sem mexer nos mods)

| id | o que | onde | a prova |
|---|---|---|---|
| B4.1 | o roteiro do ANTES no mundo novo `teste_rn_b4` (a semente 20261003), rodado no commit desta lista (o código do main `c9b05fd5`): o `/dd biomas 16384 64 b4_clima` (o CSV x, z, t, h, c, e, w de 32 × 32 km), o `/dd biomas 2048 4 b4_vales` (4 × 4 km a cada 4 blocos), o `/dd povoados 16384 64 b4_povoados` e o `/dd mapa 384` em 3 áreas com lagos (a mais perto do Ermo de Pedra, da Floresta Morta e o vulcão) | `mods/dev/roteiros/rota-b4-antes.txt` (novo) | os arquivos em `run/saida/` guardados fora do run antes do DEPOIS; "[roteiro] criando o mundo" no log |
| B4.2 | as medidas: a fração da área em cada faixa de continentalidade (abaixo de −0,455, −0,30, −0,19, −0,11 e −0,046), o gradiente da costa (a largura em blocos das faixas da costa, da plataforma e do talude), a largura dos vales (\|estranheza\| ≤ 0,05 e os picos e vales ≤ −0,75) e, no DEPOIS (B4.13), a fundura dos vales e o degrau da costa no relevo de hoje | o CSV do B4.1, o teste do B4.10 e o `/dd aguas perfis` | as tabelas no doc 06, com a fonte e a data |

## 2. As contas puras (a Terra, o pacote novo `com.devilsden.terra.agua`)

| id | o que muda | onde | a prova |
|---|---|---|---|
| B4.3 | o `Mar.noMar(x, z)`: a continentalidade do jogo, lida no canto do quarto (x & ~3, como o relevo e o bioma a leem), abaixo do limite; o `LIMITE` = −0,19 (o padrão da P21: a costa do jogo fica em terra) e os limites das fotos (−0,11, −0,19, −0,30) | `mods/terra/src/main/java/com/devilsden/terra/agua/Mar.java` (novo) | o `AguasTest` (o limite travado; o canto do quarto); a mesma conta no jogo e no teste (B4.9) |
| B4.4 | as lagoas secas por geometria, no molde do `Vulcoes`: células de 3.072, lagoa em 40% delas (~1 a cada 24 km² ANTES do mar e do vulcão; medido na semente, ~75 com o mar de −0,19 e ~49 com o de −0,30), o raio de 60 a 260 com a borda ondulada, o miolo (o fundo chato, PROPOSTA: até 60% do raio) e a fundura de 6 a 15 (para a 10.1); nunca numa região vulcânica nem no mar (o centro e a borda conferidos); o sal da faixa `0xA1FA_84NN` | `.../terra/agua/Lagoas.java` (novo) | o `AguasTest` (a frequência, o raio, a célula, o vulcão, o mar sintético, o miolo dentro da bacia, o determinismo); a contagem na semente (B4.10) |
| B4.5 | o corredor dos rios: os picos e vales do jogo (o `ridges_folded`: 1 − \|3\|w\| − 2\|) vezes a máscara do ruído novo `devilsden_terra:rios`; as faixas da 10.1 (a várzea até −0,75, a margem até −0,85, o canal abaixo de −0,93); zero no mar e nas regiões vulcânicas | `.../terra/agua/Rios.java` (novo) | o `AguasTest` (o PV contra a fórmula do JSON do jogo; o zero no mar e no vulcão; a força da máscara); a densidade de rio medida na semente (B4.10) |
| B4.6 | a ligação no jogo, uma por mundo: o amostrador do clima do `RandomState` (o mesmo que o `Rodovias` já tem, `Rodovias.java:243-247`), o ruído dos rios e o sal dos vulcões | `.../terra/agua/AguasDoMundo.java` (novo) | o `/dd aguas` lê só por ela (B4.12); o mapa do jogo bate com o do teste |

## 3. O lab e os JSON (T-lagos)

| id | o que muda | onde | a prova |
|---|---|---|---|
| B4.7 | o arquivo dos parâmetros dos ruídos do jogo para os testes (o molde do `salDoJogo`): a continentalidade, a estranheza e o deslocamento (o `minecraft:offset` do `shift_x`/`shift_z`), lidos do jar, com a estrutura das funções conferida (o gerador para se o jogo mudar) | `lab/gera_terra.py` (função nova `ruidos_do_jogo`) → `mods/terra/src/test/resources/ruidos-do-jogo.json` (novo) | o gerador roda inteiro e a `conferir_relevo` passa; os JSON de mundo de hoje saem iguais (o `git diff` vazio neles, fora os da reserva) |
| B4.8 | o ruído da máscara dos rios, `devilsden_terra:rios` (lento, PROPOSTA calibrada pela medida) | `lab/gera_terra.py` → `data/devilsden_terra/worldgen/noise/rios.json` (novo) | a trava do `AguasTest`: nenhum JSON de mundo cita o `devilsden_terra:rios` até a 10.1; o mundo igual (B4.14) |

## 4. Os testes com o mundo da semente (Rc-agua: as Ruínas, arquivos novos)

| id | o que | onde | a prova |
|---|---|---|---|
| B4.9 | a continentalidade, a estranheza e a máscara refeitas pelo `PerlinNoise` do jogo, sem o Bootstrap (o `normalNoise` do `QuedasDoMundoTest`), com o arquivo do B4.7 | `mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/AguasDoJogo.java` (novo) | o `AguasNoMundoTest`: o `aContaEADoJogo` (a continentalidade e a estranheza nos 409 pontos do CSV do jogo, B4.1, até 1,2·10⁻⁴, a quantização do `Climate`) e o `aMascaraEAsLagoasSaoAsDoJogo` (a máscara, a continentalidade e os picos e vales nos 458 pontos do `/dd aguas perfis` do DEPOIS com a força entre 0 e 1; as lagoas, o mar e os povoados no mar do censo do `/dd aguas mapa` do CONTROLE; os recortes em `src/test/resources/agua/`) |
| B4.10 | o teste que diz quantos povoados caem no mar, na semente 20261003, pela mesma entrada do jogo (o `Povoados.doJogo` da J2, se já estiver no ramo; senão o construtor de hoje, o do `SalDosPovoados`): por limite, os centros no mar e os discos que encostam nele; os que encostam no miolo das lagoas e no corredor dos rios; as rodovias que cruzam o mar; as origens fixas dos roteiros (a principal, a metrópole das rodadas em −2720, −4573) | `.../ruinas/estrada/AguasNoMundoTest.java` (novo) | o teste imprime as contas e RELATA a origem no mar, sem falhar: com o padrão ela cai (a continentalidade −0,250), e isso é achado da P21, não erro do código; a única trava é a origem existir nos roteiros |

## 5. A reserva dos lagos (T-lagos)

| id | o que muda | onde | a prova |
|---|---|---|---|
| B4.11 | a lista nova `RESERVAS_DA_ROTA_NOVA` (vazia até a 8.4a e a 9.1, que se inscrevem só com a chave) e o `reservadoNaRotaNova`; o filtro de posição `devilsden_terra:fora_da_reserva` (a caixa do lago inteira em relação ao ponto: o `LakeFeature` do 1.20.1 escreve de 0 a 15 em x e z a partir da origem; a fonte de lava, PROPOSTA, ±8), registrado na Terra; as cópias dos lugares do jogo (`lake_lava_surface`, `lake_lava_underground`, `spring_lava`) com o filtro no fim, no MESMO lugar das listas dos 5 biomas, e o filtro no fim dos nossos (o magma, os contaminados, os do vulcão) | `TerrenoReservado.java:38-52`; `.../terra/ForaDaReserva.java` (novo); `DevilsDenTerra.java:58`; `lab/gera_terra.py:329-330, 351-384, 415` | o `ReservaDosLagosTest` (a decisão `TerrenoReservado.lagoForaDaReserva` com as caixas lidas do JSON: a lista vazia não barra, a reserva barra a caixa inteira e deixa a do lado, o sorteio sai intocado; o filtro no fim de todo lugar de lago; as cópias no lugar nos 5 biomas), o `OrdemDasFeaturesTest` (as listas e a ordem dos 11 passos iguais às do main, com as cópias trocadas) e o mundo igual (B4.14) |

## 6. O dev e as rodadas (Dev-agua)

| id | o que | onde | a prova |
|---|---|---|---|
| B4.12 | o `/dd aguas mapa <raio> <passo> <nome>` (os mapas com o mar em cada limite, as lagoas, os rios, os povoados, as rodovias e a origem das rodadas, e o JSON das contas), o `/dd aguas perfis <nome>` (o chão de hoje em cortes na costa e nos vales que o jogo achou) e o `/dd aguas ir <limite> <rumo> <recuo> <altura> <pitch>` (a câmera na costa que o jogo achou, olhando o mar) | `mods/dev/src/main/java/com/devilsden/dev/mapa/ComandosAguas.java` e `MapaAguas.java` (novos); 1 linha no `DevilsDenDev.java:143` | a rodada do DEPOIS (B4.13) |
| B4.13 | o roteiro do DEPOIS, no mesmo mundo novo: as 3 áreas do `/dd mapa` (os mesmos lugares do ANTES), os mapas do mar e os perfis, e as fotos de cima da costa nos 3 limites (de longe, sem nuvens) | `mods/dev/roteiros/rota-b4.txt` (novo) | a prancha dos mapas e das fotos (`prancha_fotos.py`) |
| B4.14 | o mundo igual com a lista vazia: o `contagem.json` (os fluidos, a lava, todos os blocos, as alturas) e o `mapa_altura.png` das 3 áreas, ANTES × DEPOIS | a comparação no scratchpad; o resultado no doc 06 | a lava parada, o magma e as alturas iguais; o que a amostra cobre (duas áreas, os índices 0 a 2 do passo 1 e o passo 8) e o resto pela prova estática, no doc 06 |

## 7. As digitais, os docs e o fim

| id | o que | onde | a prova |
|---|---|---|---|
| B4.15 | as digitais: nenhuma muda (ninguém de hoje lê as contas novas; a lista vazia; nenhuma constante de antes mudou) | o trem do integrador | o build inteiro verde, sem mudar constante nenhuma |
| B4.16 | os docs: o 06 (a seção nova das águas secas: as máscaras, a reserva dos lagos e as medidas), o 05 (o `/dd aguas`) e o 08 (o parágrafo para a 8.1b: o `AguasDoMundo` e a `RESERVAS_DA_ROTA_NOVA`); a porta da rota nova com esta lista | `docs/arquitetura/06-o-chao-do-mundo.md`, `05-ferramentas-de-teste.md`, `08-*.md`; `docs/design/estudos/rota-nova/LEIA.md` | `python lab/t_docs.py` (só as 2 falhas do sparse) |
| B4.17 | o relatório: as fotos do mapa com o mar em 2 ou 3 limites (a P21 vai ao dono pelo integrador), as medidas, o custo, os riscos | a resposta final | — |

**Fora da B4 (de outras frentes, nada cortado):** o mar e o miolo das lagoas no `proibido` dos povoados do mundo novo (a 8.1b); o
relevo das águas, o bioma Fundo do Oceano e a fundura (a 10.1, ⚑ P21 o fundo, P32); as pontes, a ferrovia e os sítios conferidos (a 10.2 e
seguintes).

## O estado (28/11/2026, ~02:00)

Todas as 17 linhas feitas; nenhum corte. O que mudou do que a lista dizia, e por quê:
- **B4.4, as lagoas:** a 1ª versão conferia o mar em 16 pontos de um anel, e o `AguasNoMundoTest` achou um dedo de mar entre dois deles
  (a costa do jogo tem ~50 blocos); agora uma grade de 16 em 16 no disco, até 32 além da bacia.
- **B4.5, os rios:** a máscara calibrada pela medida (o CORTE 0,20 e a RAMPA 0,15, PROPOSTA): com o CORTE em 0, um terço do vale virava
  rio, um a cada ~0,9 km de reta (rio demais, o risco 12 do levantamento).
- **B4.11, a caixa:** o `ForaDaReserva` não se cria num teste (o `PlacementModifier` pede o Bootstrap do jogo): o teste confere a conta
  da lista e as caixas no JSON.
- **B4.14, o mundo igual:** a lava que ESCORRE muda de uma rodada para outra com o mesmo código; a prova compara o que a geração põe (a
  lava parada, o magma, as alturas), e o roteiro `rota-b4-controle` (o DEPOIS de novo) mostra o tamanho da variação. Os números no doc 06.
- **B4.16:** mais a lição nova [[../../../aprendizados/o-indice-da-feature-no-passo-e-a-semente-dela]] (88 lições).

**A revisão independente (28/11/2026, o workflow `wf_08badacc-3d1`; nenhum ALTO) e o que mudou por ela:**
- as provas que viraram teste: a máscara dos rios e as lagoas contra o jogo (o `aMascaraEAsLagoasSaoAsDoJogo`), a ordem das features do
  main contra a do ramo (o `OrdemDasFeaturesTest`, a prova estática, que cobre os 4 lugares de lago que a rodada não exercitou), a decisão
  do filtro pura no `TerrenoReservado.lagoForaDaReserva` (a caixa e o sorteio intocado) e a trava do ruído dos rios fora do mundo;
- a lição corrigida: a ordem das features é uma só para todos os passos (uma lagoa no fim do passo 1 muda o passo 2);
- os textos: a B4.8, a B4.9 e a B4.10 diziam provas que os testes não faziam; a origem no mar é RELATADA, não trava; o porquê da lava
  que escorreu no ANTES é o tempo do jogador perto da área e a borda dela (o CONTROLE desmentiu o "a geração levou 58 s").

⚑ **Os achados para o integrador e o dono (a P21 e a P22):** com o padrão −0,19, a metrópole das rodadas (−2720, −4573) tem o centro no
mar (a continentalidade −0,250), 55 das 176 origens fixas dos roteiros caem no mar, e 179 das 220 rodovias do censo de 32 × 32 km cruzam
o mar (a P22 padrão, "some", apagaria a malha); o mar do jogo são dezenas de manchas de 1 a 5 km, e não um oceano. Com −0,30, a metrópole
das rodadas fica inteira em terra. Os mapas e as fotos: as pranchas em `C:\Users\pedro\.devilsden-build\wt-rota-b4-build\pranchas\`.

⚑ **As lagoas, com a P21:** o plano esperava ~1 a cada 24 km², que é a conta ANTES do mar e do vulcão; medido na semente 20261003, ~1 a
cada 75 km² com o mar de −0,19 e ~49 com o de −0,30 (13, 14 e 22 lagoas em 32 × 32 km nos 3 limites). Com −0,19, só subir a CHANCE não
chega aos 24 (com a CHANCE em 1, o máximo é ~29 km²). As saídas: sortear de novo dentro da célula quando o 1º lugar cai no mar ou no
vulcão, ou células menores (PROPOSTA, para a frente que usar as lagoas, depois da P21).
