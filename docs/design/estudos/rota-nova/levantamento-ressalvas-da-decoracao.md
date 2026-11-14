# Levantamento: as ressalvas do dono sobre a decoração (o item 2 do pedido de 14/11/2026)

Levantador "ressalvas-da-decoracao", 14/11/2026. Só leitura no projeto e na memória. Os caminhos são relativos a
`C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den`. O que é ideia minha está marcado como **PROPOSTA**.

## 0. Resumo

- **O tênis:** o problema é de medida no modelo. O bloco `pipa_presa` na forma 2 fica embaixo do braço do poste da rua da vila.
  O modelo pressupõe que o apoio está na divisa do bloco (y 16). O braço, porém, é o `poste` deitado: uma barra de 4 × 4 px no meio
  do bloco de cima. A face de baixo dele fica no **y 22**. Os cadarços terminam 6 px abaixo do braço, e o tênis 3 px abaixo.
  **As outras três formas penduradas no poste têm o mesmo defeito:** a pipa, a armação e a sacola. O par de tênis tem 7,5 × 7 px, e
  a cúpula da luminária vizinha tem 8 × 5 px.
- **Papel e caixas:** 69 blocos dos três mods usam textura de papel, de papelão ou de caixa. Isso dá cerca de 383 modelos só na
  decoração. A variação de hoje fica no estado `gasto`, que só amarela um pouco e põe manchas de 1 a 2 px. De longe, o gasto parece
  igual ao inteiro. Rasgado e triturado não existem no papel de dentro dos prédios, só nos cartazes da rua.
- **A forma mais barata de fazer a mistura** já está no jogo: a lista de modelos no blockstate, que o jogo sorteia pela posição.
  Hoje ela escolhe as 4 horas do relógio e as 3 cores do botijão. Esse caminho não mexe em nenhuma digital.
- **Os relógios:** a face é a mesma em todos, nos três relógios. O gasto do relógio de parede não troca a face. A "rachadura" que a
  face já tem é desenhada com 40% de mistura e não aparece de longe.

## 1. O tênis pendurado no poste da vila

### 1.1 O que existe hoje (há dois tênis diferentes)

| | o tênis no poste da rua da vila (é o do dono) | o tênis no vão do fio (a rodovia perto da vila) |
|---|---|---|
| a conta | `Rua4R.pipasNosPostes` (`mods/ruinas/.../estrada/Rua4R.java:938-967`): pega o poste INTEIRO da rua da vila e sorteia o "preso" (a pipa 45%, a armação 25%, o **tênis 20%**, a sacola 10%: `Rua4R.java:952-953`). O tênis e a sacola ficam "debaixo do braço" (`:954-955`) | `Rua4R.fioEnfeitado`, `enfeiteDoVao`, `comOEnfeite` (`Rua4R.java:981-1019`), chamado pela `FichaDosFios.doPoste`. O enfeite fica no ponto de 0,55 a 0,95 do meio-vão |
| no mundo | `Rua4R.noPoste` (`Rua4R.java:1269-1303`) procura o primeiro bloco cheio de cima para baixo na coluna da peça (o braço) e põe a peça logo abaixo dele (`alvo = braco - 1`) | é desenhado no cliente pelo `FiosRenderer` (não é bloco) |
| o bloco | `pipa_presa` (`BlocosDa4R.java:223`, sem colisão, `FORMA_5`; as formas em `:112-113`: 0 a pipa, 1 a armação, 2 o tênis, 3 a sacola, 4 a linha) | `FichaDosFios.Enfeite.TENIS` (`FichaDosFios.java:76-78`) |
| o modelo | `lab/r4_obras.py:409-439` (a função `pipa`) gera `models/block/pipa_presa_2.json`. O sapato vem de `lab/calcado.py:122` (`tenis`, o mesmo desenho do "objeto perdido" da 3I) | `FiosRenderer.java:241-257`: quadros chapados e cadarços como "varetas" de 0,6 px (`:283-295`, `w = 0.3F / 16`) |
| a textura | `r4_tenis_couro` azul (52, 74, 120), `r4_tenis_sola` branco-sujo, `r4_tenis_detalhe`, `r4_tenis_dentro` (`lab/r4_obras.py:81-84`) | cor por vértice: lona (0,82; 0,80; 0,76) e sola (0,20) |
| quanto | 20 dos 90 presos em 3.347 postes de rua de vila (2,7%); `docs/arquitetura/08-cidades-e-estradas.md:2331` (Frente4RTest) | 10 dos 61 enfeites em 97 km de rede de madeira; `docs/arquitetura/18-a-energia.md:219-226` |

As queixas do dono são três: o tênis flutua, ele está grudado no poste da vila e tem quase o tamanho da lâmpada. As três apontam
para o **bloco `pipa_presa` forma 2**. No vão da rodovia não há lâmpada, e lá o tênis sai do próprio fio, então não flutua.

### 1.2 Por que ele flutua (a medida)

- **O braço do poste da rua.** Na `PostesDeLuz.pecas` (estado INTEIRO, `PostesDeLuz.java:204-229`), o braço tem 2 blocos (`BRACO = 2`,
  `:62`) e a luminária pende sob a ponta (`d·2`, `alto - 1`). O bloco do meio do braço é o `poste` deitado (`Estrada.java:638`).
  O modelo `poste.json` é a barra de 6 a 10 px; deitada, ela ocupa **y 6 a 10** no bloco dela. O tênis fica em `d·1`, logo abaixo
  desse bloco, então a face de baixo do braço está no **y 22** do bloco do tênis.
- **O modelo do tênis** (`pipa_presa_2.json`): os dois "cadarços" vão do y 12 ao 16, com 0,7 px de grossura, em z 7,5 a 8,5. Cada pé
  vai do y 12 ao 19. O gerador explica a conta no comentário de `lab/r4_obras.py:426`: *"do apoio de cima, o y 16"*. Daí os vãos:
  **6 px de ar entre o cadarço e o braço, e 3 px entre o tênis e o braço.**
- **O mesmo erro nas outras formas.** A pipa e a armação (formas 0 e 1) ficam ao lado do poste, "de costas para ele". O modelo vai
  só até z 16, e a face do poste está em **z 22**: 6 px de ar. A sacola (forma 3) prende a alça no y 16, outra vez 6 px abaixo do
  braço. O dono só reparou no tênis.
- **Quem já fez a conta certa:**
  - `luminaria_pendurada.json`: a haste sobe até o **y 22** e encosta no braço.
  - A folha e a sacola presas no poste pela 3I: o `Presos3ITest.java:25` e `:46` pedem o plano do cano em **z 22**.
  - O transformador de poste da 3O vai até **z 21**, a face do poste de madeira de 6 px (`poste_de_madeira.json`: 5 a 11).
- **Por que nenhum teste pegou:** o `Frente4RTest` só conta as peças (`:533`, `:733-738`), e os testes "Presos" são só da decoração.
  Um teste que comparasse com o teto do bloco (y 16) deixaria passar o modelo errado.
- ⚑ **Trava de coerência.** A memória `frente-4r-feita.md` (13/11/2026) registra a revisão das fotos: *"sem roxo e nada flutuando"*. A
  geometria desmente isso para as 4 formas no poste, e a foto do dono de 14/11/2026 confirma o tênis. Não é pergunta para o dono,
  porque a foto dele já decide. É uma correção a registrar.

### 1.3 Por que parece um balão

- **O pé ficou de pé.** Cada tênis é o `calcado.tenis` deitado de lado (`deitar_x`). O comprimento de 7 px virou altura: a sola é uma
  lâmina branca de 3,5 × 7 × 1 px e o cabedal é azul, com 3,1 × 6,5 × 2 px. A boca do sapato está na face norte, de lado, e não em
  cima, onde o cadarço sairia.
- **O cadarço está no lugar errado.** As duas linhas de 0,7 px estão **atrás** dos pés (z 7,5 a 8,5, com os pés em z 3 a 7) e **na
  mesma altura** deles (y 12 a 16). Elas não sobem dos pés para o braço.
- **O resultado, de lado:** um volume azul arredondado com um fio claro descendo junto e nada acima. É o desenho de um balão.

### 1.4 A escala

- Um tênis tem uns 28 a 30 cm de comprimento, 10 de largura e 8 a 10 de altura no calcanhar. Com 1 px = 6,25 cm, isso dá
  **4,5 × 1,6 × 1,5 px**, que no jogo vira 4,5 × 2 × 2 px (o mínimo que se lê é 1 px).
- Hoje cada pé tem **7 px** (44 cm), e o par mede 7,5 × 7 × 4 px.
- A luminária ao lado tem a cúpula de 8 × 4 × 8 px, o vidro de 6 × 1 × 6 e a haste de 2 × 6 × 2 (`luminaria_pendurada.json`). O corpo
  dela tem cerca de 8 × 5 px, então o par de hoje **é mais alto que a cúpula da lâmpada**.
- **PROPOSTA:** cada pé com 4,5 px de comprido, 2 de largo e 2 de alto no calcanhar, a sola com 0,5 a 1 px e o bico para baixo. O par
  fica com uns 5 × 5 px, pendurado de 3 a 5 px abaixo do braço.
- O `calcado.tenis` também desenha o tênis perdido da 3I (`decoracao3_3i.py:1375-1376`). O tênis pendurado deve ganhar a medida
  própria, com uma função nova ou um parâmetro de comprimento cujo padrão continue 7. Assim o da 3I não muda.

### 1.5 Os fios da base 7 e os dois cadarços "iguais aos da fiação"

- **Como os fios são desenhados.** O `FiosRenderer` desenha cada pedaço como uma fita de 24 trechos no `RenderType.leash()`, com cor
  por vértice e sem textura. O CABO tem **1/16 de bloco (1 px)** e cinza 0,22 ≈ RGB 56, com o tom alternando entre 0,8 e 1,0 de
  trecho em trecho (`FiosRenderer.java:105-121`, `:156`; `18-a-energia.md:71-72`). O ESTAI é cinza-claro e mais fino, e a LINHA da
  pipa é clara (0,80; 0,78; 0,70). As pontas fora dos postes (`FichaDosFios.pontaEm`: o cone, o cavalete, o POSTE de luz, a porta,
  a âncora, o mastro) e as quedas curtas também são da base 7 (`18-a-energia.md:83-98`).
- **Caminho (a), pelo modelo (recomendado, PROPOSTA).** Dois elementos de **1 × 1 px**, a grossura do cabo:
  - cada um sai do calcanhar de um pé e sobe até a face de baixo do braço (**y 22**);
  - os dois se cruzam por cima do braço, com o nó em y 26 a 27, um pé de cada lado;
  - ficam girados ±22,5° em volta do eixo do braço, um dos 5 ângulos aceitos ([[o-giro-do-modelo-so-tem-cinco-angulos]]);
  - a volta por cima do braço fica a 0,3 px das faces de lado dele ([[duas-faces-no-mesmo-plano-piscam]]);
  - o elemento que passa do bloco leva a UV explícita (`r4_base.uv_dentro`; [[a-uv-fora-do-quadro-le-o-vizinho]]).

  Na mesma passada: a alça da sacola dá a volta no braço, e a linha da pipa e da armação vai até a face do poste (**z 22**), dando a
  volta no cano (x 5,7 a 10,3; z 21,7 a 26,3). Na **pipa da árvore** (`Obras4R.java:945-971`, ao lado do `tronco_morto`, que é um
  tronco de bloco cheio, `BlocosTerra.java:39`), o que passa do z 16 fica escondido dentro do tronco. **Um modelo só serve aos dois
  apoios**, sem estado novo.
- **Caminho (b), pelo FiosRenderer:** o `pipa_presa` ganharia o block entity dos fios. É literalmente "a fiação", mas custa um block
  entity por peça. Não recomendo.
- **A cor do cadarço é ambígua:** "iguais às da fiação" pode ser o cinza escuro do cabo ou só a finura. **PROPOSTA:** seguir o texto
  ao pé da letra (cinza do cabo, 1 px) e deixar a foto decidir. A alternativa é o branco-sujo de cadarço velho.

### 1.6 A proposta

1. **Refazer as formas 0 a 3 do `pipa_presa` no `lab/r4_obras.py`:**
   - o tênis nas medidas do 1.4, de bico para baixo, com a sola clara, o cabedal na cor e os cadarços do 1.5;
   - a sacola com a alça no braço;
   - a pipa e a armação com a linha até o cano.

   Só modelo e textura.
2. **O tênis do vão (PROPOSTA, pela coerência).** No `FiosRenderer`, cada pé vira uma caixinha 3D de 6 quadros (4,5 × 2 × 2 px) e o
   cadarço vira 1 px. Uma divergência pequena para corrigir: o comentário de `FiosRenderer.java:199` diz "4 × 2 px cada", mas o
   código desenha 4 × 4 (3 de lona e 1 de sola).
3. **Teste novo `PresosDa4RTest` (Ruínas), no molde do `Presos3ITest`.** No modelo, voxels de 1/4 de px, girados:
   - o tênis e a sacola encostam no plano **y 22** por um elemento de 1 px ou mais;
   - a pipa e a armação encostam no plano **z 22**;
   - nada sobra solto.

   Na amostra do mundo do `Frente4RTest`, cada `pipa_presa` precisa do braço (o `poste` deitado) logo acima, ou do cano ao lado, ou do
   tronco.
4. **Lição candidata (PROPOSTA):** *"o apoio fino fica no meio do bloco: o pendurado encosta no apoio, não na divisa"*. O poste de
   metal fica a 6 px da divisa, o de madeira a 5. Na busca reversa: "vou pendurar no poste (no braço)".

### 1.7 O impacto, as provas e o esforço

- **Digitais:** nenhuma muda. A conta e os blocos postos são os mesmos, e o `Frente4RTest` continua com 90 presos e 20 tênis. Não
  precisa de `RegraDa…`: a prova do limite é "nenhuma digital mudou".
- **Fotos:** de perto, a 3 blocos, de baixo e do lado da rua, com a luminária no quadro para comparar a escala.
  - `/dd … tenis_poste` (`IrNa4R.java:66` e `:260`) e os vizinhos da pipa;
  - `/dd fios vitrine` (`VitrineDosFios.java:125-133`) para o tênis do vão.
- **Esforço:** pequeno. Cerca de 0,3 frente; junto com os relógios (3) forma uma frente pequena (4.4).

## 2. Os itens de papel e as caixas

### 2.1 Como a variação é escolhida hoje

- **O estado** (`BlocoMovel.ESTADO`, `bloco/BlocoMovel.java:32-46`): INTEIRO, GASTO, TOMBADO e, desde a 1D, ABERTO e QUEBRADO.
  - A conta escolhe o estado em umas 30 classes (`Interiores`, `Rua3I`, `Industria3I`, `Aeroporto4A`...).
  - O gasto sai em 30 a 80% dos móveis, mais no prédio destruído (`0.3 + 0.5·(1 − estado)`), e em 85% a céu aberto.
  - O tombado sai em 5 a 35% (`14-a-decoracao.md:151` e `:617`; por exemplo, `Guardados.java:105` e `Industria3I.java:249`).
- **A variante** (`BlocoMovelComVariante.VARIANTE`, de 0 a 15, `:29`): o desenho, também escolhido pela conta (`Mobilia.variantes()`,
  `Mobilia.java:422-436`; o `varianteDoMiudo` dos miúdos da 1F).
- **A lista de modelos do blockstate (o cliente sorteia pela posição):** é o terceiro jeito de variar, e já roda no jogo. O gerador
  escreve uma lista por chave (estado, rumo[, variante]) quando o móvel tem cores ou horas (`lab/gera_decoracao.py:1672-1690`):
  - o relógio de parede com as **4 horas** (`blockstates/relogio_de_parede.json`: a chave `estado=inteiro,facing=north` lista 4 modelos);
  - o botijão com as **3 cores**: "pela posição" (`14-a-decoracao.md:353` e `:369`).

  Nenhum blockstate do projeto usa a chave `weight` ainda.
- **O gasto do papel** (`lab/gera_texturas_decoracao.py`):
  - `papel` (`:283-297`): o amarelo vai até 1,0 em vez de 0,5, e entram 3 manchas de 1 a 2 px;
  - `folhas_soltas` (`:300-317`): 2 folhas em vez de 3, mais amarelas;
  - `resma` (`:320-332`): manchas leves;
  - `jornal` (`:642-656`): manchas;
  - `papelao` (`:546-556`): "o gasto só manchado: o risco cruzado parecia um sinal";
  - `livros` (`:470-490`): o único com uma mudança que se vê, os buracos e os deitados.

  Montei uma folha ampliada (8×) de 14 texturas, inteiro sobre gasto. Na pilha, no jornal, nas pastas e no papelão o gasto mal se
  distingue, e todos têm só a forma inteira, sem rasgo, sem farelo e sem marca d'água. **É por isso que o dono vê tudo inteiro.**

### 2.2 O inventário

**A conta.** Li os 548 blockstates dos três mods e segui cada um até os modelos e as texturas (com os pais). **69 blocos** usam
textura de papel, de papelão, de caixa ou de mostrador: 53 da decoração, 14 das Ruínas e 2 do Carros. A conta inclui alguns falsos
positivos: a chapa de raio-X, o isopor e o mostrador da roupa química. Na decoração, **cerca de 383
modelos** têm papel ou caixa. Para comparar, a decoração tem 2.818 modelos, 282 blockstates e 1.362 texturas.

**Faixa 1: o papel é a peça** (decoração, salvo indicação; "var." = as variantes da conta; os modelos já incluem gasto e tombado):

| bloco | var. | modelos | a textura de papel | desgaste que já existe | onde |
|---|---|---|---|---|---|
| `papelada` / `papelada_na_laje` | 1 / 1 | 2 / 2 | `papel` (recorte, camada de 0,25 px; `gera_decoracao.py:189-190`) | só o gasto leve | escritório, delegacia, lixo da calçada (8% dos montes, `14-a-decoracao.md:1249`) |
| `papeis_espalhados` | 1 | 4 | `folhas_soltas` | gasto leve | escritório (`Escritorio4D.java:148`) |
| `livros_caidos` | 1 | 4 | `resma` nas folhas, capas de tecido e plástico (`gera_decoracao.py:1299-1305`) | gasto leve | sala, escola, igreja |
| `estante_de_livros` | 1 | 3 | `livros` | o gasto com os buracos | escola, sala |
| `arquivo_revirado` | 1 | 3 | `resma` | gasto leve | sala saqueada |
| `jornal_no_chao` | 4 | 8 | `jornal`, `d3f_jornal_rolo_2` | **o amarelado e o enrugado** (1F) | calçada, ponto, sala |
| `jornal_enrolado` | 5 | 10 | `d3f_jornal_rolo` de 0 a 3 | **os rolos cada vez mais amarelos** (`decoracao3_fora.py:162-178`) | calçada, porta |
| `pilha_de_jornais` | 3 | 6 | `jornal`, `d3f_jornal_lado` | **a rasgada** (`:485-515`) | banca, calçada |
| `revistas` | 3 | 6 | `d3f_revista_*` | gasto leve | sala, banca, ponto |
| `expositor_de_revistas` | 6 | 12 | `d34_revistas(_poucas)` | o expositor revirado ou vazio, nunca o papel | revistaria do aeroporto |
| `folha_presa` | 6 | 12 | `d3i_folha`, `d3i_folha_amarela` | **a amarela** | grade, poste, parede |
| `quadro_de_investigacao` | 6 | 12 | `d3a_quadro_*`, `d3a_foto` | **rasgado, meio despencado** | delegacia, quartel |
| `porta_prontuarios`, `gaveta_no_chao`, `mesa_de_interrogatorio` | 4, 5, 4 | 8, 10, 8 | pastas (`d4s_pasta_*`, `d4d_gaveta_pastas`, `d3a_pasta`) | — | posto, escritório, delegacia |
| `mesa_de_escritorio`, `balcao`, `mesa_do_professor` | 11, 8, 1 | 22 (14 com papel), 16 (2), 2 | `papel`, `resma` | — | escritório, recepção, escola |
| `cedulas_espalhadas` (+ `carros:cedulas`) | 6 | 12 (+12) | `d33_nota_*`, `d33_maco`, `cedulas_*` | — | banco, carro-forte |
| `estante_de_partitura` | 3 | 9 (3) | `d33_partitura` | — | igreja |
| `relogio_de_ponto` | 12 | 24 | `d3i_cartao`, `d3i_cartoes_*` | o relógio sem vidro e arrancado, não o cartão | indústria |
| `lixo_acumulado` | 16 | 32 | `jornal` | — | rua (3I) |

**Faixa 2: o papel é um detalhe** (troca de textura, se tanto). `saco_de_lixo_rasgado`, `mesa_de_pingue_pongue`, `mochila` (o caderno
da mochila aberta, `decoracao3_4a.py:865`), `maca_de_exame` (o lençol de papel, que já tem o rasgado), `remedios_espalhados`,
`cabine_de_imigracao`, `balcao_do_portao`, `carrinho_de_curativo`, `bandeirinhas` (papel de seda, que já desbota), os sacos de
cimento (`material_de_obra`, `miudos_dos_silos`, `carrinho_de_mao`, que já têm o empedrado), `esteira_de_roletes`,
`embalagem_de_comida`, `armario_de_provas`.

**Papel das Ruínas que já segue o princípio** (nada a fazer):
- `cartaz_colado`: 108 modelos, com o rasgado, as camadas, o desbotado e o enrugado (`lab/gera_rua_3r.py:147-191`);
- `cartaz_no_poste`, com o anel rasgado;
- o `tapume`;
- `painel_de_anuncio` (150 modelos), com o desbotado, o sem cartaz e o rasgado em tiras;
- `mapa_do_metro` (107 modelos), com o desbotado e o faltando;
- `mapa_de_operacoes`, com o rasgado e o arrancado.

**As caixas:**

| material | blocos (o desenho de hoje) | o desgaste de hoje |
|---|---|---|
| papelão | `caixa_de_papelao`: 6 desenhos, mas "o desenho 0 mantém o resto do mundo"; os outros 5 só aparecem no aeroporto (`lista.md:735-738`; na calçada, `Comercio3D.java:628` põe a variante 0) · `caixa_na_laje` · `caixas_de_arquivo` (`decoracao3_4d.py:1548-1575`) · as caixas desenhadas dentro da `prateleira_porta_pallet`, do `ruinas:pallet` (22 modelos) e da `esteira_de_roletes` · a pizza da `embalagem_de_comida` · as caixinhas e os pacotes da gôndola, das prateleiras, dos `produtos_no_chao` e do `carrinho_de_compras` | a "amarrada rasgada" (só no aeroporto); a **parda mofada** e a **desabada** do arquivo; o `ruinas:fardo_de_reciclavel` já é queimado, desmanchado e tombado |
| madeira | `banca_de_caixotes`, `ruinas:banca_da_feira`, `ruinas:caixa_militar`, `ruinas:dentes_soltos` (`r4_caixa_de_madeira`), o cunhete (`armario_de_armas`, `ruinas:cunhetes_vazios`), `bau_de_pe_de_cama`, `bau_de_brinquedos` | o gasto (a textura `caixote_gasto`); o baú arrombado |
| plástico e isopor | `engradados` (modelo de 3 caixas, `gera_decoracao.py:233-235`, com o `plastico_vermelho`/`amarelo` **de uso geral**), a polionda do arquivo, `carros:caixa_de_isopor` | o isopor já é amarelado e encardido |

**O que não existe.** **Caderno, apostila e envelope não existem como peça.** O único caderno é o que aparece dentro da mochila aberta
(4A). O dono fala deles como se existissem (5.2).

### 2.3 Os três caminhos e a recomendação

| caminho | como | digitais | custo e risco |
|---|---|---|---|
| **A. a mistura pelo cliente (recomendado, PROPOSTA)** | O blockstate de cada peça de papel e de caixa passa a ter **lista com peso** por chave. O jogo sorteia pela posição, como as horas do relógio. | **Nenhuma muda**: a conta e os blocos postos são os mesmos, e as digitais da decoração hasheiam o `Movel` (x, y, z, móvel, rumo, estado; `InterioresTest.java:839-851`) | gerador e teste novo; zero no tempo de geração. Não muda a colisão (ver o risco no 5) |
| B. uma propriedade nova no bloco (`ENVELHECIDO` de 0 a 4) | o `Mobiliar` sorteia ao escrever, pelo hash da posição, ou pelo cômodo (o furo no teto molha) | as das receitas ficam, se o sorteio for só na escrita; o mundo muda | **5 vezes os estados** dos blocos de papel: um `BlocoMovelComVariante` vai de 320 a 1.600 chaves; com uns 30 blocos, cerca de 38 mil estados a mais para o jogo assar |
| C. só reforçar as texturas `_gasto` | troca de textura, nada mais | nenhuma | um desgaste só por peça, e todos os gastos iguais: cara de padrão |

**Como fica o caminho A:**

- **Amarelado e úmido são troca de textura.** São modelos-filho (`"parent"` + `"textures"`), o mesmo truque que o gerador já usa nas
  cores do saco (`gera_decoracao.py:1683-1688`).
  - **Amarelado pelo tempo:** o tom geral puxado para (200, 180, 122), as bordas mais escuras de fora para dentro e pontinhos marrons
    de 1 px (o "foxing").
  - **Marrom de umidade:** 1 a 3 marcas d'água com a beira escura (a linha da maré), mais carregadas embaixo ou num canto, e as
    rugas do enrugado da 3R.
  - As duas seguem [[a-mancha-grande-vira-pele-de-onca]]: ponto, linha e escorrido, saindo das bordas, de baixo e das dobras, nunca
    em manchas grandes iguais.
- **Rasgado e triturado nas camadas finas** (`papel`, `folhas_soltas`, `jornal`, `d3i_folha`, as notas) são **máscara de recorte**.
  Todas as peças da decoração já estão no recorte (`14-a-decoracao.md:65`; alfa 0 ou 255, `gera_texturas_decoracao.py:12`).
  - Dá para **reaproveitar** o código do cartaz: `linha_do_rasgo`, `colar(..., rasgo=)`, os farrapos e o `desbotar`
    (`gera_rua_3r.py:147-191`; `gera_rua.py:91`).
  - **Triturado** é a camada com tiras e farelos de 1 a 2 px, só do papel, claro ou amarelo, para não confundir com o
    `lixo_espalhado`.
- **Nas peças 3D**, rasgado e triturado pedem desenho:
  - o livro caído com as folhas arrancadas em volta;
  - a pilha com a folha de cima rasgada;
  - a pasta aberta com as folhas saindo;
  - a estante com a lombada desbotada e a prateleira de baixo mofada.

  A folha posta por cima fica a 0,3 px ([[duas-faces-no-mesmo-plano-piscam]]), e cada desenho se confere na prévia ampliada, porque a
  12 px o rasgado pode ler como outra coisa ([[o-icone-pequeno-engana]]).
- **"Uns ficam inteiros": o peso muda conforme o estado** (PROPOSTA de partida; o número medido no jogo vale sobre ela):
  - **lista do INTEIRO:** inteiro 55%, amarelado 30%, úmido 10%, rasgado 5%;
  - **lista do GASTO:** amarelado 25%, úmido 35%, rasgado 25%, triturado 15%, sem inteiro.

  Como o gasto já sobe no prédio destruído e a céu aberto, o úmido e o triturado se juntam onde a chuva entra, e o contexto sai de
  graça. No total, o inteiro fica entre ~10% e ~40% das peças, conforme o prédio.
- **Nada com cara de padrão.** Cada desgaste comum ganha 2 desenhos (o rasgo em cantos diferentes), e o rumo gira o resto.
- **Caderno, apostila e envelope sem bloco novo (PROPOSTA):** entram como modelos nas listas dos móveis que só existem no contexto
  certo, para não pôr caderno no hospital:
  - a `carteira` e a `mesa_do_professor` (o caderno aberto, a apostila grampeada);
  - a variante "papéis empilhados com as pastas" da `mesa_de_escritorio` e o balcão da recepção (os envelopes).

  Confirmar com o dono (5.2).

### 2.4 As caixas, pelo mesmo princípio

O desgaste segue o material:
- **papelão:** desbotado, úmido escurecido, rasgado e desmanchado;
- **madeira:** ripa quebrada ou faltando, apodrecida (escura e úmida), desbotada cinza;
- **plástico:** desbotado e rachado, com o canto faltando.

Duas regras do dono pesam aqui:
- **"uma peça aberta mostra o de dentro":** a caixa rasgada leva as faces de dentro, como a `d4d_caixa_aberta`. Um furo de recorte
  numa face da caixa mostraria o vazio atrás.
- **a colisão:** o modelo da lista não muda a caixa de colisão (`BlocoMovel`, pela `Mobilia.altura`; a caixa de papelão tem 11 px).
  A caixa **murcha ou desmanchada pela lista deixaria o jogador pisando no ar.** Por isso:
  - os desgastes do mesmo volume vão pela lista;
  - o que baixa a altura vai pela conta, como **variante com `alturaDaVariante`** (o mecanismo existe:
    `BlocoMovelComVariante.java:22-36`). Isso muda a digital e pede `RegraDa…`.

As caixas desenhadas dentro de outros modelos (pallet, porta-pallet, gôndola, pacotes) **só trocam a textura**. A troca é por modelo,
nunca global: o `plastico_vermelho` dos engradados serve a dezenas de blocos.

### 2.5 O impacto nas digitais e no medidor

- **Digitais:** nenhuma muda no caminho A. A prova é rodar as digitais de hoje e ver todas iguais, como no conserto das respostas
  (`conserto-das-respostas-feito.md`, 05/11/2026: "nenhuma digital mudou").
- **O medidor de repetição** (`VariedadeTest`) **não vê textura nem modelo** (`05-ferramentas-de-teste.md:808`).
- **O medidor da mistura (PROPOSTA), um teste puro novo na decoração:**
  - lê os blockstates e calcula o modelo que o cliente escolhe em cada posição, pela semente da posição e pelo sorteio com peso;
  - ⚑ antes, conferir a regra exata no código do jogo com `python lab/fonte_mc.py WeightedBakedModel` (e o `Block.getSeed`); escrevi
    de memória, e a regra do projeto pede a fonte;
  - confere a faixa de inteiros de cada chave;
  - confere que cada desgaste aparece ao menos uma vez na amostra ([[um-zero-na-medida-e-defeito]]);
  - confere que nenhum visual passa de 50% de uma família, e o mesmo nos cômodos da amostra do `InterioresTest`.
- **Os testes de pendurado leem o modelo pelo nome** (`PenduradosPresosTest.java:55-58`, `id + "_vN"`) e **não veriam os modelos que
  só estão na lista**. A folha presa, o quadro de investigação, o porta-prontuários, o expositor e o relógio precisam ser conferidos
  em todos os modelos da lista.
- **Testes que já cobrem sem mexer:** o `GiroDosModelosTest` lê a pasta inteira; a conferência do gerador recusa a UV fora do quadro.
- **O tamanho:** de +400 a +800 modelos-filho, de 80 a 150 desenhados (mais 20 a 35% dos modelos da decoração) e de 130 a 200
  texturas de 16 × 16. O jogo assa os modelos uma vez, ao abrir.

### 2.6 A regra de antes

- **Caminho A:** a conta não muda, então a prova do limite é "nenhuma digital mudou". **PROPOSTA:** o gerador ganha uma chave
  (`--sem-mistura`) que escreve os blockstates de antes, para a foto de antes e de depois e para isolar defeitos.
- **A caixa murcha pela conta (se o dono quiser):** `RegraDa…` com as digitais de antes, como nas frentes.

## 3. Os relógios

### 3.1 O que existe

| relógio | onde | modelo | variação de hoje |
|---|---|---|---|
| `relogio_de_parede` (decoração, `Mobilia.java:90`, de parede, `:222`) | o CIMA dos cômodos de escritório, diretoria, escola, recepção, agência, delegacia, cozinha, refeitório e sala, com 6 células ou mais, em 40% (`Interiores.java:1595`, `:2491`); o metrô, 0,6% (`InterioresDoMetro.java:51`); a entrada da indústria, 35%, sempre GASTO (`Industria4A.java:87`, `:722`); as bases (`InterioresDaBase.java:659`); o saguão e a espera do aeroporto | a caixa de 10 × 10 × 1 px na parede, a face é a textura das Ruínas `relogio_N`, o gancho (`gera_decoracao.py:1262-1266`) | as 4 horas pela lista (`:1679-1681`). **O gasto só troca a caixa e o gancho; a face continua a mesma** (`relogio_de_parede_gasto.json`) |
| `relogio_de_ponto` (3I, 12 variantes) | a entrada do distrito, 60% (`Industria3I.java:63`) | `decoracao3_3i.py:807-848` | **já tem** o sem vidro (a face funda e a moldura), o arrancado (os furos e o relógio caído na célula de baixo) e os cartões no chão |
| `relogio` das Ruínas (`Relogio.java:14-15`, a HORA de 0 a 3; `BlocosRuinas.java:252`) | a fachada da estação (`PrediosDaFerrovia.java:698-700`), a torre de 4 relógios (`Monumentos.java:23`, 10%) e o centro da rotatória (`Rotatoria.java:85`) | cubo com a face no norte e no sul | só a hora |

**A face de todos** é o `_relogio(hora)` (`lab/gera_texturas.py:2494-2531`). Ela já desenha "o vidro trincado: uma rachadura clara", mas
com 60% do fundo e 40% de claro, uma diagonal de 4 a 8 px. Na prévia ampliada mal aparece. Por isso o dono vê "todos perfeitos".

### 3.2 A proposta (PROPOSTA)

- **Faces novas por código no `_relogio`, por hora, compartilhadas pelos três relógios:**
  - `relogio_N_rachado`: 1 ou 2 trincas de 1 px, claras de verdade, ramificadas, cruzando o vidro e sem parecer ponteiro;
  - `relogio_N_quebrado`: a estrela de trincas saindo de um ponto e 1 a 3 cacos faltando, com o mostrador mais escuro por baixo;
  - opcional, `relogio_N_sem_ponteiro`.
- **Relógio de parede, a lista vira 4 horas × as faces**, mais duas variantes de forma no mesmo lugar:
  - o **torto**, girado 22,5° no prego, sem sair da parede;
  - o **sem vidro**, a face funda com a moldura, a receita do relógio de ponto.

  Pesos de partida:
  - **INTEIRO:** inteiro 50%, rachado 30%, torto 10%, quebrado 10%;
  - **GASTO:** inteiro 15%, rachado 35%, quebrado 30%, sem vidro 20%.
- **Relógio de ponto e relógio da estação:** a mesma face nas listas deles. É barato, e o dono só pediu o de parede.
- **O relógio caído no chão** com os furos na parede, como o arrancado do ponto, é decisão da conta: o relógio de parede passaria a
  ter variante. Muda a digital e pede `RegraDa…`. Fica opcional.

### 3.3 O impacto, as provas e o esforço

- **Digitais:** nenhuma muda; é só textura, modelo e lista.
- **Provas:**
  - o medidor da mistura cobre o relógio;
  - os testes de pendurado conferem o torto, que continua encostado em z 16;
  - fotos de perto: a vitrine e um cômodo de escritório com visão noturna ([[a-foto-de-dentro-pede-a-visao-noturna]]).
- **Esforço:** pequeno (4.4).

## 4. O plano técnico: as frentes, as provas e o esforço

| frente | o que entra | arquivos | provas | estimativa |
|---|---|---|---|---|
| **R1. O preso no poste e os relógios.** Serve de piloto da mistura pelo cliente. | as 4 formas do `pipa_presa`; o tênis do vão (PROPOSTA); as faces dos relógios; a lista do relógio de parede (que estreia o `weight`), a do de ponto e a da estação | `lab/r4_obras.py`, `lab/calcado.py`, `FiosRenderer.java`, `lab/gera_texturas.py`, `lab/gera_decoracao.py` (a escrita das listas) | `PresosDa4RTest`; o medidor da mistura em versão mínima (o relógio); as digitais iguais; fotos de perto | **25 a 40 M, 5 a 8 pontos** |
| **R2. O papel.** | a faixa 1 (24 blocos) nos 4 desgastes; a faixa 2 só com amarelado e úmido; o caderno, a apostila e o envelope, se o dono quiser; os testes de pendurado lendo as listas; a vitrine de amostras (**PROPOSTA:** `/dd decoracao vitrine papel`, uma grade N × N do mesmo estado, onde o cliente mostra a mistura) | `lab/gera_texturas_decoracao.py`, `lab/gera_decoracao.py`, `lab/decoracao3_*.py`, os testes da decoração, o `devilsden_dev` | o medidor da mistura completo; os pendurados; o giro; a prévia ampliada; fotos no escritório, na escola, na banca e na calçada | **55 a 80 M, 11 a 16 pontos** |
| **R3. As caixas.** | papelão, madeira e plástico com o mesmo volume pela lista; o de dentro na rasgada; troca de textura nas caixas desenhadas; a murcha e a desmanchada pela conta, se o dono quiser | os mesmos, mais `lab/r4_*.py` (pallet, feira, caixa militar) | as mesmas; a colisão conferida na murcha | **35 a 60 M, 7 a 12 pontos** (mais ~10 M se a murcha for pela conta) |

- **A ordem:** R1, depois R2, depois R3, porque as três escrevem a lista no mesmo `lab/gera_decoracao.py`. R2 e R3 podem ser o mesmo
  agente em sequência.
- **O mínimo que atende o pedido:** R1 e mais R2 com as caixas de papelão da faixa 1. São 2 frentes, de 85 a 120 M e 17 a 24 pontos.
- **O completo:** de 115 a 180 M e 23 a 36 pontos.
- **Sem custo no build:** nenhuma das três mexe no tempo de geração nem na memória do build. O teste novo é puro e só lê JSON.
- **Fotos:** o que é só do cliente aparece até num save antigo (o modelo é escolhido ao desenhar); o roteiro abre mundo novo, por
  costume ([[foto-de-mudanca-so-em-mundo-novo]]).

## 5. Riscos, conflitos e pontos ambíguos

### 5.1 Riscos

1. **A escolha do cliente é invisível para a conta.** Sem o medidor da mistura, nenhum teste garante a mistura.
   - O medidor replica a regra do jogo puro, a confirmar no `fonte_mc.py`.
   - Na fase de "gráficos e shaders" (item 6 do pedido), um renderizador como o Sodium pode sortear diferente em cada posição. A
     proporção se mantém; a peça exata em cada lugar, não.
2. **A colisão** (2.4): nada que baixe a peça pode ir pela lista.
3. **Os testes de pendurado leem por nome** (2.5): estendê-los, senão um rasgado solto passa.
4. **Conflito de arquivo:** `lab/gera_decoracao.py` escreve todos os blockstates. Não rodar R1, R2 e R3 em paralelo.
5. **O mesmo defeito do tênis em outras peças.** Ele vem de supor o apoio na divisa do bloco. Auditei a 3I e a 3O, e estão certas.
   Vale um pente fino nos outros "presos" das Ruínas.
6. **Texturas de uso geral:** a troca vale por modelo, nunca pela textura global (o `plastico_*`, o `papel_gasto` das mesas).

### 5.2 Pontos para o dono confirmar

7. **A cor dos cadarços** (1.5).
8. **Consertar também a pipa, a armação e a sacola**, que flutuam do mesmo jeito (a regra "nada flutuando" diz que sim).
9. **Refazer o tênis do vão**, pela coerência.
10. **Caderno, apostila e envelope não existem.** Criar como desenhos dos móveis de contexto (2.3) ou deixar de fora?
11. **Os pesos da mistura** (2.3 e 3.2) são proposta. O número medido no jogo decide.
12. **A caixa murcha ou desmanchada pela conta**, que muda a digital?
13. **"Qualquer tipo de caixa"**: entram a caixa de comando, o quadro elétrico e o baú de metal? A minha leitura é que não: são
    armários, e já têm o aberto e a ferrugem.
14. **O relógio caído no chão** (pela conta) e **os da estação, da torre e da rotatória**, que o dono não citou.

### 5.3 Coerência

15. A memória `frente-4r-feita.md` (13/11/2026: "nada flutuando") contra a geometria e a foto do dono (14/11/2026): registrar a
    correção.
16. O comentário do `FiosRenderer.java:199` ("4 × 2 px") contra o código (4 × 4).
