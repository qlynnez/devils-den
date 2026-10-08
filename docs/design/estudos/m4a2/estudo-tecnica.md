**Estudo M4A2 (08/10/2026): o sistema dos carros aguenta aviões de 9 a 70 m?**

## Resposta curta

1. **Um avião inteiro como um veículo só (40×36 ou 60×60 m) não funciona como o código está hoje.** Em ordem, o que quebra:
   - a forma da colisão;
   - o ALCANCE, que sobe de 11 para 28 ou 44;
   - a textura: no máximo 16 m por peça e de 17 a 45 MB por modelo;
   - o custo da Pegada, refeita inteira em cada chunk que o avião toca;
   - o desenho: sem corte pelo campo de visão, desenhado duas vezes por quadro e com a luz de um bloco só.

   Uma coisa não quebra: o modelo não tem limite de coordenada.
2. **Recomendação: a alternativa (b).** O avião vira uma montagem de seções-veículo: nariz, tonéis da fuselagem, cauda, deriva, profundores, painéis de asa, motores e trens. Cada seção é desenhada para caber em 20 m de diagonal 3D, e assim o ALCANCE continua 11. Blocos ficam só para os detritos miúdos e o chão queimado. O teco-teco é um avião de uma seção só.

## 1. O que existe hoje (medido no código e nos arquivos)

| item | fato | onde |
|---|---|---|
| maior veículo | locomotiva, 304×46 px (19×2,9 m); ALCANCE 11 e ALCANCE_DA_RUA 7; o teste trava o 11 | TipoDeCarro.java:192,199,297-306; TrensTest.java:134 |
| quem usa o ALCANCE | a busca do bloco do meio e as janelas da ferrovia, do metrô e do aeroporto | ParteDoCarro.java:78; Composicoes.java:136; VagoesDoMetro.java:156; NoAeroporto.java:160 |
| colisão | cada trecho do perfil vira uma caixa da largura inteira, começando no chão (`{-w, b, z0, w, topo, z1}`) | TipoDeCarro.java:486-523 |
| Pegada | 16 retas por coluna e um intervalo só (da base mais baixa ao topo mais alto), por isso não há interior oco | Pegada.java:22-67 |
| passar por baixo | a primeira célula fica em `floor(baixo + 0.5)`: dá para andar por baixo de algo cujo fundo esteja a ≥ 1,5 m | Pegada.java:60 |
| pose | rumo, inclinação, **assento** (o ponto mais baixo da seção encosta no chão) e rolagem | Postura.java:127-133 |
| no chunk | cada chunk escreve só as próprias células; o bloco do meio pode entrar numa PARTE de outro veículo | Estacionar.java:116-164, 132 e 147-150 |
| quebrar | acha o primeiro bloco do meio cuja Pegada contém o bloco e tira todas as PARTE dele | ParteDoCarro.java:78-124; BlocoCarro.onRemove |

**O carregador** (ModeloDoCarro.java:159-230) monta ModelPart com CubeListBuilder:
- O limite -16..32 é dos modelos JSON de bloco e **não vale aqui**: não há limite de coordenada nem de ângulo. Os .bbmodel já usam 69 ângulos distintos e 18 cubos girados em 2 eixos.
- Ele chama `addBox` com 6 números (ModeloDoCarro.java:204), então todo cubo desenha as 6 faces. O gerador marca toda face com `"texture": 0` (gera_carros.py:1074).
- Medi as faces desperdiçadas (área zero ou toda transparente) entre as visíveis:

| veículo | faces desperdiçadas |
|---|---|
| ônibus | 11% |
| hatch | 10% |
| locomotiva | 26% |
| vagão-tanque | 40% |
| vagão do metrô | 43% |

- O 1.20.1 aceita `addBox(..., Set<Direction>)` (CubeListBuilder.java:52).

**Cubos visíveis na forma normal, sem acessórios** (contados nos .bbmodel):

| veículo | cubos visíveis |
|---|---|
| hatch | 82 |
| ônibus | 277 |
| locomotiva | 192 |
| vagão do metrô | 183 |

O maior arquivo tem 1.662 elementos (metrô); as formas de amassado escondidas não custam desenho.

**Textura** (UV de caixa):
- Cada cubo reserva duas faixas: 2w×d e 2(d+w)×h (amassados.py:1072-1079). Na largura 512, uma chapa comprida passa de no máximo 256 px, ou seja, 16 m. O empacotador recusa o cubo maior que a largura (amassados.py:1115-1116).
- Medido nos PNG hoje: **118,4 MB** (31 tipos, RGBA, sem mipmap).
- A sobra sobre a área de fora, medida: locomotiva 2,6×, metrô 3,3×, ônibus 7,3×.

**Desenho no 1.20.1** (lab/fonte_mc.py):
- O CarroRenderer pede `shouldRenderOffScreen` = true e 128 blocos (CarroRenderer.java:175-183).
- O BE que pede isso entra nas **duas** listas (ChunkRenderDispatcher.java:655-657). O LevelRenderer desenha as duas (LevelRenderer.java:1207-1244). Portanto **todo veículo numa seção visível é desenhado 2× por quadro**.
- A lista global não passa pelo campo de visão: o que está atrás da câmera também é desenhado.
- A distância conta do meio do bloco do meio (BlockEntityRenderer.java:22-24). A luz é a do bloco do meio (BlockEntityRenderDispatcher.java:86).
- Não existe caixa de desenho por BE no 1.20.1 (`getRenderBoundingBox`: 0 ocorrências; é do Forge).
- Cada troca de passada fecha o lote: são 3 a 4 chamadas de desenho por veículo (MultiBufferSource.java:43-48).
- A correção já existe e não é usada pelos carros: a `GuardaDoQuadro` das Ruínas desenha uma vez por quadro e corta pelo frustum do Fabric (WorldRenderContext.java:111). O client dos carros já enxerga o client das Ruínas (mods/carros/build.gradle:11). O 09-os-carros.md:361-362 deixa isso pendente.

**Os pátios** (Aeroportos.java:208,212; PlantaDoAeroporto.java:1433-1452):

| | regional | internacional |
|---|---|---|
| largura da posição | 36 m | 48 m |
| fundo do pátio | 64 m (v 90→154) | 96 m (v 126→222) |
| barra de parada | 12 m antes do terminal | 12 m antes do terminal |

O `tamanho` de cada lugar é o vão de asa que cabe: pista 31/45, taxiway 15/21, fora da pista 30, hangar = menor lado − 4.

## 2. Um veículo gigante: o que quebra, em ordem

Referências de tamanho do mundo real (conhecimento geral, não medido aqui):

| avião | comprimento × envergadura |
|---|---|
| Cessna 172 | 8,3 × 11,0 m |
| ATR 72 | 27,2 × 27,1 m |
| A320 | 37,6 × 35,8 m, Ø 3,95 m |
| 767-300 | 54,9 × 47,6 m |
| A330-300 | 63,7 × 60,3 m, Ø 5,64 m |
| 777-300ER | 73,9 × 64,8 m |

1. **A colisão.** A caixa da largura inteira a partir do chão faz de um A320 um bloco maciço de 36×38×12 m. E o assento (que usa o retângulo largura×altura) assenta o avião pela ponta da asa. Isso quebra no primeiro avião. É preciso caixas explícitas e a pose sem assento.
2. **O ALCANCE.** Fórmula: ⌈meia diagonal⌉ + 1, ou seja, 28 para 40×36 e 44 para 60×60. Consequências:
   - a janela do NoAeroporto passa de 38² para 104² blocos (7,5×);
   - o `acharMestre` passa a varrer até 25 ou 49 chunks e calcula a Pegada de cada veículo no caminho;
   - o TrensTest:134 cai.
3. **A textura.** Nenhuma chapa passa de 16 m. Estimativa (área de fora × 256 texels/m² × 3 de sobra × 8 PNG com vidro ou 5 sem): **um** A330 inteiro dá ~45 MB, sem os amassados; um A320, ~17 MB. Cada comprimento ou variante é um modelo inteiro novo.
4. **A Pegada por chunk.** O `colocar` calcula a Pegada inteira em cada chunk que o avião toca (Estacionar.java:117). São 2.500 a 3.600 colunas × 16 retas × ~30 caixas, em 16 a 25 chunks: estimativa de 0,3 a 0,9 s por avião na geração.
5. **O desenho.**
   - Funciona até 128 blocos contados do meio, mas a asa aparece de uma vez a ~98 m.
   - Ele vai para a lista global sempre; fora dela, sumiria quando a seção 16³ do meio saísse da tela.
   - Sem frustum, desenhado 2×, e a luz de um bloco para 60 m.
6. **A destruição.** Um modelo só não espalha peças: cada estado destruído seria outro modelo, com outra textura.

## 3. As alternativas

| critério | (a) gigante | (b) seções-veículo | (c) blocos | (d) casco em blocos + veículos |
|---|---|---|---|---|
| visual (o dono julga por fotos) | liso e detalhado | igual a (a); as juntas viram as costuras reais da fuselagem | voxel de 1 m, ou blocos curvos só em X/Z | junta bloco/modelo com luz diferente (AO × sombreado de entidade) |
| pose livre (trem quebrado, peça girada) | sim | sim, por seção | não: rumo de 90 em 90°, sem inclinar | o casco não |
| variedade (cores, modelos) | cor/cor2 de graça; cada modelo novo custa o modelo inteiro | combinatória: nº de tonéis (comprimentos tipo A319/320/321), nariz, cauda, motor, winglet; libré na pintura 2 | cor por propriedade do bloco | mista |
| amassado/ferrugem | o sistema atual, mas uma ficha por avião | o sistema atual por seção (grau ±1 em cada uma); queimado = cor fuligem + ferrugem 3 + sem vidro, memória zero | variantes de bloco e buracos | mista |
| destruição, peças espalhadas | não | de graça: as seções deslocadas/giradas (o precedente da Sanfona, do TRUQUE solto, do contêiner caído) | furos e entulho, sem peça girada | o casco só como entulho |
| memória (estimativa, sem amassados) | A320 ~17 MB, A330 ~45 MB, por modelo | teco-teco ~3,7 (medido no hatch); turboélice ~5; A320 ~10; A330 ~16-20 (tonel, asa, motor e profundor compartilhados) | < 1 MB | baixa |
| desenho (8 aviões + destroços) | ~60 mil vértices por A320 (2,3 ônibus); 4 chamadas | os mesmos vértices; ~4 chamadas por seção (~500-700 no pátio); corte fino por seção | malha do chunk: o mais barato, visto a toda a distância | médio |
| colisão | precisa caixas novas | caixas por seção: anda-se na asa e no teto; por baixo onde o fundo ≥ 1,5 m; sem interior | exata, interior oco | mista |
| ALCANCE e chunks | 28/44 | **fica 11**; janelas e busca não mudam | não se aplica | o casco não se aplica |
| contrato do 12-os-aeroportos.md:525-527 ("os aviões são veículos do mod dos carros") | cumpre | cumpre | quebra | em parte |

Mais duas observações:
- **Sobre (c):** o dono pediu "trabalhar como se fosse um jogo, não apenas Minecraft" (01-capitulo-1-ambientacao.md:337) e reprovou a escala de brinquedo da escada. Isso pesa contra o voxel.
- **Também avaliei (e), as entidades de exibição do 1.20.1:** não têm colisão, não aceitam cor por instância e geram sincronização por entidade. Descartada.

## 4. Recomendação: (b), e o que muda

**Seções** (proposta do agente). Cada uma com diagonal 3D ≤ 20 m, para o ALCANCE ficar 11 em qualquer pose:

| família | seções |
|---|---|
| teco-teco | 1 seção (ALCANCE 8) |
| turboélice | nariz, 2-3 tonéis, cauda, asa e motor |
| corredor único | nariz, 3-5 tonéis de 6 m, caixa da asa, cauda, deriva, profundor, 2 painéis de asa por lado, 2 motores, 3 trens: ~16-18 BEs |
| widebody | a deriva (9-10 m de alto) e os profundores separados da cauda; 3 painéis de asa por lado: ~22-30 BEs |

Os dois lados do profundor e da asa são o mesmo tipo, com o lado escolhido pelo bit de acessório e a caixa de UV compartilhada (`uv_chave`). Não usar espelho por escala: o `PoseStack.scale` com um eixo só negativo vira as normais (PoseStack.java:30-46).

**Mudanças no mod Carros:**
1. **Ficha:**
   - `Categoria.AVIAO`, com peso 0 na Mistura;
   - `.caixas(px[][], bit)` explícitas, tiradas do modelo pelo `lab/tipos_java.py`; a Pegada já serve;
   - o ALCANCE do AVIAO pela diagonal 3D;
   - um teste com rumo × **inclinação** × rolagem: o atual (TrensTest.java:287-302) não varia a inclinação.
2. **Pose:**
   - `Apoio.LIVRE`, sem assento;
   - uma classe `Quadro` que compõe a pose do avião com o deslocamento da seção e decompõe em Y·X·Z (o rumo, a inclinação e a rolagem do Carro), já que qualquer giro cabe nessa ordem, fora a inclinação de ±90°;
   - o teste: os anéis de duas seções vizinhas coincidem (< 0,01 px) em poses compostas, conferido pela conta do jogo (a lição do modelo invertido e a do sinal num lugar só).
3. **CarroBlockEntity:** tag `grupo` com o centro do avião.
4. **CarroRenderer** (as três primeiras servem a todos os veículos):
   - ligar a `GuardaDoQuadro` e medir antes e depois;
   - `shouldRender` pela distância do centro do grupo, ~192 para avião, para o avião inteiro aparecer junto;
   - a luz do centro do grupo;
   - as faces visíveis só para os tipos novos: o gerador escreve `texture: null` nas faces "nada" e de área zero, e o carregador passa o `Set<Direction>`. Atenção à troca de X/Y. Isso corta ~metade dos vértices de um casco feito de chapas;
   - opcional: grupos `perto_*` (interior, poltronas) escondidos além de ~48 m.
5. **O lugar:** uma classe nova (sal 0xCA77_0013 em diante), conta pura, lendo `lugaresDeAviao()` e guardando pela semente do aeroporto.
   - Os estados: inteiro; danificado (trem dobrado, motor caído, porta aberta); partido (fuselagem quebrada numa junta); destruído (seções espalhadas numa linha, como a Sanfona).
   - O NoAeroporto passa a ler a porta de verdade, trocando MEIA_FUSELAGEM e PORTA_ATRAS_DO_NARIZ (NoAeroporto.java:67-68).
   - O Estacionar põe os aviões antes dos veículos do pátio.
   - A `Trens.Caixa` não tem altura: com ela, a escada embaixo da asa "encostaria". Precisa de uma caixa com faixa de y.
   - As caixas de colisão das seções não se sobrepõem (a raiz da asa para na pele da fuselagem). Assim, quebrar um bloco tira só aquela seção e não abre buraco na vizinha.
   - O chão queimado (`concreto_queimado` das Ruínas) e os detritos miúdos em blocos são escritos pelo gancho DEPOIS. A ordem de leitura continua: as Ruínas não leem os Carros.
6. **O gerador:**
   - `lab/veiculos/_aviao.py`: o casco em duas versões para comparar (em degraus, como vagao_tanque.py:6,50, ou placas giradas de 16-24 faces); os cones; o painel de asa com a planta recortada em alfa (o cutout já usado na lona rasgada); a nacele; os trens;
   - a ruptura nas pontas das seções como uma forma a mais;
   - o modo "avião montado" no `previa_carros.py`.

## 5. Riscos e a fatia vertical

O protótipo é um corredor único completo, posto por um comando do `/dd` nos estados inteiro, partido e destruído. O que medir:
- **Memória:** a soma dos PNG da família, contra a estimativa de ~10 MB.
- **Desenho:** a seção "blockentities" do perfilador (LevelRenderer.java:1205) e o FPS com 8 aviões e 3 destroços, com e sem a guarda.
- **Visual:** fotos a 10, 40 e 120 m, de dia e no fim da tarde, ao lado da escada. Casco em degraus contra placas giradas (facetado). Juntas sem fresta nem pisca, também com inclinação −4° e rolagem 8°.
- **Distância e luz:** o avião aparece inteiro de uma vez; a luz não dá degrau entre seções na sombra do terminal.
- **Colisão:** andar na asa e por baixo da fuselagem; quebrar um bloco da asa (só aquela seção sai, sem PARTE órfã); `temMeio` em todas as poses; a ordem dos chunks embaralhada dá o mesmo avião.
- **Asa em alfa:** como o cutout fica sem mipmap visto de longe.

## 6. Para o dono decidir (trava de coerência)

1. **A memória de hoje:** medi 118,4 MB nos PNG (31 tipos), e o 09-os-carros.md:540 diz 118,5. Os ~115,8 MB do pedido são de antes dos veículos de serviço (09-os-carros.md:329). Vale a medida. **O M4A2 precisa de um orçamento:** proponho ~50 MB, o que leva o total a ~165-170 MB.
2. **As posições do internacional têm 48 m**, e um widebody de 60-65 m (A330/777/747) invade 6-8 m de cada vizinha. Cabe a classe 767 (47,6 m). Opções:
   - posições alternadas, sem mexer nas Ruínas;
   - alargar as posições (mexe na PlantaDoAeroporto);
   - internacional só até a classe 767.

   A posição regional de 36 m recebe o A320 com 0,1 m de folga de cada lado.
3. **A escada alcança de 2,51 a 3,79 m** (NoAeroporto.java:59,65). Serve ao corredor único. A porta de um widebody fica a ~4,6-5,4 m (referência real, a confirmar), então ele pede as pontes de embarque ou uma escada mais alta.
4. **Fora do pedido, mas pesa no M4A2:**
   - Hoje todo veículo visível é desenhado 2× por quadro, e os de trás também. A guarda resolve.
   - O comentário em ParteDoCarro.java:74-76 diz "no máximo 4 chunks". Com o alcance 11, a janela de 23 blocos toca até 3 chunks por eixo, ou seja, 9.

## Arquivos
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\client\java\com\devilsden\carros\client\CarroRenderer.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\client\java\com\devilsden\carros\client\ModeloDoCarro.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\TipoDeCarro.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Pegada.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Postura.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Estacionar.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\NoAeroporto.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\bloco\ParteDoCarro.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\client\java\com\devilsden\ruinas\client\GuardaDoQuadro.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\povoado\Aeroportos.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDoAeroporto.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\lab\amassados.py
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\lab\gera_carros.py