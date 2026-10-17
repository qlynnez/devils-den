# O julgamento da decoração parte 3 (rodada 1)

atualizado: 17/10/2026
cobre: o veredito do juiz para os 320 candidatos das 8 equipes de ideias da decoração parte 3 (40 cada: emergência, militar, saúde, aeroporto, indústria e mineração, rua e mobilidade, comércio e casa, lacunas), conferidos contra o [[inventario]] do que já existe e contra as regras firmes: aceito, fundido num aceito ou rejeitado, com o motivo e a nota (1 a 5: imersão × novidade × viabilidade). Mais as repetições entre as equipes, os objetos que se repetem dentro dos itens aceitos, as capacidades novas que os itens pedem, os desenhos de hoje que mudam, os nomes de ambiente que colidem, as perguntas ao dono e as lacunas que ficam para a próxima rodada. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "Os cortes da variação e a decoração parte 3"): "pelo menos 100
decorações novas", e o segundo passo do workflow: um agente que julga as sugestões (o que faz sentido; se algum agente alucinou ou repetiu
o que já existe).

## O resultado

- **320 candidatos: 289 aceitos, 24 fundidos num aceito, 7 rejeitados.** Dos 289, **10 são capacidades** (não são decoração: abrem o
  lugar para as outras). As **decorações aceitas são 279**, quase 2,8 vezes a meta.
- **As notas dos aceitos:** 26 com nota 5, 139 com nota 4, 124 com nota 3. **Só as decorações de nota 4 e 5 já são 155**, acima da meta.
  Proposta do agente: a lista a executar começa pelas notas 5 e 4 e pelas capacidades que elas pedem; as de nota 3 são o complemento (a
  maioria é a peça que define um cômodo novo, que sem ela fica vazio) e são as primeiras a cortar se a lista ficar grande demais.
- **O problema achado foi a repetição, não a alucinação.** 24 candidatos repetiam o objeto real de outra equipe (11 deles da equipe das
  lacunas): viraram um só, e o que o repetido trazia de novo (uma variação, um lugar) passou para o sobrevivente. Os 7 rejeitados são de
  pouco valor (quase iguais a algo que existe ou a outro aceito). **Nenhum foi rejeitado por já existir, por alucinação ou por quebrar
  regra:** as equipes leram o inventário e o código, e as afirmações que conferi bateram (a seção abaixo). O que achei foram duas
  dependências não ditas (a variante cheia da mesa de escritório; o raio de 10 m dos veículos) e quatro citações do dono que não estão no
  registro do pedido; ficam anotadas, sem mudar o veredito.
- **As áreas que o dono nomeou estão todas cobertas:** os bombeiros, a polícia, o presídio, os militares e as bases, as farmácias e os
  hospitais, os aeroportos (as bagagens, os assentos, os televisores, as esteiras e as filas), as indústrias (as máquinas, as esteiras, o
  processamento), o metrô (os posters), as prateleiras quebradas do mercado, o lixo de verdade e os jornais, a mineradora com os veículos,
  a moto da polícia e o patinete.

## Como julguei

- **Aceito:** novo (não está no inventário, nem como estado, forma, variante ou acessório de algo que existe), dentro das regras, com
  lugar claro e viável. O que foi proposto antes e nunca chegou ao jogo (inventário 5.5) conta como novo, com a origem citada.
- **Fundido:** o mesmo objeto real (ou o mesmo id) proposto por duas equipes. Fica o que cobre mais; o fundido traz as variações e os
  lugares que o outro não tinha. É a regra do plano da variação: um desenho por objeto real. Nenhuma repetição veio vazia (todas traziam
  alguma coisa), então nenhuma foi rejeitada como "repetido entre agentes".
- **Rejeitado:** só por pouco valor (nota 2): quase igual a algo que existe ou a outro aceito, ou pequeno demais para valer um bloco.
- **A nota (1 a 5)** mistura a imersão (o jogador nota e o mundo fica mais real), a novidade e a viabilidade: o que o mod já sabe fazer conta
  a favor; a capacidade nova, o desenho de hoje mudado e o Mecanismo novo dos veículos contam contra. No fundido, a nota é a da ideia, que
  sobrevive no outro. Nas capacidades, a nota diz quanto elas destravam.

## O que conferi no código e nos docs (só leitura)

- **A variante tem teto:** `BlocoMovelComVariante.MAXIMO = 5` (a propriedade vai de 0 a 5), e a mesa de escritório já usa os 6 desenhos.
  A `central_de_radio` (a "variante 7" da mesa) e a `maquina_de_escrever` (a "variante 8") pedem subir o MAXIMO, o que muda o blockstate de
  todos os móveis com variante. Dependência não dita: anotada nos dois, sem rejeitar.
- **O raio dos veículos:** todo canto de um veículo fica a no máximo 10 m da origem (o RAIO de `TipoDeCarro`). A escada erguida do
  `auto_escada` (até o 4º a 8º andar) passa dele: a cena pede a exceção ou a escada em peças (como as seções do avião). A recolhida cabe.
- **Bateram com o código:** o `case LOTE -> ... Ambiente.GALPAO` do `InterioresDaIndustria` (o `galpao_pela_planta`); as catracas como a
  GRADE em |ds| = 17 do `PlanoDoMetro` (a `catraca`); o `PrediosDoPresidio.patioDosVeiculos`, o molde do pátio da delegacia e das baias dos
  bombeiros; as fichas de `PICAPE_DUPLA`, `CAMINHAO_TANQUE` (os extras são só os espelhos e o quebra-sol), `CAMINHAO_BAU`, `BASCULANTE`
  (136 × 40), `POLICIA` (o giroflex 85% e o impulsor 70%) e `MOTO` (30 × 12); a bicicleta sempre com as rodas e a moto nunca sem roda
  (`Frota`); o `Comodos.distancia`; o `cotaEm` e o `arrancadoEm` do metrô; o `Carga.manchasPerto`, o `Sinalizacao.pontosDeOnibus`, o
  `Pinturas.coerenteMilitar`, o `Interiores.SAL_CENAS`, o `FiosRenderer` e o `HashDeAntes`.
- **Bateram com os docs:** o [[16-as-bases-militares]] ("pátio vazio demais"; a barraca onde "o jogador não fica de pé"), o
  [[09-os-carros]] (o helicóptero de 12,7 m com o rotor de 14 m), o estudo da parte 2 (B3: "o telefone e o rádio de base" como variante da
  mesa, e só o telefone entrou), o pedido de 08/10/2026 ("mais presença nas ruas da polícia") e o de 17/10/2026 ("ainda não vi nenhuma
  moto de polícia").
- **A frase do "jogo quadrado para crianças"** (07/10/2026), citada pela equipe da saúde no necrotério, foi dita sobre a cruz vermelha da
  ambulância (não precisar do batimento cardíaco), não sobre o tom do jogo: a pergunta do necrotério continua aberta.

### As citações do dono que não estão no registro (a trava de coerência)

O registro do pedido (`docs/design/01-capitulo-1-ambientacao.md`, 17/10/2026) diz, dos aeroportos, "os tipos de bagagens, os assentos, os
televisores, as esteiras e as filas"; do metrô, "posters nas paredes, coisas do gênero"; e do patinete, "como outro veículo urbano". As
equipes citaram como do dono, entre aspas, quatro coisas que não estão lá:

| citação | equipe | nos itens |
|---|---|---|
| "os tratores" | aeroporto | `rebocador_de_avioes` |
| "os dollies" | aeroporto | `carreta_de_conteiner` |
| "tombado, encostado, as estações" | rua e mobilidade | `patinete`, `estacao_de_compartilhados` |
| "mapas de linha SEM texto" | rua e mobilidade | `mapa_do_metro` |

Podem ter vindo do ditado original, que o registro resumiu. Fica para o dono dizer se disse. Os itens valem por si: o veredito não muda.

## As repetições entre as equipes (os 24 fundidos)

| fundido (equipe) | sobrevivente (equipe) | o que o fundido traz |
|---|---|---|
| `reboque_de_sinalizacao` (emergência) | `reboque_militar` (militar) | a seta de lâmpadas e a pintura de obra e da polícia; a torre de luz era a mesma. O sobrevivente vira "o reboque", um tipo só com os corpos |
| `armarios_arrombados` (emergência) | `estado_aberto` (comércio e casa) | o armário de bombeiro e o de armas abertos (o de armas é pergunta ao dono) |
| `bancada_de_radio` (militar) | `central_de_radio` (emergência) | a forma militar (os rádios oliva, a chave de Morse) e o estado saqueado |
| `carrinho_porta_bandejas` (militar) | `carrinho_de_assadeiras` (comércio e casa) | as bandejas do bandejão e os refeitórios |
| `turbina_no_berco` (militar) | `motor_no_berco` (aeroporto) | a turbina fina do caça |
| `carrinho_de_partida` (militar) | `gerador_de_solo` (aeroporto) | a pintura oliva, a linha de voo e o hangar do caça |
| `plataforma_de_manutencao` (aeroporto) | `plataforma_de_manutencao` (militar) | o degrau faltando e a encostada no motor |
| `prateleira_de_remedios_desabada` (saúde) | `gondola_com_andar_caido` (comércio e casa) | a prateleira de remédios na mesma ideia do andar caído |
| `cartaz_de_saude` (saúde) | `cartaz_colado` (rua e mobilidade) | os 6 pictogramas de saúde e o cartaz de dentro (no CIMA) |
| `bancada_de_laboratorio` (indústria e mineração) | `bancada_de_laboratorio` (saúde) | os tampos da química, do cimento e da mina, a capela e o laboratório da indústria |
| `fardo_de_sucata` (indústria e mineração) | `fardo_de_reciclavel` (lacunas) | a forma de sucata de carro nas cores reais |
| `mapa_da_cava` (indústria e mineração) | `mapa_de_operacoes` (militar) | a planta da cava (os anéis das bancadas) e a foto aérea |
| `sacos_de_cimento` (comércio e casa) | `material_de_obra` (lacunas) | a loja de material de construção, a garagem e o quintal |
| `placa_de_alta_tensao` (lacunas) | `placa_de_seguranca` (indústria e mineração) | o retângulo branco com o raio vermelho e as torres |
| `bobina_de_cabo` (lacunas) | `carretel_de_cabo` (indústria e mineração) | a deitada como mesa improvisada |
| `carrinho_de_mao` (lacunas) | `carrinho_de_mao` (comércio e casa) | o de cabeça para baixo, a feira e o aterro |
| `carrinho_de_catador` (lacunas) | `carroca_de_catador` (rua e mobilidade) | a carga de sucata e o sem uma roda |
| `outdoor` (lacunas) | `painel_de_anuncio` (rua e mobilidade) | as camadas velhas, o tombado, os lotes vazios e os telhados |
| `guarda_sol` (lacunas) | `mesas_na_calcada` (comércio e casa) | a feira e o quintal |
| `parquinho_quebrado` (lacunas) | `parquinho_quebrado` (rua e mobilidade) | o pórtico tombado e o trio desmontado |
| `riscos_na_parede` (lacunas) | `riscos_na_parede` (emergência) | as marcas de altura da casa |
| `corda_de_lencois` (lacunas) | `teresa` (emergência) | o colchão dobrado sobre a concertina |
| `churrasqueira` (lacunas) | `churrasqueira` (comércio e casa) | a pré-moldada, a de tambor e a laje |
| `banca_de_jornal` (lacunas) | `banca_de_jornal` (rua e mobilidade) | a queimada e a só armação |

**Para a próxima rodada de lacunas:** a equipe das lacunas repetiu 11 ideias das outras. A rodada seguinte precisa receber a lista dos
aceitos (esta tabela e a dos vereditos), não só o inventário.

## O mesmo objeto em itens diferentes (um desenho só, sem fundir os itens)

Os itens são diferentes, mas um objeto dentro deles é o mesmo: quem executar faz o desenho uma vez.

- **A lata de conserva:** a `latinha` (a aberta) e os `produtos_no_chao` (a fechada).
- **O copo americano:** o `copo_descartavel` e os `cacos_de_louca`.
- **As notas de dinheiro:** o bloco é o das `cedulas_espalhadas`; a `caixa_registradora_arrombada` o usa.
- **A bandeja do bandejão:** a `bandeja_da_cela` e a forma das bandejas do `carrinho_de_assadeiras`.
- **O saco de cimento empedrado:** o `material_de_obra` (a pilha) e os `miudos_dos_silos` (o solto).
- **O abafador de ouvido:** os `miudos_do_patio` e os `epis_largados`.
- **O capacete de obra:** o dos `epis_largados` (no chão) e o dos `capacetes_no_gancho` de hoje.
- **O calçado:** os `coturnos`, as botinas dos `epis_largados`, as botas do `epi_de_prontidao`, o tênis, o chinelo e o sapato dos
  `objetos_perdidos` e o tênis do `preso_no_fio`: um gerador só, cada um no seu desenho.
- **A mochila:** a `mochila` (a escolar e a cargueira) e a de campanha do `equipamento_de_soldado`.
- **O calço e o macaco tripé:** o `calco_de_roda` e o `macaco_de_aviao` servem ao `caca_em_manutencao`.
- **A pintura de resgate do helicóptero:** a do `helicoptero_amarrado_e_de_resgate` e a do `heliponto_completo`.
- **O guarda-sol e a caixa de isopor:** o guarda-sol das `mesas_na_calcada` e o do carrinho de picolé do `comercio_ambulante`; a
  `caixa_de_isopor` e a do ambulante.
- **As revistas:** as do `jornal_dobrado`, do `expositor_de_revistas` e da `banca_de_jornal`.
- **As imagens dos anúncios:** um jogo de imagens só para o `painel_de_anuncio` e o `cartaz_colado`.
- **A sacola:** a da `sacola_enganchada` e a do `preso_no_fio` (na árvore).
- **A cabeça do sinal com as lentes:** o sinal da `via_do_metro` e o `sinal_de_mastro`.
- **A tela plana e o assento:** o `monitor_de_voo` e o `assento_de_embarque` emprestados ao metrô pelo `metro_na_decoracao`.
- **A esteira:** a `esteira_de_bagagem` e a `esteira_de_roletes` são a mesma família de desenho.

## As capacidades novas que vários itens pedem

- **Pendurar no teto outro bloco que não a luminária:** a `cortina_de_trilho`, o foco da `mesa_cirurgica_e_foco`, a
  `placa_de_pictograma`, o `monitor_de_voo` pendurado, o `painel_de_palhetas` suspenso.
- **A parede no alto** (o 2º e o 3º bloco do pé-direito duplo): o `painel_de_palhetas`.
- **Pôr fora dos `Predio`:** o `metro_na_decoracao` e os `interiores_da_base` (as obras das bases). O bloqueio e o acampamento continuam
  pelas Ruínas.
- **A calçada da frente** (o ao ar defronte da loja e da casa, fora da cota do lixo): as `mesas_na_calcada`, a `gaiola_de_botijoes`, o
  `cena_bota_fora`, a `barricada_dos_moradores`; e o `cartaz_colado` na face de fora.
- **O ENGANCHADO** (na cerca, na grade, no galho): a `sacola_enganchada`.
- **O quintal e a laje:** o `quintal_e_varanda`, a `churrasqueira`, a `cadeira_de_fio`, a `rede_de_dormir`.
- **O ao ar na escola** (a quadra, o pátio de terra): a `mesa_de_pingue_pongue`, os `pneus_pintados_enterrados`, as `bandeirinhas`.
- **A variante:** subir o MAXIMO (a `central_de_radio` e a `maquina_de_escrever`); a variante num guardado (o `armario_do_soldado`); a
  variante num móvel de dois blocos (a colcha do `quarto_de_crianca`, a cama do `leito_de_uti`).
- **O pós-passe da parte 2 na indústria:** o `galpao_pela_planta`, e por ele o `relogio_de_ponto`, a `placa_de_seguranca` e o
  `abrigo_de_mangueira` nos prédios da indústria.
- **Os enfeites nos fios** (o `FiosRenderer`): a `fita_zebrada` (um segundo material, as pontas fora dos postes) e o `preso_no_fio`.
- **O vento da cidade** (um rumo sorteado por cidade): o `lixo_acumulado`, a `sacola_enganchada`, a folha presa do `jornal_dobrado`.
- **O Mecanismo novo dos veículos:** o giro e as três juntas da `escavadeira_hidraulica`, a articulação da `pa_carregadeira`, a torre até
  90 graus da `perfuratriz`, a caçamba basculada do `caminhao_fora_de_estrada`, o corpo inclinado do `tombador_de_caminhao`; e a exceção
  do RAIO para a escada erguida do `auto_escada`.
- **Os contratos novos das Ruínas:** o retângulo do pátio da delegacia, das baias e do pátio de trás dos bombeiros e dos cômodos do
  presídio; as consultas do metrô; as estações de aluguel.
- **Os lugares novos:** a `mineradora`, o `lixao_da_vila`, a `borracharia_de_estrada`, o `posto_de_saude` (um tipo de prédio) e a
  `queda_de_helicoptero`.

## Os desenhos de hoje que mudam (a digital dos desenhos muda: o dono decide)

O `poste_de_descida` (o furo na laje dos bombeiros); os `comodos_do_quartel_e_da_delegacia` (as paredes do andar de cima da delegacia); o
`balcao_de_check_in` e a `esteira_de_restituicao` (o terminal); a `catraca` e o `portao_sanfonado` (o metrô e as fachadas); o
`trecho_de_correia` (as esteiras dos silos e do alto-forno); a `calcada_de_cada_lote` (toda calçada); a `garagem_da_casa` e a varanda
larga do `quintal_e_varanda` (a casa); a `porta_giratoria` (o banco); o `andaime_com_tela` (o esqueleto); a `tabela_de_basquete` (as
quadras); as `antenas_da_base`, a `barraca_grande` e a `pista_de_obstaculos` (as bases); o `tombador_de_caminhao` (os silos). Os que entram
no fim do desenho com o sorteio próprio mantêm a sequência de antes (a prova do limite do hash, como os pallets do mercado).

## Os nomes de ambiente que colidem

- **ALOJAMENTO:** os `comodos_do_quartel_e_da_delegacia` (os bombeiros) e os `interiores_da_base` (o quartel militar) pedem o mesmo nome
  com receitas diferentes: um ambiente com a receita pelo tipo do prédio, ou dois nomes.
- **LABORATORIO:** o do hospital (`setores_do_hospital`) e o da indústria e da mina (a bancada fundida): um ambiente, o tampo pelo lugar.
- **REVISTA:** a do terminal (`ambientes_do_aeroporto`) e a do presídio (`comodos_do_presidio`): a mesma, como o plano já previa.
- **OBRA:** o ESQUELETO ganha um ambiente só (a `betoneira`, os `sacos_de_cimento` e a `cena_obra_parada` pediam três nomes).
- **OFICINA:** a oficina de costura do presídio (`comodos_do_presidio`) não é a oficina de hoje (a do posto): pede nome próprio.
- **CONSULTORIO:** o do hospital e o do posto de saúde: o mesmo.

## As perguntas ao dono (antes de executar)

1. **Os números pintados** fora do que já vale (a pista, o pátio, os veículos militares): o número do portão e da esteira dentro do
   terminal, o número da frota dos caminhões da mina, os números do túnel e da plataforma do metrô, o colete do mototáxi.
2. **O armário de armas aberto e vazio** (no `estado_aberto`): vale, ou fica sempre fechado (a regra das armas)?
3. **O necrotério** (`camara_fria_de_gavetas`), mesmo sem corpo nenhum: entra?
4. **Os filmes de raio-x com os ossos** (o `negatoscopio`): sim, ou só o filme escuro?
5. **O carrinho de bebê vazio:** vai junto com a pergunta 14 (o berço).
6. **A carga "minério" da gôndola do trem** vira o rachão da mineradora? (a divergência 3 do inventário)
7. **A cela do presídio** (a divergência 2 do inventário): decidir antes dos `comodos_do_presidio`.
8. **O orelhão:** a pergunta 15 (de quem é o lugar da rua).
9. **As figuras do sanitário** na `placa_de_pictograma` (as silhuetas, sem rosto).
10. **A lenha da fogueira junina** das `bandeirinhas` (empilhada, nunca acesa): entra?
11. **As quatro citações sem registro** (a seção acima).
12. **Uma imagem do `painel_de_anuncio`** ("a garrafa escura e a onda branca num fundo vermelho") lembra uma marca real: proposta do agente,
    trocar por outra.
13. **As fotos de antes do terminal** deixam de valer com os `ambientes_do_aeroporto`.

## As lacunas que ficam (para a próxima rodada)

- **A escola por dentro:** a secretaria, a biblioteca e a cantina (inventário 6.5): nenhum candidato.
- **O banheiro** (4 móveis): só o `estado_quebrado` (a privada sem a tampa, o box sem o vidro).
- **A estação de trem por dentro** (ainda é escritório): só a `balanca_decimal`.
- **O cabeleireiro e a loja de eletrônicos:** quase nada novo.
- **O presídio:** o parlatório, a cozinha, as guaritas e o pátio dos veículos.
- **O aterro:** a administração, a guarita e a cabine da balança continuam vazias.
- **A guarita do estacionamento, os tanques do aeroporto, as pistas de terra, a rotatória e as sacadas.**
- **O ermo** (nenhum objeto solto) e as quedas no ermo (só o `carrinho_de_bordo`).

## A tabela dos vereditos (320)

A nota vai de 1 a 5 (imersão × novidade × viabilidade). "Funde em" só nos fundidos. Os ids repetidos entre equipes (7 pares) se separam
pela equipe.

### A equipe da emergência (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 1 | `moto_da_policia` | aceito | bom | 5 | | Pedido direto do dono (inventário 4.4 e 6.1: não existe). Silhueta nova na rua, o cavalete central e a dupla dos batedores; a da calçada num sorteio próprio, sem mexer na Mistura. |
| 2 | `camburao` | aceito | bom | 4 | | A picape com o xadrez sobre a PICAPE_DUPLA (conferida): só a pintura e um acessório. Troca viaturas, não aumenta; conversa com o ônibus de presos e as celas. |
| 3 | `acessorios_da_viatura` | aceito | bom | 3 | | Cinco extras novos na POLICIA (hoje só o giroflex e o impulsor, conferido). O microfone pendurado e o colete contam a saída às pressas. Conferir a textura de 256. |
| 4 | `fita_de_pregos` | aceito | bom | 3 | | Peça nova do bloqueio (hoje o cone, o cavalete e a barreira: 2.6) e a integração com os pneus no aro da fila (o item 7 de 16/10/2026). |
| 5 | `fita_zebrada` | aceito | bom | 4 | | O sinal universal sem palavra. Pede o block entity fios com um segundo material e pontas fora dos postes; a interdição dá cena ao prédio destruído. |
| 6 | `estados_do_cone_e_do_cavalete` | aceito | bom | 3 | | Estados novos de blocos que existem (hoje só em pé e caído, 2.6): a pilha, o pisca, o partido e o esmagado. Leva o cone ao quartel, ao pátio e à obra. |
| 7 | `reboque_de_sinalizacao` | fundido | fundido_em_outro | 3 | `reboque_militar` | O mesmo reboque de um eixo: a torre de luz é a do reboque_militar. Vira um tipo só (o reboque) com os corpos seta e torre e a pintura de obra e da polícia. |
| 8 | `base_comunitaria` | aceito | bom | 3 | | A cabine da polícia na praça, a "presença nas ruas" do pedido de 08/10/2026 (conferido), feita dos blocos de hoje e do contêiner. A praça é pobre (6.4). |
| 9 | `armario_de_provas` | aceito | bom | 3 | | Móvel novo da delegacia, com o conteúdo à vista pela tela e o arrombado com os sacos no chão; pode ser o guardado. Nenhuma arma. |
| 10 | `mesa_de_interrogatorio` | aceito | bom | 4 | | Proposta do plano da decoração (5.5) e nunca feita; troca a ilha de escritório do interrogatório de hoje. A argola e as algemas abertas contam sem palavra. |
| 11 | `espelho_falso` | aceito | bom | 3 | | Define a sala do interrogatório com a mesa chumbada; usa a rachadura da vidraça da 2G e a emenda da longarina. |
| 12 | `central_de_radio` | aceito | bom | 4 | | O rádio de base da parte 2 (B3, conferido) não entrou; a central com o carregador de rádios é nova. Absorve a bancada_de_radio (a forma militar). Atenção: a variante na mesa pede subir o MAXIMO da VAR (5): a mesa já usa os 6 desenhos. |
| 13 | `quadro_de_investigacao` | aceito | bom | 4 | | As fotos sem rosto e o barbante são a imagem da investigação; o mural (5.5) era só a cortiça. O mapa da cidade sem palavra é novo. |
| 14 | `maquina_de_escrever` | aceito | bom | 3 | | Quebra o monitor apagado em toda mesa da delegacia. Atenção: a mesa de escritório já tem as 6 variantes (MAXIMO = 5): pede ampliar a propriedade. |
| 15 | `fichario` | rejeitado | pouco_valor | 2 | | Fica entre o arquivo de aço, o arquivo revirado, os papéis espalhados e as caixas de arquivo (aceitas): o ganho é pequeno para um bloco novo. |
| 16 | `canto_da_identificacao` | aceito | bom | 3 | | A régua sem número e a câmera no tripé fazem o canto da foto de fichamento; nenhuma câmera existe. |
| 17 | `riscos_na_parede` | aceito | bom | 4 | | O detalhe mais barato e mais forte da cela (6 móveis, 6.4); risco não é letra. Absorve o de lacunas (as marcas de altura na casa). |
| 18 | `bandeja_da_cela` | aceito | bom | 3 | | Objeto pequeno e distinguível que a cela não tem. A bandeja é o mesmo desenho das bandejas do carrinho_de_assadeiras. |
| 19 | `grade_arrombada` | aceito | bom | 3 | | Estados novos da grade e da porta da cela (hoje inteira, gasta e aberta, 1.2): a fuga contada na delegacia. |
| 20 | `armarios_arrombados` | fundido | fundido_em_outro | 3 | `estado_aberto` | O mesmo estado ABERTO do estado_aberto (o armário de aço está nos dois). Traz o de bombeiro e o de armas; o de armas aberto e vazio é pergunta ao dono (a regra 5.1). |
| 21 | `patio_de_apreensao` | aceito | bom | 4 | | O cemitério de motos no pátio de trás (hoje só tambores e pneus), com os veículos de hoje. Pede o pátio publicado no molde do patioDosVeiculos (conferido). |
| 22 | `teresa` | aceito | bom | 3 | | A fuga contada por objeto, raríssima. Absorve a corda_de_lencois (o colchão dobrado na concertina). |
| 23 | `epi_de_prontidao` | aceito | bom | 4 | | O cabideiro e o kit de saída rápida definem a garagem do quartel, hoje com a receita genérica (6.1); a farda é vazia, sem rosto. |
| 24 | `suporte_de_epr` | aceito | bom | 3 | | O equipamento de respiração do quartel; o único cilindro de hoje é o de oxigênio da enfermaria. |
| 25 | `roupa_de_protecao_quimica` | aceito | bom | 4 | | A roupa vazia e o contador de radiação mudo ancoram o quartel na lore sem mudá-la. |
| 26 | `desencarcerador` | aceito | bom | 3 | | As ferramentas de resgate não existem; servem à garagem e à cena do carro_do_teto_cortado. |
| 27 | `escada_prolongavel` | aceito | bom | 3 | | Hoje a escada só existe desenhada no teto do caminhão; como bloco, vai ao suporte da garagem e à torre de treino. |
| 28 | `poste_de_descida` | aceito | bom | 4 | | Proposto na parte 2 (5.5) e nunca feito: o mais icônico do quartel. Muda o desenho dos bombeiros (o furo na laje): a digital muda, o dono decide. |
| 29 | `mangueira_estendida` | aceito | bom | 3 | | A mangueira enrolada que se desenrola: estado que vira decoração nova e guia o olhar até o caminhão e o hidrante. Seca. |
| 30 | `caminhao_na_baia` | aceito | bom | 4 | | O caminhão atrás da porta e a baia vazia com a mancha de óleo (a lista B, 5.5). Pede as baias publicadas pelas Ruínas. |
| 31 | `mangueiras_e_corda_da_torre` | aceito | bom | 3 | | A torre de treino é um poço vazio (2.15); o que pende dela se vê de longe. |
| 32 | `sirene_de_alerta` | aceito | bom | 4 | | Objeto de rua novo que ancora a lore (o último aviso) e marca o horizonte; mudo e apagado. |
| 33 | `hidrante_de_coluna` | aceito | bom | 5 | | Conferido como inexistente (6.6); o objeto de calçada mais "bombeiro". Seco; o batido conversa com o carro do NoPoste. |
| 34 | `abrigo_de_mangueira` | aceito | bom | 3 | | O equipamento de incêndio de parede que todo prédio comercial tem; hoje só o extintor (1.2). |
| 35 | `frota_dos_bombeiros` | aceito | bom | 3 | | Pinturas e acessórios novos sobre o tanque, o baú e a picape dupla (conferidos): o mesmo caminhão em todo quartel é a cara de padrão. |
| 36 | `auto_escada` | aceito | bom | 3 | | Veículo novo. Atenção: a escada erguida até a janela passa do RAIO de 10 m dos veículos (TipoDeCarro): a cena pede a exceção ou a escada em peças; a recolhida cabe. |
| 37 | `persianas_abertas` | aceito | bom | 3 | | O dentro do caminhão de bombeiro (hoje só a persiana de trás abre); o vazio conta o saque. |
| 38 | `cci_do_aeroporto` | aceito | bom | 3 | | Os bombeiros do aeroporto usam o caminhão da cidade; o CCI perto do avião destruído conta que tentaram. |
| 39 | `carro_do_teto_cortado` | aceito | bom | 4 | | A assinatura do resgate e a primeira cena da rodovia; junta o carro, o desencarcerador, os cones e o caminhão. |
| 40 | `comodos_do_quartel_e_da_delegacia` | aceito | bom | 4 | | Capacidade necessária: sem ela as peças novas caem na mesma sala. Atenção: o ALOJAMENTO também é pedido pelos interiores_da_base (um nome com a receita pelo prédio, ou dois). |

### A equipe militar (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 41 | `interiores_da_base` | aceito | bom | 5 | | Capacidade necessária: a maior lacuna do foco (nenhum interior nas bases, 6.1). Copia a conta do InterioresDaIndustria (existe); os móveis da base dependem dela. |
| 42 | `beliche_do_quartel` | aceito | bom | 4 | | A roupa de cama sorteada quebra a fila igual; o despencado é estado novo (o beliche é IG, sem variante). |
| 43 | `armario_do_soldado` | aceito | bom | 3 | | O verde-oliva do quartel (o armário de soldado do plano, 5.5). O aberto e o arrombado vêm do estado_aberto (um estado só). Atenção: variante num guardado ainda não existe. |
| 44 | `coturnos` | aceito | bom | 4 | | O objeto que mais diz "aqui dormia um soldado"; não existe calçado. É da família do calçado (as botinas, o tênis, o chinelo): o mesmo gerador. |
| 45 | `bau_de_pe_de_cama` | aceito | bom | 4 | | Guardado novo para o loot overhaul (sem o baú do jogo) e o ritmo da fileira de beliches. |
| 46 | `equipamento_de_soldado` | aceito | bom | 4 | | A mochila, o saco e os capacetes dão vida ao alojamento e ao ninho, sem emblema. A mochila de campanha divide o gerador com a mochila do aeroporto. |
| 47 | `partida_as_pressas` | aceito | bom | 4 | | Cena rara feita só de objetos, sem arma, no lugar mais regular do jogo; uma por base no máximo. |
| 48 | `caldeirao_basculante` | aceito | bom | 3 | | A panela de 100 L dá cara de rancho ao refeitório da base, do presídio e da indústria; seca. |
| 49 | `carrinho_porta_bandejas` | fundido | fundido_em_outro | 3 | `carrinho_de_assadeiras` | O mesmo objeto real (a estante de rodinhas com as corrediças): vira a forma das bandejas do carrinho_de_assadeiras, nos refeitórios. |
| 50 | `maca_de_lona` | aceito | bom | 3 | | A maca de campanha é outro objeto que a maca aprovada (a de rodas, 5.4); dá a enfermaria de campanha. |
| 51 | `barraca_grande` | aceito | bom | 4 | | Conserta o que o doc 16 diz fraco (conferido: "o jogador não fica de pé dentro dela"); dá o hospital e o comando. |
| 52 | `bancada_de_radio` | fundido | fundido_em_outro | 3 | `central_de_radio` | O mesmo móvel (a estação de rádio de base): a bancada oliva com a chave de Morse vira a forma militar da central_de_radio, com o estado saqueado. |
| 53 | `radio_de_campanha` | aceito | bom | 4 | | O rádio de mochila, o telefone de campanha e o carretel são outros objetos que a estação de base; o ninho e a guarita hoje vazios. |
| 54 | `mapa_de_operacoes` | aceito | bom | 4 | | A carta sem letra diz "comando"; absorve o mapa_da_cava (o mesmo papel com as curvas de nível). |
| 55 | `gerador_de_campanha` | aceito | bom | 4 | | Não existe gerador; o saqueado sem o alternador conversa com a lore (a energia é a moeda). |
| 56 | `antenas_da_base` | aceito | bom | 4 | | A silhueta da base de longe e a casinha da sala de rádio; o estai foi corte da 1E (5.5) e entra citado. |
| 57 | `cunhetes_vazios` | aceito | bom | 3 | | O paiol precisa de objeto, e o objeto é o vazio; vale a regra das armas (vazios, sem estêncil). |
| 58 | `caixa_militar_aberta` | aceito | bom | 4 | | Formas novas da caixa militar (hoje só o rumo, 2.6): o espalhado e o saqueado do pedido. |
| 59 | `paiol_arrombado` | aceito | bom | 4 | | A leitura do paiol vazio que o dono pediu, contada pela porta no chão e pelas caixas abertas. |
| 60 | `plataforma_de_manutencao` | aceito | bom | 3 | | O hangar não tem móvel (6.2); absorve a do aeroporto (o mesmo id e o mesmo objeto) e vale nos dois hangares. |
| 61 | `extintor_sobre_rodas` | aceito | bom | 3 | | A carreta de pó da linha de voo e do heliponto; o extintor de hoje é o pequeno de parede. |
| 62 | `turbina_no_berco` | fundido | fundido_em_outro | 4 | `motor_no_berco` | O mesmo objeto real (o motor a jato no berço, uma PECA): a turbina fina do caça vira a segunda forma do motor_no_berco. |
| 63 | `pa_do_rotor` | aceito | bom | 3 | | Hoje o rotor arrancado some (doc 09); as pás em volta do helicóptero contam a batida. |
| 64 | `caca_em_manutencao` | aceito | bom | 4 | | Dá a cada caça a sua história (o caça só varia no grau). Os calços e o macaco tripé usam o desenho do calco_de_roda e do macaco_de_aviao. |
| 65 | `carrinho_de_partida` | fundido | fundido_em_outro | 4 | `gerador_de_solo` | O mesmo objeto real (a fonte de força de solo) proposto pelas duas equipes: traz a pintura oliva, a linha de voo e o hangar do caça. |
| 66 | `console_de_radar` | aceito | bom | 3 | | A tela redonda é a forma que todo mundo reconhece; a torre militar é vazia e a civil é escritório (6.5). |
| 67 | `helicoptero_amarrado_e_de_resgate` | aceito | bom | 3 | | Extras novos num veículo que só varia no grau; a pintura de resgate serve também ao heliponto_completo. |
| 68 | `cadeira_de_campanha` | aceito | bom | 3 | | A mesa dobrável hoje fica sozinha; a cadeira de lona é objeto novo do acampamento e do ninho. |
| 69 | `rede_de_camuflagem` | aceito | bom | 4 | | Só existe como acessório do blindado (4.2); como bloco, muda a silhueta do acampamento e dos ninhos. |
| 70 | `ourico` | aceito | bom | 4 | | Corte do plano militar (5.5) que vale: a cara do bloqueio militar; obstáculo, não arma. |
| 71 | `sacos_de_areia_rasgados` | aceito | bom | 4 | | Formas novas da parede de sacos (hoje uma só, 2.6); a areia escorrida é o quebrado do pedido. |
| 72 | `acampamento_desmontado` | aceito | bom | 4 | | Estados novos da lona, do catre e da mesa (hoje só o rumo) no lugar que o dono achou superficial. |
| 73 | `bloqueio_rompido` | aceito | bom | 4 | | A segunda história dos bloqueios militares, sem gente nem arma; uma por metrópole no máximo. |
| 74 | `pertences_largados` | aceito | bom | 4 | | Diz por que a fila parou; usa a mala, a bicicleta e o colchão aprovado (5.4). |
| 75 | `pista_de_obstaculos` | aceito | bom | 3 | | Enche o pátio que o doc 16 diz vazio demais (conferido); nenhum boneco nem alvo. |
| 76 | `caminhao_tanque_militar` | aceito | bom | 3 | | Corte do plano militar (5.5); quebra o trio do pátio e serve os tanques vazios. |
| 77 | `caminhao_com_shelter` | aceito | bom | 3 | | A caixa de alumínio quebra o pátio de lonas e dá o veículo da comunicação e da enfermaria. |
| 78 | `reboque_militar` | aceito | bom | 3 | | Não existe reboque; absorve o reboque_de_sinalizacao: um tipo só com os corpos (carga, tanque, gerador, cozinha, torre de luz, seta) e a pintura (militar, obra, polícia). |
| 79 | `viaturas_carregadas` | aceito | bom | 3 | | Acessórios por veículo no trio que se repete (728 jipes nas plantas de teste), sem mudar a lógica. |
| 80 | `queda_de_helicoptero` | aceito | bom | 4 | | A queda militar que ficou no corte (doc 09); um ponto no ermo, raríssimo. |

### A equipe da saúde (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 81 | `cadeira_de_pressao` | aceito | bom | 3 | | A cara da farmácia de bairro; não há aparelho de pressão em lugar nenhum. |
| 82 | `geladeira_de_vacinas` | aceito | bom | 3 | | Define a sala de vacina e separa a farmácia da vendinha; a única geladeira de vidro é a de bebidas. Vazia e seca. |
| 83 | `prateleira_de_remedios_desabada` | fundido | fundido_em_outro | 4 | `gondola_com_andar_caido` | A mesma ideia do andar caído do pedido, na prateleira irmã: um item só (o andar caído da gôndola, da prateleira de parede e da de remédios). |
| 84 | `remedios_espalhados` | aceito | bom | 4 | | Reservado na parte 2 (5.5) e nunca feito; o saque contado no chão. Parente do produtos_no_chao (o mesmo jeito de camada). |
| 85 | `expositor_giratorio` | aceito | bom | 3 | | Reservado (5.5); a silhueta do expositor de chão que só a farmácia e a conveniência têm; parado. |
| 86 | `balanca_de_farmacia_antiga` | rejeitado | pouco_valor | 2 | | Variante de um objeto pequeno que já existe (a balança de pé); muda pouco o que o jogador vê. |
| 87 | `farmacia_saqueada` | aceito | bom | 4 | | O saque da farmácia (B5, 5.5) nunca feito; o 6.1 confirma que não existe. |
| 88 | `faixa_guia_no_piso` | aceito | bom | 4 | | Sinalização sem palavra que faz o corredor escuro ser hospital ao primeiro olhar. |
| 89 | `corrimao_de_parede` | aceito | bom | 3 | | A linha horizontal do corredor de hospital; as pontas soltas contam o estrago. |
| 90 | `cadeira_de_rodas_dobrada` | aceito | bom | 3 | | A fila de cadeiras dobradas é outra imagem que a cadeira aberta de hoje (IGT, sem variante). |
| 91 | `porta_prontuarios` | aceito | bom | 3 | | Monta o posto de enfermagem; a papelada com cara de hospital. |
| 92 | `carro_de_medicacao` | aceito | bom | 3 | | A frente de gavetinhas de cor não lembra o carrinho de emergência, o único de hoje. |
| 93 | `carro_de_limpeza` | aceito | bom | 4 | | O carrinho esquecido e a placa de piso só com o pictograma; não existe material de limpeza. Seco. |
| 94 | `regua_de_gases` | aceito | bom | 4 | | A parede da cabeceira é o que mais diz "quarto de hospital"; hoje a cama encosta numa parede lisa. |
| 95 | `cortina_de_trilho` | aceito | bom | 4 | | Uma das imagens mais fortes do hospital abandonado. Pede o TETO aberto para blocos da decoração (hoje só a luminária) e o móvel de 3 de alto. |
| 96 | `leito_de_uti` | aceito | bom | 3 | | Variantes de três móveis de hoje, sem bloco novo; a cabeceira erguida muda a leitura do quarto. |
| 97 | `respirador` | aceito | bom | 3 | | O símbolo da UTI; nenhum aparelho com tubo existe. |
| 98 | `hamper` | rejeitado | pouco_valor | 2 | | Na função e no lugar, fica perto do cesto de roupa (existe); o ganho é pequeno num corredor que já ganha muita coisa. |
| 99 | `maca_de_exame` | aceito | bom | 4 | | Reservada (5.5); define o consultório e é outra que a maca aprovada (a de rodas). |
| 100 | `carrinho_de_curativo` | aceito | bom | 3 | | O metal frio do hospital; a forma de instrumental serve ao centro cirúrgico. |
| 101 | `negatoscopio` | aceito | bom | 3 | | A radiografia esquecida. Pergunta ao dono: os ossos no filme (o vazio e o filme escuro são o plano B). |
| 102 | `aparelho_de_raio_x` | aceito | bom | 3 | | Máquina grande que dá ao térreo uma sala que não é quarto. |
| 103 | `biombo_de_chumbo` | rejeitado | pouco_valor | 2 | | Um segundo biombo numa sala rara; o raio-x já se lê pela máquina e pelo negatoscópio. |
| 104 | `bancada_de_laboratorio` | aceito | bom | 4 | | Define o laboratório. Absorve a da indústria (o mesmo id e objeto): o tampo pelo lugar (o microscópio, a vidraria, os corpos de prova, as peneiras) e a capela. |
| 105 | `cadeira_de_coleta` | aceito | bom | 3 | | A prancha do braço só existe na coleta: a sala se explica sozinha. |
| 106 | `mesa_cirurgica_e_foco` | aceito | bom | 4 | | Reservados (5.5); a sala mais marcante do hospital. O foco pede o TETO aberto. |
| 107 | `carro_de_anestesia` | aceito | bom | 3 | | A máquina com o fole separa a cirurgia de um quarto com mesa. |
| 108 | `lavabo_cirurgico` | aceito | bom | 3 | | Marca a porta do centro cirúrgico no corredor sem placa; seco. |
| 109 | `lavadora_industrial` | aceito | bom | 3 | | A escotilha grande; outra que a máquina doméstica da lavanderia de rua. Serve ao hospital e ao presídio. |
| 110 | `camara_fria_de_gavetas` | aceito | bom | 3 | | Fecha o hospital, sem corpo nenhum. Pergunta ao dono: o necrotério entra? (a frase do "jogo quadrado para crianças" foi sobre a cruz vermelha, não sobre o tom). |
| 111 | `lixeira_de_pedal` | aceito | bom | 3 | | O objeto pequeno de todo cômodo de saúde; as lixeiras de hoje são de rua. |
| 112 | `cartaz_de_saude` | fundido | fundido_em_outro | 3 | `cartaz_colado` | O mesmo objeto real (o cartaz de papel colado): os 6 pictogramas de saúde viram um jogo de imagens do cartaz_colado, posto no CIMA de dentro. |
| 113 | `posto_de_saude` | aceito | bom | 3 | | O "hospital da vila" (não está entre os 35 tipos). Tipo de prédio novo nas Ruínas: pede o desenho, o letreiro e a linha no Ambiente.POR_NOME. |
| 114 | `balanca_antropometrica` | aceito | bom | 3 | | A balança de cursores do posto; outra que a baixa de farmácia. |
| 115 | `cadeira_de_dentista` | aceito | bom | 3 | | Inconfundível, numa sala que ninguém espera; depende do posto. Se o duplo com o alto não couber, o refletor vira variante (o plano B do candidato). |
| 116 | `corredor_lotado` | aceito | bom | 4 | | Cena rara que tira a cara de padrão do corredor; a triagem do B5 entra como variação. |
| 117 | `socorro_na_marquise` | aceito | bom | 4 | | Lugar novo da ambulância e a cena do socorro: o veículo e a decoração conversando (o item 7 de 16/10/2026). |
| 118 | `heliponto_completo` | aceito | bom | 3 | | A biruta e as luzes emprestadas do aeroporto e, raríssimo, o helicóptero de resgate (a pintura do helicoptero_amarrado_e_de_resgate). |
| 119 | `setores_do_hospital` | aceito | bom | 5 | | Capacidade necessária: hoje todo cômodo fora a recepção é enfermaria (6.5). Atenção: o LABORATORIO é o mesmo ambiente da indústria. |
| 120 | `ambulancia_de_caixa` | aceito | bom | 4 | | Tipo novo de silhueta quadrada; a ambulância de hoje é o furgão (conferido). Não cabe na marquise: fica no meio-fio. |

### A equipe do aeroporto (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 121 | `balcao_de_check_in` | aceito | bom | 5 | | Troca o murinho de BASE (2.15) pela linha que se lê de longe. Muda o desenho do terminal: a digital muda, o dono decide. |
| 122 | `esteira_de_bagagem` | aceito | bom | 4 | | Reservada (5.5); a coletora atrás do check-in. Da mesma família de desenho da esteira_de_roletes. |
| 123 | `esteira_de_restituicao` | aceito | bom | 5 | | O carrossel das esteiras do pedido no lugar do anel de chapa (2.15, 6.1). |
| 124 | `esteira_rolante_plana` | aceito | bom | 3 | | A escala do terminal grande num corredor vazio; parada para sempre. |
| 125 | `esteira_de_raio_x` | aceito | bom | 4 | | Reservada (5.5); serve ao terminal e à revista do presídio. |
| 126 | `portico_detector` | aceito | bom | 4 | | Reservado (5.5); a silhueta da segurança; o vão passa. |
| 127 | `maquina_de_embalar_malas` | aceito | bom | 3 | | A mais brasileira do saguão; a mala no filme verde. |
| 128 | `totem_de_autoatendimento` | rejeitado | pouco_valor | 2 | | Mais uma caixa de tela apagada num saguão que já ganha os monitores, o painel de palhetas e as telas dos balcões. |
| 129 | `organizador_de_fila` | aceito | bom | 4 | | A serpentina e a fila do último voo são as filas do pedido; o VAR 0 mantém a agência como está. |
| 130 | `medidor_de_bagagem` | aceito | bom | 3 | | Pequeno e só do aeroporto; a mala entalada dá escala humana ao portão. |
| 131 | `balcao_do_portao` | aceito | bom | 4 | | Fecha o caminho do passageiro (6.1: nada no portão). Pergunta ao dono: o número na parede dentro do terminal. |
| 132 | `assento_de_embarque` | aceito | bom | 5 | | Os assentos do pedido (6.1: nenhum no terminal). Parente da longarina, de outro desenho (a fileira dupla de costas). |
| 133 | `cadeira_de_massagem` | rejeitado | pouco_valor | 2 | | Curiosidade de um lugar só, num saguão que já ganha os assentos de embarque. |
| 134 | `painel_de_palhetas` | aceito | bom | 4 | | Os painéis do pedido, sem texto; as palhetas no chão são o espalhado. Pede a parede no alto e o TETO. |
| 135 | `monitor_de_voo` | aceito | bom | 4 | | Os televisores do pedido; a tela plana não existe. Serve também ao metrô. |
| 136 | `placa_de_pictograma` | aceito | bom | 4 | | A sinalização sem palavra que dá ordem ao terminal. Pergunta ao dono: as figuras do sanitário. |
| 137 | `guarda_volumes` | aceito | bom | 3 | | Guardado novo do terminal para o loot overhaul; as portinhas arrombadas contam o saque. |
| 138 | `torre_de_perfumes` | aceito | bom | 3 | | A cara do free shop, a loja que só o aeroporto tem; os frascos sem rótulo. |
| 139 | `expositor_de_revistas` | aceito | bom | 3 | | A revistaria do terminal; o mesmo expositor vai à banca_de_jornal. |
| 140 | `cabine_de_imigracao` | aceito | bom | 3 | | Dá ao internacional o lugar que o regional não tem; sem país. |
| 141 | `carrinho_de_bagagem` | aceito | bom | 4 | | Reservado (5.5); o objeto mais reconhecível do saguão; a fila encaixada na porta. |
| 142 | `mala_rigida` | aceito | bom | 4 | | Os tipos de bagagem do pedido; hoje só a mala mole (2.14). |
| 143 | `bolsa_de_viagem` | aceito | bom | 4 | | A sacola xadrez é a bagagem mais brasileira; muda a silhueta do monte de malas. |
| 144 | `mochila` | aceito | bom | 3 | | Reservada (5.5); a de campanha do equipamento_de_soldado divide o gerador. |
| 145 | `volumes_especiais` | rejeitado | pouco_valor | 2 | | A bagagem já ganha a rígida, a bolsa, a sacola xadrez, a mochila, o isopor e a caixa amarrada; o golfe e o violino dizem pouco. O estojo de violão pode ser forma da bolsa_de_viagem. |
| 146 | `carrinho_de_bebe` | aceito | bom | 3 | | Forte e raro. Condicionado à pergunta 14 (o berço): se o dono disser não, sai junto. |
| 147 | `caixa_de_isopor` | aceito | bom | 3 | | Bagagem brasileira de verdade; o mesmo desenho serve à feira e ao ambulante. |
| 148 | `caixa_de_papelao` | aceito | bom | 3 | | A caixa amarrada da esteira, como variante da caixa de hoje (sem variante, 1.2); o VAR 0 mantém o resto do mundo. |
| 149 | `calco_de_roda` | aceito | bom | 3 | | Faz o avião parecer estacionado; o mesmo desenho serve aos calços do caça. |
| 150 | `miudos_do_patio` | aceito | bom | 3 | | O pátio é limpo (6.1); o abafador é o mesmo objeto do protetor dos epis_largados. |
| 151 | `gerador_de_solo` | aceito | bom | 4 | | Absorve o carrinho_de_partida (a mesma GPU). O aberto e vazio conversa com a lore. |
| 152 | `rebocador_de_avioes` | aceito | bom | 4 | | O trator que só o aeroporto tem; engatado, a manobra que nunca terminou. "Os tratores" não está no registro do pedido (a nota das citações). |
| 153 | `esteira_de_porao` | aceito | bom | 4 | | A esteira do pátio; as malas paradas na subida. |
| 154 | `carreta_de_conteiner` | aceito | bom | 3 | | O contêiner de porão, hoje só nos destroços, no pátio. "Os dollies" não está no registro do pedido (a nota das citações). |
| 155 | `macaco_de_aviao` | aceito | bom | 3 | | O hangar não tem móvel; é outro objeto que o macaco de carro da oficina. |
| 156 | `plataforma_de_manutencao` | fundido | fundido_em_outro | 3 | `plataforma_de_manutencao` (militar) | O mesmo id e o mesmo objeto da equipe militar, que já cita o hangar civil; traz o degrau faltando e a encostada no motor. |
| 157 | `motor_no_berco` | aceito | bom | 4 | | Absorve a turbina_no_berco: uma PECA com a forma larga (o turbofan) e a fina (o caça), e a cena da manutenção. |
| 158 | `carrinho_de_bordo` | aceito | bom | 4 | | Só existe dentro do avião: no deserto, diz "avião de passageiros" de longe. |
| 159 | `cena_atendimento_parado` | aceito | bom | 4 | | Junta o atendimento de solo num lugar, uma por aeroporto, cada peça uma chance. |
| 160 | `ambientes_do_aeroporto` | aceito | bom | 5 | | Capacidade necessária: o terminal é shopping e o hangar não tem nada (6.5). As fotos do terminal de antes deixam de valer: o dono decide. |

### A equipe da indústria e da mineração (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 161 | `galpao_pela_planta` | aceito | bom | 5 | | Capacidade necessária, conferida no código (o case LOTE vira GALPAO): cada planta ganha a sua sala, e a indústria ganha o pós-passe. |
| 162 | `torno_mecanico` | aceito | bom | 5 | | O torno parado do plano (5.5) e nunca feito; o cavaco no chão é objeto novo. |
| 163 | `prensa_excentrica` | aceito | bom | 4 | | A silhueta alta do volante; a estamparia; a chapa debaixo do martelo. |
| 164 | `posto_de_solda` | aceito | bom | 4 | | A cortina vermelha rasgada é imagem de oficina pesada; o carrinho de oxicorte reusa a arte do cilindro. |
| 165 | `bobina_de_aco` | aceito | bom | 4 | | O pátio de bobinas previsto e não feito (o Desenhos.sucata não tem); a pendurada no gancho da ponte. |
| 166 | `fardo_de_sucata` | fundido | fundido_em_outro | 3 | `fardo_de_reciclavel` | O mesmo objeto real (o fardo prensado com as cintas): a sucata de carro nas cores reais vira a forma metálica do fardo_de_reciclavel. |
| 167 | `esteira_de_roletes` | aceito | bom | 4 | | A esteira de chão que não existe (6.1); a linha de produção na escala do jogador. |
| 168 | `trecho_de_correia` | aceito | bom | 4 | | Os roletes em calha e a correia no lugar da chapa de hoje (conferido no Desenhos.esteira). Muda o desenho dos silos e do alto-forno. |
| 169 | `bomba_centrifuga` | aceito | bom | 4 | | Os canos da química passam a chegar a algo; a sem motor é o saque. |
| 170 | `valvula_de_volante` | aceito | bom | 3 | | O volante vermelho em fila no tubo; nenhuma válvula existe. |
| 171 | `contentor_e_bombona` | aceito | bom | 4 | | Volume e cor que o tambor não dá; outro objeto, vazio. |
| 172 | `reator_de_agitacao` | aceito | bom | 3 | | A máquina de processamento da química; o rasgo com a lã amarela. |
| 173 | `bancada_de_laboratorio` | fundido | fundido_em_outro | 3 | `bancada_de_laboratorio` (saúde) | O mesmo id e o mesmo objeto da saúde: a vidraria, os corpos de prova, as peneiras de ensaio e a capela viram formas da bancada aceita. |
| 174 | `ensacadeira` | aceito | bom | 3 | | A máquina dos silos; o saco murcho no bico. |
| 175 | `miudos_dos_silos` | aceito | bom | 3 | | As canecas caídas do elevador são novas; o saco empedrado é o mesmo desenho do material_de_obra (a forma solta). |
| 176 | `tombador_de_caminhao` | aceito | bom | 3 | | Silhueta inesperada da recepção de grãos. O caminhão em cima pede o corpo inteiro inclinado (o Mecanismo não faz): sem ele, só a plataforma. |
| 177 | `chave_seccionadora` | aceito | bom | 4 | | A lâmina aberta é a rede desligada na mão; nenhuma chave existe. |
| 178 | `banco_de_baterias` | aceito | bom | 3 | | A energia guardada que morreu; as baterias da parte 2 eram as de carro. |
| 179 | `carretel_de_cabo` | aceito | bom | 4 | | Objeto redondo que quebra os pátios; absorve a bobina_de_cabo (o mesmo carretel), com a mesa improvisada. |
| 180 | `saque_do_cobre` | aceito | bom | 4 | | Amarra a indústria à lore sem palavra; uma por distrito no máximo. |
| 181 | `porta_pallet_desabado` | aceito | bom | 4 | | O andar caído no armazém (a porta-pallet não tomba nem perde andar) e o dominó com causa. |
| 182 | `relogio_de_ponto` | aceito | bom | 4 | | "Bater o ponto" e os cartões no chão; reusa o mostrador do relógio. |
| 183 | `placa_de_seguranca` | aceito | bom | 4 | | Só o pictograma; absorve a placa_de_alta_tensao (o mesmo raio): a indústria, a mina, as subestações e as torres. |
| 184 | `epis_largados` | aceito | bom | 4 | | Os miúdos com volume do pedido, no lugar certo. O capacete é o de obra dos capacetes_no_gancho (um desenho). |
| 185 | `banco_de_vestiario` | aceito | bom | 3 | | O vestiário quase só com o que existe; o banco e o macacão pendurado são novos. |
| 186 | `turno_interrompido` | aceito | bom | 4 | | A primeira cena da indústria e a única sem saque. |
| 187 | `mineradora` | aceito | bom | 5 | | O lugar pedido pelo dono, sem minério, com a fração do aterro. Pergunta ao dono: o "minério" da gôndola (1.7, ponto 3) vira o rachão? |
| 188 | `cava_em_bancadas` | aceito | bom | 5 | | O coração da mina: a "mineração agressiva" da lore à vista; a face com as meias-canas dos furos. |
| 189 | `britador_primario` | aceito | bom | 4 | | A máquina monumental da mina; os volantes e o rompedor de longe. |
| 190 | `peneira_vibratoria` | aceito | bom | 4 | | A segunda máquina da britagem; as molas e a torre de peneiramento. |
| 191 | `pilhas_de_brita` | aceito | bom | 4 | | Os cones que se veem da rodovia; o pó de pedra e o rachão são blocos novos. |
| 192 | `pneu_gigante` | aceito | bom | 4 | | A escala da mina; a arte comum do pneu em escala, sem um quarto pneu. |
| 193 | `cacamba_solta_e_dentes` | aceito | bom | 3 | | A peça que diz "máquina gigante" sem a máquina; conversa com os veículos. |
| 194 | `mapa_da_cava` | fundido | fundido_em_outro | 3 | `mapa_de_operacoes` | O mesmo objeto (o mapa topográfico na parede, só as curvas de nível): a planta da cava e a foto aérea viram desenhos do mapa_de_operacoes. |
| 195 | `malha_de_furos` | aceito | bom | 3 | | O último dia da mina por uma grade de furos; sem explosivo. |
| 196 | `caminhao_fora_de_estrada` | aceito | bom | 5 | | O veículo próprio pedido (4.4). Pergunta ao dono: o número da frota (os números valem no aeroporto e nos militares). |
| 197 | `escavadeira_hidraulica` | aceito | bom | 4 | | A máquina que diz "mina". Pede o Mecanismo com o giro da casa e três juntas (hoje uma lança de 0 a 45 graus). |
| 198 | `pa_carregadeira` | aceito | bom | 4 | | Fecha o ciclo da mina; a articulação dá a pose torta. |
| 199 | `perfuratriz` | aceito | bom | 3 | | A silhueta mais alta da mina; pede a torre até 90 graus. |
| 200 | `caminhao_pipa` | aceito | bom | 3 | | Extras novos no caminhão-tanque de hoje (que tem só os espelhos e o quebra-sol); vazio e seco. |

### A equipe da rua e da mobilidade (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 201 | `latinha` | aceito | bom | 5 | | O pedido do dono (a lata que se distingue); refaz as latas amassadas com a mesma arte. A lata de conserva é o mesmo desenho da do produtos_no_chao. |
| 202 | `garrafa_pet` | aceito | bom | 5 | | O pedido do dono; a de hoje é uma pose só, de 2,5 px, sem rótulo. |
| 203 | `casco_de_garrafa` | aceito | bom | 4 | | O casco de pé e o gargalo partido; refaz as garrafas de vidro com a mesma arte. |
| 204 | `copo_descartavel` | aceito | bom | 4 | | O lixo de quem esperava; o copo americano é o mesmo desenho do dos cacos_de_louca. |
| 205 | `embalagem_de_comida` | aceito | bom | 4 | | As caixas de comida; cada ambiente com o seu lixo; nenhuma embalagem existe. |
| 206 | `jornal_dobrado` | aceito | bom | 5 | | Os jornais do pedido com forma de jornal; a folha presa mostra o vento; os jornais na porta contam a casa largada. |
| 207 | `sacola_enganchada` | aceito | bom | 4 | | O lixo em pé que mostra o vento. Pede a capacidade ENGANCHADO (5.2: nada fica preso fora dos prédios). |
| 208 | `saco_de_lixo_rasgado` | aceito | bom | 4 | | Estado novo do saco (hoje inteiro e gasto); põe os miúdos novos onde o lixo já está, sem ocupar mais a cota. |
| 209 | `lixo_acumulado` | aceito | bom | 4 | | O vento da cidade numa regra só: o lixo deixa de ser ponto solto. |
| 210 | `objetos_perdidos` | aceito | bom | 4 | | O calçado sozinho na faixa conta a fuga sem corpo; o tênis é o mesmo do preso_no_fio. |
| 211 | `lixeira_de_coleta_seletiva` | aceito | bom | 3 | | As 4 cores com pictograma; o metrô ganha lixeira; a lixeira dupla do shopping (5.5) pode ser uma forma. |
| 212 | `cena_bota_fora` | aceito | bom | 4 | | Quase tudo do que existe; o sofá na calçada muda a rua. |
| 213 | `carroca_de_catador` | aceito | bom | 4 | | Absorve o carrinho_de_catador (o mesmo objeto); a tombada espalha o lixo de verdade. |
| 214 | `patinete` | aceito | bom | 5 | | O pedido do dono (4.4: não existe); a bateria arrancada só mostra a falta. "Tombado, encostado, as estações" não está no registro (a nota das citações). |
| 215 | `estacao_de_compartilhados` | aceito | bom | 4 | | A metrópole não tem bicicletário (2.3); a doca, a zona dos patinetes e a bicicleta da frota. "As estações" não está no registro (a nota das citações). |
| 216 | `bicicleta_infantil` | aceito | bom | 3 | | Tira a bicicleta da repetição de um modelo só; de pé nas rodinhas. |
| 217 | `bicicleta_estados_novos` | aceito | bom | 4 | | Conferido: a bicicleta sai sempre com as rodas (Frota). A presa e depenada, a encostada e a empenada são novas. |
| 218 | `comercio_ambulante` | aceito | bom | 4 | | Silhuetas que se reconhecem de longe; o carrinho de pipoca estava reservado (5.5). O guarda-sol e o isopor são os mesmos desenhos. |
| 219 | `onibus_articulado` | aceito | bom | 3 | | O canivete atravessado na avenida; pede o engate dos vagões adaptado à rua. |
| 220 | `taxi` | aceito | bom | 4 | | A pintura que todo mundo conhece, na cor da cidade. Pergunta ao dono: o número do colete do mototáxi. |
| 221 | `abrigo_de_alvenaria` | aceito | bom | 4 | | O ponto da vila (hoje só a placa) e o primeiro objeto da rodovia. |
| 222 | `painel_de_anuncio` | aceito | bom | 5 | | Os posters do metrô do pedido, sem palavra; absorve o outdoor. Proposta: trocar a garrafa com a onda branca no vermelho (lembra uma marca real). |
| 223 | `metro_na_decoracao` | aceito | bom | 5 | | Capacidade necessária: o metrô não chega ao mod (5.2); usa as consultas que existem (cotaEm, arrancadoEm). |
| 224 | `mapa_do_metro` | aceito | bom | 5 | | Feito da rede de verdade, sem letra: o jogador conta as estações. O melhor do metrô. "Mapas de linha SEM texto" não está no registro (a nota das citações). |
| 225 | `catraca` | aceito | bom | 4 | | A grade com os vãos (conferido no PlanoDoMetro) vira a catraca de verdade. |
| 226 | `maquina_de_bilhetes` | aceito | bom | 4 | | A bilheteria do foco; a arrombada é o saque das moedas. |
| 227 | `via_do_metro` | aceito | bom | 3 | | O terceiro trilho e o sinal dizem metrô no túnel. Pergunta ao dono: os números do túnel e da plataforma. |
| 228 | `vagao_do_metro_por_dentro` | aceito | bom | 4 | | O que se vê pela janela quebrada; o tranco na ponta. Conferir a folha de textura. |
| 229 | `portao_sanfonado` | aceito | bom | 4 | | A noite em que o metrô fechou; muda as fachadas das lojas. |
| 230 | `cena_abrigo_no_metro` | aceito | bom | 4 | | Ancorada na lore sem contá-la; raríssima, uma por metrópole. |
| 231 | `tampa_de_bueiro` | aceito | bom | 4 | | Conferida como inexistente (6.6); textura do chão de toda rua; o poço raso e seco. |
| 232 | `pilarete` | aceito | bom | 3 | | O ritmo das esquinas e das frentes; o arrancado conta o carro que passou. |
| 233 | `banca_de_jornal` | aceito | bom | 4 | | Conferida como inexistente (6.6); a origem dos jornais da rua. Absorve a de lacunas. |
| 234 | `calcada_de_cada_lote` | aceito | bom | 4 | | Muda o chão de toda rua sem objeto a mais (a calçada é um material só). Obra grande nas Ruínas. |
| 235 | `cartaz_colado` | aceito | bom | 4 | | A pele da cidade; absorve o cartaz_de_saude (o mesmo papel colado, dentro e fora). |
| 236 | `cena_obra_parada` | aceito | bom | 3 | | Fica com a vala, as manilhas e o tapume; o canteiro do esqueleto usa a betoneira, o carrinho_de_mao e o material_de_obra (itens próprios). |
| 237 | `orelhao` | aceito | bom | 5 | | Reservado (a pergunta 15, 5.5); o mais brasileiro da calçada. |
| 238 | `coreto` | aceito | bom | 4 | | O centro da praça da vila de interior; a praça é pobre (6.4). |
| 239 | `pista_de_skate` | aceito | bom | 3 | | Um canto do parque que não é banco nem árvore; o skate é objeto novo. |
| 240 | `parquinho_quebrado` | aceito | bom | 4 | | Estados quebrados no lugar que mais repete (o trio IG, sempre igual); absorve o de lacunas. |

### A equipe do comércio e da casa (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 241 | `gondola_com_andar_caido` | aceito | bom | 5 | | O pedido do dono, palavra por palavra; absorve a prateleira_de_remedios_desabada. |
| 242 | `prateleiras_caidas` | aceito | bom | 4 | | A outra metade do pedido: as tábuas no chão, só junto da gôndola quebrada. |
| 243 | `produtos_no_chao` | aceito | bom | 5 | | O produto como objeto que se distingue (hoje só a textura chapada); a lata é a mesma da latinha. |
| 244 | `gondola_ultimos_produtos` | aceito | bom | 4 | | O vão na fileira conta o saque; as variantes 4 e 5 da mesma gôndola. |
| 245 | `carrinhos_encaixados` | aceito | bom | 3 | | A fila de carrinhos na entrada e o carrinho com as compras; hoje um carrinho só, vazio. |
| 246 | `caixa_registradora_arrombada` | aceito | bom | 4 | | O caixa é o primeiro arrombado; as notas no chão são o bloco das cedulas_espalhadas (um desenho). |
| 247 | `mercado_saqueado` | aceito | bom | 5 | | O saque do mercado (B5, 5.5) nunca feito: onde o pedido das prateleiras aparece inteiro. |
| 248 | `balcao_refrigerado` | aceito | bom | 4 | | Reservado (5.5); sem ele não há açougue nem frios que se reconheçam. |
| 249 | `trilho_de_ganchos` | aceito | bom | 3 | | O sinal do açougue na parede, vazio, sem carne. |
| 250 | `forno_de_padaria` | aceito | bom | 4 | | A padaria não existe; o forno a separa da lanchonete; frio. |
| 251 | `expositor_de_paes` | aceito | bom | 3 | | O cesto vazio do pão francês define a padaria. |
| 252 | `carrinho_de_assadeiras` | aceito | bom | 3 | | Absorve o carrinho_porta_bandejas (a mesma estante): as assadeiras e as bandejas do bandejão. |
| 253 | `caras_novas_da_loja` | aceito | bom | 4 | | Capacidade: a padaria, o açougue e o material de construção dão lugar aos blocos novos (a loja tem 7 caras, 6.5). |
| 254 | `sacos_de_cimento` | fundido | fundido_em_outro | 3 | `material_de_obra` | O mesmo objeto (o saco empedrado em pilha) do material_de_obra; traz a loja de material de construção, a garagem e o quintal. |
| 255 | `latas_de_tinta` | aceito | bom | 3 | | A cor do escorrido no cinza; a obra parada. |
| 256 | `carrinho_de_mao` | aceito | bom | 4 | | O objeto que diz "obra" de longe; absorve o de lacunas (o mesmo id e objeto). |
| 257 | `manequim_desmontado` | aceito | bom | 4 | | O manequim aos pedaços, sem rosto, é a imagem mais estranha da loja. |
| 258 | `roupas_no_chao` | aceito | bom | 3 | | Reservadas (5.5); os cabides são novos. |
| 259 | `bancada_de_inox` | aceito | bom | 3 | | Fecha a cozinha profissional (hoje só o fogão industrial). |
| 260 | `coifa` | aceito | bom | 3 | | Do plano da decoração (5.5); a parede de cima da cozinha. |
| 261 | `balcao_chopeira_e_cafeteira` | aceito | bom | 3 | | Duas variantes livres do balcão (a 4 e a 5, de 0 a 5): cada balcão diz o que servia. |
| 262 | `cacos_de_louca` | aceito | bom | 3 | | O caco de casa e de boteco, diferente dos de vidro e de garrafa. |
| 263 | `mesas_na_calcada` | aceito | bom | 4 | | O boteco na calçada; absorve o guarda_sol (o mesmo bloco, a feira e o quintal). |
| 264 | `persiana` | aceito | bom | 3 | | A janela de escritório é de persiana; a torta pendurada é clássica. |
| 265 | `forro_caido` | aceito | bom | 3 | | Do plano da decoração (5.5); o teto que cede, no chão. |
| 266 | `computador_no_chao` | aceito | bom | 3 | | O saque do que tinha fio e placa; hoje o computador só existe desenhado na mesa. |
| 267 | `caixas_de_arquivo` | aceito | bom | 3 | | Reservadas (5.5); o arquivo morto. |
| 268 | `cofre_arrombado` | aceito | bom | 3 | | Do plano da decoração (5.5); o fechado raro como guardado. |
| 269 | `armario_aereo` | aceito | bom | 4 | | A parede da cozinha, vazia em cima hoje; a porta pendurada. |
| 270 | `estado_aberto` | aceito | bom | 5 | | O revirado de cada móvel de porta e gaveta, com a regra "o aberto está vazio"; absorve os armarios_arrombados. |
| 271 | `estado_quebrado` | aceito | bom | 5 | | O terceiro jeito de o tempo agir (hoje só o gasto e o tombado). |
| 272 | `gaveta_no_chao` | aceito | bom | 3 | | O revirado da casa, que hoje não tem nenhum. |
| 273 | `quarto_de_crianca` | aceito | bom | 4 | | A cara nova do quarto (hoje só de adulto), sem berço nem rosto. |
| 274 | `bau_de_brinquedos` | aceito | bom | 3 | | Guardado novo; diz "criança" sem rosto. |
| 275 | `brinquedos_no_chao` | aceito | bom | 3 | | Reservados (5.5), sem rosto; o tapete de EVA é novo. |
| 276 | `quintal_e_varanda` | aceito | bom | 4 | | Capacidade: o quintal e a varanda nunca recebem nada (5.2). A varanda larga muda o desenho da casa. |
| 277 | `cadeira_de_fio` | aceito | bom | 4 | | A cadeira da varanda do interior; a armação nua. |
| 278 | `rede_de_dormir` | aceito | bom | 4 | | A casa e a varanda brasileiras; parada. |
| 279 | `churrasqueira` | aceito | bom | 4 | | Absorve a de lacunas (a pré-moldada, a de tambor e a laje); fria, só a fuligem. |
| 280 | `garagem_da_casa` | aceito | bom | 3 | | O cômodo da tralha que a casa não tem. Muda o desenho da casa (a digital). |

### A equipe das lacunas (40)

| # | id | decisão | motivo | nota | funde em | por quê |
|---|---|---|---|---|---|---|
| 281 | `betoneira` | aceito | bom | 4 | | O esqueleto é o tipo mais numeroso sem móvel (6.2); a betoneira diz "obra parada". |
| 282 | `carrinho_de_mao` | fundido | fundido_em_outro | 4 | `carrinho_de_mao` (comércio e casa) | O mesmo id e o mesmo objeto do de comércio; traz o de cabeça para baixo, a feira e o aterro. |
| 283 | `material_de_obra` | aceito | bom | 4 | | O tijolo baiano e o cimento empedrado; absorve os sacos_de_cimento. |
| 284 | `cacamba_de_entulho` | aceito | bom | 4 | | Conferida como inexistente (6.6); do plano da decoração (5.5). |
| 285 | `andaime_com_tela` | aceito | bom | 4 | | Conferido como inexistente (6.6); a tela verde rasgada muda a fachada do esqueleto. |
| 286 | `restos_no_muro` | aceito | bom | 4 | | Capacidade: o muro (sem móvel) ganha os móveis que sobraram no entulho, sem arte nova. |
| 287 | `placa_de_alta_tensao` | fundido | fundido_em_outro | 4 | `placa_de_seguranca` | O mesmo objeto (a placa com o raio) da placa_de_seguranca; traz o retângulo branco com o raio vermelho e as torres. |
| 288 | `transformador_de_poste` | aceito | bom | 4 | | Corte da 1E (5.5); quebra o ritmo da rede e conta o furto do cobre. |
| 289 | `bobina_de_cabo` | fundido | fundido_em_outro | 3 | `carretel_de_cabo` | O mesmo carretel do carretel_de_cabo; traz a deitada como mesa improvisada. |
| 290 | `balanca_decimal` | aceito | bom | 3 | | A estação de trem é escritório (6.5); a balança diz "despacho de carga". |
| 291 | `sinal_de_mastro` | aceito | bom | 3 | | O marco vertical que avisa a estação; o sinal de hoje é o da passagem de nível. |
| 292 | `fardo_de_reciclavel` | aceito | bom | 3 | | Corte da 1L (5.5): o FARDO do aterro hoje é o entulho. Absorve o fardo_de_sucata. |
| 293 | `carrinho_de_catador` | fundido | fundido_em_outro | 3 | `carroca_de_catador` | O mesmo objeto da carroca_de_catador; traz a carga de sucata e o sem uma roda. |
| 294 | `lixao_da_vila` | aceito | bom | 3 | | Lugar novo: a vila não tem aterro (doc 17); onde os descartes aparecem. |
| 295 | `gaiola_de_botijoes` | aceito | bom | 3 | | A cara do comércio pequeno; o botijão de hoje é o da cozinha. |
| 296 | `borracharia_de_estrada` | aceito | bom | 4 | | A construção mais comum da beira de estrada; tipo de prédio novo. |
| 297 | `defensa_metalica` | aceito | bom | 4 | | Conferida como inexistente (6.6); a cena nova do carro batido nela. |
| 298 | `cerca_e_porteira` | aceito | bom | 4 | | O trecho mais vazio do mapa ganha a cerca e a porteira com a estrada que some no ermo. |
| 299 | `cruz_de_beira_de_estrada` | aceito | bom | 4 | | A marca mais brasileira da estrada; sem nome nem data. |
| 300 | `outdoor` | fundido | fundido_em_outro | 4 | `painel_de_anuncio` | O mesmo objeto do tamanho grande do painel_de_anuncio; traz as camadas velhas, o tombado e os lotes vazios. |
| 301 | `porta_giratoria` | aceito | bom | 3 | | A assinatura do banco; muda a fachada que se repete. |
| 302 | `cedulas_espalhadas` | aceito | bom | 4 | | O dinheiro que não vale nada explica o mundo sem palavra (a energia é a moeda); é o bloco das notas da caixa_registradora_arrombada. |
| 303 | `carro_forte` | aceito | bom | 4 | | Veículo novo com uma cena que conta a história inteira, sem arma. |
| 304 | `moenda_de_cana` | aceito | bom | 3 | | Só existe na feira brasileira; a feira é pobre (8 móveis, 6.4). |
| 305 | `guarda_sol` | fundido | fundido_em_outro | 3 | `mesas_na_calcada` | O mesmo bloco do guarda-sol das mesas_na_calcada; traz a feira e o quintal. |
| 306 | `mesa_de_pingue_pongue` | aceito | bom | 3 | | A peça mais comum do pátio da escola e da praça no Brasil. |
| 307 | `tabela_de_basquete` | aceito | bom | 3 | | A quadra só tem as traves; o pátio do sol do presídio ganha o primeiro objeto. |
| 308 | `pneus_pintados_enterrados` | aceito | bom | 3 | | O pneu comum num estado novo (sem um quarto desenho); quebra o trio do parquinho. |
| 309 | `parquinho_quebrado` | fundido | fundido_em_outro | 4 | `parquinho_quebrado` (rua e mobilidade) | O mesmo id e a mesma ideia da rua; traz o pórtico tombado e o trio desmontado. |
| 310 | `bandeirinhas` | aceito | bom | 4 | | Cor e a festa que não aconteceu, sem palavra. Pergunta ao dono: a lenha da fogueira (nunca acesa). |
| 311 | `confessionario` | aceito | bom | 3 | | O maior móvel de madeira da igreja (9 móveis), sem símbolo. |
| 312 | `velario` | aceito | bom | 3 | | As velas apagadas com a cera e a fuligem; nada aceso. |
| 313 | `comodos_do_presidio` | aceito | bom | 4 | | Capacidade: a administração e a revista recebem hoje a receita da cela. Atenção: a divergência 2 (1.7) antes; a oficina do presídio pede nome próprio. |
| 314 | `maquina_de_costura` | aceito | bom | 3 | | A oficina do presídio e um objeto de família na casa. |
| 315 | `riscos_na_parede` | fundido | fundido_em_outro | 4 | `riscos_na_parede` (emergência) | O mesmo id e o mesmo objeto da emergência; traz as marcas de altura na casa. |
| 316 | `corda_de_lencois` | fundido | fundido_em_outro | 3 | `teresa` | A mesma fuga da teresa; traz o colchão dobrado sobre a concertina. |
| 317 | `churrasqueira` | fundido | fundido_em_outro | 4 | `churrasqueira` (comércio e casa) | O mesmo id e o mesmo objeto do de comércio; traz a pré-moldada, a de tambor e a laje. |
| 318 | `banca_de_jornal` | fundido | fundido_em_outro | 4 | `banca_de_jornal` (rua e mobilidade) | O mesmo id e o mesmo objeto da rua; traz a queimada e a só armação. |
| 319 | `preso_no_fio` | aceito | bom | 3 | | O detalhe minúsculo que faz olhar para cima; a sacola é a da sacola_enganchada. |
| 320 | `barricada_dos_moradores` | aceito | bom | 4 | | A defesa dos moradores (os bloqueios de hoje são da polícia e dos militares), com peças que existem. |

## As contagens

**Por decisão**

| decisão | quantos |
|---|---|
| aceito | 289 (279 decorações e 10 capacidades) |
| fundido | 24 |
| rejeitado | 7 |
| **total** | **320** |

**Por motivo**

| motivo | quantos |
|---|---|
| bom (aceito) | 289 |
| fundido_em_outro | 24 |
| pouco_valor | 7 |
| ja_existe | 0 |
| repetido_entre_agentes | 0 (as repetições viraram fusões: todas traziam alguma variação) |
| alucinacao | 0 |
| quebra_regra | 0 |

**Por equipe**

| equipe | candidatos | aceitos | fundidos | rejeitados | nota 5 | nota 4 | nota 3 |
|---|---|---|---|---|---|---|---|
| emergência | 40 | 37 | 2 | 1 | 2 | 14 | 21 |
| militar | 40 | 36 | 4 | 0 | 1 | 20 | 15 |
| saúde | 40 | 35 | 2 | 3 | 1 | 12 | 22 |
| aeroporto | 40 | 36 | 1 | 3 | 4 | 17 | 15 |
| indústria e mineração | 40 | 37 | 3 | 0 | 5 | 21 | 11 |
| rua e mobilidade | 40 | 40 | 0 | 0 | 8 | 25 | 7 |
| comércio e casa | 40 | 39 | 1 | 0 | 5 | 15 | 19 |
| lacunas | 40 | 29 | 11 | 0 | 0 | 15 | 14 |
| **total** | **320** | **289** | **24** | **7** | **26** | **139** | **124** |

As notas são só dos aceitos. As 10 capacidades: `comodos_do_quartel_e_da_delegacia`, `interiores_da_base`, `setores_do_hospital`,
`ambientes_do_aeroporto`, `galpao_pela_planta`, `metro_na_decoracao`, `caras_novas_da_loja`, `quintal_e_varanda`, `restos_no_muro` e
`comodos_do_presidio` (5 com nota 5 e 5 com nota 4). Sem elas, as decorações aceitas são 21 com nota 5, 134 com nota 4 e 124 com nota 3.

Vizinhos: [[inventario]] · [[../../01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · as ideias das 8 equipes (`ideias-*.md`, nesta
pasta)   Origem: [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] · [[sem-minerios-por-enquanto]]
