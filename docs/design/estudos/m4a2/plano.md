# Plano do M4A2: os aviões

Data: 08/10/2026. Este plano junta os três estudos. É proposta do agente, salvo o que cita código, doc ou o dono. Nada do projeto foi editado.

Os caminhos são relativos à raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`. Abreviações:
- **Mod Carros** (`mods\carros\src\main\java\com\devilsden\carros\`): TC TipoDeCarro, PO Postura, PG Pegada, EST Estacionar, NA NoAeroporto, TR Trens, CBE bloco\CarroBlockEntity, PdC bloco\ParteDoCarro.
- **Cliente** (`mods\carros\src\client\java\com\devilsden\carros\client\`): CR CarroRenderer, MdC ModeloDoCarro.
- **Mod Ruínas** (`mods\ruinas\src\main\java\com\devilsden\ruinas\`): PA cidade\PlantaDoAeroporto, AE povoado\Aeroportos, PdA cidade\PrediosDoAeroporto.
- **GQ**: `mods\ruinas\src\client\...\GuardaDoQuadro.java`.

---

## 0. Resumo

- **Técnica:** o avião é uma montagem de seções. Cada seção é um veículo do mod Carros. Todo ponto de uma seção fica a no máximo 10 m da origem dela, então o ALCANCE continua 11 (TC:192). O teco-teco e o bimotor são uma seção só cada.
- **Núcleo do catálogo:** 6 famílias e cerca de 35 tipos de seção.

  | categoria do dono | famílias |
  |---|---|
  | intermunicipal | teco_teco, bimotor, turboelice_regional |
  | nacional | jato_regional, jato_medio |
  | internacional | jato_largo, mais o jato_medio |

  O comprimento muda com o número de tonéis, sem custo de textura. A ponta da asa muda o modelo. As pinturas usam a "pintura 2 com variantes".
- **Decadência:** a ferrugem 1 a 3 é o sistema dos veículos. Os amassados são por zona em cada seção. A destruição tem quatro graus, D0 a D3, mais o fogo. As peças espalhadas são as próprias seções, mais 8 tipos de peça solta e 2 blocos miúdos.
- **Quantos:** cerca de 5,7 aviões por aeroporto regional e 6,8 por internacional, ou seja, uns 180 por mundo de 98 × 98 km.
- **Orçamento de textura:** até 56 MB no núcleo; peço 60 MB ao dono. Hoje são 118,4 MB.
- **Desenho:** ligar a GuardaDoQuadro em todos os veículos.
- **Partes:** a vem primeiro. Depois b, c, d, e1 e e2 correm em paralelo, e então a integração. As partes f e g só entram se o dono quiser.

## 1. Divergências achadas (trava de coerência)

| tema | uma versão | a outra | o que vale |
|---|---|---|---|
| memória de textura | o pedido diz ~115,8 MB | medi 118,4 MB hoje nos cabeçalhos dos 31 PNG; o 09-os-carros.md:540 diz 118,5 | a medida. O 115,8 é de antes dos veículos de serviço (09:329) |
| a largura do pátio é "a real, para caber o avião 1:1" (12:114) | vale até 47,7 m de envergadura no internacional (posição de 48) e 35,7 m no regional (posição de 36), já com a FOLGA de 0,3 | um widebody de 60 m invade de 6 a 8 m cada vizinha | pergunta P2 ao dono |
| PdC:74-76 diz "no máximo 4 chunks" | com alcance 11, a janela tem 23 blocos e toca até 3 chunks por eixo, ou seja, 9 | — | corrigir o comentário na parte a |
| comprimento livre na posição | estudo B: o 777-300ER só cabe nas pontas, contando até vPatio0 | o código (`patio()`, PA:592-595) aceita v > vTaxi + meiaTaxi | vale o código (detalhe abaixo) |
| alcance | estudo C: ≤ 14 | estudo A: 11 | 11. A fórmula conta só o retângulo (TC:297-304) e o teste TrensTest:286-300 confere a pose real |
| cor da ferrugem | estudo C: a "ferrugem" do alumínio é a oxidação branca | a regra do dono é "da mesma forma que temos nos veículos" | a do dono: a laranja dos veículos, com o metal à mostra e o "giz" só como acento |
| graus de destruição | estudo B usa G0 a G3, estudo C usa G0 a G5 | — | unificados em D0 a D3 + fogo (seção 4) |

**O comprimento livre medido pelo código.** Do nariz até o começo do pátio, menos 1 m:

| aeroporto | onde o nariz para | comprimento livre |
|---|---|---|
| regional sem pontes | v = 142 | 61 m |
| regional com pontes | v = 130 | 49 m |
| internacional, na frente do terminal | v = 198 (PA:720; NA:298-307) | 82 m |
| internacional, as 2 posições das pontas (só com 7 ou 8 posições) | v = 210 | 94 m |

Tudo cabe no comprimento. A cauda passa por cima da linha de rolagem (v = 88 e 124); num lugar em ruínas, isso vale.

## 2. A técnica

### 2.1 Por que a montagem de seções (a alternativa b)

**O que quebra com o avião inteiro num veículo só:**
- **A colisão:** cada trecho do perfil vira uma caixa da largura inteira, a partir do chão (TC:522). Um A320 viraria um bloco maciço de 36 × 38 × 12.
- **O assento:** encosta o ponto mais baixo da seção girada no chão (PO:132, 148). Num avião, isso assenta pela ponta da asa.
- **O alcance:** sobe para 28 a 51.
- **A textura:** nenhuma chapa passa de 16 m no empacotador (amassados.py:1113). Um A330 custaria uns 45 MB.
- **A destruição:** um modelo só não espalha peças.

**O que a montagem ganha:**
- a mesma arte serve ao avião inteiro e ao destroço, com a mesma pintura;
- o tonel repetido é um tipo só, então o comprimento sai de graça;
- a pose livre por seção;
- o ALCANCE, as janelas de busca e o `acharMestre` (PdC:78) ficam como estão.

**O que fica de fora:**
- o avião em blocos: o dono quer "jogo, não apenas Minecraft" e reprovou a escada em escala de brinquedo;
- as entidades de exibição: não têm colisão nem cor por veículo.

### 2.2 O que muda no código (parte M4A2a)

1. **A categoria nova.** `Categoria.AVIAO` entra no fim do enum (TC:167):
   - `daRua()` é falso, então o peso na Mistura é 0;
   - `Ficha.caixas(int[][] px)` dá as caixas da colisão explícitas, cada uma com o bit de acessório opcional, e `caixas()` (TC:486) devolve essas caixas no AVIAO;
   - a regra do tamanho: todo canto de cubo e de caixa a no máximo 10,0 m em 3D da origem da seção. Assim o `alcanceDoEnum` continua 11, e o TrensTest:134 trava esse valor.
2. **A pose sem assento.** No AVIAO, `Postura.aplicar` (PO:127-133) não faz o assento: `mover(0, 0, 0)`. A pose fica rígida: rumo, inclinação e rolagem em volta da origem. A Pegada e o desenho seguem juntos, porque os dois chamam o `aplicar`.
3. **A montagem sem decompor ângulos.**
   - Todas as seções de um grupo rígido (o avião inteiro, ou a metade do avião partido) dividem o rumo, a inclinação e a rolagem do grupo.
   - A posição de cada seção é P + M·o, com M a `Postura.Matriz` do grupo e o o deslocamento da seção, no espaço do gerador.
   - Um giro a mais em volta do eixo do avião só soma na rolagem, porque o Z é o último giro (PO:133). É o caso do diedro e do lado direito, que é o esquerdo girado 180°.
   - Por isso a decomposição em Y·X·Z do estudo A não faz falta. Os destroços soltos ganham uma pose própria no mundo.
4. **O espelho.** A asa e o profundor da direita são o mesmo tipo da esquerda, com a rolagem + 180°:
   - a pose é uma rotação de verdade, então a luz e a normal ficam certas;
   - não se usa `scale` negativo, que vira as normais (estudo A, PoseStack:30-46);
   - o que não é simétrico (o winglet, as carenagens de baixo da asa) ganha dois grupos de acessório, "_cima" e "_baixo", escolhidos pelo lado.
5. **A emenda das seções.**
   - A ponta de cada seção que encosta na vizinha não tem tampa: a face fica como "nada".
   - Uma **cinta de emenda** (o anel de chapa 0,3 px para fora) cobre a junta. Ela esconde a fresta do arredondamento e evita faces no mesmo plano (lição duas-faces-no-mesmo-plano-piscam).
   - A ponta rasgada é uma forma de amassado das zonas da frente e de trás.
6. **CarroBlockEntity:** a tag opcional "grupo" guarda o centro do avião em relação ao bloco. A entrada fica `guardar(c, mecanismo, grupo)`.
7. **CarroRenderer:**
   - **a guarda para todos os veículos:** ligar a GQ, com a caixa no mundo igual ao bloco do meio ± ALCANCE. Hoje cada veículo de uma seção visível é desenhado duas vezes por quadro, e os de trás também (CR:176-183; o javadoc da GQ). Medir o antes e o depois;
   - **a distância:** `shouldRender` (BlockEntityRenderer:22-24) conta a partir do centro do grupo, com 256 blocos para o AVIAO e 128 para os outros. O avião aparece inteiro de uma vez;
   - **a luz:** lida no centro do grupo, um pouco acima dele, com `LevelRenderer.getLightColor` (o precedente é CancelaRenderer:135). Liga só se a foto mostrar degrau de luz entre seções;
   - **a pintura 2 com variantes:** `<tipo>_pintura2_<k>.png`, com o k nos bits 24 a 27 do `extras` (a constante e a conta ficam só no TipoDeCarro).
8. **ModeloDoCarro:**
   - lê `"texture": null` e passa o `Set<Direction>` para o `addBox` (o 1.20.1 aceita: CubeListBuilder:52; conferido no `lab/fonte_mc.py`);
   - atenção à troca de X e Y do modelo: o "east" do gerador vira WEST, e o "up" vira DOWN. Um teste puro trava isso;
   - os grupos `perto_*` (o interior, as poltronas) ficam escondidos a mais de 48 m.
9. **O gerador:**
   - o `gera_carros.py:1074` escreve `texture: null` nas faces "nada" e nas de área zero, **só nos tipos AVIAO**, para os 31 tipos de hoje saírem byte a byte iguais;
   - `lab/veiculos/_aviao.py` tem os moldes: o tonel em placas giradas e o tonel em degraus (o do vagao_tanque.py), para o dono comparar; o cone; o painel de asa com a planta recortada em alfa (o recorte da lona rasgada); a nacele; os trens; a cinta; as rupturas;
   - o `tipos_java.py` escreve as caixas e a ficha da família;
   - o `previa_carros.py --montado FAMILIA` desenha o avião montado.
10. **O mundo:**
    - o `Estacionar.colocar` (EST:116) vira público, com o grupo;
    - o bloco do meio entra na célula livre mais baixa da coluna do meio ou numa PARTE de outro veículo (EST:132), o que já serve às seções que se tocam.

### 2.3 Planos B

| se falhar | o que fazer |
|---|---|
| fresta ou degrau de luz entre as seções | a seção "chefe" (o tonel da asa) desenha o avião inteiro, a partir da lista das seções na ficha dela; as outras só têm colisão. Junto, as seções de uma família passam a dividir as mesmas texturas, e a pintura de todas sai de uma vez |
| chamadas de desenho demais (passar de ~600 na vista mais cheia) | o mesmo desenho pela "chefe" |
| seções demais | subir o ALCANCE para 15. O `acharMestre` continua em até 9 chunks, mas as janelas do NoAeroporto, do Composicoes e do VagoesDoMetro crescem 36%. Medir antes |
| o queimado de custo zero não convence nas fotos | uma camada `_queimado.png` por tipo (+1 PNG, cerca de 12% a mais). ⛑ 08/10/2026, a revisão do desgaste: usado, a `<tipo>_ferrugem_5.png` em um quarto da resolução (~1% a mais) |

## 3. O catálogo de modelos

As medidas reais servem só de referência. No jogo não há marca, nome, matrícula, letra, bandeira nem emblema. Os números "~" são de memória dos estudos e se conferem no manual do fabricante antes de modelar. A escala é 1 bloco = 1 m (12:114; as constantes NA:59-68 batem com o manual da Airbus do A320, estudo B).

### 3.1 As famílias

| categoria | família (id) | referência C × E × A (m) | seções (blocos-mestre) | tipos de seção | variação de modelo | textura (teto) |
|---|---|---|---|---|---|---|
| intermunicipal | `teco_teco` | Cessna 172 ~8,3 × 11,0 × 2,7 | 1 | 1 | trem triciclo ou bequilha (parado com o nariz ~10° para cima); carenagem das rodas; asa de lona rasgada; hélice de 2 ou 3 pás; porta aberta | 4 MB |
| intermunicipal | `bimotor` | Baron ~9,1 × 11,5 × 3,0 | 1 | 1 | pontas, naceles, porta | 4 MB |
| intermunicipal | `turboelice_regional` | ATR 72 27,17 × 27,05 × 7,65; ATR 42 22,7 | 8 a 9: nariz, 1 ou 2 tonéis, tonel da asa alta (as carenagens do trem), cauda em T, asa ×2, motor ×2 (hélice de 6 pás inteira, torta ou sem) | 6 | 2 comprimentos; porta de trás com a escada embutida | 7 MB |
| nacional | `jato_regional` | E175 31,7 × 26,0 × 9,7; E190 36,2 | 13 a 14: nariz, 2 ou 3 tonéis, tonel da asa, cauda, deriva, profundor ×2, asa ×2, motor ×2 | 8 | 2 comprimentos; escada embutida na porta 1 (50% das abertas) | 9 MB |
| nacional e internacional | `jato_medio` (**a fatia vertical**) | A320 37,57 × 34,10 (35,80 com a ponta) × 11,2; Ø 3,95; soleira 3,38 a 3,48 | 13 a 15 | 9 (+1 com o segundo motor) | curto 31,7 / médio 37,6 / longo 43,5 (1, 2 ou 3 tonéis); ponta lisa ou curvada; 2 motores (opcional) | 12 MB |
| internacional | `jato_largo` | 767-300 54,9 × 47,6; A330 63,7 × 60,3; Ø ~5,6 | 17 a 19: nariz, 3 a 5 tonéis, tonel da asa (os truques de 4 rodas), cauda, deriva, profundor ×2, 3 painéis de asa por lado, motor ×2 | 10 | 3 comprimentos (~55, 61 e 68); ponta da asa curta (envergadura 47,6) ou longa (60,3) | 16 MB |
| só se sobrar orçamento | `teco_teco_asa_baixa` (PA-28) | — | 1 | — | — | 4 MB |
| só se sobrar orçamento | `jato_de_cauda` (CRJ ou ERJ-145) | — | — | — | — | 7 MB |
| só se sobrar orçamento | `quadrimotor` (747, com a corcova) | — | — | — | — | 9 MB |
| só se sobrar orçamento | cargueiro (o tonel sem janelas, com a porta de carga) | — | — | — | — | 2 a 3 MB por família |

As peças soltas (a parte e2), comuns a todas as famílias:
- **8 tipos PECA:** a roda (pneu, pneu murcho ou só o aro, pelo campo rodas), a perna do trem (corredor único e o truque do widebody), a fileira de 3 poltronas, o contêiner de porão, o painel de chapa, a porta (com o escorregador como acessório) e o escombro do teto do hangar. Teto: 4 MB.
- **2 blocos:** a mala e a chapa retorcida.

**Soma do núcleo:** 4 + 4 + 7 + 9 + 12 + 16 + 4 = **56 MB**, e o total vai a ~174 MB.

### 3.2 As seções da fatia (`jato_medio`, A320 médio)

Cada seção tem a origem no meio dela e cabe numa esfera de 10 m.

| seção | medida | o que tem |
|---|---|---|
| `aviao_jm_nariz` | 7,0 m (112 px), Ø 63 px | a cabine com o vidro em 3 estados, a porta 1E (o grupo `porta_esquerda`; soleira a 3,4 m e ~6,0 m atrás do nariz, NA:59, 68), o trem do nariz, o escorregador como acessório |
| `aviao_jm_tonel` (×1 a 3) | 5,9 m (94 px) | janelas a cada 8 px (11 por lado) |
| `aviao_jm_tonel_asa` | 6,0 m | a caixa da asa, a carenagem da barriga, o trem principal (2 × 2 rodas), as saídas de cima da asa. É a "chefe" do grupo |
| `aviao_jm_cauda` | 12,8 m | o cone que sobe, a porta de trás, o cone da unidade auxiliar |
| `aviao_jm_deriva` | 5,9 m acima da fuselagem; corda de 5,5 a 2,0; flecha de 35° | a origem fica no meio da deriva, ~8,6 m acima do chão |
| `aviao_jm_profundor` (×2, espelhado) | 5,2 × 3,5 a 1,4 m; diedro de 6° | — |
| `aviao_jm_asa_int` (×2) | da fuselagem a 8,5 m; corda de 6,0 a 4,3 | o apoio do motor; as carenagens de baixo em "_cima" e "_baixo" |
| `aviao_jm_asa_ext` (×2) | de 8,5 a 17,05 m | o aileron; a ponta curvada (`sharklet_cima`/`_baixo`, +0,85 m) |
| `aviao_jm_motor` (×2) | nacele Ø 2,4 × 4,4 m, com o pilone | as carenagens são acessórios |

### 3.3 As pinturas (sem palavras)

**A mecânica.** A cor 1 é o corpo (`cor`, a pintura). A cor 2 é o acento (`cor2`). Cada tipo de seção com padrão tem os PNG da pintura 2 em variantes:

| onde | padrões |
|---|---|
| a deriva | 6: inteira, faixa larga, diagonal, três faixas, ponta, dividida em pé |
| o nariz, os tonéis e a cauda | 3: a faixa das janelas, a dupla abaixo das janelas, a baixa larga com a barriga |
| a nacele | 1 |
| a variante 0 | sem a passada da pintura 2 |

A asa fica sempre cinza-alumínio, com o bordo de ataque em metal. As pinturas custam de 2 a 3 MB por família de jato, já dentro do teto. O teco-teco e o bimotor têm 4 padrões numa textura pequena.

**Os esquemas** (as tabelas do estudo B, seção 6; as cores de `Pinturas.java:33-46` e 70-77, desbotadas pelo `Pinturas.tom`):

| grupo | quantos | quem usa |
|---|---|---|
| companhia local L1 a L10 | 10 | a cor 2 é a cor do ônibus da cidade (`Pinturas.CIDADE`) |
| nacionais NA1 a NA8 | 8 | o mundo escolhe 3 ou 4, pela semente do mundo |
| internacionais IN1 a IN12 | 12 | o mundo escolhe 5 ou 6 |
| arrendado | — | todo branco, a nacele cinza; 8% |
| cargueiros | 4 | — |
| particulares | 12 | só o teto-teco e o bimotor: branco com faixa 55, colorido 30, amarelo-teco 0xC8A23A só na bequilha 10, metal 5 |

**Quem escolhe:**
- no regional: a local da cidade 55%, as nacionais 30%, o arrendado 8%, a local de outra cidade 7%;
- no internacional: as internacionais 50%, as nacionais 35%, o arrendado 8%, a local 7%.

**Na arte:** as cores vivas caem no tom mais desbotado em 60% das vezes. O cinza escurece na barriga. Nenhuma combinação lembra de cara uma companhia real.

## 4. Ferrugem, amassados e destruição

### 4.1 A ferrugem e o desgaste da ficha

> ⛑ 08/10/2026, depois das fotos do M4A2a (o dono: "Mais fina e menos"): a ferrugem do avião parado (D0 e D1) é ponto, linha e
> escorrido, não mancha; a pesada é uma camada própria, a do destroço (D2 e D3: a ferrugem 4), e o fogo usa o queimado (a ferrugem 5,
> `PinturasDeAviao.ferrugem(grau, fogo, q)` = `QUEIMADO`: a fuligem numa camada própria, com a regra dela, o fogo sobe; desde a
> revisão do desgaste, não mais a camada do destroço tingida), por cima da cor desbotada pelo calor (`PinturasDeAviao.queimada` na
> cor e na cor 2), não a cor de fuligem com a ferrugem 3. Quem escolhe: o D0 e o D1 20/40/40, o D2 muita 30% e destroço 70%, o D3 o
> destroço. A regra, para todas as famílias: `docs/arquitetura/13-os-avioes.md`, "O desgaste". O texto abaixo é o do plano.

**A ferrugem**, "da mesma forma que temos nos veículos": as 3 camadas e o mesmo gerador (a `propensao` e os escorridos). O laranja fica no aço (o trem, as rodas, os pilones, as dobradiças) e na área pintada. Há também o metal à mostra onde a tinta saiu (os bordos de ataque, em volta das janelas, a barriga) e a fuligem atrás dos motores.

| estado | pouca / média / muita |
|---|---|
| D0 e D1 | 20 / 40 / 40, o grau g do avião |
| D2 | 10 / 40 / 50 |
| D3 e fogo | sempre muita |

- Os tonéis, os painéis de asa e os motores ficam em g em 70% das vezes e em g ± 1 em 30%. O nariz e a cauda ficam sempre em g.
  ⛑ 08/10/2026 (o desgaste refeito): a variação g ± 1 só vale entre 1 e 3 (a pouca, a média e a muita do parado: o 3 + 1 fica 3, o 1
  − 1 fica 1) e nunca move o 4 (o destroço) nem o 5 (o queimado): somada ao código, levaria a muita ao destroço e o destroço ao
  queimado.
- **O vidro:** o da cabine fica inteiro em 20%, trincado em 45% e sem em 35% (como os de serviço, NA:536). Cada tonel segue o estado do avião em 60% das vezes. No D2 em diante, sem vidro em 70%.
- **Os pneus:** com pneu 45%, murcho (só o aro) 45%, sem as rodas 10%.
- **O que falta ou está aberto**, como acessório e nunca em todos: as carenagens do motor, as tampas, a porta do porão, a porta 1 aberta (30%) ou faltando, e o escorregador murcho (8% das portas abertas).

### 4.2 Os amassados por seção

O `Amassado` continua o mesmo: 3 bits por zona. Os índices ficam em `AmassadoDoAviao.java` e no FORMAS do `amassados.py`, e um teste trava os dois.

| seção | frente | traseira | teto | lados |
|---|---|---|---|---|
| nariz | radome rachado; radome arrancado (o prato do radar); nariz amassado embaixo; cabine estourada; a tomada "b" | ruptura (a ponta rasgada) | coroa afundada | mossa, raspado |
| tonel e tonel da asa | ruptura | ruptura | afundado (o teto do hangar); sem a coroa (o queimado, as cavernas à mostra) | mossa, raspado, rasgo com as cavernas |
| cauda | ruptura | cone arrancado; toque de cauda (a barriga raspada) | — | mossa, raspado |
| deriva | bordo amassado | leme caído | topo partido | — |
| asa e profundor | bordo de ataque amassado | flap ou aileron pendurado; flap faltando | — | lado esquerdo: a raiz rasgada (a asa solta); lado direito: a ponta arrancada ou torta |
| motor | bocal amassado; sem a carenagem (o fan à mostra); pás tortas | escape amassado | pilone torto | carenagem aberta, carenagem faltando |

O avião parado: 80% sem nenhum amassado, 14% uma zona leve, 4% duas, 2% uma pesada antiga. Os veículos parados usam 82/13/3/2.

### 4.3 A destruição

O que cada grau muda no código:

| grau | o que é | como se faz |
|---|---|---|
| **D0 parado** | o avião inteiro, só com o desgaste | só a ficha das seções |
| **D1 avariado** | um trem quebrado: o nariz no chão (−4 a −6°) ou um principal (rolagem de 5 a 10°, a nacele ou a ponta da asa no chão); ou sentado na cauda (+8 a 12°) | o grupo `trem_quebrado` do nariz ou do tonel da asa, e a pose pelos 3 apoios (abaixo). Ou o motor caído ao lado: a seção do motor sai da montagem e ganha pose própria. Ou a ponta da asa no chão. Mais de 1 a 3 peças soltas perto (roda, porta, painel) |
| **D2 partido** | a fuselagem em 2 ou 3 grupos rígidos, partidos nas juntas | cada grupo desliza de 1 a 8 m e gira de 5 a 35°; ruptura nas pontas; de barriga (sem trem); os motores ao longo do sulco; às vezes uma asa solta ao lado; de 4 a 12 peças soltas e blocos miúdos |
| **D3 destroçado** | o campo de destroços: cada seção sozinha ao longo do caminho, no t de 0 a 1 do estudo C, seção 5.2 | sulco e painéis em 0 a 0,15; motores e pernas em 0,15 a 0,45; asas em 0,35 a 0,7; cauda em 0,6 a 0,85, de pé em 60%; a fuselagem em 0,7 a 1. O espalhamento de lado é σ = 3 + 0,08·d. De 12 a 30 peças soltas (no máximo 30) e de 30 a 90 blocos miúdos |
| **o fogo** (modificador do D2 e do D3, e do parado perto de uma explosão do terminal) | as seções a até R (10 a 25 m) do centro do fogo, que fica no tonel da asa | ⛑ 08/10/2026 (o desgaste refeito e a revisão): `PinturasDeAviao.ferrugem(grau, fogo, q)` = `QUEIMADO` (a fuligem na camada 5, com a regra dela) e `PinturasDeAviao.queimada` na cor e na cor 2 (não mais a fuligem 0x2E2C2A com a ferrugem 3: a `PinturasDeAviao.FULIGEM` saiu). O texto do plano: a cor e a cor 2 em fuligem 0x2E2C2A, ferrugem 3, sem vidro, a forma "sem a coroa" em 50% dos tonéis; o chão: `concreto_queimado` no pavimento e o bloco novo `chao_queimado` na terra. Custo zero de textura; o plano B é a camada `_queimado` (⛑ 08/10/2026, a revisão: o plano B foi usado, a camada 5, `<tipo>_ferrugem_5.png`, em um quarto da resolução: 0,11 MB no jato_medio) |

**A pose pelos 3 apoios** (o estudo C, seção 2.5):
- a ficha da família lista os apoios: a roda do nariz, as duas principais, o radome, o fundo das naceles, as pontas das asas, o cone de cauda e a barriga;
- a cena escolhe 3 apoios, e a conta acha a inclinação (de −8° a +15°) e a rolagem (±12°) que encostam os três no chão;
- se outro ponto ficar abaixo do chão, a conta troca o apoio;
- o pneu murcho baixa o apoio em 0,3 m;
- as peças soltas usam o `Trens.Chao.apoiar`: vão de no máximo 0,85 (TR:454).

## 5. As cenas

Por aeroporto, as chances de D2 para cima se multiplicam por (1,5 − estado), com o estado de 0,2 a 0,7 (PA:298).

**Quantos aviões e de que família:**

| lugar | regional | internacional |
|---|---|---|
| POSICAO | a lotação do aeroporto é sorteada uma vez, de 20 a 85%; turboelice_regional 40, jato_regional 30, jato_medio 30 (curto 30 / médio 55 / longo 15) | lotação de 30 a 95%; jato_medio 40 (25/50/25), jato_regional 12, turboelice_regional 3, jato_largo 45 (ponta curta 55 / longa 45) |
| HANGAR (≥ 24 × 24) | 50%: teco-tecos (2 a 4 juntos) 30, bimotor 20, turboelice_regional 30, jato_regional 20 (meio para fora, só com o portão aberto ou meio descido) | 50%: jato_medio 35, jato_regional 25, turboelice_regional 20, bimotor ou teco-teco 20 |
| AVIACAO_GERAL (lugar novo: um na frente de cada hangarzinho; 40% dos regionais têm de 4 a 8) | 55%: um avião pequeno amarrado na frente (teco_teco 65, bimotor 35). Ele não cabe dentro: o hangarzinho tem 10 × 10 por dentro | — |
| TAXIWAY | 40% (em 25% deles, um segundo na fila) | 40% |
| PISTA | 30% | 30% |
| FORA_DA_PISTA | 20% | 20% |
| ACIDENTE (registro novo da planta) | 30% dos aeroportos | 40% |

**Em que estado:**

| lugar | D0 | D1 | D2 | D3 | fogo e notas |
|---|---|---|---|---|---|
| posição | 70 | 25 | 5 | 0 | fogo em 5%, e em 50% se uma explosão do terminal fica a ≤ 15 do nariz (PA:723). Extras: o caminhão-tanque de hoje debaixo da asa direita (8%), a porta caída ao pé da porta aberta (8%) |
| hangar | 60 | 30 | 10 | 0 | no hangar desabado (30%, PA:826), sempre "esmagado": D1 ou D2, o teto da fuselagem afundado, a deriva partida e de 2 a 4 escombros por cima |
| aviação geral | 60 | 30 | 10 | 0 | o D2 é o virado pelo vento ou o capotado de nariz |
| taxiway | 40 | 40 | 20 | 0 | — |
| pista | 0 | 30 | 40 | 30 | se o avião encosta numa cratera da fileira (9 a 15% dos aeroportos, pelo Monte Carlo do estudo C), vira D3 "atingido", espalhado em volta da cratera |
| fora da pista | 0 | 0 | 50 | 50 | fogo em 40%; o nariz enterrado na terra, de −4 a −6° |
| acidente: saída pelo fim da pista (35%) | — | 50 | 50 | — | rompe a cerca e para até 60 m além dela |
| acidente: queda antes da pista (25%) | — | — | — | sempre | fogo em 60% |
| acidente: na pista (40%) | — | — | 50 | 50 | começa na cratera em 50% dos aeroportos com a fileira |

O porte no acidente: no regional, jato médio ou regional 60% e turbo-hélice 40%; no internacional, jato largo 50% e jato médio 50%.

**Contagens esperadas** (a simulação do estudo C): **5,7 aviões por regional e 6,8 por internacional**, uns 80 a 100 blocos-mestre de avião por aeroporto, ~180 aviões por mundo. Nada de avião em lote, rua ou estacionamento.

**Fora do aeroporto (só com o sim do dono; perguntas P3 e P4):**
- **parte f:** H1, a queda na linha de aproximação (15% dos aeroportos, de 400 a 3.000 m da cabeceira); H2, a queda no ermo, numa grade de 8.192 com 13% (~1 a cada 516 km²);
- **parte g:** a pista de terra com teco-tecos perto das cidades sem aeroporto.

## 6. Ordem de leitura e pontos de integração

### 6.1 Quem lê quem

| nível | quem | lê |
|---|---|---|
| 0 e 1 | os povoados, a ferrovia | — |
| 1,5 | o sítio | os níveis 0 e 1 |
| 2 | a PlantaDoAeroporto | os níveis abaixo; nunca lê os Carros |
| 3 | **Avioes** (novo, no mod Carros) | a planta (os lugares, os acidentes, as crateras, a mobília pelo `objetosEm` com a altura, PA:1420; o `firmeEmH`, PA:1356) e os Volumes dos hangares (`rodovias.volume`, Rodovias:477, como as paleteiras) |
| 3' | **NoAeroporto** | a planta e o Avioes. O Avioes nunca lê o NoAeroporto |

### 6.2 Dentro da planta

A ordem é a de PA:274-283, com dois passos novos:
pistaETaxi → predios → ruas → planejarCrateras → **planejarAcidente** → mobilia (lê o acidente: as luzes forçadas a quebrada, caída ou sumida; o rombo na cerca) → deitar → planejarLugares (pula o que cai no acidente e acrescenta AVIACAO_GERAL).

### 6.3 No chunk

O `ChaoDoAeroporto.aplainar` ganha o corredor do acidente até 60 m além da cerca. A cerca do regional fica a lp/2 + 64 e a do internacional a lp/2 + 96, então o corredor cabe no alcance da planta (lp/2 + aproximação, AE:276).

No gancho DEPOIS, a ordem fica: Frota… → Composicoes → VagoesDoMetro → **Avioes** → NoAeroporto → Paleteiras → **os blocos miúdos por último**.

### 6.4 Os pontos de integração

- **`lugaresDeAviao()`** (PA:331, 1433-1458): o Avioes só lê a lista.
  - A parte a acrescenta `Onde.AVIACAO_GERAL` no fim do enum. É seguro, porque o NA filtra pela POSICAO (NA:250).
  - Acrescenta também o record `Acidente` (o tipo, o primeiro toque, a direção, o comprimento, a meia largura, o centro e o raio do fogo, o porte, a cratera de origem) e `acidentes()`, vazio até a e1 o preencher.
- **A escada na porta de verdade:**
  - o NA passa a ler o avião da posição: a porta 1E (a distância do nariz, a soleira na pose e a meia largura) sai da ficha da família e troca o MEIA_FUSELAGEM e o PORTA_ATRAS_DO_NARIZ (NA:67-68);
  - a escada só vai na porta se a soleira ficar entre 2,51 e 3,79 m (NA:59-65; `lancaPara`). Isso pega o jato_medio (a 3,4 m, lança de 8,26°);
  - os de escada embutida (turboelice_regional, jato_regional) e os widebodies (soleira de ~4,6 a 5,4 m) só têm a escada parada;
  - na posição vazia, só a escada parada;
  - a fila de bagagem pode passar debaixo da asa, mas nunca debaixo da fuselagem: isso pede a caixa com a altura.
- **A colisão entre veículos:**
  - a `CaixaAlta` nova é a `Trens.Caixa` (TR:229) mais a faixa de y. Dois objetos se cruzam se as caixas no chão se cruzam com a FOLGA de 0,3 **e** as alturas se sobrepõem;
  - o `Patio.cabe` do NA (NA:208) recebe as caixas do avião;
  - a vizinhança das posições sai dessa conta: se a variante com a ponta da asa não cabe, o Avioes tenta a sem ponta, depois a família menor, depois deixa vazio;
  - a Frota nunca encosta num avião, porque o avião fica longe das ruas (o `pertoDeRua` + 4) e dos lotes, e a rodovia fica a 112 ou mais da cerca (AE).
- **Estacionar:**
  - o laço do Avioes vem antes do NA (EST:67);
  - cada seção passa pelo `colocar`: o bloco do meio na célula livre mais baixa ou numa PARTE, e os pedaços só no ar;
  - quebrar uma seção tira só aquela seção (pergunta P5).
- **A divisa dos chunks:**
  - tudo é calculado uma vez por aeroporto, pela semente, e guardado num LRU de 256 ("get, calcular fora, putIfAbsent", NA:173-188);
  - cada chunk escreve só as células dele;
  - toda seção passa no `temMeio` (PG:76): a montada não desliza, porque o modelo garante a célula; a peça solta desliza até meio bloco (`comMeio`, NA:505).
- **Os sorteios:**
  - os sais novos ficam no mod Carros: 0xCA77_0013 (as cenas), 0x0014 (a ficha e a pintura de cada seção), 0x0015 (os destroços), 0x0016 (a aviação geral);
  - os canais novos das Ruínas vão de 1358 a 1365, registrados na `Aeroportos.CANAIS`;
  - a sequência de hoje não muda: só mudam as luzes e a cerca onde há acidente.

## 7. Orçamentos

### 7.1 Textura

Hoje são 118,4 MB (31 tipos, RGBA, sem mipmap, medidos em 08/10/2026).

| parte | teto |
|---|---|
| M4A2a (jato_medio) | 12 MB |
| M4A2b (teco_teco, bimotor, turboelice_regional) | 15 MB |
| M4A2c (jato_regional) | 9 MB |
| M4A2d (jato_largo) | 16 MB |
| M4A2e2 (peças soltas e blocos) | 4 MB |
| **soma** | **56 MB**, total ~174 MB |

Cada parte mede a soma dos PNG dela antes de dar por pronta. Os opcionais só entram se a medida deixar espaço dentro dos 60 MB.

Os cortes, em ordem:
1. o PNG único de detalhes em tudo o que não tem vidro;
2. a altura da textura em múltiplo de 16;
3. as peças iguais dividindo a caixa de UV;
4. o lado escolhido por rotação, não por geometria duplicada;
5. menos variantes de pintura 2 nos tonéis.

### 7.2 Desenho

Metas medidas na vitrine com 8 aviões e 3 destroços e no pátio internacional, com e sem a guarda:
- de 3 a 4 chamadas de desenho por seção;
- no máximo ~600 chamadas na vista mais cheia;
- no máximo ~35 mil vértices por jato médio, já sem as faces "nada" (o estudo A mediu de 26 a 43% de faces desperdiçadas nos trens);
- a seção "blockentities" do perfilador (F3) em até 4 ms por quadro;
- pelo menos 85% do FPS sem aviões;
- e o FPS do engarrafamento da rodovia antes e depois da guarda.

### 7.3 Geração

- a conta do Avioes em até 150 ms por aeroporto, uma vez só;
- no máximo 5 ms a mais por chunk do aeroporto;
- o ALCANCE e o `acharMestre` sem mudança.

## 8. As partes (com as fronteiras de arquivo)

### 8.1 A ordem

**a** primeiro e sozinha. Depois **b, c, d, e1 e e2 em paralelo**. A integração junta na ordem e1 → e2 → b → c → d. Por fim f e g, se o dono quiser.

### 8.2 Como evitar conflito no merge

- **TipoDeCarro:** a parte a deixa no fim do enum cinco blocos de âncora (`// --- M4A2b ---`, c, d, e2), separados por linhas que ninguém mexe. Cada parte só escreve no seu bloco.
- **`FamiliasDeAviao.java`:** a mesma regra, uma linha por família.
- **TrensTest:** a parte a reescreve o `osDeAntesFicamNoLugarEOsNovosVemDepois` (TrensTest:116-135). Os 31 tipos de hoje ficam fixos, e depois deles só AVIAO ou PECA, sem contar. Assim nenhuma parte depois mexe nesse teste.
- **Docs:** cada parte escreve só a sua seção do novo `docs/arquitetura/13-os-avioes.md` (a parte a cria o esqueleto). Só a integração mexe no 00-mapa, no 09, no 12, no roteiro e na memória.

### 8.3 As partes

**M4A2a: a base técnica e a fatia vertical (jato_medio)**
- **Arquivos:**
  - **Java do Carros (já existem):** TC (AVIAO, caixas, âncoras), PO, CBE, EST (o `colocar` público com o grupo), PdC (o comentário dos 9 chunks);
  - **Java do Carros (novos):** `Montagem.java`, `FamiliaDeAviao.java`, `FamiliasDeAviao.java`, `FamiliaJatoMedio.java` (gerado), `CaixaAlta.java`, `AmassadoDoAviao.java`, `PinturasDeAviao.java`;
  - **cliente:** CR, MdC, `ModelosDosCarros.java`;
  - **Ruínas:** só o stub, o `Acidente`, `acidentes()` e `Onde.AVIACAO_GERAL` no PA;
  - **dev:** `VitrineDosAvioes.java` e uma linha no DevilsDenDev;
  - **lab:** `_aviao.py`, os 9 `aviao_jm_*.py`, `gera_carros.py`, `amassados.py`, `tipos_java.py`, `previa_carros.py`.
- **Testes (`AvioesBaseTest`):**
  - todo tipo AVIAO a no máximo 10 m em 3D, e as células no ALCANCE em 24 rumos × rolagem {0, ±8, ±90, 180} × inclinação {−10, 0, 15};
  - o `temMeio` nessas poses;
  - as juntas vizinhas a menos de 0,01 px pela conta do jogo (S·R·S), também com −4° de inclinação e 8° de rolagem;
  - o espelho: a planta da asa direita é o reflexo da esquerda (menos de 0,01 px) e encosta no tonel da asa;
  - 0 faces pintadas no mesmo plano entre seções (a busca do TrensTest);
  - as caixas das seções vizinhas sem cruzar;
  - o AVIAO sem assento;
  - o mapa das faces da troca X/Y;
  - `lancaPara(soleira)` dá a porta do jato_medio.
- **Fotos:** `/dd aviao vitrine jato_medio`, com os 3 comprimentos, com e sem a ponta, D0, nariz no chão, partido em 2, destroçado e com fogo, ao lado da escada. A 10, 40 e 120 m, de dia e no fim da tarde. Casco em placas contra casco em degraus. O FPS e o "blockentities" com e sem a guarda, na vitrine e num engarrafamento. Roteiro: `mods/dev/roteiros/m4a2a-fatia.txt`.
- **Pronto quando:** `gradlew.bat build` passa no carros e no ruinas; a textura fica em até 12 MB; o `t_docs` passa.

**M4A2b: intermunicipal**
- **Arquivos:** `lab/veiculos/aviao_tt.py`, `aviao_bm.py`, `aviao_tr_*.py`; a âncora b do TC; `FamiliasIntermunicipais.java` (gerado); `IntermunicipalTest.java`; a seção b do 13.
- **Testes:**
  - as medidas contra a referência, com tolerância de 3%;
  - os 3 apoios a menos de 0,05 bloco do chão (a bequilha com o nariz de 9 a 12° para cima);
  - a porta de trás do ATR com a escada embutida;
  - a hélice inteira, torta ou sem;
  - a textura em até 15 MB.
- **Fotos:** `/dd aviao vitrine intermunicipal`, roteiro `m4a2b`.

**M4A2c: nacional** (`aviao_jr_*.py`; o segundo motor do jm é opcional)
- **Arquivos:** os `.py` acima; a âncora c; `FamiliasNacionais.java`; `NacionalTest`.
- **Testes:** as medidas; os comprimentos; a escada embutida; a textura em até 9 MB.
- **Fotos:** `/dd aviao vitrine nacional`.

**M4A2d: internacional** (`aviao_jl_*.py`)
- **Arquivos:** os `.py` acima; a âncora d; `FamiliasInternacionais.java`; `InternacionalTest`.
- **Testes:**
  - os truques de 4 rodas no chão;
  - as 2 pontas: 47,6 m ±1% e 60,3 m ±1%;
  - a regra da vizinhança (dois de 47,6 m lado a lado nas posições de 48);
  - a textura em até 16 MB.
- **Fotos:** `/dd aviao vitrine internacional`.

**M4A2e1: a planta (Ruínas)**
- **Arquivos:** PA (`planejarAcidente`, as luzes, a cerca, o sulco e a fuligem na `superficie`, os lugares da aviação geral), AE (os canais 1358 a 1365), `ChaoDoAeroporto.java` (o corredor), `BlocosDoAeroporto` (o `chao_queimado`), `lab/gera_texturas.py` (a semente 9921), `lab/gera_aeroporto.py`.
- **Testes (PlantaDoAeroportoTest e AeroportosTest):**
  - em 400 aeroportos sintéticos, os acidentes a 30 e 40% (±3);
  - o corredor fora dos lotes e das ruas e no máximo 60 além da cerca;
  - as luzes do caminho quebradas e o rombo na cerca;
  - um lugar de aviação geral por hangarzinho, no chão livre;
  - a CANAIS sem par repetido;
  - a ordem dos chunks igual.
- **Fotos:** `/dd aeroporto ir acidente` (o tipo novo no IrNoAeroporto).

**M4A2e2: as cenas (Carros)**
- **Arquivos:** `Avioes.java` (novo), NA, EST (o laço do Avioes e os blocos miúdos), a âncora e2 do TC (8 PECA), `lab/veiculos/peca_*.py`, `BlocosCarros.java` e o novo `lab/gera_destrocos.py` (a mala e a chapa), o dev `IrNoAviao.java` (`/dd aviao ir|contar`).
- **Testes (`AvioesTest` e o `NoAeroportoTest` medido de novo):**
  - as contagens contra as chances, por lugar e por classe;
  - nada flutua: os apoios a menos de 0,05 bloco e as peças com vão de no máximo 0,85;
  - nada encosta: a CaixaAlta com 0,3; nada em lote, rua ou mobília alta;
  - a ordem dos chunks;
  - a variedade: nenhuma cena com mais de 35%; a cauda de pé em ~60% dos D3; pintura e estado repetidos no mesmo aeroporto só até o esperado;
  - a plataforma da escada a menos de 0,05 m da soleira;
  - o custo em ms por aeroporto.
  - O código já deixa a e2 rodar só com o jato_medio. Os testes servem para qualquer família registrada.
- **Fotos:** `/dd aviao ir posicao|hangar|aviacao_geral|taxiway|pista|fora|acidente|atingido|esmagado|fogo`, num mundo novo de semente 20261003, com 2 aeroportos de cada classe. Roteiro `m4a2e-cenas.txt`.

**A integração**
- juntar na ordem e1 → e2 → b → c → d;
- `python lab/gera_carros.py`;
- `gradlew.bat build` no carros, no ruinas e no dev;
- medir a soma dos PNG e o FPS;
- `python lab/t_docs.py`;
- atualizar os docs (o 13 no mapa, o 09, o 12 com o "Medido", o roteiro) e a memória, mais o `backup_memoria.py`;
- rodar os roteiros e montar as pranchas para o dono.

**M4A2f e M4A2g:** só com o sim do dono (P3 e P4).
- **f:** `QuedasDoMundo` (nível 2: lê só os sítios) e `ChaoDaQueda`, um passo no `Estrada.place` logo depois do `ChaoDoAeroporto.aplainar`.
- **g:** o aeródromo de terra.

## 9. Perguntas ao dono

Só as que mudam o resultado. Cada uma vem com a minha recomendação.

1. **P1, o orçamento de textura.** Hoje são 118,4 MB. O núcleo pede até 56 MB a mais; peço um teto de 60 MB, o que leva o total a ~178 MB. Recomendo **60 MB**. Os modelos extras (o teco-teco de asa baixa, o jato de cauda, o quadrimotor, o cargueiro) só entram se a medida deixar espaço.
2. **P2, o widebody de 60 m nas posições de 48 m.** As opções:
   - (a) a posição vizinha fica vazia ou recebe um avião que caiba, sem mexer nas Ruínas;
   - (b) alargar as posições do internacional, o que aumenta o pátio em 85 a 136 m;
   - (c) só widebodies de até 47,6 m de envergadura.

   Recomendo **(a)**.
3. **P3, aviões caídos fora do aeroporto.** H1 na linha de aproximação (15% dos aeroportos) e H2 no ermo (~1 a cada 516 km²). Recomendo **sim, como a parte f**, depois das fotos dos aeroportos.
4. **P4, a taxa de 20% e os teco-tecos fora dos aeroportos.** Recomendo **manter os 20% já aprovados**: dá ~180 aviões por mundo, a mesma ordem dos trens. Para o voo intermunicipal chegar às cidades sem aeroporto, proponho uma **pista de terra** com 1 a 3 teco-tecos e um hangarzinho (parte g), só se o dono quiser. Sem ela, os teco-tecos ficam nos hangares e na aviação geral dos aeroportos.
5. **P5, quebrar um pedaço do avião.** Recomendo **quebrar só aquela seção**: depois, no M4c, cada seção solta a sucata dela, e o que ficar sem apoio fica parado, como as árvores. A outra opção é quebrar o avião inteiro, o que pede procurar o grupo em até ~40 blocos.

As notas de cada estudo estão no seu próprio texto. Os scripts de conta dos estudos estão no scratchpad: `C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\scripts\avioes.py`, `crateras_mc.py` e `contagem.py`.