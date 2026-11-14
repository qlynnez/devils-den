# Levantamento: os prédios, os interiores e o inventário para reaproveitar (a rota nova, 14/11/2026)

Levantador "predios-e-interiores". Só leitura: nada foi rodado nem mudado no projeto. Cada número leva a fonte (arquivo:linha no main de
hoje, `a6ca9ee6`, ou o doc e a data). O que é ideia do levantador vem marcado **PROPOSTA**.

---

## 1. Como um prédio nasce (o mod Ruínas)

### 1.1 A ficha, a planta e o lote
- **A ficha.** O prédio é o `record Predio(tipo, x0, z0, x1, z1, andares, piso, estilo, frente, estado, semente)`
  (`cidade/Predio.java:11`). O andar tem 4 blocos: a laje e 3 de pé-direito (`:14`).
  - São **37 tipos** (`:16-85`), sempre acrescentados no **fim** do enum.
  - O `estabelecimento()` é `ordinal >= LOJA` (`:88`): o tipo novo já nasce estabelecimento.
- **A planta** cria os prédios (a interface `Planta`: `predios()` e `explosoes()`).
  - O `Rodovias.plantasPerto` junta todas as plantas (`estrada/Rodovias.java:872-905`), e a Construcao, o Carros e a decoração leem dali.
  - Um lugar novo (a megalópole, o cemitério) entra por uma linha nesse método.
- **A metrópole** (`PlantaDaMetropole`):
  - os quarteirões têm de 46 a 57 blocos (`:184`);
  - os **quarteirões inteiros** levam as torres maiores (de 16 a 28 andares) e os estabelecimentos grandes, como o hospital de 4 a 8 andares
    (`:700-735`);
  - os **lotes de rua** têm de 12 a 22 de frente, com o recuo de 6 da rua e de 9 da avenida (`:56-57`);
  - no centro, a torre tem de 10 a 24 andares (`:925`);
  - os **lotes vazios** são publicados (`:141-153`), e foi por eles que o posto de saúde entrou.
- **Medido:** a metrópole de raio 485 do mundo de teste tinha **~980 prédios** e travou o servidor **5,4 s** na primeira chegada da câmera
  (doc 08, "Medido", M3c3, 06/10/2026).

### 1.2 O Arquiteto e o Volume
O `Arquiteto.projetar` (`Arquiteto.java:70-138`) segue esta ordem:
1. o desenho do tipo, de frente para o norte (o switch em `:163-188`);
2. o giro para a rua;
3. o **estrago** (`:840-957`);
4. o **desabar** (`:2710-2762`);
5. o monte no lote;
6. o entulho dentro;
7. os consertos (as bombas, o banco, o fosso);
8. os **guardados** (o baú e o barril com o loot);
9. os ganchos de depois do estrago, cada um com o sal dele: a 3R, a 4R e a varanda da 3D (`:126-133`).

O **Volume** (`cidade/Volume.java`) é uma caixa `Peca[]` mais `byte[]` de rumos, uma célula por bloco.
- Ele guarda também as **marcas** (o check-in, os portões, a `MARCA_4R`) e os **colados**. O `Volume.colar` põe o cartaz sem mudar célula
  nenhuma.
- São **153 Peca** (`cidade/Peca.java`, contadas sem os comentários). **Não existe peça de rampa**: só as `ESCADA_*`.
- O prédio pronto fica no `Rodovias.volume`. O cache guarda **4.000 Volumes** e, quando passa disso, é **esvaziado inteiro**
  (`Rodovias.java:126`, `:675-686`).

### 1.3 Os estabelecimentos e as torres
**Os andares** (`Estabelecimentos.java:91-101`):
- o hospital tem de 3 a 5;
- a escola e o **shopping**, 2 ou 3;
- a delegacia, 1 ou 2;
- os bombeiros, 2.

**Os desenhos:**
- **O SHOPPING** (`:1289-1439`): o átrio vazado com o guarda-corpo, as lojas dos dois lados em cada andar, a escada até a laje e o
  **estacionamento descoberto** na frente quando o fundo tem 30 ou mais (`:1435-1437`). O laço anda por `andares`: o desenho aceita 4 a 6
  andares sem lógica nova.
- **O MERCADO** (`:831-925`): uma caixa de 5 ou 6 de pé-direito (`:838`), com os pilares a cada 6, a doca, o estoque do fundo, o
  estacionamento e os pallets.
- **O HOSPITAL** (`:934-1053`): um corpo com **um corredor** e os quartos de 4, mais a marquise das ambulâncias, a cruz e o heliponto
  pintado.
- **A TORRE** (`PrediosDaMetropole.java:35-179`):
  - a pele de vidro (60%) ou a janela em fita;
  - a **escalonada** (40% das que têm 12 andares ou mais, `:47`);
  - o núcleo com a escada e o poço do elevador vazio;
  - na laje, o **heliponto** (30%, `:175`);
  - o Volume tem `topo + 14` de alto (`:51`).
- **O EDIFÍCIO** (`:290-404`): o térreo de pilotis, de lojas ou de portaria, e a parede entre os apartamentos.
- **O ESTACIONAMENTO** (`:407-474`): descoberto, com a guarita.

### 1.4 O estrago, os desabados de um lado e o aço à mostra
O estrago do **prédio de andares** é a torre, o edifício e o esqueleto de 4 andares ou mais (`Arquiteto.estrago`, `:1013-1077`), com um sal
próprio (`:1018`). O índice de estrago é 1 − estado.
- **O alto cai:** a chance é 1,1 × índice − 0,1, até 75%. O aço fica de 4 a 14 acima do corte.
- **As feridas:** de 1 a 3 andares de uma fachada perdem o concreto, e ficam as vigas.
- **O desabamento de um lado:** só com 6 andares ou mais, até 15%.
  - Cai de 30% a 65% do corpo, a partir de um andar dos 70% de baixo.
  - A quebra é inclinada, com o aço para fora (`:1163-1195`).
  - O **monte** vai para a calçada e a rua, "nunca dentro de outro lote" (`Desabamento.monte`, `:989-1010`). A sinalização, a interdição da
    3R e o Carros leem esse contrato.
- **O desabar:** o que não se liga ao y 0 pelas seis faces cai, e um terço vira entulho. Nada fica voando.
- **O Balanço** é mais duro ("ligado não é firme": o balanço de mais de 4 do apoio, o pedaço fino, a parede sozinha; `Balanco.java`). Hoje
  ele **só roda nos prédios que a queda de avião golpeou**.

### 1.5 A altura máxima de hoje e o que a limita
**Hoje** a torre vai a 28 andares (`PlantaDaMetropole.java:728`), um Volume de 126 de alto. O medido foi de 26 a 28 andares (doc 08,
06/10/2026).

**O que limita:**
1. **Os números da planta**, que são proposta do agente.
2. **O teto do mundo, Y 319** (`terra/.../noise_settings/ermo.json:12-13`: altura 384 a partir de -64). O chão fica entre Y 48 e 79 em 94%
   das colunas (doc 06).
   - Conta do levantador: o teto é de **~55 andares** no chão alto e ~60 no baixo.
   - **Não achei trava de altura máxima na Construcao.** O grep só achou o `getMinBuildHeight`, em `Estrada.java:671`. Conferir no código do
     jogo (`python lab/fonte_mc.py`) antes de passar de ~55.
3. **A memória:** ~5 bytes por célula. Uma torre de 55 andares em 40 × 40 tem ~374 mil células, **~1,9 MB por Volume** (conta do
   levantador).
4. **O tempo:** cada explosão varre o Volume inteiro (`:905-930`), e o desabar busca em todas as células. Não foi medido.
5. **A vista:** a foto de longe já saiu "acima das nuvens do jogo (Y 192)" (doc 08). Uma torre de 50 andares as atravessa.
6. **As explosões** só vão até 70 acima do chão (doc 08). Acima disso, o alto só se estraga pelo sorteio do alto e pelas feridas.

### 1.6 O caminho de um tipo novo (o molde do POSTO_DE_SAUDE, a 4R, 06/11/2026)
1. **Nas Ruínas, o tipo** entra no fim do enum (`Predio.java:85`). Os switches sem `default` cobram a linha no compilador: o desenho
   (`Arquiteto.java:185`), o loot (`:2473`) e os guardados (`:2512`).
2. **Nas Ruínas, o lugar:**
   - a classe do tipo leva **sal e canais próprios** (2560 a 2579, `PostosDeSaude.java:33-36`);
   - a vila (`:83-145`) e a metrópole (`:148-175`) chamam a classe em `PlantaDaVila.java:233` e `PlantaDaMetropole.java:335`;
   - o lote sai dos **lotes vazios**, e nada de antes anda;
   - tudo fica atrás da **`RegraDa4R`**, o ThreadLocal da regra de antes das provas.
3. **Nas Ruínas, o contrato:** `PostosDeSaude.salas(p)` e `caraEm(p, x, z)` (`:380`, `:396`).
4. **Na decoração:**
   - a linha `"POSTO_DE_SAUDE" → ESPERA_DO_POSTO` no `Ambiente.POR_NOME` (`Ambiente.java:278`). Sem ela, o InterioresTest reprova;
   - as caras novas no fim do enum (`:209-224`);
   - o `Comodos4R.marcar` põe a **zona** no cômodo (`Comodos4R.java:23-45`), e o `Interiores.ambientes` a respeita (`:225-229`);
   - a frente seguinte mobília a sala no refazer dela (`Saude4S.posto`, `Saude4S.java:250`).
5. **No Carros,** a van; **no dev,** o `/dd` (`IrNa4R.java:137`, `IrNa4S.java:244`) e o medidor; **nos docs,** o 08, o 14 e o 05.

⚠ O compilador **não** cobra o `p.tipo() == Predio.Tipo.X`. O `Tipo.HOSPITAL` aparece em **35 linhas** do código das Ruínas, do Carros e
da decoração (grep de 14/11/2026), a maioria `p.tipo() ==` ou `!= HOSPITAL`. Um tipo novo "parecido" fica de fora delas em silêncio.

---

## 2. A decoração por dentro

### 2.1 O fluxo
- **No mundo:** o `Mobiliar.construir` (`Mobiliar.java:127-239`) roda chunk a chunk.
  1. Põe os guardados.
  2. Põe o **Mobiliado**, guardado até **1.500 prédios** e depois esvaziado (`:64`, `:114-116`). Só entra onde o mundo tem ar e o apoio é
     firme, fora dos veículos.
  3. Depois vêm a calçada, o lixo, a indústria, as bases e o metrô.
- **Na conta pura:** o `Interiores.mobiliado` (`Interiores.java:123-131`) faz, em ordem:
  1. os cômodos (`:61-85`);
  2. os ambientes (`:195-298`);
  3. as **receitas de sempre**, num sorteio só por prédio;
  4. o **pós-passe da parte 2** (`:1705-1876`);
  5. a **parte 3** (`:1958-2037`).

### 2.2 Os cômodos
- **A célula boa:** o piso firme embaixo, o ar e o teto a até **12** (`Comodos.java:147`). O buraco conta se acha teto a até 16 (`:145`).
- **A porta** é o gargalo. As entradas ficam reservadas.
- **O hangar** usa o alcance de 24.
- **Os pedaços ao ar** da 3D levam a zona: o quintal, a laje do sobrado, a quadra, o coreto (`Comodos.pedacosAoAr`, `:475`).
- ⚠ O cômodo é **por y**: uma plateia em degraus vira um cômodo por fileira.

### 2.3 Os ambientes, as receitas e as regras
- **Os ambientes:** são **101** (`Ambiente.java`). A base vem pelo nome do tipo (`POR_NOME`, `:262-283`).
- **As receitas:** um switch por ambiente (`Interiores.mobiliar`, `:404-471`). ⚠ É um switch de comando: o ambiente novo sem a linha não
  acusa erro, só fica vazio.
- **O `Arranjo.por`** (`:3127-3146`) segue estas regras:
  - **a densidade:** de 15% a 40% do piso, pelo estado (`:3092-3094`). O mercado vai de 30% a 55% e o estoque de 25% a 50% (`:3100-3107`);
  - **o caminho:** das entradas se chega a 80% do piso livre, numa busca refeita **a cada móvel** (`:3183-3229`);
  - **o estado** de cada móvel sai do estado do prédio, com o aberto e o quebrado da 1D.

### 2.4 Os ganchos das frentes
- **O refazer**, em ordem (`Interiores.java:1744-1765`): a área de serviço da 1D, os setores da 2S, a 2A, a 3D, a 4A, a 4S e a 4D. Depois
  vêm a diretoria e as cenas.
- **Os pós-passes** rodam na ordem das frentes, cada um depois dos de antes (`:1975-2036`).
- **O que cada frente tem:**
  - a **RegraDaX** (um ThreadLocal com o `naRegraDeAntes`, o `ativa()` e o `naLinhaDoTeste`; o molde é o `RegraDa4D.java`);
  - um sal por família e por cômodo;
  - uma ficha no `Mobilia`.
- **As provas:**
  - na regra de antes, as digitais exatas (a `DIGITAL_DAS_RECEITAS`, `InterioresTest.java:699`);
  - o limite;
  - a regra do mundo na conta (`InterioresTest.conferir`);
  - nada flutuando (`Presos*Test`);
  - as faixas de 20% a 60%, e até 80% o que define o lugar (a lista §7.1).

### 2.5 Os quatro jeitos de um ambiente novo entrar
| jeito | como | exemplo |
|---|---|---|
| promoção | uma regra promove o cômodo, refeito com o sorteio da frente | os setores do hospital (2S, 4S), a padaria (3D) |
| pedaço | o cômodo é cortado (`Comodos.pedaco`), e os pedaços vão para o fim da lista; as receitas de sempre leem a lista sem o corte (`Interiores.semCorte`, `:91-93`) | a **IMIGRACAO**, o **FREE_SHOP** e a REVISTARIA da 4A (`Aeroporto4A.cortar`) |
| zona | as Ruínas publicam o que cada sala é, e a decoração marca | o **posto de saúde**, a garagem (4R) |
| ao ar | o pedaço sem teto, com a zona, por tipo (`Interiores3D.comAoAr`, `Interiores3D.java:59-88`) | o quintal, a laje, a quadra |

**PROPOSTA:** os prédios novos da megalópole entram pela **zona**. É o menor acoplamento, e as digitais de hoje ficam intactas.

---

## 3. O inventário para o "reaproveitar 100%"

### 3.1 As contagens (14/11/2026)
| mod | o quê | quantos |
|---|---|---|
| decoração | móveis | **282** (`Mobilia.java:16-174`; 282 blockstates). 169 com variantes, **~1.180 variantes desenhadas** (conta do levantador) e 2.818 modelos |
| decoração | ambientes | 101 |
| Ruínas | blocos | **244** |
| Ruínas | peças do desenho | 153 |
| Ruínas | tipos de prédio | 37 |
| Carros | blocos | 22 |
| Carros | tipos de veículo (com as seções de avião e as peças) | 142 |

### 3.2 A decoração por categoria (os 282 ids)
O agrupamento é do levantador, conferido por script: nenhum id ficou de fora, nenhum repetido.
- **Escritório e banco (23):** mesa_de_escritorio, mesa_de_baia, cadeira_giratoria, arquivo_de_aco, bebedouro_de_galao, copiadora,
  vaso_de_planta_seca, quadro_branco, papelada, cadeira_de_diretor, cadeira_fixa, arquivo_revirado, papeis_espalhados, gaveteiro, persiana,
  caixas_de_arquivo, cofre_arrombado, forro_caido, forro_pendurado, computador_no_chao, organizador_de_fila, cedulas_espalhadas,
  cadeira_em_longarina.
  - A mesa_de_escritorio tem 11 desenhos: o monitor, o notebook, os papéis, a impressora, o telefone, o rádio, a máquina de escrever.
- **De parede, em todo lugar (5):** quadro_na_parede, vaso_decorativo, cortina_rasgada, relogio_de_parede, extintor.
- **Comércio (41):** balcao, balcao_com_caixa, prateleira_de_parede, freezer_horizontal, geladeira_de_bebidas, engradados, banquinho,
  manequim, arara_de_roupas, banco_de_shopping, escada_rolante, mesa_de_lanchonete, cadeira_de_plastico, balcao_de_vidro, mesa_de_bar,
  cadeiras_empilhadas, mesa_de_sinuca, garrafas_quebradas, fogao_industrial, mesa_de_restaurante, cadeira_de_madeira, maquina_de_lavar,
  cesto_de_roupa, cadeira_de_cabeleireiro, bancada_com_espelho, secador_de_cabelo, buffet, tv_no_suporte, balcao_refrigerado,
  forno_de_padaria, manequim_desmontado, trilho_de_ganchos, expositor_de_paes, carrinho_de_assadeiras, latas_de_tinta, bancada_de_inox,
  coifa, moenda_de_cana, roupas_no_chao, torre_de_perfumes, expositor_de_revistas.
- **Mercado (8):** gondola, caixa_de_mercado, carrinho_de_compras, cesta, banca_de_caixotes, prateleiras_caidas, produtos_no_chao,
  prateleira_porta_pallet.
- **Saúde (40):** prateleira_de_remedios, balanca_de_farmacia, cadeira_de_espera, cama_hospitalar, cadeira_de_rodas, suporte_de_soro,
  biombo, armario_de_remedios, carrinho_de_emergencia, cilindro_de_oxigenio, monitor_hospitalar, maca, carro_de_limpeza, regua_de_gases,
  cortina_de_trilho, maca_de_exame, bancada_de_laboratorio, capela_de_exaustao, mesa_cirurgica, foco_cirurgico, remedios_espalhados,
  faixa_guia_no_piso, cadeira_de_pressao, geladeira_de_vacinas, expositor_giratorio, corrimao_de_parede, porta_prontuarios,
  carro_de_medicacao, respirador, carrinho_de_curativo, negatoscopio, aparelho_de_raio_x, cadeira_de_coleta, carro_de_anestesia,
  lavabo_cirurgico, lavadora_industrial, camara_fria_de_gavetas, balanca_antropometrica, cadeira_de_dentista, lixeira_de_pedal.
- **Casa (31):** cama_de_casal, cama_de_solteiro, criado_mudo, guarda_roupa, sofa, poltrona, tv_de_tubo, mesa_de_centro, tapete_sujo, fogao,
  geladeira, pia_de_cozinha, mesa_de_jantar, privada, pia_de_banheiro, box_de_banheiro, armario_de_cozinha, espelho_de_banheiro,
  botijao_de_gas, colchao_no_chao, tanque_de_lavar, berco, armario_aereo, cadeira_de_fio, rede_de_dormir, churrasqueira, bau_de_brinquedos,
  brinquedos_no_chao, mesinha_infantil, gaveta_no_chao, cacos_de_louca.
- **Escola, igreja e praça (30):** banco_de_praca, lixeira_de_poste, balanco, escorregador, gangorra, mesa_de_jogos, bebedouro_seco,
  carteira, mesa_do_professor, quadro_negro, armario_de_aco, estante_de_livros, livros_caidos, mochila, banco_de_igreja, altar, ambao,
  castical, pia_batismal, confessionario, velario, fuligem_na_parede, bandeirinhas, lenha_empilhada, carrinho_ambulante,
  estante_de_partitura, mesa_de_pingue_pongue, pneu_pintado, skate, lixeira_de_coleta_seletiva.
- **Lixo e miúdos da rua (34):** saco_de_lixo, sacos_de_lixo, entulho_solto, lixo_espalhado, pneu_solto, caixa_de_papelao, lixo_na_laje,
  papelada_na_laje, saco_na_laje, sacos_na_laje, caixa_na_laje, entulho_na_laje, pneu_na_laje, sacola_rasgada, jornal_no_chao, garrafa_pet,
  garrafas_de_vidro, latas_amassadas, cacos_de_vidro, latinha, jornal_enrolado, pilha_de_jornais, revistas, carrinho_de_bebe,
  saco_de_lixo_rasgado, casco_de_garrafa, copo_descartavel, embalagem_de_comida, sacola_enganchada, lixo_acumulado, guarda_chuva,
  objeto_perdido, guarda_sol, folha_presa.
- **Indústria e oficina (22):** torno_mecanico, prensa_excentrica, posto_de_solda, esteira_de_roletes, relogio_de_ponto, epis_largados,
  painel_de_controle, quadro_eletrico, pilha_de_pneus, macaco_hidraulico, carrinho_de_ferramentas, motor_no_cavalete, compressor_de_ar,
  bancada_de_ferramentas, tambor, caldeirao_basculante, reator_de_agitacao, ensacadeira, banco_de_baterias, banco_de_vestiario,
  miudos_dos_silos, mesa_de_refeitorio.
- **Aeroporto (17):** balcao_de_check_in, assento_de_embarque, esteira_de_bagagem, esteira_de_raio_x, bandejas_da_revista,
  portico_detector, balcao_do_portao, painel_de_palhetas, monitor_de_voo, placa_de_pictograma, carrinho_de_bagagem, esteira_rolante_plana,
  maquina_de_embalar_malas, guarda_volumes, cabine_de_imigracao, macaco_de_aviao, medidor_de_bagagem.
- **Militar (4):** bau_de_pe_de_cama, plataforma_de_manutencao, console_de_radar, armario_de_armas.
- **Polícia e presídio (14):** grade_de_cela, porta_de_cela, beliche, privada_de_aco, mesa_de_interrogatorio, central_de_radio,
  quadro_de_investigacao, riscos_na_parede, armario_de_provas, espelho_falso, regua_de_altura, tripe_de_camera, maquina_de_costura,
  bandeja_da_cela.
- **Bombeiros (9):** mangueira_enrolada, capacetes_no_gancho, armario_de_bombeiro, epi_de_prontidao, roupa_de_protecao_quimica,
  mancha_na_baia, suporte_de_epr, abrigo_de_mangueira, mangueira_estendida.
- **Obra e estação (4):** betoneira, carrinho_de_mao, material_de_obra, balanca_decimal.

### 3.3 As Ruínas (244) e o Carros
**Os blocos das Ruínas, por classe:**
- **BlocosRuinas (87):** os chãos e as lajes, os vidros, o aço (viga, vergalhão, treliça, chapa, grade, alambrado) e as fachadas (5
  painéis, 9 letreiros, 3 toldos, porta de aço, bandeira, ar-condicionado, relógio). Também a rua (semáforo, postes, 7 placas, ponto de
  ônibus, bicicletário, faixa), a quadra, a cancela, o contêiner, os pneus, o tambor e a ferrovia.
- **BlocosDa4R (33):** de interesse, a porta_giratoria, o pilarete, o giroflex, a parede_da_cabine, a tabela_de_basquete, a rampa_de_skate,
  a pipa_presa e os cones.
- **BlocosMilitares (21):** sacos_de_areia, ourico, concertina_cortada, varal, as lonas.
- **BlocosDaRua2R (18):** banca_de_jornal, catraca, guiche, maquina_de_bilhetes, portao_sanfonado, tampa_de_bueiro.
- **BlocosDaRua3R (12):** cartaz_colado, tapume, andaime, cacamba_de_entulho, coluna_do_coreto, cruz_de_beira_de_estrada, guarita_de_taxi,
  vaga_pintada.
- **As outras:** a rua 1R (6: hidrante, orelhão, painel de anúncio...), o comércio (7: caixa eletrônico, porta e gavetas do cofre, banca e
  lona da feira...), a polícia (5), o metrô (5, com o **azulejo**), a energia, a indústria e a mineradora (10 cada), o aeroporto (8), a
  coleta e o aterro (4 cada), a cerca (3) e o pallet.

**O Carros (veículos parados):**
- os de passeio;
- os públicos: polícia, moto da polícia, ambulâncias, bombeiro, auto-escada, carro-forte, caminhão de lixo;
- o ônibus e o **articulado de 2 partes** (`ONIBUS_ARTICULADO` + `_TRAS`);
- a moto, que já tem os extras `bau`/`entrega` (`TipoDeCarro.java:124`);
- a carga, a obra, os trens, o metrô, o aeroporto, os militares, o **helicóptero** (o "táxi aéreo") e as peças soltas.

### 3.4 Por estrutura nova: o que já serve e o que falta
| estrutura | já serve | peça nova que falta | desenho ou conta que falta (sem peça) |
|---|---|---|---|
| **arranha-céu e o quebrado ao meio** | a TORRE inteira (núcleo, pele, escalonada, heliponto, antena), o estrago, o desabar, o Balanço, o monte na rua; o ESCRITÓRIO em todo andar; o helicóptero | nenhuma | os andares acima de 28; silhuetas novas (PROPOSTA: a coroa, as gêmeas, o pódio); o quebrado ao meio (5.1); a trava do Y 319 |
| **torres de escritório lotadas** | os 23 do escritório e os de parede: papéis, arquivos, computadores e monitores (a mesa, o computador no chão), o bebedouro | nenhuma | lotar: hoje a sala tem densidade de 15% a 40%, de 1 a 3 arquivos, o bebedouro em 60% e a copiadora em 50% (`Interiores.java:480-510`). Pede um pós-passe próprio |
| **cassino** | o BAR (com a **sinuca**); os CAIXAS e o COFRE do banco (as cédulas); a TV no suporte; a estante de partitura (o palco); o hotel (quarto, banheiro, carrinho da limpeza, carrinho de bagagem, recepção) | **caça-níquel, mesa de roleta, mesa de carteado**; as fichas como variante nova das cédulas | a torre com o pódio do salão e os andares do hotel em corredor (o molde do corredor do hospital) |
| **museu e obras de arte** | quadro_na_parede, organizador_de_fila (o cordão), banco_de_shopping, balcao_de_vidro, placa_de_pictograma, catraca e guichê; a reserva técnica (caixas de arquivo, porta-pallet); os **6 monumentos** (`Monumentos`: fonte, obelisco, coluna com estátua, equestre, relógio, escultura) | **pedestal com a peça exposta, vitrine de pé, quadro grande** (ou variantes emendadas, como o espelho falso de 1 a 3 blocos) | o tipo MONUMENTO, para os monumentos fora da rotatória. **Grafite e pichação não existem**: PROPOSTA de colar pelo `Volume.colar` da 3R |
| **teatro** | estante_de_partitura (o fosso), bancada_com_espelho, arara e manequim (o camarim), guichê, o BAR (o foyer); cadeira_em_longarina só serve para a plateia simples | **poltrona de teatro** (a fileira que emenda), **cortina de palco** (a de trilho tem 3 de alto) | a plateia plana ou em patamares (2.2); o palco alto pede o alcance do hangar |
| **hipermercado** | os 8 do mercado e os 41 do comércio (padaria, açougue, frios, bebidas, eletro, bazar, roupa); os pallets; a paleteira | nenhuma | o MERCADO maior (5.3); a linha de caixas (hoje no máximo 6, `Interiores.java:561`); os setores pelo pedaço |
| **shopping de 4 andares com terraço e estacionamento** | o desenho de N andares, a escada rolante, a praça de alimentação, as lojas, os guarda-sóis e as mesas (o terraço), a cancela | nenhuma | 4 a 6 andares; o terraço ao ar; o **edifício-garagem** (tipo novo, com a rampa); os carros nos andares (5.2) |
| **hospital grande** | os 40 da saúde, os setores da 2S e da 4S, o heliponto da 4R, a ambulância; o berço (PROPOSTA: a maternidade) | nenhuma | o desenho em alas e os setores proporcionais ao porte (5.4) |
| **condomínios de torres e de mansões** | o EDIFÍCIO (aceita mais de 14 andares); a CASA (as receitas, o quintal, a varanda, a laje, a churrasqueira, a garagem da 4R, o quarto de criança); o parquinho, a quadra, a cancela, a concertina, o **azulejo** da piscina seca; o heliponto | nenhuma (a escada da piscina é opcional) | a mansão (a casa grande), a piscina seca, o muro e a portaria |
| **favela e bairro humilde** | o barraco da `Borracharias` (tábua, chapa, tijolo à vista), o estilo TIJOLO, a caixa d'água (`Arquiteto.caixaDagua`), o varal, os fios (o gato); a quitinete e o quarto, o colchão no chão, o botijão | nenhuma | o barraco empilhado (o puxadinho); as vielas são da planta (outro levantador) |
| **cemitério** (o gigante, o da vila e o de 15% das cidades) | a cruz_de_beira_de_estrada (a cruz, a capelinha, as flores espalhadas), o velário, os vasos secos, a IGREJA (a capela), o carrinho ambulante, a banca e a lona (as barracas), o ESTACIONAMENTO | as **exclusivas** (o dono): **lápide, túmulo** (inteiro, rachado, aberto), **vaso de túmulo, coroa** (o anjo, opcional) | as quadras de túmulos, os jazigos e os mausoléus de pedra, o ossuário, o muro, a floricultura (PROPOSTA: uma cara nova da loja) |

**As peças novas, no mínimo** (PROPOSTA): o cassino 3, o teatro 2, o museu 3 e o cemitério 4, mais 1 opcional, **~12 blocos**. Tudo o mais
sai com **zero peça nova**.

### 3.5 Onde moram as coisas das ressalvas (para o levantador delas)
- **O tênis pendurado é das Ruínas, não da decoração:** é a `TENIS_PENDURADO` do `pipa_presa` (`BlocosDa4R.java:112-113`,
  `Rua4R.java:952`) e o enfeite do fio (`FichaDosFios.java:76-78`; `FiosBlockEntity.java:59`, "pende até 1,3 abaixo do fio").
- **O papel:**
  - papelada, papeis_espalhados, livros_caidos, revistas, folha_presa, expositor_de_revistas, porta_prontuarios;
  - jornal_no_chao, que **já tem o amarelado**, mais o enrolado e a pilha;
  - nas Ruínas, o cartaz_colado (**já rasgado, desbotado e enrugado**) e a banca_de_jornal.
- **As caixas:** caixa_de_papelao (a rasgada e a despachada da 4A), caixa_na_laje e caixas_de_arquivo (a parda mofada).
- **Os relógios:** relogio_de_parede, relogio_de_ponto e o relogio das Ruínas.

---

## 4. Os ambientes que já existem e servem
| para | os ambientes (`Ambiente`) |
|---|---|
| a torre e o escritório | `ESCRITORIO` (`Interiores.escritorio`, `:473`; mais o `Escritorio4D`), `DIRETORIA`. A TORRE já é ESCRITORIO |
| o banco | `AGENCIA`, `CAIXAS`, `COFRE` |
| o shopping | `SHOPPING` (o corredor), `PRACA_DE_ALIMENTACAO`, `LOJA_DE_ROUPA`, `ELETRONICOS`, `LANCHONETE`, `VENDINHA`; `FREE_SHOP` e `REVISTARIA` (hoje só no terminal) |
| o mercado e a loja | `MERCADO`, `DEPOSITO`, `PADARIA`, `ACOUGUE`, `MATERIAL_DE_CONSTRUCAO`, `BAR`, `RESTAURANTE`, `LAVANDERIA`, `CABELEIREIRO` |
| o hospital | `RECEPCAO` e `ENFERMARIA`; os setores da 2S (`CORREDOR_DO_HOSPITAL`, `TRIAGEM`, `CONSULTORIO`, `LABORATORIO`, `FARMACIA_INTERNA`, `CENTRO_CIRURGICO`, `UTI`) e da 4S (`RAIO_X`, `LAVANDERIA_HOSPITALAR`, `NECROTERIO`) |
| a casa e o hotel | `SALA`, `QUARTO`, `COZINHA`, `BANHEIRO`, `QUITINETE`, `AREA_DE_SERVICO`, `QUARTO_DE_CRIANCA`, `GARAGEM`, `QUINTAL`, `VARANDA`, `LAJE_DA_CASA` |
| a capela | `IGREJA` (o confessionário e o velário da 4D) |
| a rua e o lazer | `PRACA`, `CORETO`, `QUADRA`, `PATIO_DA_ESCOLA`; a `BASE_COMUNITARIA` (a cabine da polícia, o ponto fixo da viatura) |

**Não existem** (o grep nos `.java` dos mods em 14/11/2026 deu 0 arquivos): TEATRO, MUSEU, CASSINO, CEMITERIO, TUMULO, LAPIDE, FAVELA,
CONDOMINIO, MANSAO, HIPERMERCADO, EDIFICIO_GARAGEM e PICHACAO. Também não existem o hotel nem a roleta. O inventário de 17/10/2026 já os listava
como "lugares que não existem" (`docs/design/estudos/decoracao3/inventario.md` §6.6).

---

## 5. A proposta técnica (PROPOSTA do levantador)

**O princípio, para proteger as digitais:**
- **Reaproveitar o tipo** quando o objeto é o mesmo: a torre, o shopping, o mercado, o hospital, a casa e o edifício.
- **O ramo novo fica travado** por um parâmetro que só a megalópole produz: a torre com mais de 28 andares, o shopping com mais de 3, o
  hospital com mais de 8, o lote com mais de ~45. Hoje o maior quarteirão inteiro da metrópole mede q de 46 a 57 menos o recuo
  (`PlantaDaMetropole.java:56-57`, `:184`).
- **Os sorteios** saem de um sal novo, nunca do sorteio do estrago de hoje (`Arquiteto.java:1018`). Tudo fica atrás de uma `RegraDaMega`.

Assim as torres, os shoppings e os hospitais de hoje e os leitores deles não andam. As 35 linhas que leem o HOSPITAL valem para o hospital
grande sem tocar em nenhuma. **O tipo novo**, no fim do enum, fica só para o que não existe: CASSINO, MUSEU, TEATRO, MONUMENTO, CEMITERIO,
EDIFICIO_GARAGEM e BARRACO.

### 5.1 O arranha-céu quebrado ao meio, sem nada flutuar
1. **Onde:** só na TORRE de 30 andares ou mais. A chance é própria: 12% a 18% dos arranha-céus, nunca todos (a lição
   o-detalhe-de-todos-vira-padrao).
2. **A quebra:** o corpo inteiro cai acima de um andar entre 35% e 65% da altura. É o `desabarUmLado` com a fração 1 (`:1163-1195`): a quebra
   inclinada, o aço para fora e o entulho no toco.
3. **O que caiu fica NO CHÃO:**
   - o **monte** grande do lado da queda, na praça seca do quarteirão e na rua (o `Desabamento.monte` maior). O contrato de hoje vale: fora
     do lote, nunca em outro lote, e os leitores do `Arquiteto.desabamento(p)` (a sinalização, a interdição, o Carros) o veem;
   - as **fatias da fachada** (os pilares, as vigas, a pele quebrada) **deitadas** em cima do entulho, cada bloco com a face de baixo
     apoiada.
4. **A prova:** o desabar, mais o **Balanço também aqui** (hoje só roda na queda de avião), mais um teste de apoio bloco a bloco das fatias.
   Na regra de antes, as digitais exatas.
5. **Fora** (PROPOSTA de corte): o topo inclinado apoiado na torre vizinha. Em blocos ele vira uma escada em balanço: ou o Balanço o derruba,
   ou ele flutua. Fica para uma cena rara, com estudo próprio.
6. **A altura:** de 30 a ~50 andares, com a conferência do Y 319 (1.5).

### 5.2 O shopping de 4 andares, com o terraço e o edifício-garagem
1. **O SHOPPING de 4 a 6 andares**, só na megalópole. O desenho já anda por `andares` (`Estabelecimentos.java:1306-1414`).
2. **O terraço:** a laje com a mureta e a escada até ela já existem. Na decoração, ele vira um pedaço ao ar com uma zona nova (o molde da
   `LAJE_DA_CASA`: um `case SHOPPING` no `Interiores3D.comAoAr`, `:63-69`). Leva as mesas, as cadeiras de plástico, o guarda-sol e as
   lixeiras, nenhuma peça nova.
3. **O estacionamento:**
   - o descoberto da frente já existe (`:1435-1437`);
   - o **EDIFÍCIO-GARAGEM** é tipo novo. Ele leva as lajes, os pilares a cada 5 ou 6, a mureta e as `VAGA` em todo andar. A **rampa** em meio
     bloco é uma **Peca nova** (com a `laje_de_asfalto` de hoje). A guarita e a `cancela` já existem. Entra na lista do estrago de andares
     (`Arquiteto.java:1014`).
   - ⚠ **Os carros nos andares pedem mudar o Carros:** a vaga só é lida no y 0 (`carros/Vagas.java:125`).
4. **Sem passarela entre o shopping e a garagem:** seria peça no ar entre dois lotes. São dois prédios vizinhos.

### 5.3 O hipermercado
1. **O MERCADO num lote de 1 a 2 quarteirões** (o ramo pelo tamanho): o pé-direito de 6 a 8, 2 ou 3 entradas, 2 a 4 docas, o estoque maior,
   o estacionamento grande. Os pallets e a paleteira continuam valendo.
2. **Por dentro**, um pós-passe próprio:
   - a **linha de caixas** pela largura da fachada, um a cada 3;
   - os **setores** como pedaços do salão (o molde da 4A): a padaria, o açougue, o hortifrúti, as bebidas, o eletro, o bazar, a roupa e a
     farmácia, todos com as peças de hoje.
3. ⚠ **O custo:** o `caminho()` refaz a busca a cada móvel, e o salão de milhares de células é o pior caso. Medir.

### 5.4 O hospital grande
1. **Continua HOSPITAL**, com o desenho em **alas** acima de 8 andares:
   - a torre de internação, de 9 a 16 andares (o corredor e os quartos de hoje);
   - o pronto-socorro baixo com a marquise das ambulâncias (o contrato do `NoHospital`);
   - o heliponto (o `Obras4R` lê o HOSPITAL);
   - o estacionamento ou o edifício-garagem.
2. **Por dentro:** os setores **proporcionais ao porte**: um centro cirúrgico por ala, UTIs em mais andares, a maternidade com o berço e a
   cama. Nenhuma peça nova.
3. ⚠ **O risco:** as regras dos setores dependem do desenho de hoje ("o corredor de 2, o hall da escada e as 2 primeiras salas", doc 14, a
   2S). As alas têm de manter esse contrato (a lição quem-le-o-desenho-muda-junto).

### 5.5 O cassino, o museu, o teatro, os bairros e o cemitério
As Ruínas desenham e publicam a **cara de cada sala** (o molde `PostosDeSaude.caraEm`), e a decoração lê pela zona e mobília com o sorteio
dela:
- **o cassino:** o salão, o caixa, o bar, o palco e o hotel;
- **o museu:** as galerias, a reserva, a loja e o pátio das esculturas;
- **o teatro:** o foyer, a plateia, o palco, as coxias e o camarim;
- **o cemitério:** ao ar, com a capela como IGREJA.

### 5.6 Os riscos
1. **As digitais.**
   - Mudar o desenho de um tipo de hoje anda as digitais das Ruínas, do Carros e da decoração (as lições quem-le-o-desenho-muda-junto e
     o-desenho-cru-tem-leitores).
   - ⚠ As **faixas novas das ruas das cidades de hoje** (a vila 1+1, a cidade grande com 3 faixas e a diagonal) mudam os lotes e com isso
     **todas** as digitais de prédios e de interiores. É obra com regra de antes própria e rebase.
2. **O tipo novo pelos `==`:** o compilador não cobra. Grep obrigatório.
3. **A memória.**
   - Os caches de 4.000 Volumes e de 1.500 prédios mobiliados esvaziam **inteiros**. Uma cidade com milhares de prédios os esvazia por
     dentro.
   - Um arranha-céu tem ~1,9 MB.
   - Os executores de teste têm 2.560 MB (`ruinas/build.gradle:31`, `decoracao/build.gradle:30`, `dev/build.gradle:32`).
   - O vazamento de memória dos testes das Ruínas segue aberto (a memória autoauditoria-final-feita: "pede um heap dump").
   - PROPOSTA: o cache por tamanho e um índice dos prédios por célula (hoje todo chunk percorre todos os prédios da planta,
     `Mobiliar.java:133-136`).
4. **O tempo:** a metrópole de ~980 prédios travou 5,4 s. A megalópole (o "5 vezes" é de área? De raio daria 25× a área), a torre alta, o
   hiper e o andar aberto pedem medida.
5. **O medidor:** a caminhada parte das vilas e não vê o miolo da megalópole (a lição a-caminhada-nao-ve-o-lugar-raro): ela pede um censo
   próprio. As torres repetidas vão acender a assinatura "silhueta".
6. **Nada flutuando:** o terraço, a rampa, as fatias do quebrado e o pedestal entram nos `Presos*Test` e na regra do mundo na conta.

### 5.7 O esforço (uma frente é um subagente do começo ao fim: 25 a 95 M, 5 a 19 pontos)
| frente | o que faz | estimativa |
|---|---|---|
| R1, Ruínas | o arranha-céu (até ~50 andares, as silhuetas, o quebrado com o Balanço) e a torre residencial alta | 1 frente (70 a 95 M) |
| R2, Ruínas e o contrato do Carros | o shopping de 4 a 6, o terraço, o edifício-garagem e as vagas por andar, o hipermercado | 1 frente (70 a 95 M) |
| R3, Ruínas | o hospital em alas, a mansão, o condomínio, o barraco | 1 a 1,5 frente |
| R4, Ruínas | o cassino com o hotel, o museu, o teatro, o MONUMENTO, as caras das salas | 1 frente |
| R5, Ruínas e decoração | o cemitério nos 3 portes e as peças exclusivas | 1 frente |
| D1, decoração | o escritório lotado, os setores e os caixas do hiper, o terraço, os setores do hospital grande, o hotel | 1 frente (50 a 80 M) |
| D2, decoração | o cassino, o museu e o teatro (as ~8 peças), o lazer ao ar do condomínio e da mansão | 1 frente |

**O total:** ~7 a 8 frentes, **de 400 a 700 M equivalentes e de 80 a 140 pontos da semanal** (estimativa do levantador).
- **A ordem:** Ruínas, depois Carros, depois decoração (a lista §7.1).
- **A dependência:** tudo depende da planta da megalópole (outro levantador).
- **O ritmo:** uma frente por vez e um build por vez (a memória vaga-um-build-por-vez).

---

## 6. O que não achei e os pontos ambíguos
- **Não achei** teatro, museu, cassino, cemitério, hotel, favela, condomínio, mansão, edifício-garagem, rampa, lápide, grafite nem pichação.
  Também não achei a trava da altura máxima na Construcao.
- **Não medi nada:** o custo e a memória são contas do levantador.
- **"A torto e a rodo":** PROPOSTA de leitura, "em grande quantidade, por todo lado" (as torres cheias de papéis, arquivos, computadores,
  monitores e bebedouros). Confirmar com o dono.
- **Sonda, Iga, Pague Menos, Viracopos e Vera Cruz** são só porte e clima, nenhuma marca.
- **"O cassino em prédio gigantesco":** PROPOSTA de leitura, a torre com o pódio e o hotel.
- **"O shopping com terraço":** PROPOSTA de leitura, o terraço na laje. A outra leitura é o estacionamento no teto. Confirmar.
- **A usina nuclear:** o inventário de 17/10/2026 a marcava "fora pela lore e pela regra do minério" (`inventario.md` §6.6). O pedido de
  14/11/2026 a pede: conferir com o dono a regra dos minérios (o urânio).
