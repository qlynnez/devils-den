**Estudo M4A2: os tipos de avião por categoria do dono, medidas reais e variedade (08/10/2026; só leitura, nada do projeto foi editado)**

Tudo o que segue é proposta do agente, salvo o que cita código ou doc. Os caminhos são relativos a `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`.

## 0. Resumo

- **A escala é 1:1** (1 bloco = 1 m) e o código já espera isso:
  - `docs/arquitetura/12-os-aeroportos.md:114` diz que a largura da pista é a real "para caber o avião 1:1 do M4A2", e a linha 287 diz que 1 bloco é 1 metro.
  - As constantes da escada (`mods/carros/.../NoAeroporto.java:59-68`) batem com o manual de planejamento de aeroporto da Airbus para o A320: plataforma a 3,4 m contra a soleira da porta 1 de 3,381 a 3,482 m; meia fuselagem de 2,0 m contra 3,95/2 = 1,975 m.
- **Proponho 15 modelos em 11 famílias**, de 2 a 4 por categoria. O núcleo para fazer primeiro são 8 modelos (seção 8).
- **O que não cabe nas posições de 48 m do internacional:** todo widebody acima de 47,7 m de envergadura (A330, 787, 777, 747, MD-11). O 767 sem winglet (47,57 m) é o maior que cabe com vizinho igual.
  - Solução sem mexer nas Ruínas: o vizinho fica vazio ou recebe um avião com até ~31 m de envergadura.
- **Os 777-300ER (73,9 m) só cabem nas posições das pontas**, e só em internacionais de 7 ou 8 posições. Nas outras, o nariz para em +24 e sobram 71 m de pátio (seção 2).
- **A textura é o gargalo:**
  - os 19 modelos a 16 texels/m somariam ~230 MB;
  - o núcleo de 8, com os cortes propostos, fica em ~33 a 59 MB.
  - Hoje o total medido nos PNG é **118,4 MB**, não os 115,8 da tarefa (seção 9). O orçamento é decisão do dono.
- **A escada do pátio só serve aos aviões de soleira entre 2,51 e 3,79 m:** o tipo 737, o A320/A321 e o 757. Não serve aos widebodies (4,1 a 5,4 m) nem aos jatos regionais E-Jet (~2,0 a 2,3 m).

## 1. O que o código já oferece

| fato | valor | onde |
|---|---|---|
| quem tem aeroporto | raio ≥ 492 (~20,4%); internacional a partir de 506 | `ruinas/.../povoado/Aeroportos.java:50,52` |
| regional | 3 a 5 posições de 36 m (1/3 cada); pista 576-704 × 31; taxiway com eixo em v=72, largura 15 + 3 | `Aeroportos.java:207-208`; doc 12:104-112 |
| internacional | 5 a 8 posições de 48 m (25% cada); pista 832-992 × 45; taxiway com eixo em v=104, largura 21 + 4 | `Aeroportos.java:211-212` |
| meio das posições | u0 + 16 + L·i + L/2; da posição da ponta até a beira do pátio sobram 34 m (regional) e 40 m (internacional) | `PlantaDoAeroporto.java:673` |
| lugar de avião | `Lugar(x, z, rumo, tamanho, onde)`; onde = POSICAO, HANGAR, PISTA, TAXIWAY ou FORA_DA_PISTA | `PlantaDoAeroporto.java:121,127,331,1433-1460` |
| tamanho de cada lugar | posição 36/48; hangar = min(w,d) − 4; pista 31/45; taxiway 15/21; fora da pista 30 (em v = −41/−50, nariz a 45°) | `PlantaDoAeroporto.java:1437-1452` |
| onde o nariz para | na barra de parada (vTerminal0 − 12) ou 4 m antes do lote do terminal com a faixa das pontes (tv0 = vTerminal1 − corpo + 1 − 20) | `NoAeroporto.java:298-307`; `PlantaDoAeroporto.java:720` |
| hangares | regional 40 × 32 (1 ou 2); internacional 48-64 × 40-48 (2 a 4); altura round(0,35·vão) + 0..3, entre 5 e 22 m; no arco, parede de 4 a 6 m | `PlantaDoAeroporto.java:753-757`; `PrediosDoAeroporto.java:304-308` |
| hangarzinhos | 12 × 12, de 4 a 8, em 40% dos regionais; não entram nos lugares de avião (exigem ≥ 24) | `PlantaDoAeroporto.java:766-769,1440` |
| pontes de embarque | corredor no andar de cima (y = ALTURA_DO_ANDAR = 4), com 14 a 20 de comprimento | `PrediosDoAeroporto.java:219,233-238`; `Predio.java:14` |
| escada do pátio | plataforma de 2,51 a 3,79 m (lança de 0 a 12°); MEIA_FUSELAGEM 2,0; PORTA_ATRAS_DO_NARIZ 6,0 | `NoAeroporto.java:59-70`; doc 12:405 |
| alcance do veículo | meia diagonal do maior tipo do enum + 1 (hoje 11, a locomotiva) | `TipoDeCarro.java:192,296-304` |
| distância de desenho | 128 blocos | `CarroRenderer.java:181-182` |
| passadas de tinta | pintura (cor), pintura 2 (cor 2), detalhes do vidro ×3, ferrugem ×3: 8 PNG | `CarroRenderer.java:17-23`; `Carro.java:30` |

**Comprimento livre na posição** (do nariz até o fim do pátio / até a linha de rolagem / até a beira da taxiway):

| aeroporto | nariz (a partir do meio) | até o fim do pátio | até a linha | até a taxiway |
|---|---|---|---|---|
| regional sem pontes (60%) | +20 | **51 m** | 54 | 60 |
| regional com pontes (40%) | +8 | **39 m** | 42 | 48 |
| internacional, posições na frente do terminal | +24 | **71 m** | 74 | 80 |
| internacional, as 2 posições das pontas (só com 7 ou 8 posições) | +36 | **83 m** | 86 | 92 |

Fiz a conta das pontas com o lt do terminal (`PlantaDoAeroporto.java:714`): com 5 ou 6 posições, o lote cobre todas; com 7 ou 8, as duas das pontas ficam livres.

## 2. As famílias por categoria

Os tipos reais servem só de referência de medida. No jogo não há marca nem nome real. Os ids seguem o português sem acento.

O que significa a coluna "fonte":
- **(AC)**: manual de planejamento da Airbus para o A320 (06/2024), lido em 08/10/2026.
- **(ATR)**: página de operador e PlaneFYI, lidas em 08/10/2026.
- **~**: dado público de memória do agente. Conferir no manual de planejamento de aeroporto do fabricante (ACAP da Boeing, APM da Embraer) antes de modelar.

### INTERMUNICIPAL (voos de até 1 hora; o "teco-teco")

| id proposto | referência | C × env × alt (m) | fuselagem | asa | motores | trem | soleira / embarque | janelas por lado | fonte |
|---|---|---|---|---|---|---|---|---|---|
| `teco_teco` | Cessna 172 | 8,3 × 11,0 × 2,7 | ~1,1 × 1,45 | alta, com escora | 1 a pistão, hélice de 2 pás na frente (Ø ~1,9) | triciclo fixo (carenagem nas rodas em 50%) | ~0,5 (degrau); sem escada | 2 + vidro de trás | ~ |
| `teco_teco_bequilha` (o clássico) | Piper Cub / Paulistinha | 6,8 × 10,7 × 2,0 | ~0,8 × 1,2 | alta, com escora; asa de **tecido** | 1 a pistão, 2 pás | convencional (bequilha): parado com o nariz ~10° para cima | ~0,6; meia-porta à direita | 2 | ~ |
| `monomotor` | Piper PA-28 | 7,3 × 10,7 × 2,2 | ~1,1 × 1,3 | baixa | 1 a pistão, 2 pás | triciclo fixo | ~0,6 pela raiz da asa (porta à direita) | 3 | ~ |
| `bimotor` | Beech Baron 58 | 9,1 × 11,5 × 3,0 | ~1,25 × 1,45 | baixa | 2 a pistão nas asas, 3 pás | triciclo retrátil | ~0,7 pela asa | 4 | ~ |
| `turboelice` | Bandeirante (EMB-110) | 15,1 × 15,3 × 4,9 | ~1,7 | baixa | 2 turboélices nas asas, 3 pás | triciclo retrátil (o principal na nacele) | ~1,0; porta atrás, à esquerda | ~8 | ~ |
| `turboelice_asa_alta` (opcional) | Twin Otter | 15,8 × 19,8 × 5,9 | ~1,6 | alta, com escora | 2 turboélices | triciclo fixo | ~0,9 | ~8 | ~ |
| `turboelice_regional` | ATR 72-600 | **27,17 × 27,05 × 7,65** | ~2,87 (cabine de 2,57) | alta, cauda em T | 2 turboélices de 6 pás (Ø ~3,9) | triciclo retrátil (o principal nas carenagens da fuselagem) | ~1,3 a 1,4; porta de passageiros **atrás** à esquerda, com escada embutida; porta de carga na frente | ~18-22 | (ATR) e ~ |
| `turboelice_regional_curto` | ATR 42 | 22,7 × 24,6 × 7,6 | idem | idem | idem | idem | idem | ~14 | ~ |

### NACIONAL

| id | referência | C × env × alt | fuselagem | asa e cauda | motores | trem | soleira da porta 1 / distância do nariz | janelas por lado | fonte |
|---|---|---|---|---|---|---|---|---|---|
| `jato_de_cauda` | CRJ200 / ERJ-145 | 26,8 × 21,2 × 6,2 | 2,69 | baixa, cauda em T | 2 turbofans na traseira | retrátil | ~1,5-1,7; escada embutida na porta / ~3,5 | ~18-20 | ~ |
| `jato_regional` | E175 (e E190 como versão longa) | 31,7 × 26,0 × 9,7 (E190: 36,2 × 28,7 × 10,6) | 3,0 de largura × 3,35 de altura (a "bolha dupla") | baixa | 2 turbofans sob a asa | retrátil | ~2,0-2,3 (abaixo do mínimo da escada, 2,51) / ~4 | ~24-30 | ~ |
| `jato_medio` | A320 / 737-800 | **37,57 × 34,10 (35,80 com as pontas) × 11,2** (737: 39,5 × 34,3/35,8 × 12,5) | **3,95** (737: 3,76) | baixa | 2 turbofans sob a asa | retrátil, 2 rodas por perna | **3,38-3,48** (A320) / ~2,6-2,8 (737) / ~6 | ~38-44 (passo ~0,53) | (AC) e ~ |
| `jato_medio_longo` | A321 | 44,5 × 34,1/35,8 × 11,2 | 3,95 | idem | idem | idem | ~3,4-3,5 / ~6 | ~48-54 | ~ |

### INTERNACIONAL

| id | referência | C × env × alt | fuselagem | motores e trem | soleira da porta 1 / distância do nariz | janelas por lado | fonte |
|---|---|---|---|---|---|---|---|
| `jato_estreito_longo` (raro) | 757-200 | 47,3 × 38,1 (41,1 com winglet) × 13,6 | 3,76 | 2 turbofans; trem alto | ~3,7 / ~5,5 | ~45-50 | ~ |
| `jato_largo` | 767-300ER | 54,9 × **47,6** (50,9 com winglet) × 15,9 | 5,03 | 2 turbofans grandes; 4 rodas por perna | ~4,1 / ~7 | ~45-50 | ~ |
| `jato_largo_longo` | A330-300 / 787-9 | 63,7 × 60,3 × 16,8 | 5,64 | 2 turbofans; 4 rodas por perna | ~4,6-4,8 / ~8-9 | ~55-60 | ~ |
| `jato_grande` | 777-300ER (o 777-200ER, 63,7 × 60,9, fica no meio do pátio) | **73,9 × 64,8 × 18,5** | 6,2 | 2 motores enormes (nacele Ø ~3,9 × 7,3); **6 rodas por perna** | ~5,0-5,3 / ~9 | ~60-70 | ~ |
| `quadrimotor` | 747-400 | 70,7 × 64,4 × 19,4 | 6,5 (8,1 com a **corcova** do andar de cima) | 4 sob a asa; 4 pernas principais, 16 rodas | ~5,0-5,4 / ~10 | ~60 no andar principal + 10-14 em cima | ~ |
| `trirreator` (o velho, raro) | MD-11 / DC-10 | 61,6 × 52,0 × 17,6 | 6,0 | 2 sob a asa + 1 **na deriva**; 2 pernas + 1 central | ~4,9 / ~9 | ~50 | ~ |

**Janelas:** a contagem vem do passo e do comprimento da cabine (≈ 0,85 × cabine ÷ passo). O passo é ~0,51 a 0,53 m nos de corredor único e ~0,53 a 0,6 m nos widebodies. A arte deve seguir o passo, não a contagem. Deixar de 1 a 3 janelas cegas por lado, em lugares diferentes à esquerda e à direita (os aviões reais também têm).

## 3. Onde cada família cabe

A regra de vizinhança proposta: duas posições vizinhas cabem se meia envergadura A + meia envergadura B ≤ L − 0,3, onde 0,3 é a FOLGA de `NoAeroporto.java:94`. Isso dá 35,7 no regional e 47,7 no internacional.

| família | posição regional (36) | posição internacional (48) | hangar regional (interior ~38 × 30, alto 11-14, parede do arco 4-6) | hangar internacional (~46-62 × 38-46, alto 14-20) | pista / taxiway / fora |
|---|---|---|---|---|---|
| teco-tecos, monomotor, bimotor | sim (2 a 3 por posição) | sim | sim, 2 a 4 juntos | sim | sim |
| turboélice / asa alta | sim | sim | sim | sim | sim |
| turboelice_regional (27,05 × 27,17) | sim | sim | sim (justo no fundo) | sim | sim |
| jato_de_cauda | sim | sim | sim | sim | sim |
| jato_regional E175 / E190 | sim / sim | sim | não (31,7 > 30) | sim | sim |
| jato_medio | **sim com 34,1**; com 35,8 só ao lado de um avião de até 35,6 | sim | não | sim com d ≥ 40 (interior 38 ≥ 37,6, justo) | sim |
| jato_medio_longo (44,5) | só sem pontes (≤ 51) | sim | não | só com d = 48 | sim |
| 757 (47,3 × 38,1) | não (envergadura) | sim | não | não | sim |
| 767 (47,57) | não | **sim** (sem winglet) | não | não | sim |
| A330/787, 777-200, MD-11 | não | **com vizinho ≤ ~31-44 de envergadura ou vazio**; comprimento ≤ 71 (sim) | não | não | sim; na pista de 45 a asa passa por cima do acostamento (normal) |
| 777-300ER (73,9) | não | **só nas 2 posições das pontas** (83 m livres) | não | não | sim |
| 747-400 (70,7) | não | sim, ≤ 71 (com 0,3 de sobra); vizinho ≤ 31 | não | não | sim |

**Onde vão os que não cabem** (proposta, em ordem de preferência):
1. **Posição com os vizinhos vazios ou pequenos**: sem mudança nas Ruínas.
2. **Pista, taxiway, fora da pista**: os lugares que já existem. Valem para qualquer tamanho e são os de mais destruição.
3. **Pátio do galpão de carga** (70% dos internacionais): um cargueiro (versão sem janelas). A profundidade desse pátio precisa ser conferida na planta das alas.
4. **Pátio da aviação geral** (novo `Onde`, mudança nas Ruínas): na frente dos hangarzinhos e nas pontas do pátio regional, teco-tecos amarrados. ⚠ O hangarzinho de 12 × 12 tem interior de 10 × 10 e **não cabe nenhum teco-teco de referência** (172 com 11,0 m de envergadura; Cub com 10,7). Ou ele passa a 14 de largura, ou os aviões ficam na frente.
5. **Pátio remoto** (novo, mudança nas Ruínas), só se o dono quiser mais widebodies.
6. **Fora do aeroporto** (proposta para o dono): a **pista de terra** do aeródromo (400 a 600 × 18 a 23 m, 1 a 3 teco-tecos, 1 hangarzinho, a biruta) em vilas e metrópoles sem aeroporto. Põe o "intermunicipal" no mapa sem mexer na taxa de 20%.

## 4. A mistura por classe de aeroporto, e quantos aviões

| lugar | REGIONAL | INTERNACIONAL |
|---|---|---|
| posições ocupadas | 60% | 65% |
| tipo na posição | turboelice_regional (72 ou 42) 35 · jato_regional 22 · jato_de_cauda 13 · jato_medio 17 · jato_medio_longo 3 (só sem pontes) · turboelice 10 | jato_medio 30 · jato_medio_longo 8 · 757 4 · jato_regional 8 · jato_de_cauda 3 · turboelice_regional 2 · **jato_largo 15** · jato_largo_longo 11 · jato_grande 9 (o −300 só nas pontas) · quadrimotor 6 · trirreator 4 |
| hangar (lugar ocupado) | 70%: teco-tecos (2 a 4) 35 · bimotor 20 · turboélice 20 · ATR 15 · jato_de_cauda 10 | 60%: jato_medio 35 · jato_regional 25 · jato_de_cauda 15 · ATR 15 · bimotor ou teco-teco 10 |
| pista / taxiway / fora da pista | 40 / 30 / 35% (a frota da posição, mais teco-teco 20%) | 40 / 30 / 35% (inclui os widebodies) |
| aviação geral (novo) | nos 40% com hangarzinhos: 1 em cada 2 deles; teco_teco 45 · bequilha 20 · monomotor 20 · bimotor 15 | — |
| cargueiro | — | 50% dos aeroportos com galpão de carga |
| **média por aeroporto** | ≈ 2,4 + 2,1 + 1,2 + 1,05 ≈ **6,8** (de 2 a ~15; capacidade ~20) | ≈ 4,0 + 1,8 + 0,35 + 1,05 ≈ **7,2** (de 3 a ~14; capacidade ~16) |

No mundo: 226 aeroportos em 8 mundos (AeroportosTest, doc 12:367), ou seja ~28 por mundo de 98 × 98 km, metade de cada classe. Isso dá **~200 aviões por mundo**, a ordem de grandeza dos trens. A posição continua com as cenas do pátio (`NoAeroporto`); o avião entra primeiro, como pede doc 12:324-326.

## 5. A variação de modelo dentro da família (acessórios por bit, sem textura nova grande)

- **Pontas das asas:** nenhuma, sharklet/winglet (corredor único: 34,1 contra 35,8 m) ou blended (767).
- **Nacele:** duas formas (a de bocal curto e a de bocal longo); hélice de 2 ou 3 pás nos teco-tecos.
- **Teco-teco:** carenagem das rodas sim ou não; asa de tecido (a lona rasgada que o gerador já tem, com as nervuras aparecendo).
- **Cargueiro** (corredor único, 767, 747, MD-11): as janelas cobertas pela chapa e a porta de carga grande do lado esquerdo.
- **Comprimentos:** E175 ou E190; A320 ou A321. Cada comprimento é um tipo próprio (a cauda muda de lugar). A fuselagem do meio é feita de **2 ou 3 seções de barril que dividem a caixa de UV**, alternadas sem ordem fixa (A, B, A, C…): economiza textura sem repetir a ferrugem a cada 4 m.
- **Abertos e faltando:** a porta 1 aberta ou faltando (o campo porta já existe), **o escorregador de emergência murcho pendurado**, os porões abertos com malas, as carenagens dos motores abertas.

## 6. As pinturas sem palavras

Valem só cores e faixas: sem letra, número, matrícula, bandeira ("sem país", [[respostas-do-ajuste-m4a]]) nem emblema (nada de pássaro, estrela ou sol). Evitar combinações que lembrem de cara uma companhia real.

**A mecânica que cabe no que existe:**
- A cor 1 é o corpo (pintura) e a cor 2 é o acento (pintura 2).
- Uma **3ª cor sai das fixas, nos "detalhes" não tingidos**: branco-sujo 0xD8D6CE, preto 0x2E2F31, dourado ~0xB8963E, cinza 0x8A8D90 e metal 0xA9ABAD.
- A asa fica sempre em cinza-alumínio, com o bordo de ataque em metal (também nos detalhes).
- Os padrões são **decalques sobrepostos**, acessórios a 0,3 px da chapa, como os adesivos dos amassados. Os alternativos são exclusivos (um só por grupo).
- Os vidros também viram decalques. Com isso, os detalhes passam a 1 PNG em vez de 3, e o tipo tem **6 PNG em vez de 8 (−25%)**.

**Padrões:**

| grupo | opções |
|---|---|
| cauda (C) | C0 lisa · C1 inteira · C2 faixa horizontal larga · C3 diagonal (a metade de trás) · C4 três faixas diagonais (cor 2 / fixa / cor 2) · C5 ponta (o terço de cima) · C6 dividida em pé · C7 "que desce" (sai da deriva e desce pela traseira até a barriga) |
| faixa (F) | F0 nenhuma · F1 das janelas (fina) · F2 dupla abaixo das janelas (cor 2 e fixa) · F3 baixa larga · F4 nariz colorido até a porta 1 |
| barriga (B) | B0 corpo · B1 cinza · B2 cor 2 · B3 metal |
| nacele (N) | N0 corpo · N1 cor 2 · N2 metal |

**Os esquemas** (cores do `Pinturas.java:33-46` e `70-77`, já desbotadas):

| companhia local (regional; cor 2 = a cor do ônibus da cidade, `Pinturas.CIDADE`) | corpo | cor 2 | C | F | B | N | fixa |
|---|---|---|---|---|---|---|---|
| L1 | branco | 0x3E5E8E azul | C1 | F1 | B0 | N1 | — |
| L2 | branco | 0x4C7A4A verde | C3 | F3 | B1 | N0 | dourado |
| L3 | gelo 0xCEC6B0 | 0xA0402E tijolo | C6 | F2 | B0 | N0 | preto |
| L4 | branco | 0xC0743A laranja | C1 | F0 | B0 | N1 | — |
| L5 | branco | 0xC8A040 mostarda | C4 | F0 | B1 | N2 | preto |
| L6 | metal | 0x7E3036 vinho | C1 | F1 | B3 | N2 | — |
| L7 | 0x5A8AAE azul-claro | branco | C5 | F0 | B2 | N0 | — |
| L8 | cinza-claro 0xB8B8B3 | 0x4E8A80 turquesa | C1 | F3 | B0 | N1 | — |
| L9 | branco | 0x6A4E7C roxo | C2 | F4 | B0 | N0 | — |
| L10 | branco | 0x5A5E62 grafite | C7 | F0 | B2 | N1 | dourado |

| nacional (8; o mundo escolhe 3 ou 4 pela semente dele) | corpo / cor 2 / C F B N / fixa |
|---|---|
| NA1 | branco / marinho 0x2E4262 / C1 F0 B1 N1 / dourado |
| NA2 | branco / laranja-queimado 0xB0652F / C2 F3 B0 N0 |
| NA3 | azul 0x3F5C80 / branco / C5 F0 B2 N0 |
| NA4 | branco / grafite 0x5A5D60 / C3 F0 B0 N1 / dourado |
| NA5 | branco / verde-garrafa 0x3C5646 / C7 F0 B0 N1 |
| NA6 | branco / vinho 0x7A2A2C / C6 F1 B1 N0 / cinza |
| NA7 | gelo / café 0x6E4A32 / C4 F2 B0 N0 / dourado |
| NA8 | metal / azul desbotado 0x6884A0 / C1 F1 B3 N2 |

| internacional (12; o mundo escolhe 5 ou 6) | corpo / cor 2 / C F B N / fixa |
|---|---|
| IN1 | branco / azul 0x3F5C80 / C2 F0 B0 N1 |
| IN2 | branco / vermelho 0x8E3328 / C1 F0 B1 N1 |
| IN3 | branco / marinho 0x2E4262 / C1 F0 B2 N0 / dourado (filete na linha da barriga) |
| IN4 | perolado 0xB8B8B3 / verde 0x556B4A / C1 F1 B0 N2 |
| IN5 | branco / ocre 0xB0802E / C3 F3 B0 N0 / preto |
| IN6 | petróleo 0x2E5A62 / branco / C5 F0 B1 N0 |
| IN7 | branco / roxo 0x5E4870 / C6 F0 B0 N1 / dourado |
| IN8 | metal / vermelho queimado 0xA65038 / C1 F1 B3 N2 |
| IN9 | branco / turquesa 0x4E8A80 / C4 F1 B0 N0 / preto |
| IN10 | branco / preto / C2 F0 B0 N1 (nariz preto) |
| IN11 | gelo / musgo 0x3C5646 / C4 F2 B0 N0 / dourado |
| IN12 | branco / laranja 0xC47C44 / C7 F0 B2 N1 |

**Fora das companhias:**
- **Arrendado:** todo branco, nacele cinza (C0 F0 B0 N2), em 8 a 10% dos aviões.
- **Cargueiros (4):** branco com F3 cinza · cinza-claro com C1 azul · branco com C4 amarelo/preto/amarelo · metal com F1 vermelha.
- **Particulares (12, só nos pequenos):** branco com faixa reta, faixa que sobe para a cauda ou faixa dupla, em vermelho, marinho, verde, vinho, dourado com preto, preto ou laranja de alta visibilidade (leme e pontas das asas listrados); corpo vermelho, azul ou creme com a barriga branca; metal com cauda azul; **amarelo-teco 0xC8A23A com faixa preta, só na bequilha**. Pesos: branco com faixa 55, colorido 30, amarelo-teco 10, metal 5.

**Como se escolhe:**
- No regional: a companhia local da cidade 55%, as nacionais 30%, arrendado 8%, a local de outra cidade 7%.
- No internacional: as internacionais 50%, as nacionais 35%, arrendado 8%, a local 7%.
- O tom de cada avião sai de `Pinturas.tom` (2 ou 3 tons, ±4 por canal, poeira), como nos carros.

**O sol:** o cinza da pintura fica mais escuro na barriga. Nas camadas de ferrugem, as faces viradas para cima ganham o "giz" (a oxidação calcária): 10, 25 e 45% da área de cima nos graus 1, 2 e 3. As cores vivas (vermelho, laranja, roxo) caem no tom mais desbotado em 60% das vezes.

## 7. A decadência

**Ferrugem** "da mesma forma que temos nos veículos". Proposta: pouca 20%, média 40%, muita 40% (os trens são 15/45/40); o destruído é sempre muita.
- Ferrugem laranja nas peças de aço: as pernas do trem, as rodas, as torres dos motores, as dobradiças e as linhas de rebite.
- Metal à mostra onde a tinta descascou: os bordos de ataque, em volta das janelas, a barriga.
- Escorridos abaixo das janelas e fuligem atrás dos motores.
- Na área pintada: 10, 25 e 45% enferrujada, mais 5, 15 e 25% de metal à mostra, nos graus 1, 2 e 3.

**As zonas dos amassados** (o mesmo `Amassado`: 3 bits por zona, até 8 formas):

| zona do código | no avião | formas propostas |
|---|---|---|
| frente | nariz | radome rachado · radome arrancado (o prato do radar à mostra) · nariz amassado embaixo · cabine estourada · "b" |
| traseira | cauda | toque de cauda (a barriga de trás raspada) · deriva torta · deriva partida ao meio (a beira rasgada) · cone de cauda arrancado (a unidade auxiliar à mostra) · leme caído · meio profundor faltando |
| teto | barriga e trem | trem do nariz quebrado (nariz no chão, −4 a −6°) · um trem principal quebrado (rolagem de 5 a 10°, a ponta da asa no chão) · de barriga (os motores esmagados) · barriga raspada, sem a carenagem da raiz da asa |
| lado esquerdo / direito | a asa, o motor e a fuselagem daquele lado | bordo de ataque amassado (granizo, pássaros) · ponta torta · ponta arrancada (a peça fica no chão perto) · flap ou aileron pendurado · motor amassado (sem carenagem, pás tortas ou faltando) · motor arrancado (só a torre; o motor no chão) · asa partida na raiz |

- **Parado:** 70% sem nada, 20% uma zona leve, 7% duas, 3% uma pesada.
- **Vidro:** inteiro (o acrílico amarelado e leitoso) 20%, trincado 45% (o para-brisa trincado e de 20 a 40% das janelas da cabine), sem 35% (o para-brisa estourado e de 50 a 80% das janelas faltando, o interior escuro à mostra).
- **Painéis faltando** (acessórios, nunca em todos): as carenagens dos motores, a carenagem da raiz da asa, as tampas de inspeção, a porta 1, a porta do porão, o escorregador pendurado.
- **Poses:**
  - de rodas, a normal: ≥ 85%;
  - nariz no chão;
  - sentado na cauda (+8 a 12°, 3% dos de corredor único);
  - adernado sobre um trem;
  - de barriga;
  - teco-teco capotado (5% dos pequenos fora do hangar).

**Os graus de destruição** (a forma de quebrar segue o Mecanismo):
- G0 abandonado.
- G1 avariado: 1 ou 2 formas pesadas, mais peças no chão perto.
- G2 quebrado: a fuselagem em 2 ou 3 seções, a asa solta, os motores no chão a 30-80 m.
- G3 queimado: a cauda de pé, os tocos das asas, as cavernas à mostra, o chão queimado, o rastro de 100 a 300 m.

| lugar | G0 | G1 | G2 | G3 |
|---|---|---|---|---|
| posição | 70 | 25 | 5 | 0 |
| hangar (o hangar desabado esmaga) | 60 | 30 | 10 | 0 |
| taxiway | 40 | 40 | 20 | 0 |
| pista | 0 | 30 | 40 | 30 |
| fora da pista | 0 | 0 | 50 | 50 |
| aviação geral | 60 | 30 | 10 (o capotado) | 0 |

- **As seções sem textura nova:** um bitmask de "seções presentes" no `Mecanismo` (nariz, frente, meio, cauda, asa esquerda, asa direita, motores), como os truques que faltam. Cada seção solta é o mesmo tipo desenhado com só aquele grupo, mais o decalque da beira rasgada.
- **As peças soltas, em escala** (tipos PECA, como o TRUQUE):
  - motor: Ø ~0,8 × 2,4 (bimotor); ~1,3 × 5 (ATR); ~1,7-1,9 × 4 (jatos regionais); **~2,4 × 4,4** (jato médio); ~3,0 × 6 (767); **~3,9 × 7,3** (777, mais largo que um ônibus);
  - hélice: Ø ~1,9 (teco-teco), ~3,9 (ATR);
  - roda: Ø ~1,1 a 1,3;
  - truque de 6 rodas do 777: ~5 m;
  - ponta de asa: de 3 a 8 m;
  - deriva: de 6 a 10 m.

## 8. As consequências técnicas (para os agentes de código e de arte)

| ponto | o que muda | proposta |
|---|---|---|
| alcance | se a largura da ficha for a envergadura, o alcance passa de 11 para **51** (777) ou 49 (747): a busca do bloco do meio vasculha ~9 × 9 chunks | medir o custo, ou guardar no pedaço onde fica o meio |
| distância de desenho | 128 é pouco: o pátio internacional fica a 126-222 do eixo da pista, e de lá **ninguém vê os aviões** | 256 para a categoria AVIAO (medir o FPS com 8 aviões na tela) |
| textura (pela conta, sem caixa de UV, com a sobra medida na locomotiva e no vagão do metrô) | 19 modelos a 16 texels/m: ~230 MB. Com os cortes (6 PNG, as seções que dividem a caixa de UV, **8 texels/m acima de 40 m**, ou seja o modelo a meia escala desenhado ×2): os 19 em ~60 a 110 MB e **o núcleo de 8 em ~33 a 59 MB** | o núcleo: `teco_teco`, `bimotor`, `turboelice_regional`, `jato_regional`, `jato_medio`, `jato_largo`, `jato_grande`, `quadrimotor`. Uma chapa de 74 m a 16 texels/m tem 1.182 px: precisa das seções ≤ 512 px |
| colisão e "nada se encosta" | o retângulo único (`Trens.Caixa`) bloquearia o vão debaixo da asa | caixa composta (fuselagem, asas na altura delas, motores, cauda); a Pegada já deixa passar debaixo da asa |
| escada | serve só às soleiras de 2,51 a 3,79 m | soleira, porta e meia fuselagem por tipo na ficha (o lugar das constantes de `NoAeroporto.java:59-68`). Nos widebodies, uma "escada alta" (no mercado: de 3,4 a 5,7 m) ou as pontes. Os de escada embutida (jato de cauda, ATR, turboélices) não pedem escada |
| pontes | o piso fica a ~4 m do pátio (y = 4), perto da soleira do 767 (~4,1) e do A330 (~4,7) | o encaixe ponte com porta pode vir depois; hoje o nariz para 4 m antes da faixa |
| mobília do pátio | mastros a vTerminal0 − 22, entre as posições (10 m atrás do nariz); mastros caídos e tambores no pátio | o avião evita (`objetoNa`), ou a cena "o mastro caiu em cima do avião" |
| categoria | AVIAO e PECA; peso 0 na `Mistura`; os tipos novos no fim do enum | — |

## 9. Pontos para o dono (a trava de coerência)

1. **O número da textura.** A tarefa diz ~115,8 MB. Esse é o total antes dos veículos de serviço (`09-os-carros.md:329`). O doc diz **118,5 MB** (`09-os-carros.md:539-540`), e a soma dos 31 tipos medida hoje nos PNG de `mods/carros/src/main/resources/assets/devilsden_carros/textures/carro/` dá **118,4 MB**.
   - O orçamento dos aviões precisa do dono: o núcleo soma ~33 a 59 MB e os 19 modelos, ~60 a 110 MB.
2. **"A largura é a real, para caber o avião 1:1"** (doc 12:114) vale só até 47,7 m de envergadura. A escolha é do dono:
   - (a) a regra de vizinhança, sem mexer nas Ruínas (recomendada); ou
   - (b) alargar as posições internacionais para ~65 m, o que aumenta o pátio em 85 a 136 m.
3. **A altura do A320:** o manual da Airbus dá **11,19 m** (motor CFM) e 11,12 m (motor V2500), não os 11,76 m citados comumente. Usei o do manual.
4. **Os teco-tecos não cabem no hangarzinho de 12 × 12.** As saídas são alargar para 14 ou deixar os aviões na frente.
5. **A pista de terra nas cidades sem aeroporto** (proposta): leva os teco-tecos às cidades sem aeroporto sem mexer na taxa.

A conta da textura e do alcance está no script `C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\scripts\avioes.py`.

Fontes (lidas em 08/10/2026):
- [Airbus, A320 Aircraft Characteristics – Airport and Maintenance Planning (06/2024)](https://aircraft.airbus.com/sites/g/files/jlcbta126/files/2024-06/AC_A320_0624.pdf)
- [PNG Air, ATR 72-600](https://pngair.com.pg/atr/)
- [PlaneFYI, ATR 72-600](https://planefyi.com/aircraft/atr-72-600/)
- [Aviation Pros, faixas das escadas de embarque](https://www.aviationpros.com/gse/passenger-loading-systems-boarding-bridges-stairs-jetways/article/21293775/a-passenger-stairway-for-larger-aircraft)
- [Boeing, 737NG airport planning (o sumário)](https://www.boeing.com/content/dam/boeing/v2/airports/acaps/737NG_REV_C.pdf)
- [Embraer, E190 APM](https://embraer.com/media/jwsj1u1u/e190apm_apm_190-1.pdf)
- [ISO 16004](https://www.iso.org/standard/41107.html)