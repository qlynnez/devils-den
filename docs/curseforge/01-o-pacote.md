---
title: O pacote — o jar único do projeto de mod, os zips de teste e as travas
atualizado: 06/12/2026
cobre: o script lab/monta_modpack.py (os modos teste, envio, confere, servidor e confere-export), de onde vêm os jars (o build verde do trem), a trava do commit, o jar único (jar-in-jar), os zips de teste com o manifest e os IDs da CurseForge conferidos, o portão dos sons, o servidor de fumaça de produção e como lançar uma versão nova
---

# O pacote

Comece aqui quando a pergunta for "onde está o arquivo?", "esse jar é do código de hoje?" ou "como monto a versão nova?". A
publicação toda está em [[00-curseforge]].

## Como funciona (20/11/2026)

`python lab/monta_modpack.py <modo>`; a saída fica fora do OneDrive, em `C:\Users\pedro\.devilsden-build\curseforge\`
([[../aprendizados/gerado-fora-do-onedrive]]):

| modo | o que faz | a saída |
|---|---|---|
| teste | as travas, o jar único e os 2 zips de teste | `teste\devilsden-<versão>+1.20.1.jar`, `teste\DevilsDen-teste-<versão>.zip` e o `-minimo.zip` |
| envio | as travas e o jar que vai à CurseForge; só com o portão dos sons aberto | `envio\devilsden-<versão>+1.20.1.jar` |
| confere | só as travas | a cópia dos jars do build em `jars-<commit>\` |
| servidor | a prova fora do dev (abaixo); com `--gametest`, também os GameTests | `C:\Users\pedro\.devilsden-build\fumaca-servidor\` |
| confere-export | o zip que o app exportou (Share Profile, Export) contra a 2.5 do plano, sem build nem trava: o 1.20.1 e o Loader 0.19.5, os 5 de fora nos arquivos certos e só o nosso projeto a mais, nenhum jar, os overrides só com o `config/yosbr` igual ao do commit, a RAM recomendada | só a conferência na tela (CONFERE ou RECUSADO) |

A montagem é reprodutível: as datas de dentro do jar e do zip são as do commit, e o mesmo commit dá o mesmo hash (medido em
20/11/2026: duas montagens, o mesmo sha256).

### As travas (o script para em cada uma)

1. **O Fabric API é o arquivo 8784061** (0.92.12+1.20.1). O 9295874 que os zips de 30/10 a 05/11 levavam é o 0.165.0+26.3 ([[../modpack/fabric-api]]).
2. **A trava do commit.** Os jars saem do build verde do trem (`C:\Users\pedro\.devilsden-build\wt-alpha-trem-build`): o relatório
   mais novo dele tem de dizer o build e o GameTest verdes, e o `mods/` do commit desse build tem de ser igual ao do HEAD. Em cada
   um dos 8 jars: o id e a versão; cada recurso do commit idêntico (o fim de linha igualado: o checkout tem CRLF e o Gradle grava o
   `fabric.mod.json` com LF); cada `.java` com o `.class`; nenhum `.class` de topo sem o `.java`; nenhum recurso fora do commit;
   nenhum jar mudado depois do relatório. Não monta durante o build inteiro (a vaga1). **Provado nos dois sentidos em 20/11/2026:**
   os 8 jars do trem `5c5cb7b0` passam contra o main `afc70385`; o jar da decoração de 06/11 é recusado (1.877 diferenças), e o
   commit velho `f756d439` também. **O zip do shader (a P1, 22/11/2026):** o único recurso que o build gera,
   `devilsden_graficos/DevilsDenShaders.zip`, se confere arquivo a arquivo contra o `pack/shaderpacks/DevilsDenShaders/` do commit, e
   o `pack/` entra na trava junto do `mods/`; antes, a trava recusava o jar do gráficos desde a G3 (medido no jar do trem de
   21/11/2026 19:16: 1 problema antes, 0 depois).
3. **O portão dos sons** (a Q15, o contrato com a V6): o modo envio roda `python lab/sons_da_criatura.py --portao` e para se ele
   estiver fechado. Fechado até ~15:30 de 20/11/2026 (159 sons do ElevenLabs sem o sim do dono); **aberto** desde a resposta da
   Q15 ("ElevenLabs com crédito"): o jar de envio saiu ([[03-o-projeto-de-mod]]). Com sons do ElevenLabs dentro, a descrição
   do jar ganha o crédito "elevenlabs.io".
4. **Os créditos dentro do jar** (a P1, 22/11/2026): o `LICENSE` MIT do Photon (sixthsurge) e o `CREDITOS.txt` no zip do shader;
   o `creditos.txt` das criaturas com uma linha por `.ogg` (159 em 22/11/2026, todos do ElevenLabs).

### O jar único (o arquivo do projeto de mod)

Os 8 módulos (núcleo, terra, atmosfera, ruínas, carros, decoração, criaturas e gráficos; o dev nunca) num jar só, no formato
jar-in-jar do Fabric Loader: os jars em `META-INF/jars/` e a lista "jars" no `fabric.mod.json` de fora, o mesmo que o `include`
do Loom gera, sem mudar o build. O de fora: o id `devilsden`, o nome Devils Den, All-Rights-Reserved, o ícone (o `logo-400.png`
reduzido a 128 x 128), e as dependências fabricloader 0.19.5 ou mais, minecraft 1.20.1, java 17 e fabric-api. A versão é a do
`mod_version` do build mais "+1.20.1".

| em 21/11/2026 (o main `71ad5ffc`, o build `ffa13a91`) | tamanho |
|---|---|
| o jar único `devilsden-0.1.0+1.20.1.jar` (o de envio e o de teste são o mesmo arquivo; **intermediário**: o final é da P1) | 66,1 MB (66.058.673 bytes; sha256 `9dc037a4…`; MD5 `de7db999…`). O de 20/11/2026 (66.040.058 bytes, MD5 `1325e741…`, do main `afc70385`) ficou velho |
| o jar único `devilsden-0.2.1+1.20.1.jar` (26/11/2026, o main `0840f56f`, o trem `b13115b1`: a versão de teste com os 5 defeitos consertados) | 69,8 MB (69.828.533 bytes; sha256 `5f817973…`; MD5 `972832054e86299272de6d770731e075`); os zips `DevilsDen-teste-0.2.1.zip` (sha256 `29028301…`) e `-minimo.zip` (sha256 `faa7dadc…`) em `teste` |
| o jar único `devilsden-0.2.2+1.20.1.jar` (28/11/2026, o main `56a773b5`, o trem `08a12a1d`: a versão de teste com a J1, a J3 e a J4 da jogabilidade e a F1 e a B4 da rota nova) | 70,2 MB (70.175.336 bytes; sha256 `447a54c3…`; MD5 `7cbd42f14ed7230448bc1d51daf33f8b`); os zips `DevilsDen-teste-0.2.2.zip` (sha256 `d98aabfa…`) e `-minimo.zip` (sha256 `3b8dde84…`) em `teste` |
| o jar único `devilsden-0.2.3+1.20.1.jar` (28/11/2026, o main `52c4ad52`, o trem `3b7b29f4`: a versão de teste com a J2 da jogabilidade e a F3 e a F6 da rota nova) | 71,6 MB (71.593.584 bytes; sha256 `8b42b4fc…`; MD5 `a64e2904767e928c3fa297dca9291efd`); os zips `DevilsDen-teste-0.2.3.zip` (sha256 `1bd03f41…`) e `-minimo.zip` (sha256 `a2a24b15…`) em `teste` |
| o jar único `devilsden-0.2.4+1.20.1.jar` (29/11/2026, o trem `76cc34f0`: a versão de teste com a B1 da rota nova) | 71,6 MB (71.602.539 bytes; sha256 `b37a1454…`; MD5 `323e38cf9964807c56b6ee5f76020f40`); os zips `DevilsDen-teste-0.2.4.zip` (sha256 `f2537ac9…`) e `-minimo.zip` (sha256 `98fb3217…`) em `teste` |
| o jar único `devilsden-0.2.5+1.20.1.jar` (02/12/2026, o main `e68873ec`, o trem `ea688939`: a versão de teste com a etapa 1 do topo do Nether) | 71,6 MB (71.613.928 bytes; sha256 `41408bf5…`; MD5 `b2a1c1273351269175091d89c33c5a3c`); os zips `DevilsDen-teste-0.2.5.zip` (71.621.515 bytes; sha256 `7bd3de86…`) e `-minimo.zip` (71.621.381 bytes; sha256 `7bca102d…`) em `teste` |
| o jar único `devilsden-0.2.6+1.20.1.jar` (02/12/2026, o main `4a900bc0`, o trem `6502395d`: a versão de teste com a etapa 2 do topo do Nether) | 71,7 MB (71.650.700 bytes; sha256 `78ee8aea…`; MD5 `df67addba105ca3783a39b68f7b20cd2`); os zips `DevilsDen-teste-0.2.6.zip` (71.658.287 bytes; sha256 `6a3ff42d…`) e `-minimo.zip` (71.658.153 bytes; sha256 `dbe83d22…`) em `teste` |
| o jar único `devilsden-0.2.7+1.20.1.jar` (03/12/2026, o main `5d626bc2`, o trem `afd3b9c6`: a versão de teste com as etapas 3, 4 e 5 do topo do Nether) | 71,7 MB (71.746.177 bytes; sha256 `2247edd9…`; MD5 `543724ab2a5c47633223117853858ae6`); os zips `DevilsDen-teste-0.2.7.zip` (71.753.764 bytes; sha256 `4e4377e0…`) e `-minimo.zip` (71.753.630 bytes; sha256 `e50f439c…`) em `teste` |
| o jar único `devilsden-0.2.8+1.20.1.jar` (05/12/2026, o main `17dc6382`, o trem `9a0427ff`: a versão de teste com a retexturização dos 4 mobs do Nether e as 3 criaturas novas) | 73,3 MB (73.301.848 bytes; sha256 `fb96ed71…`; MD5 `4cb2a7f02ecea5571ecad7db91d424c2`); os zips `DevilsDen-teste-0.2.8.zip` (73.309.434 bytes; sha256 `c2e1fb79…`) e `-minimo.zip` (73.309.301 bytes; sha256 `e8237b1e…`) em `teste` |
| o jar único `devilsden-0.2.9+1.20.1.jar` (05/12/2026, o main `05a83e1f`, o trem `71d3076f`: a versão de teste com os sons do ElevenLabs dos mobs do Nether e das criaturas novas) | 75,7 MB (75.678.918 bytes; sha256 `c8a86825…`; MD5 `2c8f6e4b3bde757f6c403f3d9a90b9b1`); os zips `DevilsDen-teste-0.2.9.zip` (75.686.504 bytes; sha256 `1b75241e…`) e `-minimo.zip` (75.686.371 bytes; sha256 `518a3f64…`) em `teste`; o `creditos.txt` das criaturas cobre os 291 `.ogg` (283 do ElevenLabs) |
| o jar único `devilsden-0.2.10+1.20.1.jar` (06/12/2026, o main `b8d86f44`, o trem `93f961a4`: a versão de teste com o som da morte do anjo, o pedido 31) | 75,7 MB (75.749.584 bytes; sha256 `e23847bc…`; MD5 `1e1c9452d04d6faa650405535f9c8489`); os zips `DevilsDen-teste-0.2.10.zip` (75.757.173 bytes; sha256 `97c10155…`) e `-minimo.zip` (75.757.040 bytes; sha256 `22bf22eb…`) em `teste`; o `creditos.txt` das criaturas cobre os 295 `.ogg` (287 do ElevenLabs) |
| dentro: o Carros (medido na 0.2.10, 06/12/2026) | 45,7 MB (45.657.318 bytes; era 31,7 MB em 30/10/2026: os veículos novos) |
| dentro: a Atmosfera, as Ruínas, a decoração, as criaturas, os gráficos (0.2.10, 06/12/2026) | 8,3 / 6,3 / 5,2 / 6,5 / 3,5 MB (8.304.001 / 6.333.175 / 5.237.106 / 6.456.679 / 3.526.412 bytes; as criaturas eram 6,4 MB na 0.2.9 e 4,0 MB na 0.2.8: os `.ogg` do ElevenLabs, 4 a mais na 0.2.10) |
| dentro: a terra, o núcleo (0.2.10, 06/12/2026) | 199 / 21 KB (198.504 / 21.486 bytes) |

### Os zips de teste (a fumaça; SÓ para o teste local)

O manifest com os mods da CurseForge pelo projectID e o fileID (nada deles é redistribuído) e o jar único em `overrides/mods`. A
CurseForge **recusa** o pack publicado com mod de fora dela em `overrides/mods`: o zip que sobe sai do export do app, depois da
aprovação do mod (a P1). O completo leva os 5 abaixo; o mínimo, só o Fabric API e o YOSBR. Os dois levam a pasta
`pack/config/yosbr/` do commit inteira em `overrides/config/yosbr/` (desde a P1, 22/11/2026; antes, só um `options.txt` de 2 linhas):
o `options.txt` da G3 (a versão de dados 3465 da 1.20.1, o degrau Baixo e o áudio direcional ligado), o `config/iris.properties` (o
nosso shader desligado até a escolha) e o preset do Sound Physics da S1; o YOSBR copia cada um só se falta ([[../modpack/yosbr]]).
O que o dono clica: [[04-lista-do-dono]].

| mod | projeto | arquivo | o nome do arquivo | tipo | bytes |
|---|---|---|---|---|---|
| Fabric API | 306612 | **8784061** | fabric-api-0.92.12+1.20.1.jar | Release | 2.137.232 |
| Sodium | 394468 | 6260639 | sodium-fabric-0.5.13+mc1.20.1.jar | Release | 971.552 |
| Iris Shaders | 455508 | 6258195 | iris-1.7.6+mc1.20.1.jar | Release | 2.726.899 |
| Sound Physics Remastered | 535489 | 7032237 | sound-physics-remastered-fabric-1.20.1-1.5.1.jar | Alpha | 205.569 |
| YOSBR | 374274 | 4581910 | yosbr-0.1.2.jar | Release | 17.373 |

Conferidos em 20/11 e de novo em 22/11/2026 (a P1) na própria CurseForge (a API pública do site: `www.curseforge.com/api/v1/mods/<projeto>/files/<arquivo>`);
os tamanhos batem com os jars baixados com o sim do dono para `C:\Users\pedro\.devilsden-build\cache-mods\` (o `manifesto.json`
de lá). O Sound Physics não tem arquivo Release para a 1.20.1.

### O servidor de fumaça (a prova fora do dev)

O `runClient` do dev carrega os módulos pelos source sets, não pelos jars: a prova do jar único é um servidor dedicado de
**produção**, montado só com o que já está na máquina: o Fabric Loader 0.19.5 e as bibliotecas do perfil do app da CurseForge
(o mesmo classpath que o jogador recebe), o Java 17 do app, o servidor 1.20.1 do cache do Loom e o Fabric API do cache do Gradle
(o mesmo tamanho do 8784061). A rodada A leva só o pacote e para no aviso do EULA (nada se aceita); a B soma o jar do dev e o
módulo do GameTest do Fabric API (o jar publicado do Fabric API não o traz: o script o soma do cache do Gradle, só como o arnês do
teste) e roda os GameTests no modo de teste do Fabric (o mesmo do trem). As mensagens que todo servidor novo dá na 1ª abertura (sem
o `server.properties`, sem o `eula.txt`) não contam como erro.

**O jar provado** (o conserto de 21/11/2026, da revisão independente: antes, o modo servidor reusava o `teste\` de uma montagem
anterior, mesmo de outro commit, e imprimia as travas do commit novo junto do PASSOU): é SEMPRE o montado dos jars do commit que a
trava acabou de validar, em `C:\Users\pedro\.devilsden-build\curseforge\servidor\`, com o commit no nome; tem de ser o mesmo
arquivo do `envio\`, se ele existir (senão a fumaça recusa: monte o envio de novo); e a saída diz o commit, o sha256 e o MD5 dele
junto do PASSOU. Os 3 testes de `lab/test_monta_modpack.py` falham no código de antes (o commit `bf209fae`) e passam no de agora.
Pela fila, por dentro da trava: `bash <integrador>/maquina_sozinha.sh P0 python lab/monta_modpack.py servidor --gametest`; com os
jars de um build guardado, `--build <pasta> --commit-do-build <commit>`.

| quando | o jar provado | a rodada A (só o pacote) | a rodada B (o pacote e os GameTests) |
|---|---|---|---|
| 20/11/2026, 17:23 | o de envio de 20/11, MD5 `1325e741…` (o main `afc70385`, o build `5c5cb7b0`): as cópias que as duas rodadas usaram têm esse MD5 | PASSOU: 25 s; os 7 módulos de servidor disseram "carregado" (a decoração com os 282 móveis), nenhum erro de mixin nem exceção; parou no EULA, que ficou sem aceite; o gráficos, só do cliente, fica de fora, como deve | PASSOU: 48 s; os 71 GameTests do dev, 0 falhas e 0 erros |
| 21/11/2026 | o de 21/11, MD5 `de7db999…` (o main `71ad5ffc`, o build `ffa13a91`): **intermediário** | não rodou: tirada da fila pelo integrador em 21/11/2026, porque o jar de 21/11/2026 do `71ad5ffc` (o MD5 `de7db999…`) é intermediário; o jar e a fumaça finais são da P1, depois da onda de consertos e da autoauditoria | não rodou (e o jar do dev do `ffa13a91` foi sobrescrito pelo trem seguinte, `bf90b42b`, que muda o dev) |
| 26/11/2026, 20:41 | o de teste da 0.2.1, MD5 `972832054e86299272de6d770731e075` (o main `0840f56f`, o trem `b13115b1`); o de envio da 0.2.1 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 184 GameTests, 0 falhas e 0 erros |
| 28/11/2026, 10:15 a 10:17 | o de teste da 0.2.2, MD5 `7cbd42f14ed7230448bc1d51daf33f8b` (o main `56a773b5`, o trem `08a12a1d`); o de envio da 0.2.2 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 214 GameTests, 0 falhas e 0 erros |
| 28/11/2026, 17:47 a 17:49 | o de teste da 0.2.3, MD5 `a64e2904767e928c3fa297dca9291efd` (o main `52c4ad52`, o trem `3b7b29f4`); o de envio da 0.2.3 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 214 GameTests, 0 falhas e 0 erros |
| 29/11/2026, 04:28 a 04:29 | o de teste da 0.2.4, MD5 `323e38cf9964807c56b6ee5f76020f40` (o main `823eb9d6`, o trem `76cc34f0`); o de envio da 0.2.4 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 214 GameTests, 0 falhas e 0 erros |
| 02/12/2026, 16:38 a 16:40 | o de teste da 0.2.5, MD5 `b2a1c1273351269175091d89c33c5a3c` (o main `e68873ec`, o trem `ea688939`); o de envio da 0.2.5 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 214 GameTests, 0 falhas e 0 erros |
| 02/12/2026, 21:12 a 21:13 | o de teste da 0.2.6, MD5 `df67addba105ca3783a39b68f7b20cd2` (o main `4a900bc0`, o trem `6502395d`); o de envio da 0.2.6 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 223 GameTests (os 214 de antes e 9 novos), 0 falhas e 0 erros |
| 03/12/2026, 07:39 a 07:40 | o de teste da 0.2.7, MD5 `543724ab2a5c47633223117853858ae6` (o main `5d626bc2`, o trem `afd3b9c6`); o de envio da 0.2.7 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 262 GameTests (39 a mais que na 0.2.6), 0 falhas e 0 erros |
| 05/12/2026, 11:01 a 11:03 | o de teste da 0.2.8, MD5 `4cb2a7f02ecea5571ecad7db91d424c2` (o main `17dc6382`, o trem `9a0427ff`); o de envio da 0.2.8 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 300 GameTests (38 a mais que na 0.2.7), 0 falhas e 0 erros |
| 05/12/2026, 22:44 a 22:46 | o de teste da 0.2.9, MD5 `2c8f6e4b3bde757f6c403f3d9a90b9b1` (o main `05a83e1f`, o trem `71d3076f`); o de envio da 0.2.9 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 300 GameTests, 0 falhas e 0 erros |
| 06/12/2026, 17:47 a 17:49 | o de teste da 0.2.10, MD5 `1e1c9452d04d6faa650405535f9c8489` (o main `b8d86f44`, o trem `93f961a4`); o de envio da 0.2.10 não existe | PASSOU: os 7 módulos de servidor disseram "carregado", 0 erros no log; parou no EULA, sem aceite | PASSOU: os 300 GameTests, 0 falhas e 0 erros (a saída em `C:\Users\pedro\.devilsden-build\curseforge\fumaca-0210.out`) |

O log da última fumaça: `C:\Users\pedro\.devilsden-build\curseforge\fumaca-servidor.log`; as pastas de cada rodada em
`C:\Users\pedro\.devilsden-build\fumaca-servidor\`.

## Versão nova

1. O build inteiro pelo trem (o integrador). Para mudar a versão, o `mod_version` do `mods/gradle.properties` (a família build).
2. `python lab/monta_modpack.py confere`, depois `teste` e, com o portão dos sons aberto, `envio`.
3. A fumaça pela fila (`servidor --gametest`): ela prova o jar do commit validado e confere que é o mesmo arquivo do de envio.
4. O dono sobe o jar no projeto de mod com o changelog ([[04-lista-do-dono]]).
5. Depois da aprovação do mod, o pack no app (o export) e o envio dele: duas filas por versão, o mod primeiro. O zip exportado se
   confere com `python lab/monta_modpack.py confere-export <zip> --projeto-do-mod <ID>`.
6. Atualizar [[00-curseforge]] e o catálogo ([[../modpack/00-catalogo]]).

## O que ficou para trás (30/10 a 05/11/2026)

O script de 30/10 punha os 6 mods de então em `overrides/mods` e o Fabric API 9295874 (o da 26.3) no manifest. Os zips
`DevilsDen-1.0.0-alpha.zip`, `-1.0.1-alpha.zip` e `-1.0.2-alpha.zip` (na mesma pasta) **não servem para subir**.

Vizinhos: [[00-curseforge]] · [[02-pagina-e-texto]] · [[03-o-projeto-de-mod]] · [[04-lista-do-dono]]   Origem: [[curseforge-modpack]]
