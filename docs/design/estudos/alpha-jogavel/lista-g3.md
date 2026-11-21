# A lista da G3: o menu "Qualidade gráfica" (os 5 degraus, a 1ª abertura, as pontes, a entrega do shader, os padrões)

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente G3 (anel 2; o pedido 4, os gráficos): o botão e a tela "Qualidade gráfica", os 5 degraus (Mínimo a Ultra) com o que cada um muda e o critério, o "Personalizado", a simulação e a distância das criaturas fixas, a 1ª abertura com a sugestão pela placa e o "use fones", as pontes do Sodium e do Iris, a entrega do `DevilsDenShaders.zip` no `preLaunch` com o hash, os padrões pelo YOSBR, o comando `ddc graficos`, as provas (os testes, o FPS das 3 cenas × 5 degraus, a 1ª abertura numa pasta nova, a troca de versão do shader) e os docs; o pedido é o `pedidos/G3.md`, o plano, a 2.4 do `plano.md`

> O que está aqui é **PROPOSTA do agente** (os nomes, os textos da tela, os critérios, os números de partida), salvo as palavras do dono
> ("o jogador consiga configurar a qualidade dos gráficos que ele quer dentro do jogo, do mais realista ao mais básico", como "qualquer
> jogo que você baixa hoje na Steam", `docs/design/03-alpha-jogavel.md:91-94`) e as regras dele: o terror é igual para todos (a simulação,
> a distância das criaturas e a noite não mudam com o degrau; Q44 e Q49, `plano.md:1300-1301`), o brilho nunca passa de 1, nenhuma
> restrição que ele não deu. Os valores dos degraus são os de partida da 2.4 do plano; a medida na 680M acerta.

## 1. Os degraus (a tabela da 2.4; o `Degrau` do `mods/graficos`)

| | Mínimo | Baixo | Médio | Alto | Ultra |
|---|---|---|---|---|---|
| o shader (o perfil da G1 no `shaders.properties`) | desligado (só o Sodium) | `BAIXO` | `MEDIO` | `ALTO` | `ULTRA` (a sombra dos BEs: os veículos) |
| a distância de desenho (chunks) | 6 | 8 | 10 | 12 | 16 |
| os gráficos / as partículas / as nuvens | Rápidos / mínimas / não | Detalhados / reduzidas / rápidas | Detalhados / todas / rápidas | Detalhados / todas / detalhadas | idem |
| as sombras das entidades / a transição de biomas | não / 0 | não / 1 | sim / 2 | sim / 2 | sim / 3 |
| o Sodium: a chuva / as folhas / a vinheta | rápida / rápidas / não | detalhada / rápidas / sim | detalhada / detalhadas / sim | idem | idem |
| o `Desenho`: os veículos / os aviões / os fios (blocos) | 64 / 128 / 64 | 96 / 160 / 96 | 128 / 256 / 128 | 128 / 256 / 128 | 160 / 256 / 256 |
| o fator: veículo / avião / fios / cancela | 0,5 / 0,5 / 0,5 / 0,5 | 0,75 / 0,625 / 0,75 / 0,75 | 1 / 1 / 1 / 1 | 1 / 1 / 1 / 1 | 1,25 / 1 / 2 / 1,25 |
| **fixos em todos** (o degrau nunca os toca) | a distância de simulação, a distância das entidades, o brilho, o mipmap, o VSync e o teto de FPS | | | | |

- **A cancela** não está na tabela do plano (o `Desenho` diz "fica com a G3"): segue o fator dos veículos (PROPOSTA; 48 a 120 blocos).
- **O Mínimo não desce de 6 chunks** (FATO, `ChunkMap.java:1390`: o servidor só manda uma entidade até `viewDistance × 16` blocos, e no mundo
  de um jogador a `viewDistance` é a distância de desenho do cliente, `IntegratedServer.java:96-100`): com 6, a criatura continua vista a
  96 blocos (`Visao.DISTANCIA`, a V0), como nos outros degraus.
- **Os gráficos nunca Fabulosos** (o Iris os recusa com shader). O mipmap fica de fora (o jogo só o aplica ao sair da tela de vídeo,
  `VideoSettingsScreen.java:119-124`; recarregar as texturas a cada degrau não vale o ganho).

## 2. O mod e a tela

| id | o quê | o onde | o critério |
|---|---|---|---|
| G3.1 | o botão "Qualidade gráfica..." na tela de opções (a do título e a da pausa) | `BotaoNasOpcoes` (o `ScreenEvents.AFTER_INIT` e o `Screens.getButtons` da Fabric API 0.92.12; nenhum mixin) | na linha do "Concluído": o nosso à esquerda (150) e o "Concluído" à direita (150); nada sobreposto; abre a tela |
| G3.2 | a tela "Qualidade gráfica": os 5 degraus em botões grandes, o atual marcado, o FPS do momento, "Mais opções de vídeo..." (a tela do Sodium; sem ele, a do jogo), "Ajustes finos do shader..." (a do Iris; sem ele, apagado) e "Concluído" | `TelaQualidadeGrafica` | o degrau aplica sem reiniciar; "Aplicando..." enquanto o Iris recompila; o Ultra com o aviso "pede placa forte"; a frase "a noite e as criaturas são iguais em todos os degraus" |
| G3.3 | o "Personalizado" | `EstadoAtual` (as opções do jogo, as do Sodium, o shader ligado e o pacote, as opções do shader lidas do `.zip.txt` contra as gravadas na escolha) | mexeu à mão numa opção do degrau → "Personalizado (a partir de X)"; voltou ao valor → X de novo |
| G3.4 | a escolha guardada | `config/devilsden/graficos.json` (o degrau, as opções do shader depois da escolha, a data) | na abertura, o `Desenho` volta ao fator do degrau guardado; sem o arquivo, todos 1,0 (o jogo de teste das outras frentes não muda) |
| G3.5 | o comando de cliente (a raiz `ddc`, nunca a `dd`) | `ComandoGraficos`: `ddc graficos` (o estado), `ddc graficos degrau <mínimo...ultra>`, `ddc graficos tela`, `ddc graficos primeira` | o mesmo caminho do botão; o roteiro o chama pelo `comando` (a Fabric intercepta o `sendCommand`) |

## 3. O aplicar

| id | o quê | o onde | o critério |
|---|---|---|---|
| G3.6 | as opções do jogo | `AplicaDegrau` | o `allChanged()` à mão quando os gráficos mudam (o `set` não o chama, `Options.java:182-195`); o `save()`; nenhuma opção fora da faixa (o `OptionInstance.set` a recusaria) |
| G3.7 | o Sodium | `PonteSodium` (só com o `isModLoaded("sodium")`) | a chuva, as folhas e a vinheta; o `writeToDisk`; a configuração só de leitura (o `IllegalStateException`) capturada e avisada na tela, sem cair |
| G3.8 | o Iris | `PonteIris` (só com o `isModLoaded("iris")`) | o perfil escrito no `shaderpacks/DevilsDenShaders.zip.txt` (só as chaves do perfil; as outras do jogador ficam); o pacote apontado para o nosso (`IrisConfig.setShaderPackName`, o código interno do 1.7.6); o `setShadersEnabledAndApply` (grava e recarrega); o Mínimo desliga |
| G3.9 | o `Desenho` | `AplicaDegrau` | `Desenho.definir` dos 4 tipos pelo fator da tabela |
| G3.10 | o terror igual | o `Degrau` e o `AplicaDegrau` | nenhum degrau escreve a simulação, a distância das entidades nem o brilho (o teste lê o código); a noite é a da G1 (o alvo medido) |

## 4. A 1ª abertura

| id | o quê | o onde | o critério |
|---|---|---|---|
| G3.11 | sem o `graficos.json`, a tela "Escolha a qualidade gráfica" sobre o título (depois da tela de carregar) | `PrimeiraAbertura` e `TelaPrimeiraAbertura` | não fecha com o Esc (a escolha é um clique); o log diz a placa e a sugestão |
| G3.12 | a sugestão pela placa | `SugestaoDaPlaca` (pura; o `GlUtil.getRenderer()` e o `getVendor()`) | a integrada sugere Baixo, a dedicada Alto, a de software Mínimo; **a 680M diz "AMD Radeon(TM) Graphics"** (MEDIDO: o `latest.log` das rodadas da G0, 20/11/2026) → Baixo, com o FPS medido no texto |
| G3.13 | "use fones" e o áudio direcional | `TelaPrimeiraAbertura` | o texto e o botão do áudio direcional (ligado pelo padrão do YOSBR); a escolha grava os dois |
| G3.14 | até a escolha, sem shader | o `iris.properties` do YOSBR (`enableShaders=false`) e o `preLaunch` (nunca liga o shader) | a 1ª abertura numa pasta nova abre sem shader; depois da escolha, o degrau inteiro |

## 5. A entrega do shader

| id | o quê | o onde | o critério |
|---|---|---|---|
| G3.15 | o `DevilsDenShaders.zip` montado da pasta da G1 dentro do jar | `mods/graficos/build.gradle` (a família build, à parte do `modCompileOnly`): um `Zip` reprodutível de `pack/shaderpacks/DevilsDenShaders/` no `processClientResources` | o jar traz `devilsden_graficos/DevilsDenShaders.zip`; o mesmo conteúdo dá o mesmo zip (o hash só muda quando o shader muda) |
| G3.16 | a cópia no `preLaunch` (antes do jogo e do Iris) | `EntregaDoShader` (pura) e `EntregaNoPreLaunch` | copia se falta; **regrava se o SHA-256 difere**; igual, não toca; a troca pelo arquivo temporário e o `move` atômico; **o `DevilsDenShaders.zip.txt` nunca é tocado**; o zip do jar sem `shaders/` não se copia; nenhum erro derruba o jogo |
| G3.17 | o pacote configurado existe? | `PropriedadesDoIris` (pura) | o `shaderPack` que não existe em `shaderpacks/` (nem zip nem pasta) ou que falta passa a ser o nosso, com o `enableShaders=false` se ainda não há escolha; sem o `iris.properties` (sem o YOSBR) e com o Iris, nasce com o nosso, `enableShaders=false` e `disableUpdateMessage=true`; o pacote que existe (o Photon, a pasta da G1) não se toca |

## 6. Os padrões pelo YOSBR (`pack/config/yosbr/`)

| id | o quê | o critério |
|---|---|---|
| G3.18 | `options.txt` | `version:3465` (a versão de dados do 1.20.1: sem ela o conversor roda desde a 0), as opções do jogo do degrau Baixo (o padrão até a escolha) e `directionalAudio:true`; nenhum brilho acima de 1; nada da simulação |
| G3.19 | `config/iris.properties` | `shaderPack=DevilsDenShaders.zip`, `enableShaders=false` (até a escolha), `disableUpdateMessage=true` |

A configuração do Sound Physics (a S1) não se toca. **A prova do YOSBR de verdade fica para a instalação limpa da P1** (o jogo de teste não o
tem; a G3 não mexe no `mods/dev/build.gradle`): na rodada da pasta nova, a cópia do YOSBR é feita à mão, como ele faz (só o que falta).

## 7. As provas

| id | o quê | o critério |
|---|---|---|
| G3.20 | JUnit (a vaga leve, `:graficos:test --tests`) | `DegrauTest`: a tabela válida (os 5, em ordem, a distância de 6 a 16 e nunca menos que 6, nunca o Fabuloso, os fatores da 2.4); `TerrorIgualTest`: a simulação, as entidades e o brilho fora do aplicar (o teste lê o código); `PadroesDoYosbrTest`: o `options.txt` e o `iris.properties` válidos, o brilho ≤ 1; `EntregaDoShaderTest`: copia, regrava pelo hash, não toca o igual, o `.zip.txt` intacto; `PropriedadesDoIrisTest`; `PerfisDoShaderTest`: os 4 perfis existem no `shaders.properties` da G1 e viram as chaves certas; `SugestaoDaPlacaTest`; `PreferenciasTest` |
| G3.21 | **o FPS dos degraus** (o roteiro `alpha-g3-degraus`, com a trava `maquina-sozinha`; o Sodium e o Iris pela chave da G0; o `options.txt` da base da E1: a tela cheia de 1.920 × 1.200) | as 3 cenas da E1 × os 5 degraus, 60 s livre e 60 s como o jogador, na 680M; cada degrau aplicado pelo `ddc graficos degrau` **sem reiniciar** (a prova do "aplica sem reiniciar"); o FPS cai do Mínimo ao Ultra; anotado contra o Sodium e o Photon cru da G0 |
| G3.22 | as fotos lado a lado | a prancha `g3-degraus.jpg` (as 3 cenas × os 5 degraus) e a luminância da rua à meia-noite em cada degrau, no brilho 0,5 (a noite igual é a G1: só se anota) |
| G3.23 | **a 1ª abertura numa pasta de jogo nova** (o `run/` vazio, só a cópia do YOSBR) | o log: o zip copiado no `preLaunch`, a tela da 1ª abertura com a placa e a sugestão, sem shader até a escolha; a escolha pelo comando grava o `graficos.json`, liga o perfil e o `Desenho` |
| G3.24 | **a troca de versão do shader** | numa pasta com um `DevilsDenShaders.zip` de outra versão e um `.zip.txt` conhecido: depois da abertura, o zip é o do jar (o SHA-256 igual) e o `.zip.txt` byte a byte o mesmo; a 2ª abertura não regrava |
| G3.25 | o log | nenhum ERROR do nosso mod, nenhuma exceção do Sodium ou do Iris, nenhum erro de mixin, nenhum "Invalid rotation" nem "Failed to load model" |

## 8. Os docs e a passagem

- O doc 24 (`docs/arquitetura/24-os-graficos.md`): a seção do menu (os degraus, a tela, a 1ª abertura, a entrega, os padrões, o FPS medido).
- O `python lab/t_docs.py` passa. As linhas do mapa, das lições e da memória vão na passagem ao integrador.

## 9. Os contratos (o que cruza outras frentes)

- **A G1** (o shader): os nomes dos perfis `BAIXO`, `MEDIO`, `ALTO`, `ULTRA` (o `PerfisDoShaderTest` os confere na pasta dela); a noite pelo alvo
  medido é dela.
- **A P1** (o pacote): o YOSBR, o Sodium e o Iris no manifesto; o `pack/config/yosbr/` no `overrides`; a prova do YOSBR na instalação limpa.
- **A G0b** (os veículos com o Iris): o `CarroRenderer` é dela; a G3 só escreve o fator do `Desenho`.
- **A V5** (o diretor da noite): a criatura só tiquetea nos chunks dentro da distância de desenho E da de simulação (`DistanceManager.java:500-501`,
  `ServerLevel.java:374`): no Mínimo (6 chunks), a que se afastar além de 96 blocos para; nos outros, anda até 8 a 12 chunks. Dentro dos 96
  blocos (o nascer a 24-64, a vista a 96), igual em todos. A pergunta vai ao integrador (fixar a simulação em 6 em todos os degraus, ou deixar).

## 10. O julgamento (21/11/2026, ~10:45)

| id | o resultado |
|---|---|
| G3.1 | ✔ o botão "Graphics Quality..." / "Qualidade gráfica..." ao lado do "Concluído" (a foto da tela de opções, `g3-telas.jpg`); nenhum mixin |
| G3.2 | ✔ a tela: os 5 degraus, o atual marcado (» Low «), o FPS do momento, "Mais opções de vídeo..." e "Ajustes finos do shader..." (as fotos); o aplicar sem reiniciar (o log: 4 trocas de cada degrau por rodada) |
| G3.3 | ✔ o "Personalizado": a distância mexida à mão (10) → "PERSONALIZADO: distância 10" e "Custom (based on Low)"; o Baixo de novo → "» Low «" |
| G3.4 | ✔ o `graficos.json` gravado na escolha; na abertura, o `Desenho` volta ao do degrau guardado (o log "o degrau guardado: minimo") |
| G3.5 | ✔ o `ddc graficos` (estado, degrau, tela, primeira, opcoes) pelo passo `comando` do roteiro |
| G3.6 a G3.9 | ✔ as opções do jogo, o Sodium, o Iris (o perfil no `.zip.txt`, 19 opções no BAIXO) e o `Desenho` (0,75 / 0,625 / 0,75 / 0,75 no Baixo; 0,5 no Mínimo) no log de cada troca; o "só leitura" do Sodium e o código interno que mudar viram aviso (não exercitados no jogo: a 0.5.13 e o 1.7.6 do cache não os dão) |
| G3.10 | ✔ a simulação (12), as entidades (1,0) e o brilho (0,5) iguais em todas as 30 medidas e no estado; o `TerrorIgualTest` |
| G3.11 a G3.14 | ✔ a 1ª abertura numa pasta nova: a tela sobre o título (a 3ª rodada; nas duas primeiras, a tela de acessibilidade do jogo vinha antes), a placa "AMD Radeon(TM) Graphics" INTEGRADA → o Baixo, o "use fones" com o áudio direcional ligado, o shader desligado até a escolha |
| G3.15 a G3.17 | ✔ o zip no jar (o SHA-256 `3599704e...`, o mesmo nas 3 rodadas: reprodutível); COPIADO na pasta nova, REGRAVADO na troca, IGUAL na 2ª abertura; o `.zip.txt` byte a byte o mesmo; o `iris.properties` NADA (o do YOSBR já aponta o nosso) |
| G3.18, G3.19 | ✔ os padrões (o `PadroesDoYosbrTest`); a cópia à mão na pasta nova abriu sem o conversor; ⏳ o YOSBR de verdade na instalação limpa da P1 |
| G3.20 | ✔ 30 de 30 na vaga leve (8 classes) |
| G3.21 | ✔ com ressalva: as 3 cenas × 5 degraus, livre e jogador, com a máquina sozinha, **na janela de 1.920 × 1.175** (a tela cheia não pegou nesta manhã; a 1ª rodada, 854 × 480, também guardada): o FPS cai do Mínimo ao Ultra (o livre na avenida 444 / 47 / 33 / 30 / 18); ⏳ refazer na tela cheia com a sessão do dono aberta |
| G3.22 | ✔ a prancha `g3-degraus.jpg`; a noite: o Baixo +2,2% contra o Mínimo, o Médio +7,5%, o Alto +8,1%, o Ultra +12,0% (o alvo é da G1) |
| G3.23 | ✔ (as 3 rodadas da pasta nova; o log e as fotos) |
| G3.24 | ✔ a troca (REGRAVADO; o zip igual ao do jar; o `.zip.txt` intacto) e a 2ª abertura (IGUAL) |
| G3.25 | ✔ nenhum ERROR do `devilsden_graficos`, nenhuma exceção do Sodium ou do Iris nas 7 rodadas; só o Realms do dev (o de sempre) e as linhas INFO do pré-processador do Iris (o shader da G1; o Photon cru da G0 também as dá) |
