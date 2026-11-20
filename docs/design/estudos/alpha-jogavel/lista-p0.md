# A lista da P0: o pacote consertado, a fumaça e o projeto de mod

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente P0 (a publicação, 1ª parte): cada item do pacote, do jar único, da fumaça, do projeto de mod na CurseForge e da página, com o critério que o prova; o que depende do dono (a Q15, a Q4, o sim do envio) e o que fica para a P1

> O que está aqui é **PROPOSTA do agente**, salvo as palavras do dono: "preparar o projeto do mod" (20/11/2026, ~14:30); a Q3 (um projeto
> de mod só; o agente prepara, o dono envia com o sim); a Q8 ("Pode": a porta da CurseForge commitada no main `afc70385`). **Nada se envia,
> nada se publica:** o envio é do dono, na hora, com o sim dele. Os IDs da CurseForge foram conferidos de novo em 20/11/2026 na própria
> CurseForge (a API pública do site, `www.curseforge.com/api/v1/mods/<projeto>/files/<arquivo>`).

## 1. O pacote (o script `lab/monta_modpack.py`)

| id | o item | o critério (o que prova) |
|---|---|---|
| P0-1 | o Fabric API certo: o projeto 306612, o arquivo **8784061** (`fabric-api-0.92.12+1.20.1.jar`, Release, 2.137.232 bytes) | o manifest de todo zip tem o 8784061; o script recusa montar com outro; o tamanho bate com o jar do cache do Gradle que o build usa |
| P0-2 | a `MODS` com os 8 módulos: núcleo, terra, atmosfera, ruínas, carros, decoração, criaturas e gráficos; o dev nunca | o script recusa o dev; o jar único lista os 8 em `META-INF/jars/` |
| P0-3 | os jars do build verde do trem (`wt-alpha-trem-build`), copiados para uma pasta própria antes de montar | o relatório do trem mais novo com o build e o GameTest verdes; a cópia não corre durante o build inteiro (a vaga1) |
| P0-4 | **a trava do commit:** cada jar é do código do commit atual | o commit do build (o relatório do trem) sem nenhuma diferença em `mods/` até o HEAD; em cada jar, o id e a versão; cada recurso do commit idêntico byte a byte (o `fabric.mod.json` com a versão expandida); cada `.java` do commit com o `.class`; nenhum `.class` de topo sem o `.java`; nenhum jar mudado depois do fim do build. Jar velho ou de outro ramo: o script para |
| P0-5 | a versão: o jar único segue o `mod_version` do build mais `+1.20.1` (hoje 0.1.0+1.20.1) | o script lê o `mods/gradle.properties` e confere com o de cada jar; o 0.2.0 é do integrador (a família build) mais um trem |
| P0-6 | o portão dos sons (a Q15, o contrato com a V6) | o jar que vai à CurseForge só sai com o `lab/sons_da_criatura.py --portao` aberto; o de teste local sai com o aviso; com a Q15 (sim, com crédito: 20/11/2026), o "publica" na lista e o crédito na página, no changelog e no jar |

## 2. O jar único (o projeto de mod)

| id | o item | o critério |
|---|---|---|
| P0-7 | `devilsden-<versão>+1.20.1.jar`: os 8 jars dentro, no formato jar-in-jar do Fabric Loader (o mesmo do `include` do Loom), sem mudar o build | o `fabric.mod.json` de fora com o id `devilsden`, ARR, o ícone, as dependências (fabricloader >=0.19.5, minecraft ~1.20.1, java >=17, fabric-api) e a lista `jars`; o jar abre (o `testzip`); o hash é o mesmo a cada montagem (as datas fixas) |
| P0-8 | **a prova fora do dev:** um servidor dedicado de produção (o Fabric Loader 0.19.5 e as bibliotecas do app da CurseForge, o Java 17 do app, o servidor 1.20.1, o Fabric API 0.92.12) | (a) só o pacote: o log lista o `devilsden` e os 7 módulos de servidor (o gráficos é só do cliente), sem erro, até parar no aviso do EULA (nada se aceita); (b) o pacote mais o jar do dev: os 71 GameTests no modo de teste do Fabric (`-Dfabric-api.gametest`, o mesmo do trem), verdes |

## 3. A fumaça do pack de hoje (o dono importa: a Q4)

| id | o item | o critério |
|---|---|---|
| P0-9 | o zip de teste: o manifest com o Fabric API 8784061, o Sodium 6260639, o Iris 6258195, o Sound Physics 7032237 e o YOSBR 4581910 (os IDs conferidos hoje; os tamanhos batem com o cache dos mods baixados com o sim do dono); o jar único em `overrides/mods` (só o teste local: a CurseForge recusa mod de fora no pack publicado); o `config/yosbr/options.txt` | o zip abre; o manifest tem os campos do formato; o mínimo (só o Fabric API, o YOSBR e o jar) pronto ao lado, para o caso de o completo não abrir |
| P0-10 | a lista curta do dono, em linguagem de jogador | o perfil novo importado; o jogo abre; um mundo novo; o áudio direcional ligado sozinho (o YOSBR copiou); o `latest.log` sem erro; a resposta em 3 linhas |

## 4. O projeto de mod na CurseForge (o dono envia com o sim)

| id | o item | o critério |
|---|---|---|
| P0-11 | o nome, o resumo de uma frase, a descrição que diz o que o mod faz, o inglês primeiro e o português embaixo | as regras da moderação (o artigo 9000197279 e o 9000197241): o nome em inglês e único, sem o nome do jogo; o resumo curto, sem copiar a descrição; nenhuma frase falsa contra o código de hoje |
| P0-12 | a licença ARR, o avatar 400 × 400, as categorias, a classe Mods, o Fabric e o 1.20.1, o tipo do arquivo, o changelog, a dependência do Fabric API | cada campo do formulário com o valor pronto para copiar |
| P0-13 | a lista do envio: os passos um por linha, em linguagem de jogador | nenhum passo que o agente faça no site; o passo das recompensas (Rewards) desligadas (a Q15 respondida em 20/11/2026: "ElevenLabs com crédito") |

## 5. A página do pack (para a P1)

| id | o item | o critério |
|---|---|---|
| P0-14 | o texto reescrito: o inglês primeiro; sem "nenhum mob comum" nem a noite do Fear The Reaper; a criatura, o loot, "survive as many nights as you can"; os créditos (o Photon, o Sound Physics, o "elevenlabs.io" se a Q15 for sim); o aviso do Linux com o JACK | as linhas que dependem de outra frente marcadas ([G] os gráficos, [S] o som); o tamanho do Carros e a RAM pela medida (a RAM fica para a P1) |

## 6. Não entra na P0 (com o dono)

- O envio do mod e do pack: o dono, com o sim, na hora.
- O pack publicado (o 1.1.0-alpha): a P1 monta no app (o export do perfil) depois da aprovação do mod.
- A instalação limpa longa (4, 6 e 8 GB, as noites, o loot): a P1.
