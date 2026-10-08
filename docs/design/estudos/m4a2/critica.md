1. **Crítico: a parte a quebra o build e cria conflito nas partes paralelas.** O plano só reescreve o `osDeAntesFicamNoLugarEOsNovosVemDepois`, mas outros testes também varrem todos os tipos:
   - `CarrosTest.oCarroOcupaOsBlocosDeleComACabineMaisAlta` (CarrosTest.java:51-71) exige colunas ≥ 0,8 × comprimento × largura e o teto igual a `alturaDaBase`. Na `aviao_jm_asa_ext` (enflechada e afilada), a planta cobre ~53% do retângulo e o teste reprova. Sem perfil, o `alturaDaBase` dá NPE.
   - `asMedidasBatemComOsModelosDoBlockbench` (:391-432) exige os grupos porta_esquerda, porta_direita, porta_malas, rodas e aros, e compara a altura com o `alturaMaxima()` (perfil).
   - `asFormasDosAmassadosBatemComOModelo` (:436) confere o recuo da ponta de cada forma contra o `Amassado.recuo` dos carros; a "ruptura" não bate.
   - `TrensTest.osAmassadosDeTremSaoOsDoEstudo` (:248) varre `novos()`, que inclui AVIAO e as 8 PECA. Ele proíbe toda forma na TRASEIRA, toda FRENTE fora da locomotiva e TETO acima de LEVE.
   - No jogo, `ModeloDoCarro` (:95-100) chama `getChild("porta_esquerda"/"rodas"/"aros"…)`, que falha se o grupo não existe, e o `CarroRenderer` (:75-83) mexe nesses grupos sem conferir.
   - `altura`, `alturaMaxima`, `alturaDaBase`, `secao`, `caixas` e `tombaEm` (TipoDeCarro.java:419-531) leem o `perfil`.
   - **Correção:** a parte a restringe esses 4 testes aos tipos de antes pela categoria e cria os equivalentes do AVIAO e das PECA novas. O gerador escreve os 5 grupos vazios (ou o MdC passa a aceitar a falta deles). O AVIAO ganha um perfil-envelope, ou os 6 métodos ganham a guarda. Sem isso, b, c, d e e2 vão remendar os mesmos testes em paralelo.

2. **Crítico: o chão dos destroços está errado.** O `Trens.Chao` (Trens.java:338) é o chão da ferrovia: longe do trilho, devolve `cru + 1` (:363), o chão do gerador, e não o H do aeroporto. O estudo estimou um desvio de 5,5 blocos em média (doc 12:426). Peça apoiada por ele flutua ou se enterra metros, e o teste "nada flutua" passa porque compara a conta com ela mesma.
   - **Correção:** criar um chão do aeroporto, com `em(x,z)`:
     - H dentro da cerca e o miolo da cratera pela fórmula da planta;
     - o sulco do Acidente;
     - o `alvo` da mistura e o corredor aplainado fora da cerca.
   - Medir no mundo o vão debaixo de cada apoio no `/dd aviao contar`.

3. **Alto: o orçamento de textura (P1) está subestimado.** Os tetos vêm das estimativas do estudo A "sem amassados" e não contam as variantes da pintura 2, que são PNG inteiros.
   - A conta com a sobra medida nos tipos novos (2,6× a 3,3× sobre a área de fora; o vagão do metrô usa 512×320 × 8 PNG = 5,24 MB):
     - **jato_medio:** área única ~600 m², a 16 px/m. As camadas (8 nas seções com vidro, 6 nas outras) dão ~13 MB, e as 19 variantes de pintura 2 (3+3+3+3+6+1) mais ~4 MB: **~17 MB, contra o teto de 12**.
     - **jato_largo:** 3 painéis de asa por lado, que não se repetem, e Ø 5,6: **~34 MB, contra 16**.
     - turbo-hélice ~11 contra 7; jato_regional ~13 contra 9.
   - O núcleo fica perto de 85-95 MB, não 56, e o total perto de 205-215 MB, não 174-178. Isso ainda sem as formas dos amassados por zona; hoje são 118,4 MB medidos em 209 PNG.
   - **Correção:** perguntar P1 só depois de medir a fatia (M4A2a), mostrando a medida e a extrapolação. Pôr na lista de cortes:
     - a textura em meia escala nos tipos grandes (o modelo a meia escala desenhado ×2 gasta 4× menos; o estudo B propôs, o plano largou);
     - menos variantes na deriva e nos tonéis;
     - contar os amassados no orçamento.

4. **Alto: duas seções dividem as células nas juntas.** Seções que se encostam num plano dentro de uma coluna ganham, as duas, a mesma célula, pela regra dos 3 em 16 raios (Pegada.java:55). Toda junta vira um anel de células comuns.
   - O `acharMestre` (ParteDoCarro.java:78-99) devolve o primeiro bloco com ficha, na ordem do mapa do chunk, que contém a célula: a seção que some não é determinística.
   - O `desmontar` (:115-124) apaga as células comuns e deixa furo na vizinha. A P5 ("quebrar só aquela seção") não se sustenta, e o teste "caixas sem cruzar" não pega.
   - **Correção:** o Avioes dá a cada célula um dono só (o de mais raios) e o `ocupa` usa essa divisão. Testes: "nenhuma célula em duas seções do mesmo avião" e "quebrar uma célula tira exatamente uma seção".

5. **Alto: peças finas ficam sem colisão e sem o bloco do meio.**
   - A Pegada começa em `floor(baixo + 0,5)` (Pegada.java:60). Uma asa de 0,3 m, inclinada pelo diedro, perde a célula em ~20% das colunas: aparecem listras da asa que se atravessam.
   - Deriva, profundor, flap e pá com menos de 0,25 m podem ficar com 0 raios na coluna. O estudo C (F10) pediu o perfil engrossado e o plano perdeu.
   - O `temMeio` só é testado nas poses listadas, e os destroços do D3 têm pose livre.
   - Duas seções com a coluna do meio igual podem ficar sem célula livre para o bloco do meio (Estacionar.java:132-148), e a seção fica invisível.
   - **Correção:** espessura mínima só nas caixas de colisão (≥ 0,55 m). Testes:
     - toda coluna debaixo da planta da asa tem célula;
     - `temMeio` em toda pose gerada no D0 a D3;
     - cada seção de cada avião montado recebe o bloco do meio.

6. **Alto: o plano ignora as dunas.** A duna e o monte (PlantaDoAeroporto.java:649-662; ChaoDoAeroporto.java:104-109) cobrem faixas de 64 ao longo de u em toda a cerca: 50% no deserto, 20% fora. O monte fica em H+1 e depende do bioma, que a conta não sabe.
   - A pista, os acidentes de 120 a 300 ao longo dela e os D3 caem em cima disso. A PARTE não entra na areia (o `livre`, Estacionar.java:173), então o modelo atravessa a duna ou flutua.
   - **Correção:** apoio e peça só onde o `firmeEmH` (PA:1355) aceita nas duas hipóteses de bioma, ou "meio enterrado" usando o chão mais alto das duas, com teste.

7. **Alto: a "queda antes da pista" sai dos 60 m do próprio plano.** O estudo C põe o toque "a 60 até a aproximação além da cabeceira", ou seja, até 150 m (regional) e 300 m (internacional) além da ponta. A cerca fica a 64 e 96 m da ponta (meiaU, Aeroportos.java:208 e 212).
   - O toque iria até 86 m e 204 m além da cerca. Lá o sítio só garante rodovia ≥ 112, trilho ≥ 80 + meia largura e ruína ≥ 93. Isso contradiz a 6.3 e o teste da e1 ("no máximo 60").
   - **Correção:** pôr o toque entre a ponta da pista + (parada + terra) e a cerca + 60, ou passar esse tipo para a parte f, com as folgas do H1.

8. **Médio: falta dono para o chão queimado, e as partes "paralelas" dependem uma da outra.**
   - O fogo do nível 3 (posição 5%, fora da pista 40%, D2 e D3 na pista, o esmagado) é decidido no mod Carros. A planta só sabe do fogo do Acidente.
   - Se o Carros pinta o chão no gancho DEPOIS, a e2 depende do `chao_queimado`, que é da e1.
   - As cenas de Acidente e de AVIACAO_GERAL não existem na e2 até a e1 entrar, porque o stub devolve vazio.
   - **Correção:** e1 antes da e2, ou dados sintéticos na e2. Escrever que o Carros queima o chão das cenas dele e que o tonel da asa vai no centro do fogo do Acidente.

9. **Médio: os 256 m de desenho são ilusórios.** O padrão do 1.20.1 é 12 chunks, 192 m (8 com pouca memória; Options:1032). O bloco com ficha só existe no cliente com o chunk carregado. Um avião de 60 m ocupa 4 a 5 chunks e aparece seção por seção na borda: "aparece inteiro de uma vez" é falso.
   - **Correção:** a distância real é min(256, 16 × chunks de alcance). Foto a 180-190 m com alcance 12. O plano B ("a chefe desenha tudo") também resolve isso.

10. **Médio: o pedido pede "literal destruição deles", e o intermunicipal não tem.** O teco-teco e o bimotor têm uma seção só, as 8 PECA não têm asa pequena, hélice nem motor a pistão, e o porte do Acidente não inclui o teco-teco. O solver dos 3 apoios (−8° a +15°, ±12°) não cobre o capotado (180°) nem o pilonado (nariz no chão e cauda para o alto, perto de −45° a −90°), que o plano lista para a aviação geral.
    - **Correção:** teco-teco em 2 ou 3 seções, ou PECA de asa, hélice e motor; o teco-teco em ~15% dos acidentes do regional; os apoios do avião virado no solver.

11. **Médio: o espelho por rolagem de +180° troca o cima e o baixo da asa.** A conta (x,y)→(−x,−y) põe a arte de baixo da asa esquerda (a barriga escurecida, as carenagens) em cima da direita. Vistas do terraço do terminal, as duas asas ficam diferentes.
    - **Correção:** a mesma arte nas faces de cima e de baixo dos painéis; o que é assimétrico vai nos grupos _cima e _baixo. Foto de cima.

12. **Médio: o tonel repetido viola "nada com cara de padrão".** É um tipo só, com a mesma ferrugem e os mesmos amassados a cada 5,9 m, de 1 a 5 vezes por avião. O grau g±1 só muda em 30%.
    - **Correção:** 2 variantes de tonel, A e B (o estudo B propôs), mais o giro de 180° sorteado no tonel simétrico. Teste: tonéis vizinhos iguais (mesma arte, mesma orientação, mesmo grau) abaixo de um limite.

13. **Médio: piscar de longe.** A cinta de emenda a 0,3 px foi validada até 128 m. O plano perto é 0,05 (GameRenderer:91) e a profundidade fica a cargo do driver (RenderTarget:109; 24 bits é o comum). A resolução é ~z²/(0,05 × 2^24): 0,02 m (0,31 px) a 128 m e 0,08 m (1,25 px) a 256 m. Acima de ~130 m, a pele vizinha pisca através da cinta.
    - **Correção:** cinta ≥ 2 px, ou escondida a mais de 48 m como os grupos `perto_*`. Foto a 150 e a 250 m.

14. **Médio: testes que não pegam a falha real, ou reprovam por construção.**
    - "Acidentes a 30 e 40% (±3)" com 200 aeroportos por classe: o desvio padrão é de 3,2 a 3,5 pontos. A fileira de crateras de hoje mediu 66% contra 70% (doc 12:386), então ±3 reprova ao mudar qualquer sorteio. Usar ±3σ ou mais amostras.
    - "Nenhuma cena acima de 35%": a posição D0 no internacional é 4,06 × 0,70 / 6,8 ≈ 42% dos aviões. Definir o que é uma cena.
    - "Cauda de pé ~60% dos D3" pede pelo menos ~300 D3 na amostra.

15. **Médio-baixo: o t_docs reprova a parte a.** A parte a cria `docs/arquitetura/13-os-avioes.md`, mas "só a integração mexe no 00-mapa". O `lab/t_docs.py` (:167-176) exige que a porta aponte para todo documento da pasta.
    - **Correção:** a parte a põe a linha do 13 no 00-mapa.

16. **Baixo-médio: as contagens são de outras chances.** Os 5,7, 6,8 e ~180 vêm do estudo C, mas o plano mudou as entradas:
    - a lotação de 20-85% e 30-95% (o estudo: 15-85% e 25-95%);
    - o jato_largo em 45%, com a ponta longa de 60,3 m em 45% deles, que bloqueia as posições vizinhas;
    - a aviação geral sem o "dentro".
    - Pela tabela de seções do próprio plano, são ~60 blocos-mestre por regional e ~120 por internacional, não "80 a 100".
    - **Correção:** rodar de novo o `contagem.py` e revisar a meta de chamadas de desenho.

17. **Baixo-médio: a guarda em todos os veículos.** O próprio javadoc dela avisa (GuardaDoQuadro.java:22): com um mod de sombras (Iris), todos os 31 tipos sumiriam.
    - **Correção:** passo próprio, com medida e o risco registrado no catálogo do modpack.

18. **Baixo-médio: detalhes "sempre" em todos os aviões.** A asa sempre cinza, o cinza escurecido na barriga, a fuligem atrás dos motores e a cinta em toda junta contrariam [[nada-com-cara-de-padrao]].
    - **Correção:** cada um vira uma chance por avião.

19. **Baixo-médio: a P3 e o "pelo ambiente".** O pedido diz "partes espalhadas pelo ambiente". Se o dono disser sim, a parte f mexe no `Estrada.place` e no chão, junto com a e1.
    - **Correção:** fazer a P3 antes de começar a e1, não depois da integração.

20. **Baixo: o jato_largo com "ponta curta ou longa".** Passar de 47,6 m para 60,3 m de envergadura exige outro painel externo, com textura própria. A asa de 47,6 m numa fuselagem de 68 m e Ø 5,6 fica fora de proporção.

21. **Baixo: três ajustes de regra.**
    - O Avioes precisa do ponto de parada do nariz, que hoje é o `NoAeroporto.nariz`. Reusar quebra "o Avioes nunca lê o NoAeroporto": mover o cálculo para a planta.
    - "Nada em lote" contradiz o lugar HANGAR, que fica dentro do lote do hangar.
    - O `tamanho` do Lugar fica sem uso: dizer que vale só como dica.

22. **Baixo: números, referências e nomes.**
    - O cache do NoAeroporto não é LRU: limpa tudo ao passar de 256 (NoAeroporto.java:180).
    - Os 118,5 MB do doc não são divergência: são 115,8 + 2,65 arredondados. A medida dá 118,399 MB.
    - O estado de 0,2 a 0,7 está em PA:132-133, não PA:298.
    - "sharklet" é nome comercial em inglês ([[ids-em-portugues]]); usar `ponta_curva_*`.
    - "teto-teco" é erro de digitação.
    - Os 4 esquemas de cargueiro não têm modelo no núcleo.
    - O L4 (branco, cauda e nacele laranja) lembra de cara uma companhia real: passar o próprio critério nas 30 pinturas.