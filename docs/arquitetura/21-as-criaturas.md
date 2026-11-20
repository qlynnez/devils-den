---
title: As criaturas da noite — o mod Criaturas (nesta versão, o corpo e o formato da biblioteca de peças, da V1)
atualizado: 19/11/2026
cobre: o mod devilsden_criaturas da Alpha jogável (o pedido do dono de 19/11/2026); nesta versão, a seção 2, da frente V1, pacote 1 (19/11/2026): o corpo do Trailer 3 convertido para o jogo (lab/criaturas/corpo.py, lab/gera_criatura.py, lab/previa_criaturas.py, os testes lab/criaturas/test_corpo.py e o assado lab/criaturas/corpo_assado.json) e o FORMATO 1 DA BIBLIOTECA DE PEÇAS (o .bbmodel lido em tempo de jogo: os eixos, as partes e os nomes, os caroços, as formas e as poses como animações de um quadro, o que o leitor do jogo faz, como a V2 escreve as famílias e como a V3 anima os mesmos ossos); as outras frentes (a V0, o tronco; o pacote 2 da V1, o modelo, a pele e o desenhista; da V2 à V6) escrevem as seções delas
---

# As criaturas da noite (o mod Criaturas)

## O que é

O mod `devilsden_criaturas` (a pasta `mods/criaturas`) traz os inimigos da noite da Alpha jogável. O pedido do dono, de 19/11/2026
([[../design/03-alpha-jogavel]]): a criatura "com a pele meio escura" do Trailer 3, que só aparece à noite, caça o jogador e não morre de
vez, com "as formas mais bizarras, mais grotescas", e nunca a mesma criatura duas vezes. O plano é o
`docs/design/estudos/alpha-jogavel/plano.md` (a 2.1); a lista da V1, a `docs/design/estudos/alpha-jogavel/lista-v1.md`.

> Esta versão do doc tem só a seção 2 (a V1, o pacote 1, 19/11/2026). A seção 1 (o tronco: a entidade, o diretor mínimo, o sono) é da
> V0, que corre em paralelo; o integrador junta as duas. O pacote 2 da V1 (o Java) completa a seção 2.

## 2. O corpo (a V1)

### 2.1 De onde vem

- **O corpo de partida é o do Trailer 3**, que o dono aprovou (a folha das poses, `trailer-03/conferencia/criatura_folha.png` da pasta
  de vídeo): o `lab/video/criatura.py`, da sessão "Conteúdo e Divulgação", que o lab **só lê**. São 149 blocos de medidas fracionárias
  sobre 50 ossos (43 deformam, a raiz e 6 alvos do IK), as formas A, B e C e as poses `de_pe`, `rastejar`, `rastejar_meio` e `teto`.
- **O `lab/criaturas/corpo.py`** lê o `criatura.py` como dado (o texto executado num módulo à parte: sem o bpy e sem gravar o `.pyc` em
  `lab/video/`), troca os eixos, monta a árvore do jogo (os ossos com os blocos fixos e os caroços), empacota a UV e escreve as formas e as
  poses. Tem também o **espelho do jogo** em Python (o leitor da biblioteca, o resetPose, o KeyframeAnimations e o ModelPart), que os
  testes e a prévia usam: o que eles medem é o que o jogo vai desenhar.
- **O `lab/gera_criatura.py`** escreve a biblioteca no mod e, com `--assar`, roda o Blender em segundo plano (o Blender 5.2, com o
  `--factory-startup` e o nosso script; antes olha o `tasklist`: com um `blender.exe` aberto, o da sessão de vídeo, ele espera) e grava o
  `lab/criaturas/corpo_assado.json`: a pose de cada osso como o Blender a resolve (o IK dos 4 braços grandes e das 2 pernas; as mãos e os pés
  que copiam o alvo) e a caixa de cada bloco na malha avaliada, por pose e por forma. O assado guarda o SHA256 do `criatura.py` (com o fim de
  linha em LF). **Se a sessão de vídeo mudar o `criatura.py`** (ela é a dona dele), o gerador e o teste param: o corpo do jogo só segue o
  trailer novo com o sim do dono (a trava de coerência); com o sim, o `--assar` e o gerador de novo.
- **O `lab/previa_criaturas.py`** desenha a prancha do que o jogo desenha, fora do Git e do OneDrive
  (`C:\Users\pedro\.devilsden-build\previas\criaturas\`): as silhuetas de frente e de lado, o 3/4 com a câmera da folha do trailer, a
  conferência contra a malha do Blender e as ilhas da UV.

### 2.2 Como rodar

```
python lab/gera_criatura.py                  # escreve models/criatura/corpo_trailer.bbmodel no mod
python lab/gera_criatura.py --conferir       # o arquivo do mod está em dia? o assado é da versão atual?
python lab/gera_criatura.py --assar          # reassa as poses no Blender (só quando o criatura.py mudar; ~5 s)
python lab/previa_criaturas.py               # a prancha
python -m pytest lab/criaturas -q -p no:cacheprovider     # os 17 testes da conversão
```

### 2.3 As contas (medidas em 19/11/2026)

| o quê | o medido |
|---|---|
| os blocos do trailer | 149: 93 iguais nas 3 formas, 56 que mudam (24 somem em alguma forma, 32 mudam de tamanho ou de lugar); visíveis: A 129, B 146, C 147 |
| a árvore do jogo | 91 partes: os 44 ossos (os 50 do Blender menos os 6 alvos do IK) e 47 caroços; 149 cubos |
| o 6º braço (o `braco_c_e_1` e a cadeia dele) | os 9 blocos dele existem só na B e na C: viram o estado do osso do ombro (o braço some e cresce do ombro de uma vez) |
| de pé (`pose_de_pe`) | 2,183 m (A), 2,159 (B), 2,242 (C); 2,04 m de largura; 1,07 a 1,20 m de fundo; os pés a 0,001 m do chão |
| rastejando (`pose_rastejar`) | 1,213 m (A), 1,306 (B), 1,268 (C) de altura; 1,97 m de largura; 2,55 m de comprimento |
| no teto (`pose_teto`, sem o giro da cena) | 1,347 a 1,435 m |
| o esqueleto reto (o repouso do modelo) | o topo em 2,556 m (A), 2,602 (B), 2,532 (C) |
| o jogo contra o Blender | os cantos dos 149 blocos a ≤ 0,0012 px da malha avaliada, nas 4 poses × 3 formas; o FK da conta a 4,5e-7 |
| a UV | 149 ilhas em 128 × 128, até a linha 86 (53% do quadro), nenhuma sobreposta |
| a biblioteca | o `corpo_trailer.bbmodel`, 347 KB (com a textura das ilhas para o Blockbench) |

As alturas batem com as do levantamento da criatura (medidas no Blender em 19/11/2026: de pé 2,16 a 2,24 m, rastejando 1,21 a 1,31 m).

### 2.4 O formato 1 da biblioteca de peças

É o contrato do pacote 2 (que lê), da V2 (que escreve as famílias de partes) e da V3 (que anima os mesmos ossos). O espelho em Python de
tudo o que está aqui é o `lab/criaturas/corpo.py` (o `montar`, o `posar`, o `cantos_no_modelo`).

**Onde.** Os arquivos `*.bbmodel` em `assets/devilsden_criaturas/models/criatura/` (no mod, em `src/main/resources`). A 1ª peça é o
`corpo_trailer.bbmodel`. O jogo lê a pasta no recarregar dos recursos (como o `ModelosDosCarros` do Carros, [[09-os-carros]]; o F3+T relê).

**O arquivo.** O JSON do Blockbench 4.5, como o do Carros: o `model_format` "modded_entity", o `box_uv` ligado, a `resolution` de 128 × 128
(o tamanho da textura que o LayerDefinition usa). A textura embutida (as ilhas da UV, quase pretas com a borda clara) é só para o Blockbench:
o jogo usa a pele do pacote 2. O campo `"devilsden"` diz o formato (1), a peça, a fonte (o `criatura.py` e o SHA256 dele) e o gerador; o
leitor confere o formato.

**Os eixos (os do Blockbench, os mesmos do Carros).** Em pixels do modelo: X para a DIREITA da criatura, Y para cima, Z para trás (a frente
em −Z, o norte), o chão em Y = 0. Do trailer (x para a esquerda, y para trás, z para cima): X = −x, Y = z, Z = y. As posições são absolutas,
como o Blockbench guarda; o leitor as faz relativas.

**As partes e os nomes.** Cada grupo do `outliner` é uma parte (um ModelPart); o aninhamento é a árvore. O `name` do grupo é o nome da parte e
é **único na árvore inteira** (o addOrReplaceChild troca em silêncio o filho de mesmo nome, e a animação acha o osso pelo nome em qualquer
galho). O `origin` é o pivô; a `rotation` (graus, no espaço do Blockbench) é opcional: o corpo do trailer não tem nenhuma (o repouso é o
esqueleto reto). Os tipos:
- **os ossos**, com os nomes do contrato da V0: `raiz` (o grupo de cima, o pivô no chão, em 0, 0, 0), `quadril`, `tronco_a`, `tronco_b`,
  `pescoco_a`, `pescoco_b`, `cabeca`, `mandibula`, `coxa_e`, `canela_e`, `pe_e`, `coxa_d`, `canela_d`, `pe_d`, `broto_1`, `broto_2`, os
  braços `braco_<encaixe>_<n>` com a mão `mao_<encaixe>` (os encaixes a_e, a_d, b_e e b_d com n de 1 a 4; c_d e c_e com n de 1 a 3). Os
  alvos do IK (alvo_*) não vão ao jogo. Os blocos fixos são cubos do osso;
- **os caroços**, de `caroco_1` a caroco_47 na ordem do trailer: cada bloco que muda com a forma fica sozinho numa parte, filha do osso dele,
  com o pivô no meio da caixa de referência (a da 1ª forma em que o bloco existe) e o cubo centrado nele. A forma move e escala essa parte.

**Os cubos.** O `from` e o `to` absolutos (fracionários), o `uv_offset` inteiro (o texOffs) e a UV de caixa do jogo: a pegada de 2(d + w) ×
(d + h) a partir do `uv_offset`, com w, h e d os tamanhos em X, Y e Z. Toda pegada fica dentro do quadro e nenhuma invade a vizinha; a do caroço
cabe a maior das formas ([[../aprendizados/a-uv-fora-do-quadro-le-o-vizinho]]). As faces têm a `"texture": 0` (nunca a nula: no leitor do
Carros, a face nula não se monta). O cubo do formato 1 não gira (o que gira é o grupo). O `name` do cubo do trailer é `bloco_<n>` (o índice no
`criatura.py`); o jogo não o usa.

**As animações de um quadro: as formas e as poses.** No `animations` do arquivo, cada uma com um quadro no tempo 0 por parte (o `animators`,
pela uuid do grupo, com o `name` da parte e os `keyframes`):
- `forma_a`, `forma_b` e `forma_c`: a escala e a posição de cada caroço e do osso do 6º braço;
- `pose_de_pe`, `pose_rastejar`, `pose_rastejar_meio` e `pose_teto`: a rotação de cada osso que sai do repouso e a posição do quadril (ele desce
  6 px rastejando e 3 no teto).

Os valores são **a entrada do KeyframeAnimations do jogo**: a rotação em graus vai pelo degreeVec e se SOMA ao xRot, ao yRot e ao zRot (a
ordem Z, Y, X do ModelPart); a posição vai pelo posVec (o Y troca de sinal) e se soma ao x, y e z (nos eixos do pai); a escala vai pelo
scaleVec (menos 1) e se soma à escala, que começa em 1 (conferido no código do jogo: o KeyframeAnimations, os alvos do AnimationChannel e o
ModelPart somam). Um AnimationDefinition de duração 0 por animação, **sem o laço**, aplicado como o applyStatic, dá a forma e a pose (com o
laço, o tempo é o resto da divisão pela duração, e a duração 0 dá um número inválido; o `"loop"` do arquivo é do Blockbench e o leitor o
ignora). Se o Blockbench mostra essas poses do mesmo jeito ao abrir o arquivo não foi conferido (a verdade é o jogo e o espelho, que
batem com o Blender). Três regras:
- **a escala 0 em qualquer eixo é o "não existe"**: a parte vira `visible = false`, nunca o PoseStack com escala 0 (a conta da normal divide
  por zero; o `PoseStack.scale(0)` deixa a normal sem número);
- **o resetPose (o loadPose) devolve a escala a 1** e a posição e a rotação ao PartPose: a forma se aplica a cada quadro, depois do resetPose
  (ou a árvore do indivíduo já nasce na forma, com a caixa da forma e o caroço que não existe fora dela; a ilha da UV cabe a maior forma);
- **as poses e as ações são absolutas, a partir do esqueleto reto** (o repouso do modelo), não diferenças de outra pose.

A ordem por quadro (PROPOSTA ao pacote 2): o resetPose de todas as partes, a forma, a pose ou a ação (a V3), e as marcas (a V2).

**O que o leitor do jogo faz** (as regras do `ModeloDoCarro.grupo` do Carros, com a raiz no chão; o `corpo.montar` é o espelho):

```
para cada grupo g (o pivô o, o do pai po; na raiz, po = 0):
    PartPose.offsetAndRotation(-(o.x - po.x), -(o.y - po.y), o.z - po.z, rad(-r.x), rad(-r.y), rad(r.z))
    ... e no grupo de cima (a raiz) o Y é 24 - o.y: o chão do modelo de entidade é o Y = 24
        (o LivingEntityRenderer: scale(-1, -1, 1) e translate(0, -1,501, 0))
para cada cubo (from f, to t, uv_offset u, v), no grupo dele:
    texOffs(u, v).addBox(-(t.x - o.x), -(t.y - o.y), f.z - o.z, t.x - f.x, t.y - f.y, t.z - f.z)
o nome repetido: erro em voz alta (o log e a peça recusada), nunca o addOrReplaceChild trocando em silêncio
LayerDefinition.create(malha, 128, 128) e o bakeRoot
```

Do trailer direto para o modelo do jogo, isso dá X = x, Y = 24 − z, Z = y (a troca do levantamento da criatura). O desenhista aplica a escala
0,9375 (a do jogador) vezes o tamanho do genoma, no gancho scale do LivingEntityRenderer, entre o scale(−1, −1, 1) e o translate de 1,501: os
pés ficam no chão em qualquer escala.

**Como a V2 escreve as famílias de partes nele (PROPOSTA).** Mais peças são mais arquivos `.bbmodel` na mesma pasta, no mesmo formato, cada um
com o `"devilsden"` dizendo a peça e a família. O grupo de cima de uma peça tem o nome de um osso que já existe (o encaixe, com o mesmo `origin`
dele; o diferente é erro): os cubos e os subgrupos dele entram nesse osso da árvore do indivíduo; os subgrupos de nome novo são partes novas
(o nome único na árvore inteira). Os estados da família (como as formas) vão nas animações de um quadro, com o nome da família no começo. A
UV: a faixa livre do corpo do trailer (as linhas 86 a 128 da textura) ou uma textura própria da família (uma passada a mais no desenho).

**Como a V3 anima os mesmos ossos.** As ações (o JSON por ação do plano) usam os nomes dos ossos daqui e os valores na mesma convenção (a
entrada do KeyframeAnimations, absolutos a partir do esqueleto reto). As contas da conversão estão no `corpo.py`: a `rotacao_do_jogo`
(o Euler YXZ do trailer, nos eixos do corpo, em graus → C·R·Cᵀ → Z, Y, X, em graus), a `posicao_do_jogo` (o deslocamento (dx, dy, dz) do
trailer vira (dx, dz, dy)) e a `escala_do_jogo` ((kx, ky, kz) vira (kx, kz, ky)); a pose dos ossos de IK só sai do Blender (o assado: a
`pose_do_assado` decompõe as matrizes).

### 2.5 O que o medido mostrou (FATO, 19/11/2026)

- **Rastejando, as mãos do trailer afundam 0,153 m no chão** (o Blender mede igual): a altura de 1,21 m é a caixa inteira; acima do chão, o
  topo fica em 1,06 m (A), 1,15 (B) e 1,12 (C). O rastejar do jogo é o da V3 (com a mão no chão); a vitrine que usar a `pose_rastejar` mostra
  as mãos enterradas.
- **No esqueleto reto, os braços pendurados passam do chão** (0,39 m): o repouso é a referência das contas; a criatura aparece sempre numa
  pose.
- **A pose com IK não está nos ângulos do trailer.** Os ossos de FK convertidos pela conta batem com o Blender a 4,5e-7; os do IK só saem do
  assado. A conferência é pela geometria, num caso torto: o sinal de um eixo do `tronco_b` trocado de propósito tira os cantos do lugar em 18
  a 27 px, e o teste pega ([[../aprendizados/a-convencao-do-sinal-mora-num-lugar-so]], [[../aprendizados/o-modelo-invertido-inverte-a-rotacao]]).
- **O Euler do trailer é YXZ (o Rz·Rx·Ry do Blender); o jogo gira Z, Y, X (Rz·Ry·Rx).** Copiar os três ângulos daria outra pose: a conversão
  passa por matriz. As duas ordens foram medidas, não lembradas: a do Blender pelo assado (o FK a 4,5e-7) e a do jogo rodando o
  `rotationZYX` do JOML 1.10.5 (o jar do jogo, no cache do Gradle) contra a conta Rz·Ry·Rx num vetor torto (iguais até a precisão do float, ~1e-7).

- **O nível de detalhe só pela medida apagaria os braços:** 92 dos 149 cubos têm a menor medida abaixo de 1,5 px, entre eles 29 cubos dos
  ossos dos braços (os segmentos, os nós e os caroços deles), 29 das mãos (os 26 dedos e 3 palmas finas) e 23 caroços. O corte de longe vai
  pelo tipo (os dedos e os caroços pequenos), não só pela medida. As 40 maiores caixas somam 87% do volume: a silhueta de ~40 caixas além de
  32 blocos cabe.
- **A conta de vértices:** 149 cubos × 24 = 3.576 vértices por passada com todas as faces (o levantamento contou o mesmo).

### 2.6 O que ainda não está aqui

- **O pacote 2 da V1 (o Java):** a `BibliotecaDePecas` (o leitor acima), o `ModeloDaCriatura` (a árvore por indivíduo, o cache por semente),
  a pele (4 a 8 texturas de 128 × 128 por código), o `DesenhistaDaCriatura` (a escala, o nível de detalhe, as faces de dentro cortadas, a
  caixa de recorte), as duas chamadas vazias da V2 e da V3 e a medida do custo; a vitrine no jogo.
- **A V2** (as famílias de partes e o fenótipo) e **a V3** (o rastejar procedural e as ações).
