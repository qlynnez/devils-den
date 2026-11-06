# O plano da onda 1 da decoração parte 3 (a fase 0 enxuta e a reserva, 18/10/2026)

atualizado: 18/10/2026
cobre: a fase 0 enxuta da onda 1 da decoração parte 3, escrita pela reserva: as regras que valem (as do dono, depois da correção de 18/10/2026); o registro único da onda (os ids, os ambientes, os sais, os canais, os comandos, os roteiros, os mundos e as fontes do medidor); os contratos entre as frentes; e, para cada uma das 5 frentes (1M, 1R, 1C, 1F, 1D), as linhas da [[lista]] e os acréscimos das respostas do dono, os ids, os arquivos de que é dona, os comandos, o roteiro e o mundo, as digitais e a prova, as frequências, o alvo e o teto de tokens e o corte; o que o commit de reserva já pôs no código; e o que divergiu da lista

**O pedido do dono** está em [[../../01-capitulo-1-ambientacao]]: "Os cortes da variação e a decoração parte 3" (17/10/2026) e "Sem
restrições inventadas, as 13 respostas e a área rural" (18/10/2026). As palavras dele valem mais que este plano. **Tudo o mais aqui é
proposta do agente** (os nomes, os números, os cortes). A base da onda é o commit de reserva anotado no [[LEIA]]; o código citado é o desse
commit.

## 1. As regras que valem

**As do dono** ([[sem-restricoes-inventadas]], 18/10/2026; nada mais): nada aceso, sem fogo nem lava ([[sem-fogo-nem-lava]]); sem água
gerada ([[agua-nao-gerada]]); sem mobs comuns ([[sem-mobs-comuns]]); sem Nether ([[nether-desligado]]); a lore intocável
([[lore-intocavel]]); Fabric 1.20.1 ([[fabric-1-20-1]]); **letras não**: o nome de marca nunca escrito, só os números e o STOP; os
minérios do jogo seguem fora ([[sem-minerios-por-enquanto]]), com a exceção do minério de ferro empobrecido. **Liberados por ele** (sem
perguntar): os números pintados e pichados em qualquer lugar; as armas visíveis (o armário de armas aberto mostra as armas); as silhuetas
de homem e de mulher no banheiro; os esqueletos (só os ossos); o raio-X com os ossos; o carrinho de bebê vazio (no aeroporto; nas ruas bem
menos) e o berço nas casas; o objeto que lembra uma marca SEM o nome (a garrafa escura com a onda branca no fundo vermelho fica); o orelhão.
**O bloco novo** minério de ferro empobrecido (a pedra com pouca pinta de ferro): para a mineradora e para a carga da gôndola do trem; até o
dono dizer, nunca nasce sozinho no subsolo, só nas estruturas.

**As do trabalho** (a [[lista]] §7.1): um dono por nome e por arquivo; só os arquivos da família; durante o trabalho, só os testes das
classes da frente e as digitais que ela muda; o build inteiro só pelo script de vaga (no máximo 2 na máquina; desde 06/11/2026, 1 por vez: [[vaga-um-build-por-vez]]); o teste de tempo que falha
com a máquina carregada roda sozinho e só é defeito se falhar sozinho; o que muda de propósito muda com a **prova do limite** (só os itens
da frente mudam, as outras digitais iguais); as frequências (cada item novo em 20 a 60% dos cômodos dele; a cena rara com λ ≤ 0,5 por
caminhada de 10 km, no máximo uma por prédio; cada item só nos ambientes dele); as texturas 16 × 16 por código; o roteiro num mundo novo de
nome único (`teste_d3_<frente>`, a semente 20261003; a foto só prova com `[roteiro] criando o mundo` no log); os docs da família; `python
lab/t_docs.py` passa. Nenhuma frente roda o cliente do jogo (as fotos são do integrador). Cada frente commita no ramo dela, em português,
com o "Co-Authored-By"; nunca o `docs/.obsidian/*` nem o `mods/*/logs`; nunca merge no main.

## 2. O registro único da onda 1

### 2.1 Os blocos novos (o id, sem acento)

| frente | namespace | os ids | no código da reserva |
|---|---|---|---|
| 1M | `devilsden_ruinas` | `cava_granito`, `cava_basalto`, `cava_calcario` (a rocha da cava, com a face das meias-canas), `po_de_pedra`, `rachao`, `volante_do_britador`, `trecho_de_correia`, `minerio_de_ferro_empobrecido` | a classe `BlocosDaMineradora` vazia |
| 1R | `devilsden_ruinas` | `hidrante_de_coluna`, `orelhao`, `painel_de_anuncio` (o do metrô, o mupi do abrigo e o outdoor: o tamanho e a imagem por propriedade), `numero_na_parede` (os algarismos 0 a 9 em 2 cores), `esteira_de_restituicao`, `mapa_do_metro` | a classe `BlocosDaRua` vazia (a esteira e o mapa podem ir para o `BlocosDoAeroporto` e o `BlocosDoMetro`, também da 1R nesta onda) |
| 1C | `devilsden_carros` | nenhum bloco (os veículos são tipos) | — |
| 1F | `devilsden_decoracao` | `torno_mecanico`, `latinha`, `jornal_enrolado`, `pilha_de_jornais`, `revistas`, `carrinho_de_bebe` | **registrados**, no bloco da 1F do `Mobilia`, com a caixa provisória |
| 1D | `devilsden_decoracao` | `buffet`, `maca`, `tv_no_suporte`, `colchao_no_chao`, `tanque_de_lavar`, `balcao_de_check_in`, `assento_de_embarque`, `prateleiras_caidas`, `produtos_no_chao`, `berco` | **registrados**, no bloco da 1D do `Mobilia`, com a caixa provisória |

Os de antes que mudam (o mesmo id, os estados ou as variantes novos): a `garrafa_pet` e o `jornal_no_chao` (o dobrado é a variante dele) da
1F; a `gondola`, a `prateleira_de_parede`, a `prateleira_de_remedios`, o `balcao_com_caixa` e a `caixa_de_mercado` (as variantes) e os
móveis dos estados aberto e quebrado, da 1D; o desenho e o estado aberto do `armario_de_armas`, da 1F (a seção 4.4). Os arquivos que um
gerador escreve levam o id desta tabela ou o prefixo da família: `d3d_` (a 1D), `d3f_` (a 1F), `mina_` (a 1M), `rua_` (a 1R); nenhum gerador
reescreve arquivo que já existe no main com outro conteúdo.

### 2.2 Os enums: um dono por enum, as entradas na ordem

| enum | dono | as entradas (no fim, nesta ordem) |
|---|---|---|
| `Mobilia` (decoração) | a reserva pôs; cada frente só o bloco e a ficha dela | 1D: `BUFFET`, `MACA`, `TV_NO_SUPORTE`, `COLCHAO_NO_CHAO`, `TANQUE_DE_LAVAR`, `BALCAO_DE_CHECK_IN`, `ASSENTO_DE_EMBARQUE`, `PRATELEIRAS_CAIDAS`, `PRODUTOS_NO_CHAO`, `BERCO`; a divisa; 1F: `TORNO_MECANICO`, `LATINHA`, `JORNAL_ENROLADO`, `PILHA_DE_JORNAIS`, `REVISTAS`, `CARRINHO_DE_BEBE` |
| `Ambiente` (decoração) | a reserva pôs; cada frente só o bloco dela | 1D: `AREA_DE_SERVICO`, `SAGUAO`, `ESPERA`, `RESTITUICAO`, `REVISTA`, `HANGAR`; a divisa; 1F: `ALOJAMENTO`, `SALA_DE_RADIO`, `PAIOL`, `GARAGEM_MILITAR`, `HANGAR_DO_CACA`, `TORRE_DA_BASE`, `GUARITA_MILITAR`, `USINAGEM`, `PLATAFORMA_DO_METRO`, `MEZANINO_DO_METRO`, `ACESSO_DO_METRO`, `VIA_DO_METRO`. Reservados para depois: `ALOJAMENTO_DOS_BOMBEIROS` (a 2A; a colisão do [[julgamento-1]]: dois nomes), `IMIGRACAO` (4A) |
| `Ambiente.POR_NOME` | 1D | as linhas do `TERMINAL` (o saguão e os cômodos), do `HANGAR` (o ambiente `HANGAR`) e da `TORRE_DE_CONTROLE` (o `ESCRITORIO_DA_INDUSTRIA`, a sala de controle de hoje); nenhum tipo novo de prédio nesta onda (o `Predio.Tipo` não muda) |
| `Interiores.Cena` | 1D (os nomes, a reserva) | `TETO_CAIDO`, `ULTIMA_RODADA`, `MERCADO_SAQUEADO`, depois da `SALA_SAQUEADA` |
| `Mobilia.Estado` | 1D | `ABERTO`, `QUEBRADO`, depois do `TOMBADO` (o blockstate de todo móvel muda: o gerador da 1D) |
| `TipoDeCarro` (Carros) | 1C | `PECA_METADE_DIANTEIRA`, `PECA_METADE_TRASEIRA` depois da `PECA_ENGRENAGENS` (antes do `JIPE`: o tipo é salvo pelo nome); no fim, depois do `CAMINHAO_DE_LIXO`: `MOTO_DA_POLICIA`, `PATINETE`, `CAMINHAO_FORA_DE_ESTRADA`. A 1C muda a regra do `TrensTest` e do `MilitaresTest` ("depois do `CACA`, só os tipos da variação e da parte 3, nesta ordem") sem mexer no resto das asserções |
| `Material` (Ruínas, obras) | 1M | no fim: as entradas da mineradora (o prefixo `MINA_` nos nomes que podem colidir) |
| `PlanoDoMetro.Material` (Ruínas, metrô) | 1R | no fim: `PAINEL`, `MAPA`, `NUMERO` (a casca da parede) |
| `Peca` (Ruínas, prédios) | 1R | no fim: `ESTEIRA_DE_RESTITUICAO` (o anel da restituição no Volume; a 1D o lê) |
| `Sinalizacao.Coisa` e `.Tipo` | 1R | no fim: `HIDRANTE`, `ORELHAO`, `PAINEL` (a ponta do abrigo) |

### 2.3 As classes e os pacotes novos

- **1M:** Ruínas o pacote `mineradora` (`Mineradoras`, `MineradorasDoMundo`, `ObrasDaMineradora`: os três da reserva; a 1M acrescenta a
  `PlantaDaMineradora` e os `DesenhosDaMineradora`), `BlocosDaMineradora`, `client/CamadasDaMineradora`; testes `MineradorasTest`,
  `PlantaDaMineradoraTest`, `PreviaDaMineradoraTest`; dev `IrNaMineradora`; lab `gera_mineradora.py`; o doc 20 da arquitetura (a mineradora).
- **1R:** Ruínas `BlocosDaRua`, `client/CamadasDaRua`; os métodos novos no `Sinalizacao`, no `PlanoDoMetro`, na `PlantaDoMetro`, no
  `PrediosDoAeroporto` e na `PlantaDaVila`; testes `HidrantesTest`, `PainelDeAnuncioTest`, `MapaDoMetroTest`, o `PlantaDaVilaTest` de hoje;
  dev `IrNaCidade`; lab `gera_rua.py` (e o `gera_metro.py`, o `gera_aeroporto.py` de hoje).
- **1C:** Carros `NaMineradora`, `NoAterroSanitario`; testes `NaMineradoraTest`, `NoAterroSanitarioTest`, `MotoDaPoliciaTest`, `PatineteTest`;
  dev `IrNosVeiculos`; lab `lab/veiculos/moto_da_policia.py`, `patinete.py`, `caminhao_fora_de_estrada.py`, `peca_metade_dianteira.py`,
  `peca_metade_traseira.py` (a função de corte do sedã), e o `gondola.py` de hoje (a carga).
- **1F:** decoração `InterioresDaBase`, `InterioresDoMetro` (os dois da reserva), o `InterioresDaIndustria` e o `LixoNasRuas` de hoje; testes
  `InterioresDaBaseTest`, `InterioresDoMetroTest`, o `InterioresDaIndustriaTest` e o `LixoNasRuasTest` de hoje; dev `IrNaDecoracaoDeFora`;
  lab `decoracao3_fora.py` (o módulo da família, da reserva).
- **1D:** decoração `InterioresDoAeroporto`, `InterioresDoComercio`, `InterioresDaCasa` (os três da reserva), o `Interiores`, o `Comodos`, o
  `Guardados`, o `Mobiliar` e os `bloco/` de hoje; testes `InterioresDoAeroportoTest` e os de hoje (`InterioresTest`, `InterioresDoComercioTest`,
  `GuardadosTest`, `PreviaDosInterioresTest`); dev o `IrNaDecoracao` de hoje (os ambientes novos e as cenas); lab `decoracao3_dentro.py` e os
  geradores de hoje da decoração.

### 2.4 Os sais e os canais

Ocupados no código de 18/10/2026 (conferido): os canais das Ruínas até 2059 (2060 a 2099 reservados para a vocação da vila); os sais do
Carros de `0xCA77_0001L` a `0x0048L` (livres: `0x0043`, `0x0044`, `0x0046`, `0x0047`, `0x0049` a `0x004F`); o `LixoNasRuas` usa os canais 4 a
16; os da decoração 1850 a 1899 seguem reservados sem uso. O `SaisTest` reprova o sal novo repetido.

| conta (dona) | o sal | os canais |
|---|---|---|
| a mineradora (1M) | `Mineradoras.SAL_MINERADORA = 0x313E_7A0A_D0BA_2100L` (na reserva) | 2100 a 2114 o sítio; 2115 a 2149 a planta, os desenhos e os ruídos |
| a rua da parte 3 (1R) | `SAL_DA_RUA_3 = 0xC1DA_DE03_0000_2150L` | 2150 a 2179 (o hidrante, o orelhão, o painel, o outdoor, o mupi) |
| o metrô e o aeroporto da parte 3 (1R) | o mesmo sal | 2180 a 2199 (o painel e o mapa no metrô, os números, a esteira) |
| a vocação da vila (1R) | `SAL_VOCACAO = 0x70CA_CA0D_A71A_2060L` (o da variação) | 2060 a 2079; 2080 a 2099 de reserva |
| Carros (1C) | `0xCA77_0043L` o `NoAterroSanitario`, `0x0044` o carro partido (os da variação), `0x0050` a moto da polícia, `0x0051` o patinete, `0x0052` o `NaMineradora`, `0x0053` o carro no hidrante; `0x0054` a `0x0057` de reserva | — |
| as bases por dentro (1F) | `InterioresDaBase.SAL = 0xBA5E_DEC0_3000_0001L` (na reserva) | (`SplittableRandom`) |
| o metrô na decoração (1F) | `InterioresDoMetro.SAL = 0x3E70_DEC0_3000_0002L` (na reserva) | (`SplittableRandom`) |
| os miúdos de verdade (1F) | o `SAL` de hoje do `LixoNasRuas` | 20 a 39 |
| a usinagem (1F) | o `SAL` de hoje do `InterioresDaIndustria`, com a chave nova | — |
| o pós-passe da parte 3 (1D) | `SAL_PARTE_3 = 0xDEC0_3A00_0000_3001L` (as variantes, os estados aberto e quebrado, os produtos, o berço) | (`SplittableRandom`) |
| as cenas novas (1D) | o `SAL_CENAS` de hoje, com as chaves `0xD3C0_0001L` a `0xD3C0_0003L` (a sala saqueada não muda) | — |

### 2.5 Os comandos, os roteiros e os mundos

| frente | os comandos | o roteiro (`mods/dev/roteiros/`) | o mundo novo |
|---|---|---|---|
| 1M | `/dd mineradora ir CENA INDICE VISTA DIST ALT` (CENA: `cava`, `britador`, `pilhas`, `correia`, `minerio`, `caminhao`), `/dd mineradora contar RAIO` | `d3-mineradora.txt` | `teste_d3_1m` |
| 1R | `/dd cidade ir hidrante\|orelhao\|painel\|outdoor\|mupi\|mapa\|esteira\|numero\|vocacao INDICE VISTA DIST ALT`, `/dd cidade contar RAIO` | `d3-cidade.txt` | `teste_d3_1r` |
| 1C | `/dd veiculos ir moto_da_policia\|patinete\|fora_de_estrada\|metade\|lixo_no_aterro\|gondola INDICE VISTA DIST ALT`, `/dd veiculos contar RAIO` | `d3-veiculos.txt` | `teste_d3_1c` |
| 1F | `/dd decoracao_fora ir base\|usinagem\|metro\|miudo\|carrinho INDICE VISTA DIST ALT`, `/dd decoracao_fora contar RAIO` | `d3-fora.txt` | `teste_d3_1f` |
| 1D | o `/dd decoracao ir AMBIENTE INDICE [MOVEL]` de hoje (os ambientes novos entram sozinhos pelo nome) e `/dd decoracao cena teto_caido\|ultima_rodada\|mercado_saqueado INDICE` | `d3-dentro.txt` | `teste_d3_1d` |
| a integração | — | `d3-onda1.txt` | `teste_d3_onda1` |

A semente de todos é 20261003. A rodada repetida depois de um conserto usa o sufixo (`teste_d3_1m_b`), nunca o mesmo nome. Os quatro comandos
novos já estão registrados no `DevilsDenDev`, vazios (a reserva).

### 2.6 As fontes do medidor

Cinco linhas reservadas no `Fontes.TODAS`, vazias até a dona: `mineradora` (1M: as minas, a rara de longe, com o teto do aterro),
`cidade3` (1R), `veiculos3` (1C: os tipos novos pelo rótulo), `decoracao3_fora` (1F) e `decoracao3_dentro` (1D: os móveis novos por
ambiente, lendo o `Interiores.ONDE_DA_PARTE_3`, e as cenas por caminhada).

## 3. Os contratos (quem expõe e quem chama)

As assinaturas são da reserva e não mudam sem o integrador; a dona pode acrescentar, nunca trocar. Tudo é conta pura, o mesmo em qualquer
ordem dos chunks. A ordem dos merges ([[lista]] §7.1) põe quem expõe antes de quem chama: 1M → 1R → 1C → 1F → 1D.

1. **`com.devilsden.ruinas.mineradora.MineradorasDoMundo`** (dona 1M). Chamam: o `NaMineradora` (1C), o `TerrenoReservado` (já inscrito no
   `DevilsDenRuinas`), o dev e a fonte `mineradora`.
   ```java
   public static MineradorasDoMundo de(Rodovias rodovias)          // guardado no Rodovias.sitioDaVariacao
   public boolean ocupa(int x0, int z0, int x1, int z1)
   public boolean reservado(int x0, int z0, int x1, int z1)
   public enum Cena { PARADO, CARREGADO, SEM_PNEU, NA_OFICINA, TOMBADO }
   public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena, int frota) {}   // frota: o número pintado, de 1 a 99
   public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1)
   public record Mina(int x0, int z0, int x1, int z1, int y, boolean grande, double estado, String assinatura) {}
   public List<Mina> minas(int x0, int z0, int x1, int z1)
   ```
2. **A base 10, na `com.devilsden.ruinas.cidade.PlantaDoMetro`** (dona 1R). Chamam: o `InterioresDoMetro` (1F), o `NaCalcada` (1C: o
   patinete no patamar), o `orelhao` no mezanino (1R).
   ```java
   public enum Chao { PLATAFORMA, ILHA, MEZANINO, PATAMAR, PASSAGEM, LASTRO }
   public record ChaoDoMetro(int x, int z, int y, Chao chao, int linha, int estacao) {}      // y: o bloco do piso
   public record ParedeDeAzulejo(int x, int z, int y, int rumo, int altura, Chao de) {}
   public List<ChaoDoMetro> chaoEm(int x0, int z0, int x1, int z1)
   public List<ParedeDeAzulejo> paredesEm(int x0, int z0, int x1, int z1)
   ```
3. **`Sinalizacao.hidrantesPerto`** (dona 1R). Chama: o `NoPoste` (1C: o carro encostado em 1 de cada 4 hidrantes tortos, o sal `0x0053`).
   ```java
   public record Hidrante(int x, int y, int z, int rumo, int estado) {}    // 0 inteiro, 1 desbotado, 2 sem as tampas, 3 torto, 4 arrancado
   public static List<Hidrante> hidrantesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1)
   ```
4. **`PrediosDoAeroporto.fileiraDoCheckIn` e `aneisDaRestituicao`** (dona 1R). Chama: o `InterioresDoAeroporto` (1D: o SAGUAO e a
   RESTITUICAO). A 1R troca a `BASE` da fileira por ar e a `CHAPA` do anel pela esteira (a `Peca.ESTEIRA_DE_RESTITUICAO`).
   ```java
   public static List<int[]> fileiraDoCheckIn(Predio p)     // {x, z, rumo do lado do passageiro}
   public static List<int[]> aneisDaRestituicao(Predio p)   // {x0, z0, x1, z1}, no y 1
   ```
5. **A guarita da base** (na reserva): o `DesenhosDaBase` dá o nome `"guarita"` às duas guaritas da portaria (só o retângulo; nenhum bloco
   nem sorteio). Chama: o `InterioresDaBase` (1F), pelas partes com nome, como as outras.
6. **Os ganchos da decoração** (na reserva; as frentes só enchem o corpo): o `Interiores.mobiliar` chama a `receita` de cada família pelo
   ambiente; o `Interiores.ONDE_DA_PARTE_3` junta o `ONDE` de cada família; o fim do `Interiores.Sala.completar` chama o
   `LixoNasRuas.nosComodos` (1F); o `Mobiliar.construir` chama o `InterioresDaBase.construir` e o `InterioresDoMetro.construir` (1F), que
   podem usar o `ondePor`, o `porNaParede`, o `cabe`, o `veiculosEm` e o `marcar` do `Mobiliar` (abertos para o pacote; nada mudou dentro).
7. **Os módulos do lab da decoração** (na reserva): o `lab/gera_decoracao.py` junta o `moveis(g)` e o `variantes(g)` de cada família, e o
   `lab/gera_texturas_decoracao.py` o `materiais(t)`. A 1D acrescenta ao dela o `abertos(g)` e o `quebrados(g)` dos estados novos e lê o
   `abertos(g)` da 1F, se houver (`getattr(familia, "abertos", None)`): o armário de armas aberto (a seção 4.4).
8. **As fichas do `Mobilia`** (na reserva): o que o tomba e a altura não dizem (sem colisão, na parede, miúdo, pede o de cima, passa do
   bloco, guardado, de madeira, as variantes), numa ficha por frente no fim do arquivo; os métodos leem as duas.

## 4. As frentes

### 4.1 1M — a mineradora (família Ro; alvo 1,3 M, teto 1,6 M)

**As linhas:** a `mineradora` (o lugar), a `cava_em_bancadas`, o `britador_primario`, as `pilhas_de_brita`, o `trecho_de_correia` (a lista
3.7 e 3.6); **o acréscimo do dono:** o `minerio_de_ferro_empobrecido` (a 1M é a dona do bloco: a pedra com pouca pinta de ferro, nas
bancadas e nas pilhas; nunca gerado solto no subsolo; a textura que a 1C copia na carga da gôndola).
**Os arquivos:** o pacote `mineradora`, o `BlocosDaMineradora`, o `CamadasDaMineradora`, as entradas novas do `Material` (no fim), o
`IrNaMineradora`, o `lab/gera_mineradora.py`, os blockstates, os modelos e as texturas com o prefixo `mina_` (ou o id), o doc 20.
**O sítio:** o molde do `AterrosSanitarios` (a busca dos presídios), só nas metrópoles, na franja, com a CHANCE calibrada no teste para a
mesma fração das metrópoles do aterro sanitário (~31% delas, a medida da variação); o nível 7 da ordem de leitura (lê o aterro, as
subestações e as linhas, as bases, os presídios, os distritos, os aeroportos, as quedas, as pistas e a ferrovia; nenhum de antes a lê);
guardado no `Rodovias.sitioDaVariacao`. A pequena (1 bancada, o britador, 2 pilhas) e a grande (3 a 5 bancadas, a planta inteira); a rocha
pela semente (o calcário perto do distrito com os silos de cimento); o estado de 0,25 a 0,9.
**A digital e a prova:** nada de antes muda (o nível 7): a prova é a das digitais de hoje iguais no build (o `HashDeAntes`, as obras das
bases, do aterro sanitário e da energia, a `DIGITAL_DA_RUA`, o `RodoviasDeAntesTest`). O trecho de correia nos silos e no alto-forno
(trocar a chapa do `Desenhos.esteira`) muda a digital dos desenhos da indústria: fica fora da onda 1 (a lista: "na onda 1, na mina"); se
sobrar, com a prova (só as esteiras mudam) e o dono decide pelas fotos.
**As frequências:** a mina em ~31% das metrópoles (±5 pontos), no máximo 0,12 por caminhada de 10 km (o teto do aterro); o talude desabado
em 30% das cavas; o matacão na boca da moega em 40%; o minério empobrecido em 20 a 40% das faces de bancada (proposta).
**Os contratos:** expõe o `MineradorasDoMundo` (a seção 3, 1); o `caminhao_fora_de_estrada` é da 1C.
**O roteiro:** `d3-mineradora.txt` no `teste_d3_1m` (a mina pequena e a grande de longe, a cava, o britador, as pilhas, a correia, o
minério de perto).
**O corte, se apertar:** fica o núcleo (o sítio, a pequena, a cava de encosta, o britador, 2 pilhas, o trecho de correia e o minério
empobrecido); saem a grande, o poço com a rampa em espiral, o silo de expedição e a cabine do britador.

### 4.2 1R — a cidade (família Rc; alvo 0,9 M, teto 1,1 M)

**As linhas:** o `hidrante_de_coluna`, a `esteira_de_restituicao`, o `orelhao`, o `painel_de_anuncio`, o `mapa_do_metro`, a base 10 e o kit
da vila (a lista §1, 3.2, 3.5, 3.9 e 3.11). **Os acréscimos do dono:** o orelhão entra (a resposta 8); a imagem da garrafa escura com a
onda branca fica, sem o nome (a 12); o mapa sem texto (a 11: ele já tinha pedido); **os números pintados** (a resposta 1) onde a lista pôs a
pergunta 1: o portão da sala de embarque e a ilha de cada esteira (o `PrediosDoAeroporto`), o túnel e a plataforma do metrô (o
`PlanoDoMetro`), com o bloco `numero_na_parede`. A frota do caminhão da mina é pintada no veículo (a 1C).
**Os arquivos:** o `BlocosDaRua`, o `CamadasDaRua`, o `BlocosDoAeroporto` e o `BlocosDoMetro`, o `Sinalizacao`, o `PlanoDoMetro`, a
`PlantaDoMetro`, o `PrediosDoAeroporto`, a `Peca` (a entrada nova no fim), a `PlantaDaVila`, o `IrNaCidade`, o `lab/gera_rua.py`, o
`gera_metro.py` e o `gera_aeroporto.py` (os arquivos novos com o prefixo `rua_` ou o id).
**As digitais e a prova:** o hidrante, o orelhão e o painel do abrigo entram na `Sinalizacao` num passo à parte, com o sal próprio, depois
dos de hoje: o `HashDeAntes` (a planta e a sinalização das 3 metrópoles e 2 vilas) muda; a prova: com as coisas novas filtradas, o número
velho. A esteira e a fileira do check-in mudam o desenho do terminal (◆; a prova: só as células do anel e da fileira mudam). O painel, o
mapa e os números do metrô mudam a casca da parede (◆; a prova: só as células de parede com o `Material` novo mudam, e o resto do plano do
metrô igual). O kit da vila muda as digitais das vilas e o `HASH_DOS_DESENHOS` (◆; a prova: só os prédios do kit mudam), como o plano da
variação previa (§6.3 C).
**As frequências:** o hidrante comum na avenida (a frente do quartel 60%, do hospital, do shopping, da escola, do mercado e das plantas 25%
cada); o orelhão ocasional (perto das esquinas, da praça, do ponto, do hospital e da escola); o painel comum nas paredes do metrô, 1 ponta
de abrigo em ~40% dos abrigos; o mapa comum no metrô (1 a 2 por plataforma); o mesmo kit da vila ≤ 0,4 por caminhada (era 1,13); a
igreja, o mercado e a escola nos ±15 pontos de hoje.
**Os contratos:** expõe a base 10, o `hidrantesPerto` e os lugares do terminal (a seção 3, 2 a 4).
**O roteiro:** `d3-cidade.txt` no `teste_d3_1r` (o hidrante inteiro, torto e arrancado; o orelhão e a fileira; o painel no metrô, o mupi, o
outdoor; o mapa de perto; a esteira e o número da ilha; o número do portão; os números do túnel e da plataforma; três vilas de vocações
diferentes).
**O corte, se apertar:** fica o núcleo (o hidrante, o orelhão, o painel do metrô, o mapa, a esteira, os números, a base 10 e o kit da
vila); saem o outdoor e o mupi (o painel fica só no metrô), a fileira de 3 orelhões e os números do túnel (ficam os da plataforma).

### 4.3 1C — os veículos (família C; alvo 0,8 M, teto 1,0 M)

**As linhas:** a `moto_da_policia`, o `patinete`, o `caminhao_fora_de_estrada`, o carro partido ao meio, o caminhão de lixo no aterro (o
`NoAterroSanitario`) (a lista §1, 3.1, 3.7 e 3.10). **Os acréscimos do dono:** o número da frota pintado no fora de estrada (a resposta 1:
o `LugarDoCaminhao.frota`, de 1 a 99, um por mina); a carga "minerio" da `GONDOLA` redesenhada com a cara do minério de ferro empobrecido
(a resposta 6; a pintura é do Carros: o `lab/veiculos/gondola.py`, a mesma chance de hoje: minério 40%, sucata 15%, vazia 45%).
**Os arquivos:** o `TipoDeCarro` (o dono do enum na onda), as `Pinturas`, o `Estacionar`, a `Frota`, as `Variacoes`, o `Mecanismo`, a
`Postura`, o `NaFrente`, o `NoBloqueio`, o `NoPresidio`, o `NaCalcada`, o `NoPoste`, os novos `NaMineradora` e `NoAterroSanitario`, o
`IrNosVeiculos`, o `lab/gera_carros.py`, o `lab/tipos_java.py`, o `lab/veiculos/*`.
**As digitais e a prova:** os tipos novos no fim e cada lugar com o sorteio próprio (os sais da seção 2.4): a moto da calçada por sorteio à
parte (a `Mistura` não muda), a da delegacia, a dos bloqueios e a do presídio depois dos de hoje. A `DIGITAL_DA_RUA` e a Frota do
`RodoviasDeAntesTest` mudam só onde entra a moto, o patinete ou o carro no hidrante (a prova: sem os tipos novos e sem os hidrantes, os
números velhos); as peças do `RodoviasDeAntesTest` mudam só nos trechos com as metades (a prova do plano da variação, §5.2); o resto igual.
A carga da gôndola é só a arte (as digitais dos trens, iguais).
**As frequências:** a moto ~4 por metrópole (a frente da delegacia 30%, os bloqueios 35%, o pátio do presídio 15%, 1 em ~150 motos da
calçada, nunca na vila); o patinete ocasional na metrópole; o fora de estrada 2 a 6 por mina (tombado 3%, um por mina no máximo); o carro
partido em 2% dos batidos de frente da rodovia, λ ≈ 0,15 por 10 km (teto 0,3); o caminhão de lixo 1 a 3 por aterro, só o da frente de
trabalho na onda 1 (o da rampa pede a base 9, onda 3), na catraca de 0,55 por caminhada dos `veiculos_raros`.
**Os contratos:** chama o `MineradorasDoMundo` (1M), o `hidrantesPerto` e a base 10 (1R), o `AterrosSanitariosDoMundo` de hoje.
**O roteiro:** `d3-veiculos.txt` no `teste_d3_1c` (a moto na delegacia e no bloqueio; o patinete na calçada e no patamar; o fora de
estrada com o número; o carro partido; o caminhão de lixo no aterro; a gôndola com o minério novo).
**O corte, se apertar:** fica o núcleo (a moto da polícia, o patinete, o fora de estrada parado e carregado com o número, o carro partido, o
caminhão no aterro); saem as pinturas de resgate e de trânsito da moto, a pilha de patinetes, o fora de estrada na oficina e tombado, o
carro no hidrante (vai para a costura da integração) e a carga da gôndola (vai para a onda 2).

### 4.4 1F — a decoração de fora (família D-fora; alvo 1,2 M, teto 1,5 M)

**As linhas:** o `galpao_pela_planta` e o `torno_mecanico`, os `interiores_da_base`, o `metro_na_decoracao`, a `latinha`, a `garrafa_pet` e
o `jornal_dobrado` (a lista 3.3, 3.6, 3.8 e 3.11). **Os acréscimos do dono:** o ARMÁRIO DE ARMAS ABERTO mostrando as armas (a resposta 2)
nos interiores da base; os posters do metrô só imagem (a 1R os desenha; a 1F os empresta); a latinha, a PET e o jornal como objetos
pequenos de verdade; o **carrinho de bebê vazio** (a resposta 5), raríssimo nas ruas (a 1F é a dona do id e da arte; a 1D o põe no
aeroporto).
**O armário de armas (o bloco é da decoração de dentro):** o `armario_de_armas` é um `Mobilia` guardado, e o ESTADO aberto é da 1D (o
`BlocoMovel`, o `BlocoGuardado`, o blockstate). **Nesta onda, a 1F é a dona do estado aberto do armário de armas:** o desenho com as armas à
mostra (o `abertos(g)` do `lab/decoracao3_fora.py` e as texturas `d3f_`), a chance dele aberto ou fechado nos interiores da base (o paiol,
o alojamento, a sala de rádio) e a prova dele no teste da 1F. A 1D faz o ESTADO para todos os guardados e, no gerador, lê o desenho da 1F
(a seção 3, 7); a chance do armário aberto na DELEGACIA é da 1D (a receita dela). O guardado com loot continua fechado (o `Guardados` sabe a
origem); o aberto mostra as armas como desenho, sem item.
**Os ids:** `torno_mecanico`, `latinha`, `jornal_enrolado`, `pilha_de_jornais`, `revistas`, `carrinho_de_bebe` (registrados); a
`garrafa_pet` e o `jornal_no_chao` ganham as variantes (o dobrado, a PET deitada, amassada, de pé) pela ficha da 1F. A `folha_presa` (a
base 8) fica para a onda 3.
**Os arquivos:** o `InterioresDaBase`, o `InterioresDoMetro`, o `InterioresDaIndustria`, o `LixoNasRuas`, os testes deles, o
`IrNaDecoracaoDeFora`, o `lab/decoracao3_fora.py`, as linhas do bloco da 1F no `Mobilia` (o enum e a ficha), no `Ambiente` e no
`Guardados.movel`, e as cores da 1F no `PreviaDosInterioresTest`.
**As digitais e a prova:** o galpão pela planta muda os galpões das plantas (◆; a prova no `InterioresDaIndustriaTest`: o armazém e o
fundo do galpão de hoje em ~30% de cada receita saem iguais); os miúdos de verdade mudam o tipo dos montes de lixo (as posições iguais,
como na 1L); os interiores da base e o metrô são novos (nada de antes); os miúdos dentro dos cômodos vêm depois do pós-passe, com o
sorteio próprio (a `DIGITAL_DAS_RECEITAS` igual).
**As frequências:** o torno comum na usinagem (fileira de 2 a 5), 15% das mecânicas grandes; o armário de armas aberto em 30 a 50% dos
paióis (proposta); a latinha e a PET comuns, na cota de hoje; o jornal comum a raro (os jornais na porta em 3 a 8% das casas); o carrinho de
bebê nas ruas raríssimo (≤ 0,1 por caminhada de 10 km; proposta); os interiores da base em toda base que tem o prédio.
**Os contratos:** chama a base 10 (1R) e a guarita da reserva; expõe o carrinho de bebê (o id e a arte) para a 1D.
**O roteiro:** `d3-fora.txt` no `teste_d3_1f` (o alojamento, o paiol com o armário aberto, a garagem; a usinagem com os tornos; a
plataforma e o mezanino do metrô; a latinha, a PET e o jornal de perto; o carrinho na calçada).
**O corte, se apertar:** fica o núcleo (o alojamento, o paiol com o armário de armas aberto, a garagem, a usinagem com o torno, a latinha,
a PET, o jornal, a plataforma e o mezanino do metrô, o carrinho de bebê); saem a torre, a guarita e o hangar do caça, os miúdos dentro dos
cômodos e o lastro do metrô.

### 4.5 1D — a decoração de dentro (família D-dentro; alvo 1,3 M, teto 1,6 M)

**As linhas:** os `ambientes_do_aeroporto`, o `balcao_de_check_in`, o `assento_de_embarque`, a `gondola_com_andar_caido`, a
`gondola_ultimos_produtos`, a `caixa_registradora_arrombada`, as `prateleiras_caidas`, os `produtos_no_chao`, o `mercado_saqueado`, o
`estado_aberto`, o `estado_quebrado` e as 7 pendências da parte 2 (o `buffet`, a `maca`, a `tv_no_suporte`, o `colchao_no_chao`, o
`tanque_de_lavar` com a ÁREA DE SERVIÇO, as cenas do teto caído e da última rodada) (a lista §1, 3.5, 3.12 e 3.14). **Os acréscimos do
dono:** o carrinho de bebê vazio no aeroporto (a resposta 5; no máximo 1 por terminal, na fila, no portão ou na restituição; a arte é da
1F); o **berço** nas casas (a resposta 5; o id `berco`, da 1D); as fotos de antes do terminal deixam de valer (a resposta 13: pode
continuar).
**Os arquivos:** o `Interiores`, o `Comodos`, o `Guardados`, o `Mobiliar` (fora dos ganchos da 1F), os `bloco/`, o `InterioresDoAeroporto`,
o `InterioresDoComercio`, o `InterioresDaCasa`, os testes deles, o `IrNaDecoracao`, o `lab/decoracao3_dentro.py`, o
`lab/gera_decoracao.py` e o `lab/gera_texturas_decoracao.py` (os estados novos), as linhas do bloco da 1D no `Mobilia`, no `Ambiente` e no
`Guardados.movel`, e as cores da 1D no `PreviaDosInterioresTest`.
**As digitais e a prova:** a troca das linhas do `TERMINAL`, do `HANGAR` e da `TORRE_DE_CONTROLE` no `POR_NOME` muda a
`DIGITAL_DAS_RECEITAS` (◆; a prova: com esses três tipos na regra de antes, a conta dá a de hoje, `0xB24015796F1595AB` em 161.327 móveis,
exata). As variantes, os estados, os produtos, o berço e as cenas vão no pós-passe, com o `SAL_PARTE_3` e o `SAL_CENAS` nas chaves novas
(as receitas e a sala saqueada iguais). O blockstate de todo móvel ganha o aberto e o quebrado: conferir que os valores de hoje continuam
valendo.
**As frequências:** o check-in define o saguão (o monitor arrancado em 25% dos balcões, a fileira saqueada em 30% dos terminais); os
assentos em 60% dos saguões; a gôndola com o andar caído em 40 a 55% dos salões (1 a 4 gôndolas); os últimos produtos em 30 a 45% das
gôndolas; a caixa arrombada em 20 a 35% dos caixas (70 a 80% no saque); as prateleiras caídas na frente de 85% das gôndolas quebradas; os
produtos em 35 a 50% dos salões; o mercado saqueado em 3% dos mercados; o aberto em 25 a 40% dos postos; o quebrado em 5 a 15% de cada; o
buffet em 1 de 2 restaurantes; o tanque define a área de serviço (até 80%); a última rodada em 5% dos bares; o teto caído em metade dos
buracos (λ ≤ 0,5); o berço em 20 a 35% das casas com dois quartos (proposta); o carrinho em ≤ 1 por terminal.
**Os contratos:** chama os lugares do terminal (1R) e o carrinho de bebê (1F, na costura: até o merge da 1F, a caixa provisória).
**O roteiro:** `d3-dentro.txt` no `teste_d3_1d` (o saguão com o check-in e os assentos; a espera; a restituição com a esteira; o hangar; o
mercado com as gôndolas caídas, os produtos, a caixa e o saque; o aberto e o quebrado; a área de serviço; o berço; o bar da última rodada;
o teto caído).
**O corte, se apertar:** fica o núcleo (o saguão, a espera e a restituição, o check-in, os assentos, o mercado inteiro, o aberto, as 5
pendências de móveis, o berço e o carrinho no aeroporto); saem o quebrado (de 11 móveis para 4), as cenas do teto caído e da última
rodada, o HANGAR e a REVISTA (vão para a 2A).

### 4.6 O resumo das 5

| frente | a família | as linhas (com os acréscimos) | os ids novos | o mundo | alvo / teto |
|---|---|---|---|---|---|
| 1M | Ro | 6 | 8 blocos das Ruínas | `teste_d3_1m` | 1,3 / 1,6 M |
| 1R | Rc | 8 | 6 blocos das Ruínas | `teste_d3_1r` | 0,9 / 1,1 M |
| 1C | C | 6 | 5 tipos de veículo | `teste_d3_1c` | 0,8 / 1,0 M |
| 1F | D-fora | 8 | 6 móveis, 12 ambientes | `teste_d3_1f` | 1,2 / 1,5 M |
| 1D | D-dentro | 19 | 10 móveis, 6 ambientes, 3 cenas, 2 estados | `teste_d3_1d` | 1,3 / 1,6 M |
| **onda 1** | | **47** | | `teste_d3_onda1` | **5,5 / 6,8 M** |

## 5. O que o commit de reserva pôs no código (nada muda no mundo)

- **Os ids e os ambientes:** os 16 móveis no fim do `Mobilia`, em dois blocos (a 1D, a 1F) separados pela divisa, com a caixa provisória
  dos módulos `lab/decoracao3_dentro.py` e `lab/decoracao3_fora.py` (o gerador escreveu os arquivos novos e os nomes; o resto saiu igual); as
  fichas por frente no fim do `Mobilia`; os 18 ambientes no fim do `Ambiente` (o `POR_NOME` intacto); as linhas provisórias deles no
  `Guardados.movel`; as cenas `TETO_CAIDO`, `ULTIMA_RODADA` e `MERCADO_SAQUEADO` no `Interiores.Cena`; as cores das 16 no
  `PreviaDosInterioresTest`; o `BlocosDaDecoracaoTest` conta "4 ou mais" móveis com variante.
- **Os ganchos:** o `Interiores.mobiliar` chama as receitas das famílias; o `Interiores.ONDE_DA_PARTE_3`; o `LixoNasRuas.nosComodos` no fim
  do `Sala.completar`; o `Mobiliar.construir` chama o `InterioresDaBase` e o `InterioresDoMetro`; no `DevilsDenRuinas`, o
  `BlocosDaMineradora`, o `BlocosDaRua` e o terreno reservado das minas; no `DevilsDenRuinasClient`, o `CamadasDaMineradora` e o
  `CamadasDaRua`; no `Estrada.place`, a `ObrasDaMineradora` depois da energia; no `DevilsDenDev`, os quatro comandos; no `Fontes.TODAS`, as
  cinco fontes; no `DesenhosDaBase`, o nome da guarita.
- **As assinaturas vazias:** o pacote `mineradora`; a base 10 na `PlantaDoMetro`; o `Sinalizacao.hidrantesPerto`; o
  `PrediosDoAeroporto.fileiraDoCheckIn` e o `aneisDaRestituicao`; as classes das famílias da decoração (a `receita` e o `ONDE` de cada uma).
- **A prova:** o build inteiro passou com todas as digitais de antes iguais (o [[LEIA]] guarda o hash e o resultado).

## 6. O que divergiu da lista

1. **O carrinho de bebê** estava na onda 4 (C, a 4A, condicionado à ?5): a resposta 5 o traz para a onda 1, com a arte e as ruas da 1F e o
   aeroporto da 1D. A 4A fica com 20 linhas.
2. **Os números pintados** estavam espalhados em itens das ondas 2 a 4 (o `balcao_do_portao` da 2A, a `via_do_metro` da 4R), cada um "só
   com o sim da ?1": o pedido desta onda os põe na 1R agora (o bloco `numero_na_parede`), e os itens de depois usam o bloco.
3. **Quatro linhas novas** das respostas do dono, fora das 289 (como as pendências): o minério de ferro empobrecido (1M), a carga da
   gôndola (1C), os números pintados (1R) e o berço (1D). A lista passa a 314 linhas; a onda 1, a 47.
4. **O `ONDE` não virou a união** (a lista §7.4): ficou o da parte 2, e a união é o `Interiores.ONDE_DA_PARTE_3`, porque a fonte
   `decoracao2` do medidor e o `InterioresTest` leem o `ONDE` como "os móveis da parte 2".
5. **A fileira do check-in e o anel da restituição no `PrediosDoAeroporto`** são da 1R (a família Rc), não da 1D: a linha do
   `balcao_de_check_in` dizia que o `PrediosDoAeroporto` deixava de pôr a BASE; a 1D lê a fileira pelo contrato.
6. **O `jornal_dobrado`** é a variante do `jornal_no_chao` da 1L, mais três ids novos (`jornal_enrolado`, `pilha_de_jornais`, `revistas`),
   como a ficha RU 6 já dizia; a `folha_presa` fica para a onda 3 (a base 8).
7. **O ALOJAMENTO** ficou com dois nomes (a colisão do [[julgamento-1]]): o da base (1F, agora) e o `ALOJAMENTO_DOS_BOMBEIROS` (2A).
8. **O nome da guarita** na base é da reserva (2 linhas no `DesenhosDaBase`, sem bloco nem sorteio): nenhuma frente das obras militares
   está na onda 1.
9. **O orçamento:** as cinco frentes somam 5,5 M de alvo e 6,8 M de teto (a lista §6 previa 6,3 M para a onda 1 com a reserva e a
   integração); a correção do dono (sem as perguntas) não muda a conta.

Vizinhos: [[LEIA]] · [[lista]] · [[julgamento-1]] · [[inventario]] · [[../../01-capitulo-1-ambientacao]] · [[../variacao/plano]]   Origem:
[[sem-restricoes-inventadas]] · [[estimar-custo-antes]] · [[nada-com-cara-de-padrao]] · [[sem-minerios-por-enquanto]]
