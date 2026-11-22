# A lista da P1: a Alpha montada, provada e enviada

atualizado: 22/11/2026
cobre: a 1ª tarefa da frente P1 (a publicação, 2ª parte): o roteiro da instalação limpa para o dono, passo a passo, com o critério e o tempo de cada passo; o envio do projeto de mod; o pack no app, a 2ª importação e o envio do pack; a versão, o nome do jar, o changelog e os créditos propostos; os itens do agente com a prova de cada um e o plano da parte da máquina; o que fica com o dono

> **PROPOSTA do agente**, salvo as palavras do dono: "para que a gente já consiga publicar algo para o jogador realmente abrir e jogar
> um jogo que tem alguma coisa" (`docs/design/03-alpha-jogavel.md:104-105`); a Q4 (a instalação limpa pelo dono, ~1 a 1,5 h, com a
> lista: "sim"); a Q15 ("ElevenLabs com crédito", 20/11/2026). **Nada se envia, nada se publica e nada se baixa sem o sim do dono, na
> hora.** O envio espera o jar final e a resposta da **Q46** (a licença dos sons do ElevenLabs). A base desta lista é a junção
> `27dd8db5` (o ramo `alpha-int-23`); o hash final vem do integrador.

## 0. Em uma tela: o que o senhor faz, e quando

| quando | o quê | o tempo do senhor |
|---|---|---|
| A. quando o agente disser "o zip da instalação está pronto" | **a instalação limpa** (a seção 1): importar o pack de teste numa instância nova, jogar um dia e uma noite, medir a memória | ~1 h 20 min |
| B. depois da sua resposta à Q46, com o seu sim | **o envio do projeto de mod** "Devils Den Core" (a seção 2) | ~15 min |
| C. quando a CurseForge aprovar o mod (sem prazo) | **o pack no app, a 2ª importação e o envio do pack** (a seção 3), com o seu sim | ~50 min |

## 1. A instalação limpa (o senhor; ~1 h 20 min)

> ⚑ 22/11/2026: a parte A foi feita pelo agente (o perfil "Devils Den teste 20261122", com 6.144 MB) e a parte B na máquina, às
> 17:16 (a tela da qualidade gráfica apareceu; o Mínimo foi escolhido). O resto vai junto das noites do dono, pelo [[guia-para-jogar]].

**Antes (o agente):** o zip pronto em `C:\Users\pedro\.devilsden-build\curseforge\teste\DevilsDen-teste-0.2.0.zip`, com o jar
exato que vai à CurseForge; a máquina livre (nenhum build, nenhum outro jogo, a sessão de vídeo avisada). O agente diz "pode começar".

**Nunca:** mexer na memória **global** do app (só a do perfil novo); abrir ou mudar a instância do outro pack (Chocolate Edition); pôr
arquivo à mão na pasta `mods`. Os nomes dos botões vêm em inglês, com o português entre parênteses.

### Parte A: importar (~10 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 1 | Feche qualquer Minecraft aberto. | nada mais aberto (o agente confere antes de dizer "pode começar") | 1 min |
| 2 | Abra o app da CurseForge e entre no Minecraft. | a lista dos perfis aparece | 1 min |
| 3 | Clique em **Import** (ao lado de **Create Custom Profile**), escolha o arquivo `DevilsDen-teste-0.2.0.zip` da pasta acima. Se o app avisar de arquivo de fora da CurseForge, escolha **All Files** (é o nosso jar, só neste teste). | o perfil **Devils Den teste** aparece e começa a baixar | 2 min |
| 4 | Espere o download acabar. | o botão **Play** aparece; na lista de mods do perfil, 6: Fabric API, Sodium, Iris Shaders, Sound Physics Remastered, YOSBR e o Devils Den | 2 a 5 min |
| 5 | A memória **deste perfil**: os 3 pontinhos ao lado do **Play**, **Profile Options**; desligue **Use System Memory Settings** e ponha **6144 MB**. Salve. (Se não achar, diga "não achei a memória": o agente procura com o senhor.) | o perfil com 6.144 MB; a memória global do app como estava | 2 min |

### Parte B: a 1ª abertura (~5 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 6 | **Play** (e **Play** de novo no launcher, se ele abrir). | o jogo abre; a 1ª abertura demora mais (o jar tem ~70 MB: os 66 MB de 21/11 mais os ~3,5 MB do zip do shader; o M6 mede) | 2 a 4 min |
| 7 | A 1ª tela é a de acessibilidade do próprio jogo: clique em **Continue** (Continuar). | logo depois, a nossa tela **Choose your graphics quality** (Escolha a qualidade gráfica), com os 5 degraus e um deles marcado como sugerido pela placa de vídeo | 1 min |
| 8 | **Antes de clicar em qualquer coisa**, olhe o botão **Directional Audio** (áudio direcional) desta tela e não mexa nele. Depois escolha o degrau sugerido (na sua placa, o **Low**, o Baixo). | diga se o botão já estava **ON** antes de qualquer clique (com a linha do log, é a prova de que o YOSBR copiou o nosso `options.txt`; a tela em si é da G3); depois, volta ao título, sem erro. **Se a tela do passo 7 não apareceu, diga "não apareceu"** | 1 min |
| 9 | **Options → Music & Sounds** (Opções → Música e sons). | **Directional Audio: ON** (a mesma opção do passo 8, sem ninguém ter mexido nela) | 1 min |

### Parte C: o mundo novo (~5 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 10 | **Singleplayer → Create New World**. Na aba **Game**: o nome `P1 limpa`, **Survival**, **Normal**, **Allow Cheats: ON**. Na aba **World**: o tipo **Default** e a semente (**Seed**) `20261003`. **Create**. Assim que nascer, digite `/gamerule doDaylightCycle false` e `/time set noon`: o dia fica parado ao meio-dia até a Parte E (sem isso, a 1ª noite cairia ~10 min depois de nascer, no meio dos passos de dia). | o mundo nasce no ermo seco; o sol parado no alto; no inventário, **4 tochas e 2 pães**, com o aviso "For the first night: four torches and two loaves of bread"; nenhum mob do jogo | 4 min |

O agente lê o log sozinho enquanto o senhor joga (a lista dele está na seção 4, P1-9).

### Parte D: o dia na metrópole (~20 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 11 | Digite `/tp @s -2716 68 -4624`. | uma avenida da metrópole, com prédios em ruína e veículos largados (a cena das medidas, a mesma semente dá o mesmo mapa). Se não houver cidade em volta, diga "sem cidade" | 1 min |
| 12 | **O loot:** clique com o botão direito em 5 móveis que guardam coisas (gaveteiro, estante, armário, bolsa, mala) e em 5 veículos (por trás é o porta-malas; pelo lado, a cabine). | ao menos um com item; os itens são só **comida, espadas, armaduras e escudos** (raramente um balde ou sementes); abrir é a tela do inventário, sem animação; **nenhum baú do jogo** à vista | 5 min |
| 13 | **O eco:** entre num prédio fechado e ande; depois saia e ande na rua. | dentro, os passos ecoam; fora, não | 2 min |
| 14 | **Os 5 degraus:** **Options → Graphics Quality...** (Qualidade gráfica...). Escolha um por vez: **Minimum, Low, Medium, High, Ultra**, uns 20 s em cada, com o **F3** aberto. Anote o número de **fps** do canto de cima de cada um. Volte ao **Low**. | cada degrau aplica **sem reiniciar** (o Ultra pode levar até ~35 s na 1ª vez); o Minimum sem shader; nenhum travamento | 5 min |
| 15 | **F3** (veja a linha **Mem**) e depois **F3 + L** (o jogo mede 10 s sozinho e avisa no chat). | o aviso do fim da medida no chat | 1 min |
| 16 | **O clima:** `/clima evento tempestade_de_areia 60` e, depois dela, `/clima evento terremoto 30`. | a tempestade de areia chega e passa; a terra treme; o jogo não fecha | 3 min |

### Parte E: a noite (~20 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 17 | Fique na cidade e digite `/gamerule doDaylightCycle true` e depois `/time set 11000`, para trazer o fim da tarde (o relógio só anda para a frente: do meio-dia às 11000). | ~1 min antes de escurecer, um som longe (o chamado: a hora de voltar) | 3 min |
| 18 | Jogue a noite como jogador: esconda-se, corra, acenda tocha. Se achar uma cama, tente dormir. | o título **Night 1** (Noite 1); no crepúsculo, **ela sai do chão** longe, olha e vai embora; entre 3 e 6 min de noite, o som dela antes e **a caçada**; ela cai com a espada ou o fogo e **volta**; ela **nunca some na sua frente**; a cama diz "You can't sleep. The night has to pass."; o eco dos sons dela dentro dos prédios | ~12 min |
| 19 | Espere o amanhecer. | **Night 1 survived** (Noite 1 sobrevivida), com o recorde 1 (se ela o matar, tudo bem: diga) | 2 min |

### Parte F: a memória em 4 e 8 GB (~20 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 20 | Feche o jogo. **Profile Options** do mesmo perfil: **4096 MB**. **Play**; abra o mundo `P1 limpa`; `/tp @s -2716 68 -4624`; ande 3 min pela avenida e entre em 2 prédios, **sem mexer no relógio** (um `/time set` para trás reabriria a noite que já passou); **F3** (a linha **Mem**) e **F3 + L**. | o jogo abre e roda sem fechar; nenhuma travada longa (mais de 1 s); diga o maior número da **Mem** que viu | 8 min |
| 21 | Repita o passo 20 com **8192 MB**. | o mesmo | 8 min |
| 22 | Deixe o perfil com a memória que pareceu boa (ou 6144 MB) e feche o jogo. | — | 1 min |

### Parte G: a resposta ao agente (~2 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 23 | Responda por voz, em poucas linhas: abriu? a tela da qualidade gráfica apareceu? o botão do áudio direcional já estava ON na tela, antes de qualquer clique? achou loot? ouviu o eco? a noite: viu a criatura, ouviu, deu medo? algum travamento, erro ou fechamento? 4, 6 e 8 GB: qual ficou bom? os fps de cada degrau (o passo 14). | o agente lê sozinho o resto: o `latest.log`, as medidas do F3 + L e os relatórios de erro da instância | 2 min |

Se o jogo **não abrir** na Parte B, repita a Parte A com o `DevilsDen-teste-0.2.0-minimo.zip` (só o Fabric API, o YOSBR e o nosso
jar) e diga qual dos dois abriu. **A alternativa:** o agente faz a Parte A e a Parte F pelo controle do computador, com a sua
permissão; a noite (a Parte E) e o julgamento são seus.

## 2. O envio do projeto de mod "Devils Den Core" (o senhor, com o sim, na hora; ~15 min)

**Espera:** a sua resposta à Q46, o jar final provado (o agente diz o nome e o MD5) e o seu sim. Os passos são os da parte 2 do
`docs/curseforge/04-lista-do-dono.md`, com estes valores:

| campo | o valor |
|---|---|
| o arquivo | `C:\Users\pedro\.devilsden-build\curseforge\envio\devilsden-0.2.0+1.20.1.jar` (o único nessa pasta: os intermediários de 0.1.0 vão para `curseforge\intermediarios-0.1.0\`) |
| Display Name | `Devils Den Core 0.2.0+1.20.1 (Alpha)` |
| Release Type | Release |
| Supported Versions | 1.20.1; Fabric; Client e Server; Java 17 (marcar **depois** de escolher o arquivo: a página se redesenha) |
| Related Projects | Fabric API, **Required Dependency** |
| Changelog | o bloco da seção 5.2 |
| Rewards | **desligadas** (a Q15) |

Depois de enviar: o número do projeto (Project ID) e o link ao agente; ele confere o MD5 da página do arquivo contra o do jar final.

## 3. Depois da aprovação do mod: o pack no app, a 2ª importação e o envio do pack (o senhor; ~50 min)

| nº | o que o senhor faz | o que conferir | tempo |
|---|---|---|---|
| 1 | No app: **Create Custom Profile**; o nome `Devils Den`; Minecraft **1.20.1**; **Fabric** **0.19.5**. | o perfil vazio com o Fabric 0.19.5 | 3 min |
| 2 | **Add More Content**, um por um, **sempre abrindo a lista dos arquivos e escolhendo o arquivo exato** (o app oferece o mais novo primeiro): o **Devils Den Core** (o arquivo aprovado, `0.2.0+1.20.1`); o **Fabric API** `fabric-api-0.92.12+1.20.1.jar`; o **Sodium** `sodium-fabric-0.5.13+mc1.20.1.jar`; o **Iris Shaders** `iris-1.7.6+mc1.20.1.jar`; o **Sound Physics Remastered** `sound-physics-remastered-fabric-1.20.1-1.5.1.jar` (⚠ é um arquivo Alpha: o app pode oferecer o 1.4.10 antes); o **YOSBR** `yosbr-0.1.2.jar`. | a lista de mods do perfil com estes 6 e nenhum outro | 10 min |
| 3 | **Open Folder** do perfil; dentro de `config`, cole a pasta `yosbr` que o agente deixa pronta em `C:\Users\pedro\.devilsden-build\curseforge\pack-1.1.0\config\yosbr`. **Não abra o jogo neste perfil.** | `config\yosbr\options.txt`, `config\yosbr\config\iris.properties` e os 3 arquivos de `config\yosbr\config\sound_physics_remastered\` | 3 min |
| 4 | **Profile Options**: a memória que a Parte F mostrou (ex.: 6144 MB). | o perfil com ela | 1 min |
| 5 | **Share Profile → Export**: o nome `Devils Den`, a versão `1.1.0-alpha`; na lista dos arquivos, **marque só a pasta `config/yosbr`**; salve em `C:\Users\pedro\.devilsden-build\curseforge\pack-1.1.0\`. | o zip salvo; o agente roda `python lab/monta_modpack.py confere-export <zip> --projeto-do-mod <ID>` e diz "CONFERE" | 5 min |
| 6 | **A 2ª importação:** **Import** do zip EXPORTADO (o perfil novo, com o nome que o app der); **Play**; a tela da qualidade gráfica; **Directional Audio** ligado; um mundo novo; ande 2 min; feche. | abriu sem erro; a tela apareceu; o áudio direcional ligado; o mundo nasceu (o agente lê o log) | 15 min |
| 7 | Com o seu sim, na hora: no navegador, o projeto **Devils Den** (1774805) → **Files → Upload File** → o zip exportado; **Display Name** `Devils Den Alpha 1.1`; **Release**; o changelog da seção 5.3; o texto da página atualizado (a seção 6); as **Rewards desligadas**. | o arquivo em revisão (a moderação não tem prazo) | 15 min |

## 4. Os itens do agente (o que prova cada um)

| id | o item | o critério |
|---|---|---|
| P1-1 | **a trava do commit com o shader** (feito, `lab/monta_modpack.py`, 22/11/2026): o zip do shader dentro do jar do gráficos (`devilsden_graficos/DevilsDenShaders.zip`, que o build gera) conferido arquivo a arquivo contra o `pack/shaderpacks/DevilsDenShaders/` do commit; o `pack/` entra na trava junto do `mods/` | antes, a trava recusava o jar do gráficos ("recurso fora do commit"): medido no jar de 21/11/2026 19:16, 1 problema antes e 0 agora; o teste do zip mudado e o do zip sem o LICENSE recusam |
| P1-2 | **os créditos dentro do jar** (feito, a trava 4): o `LICENSE` MIT do Photon (sixthsurge) e o `CREDITOS.txt` no zip do shader; o `creditos.txt` das criaturas com uma linha por `.ogg` | o script recusa sem eles; a prova da montagem diz quantos sons e quantos do ElevenLabs |
| P1-3 | **o zip de teste com o `config/yosbr` inteiro** (feito): o `options.txt` da G3, o `iris.properties` e os 3 do Sound Physics da S1, do commit, em LF | era um `options.txt` de 2 linhas: sem ele, a instalação limpa não provava o YOSBR nem o preset do eco; o teste compara o zip com a pasta |
| P1-4 | **o `confere-export`** (feito): o zip do Export contra a 2.5 do plano | os 5 de fora com os arquivos certos e só o nosso projeto a mais; nenhum jar; os overrides só o `config/yosbr`, igual ao do commit; o nome, a versão e a RAM ditos; os testes do zip com jar, com o `options.txt` solto, com o Sound Physics 1.4.10 e sem um mod recusam |
| P1-5 | **a ficha do YOSBR** (feita, `docs/modpack/yosbr.md`, e a linha no catálogo) | os campos do catálogo; o 374274 / 4581910 conferido na CurseForge em 22/11/2026 |
| P1-6 | **o build do main final** (a máquina, depois do hash): o `mod_version=0.2.0` | o relatório do trem com o build e o GameTest verdes; as 79 digitais iguais à base |
| P1-7 | **o jar exato** `devilsden-0.2.0+1.20.1.jar` (`confere` e `envio`) | as 4 travas; o portão dos sons aberto; o sha256 e o MD5 ditos; o `envio\` só com ele |
| P1-8 | **o servidor de fumaça** (`servidor --gametest`, pela fila do cliente) | a rodada A: os 7 módulos de servidor dizem "carregado", nenhum erro, a parada no EULA sem aceite; a B: todos os GameTests do dev verdes com o jar provado; o jar provado é o mesmo arquivo do `envio\`; o `summon` pelo console se prova na rodada B, pelo GameTest `GameTestsV0.oSummonPeloConsoleFunciona` (abaixo) |
| P1-9 | **o log da instalação limpa** (lido pelo agente) | o "Loading N mods" com o `devilsden`, os 8 módulos, o Fabric API, o Sodium, o Iris, o Sound Physics e o YOSBR; nenhum erro de mixin; "142 modelos de carro lidos"; "a entrega do shader: COPIADO"; as linhas `Applying default options for <arquivo>` do YOSBR (o `options.txt`, o `config/iris.properties` e os 3 do Sound Physics); nenhum relatório de erro |
| P1-10 | **a RAM recomendada com número** | a menor das 3 (4, 6, 8 GB) sem fechar, sem travada longa e com a **Mem** abaixo de ~85% no F3 + L; o número vai à página ([P1]) |
| P1-11 | **o pack exportado e a 2ª importação** | o `confere-export` diz CONFERE; a 2ª importação abre, mostra a tela e cria o mundo |
| P1-12 | **o texto ao integrador**: o `docs/curseforge/` (o estado, o jar, as fumaças, o changelog, os créditos, as marcas [G] [S] [P1]) e a memória `curseforge-modpack` | o integrador escreve; o `python lab/t_docs.py` passa |

### 4.1 O plano da parte da máquina (depois do hash final; a passagem para quem a rodar)

Da pasta `C:\Users\pedro\.devilsden-build\wt-alpha-p1`, com o `I=/c/Users/pedro/.devilsden-build/integrador`:

| passo | o comando | o tempo |
|---|---|---|
| M1 | o integrador commita `mod_version=0.2.0` no main, **de preferência antes do expresso que prova o main final**: aí o build desse expresso é o da P1 e não há outro | — |
| M2 | `git merge <o main final>` no `alpha-p1` (o `mods/` e o `pack/` iguais aos do build) | 1 min |
| M3 | só se o build do main final não tiver o 0.2.0: **o build único** pelo trem (`bash $I/expresso.sh <n> alpha-p1`: o ramo só traz o `lab/` e os docs, nenhuma digital muda) ou pela vaga1 deste worktree; os dois já põem o `--offline`, fecham as vagas leves e esperam as rodadas | ~70 min do build + ~4 min do GameTest (+ até 30 min da janela leve) |
| M4 | `python lab/monta_modpack.py confere` (as 4 travas; a cópia dos 8 jars em `curseforge\jars-<commit>\`) | 1 a 2 min |
| M5 | os jars de 0.1.0 de `envio\` e de `teste\` vão para `curseforge\intermediarios-0.1.0\` | 1 min |
| M6 | `python lab/monta_modpack.py envio` (o jar de envio; o sha256 na saída e o MD5 à parte) | 1 a 2 min |
| M7 | `python lab/monta_modpack.py teste` (o jar e os 2 zips da instalação limpa) e a pasta `curseforge\pack-1.1.0\config\yosbr\` (a cópia de `padroes_do_yosbr()`, para a seção 3) | 2 min |
| M8 | `bash $I/maquina_sozinha.sh P1 python lab/monta_modpack.py servidor --gametest` (a fila do cliente; antes de outro trem sobrescrever o jar do dev do build) | ~5 min da máquina (a A ~30 s; a B com os 142 GameTests, ~2 a 5 min; em 20/11, 71 em 48 s) + a espera da fila |
| M9 | o integrador marca a instalação limpa do dono (a seção 1) fora das medidas; o agente lê o log e as medidas da instância depois de cada parte | ~1 h 20 min do dono |

Ordem curta: M4 a M8 logo depois do expresso final, antes de outro build (a trava recusa jar mudado depois do relatório).

**Os servidores, ditos como são:** a fumaça de servidor prova que o jar carrega fora do dev e que os GameTests passam no servidor; o
diretor da criatura nasce por jogador e o loot abre com o clique, então a caçada e o loot com um jogador conectado só se provam se o
dono entrar num servidor (fora desta frente). **O `summon` pelo console** (22/11/2026, a revisão independente e o integrador): provado no GameTest
`GameTestsV0.oSummonPeloConsoleFunciona` (a V0), que roda o `summon devilsden_criaturas:criatura` pela mesma fonte do console
(`getCommands().performPrefixedCommand(createCommandSourceStack(), ...)`) e confere a entidade no nível; ele roda no trem e na
rodada B do M8, no servidor de produção com o jar provado. O servidor dedicado de verdade (o console, o mundo do Devils Den e o
`stop`) pede o EULA aceito, e só o dono aceita: fica com ele, como opção (a rodada C, numa pasta descartável).

## 5. A versão, o nome do jar e o changelog

### 5.1 A versão

- **O mod:** a linha `mod_version=0.2.0` no `mods/gradle.properties` (a família build, o integrador). O jar único sai como
  **`devilsden-0.2.0+1.20.1.jar`**; o Display Name na CurseForge, `Devils Den Core 0.2.0+1.20.1 (Alpha)`. O 0.2.0 é o do plano (a 2.5
  e a P0); nenhum código lê a versão (conferido no `27dd8db5`: nenhum `getVersion`, os `fabric.mod.json` pelo `${version}`, o
  `lab/test_monta_modpack.py` com a versão própria), e o nome novo separa o final dos jars intermediários de 0.1.0.
- **O pack:** `1.1.0-alpha`, "Devils Den Alpha 1.1", do tipo Release (só o Release aparece no app para todos).

### 5.2 O changelog do arquivo do mod (o 1º arquivo do projeto)

> **Devils Den Core 0.2.0 — the Alpha 1.1.** The content of the Devils Den modpack in one jar: the wasteland, the ruined cities, the
> vehicles and the furniture, and now the playable Alpha: the night creatures (born from a virus, never the same twice; knock one
> down and it gets back up; fire, heat and sunlight are their weakness), no sleeping, the night counter, loot inside furniture and
> vehicles instead of chests (food, swords, armor and shields), the sound of each material and the wind, and the Graphics Quality
> menu with 5 presets (Devils Den Shaders, based on Photon by sixthsurge, MIT; it needs Iris). Requires Fabric API. Start a new world.
> [Q46] Creature sounds made with ElevenLabs (elevenlabs.io).
>
> **Devils Den Core 0.2.0 — a Alpha 1.1.** O conteúdo do modpack Devils Den num jar só: o ermo, as cidades em ruína, os veículos e
> os móveis, e agora a Alpha jogável: as criaturas da noite (nascidas de um vírus, nunca a mesma duas vezes; derrube uma e ela se
> levanta; a fraqueza é o fogo, o calor e a luz do sol), sem dormir, a contagem das noites, o loot dentro dos móveis e dos veículos no
> lugar dos baús (comida, espadas, armaduras e escudos), o som de cada material e o vento, e o menu Qualidade gráfica com 5 degraus
> (o Devils Den Shaders, baseado no Photon, de sixthsurge, MIT; pede o Iris). Pede o Fabric API. Comece um mundo novo. [Q46] Os sons
> da criatura foram feitos com o ElevenLabs (elevenlabs.io).

### 5.3 O changelog do pack (o arquivo "Devils Den Alpha 1.1")

> **Devils Den Alpha 1.1 — survive the nights.**
> - The creatures of the night: they only come out at night and hunt you. Grotesque, never the same twice. You can't kill them for
>   good: knock one down and it gets back up. Fire, heat and sunlight are their weakness; light makes them back away.
> - No sleeping: the night has to pass. Count the nights you survive ("Night 1", "Night 1 survived") and earn the Devils Den
>   achievements. A small kit for the first night: 4 torches and 2 breads.
> - No more chests: food, swords, armor and shields are inside drawers, shelves, cabinets, bags, suitcases, backpacks and vehicles.
> - The sound: every material sounds like itself, the wind never repeats, and footsteps and screams echo in closed places (Sound
>   Physics Remastered). Use headphones.
> - The graphics: choose your quality like in a PC game, from Minimum (no shader) to Ultra, on the first launch or in
>   Options → Graphics Quality. Sodium and Iris included.
> - **Start a new world**: the loot and the creatures live in newly generated land.
>
> **Devils Den Alpha 1.1 — sobreviva às noites.**
> - As criaturas da noite: só saem à noite e caçam você. Grotescas, nunca a mesma duas vezes. Não morrem de vez: derrube uma e ela
>   se levanta. A fraqueza delas é o fogo, o calor e a luz do sol; a luz faz elas recuarem.
> - Sem dormir: a noite tem de passar. Conte as noites que você sobrevive ("Noite 1", "Noite 1 sobrevivida") e ganhe as conquistas
>   do Devils Den. Um kit para a 1ª noite: 4 tochas e 2 pães.
> - Nenhum baú: comida, espadas, armaduras e escudos ficam dentro de gaveteiros, estantes, armários, bolsas, malas, mochilas e
>   veículos.
> - O som: cada material soa como ele mesmo, o vento nunca se repete, e os passos e os gritos ecoam nos lugares fechados (o Sound
>   Physics Remastered). Use fones.
> - Os gráficos: escolha a qualidade como num jogo de computador, do Mínimo (sem shader) ao Ultra, na 1ª abertura ou em
>   Opções → Qualidade gráfica. O Sodium e o Iris já vêm no pack.
> - **Comece um mundo novo**: o loot e as criaturas vivem na terra gerada agora.

## 6. Os créditos e as marcas da página (o texto ao integrador)

- **As marcas do `docs/curseforge/02-pagina-e-texto.md`:** o **[G]** e o **[S]** entram (os gráficos da G1 e da G3 e o eco da S1 estão
  no main); o **[P1]** é o número medido na Parte F.
- **A linha dos créditos** (a página do pack, o inglês e o português): "Fabric API · Sodium · Iris Shaders · Sound Physics Remastered
  (GPL-3.0) · YOSBR · Devils Den Shaders, a fork of the Photon shader by sixthsurge (MIT license; the license text travels inside the
  graphics module) · [Q46] creature sounds made with ElevenLabs (elevenlabs.io)".
- **O aviso do Linux** (fica como está na página, sem a marca): "if the game closes when the sound starts and your system uses JACK,
  launch it with ALSOFT_DRIVERS=pulse (a known Sound Physics Remastered issue)".
- **[Q46]:** a linha do ElevenLabs fica se a resposta for (a) manter assim; sai, ou muda, com a (b), a (c) ou a (d).
- **O `04-lista-do-dono.md`:** a parte 1 passa a apontar a seção 1 desta lista (a instalação limpa substitui a fumaça curta de 10 min,
  que nunca rodou: a pasta `Instances` só tem o outro pack em 22/11/2026); a parte 2 ganha a tabela da seção 2; a parte 3, a seção 3.
- **O `03-o-projeto-de-mod.md`:** o changelog da seção 5.2 no lugar do de 20/11 (que diz "o módulo dos gráficos ainda é só a casca",
  falso desde a G1 e a G3); a descrição ganha os gráficos.

## 7. O que fica com o dono (em passos)

1. Responder a **Q46** (a licença dos sons do ElevenLabs): (a) manter, (b) refazer num plano pago, (c) sons livres, (d) os do jogo.
2. **A instalação limpa** (a seção 1), quando o agente disser que o zip está pronto: ~1 h 20 min.
3. **O sim e o envio do mod** (a seção 2): ~15 min.
4. **Esperar a moderação** do mod (sem prazo).
5. **O pack no app, a 2ª importação, o sim e o envio do pack** (a seção 3): ~50 min.
6. Responder a **Q2** quando puder (o arquivo "Devils Den Alpha 1.0" de 30/10: aprovado, recusado ou parado?): se veio recusado, o
   caminho é o ticket, nunca apagar e reenviar.

## 8. O que não entra e os riscos

- **Não entra:** nenhum mod muda (o que a instalação achar volta à frente dona pelo integrador); nada se envia sem o sim; nenhum
  download fora do que o app do dono baixa na importação.
- **A moderação:** duas filas, sem prazo; o pack só depois do mod.
- **O YOSBR e o `options.txt` criado antes pelo app:** a prova são as linhas `Applying default options for <arquivo>` do YOSBR no
  `latest.log` (o P1-9) e o botão do áudio direcional ON antes de qualquer clique (o passo 8). A tela do passo 7 prova a 1ª abertura
  da G3 (ela nasce da falta do `config/devilsden/graficos.json`), não o YOSBR. Se falhar, o caminho é o integrador.
- **O `summon` pelo console:** provado no GameTest `GameTestsV0.oSummonPeloConsoleFunciona` (a seção 4); o servidor dedicado de
  verdade, com o EULA, fica com o dono (a opção da rodada C).
- **O nome do arquivo do shader:** o pack leva o `iris.properties` com `DevilsDenShaders.zip`, e o jar entrega esse nome (a G3).
- **O app oferece outro arquivo** no "Add More Content" (o Sound Physics 1.4.10 no lugar do 1.5.1): o `confere-export` recusa.
- **O tempo do dono:** as 3 sessões curtas da seção 0, fora das medidas da máquina sozinha.
