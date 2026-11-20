# A lista da V1 (o corpo da criatura): o que entra e o que o teste confere

atualizado: 20/11/2026
cobre: a lista da frente V1 da Alpha jogável (o pedido em `pedidos/V1.md`; o plano, a 2.1 e a 3.2): o pacote 1 (o lab: a conversão do corpo do Trailer 3, a biblioteca de peças, a prévia e os testes), cada linha com o id, o nome, o onde, a chance, as variações, o mínimo e o teto que o teste confere e o medido em 19/11/2026; o pacote 2 (o Java) acrescenta as linhas dele no fim

**O pedido do dono** (19/11/2026, `docs/design/03-alpha-jogavel.md`): "a gente criou uma criatura com a pele meio escura ali" (`:31`); "as
formas mais bizarras, mais grotescas" (`:52`). O visual é o do Trailer 3, que o dono aprovou (a folha das poses,
`trailer-03/conferencia/criatura_folha.png`). **Tudo o mais aqui é proposta do agente.**

**Como ler uma linha.** O id; o nome; o onde (o arquivo, a função ou a parte); a chance (do que depende aparecer); as variações; o mínimo e o
teto que o teste confere (`lab/criaturas/test_corpo.py`, que roda com `python -m pytest lab/criaturas -q -p no:cacheprovider`); o medido em
19/11/2026 (o medido vale). A verdade do Blender é o assado (`lab/criaturas/corpo_assado.json`); a do jogo é o espelho do leitor e do
ModelPart (`lab/criaturas/corpo.py`).

## Pacote 1 (o lab; feito em 19/11/2026, no ramo `alpha-v1`)

| id | o nome | o onde | a chance | as variações | o mínimo e o teto (o teste) | o medido (19/11/2026) |
|---|---|---|---|---|---|---|
| V1.1 | a leitura do trailer | `corpo.trailer` (o texto do `lab/video/criatura.py` executado num módulo à parte) | sempre | — | nada gravado em `lab/video/`; o SHA256 do texto no assado e na biblioteca, e o teste recusa o assado de outra versão | 0 arquivos em `lab/video/`; o SHA `38e7fcc576f4…` |
| V1.2 | os eixos trocados e cada caixa no espaço do osso | o gerador (`corpo.bb_caixa`, `corpo.bb_ponto`) e o leitor (`corpo.montar`) | sempre | — | as caixas de volta ao lugar do trailer (as 3 formas) com erro < 0,001 px; o pivô de cada parte = a cabeça do osso (ou o meio do caroço) com X = x, Y = 24 − z, Z = y | < 0,0001 px |
| V1.3 | os nomes únicos e toda peça na árvore | a árvore (o `outliner`) | sempre | 44 ossos (os do contrato da V0) + 47 caroços | 0 nomes repetidos; 91 partes; os 149 blocos montados uma vez cada; o nome repetido é recusado em voz alta | 0; 91; 149 |
| V1.4 | os blocos fixos no osso | os 44 ossos | sempre | — | 93 iguais nas 3 formas, como cubos do osso | 93 (+ os 9 do 6º braço, no osso dele, V1.6) |
| V1.5 | os blocos que mudam como partes com escala | `caroco_1` a `caroco_47` | a forma do genoma (a V2 escolhe) | A, B e C (e o meio, pela mistura linear: o "crescer" do trailer) | 47 caroços; visíveis: a A 129 blocos, a B 146, a C 147 | 129, 146, 147 |
| V1.6 | o 6º braço como estado do ombro | o osso `braco_c_e_1` | a forma (só a B e a C) | some na A | escondido só na A, pelo visible do osso (a cadeia inteira de uma vez), nunca a escala 0 desenhada | escondido na A, visível na B e na C |
| V1.7 | as poses do trailer | as animações `pose_de_pe`, `pose_rastejar`, `pose_rastejar_meio`, `pose_teto` | a V3 decide quando | 4 | os cantos dos blocos a < 0,01 px da malha avaliada do Blender, nas 4 poses × 3 formas | ≤ 0,0012 px |
| V1.8 | a altura de pé | a pose `de_pe` | — | A, B, C | 2,16 a 2,24 m ± 2%, cada forma contra a dela (2,18, 2,16 e 2,24); os pés no chão do jogo (< 1 cm) | 2,183, 2,159 e 2,242 m; os pés a 0,001 m |
| V1.9 | a altura rastejando | a pose `rastejar` | — | A, B, C | 1,21 a 1,31 m ± 2% (1,21, 1,31 e 1,27) | 1,213, 1,306 e 1,268 m |
| V1.10 | o topo no esqueleto reto (o repouso do modelo) | sem pose | — | A, B, C | 2,55, 2,60 e 2,53 m ± 2% (o levantamento, 3.1) | 2,556, 2,602 e 2,532 m |
| V1.11 | a UV no quadro | o `uv_offset` de cada cubo | — | — | as 149 ilhas da UV de caixa (2(d + w) × (d + h)) dentro de 128 × 128, 0 sobrepostas; a ilha do caroço cabe a maior forma | até a linha 86; 53% do quadro; 0 sobrepostas |
| V1.12 | o sinal num caso torto | o FK (`corpo.rotacao_do_jogo`) e os cantos | — | — | o FK da conta (o Euler YXZ do trailer, C·R·Cᵀ, Z, Y, X) a < 1e-5 do Blender nos ossos de FK das 4 poses; o sinal de um eixo do `tronco_b` trocado de propósito aparece (> 3 px) | 4,5e-7; o sinal trocado: 18 a 27 px |
| V1.13 | a prévia fora do jogo | `lab/previa_criaturas.py` | — | as silhuetas de frente e de lado (2 poses × 3 formas), o 3/4, a conferência contra o Blender, as ilhas da UV | os olhos | a prancha em `C:\Users\pedro\.devilsden-build\previas\criaturas\criatura_v1_previa.png` |
| V1.14 | o formato da biblioteca escrito | o doc 21 (`docs/arquitetura/21-as-criaturas.md`), a seção 2.4 | — | — | a V2 escreve as famílias nele; a V3 anima os mesmos ossos; o pacote 2 lê | escrito |
| V1.15 | o arquivo do mod em dia | `corpo_trailer.bbmodel` | — | — | o arquivo do mod igual ao que o gerador escreveria (`python lab/gera_criatura.py --conferir`) | em dia |

## O que o medido mostrou além do pedido (FATO, 19/11/2026)

- **Rastejando, as mãos do trailer afundam 0,153 m no chão** (o y mínimo de −0,153 m; o Blender mede igual): a altura de 1,21 m do
  levantamento é a caixa inteira; acima do chão, o topo fica em 1,06 m (A), 1,15 (B) e 1,12 (C). No meio passo, 0,104 m; no teto, 0,033 m.
  O rastejar do jogo é da V3 (o IK de 2 ossos por apoio, com a mão no chão); a vitrine do pacote 2, se usar a pose assada, mostra as mãos
  enterradas.
- **No esqueleto reto, os braços pendurados passam do chão** (o y mínimo de −0,39 m): o repouso do modelo é só a referência das contas; a
  criatura aparece sempre numa pose.
- **O IK só sai do Blender:** os 4 braços grandes e as 2 pernas (e as mãos e os pés, que copiam o alvo) não estão nos ângulos do
  `criatura.py`; a pose deles vem do assado (o `pose_bone.matrix` avaliado). Os ossos de FK batem com a conta a 4,5e-7.

## Pacote 2 (o Java): as linhas que o pacote 2 escreve

O modelo por indivíduo, a pele, o desenhista e a medida do custo (o pedido V1, 4, pacote 2; o ramo `alpha-v1p2`, 20/11/2026). O teste sem o
jogo é o `gradlew.bat :criaturas:test` (as classes `MontagemTest` e `PeleTest`, no lado comum: o leitor, a montagem, a conta da pele e as texturas
não dependem do cliente); o do jogo é a rodada `alpha-v1` (o mundo `teste_alpha_v1`). A coluna do medido se enche com o medido.

| id | o nome | o onde | a chance | as variações | o mínimo e o teto (o teste) | o medido (20/11/2026) |
|---|---|---|---|---|---|---|
| V1.16 | a biblioteca lida em tempo de jogo | `client/BibliotecaDePecas` (o recarregar dos recursos; o F3+T relê) e `corpo/LeitorDePecas` (o leitor puro) | sempre | todo `*.bbmodel` de `models/criatura/` | o corpo do trailer lido: 91 grupos, 149 cubos, 7 estados (3 formas, 4 poses); recusados em voz alta: o nome repetido, o cubo girado, o formato que não é o 1, o estado de mais de um quadro | 1 lida (91 grupos, 149 cubos, 7 estados), 0 recusadas no jogo; as 4 recusas no teste |
| V1.17 | a árvore por indivíduo | `corpo/Montagem` (o plano) e `client/ArvoreDaCriatura` (os `ModelPart` pelos construtores públicos) | uma por semente e volta | a `Receita` (a base: o corpo do trailer e a forma do genoma) e a edição do fenótipo (V1.31) | as 3 formas assadas: os blocos visíveis da A 129, da B 146, da C 147; o 6º braço escondido na A pelo visible do ombro; nenhum nome repetido | 129, 146 e 147; o ombro escondido só na A; 0 nomes repetidos; 118 partes (91 + 27 subpartes) |
| V1.18 | a forma assada é a mesma do lab | o plano contra a conta do ModelPart (o teste) | — | A, B, C × de pé, rastejando, o reto | as alturas a ± 0,003 m das do lab (de pé 2,183, 2,159, 2,242; rastejando 1,213, 1,306, 1,268; o topo do reto 2,556, 2,602, 2,532) | todas a ± 0,003 m (o `asAlturasBatemComOLab`) |
| V1.19 | a peça de família encaixa num osso | `corpo/Montagem` | a V2 escreve as famílias | o grupo de cima com o nome e o pivô de um osso | os cubos entram no osso; os subgrupos viram partes novas; o pivô diferente, o osso que não existe e o nome repetido são recusados | os 151 cubos; o broto_9 filho do tronco_b; as 3 recusas |
| V1.20 | o cache das árvores e o dos ossos | `corpo/GuardaDeArvores` (a conta) e `client/CacheDeArvores` | — | — | o teto de 64 árvores, o descarte da mais velha (pelo uso), a volta nova monta outra; o F3+T limpa; o osso pelo nome num mapa da árvore (o `getAnyDescendantWithName` sem percorrer) | o teto e o descarte no `aGuardaDeArvores`; no jogo, 3 árvores para as 6 da vitrine (a semente e a volta) |
| V1.21 | as duas chamadas vazias e a ordem do quadro | `client/ModeloDaCriatura.setupAnim` | sempre | — | o reinício (a pose, a escala, o visible de base; a pele e a pose de partida do quadro), o `AplicaFenotipo` (V2), o `AnimadorDaCriatura` (V3), a pose de partida (se o fenótipo e o animador não a trocaram; só nas partes da biblioteca) e o nível de detalhe por último | no código (o `setupAnim`); a vitrine sem o animador, na pose de partida |
| V1.22 | a pele: as texturas | `textures/entity/criatura/pele_1..4.png` e `umida_1..4.png`, de `lab/gera_pele_criatura.py` | — | 4 bases × 4 úmidas | 128 × 128, cinza; × a tinta nominal (0,25), o sRGB de 18 a 39; a mancha úmida é o tom mais escuro; a maior mancha ligada (4 vizinhos) ≤ 64 texels; o arquivo do mod igual ao do gerador (`--conferir`) | as bases de 72 a 156, o molhado 10 a 28%, a maior mancha 49 a 64; as úmidas cobrem 2,8 a 8,3%; `--conferir` em dia |
| V1.23 | a pele: a escolha e a tinta | `corpo/Pele` (a conta; o tom pelo sal `0xA1FA_0101`) | os genes da V2 (a textura, o preto, a umidade com a crosta) | a base, a úmida (ou nenhuma), o preto e o tom | cada base e cada úmida (e o "sem") entre 5 e 80% de 10.000 genomas; o sRGB final de 13 a 48 | as bases 25/24/26/25%; a úmida 20% cada (e o "sem"); o sRGB de 13,8 a 47,5 |
| V1.24 | as passadas | `client/DesenhistaDaCriatura` e `client/CamadaUmida` | — | — | a 1ª sempre (a base tingida); a 2ª (a úmida) só no nível 0; nunca 3 | no código; a 2ª passada nas fotos de perto (a 3 blocos) |
| V1.25 | o nível de detalhe | `corpo/Montagem` (as classes) e o desenhista (a distância) | a distância à câmera ÷ a escala | 3 níveis | o FINO (os dedos e os caroços abaixo de 1,5 px) some além de 14 blocos; o DETALHE além de 32 (a silhueta); a histerese de 1 bloco; todo osso com cubo guarda uma caixa (os braços nunca somem) | os 26 dedos FINO; a silhueta de 49 a 56 caixas (B: 146/110/56) |
| V1.26 | as faces de dentro cortadas | `corpo/Montagem` | — | — | só no mesmo osso, e quem cobre nunca some antes de quem é coberto | 35 faces cortadas por árvore, todas cobertas (o `asFacesDeDentro`) |
| V1.27 | a escala e a sombra | o desenhista | — | — | 0,9375 × o tamanho do genoma; a sombra 0,45 × o tamanho | no código; nas fotos, a sombra pequena embaixo de cada uma |
| V1.28 | a vitrine no jogo | o roteiro `alpha-v1` | — | A, B e C, rastejando e de pé | de frente e de lado, a 3 e a 8 blocos, com a visão noturna; de noite sem ela, no brilho padrão; nenhum "Failed to load model" nem peça recusada no log | 22 fotos (as pranchas em `C:\Users\pedro\.devilsden-build\previas\criaturas\`); 0 "Failed to load model", 0 peça recusada |
| V1.29 | o custo medido | o roteiro `alpha-v1-custo` com a máquina sozinha | — | 0, 5, 10 e 20 criaturas; de perto e de longe | o tempo do quadro e o do desenho, os vértices por quadro (o `MedidorDoDesenho`) | INDICATIVO (sem a máquina sozinha; 854 × 480): 0 → 1,03 ms; 5 de perto → 2,3 ms (o desenho 1,25 ms); 10 → 3,6 ms (2,4); 20 → 5,2 ms (3,8; 88.440 vértices); de longe 2,7 ms (1,6). A da máquina sozinha não rodou (o worker do Gradle ocioso: o doc 21, 2.11) |
| V1.30 | a memória por árvore | `client/ArvoreDaCriatura` (a conta dos objetos) | — | — | ~300 KB ou menos; o teto de 64 árvores abaixo de ~20 MB | ~228 KB por árvore (o teto de 64: ~15 MB); com o fenótipo da V2, a mediana 225 e o p95 290 KB |
| V1.31 | a árvore pronta para o fenótipo da V2 (a nota do integrador, 20/11/2026) | `corpo/Montagem.Rascunho` e a chamada vazia `corpo/MontagemDoFenotipo` (o arquivo da V2) | uma vez por árvore | a escala dos CUBOS (nunca a do osso), os braços além dos 6 do trailer (o `tirar` e o `porCaixa` com os mesmos nomes), as partes das famílias por criatura (`porPeca`, `porCaixa`), o lugar na superfície e o giro | cada chamada no `MontagemTest`; 2.000 fenótipos de verdade montados (o `MontagemDoFenotipoTest`): nenhuma recusa, nenhum nome repetido, toda parte e todo segmento na árvore; o tamanho das árvores anotado | 2.000 montados, 0 recusas; os cubos 140/181/211 (a mediana, o p95, o máximo); a memória 225/290/341 KB |
