---
title: O ambiente de desenvolvimento — o que está instalado, onde, e para quê
atualizado: 16/10/2026
cobre: os Javas, Gradle, o MCP mcmodding e seus bancos, Minecraft, CurseForge, Git, o cofre do Obsidian e as ferramentas do lab/
---

# O ambiente

## O que é

Tudo o que precisa existir na máquina para escrever, compilar e testar um mod Fabric 1.20.1, e
para o agente consultar a documentação de modding. Conferido em 03/10/2026, no notebook do dono
(Ryzen 7 7735HS, 22,7 GB de RAM, Windows 11).

## Como funciona

### Os Javas (são quatro, cada um com um papel)

| Java | onde | papel | origem |
|---|---|---|---|
| **Temurin 25.0.4.1 LTS** | `C:\Users\pedro\.jdks\temurin-25` | **roda o Gradle e o Loom** | ZIP oficial da Adoptium, SHA-256 conferido, 03/10/2026 |
| **Temurin 17.0.20.1** | `C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot` | **compila o mod e roda o jogo de teste** (toolchain) | winget, 03/10/2026 |
| Oracle 27 | `C:\Program Files\Java\jdk-27` | nenhum no projeto | já existia |
| Oracle JRE 8 | `C:\Program Files\Java\jre1.8.0_503` | nenhum | já existia |

- O instalador do 17 pôs o 17 no `JAVA_HOME` e no começo do PATH da máquina. O `java` de um
  terminal novo é o 17.
- O 25 **não** está no `JAVA_HOME` nem no PATH, de propósito: cada mod aponta para ele no
  próprio `gradle.properties`. A pasta não tem número de versão, para que atualizar o JDK não
  quebre os mods.
- Por que dois Javas: [[../aprendizados/gradle-no-25-mod-no-17]]. A decisão: [[java-do-build]].

### Gradle

Não há Gradle instalado. Cada mod traz o seu (o wrapper `gradlew.bat`), e a versão vem do
`distributionUrl` do `gradle-wrapper.properties`: hoje **9.7.1**. Na primeira execução o wrapper
baixa o Gradle, e o Loom baixa o Minecraft 1.20.1, os mappings e os assets do jogo. Tudo isso vai
para `C:\Users\pedro\.gradle`, **fora do OneDrive**.

### O MCP mcmodding

| peça | onde | estado em 03/10/2026 |
|---|---|---|
| pacote npm | `%APPDATA%\npm\node_modules\mcmodding-mcp` | 0.5.0, instalado pelo dono às 10:06 |
| registro no Claude Code | escopo local deste projeto, em `~/.claude.json` | comando: claude mcp add mcmodding -- cmd /c mcmodding-mcp |
| banco de documentação | `%APPDATA%\mcmodding-mcp\mcmodding-docs.db` | 730 MB, manifesto de 27/09/2026; Fabric e NeoForge até o 26.3 |
| banco de mappings Parchment | `%APPDATA%\mcmodding-mcp\parchment-mappings.db` | 270 MB, nomes Mojmap de 1.16.5 a 1.21.11 (inclui 1.20.1); instalado pelo agente com o SHA-256 conferido |
| banco Mod Examples | — | **não existe**: não está publicado em nenhum dos 13 releases do repositório |

- 10 ferramentas ativas. As de documentação são `search_fabric_docs`, `get_example`,
  explain_fabric_concept e `get_minecraft_version`; as de mappings são `search_mappings`,
  `get_class_details`, lookup_obfuscated, get_method_signature, list_mapping_versions e
  browse_package.
- O banco de documentação confere atualização sozinho toda vez que o servidor sobe.
- O Parchment se reinstala com `node lab/mcp_instala_mappings.mjs`. O caminho oficial,
  `npx mcmodding-mcp manage`, é interativo e precisa de um humano no terminal.
- Como usar sem cair nas armadilhas: [[../aprendizados/mcp-devolve-a-versao-mais-nova]] e
  [[../aprendizados/yarn-nao-e-mojmap]].

### Minecraft e CurseForge (do dono, para jogar)

| o quê | onde |
|---|---|
| Minecraft Launcher | `C:\XboxGames\Minecraft Launcher`; dados em `%APPDATA%\.minecraft` (versões 26.3 e 26.4-snapshot-1) |
| CurseForge | app em `%LOCALAPPDATA%\Programs\CurseForge Windows`; instâncias em `C:\Users\pedro\curseforge\minecraft\Instances` |

O ambiente de desenvolvimento **não usa** nenhum dos dois: o jogo de teste roda pela cópia que o
Loom baixou no cache do Gradle.

### Outras ferramentas da máquina

Node.js v24.21.0 (com npm 12.0.2), Git 2.54.0, Python 3.14.6, winget e Obsidian. O ffmpeg 9.0.1
(o pacote Gyan.FFmpeg do winget, que já estava instalado) converte os sons para OGG.

### O projeto, o Git e o cofre

- Pasta do projeto: `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den`. Fica
  no OneDrive por decisão do dono ([[projeto-fica-no-onedrive]]).
- **O que o build dos mods gera fica fora do OneDrive**, em `C:\Users\pedro\.devilsden-build\`:
  - `mods\<mod>\libs`: os jars;
  - `gradle-projeto`: o cache;
  - `run`: o jogo de teste, com mundos, fotos e mapas.
  Por quê: [[../aprendizados/gerado-fora-do-onedrive]]. Detalhes: [[04-os-mods-do-pack]].
- Git local na raiz do projeto, sem remoto. O `.gitignore` tira `build/`, `.gradle/` e `run/`.
- Cofre do Obsidian: `C:\Users\pedro\Obsidian\DevilsDen`, só com junções para as pastas reais e
  o `000-INICIO.md`. Edita-se sempre pelo caminho real.
- Memória: `C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory`
  (fora do OneDrive). Espelho somente leitura em
  `C:\Users\pedro\OneDrive\Documentos\Claude Code\_backup_memoria_devils_den`.

### As ferramentas do lab/

| arquivo | faz | quando rodar |
|---|---|---|
| `lab/t_docs.py` | reprova link quebrado, documento órfão, porta incompleta, memória fora do índice e código citado que sumiu | antes de dar qualquer trabalho por terminado |
| `lab/t_docs_prova.py` | planta um defeito de cada tipo numa cópia e confirma que o t_docs reprova cada um | quando o t_docs mudar |
| `lab/backup_memoria.py` | espelha a memória para o OneDrive, só de ida | depois de mexer na memória |
| `lab/mcp_instala_mappings.mjs` | reinstala o banco Parchment do MCP sem o menu interativo | quando sair um release novo do MCP |
| `lab/fonte_mc.py` | mostra ou procura no código do Minecraft 1.20.1 e da Fabric API, com nomes Mojmap | antes de usar qualquer classe ou método ([[03-fontes-para-1-20-1]]) |
| `mods/dev/roteiros/*.txt` | roteiros prontos para o jogo de teste automático | a cada marco, para ver e medir o mundo ([[05-ferramentas-de-teste]]) |
| `lab/gera_terra.py` | escreve todo o JSON de mundo do mod Terra (preset, terreno, relevo, biomas, árvores); `--calibrar` acha os limites dos biomas | ao mexer no mundo ([[06-o-chao-do-mundo]]) |
| `lab/gera_texturas.py` | gera as texturas 16x16 por código (também as animadas e as camadas dos baldes); `--previa` salva uma prévia ampliada | ao criar ou mudar textura |
| `lab/gera_mobiliario.py` | gera os JSON do mobiliário das ruas (o ajuste do M4a): os blockstates, os modelos e o loot da faixa de pedestre, do semáforo, dos postes torto e caído, das placas, do abrigo de ônibus e do bicicletário; desde 07/10/2026, as juntas do poste (o bloco peca_do_poste: o cotovelo, a ponta, a abraçadeira, a partida, o toco, o pé do caído, a cruz) e a luminária presa (no teto, no braço, no poste; e, desde as juntas em toda parte, caída no chão: a ponta do mastro caído do aeroporto); no fim, confere que cada estado casa com uma chave só, que todo modelo existe e que nenhuma UV sai de 0 a 16 | ao mexer nesses blocos ([[08-cidades-e-estradas]]); as texturas deles saem do `lab/gera_texturas.py` |
| `lab/gera_aeroporto.py` | gera os JSON dos blocos do aeroporto (M4A1d): os blockstates, os modelos e o loot da placa de concreto (com a junta), das pinturas branca e amarela, da faixa amarela da taxiway, do concreto queimado, da luz de pista e da biruta (a carreta e a escada de 1 bloco saíram no ajuste do M4A1, 07/10/2026: são veículos do `lab/gera_carros.py`); no fim, confere os estados, os modelos, as coordenadas, as faces e as texturas | ao mexer nesses blocos ([[12-os-aeroportos]]); as texturas saem do `lab/gera_texturas.py` ("o aeroporto") |
| `lab/gera_ferrovia.py` | gera os JSON da ferrovia (M4A1a): os blockstates, os modelos e o loot do lastro e do cascalho em camadas, do painel da passagem de nível e da laje dele e da treliça, e os modelos de item do trilho, do para-choque e do trilho solto (que apontam para os modelos feitos em código); no fim, confere os estados, os modelos e as texturas | ao mexer nesses blocos ([[10-a-ferrovia]]); as texturas saem do `lab/gera_texturas.py` |
| `lab/gera_cancela.py` | gera os JSON da sinalização da passagem de nível (o M4A1a): o pé da cancela, o sinal das duas luzes, a cruz da ferrovia (os dois com 16 giros) e as peças que só o desenho da cancela usa (a caixa, o contrapeso, os gomos da lança); no fim, confere os estados, os modelos, os ângulos e, para cada giro, que a frente olha para o rumo certo | ao mexer nesses blocos ([[10-a-ferrovia]]); as texturas saem do `lab/gera_texturas.py`, a placa de aviso do `lab/gera_mobiliario.py` |
| `lab/gera_metro.py` | gera os JSON dos blocos do metrô (M4A1c): os blockstates, os modelos, os itens e o loot do azulejo, da aduela, da borda da plataforma, da luminária de teto e da placa do metrô (a laje de concreto é a do `lab/gera_galpoes.py`); no fim, confere os estados, os modelos, os ângulos, as texturas e os itens | ao mexer nesses blocos ([[11-o-metro]]); as texturas saem do `lab/gera_texturas.py` ("o metro") |
| `lab/gera_galpoes.py` | gera os JSON do terminal de carga e da estação (M4A1b): os blockstates, os modelos, os itens e o loot da laje de concreto, do contêiner (6 cores, o lado e a ponta da porta fechada ou aberta, 4 facings), do letreiro da estação, do relógio parado (4 horas) e, desde o ajuste do M4A1 (07/10/2026), do pallet (11 formas, com e sem a laje do cais, 4 facings); acrescenta os nomes (pt_br e en_us) e as tags da picareta e do machado (o pallet); no fim, confere os estados, os modelos, os elementos (as coordenadas, os ângulos, as UV) e as texturas | ao mexer nesses blocos ([[10-a-ferrovia]]); as texturas saem do `lab/gera_texturas.py` ("o terminal de carga e a estacao") |
| `lab/gera_loot.py` | gera as tabelas de loot dos baús e barris das ruínas, uma por categoria de prédio (M3d); `--lista` mostra a chance de cada item | ao mexer no loot ([[08-cidades-e-estradas]]) |
| `lab/gera_carros.py` | gera os veículos abandonados (M4a): o modelo de cada tipo no formato do Blockbench (`.bbmodel`), com as formas dos amassados, e as texturas (a pintura, a pintura 2, os detalhes de cada vidro e os 3 graus de ferrugem); os veículos do ajuste, os trens e as máquinas do M4A1b e o vagão do metrô do M4A1c e os veículos de serviço do ajuste do M4A1 (a escada de embarque, o trator e a carreta de bagagem, a paleteira) vêm de `lab/veiculos/<tipo>.py` (o `modelo()` e o `META`; as peças comuns dos trens, em `lab/veiculos/_trem.py`; as rodas com os aros dos de serviço, em `lab/veiculos/_servico.py`); desde o M4A2a (08/10/2026), as seções dos aviões (`lab/veiculos/aviao_jm_<papel>.py`, com o gerador da família em `lab/veiculos/_aviao.py`: o casco de placas giradas, a arte por posição, as variantes da pintura 2 em `<tipo>_pintura2_<k>.png`, a meia escala das peças planas, as faces "nada" com a textura nula); `--previa` salva as texturas lado a lado; `python lab/gera_carros.py TIPO` gera só os pedidos (as 10 seções do jato_medio levam 27 s; os aviões também escrevem o `<tipo>_ferrugem_4.png`, o destroço em meia resolução, e o desgaste deles é o da seção "o desgaste" do `_aviao.py`) | ao mexer nos veículos ([[09-os-carros]]; os aviões, [[13-os-avioes]]) |
| `lab/amassados.py` | as formas dos amassados de cada zona (a frente, a traseira, o teto e os lados), o empacotador das caixas de UV e a pintura que recorta a peça inteira; usado pelo `gera_carros.py`; desde o M4A2a, a tabela `FORMAS_AVIAO` (as formas de cada zona pelo papel da seção de avião) | ao mexer nos amassados ([[09-os-carros]]); o `Amassado.java` anda junto (nos aviões, o `AmassadoDoAviao.java`: o AvioesBaseTest lê as duas) |
| `lab/tipos_java.py` | imprime as fichas do `TipoDeCarro.java` tiradas do modelo gerado (o perfil com os acessórios, os do teto, o teto afundado, as formas de cada zona; nos trens, a categoria, o `trilho(passo, truque, raio)` e a porta que corre; o acessório com formas amassadas, as folhas das portas do vagão do metrô, conta pelo nome de antes do "__"); nas seções de avião (M4A2a), as caixas explícitas (inteiras para fora, 9 px ou mais em cada eixo, sem passar das pontas da fuselagem), o raio e a escala; `--familia jato_medio` escreve a `FamiliaJatoMedio.java` (as seções, os apoios, a porta, o meio e a planta, de `lab/veiculos/_aviao.py`) | depois de mexer nas medidas de um veículo; o `CarrosTest` confere (nos aviões, o `AvioesBaseTest`) |
| `lab/previa_blocos.py` | desenha uma cena de blocos com modelo do mod Ruínas sem abrir o jogo (desde 07/10/2026), pelos blockstates e modelos de verdade, como o jogo monta (o giro dos elementos, o x e o y do blockstate, a UV): `rua`, `semaforo`, `quebrados`, `abrigo`, `lotes` e `antes` (o defeito de antes das juntas do poste) e, desde as juntas em toda parte, `aeroporto` (as coroas dos mastros, os tocos, os caídos, a cerca) e `outros` (o totem do metrô caído e o mastro da passagem sem o topo), ou `--modelo NOME`; `--vista` (3/4, 3/4_tras, frente, lado ou cima), `--escala N`, `--desenho N` (o N-ésimo modelo da lista do blockstate) e `--saida` (o padrão é a pasta TEMP) | ao fazer ou mexer num modelo de bloco ([[08-cidades-e-estradas]]); a palavra final é a foto no jogo |
| `lab/previa_carros.py` | desenha um veículo sem abrir o jogo, de cinco lados (os dois lados, a frente, a traseira e de cima), como o jogo monta o modelo: `--cor`, `--cor2`, `--vidro`, `--ferrugem`, `--rodas`, `--aberta`, `--extras`, `--amassado frente=2`; a folha dos trens (`--folha trem`: o lado, o 3/4 e de cima, com `--trilho` na via de 3 blocos e `--hatch` para a escala) e as peças que se mexem (`--truques`, `--soltos`, `--corrida`, `--garfo`, `--lanca`); desde o M4A2a, `--montado jato_medio` desenha o avião montado como o jogo põe as seções (o lado, o 3/4 da frente e o de trás, de cima, de frente e de baixo), com `--toneis`, `--ponta`, `--cor`, `--cor2`, `--cor_asa`, `--faixa`, `--cauda`, `--nacele`, `--vidro`, `--ferrugem` (de 1 a 3 o parado, 4 o destroço, 5 o queimado; o `--casco degraus` saiu em 08/10/2026), `--so` e `--saida` | ao fazer ou mexer num modelo; a palavra final é a foto no jogo |
| `lab/veiculos/_intermunicipal.py` | o gerador das três famílias do intermunicipal (M4A2b, 08/10/2026: o teco-teco, o bimotor e o turbo-hélice regional; os tipos `aviao_tt_*`, `aviao_bm_*` e `aviao_tr_*` saem pelo `gera_carros.py`): `--familia` escreve a `FamiliasIntermunicipais.java`; `--previa FAMILIA --n N` desenha o avião montado (com `--ferrugem`, `--cor`, `--cor2`, `--variantes`, `--vidro`, `--escala`, `--extras` e `--sem` dos acessórios) | ao mexer nas famílias pequenas ([[13-os-avioes]]); o `IntermunicipalTest` confere |
| `lab/veiculos/_jato_regional.py` | o gerador do jato regional (M4A2c, 08/10/2026; os tipos `aviao_jr_*`): `--familia` escreve a `FamiliaJatoRegional.java`; `--montado` desenha o avião montado (`--toneis` 2 ou 4, `--escada 1`, `--ponta`, `--ferrugem 1..5`, `--cauda`, `--faixa`); `--textura` soma os PNG; `--medidas` mede o desenho | ao mexer no jato regional ([[13-os-avioes]]); o `NacionalTest` confere |
| `lab/veiculos/_jato_largo.py` | o gerador do jato largo (M4A2d, 08/10/2026; os tipos `aviao_jl_*`): `--familia` escreve a `FamiliasInternacionais.java` (não o `--familia` do `tipos_java.py`, que é só do jato_medio); `--previa` desenha o avião montado em seis vistas (`--toneis` 3, 4 ou 5, `--ponta`, `--ferrugem 0..5`, `--faixa`, `--cauda`, `--cor`, `--cor2`); `--medir` mede a textura dos PNG do mod, por tipo e por camada | ao mexer no jato largo ([[13-os-avioes]]); o `InternacionalTest` confere |
| `lab/gera_destrocos.py` | gera os dois blocos miúdos dos destroços dos aviões (M4A2e2, 08/10/2026: a mala e a chapa retorcida, 3 formas e 4 cores cada): as texturas por código, os modelos, os blockstates, os nomes e a tag da picareta (as peças soltas dos aviões são veículos: `lab/veiculos/peca_*.py`, com o desgaste em `lab/veiculos/_peca.py`, pelo `gera_carros.py`) | ao mexer nos miúdos ([[13-os-avioes]]) |
| `lab/gera_decoracao.py` | gera os JSON da decoração (a 1ª e a 2ª leva, 15/10/2026, o mod devilsden_decoracao): os modelos de cubos dos 85 móveis (o inteiro, o gasto e o tombado; os de dois blocos, a cabeceira e os pés), os blockstates, os modelos de item, o loot, as tags e os nomes; chama antes o `lab/gera_texturas_decoracao.py` (os 60 materiais 16 x 16, cada um com a versão gasta; `--previa` salva a folha ampliada); no fim, confere os estados, os modelos, as texturas e as UV | ao mexer nos móveis ([[14-a-decoracao]]); a prévia é o `lab/previa_blocos.py decoracao_AMBIENTE --mod decoracao` |
| `lab/gera_policia.py` | gera os blocos da polícia e do presídio (M4A3, 16/10/2026, o mod Ruínas): as texturas 16 x 16 por código, os modelos, os blockstates, os itens, o loot, os nomes e as tags da CONCERTINA, do HOLOFOTE, do CONE, do CAVALETE e da BARREIRA de concreto; no fim, confere os estados, os modelos e as texturas | ao mexer nesses blocos ([[08-cidades-e-estradas]]); a prévia é o `lab/previa_blocos.py bloqueio` |
| `lab/gera_militar.py` | gera os blocos das bases militares e dos bloqueios das rodovias (o mod Ruínas): a textura 16 x 16 por código, o modelo, o blockstate, o item, o loot, os nomes e a tag da ferramenta dos SACOS DE AREIA (16/10/2026) e, desde 16/10/2026, os do ACAMPAMENTO dos soldados (a lona verde e a areia, a rampa, a rasgada e a parede; a vara; o catre; a mesa dobrável; os galões; a caixa militar; o varal; o lixo); no fim, confere os estados, os modelos, as texturas e o loot | ao mexer nesses blocos ([[16-as-bases-militares]]) |
| `lab/gera_comercio.py` | gera os blocos do comércio das cidades (16/10/2026, o mod Ruínas, a ressalva 5 do dono): as texturas 16 x 16 por código, os modelos (com a UV escrita), os blockstates, os itens, o loot, os nomes e as tags do CAIXA ELETRÔNICO (as duas metades, aberto ou arrancado), da PORTA DO COFRE (o disco de 2 x 2 em quatro partes), das GAVETAS DO COFRE, da COLUNA DO ELEVADOR (baixo, meio, cima), da PORTA DE AÇO AMASSADA (o painel), da BANCA DA FEIRA (seis formas) e da LONA DA FEIRA (o bloco `lona_da_feira`, cinco cores; inteira, rasgada, caída: não é a lona verde e a areia dos soldados, do `lab/gera_militar.py`); no fim, confere os estados, os modelos, as caixas, as UV e as texturas | ao mexer nesses blocos ([[08-cidades-e-estradas]], "O comércio"); a prévia é o `lab/previa_blocos.py comercio` |
| `lab/gera_sons.py` | gera os sons por código (ruído filtrado: vento, rajadas, tremor) e converte para OGG com o ffmpeg | ao criar ou mudar som ([[07-a-atmosfera]]) |
| `lab/analisa_biomas.py` | mede o tamanho dos biomas como o jogador sente: a cada quantos blocos e segundos o bioma muda andando reto, e quantas manchas se veem da torre | ao mexer no tamanho dos biomas ([[06-o-chao-do-mundo]]) |
| `lab/mod-teste/` | o mod de teste e molde de todo mod novo | ver [[02-anatomia-de-um-mod]] |
| `lab/video/mundo.py` (com `lab/video/nbt.py`, `lab/video/assets.py` e `lab/video/veiculos.py`) | desde 17/10/2026, a frente de vídeo: o IMPORTADOR DO MUNDO. Lê uma área de um mundo salvo (o Anvil e o NBT do 1.20.1), monta os blocos pelos modelos e texturas do jogo e dos mods (as variantes, o multipart, a escolha pela posição como o jogo, as faces escondidas cortadas) e os veículos pela ficha gravada (o modelo do Blockbench, a Postura, as camadas da pintura); escreve a malha, os atlas, o mapa visto de cima e a lista dos veículos | ao fazer um vídeo ([[../video/00-videos]]); a prova: o mesmo lugar no jogo e no Blender |
| `lab/video/blender_mundo.py`, `lab/video/blender_cena.py`, `lab/video/blender_camera.py` e `lab/video/blender_cogumelo.py` | rodam DENTRO do Blender: carregam a malha importada (os materiais de atlas, o vidro, o metal), o céu de poeira, a poeira em caixa, a câmera em primeira pessoa pela posição do jogo (o passo, o tremor) e o cogumelo nuclear em miniatura com a placa | ao montar uma cena de vídeo |
| `lab/video/reel01_intro.py`, `lab/video/reel01_corpo.py`, `lab/video/cenario_intro.py`, `lab/video/fila_render.py` e `lab/video/teste_rapido.py` | o Reel 01: a introdução (o mundo de antes em blocos, o clarão, a onda, o vidro), os planos do corpo por locação (salvos em .blend), a fila de render em segundo plano (retomável) e o teste de um quadro | ao refazer ou ajustar o Reel 01 ([[../video/reel-01-devils-den]]) |
| `lab/video/titulos.py`, `lab/video/pos.py`, `lab/video/som.py` e `lab/video/narracao.py` | a fonte em pixel nossa, a caveira e o símbolo radioativo; o VHS, o encerramento, a legenda, o @ do dono e o mp4 (refazer um trecho: `python lab/video/pos.py reel-01 Q0 Q1`; só os mp4: `python lab/video/pos.py codificar`); a trilha (a música, a narração limpa do ElevenLabs, os efeitos por código; o mapa de uma gravação de fala: `python lab/video/som.py falas ARQUIVO`); a voz neural (o edge-tts, num venv em C:\Users\pedro\.devilsden-build-video\video\venv; recusada pelo dono em 18/10/2026: a narração agora vem do ElevenLabs, gerada por ele) | na pós-produção de um vídeo ([[../video/01-como-fazemos-um-video]]) |
| `lab/video/demo.py` | desde 19/10/2026: as demonstrações do Alpha 1.0. Corta a gravação de tela do dono em vídeos verticais curtos (o recorte do meio, sem a barra da janela, a hotbar e a barra de tarefas), com a noite, a lanterna, o VHS, os textos e um som ambiente por código; `conferir` (a folha dos cortes), `teste` (um quadro com os efeitos), `todos` (os três mp4) | ao fazer um vídeo a partir de uma gravação do jogo ([[../video/demo-alpha-1-0]]) |
| `lab/video/rodar_jogo_do_video.ps1` e `lab/video/marca_janela.ps1` | o jogo de teste da instância do VÍDEO (C:\Users\pedro\.devilsden-build-video), separada da do desenvolvimento: confere a vaga do outro, cria a cliente-video, marca o título da janela e apaga a vaga no fim; desde 21/10/2026, `-Fonte PASTA` (a cópia do código dentro da instância: `fonte-ae607b95` no Trailer 2) e `-VagaVelhaAutorizada` (só com a autorização do dono, quando a vaga cliente-modpack ficou para trás: o script confere que nenhum java do outro roda e não apaga a vaga dele) | quando um vídeo precisa de locais ou fotos novas ([[../video/00-videos]]) |
| `lab/video/mundo.py --separar ARQ.json` | desde 21/10/2026 (o Trailer 2): os props que se mexem só no vídeo saem da malha do mundo como objetos à parte, cada um com o pivô, o eixo e o ângulo de aberto: a parte de um veículo pelo grupo do .bbmodel (a porta, o porta-malas, os aros; o giro de aberto é o do CarroRenderer), o bloco inteiro ou só as faces de uma textura (a tampa da caçamba, com a dobradiça no espaço do modelo), a peça solta de um modelo (os elementos pedidos: a garrafa, o jornal, a sacola) e a peça no lugar de um bloco (os estágios da vidraça); o `blender_mundo.py` põe a origem de cada um no pivô e o eixo e o ângulo nas propriedades `dd_eixo` e `dd_angulo` | ao animar um prop num vídeo ([[../video/trailer-02-decoracoes]]) |
| `lab/video/braco.py` | desde 21/10/2026: o braço do soldado em primeira pessoa (roda dentro do Blender): a caixa de 4 x 12 x 4 pixels do braço do jogo com a farda camuflada e a luva desenhadas por código (16 x 16), filha da câmera, com as poses (fora, descanso, alcançar, segurar, puxar, levantar, soltar, recuo, golpe) em quadros-chave | nos planos de interação ([[../video/trailer-02-decoracoes]]) |
| `lab/video/trailer02.py`, `lab/video/trailer02_palco.py` e `lab/video/trailer02_locacoes.txt` | desde 21/10/2026, o Trailer 2: o roteiro da rodada de locação no jogo (o mundo video_t2); o achador do quarteirão palco nos dados do mundo (a caçamba com tampa, o carro de porta de pé e a vitrine do térreo perto); as locações, os planos e as animações (`python lab/video/trailer02.py importar`, `blender -b --factory-startup -P lab/video/trailer02.py -- montar LOCACAO`, `python lab/video/trailer02.py conferir`: um quadro de cada plano e a folha conferencia.png) | ao refazer ou ajustar o Trailer 2 ([[../video/trailer-02-decoracoes]]) |
| `lab/video/fila_render_t2.py` e `lab/video/pos_t2.py` | desde 22/10/2026, o render e a pós do Trailer 2: a fila de render em segundo plano (um Blender por faixa contínua de quadros de cada locação, retomável; o andamento em trailer-02\quadros\andamento.txt) e a pós (a montagem na grade das batidas da música, o aviso das animações, o grão e o glitch de câmera velha, o letreiro, o @, os sons dos props por código e os dois mp4; `python lab/video/pos_t2.py mapa` mostra os cortes; `teste Q SAIDA`, um quadro) | ao refazer ou ajustar o Trailer 2 ([[../video/trailer-02-decoracoes]]) |

## Onde quebra, e como se percebe

- **Build reclama da versão do Java** ("requires at least JVM runtime version 25"): o mod está
  sem a linha da `org.gradle.java.home` no `gradle.properties`.
- **O Loom avisa a cada build** que o projeto está no OneDrive ("known to cause issues and
  slower performance"). É o aviso que o dono já conhece. Não é erro.
- **As ferramentas `mcp__mcmodding__*` não aparecem na sessão**: o registro é local deste
  caminho. Sessão aberta em outra pasta não vê o MCP. Conferir com claude mcp get mcmodding.
- **O `java` do terminal mudou de versão**: algum instalador mexeu no `JAVA_HOME`. Os mods não
  dependem dele para o Gradle, mas a toolchain 17 precisa achar o Temurin 17 instalado.

## O que conferir antes de mexer

- Atualizar o JDK 25: trocar o **conteúdo** de `C:\Users\pedro\.jdks\temurin-25`, sem renomear.
- Desinstalar o Temurin 17 quebra a compilação e o jogo de teste de todos os mods.
- Atualizar o MCP (npm) não apaga os bancos: eles moram em `%APPDATA%\mcmodding-mcp`, fora do pacote.

Vizinhos: [[00-mapa]] · [[02-anatomia-de-um-mod]] · [[03-fontes-para-1-20-1]]   Origem: [[java-do-build]] · [[mcp-mcmodding]] · [[fabric-1-20-1]]
