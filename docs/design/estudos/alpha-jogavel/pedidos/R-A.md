# Pedido da frente R-A: a reserva da Alpha

atualizado: 19/11/2026
cobre: o pedido pronto da R-A (anel 1; todos os pedidos): a R-A1 do integrador (os cascos, o registro, os GameTests vazios, os contratos do núcleo, as mensagens ao dono) e a R-A2 de um agente limpo (os ganchos da decoração, do Carros e dos desenhistas); os fatos com o caminho:linha, os passos, as famílias, os contratos, as provas, o pronto quando, o alvo e o teto, e as regras do pedido comum que valem aqui

> O integrador faz a R-A1 ele mesmo (~1 h) e cola este arquivo num subagente novo de contexto limpo para a R-A2, trocando `<HASH>` pelo
> hash do commit da R-A1. O plano é `docs/design/estudos/alpha-jogavel/plano.md`; o pedido comum canônico é a seção 3.0 dele.

## 1. As regras que valem aqui (do pedido comum; o canônico é o `plano.md` 3.0)

1. **Quem e o que ler.** Você é o subagente de UM pacote desta frente do projeto Devils Den: um modpack de Minecraft 1.20.1, Fabric, nomes
   Mojmap. Escreva sempre em português. Leia o `CLAUDE.md` da raiz, o pedido do dono inteiro (`docs/design/03-alpha-jogavel.md`) e este
   pedido. Os fatos de que você precisa estão na seção 3, com o caminho:linha; abra um relatório só pela seção que a seção 12 cita, e só se
   precisar; o contexto do pacote fica abaixo de ~250 mil tokens. Nunca leia nem liste `_Produtor de Conteúdo LinkedIn/`; nunca imprima
   `*.env`; a lore (`docs/lore/`) é intocável; o `lab/video/` é da sessão de vídeo e só se lê.
2. **Do começo ao fim do pacote** você cria, verifica e julga; as ressalvas do integrador voltam a você pelo SendMessage.
3. **O ramo.** O worktree sai do main em `<HASH>`, fora do OneDrive (`C:\Users\pedro\.devilsden-build\wt-alpha-ra2`), sem `docs/design/fotos`
   e sem `docs/video`. Só as famílias da seção 5, cada uma com a trava `vagas/familia-<nome>`. Nenhum commit no main; o WIP commitado a cada
   passo; o `DEVILSDEN_BUILD` próprio.
4. **A API** nunca vem da memória do modelo: o MCP `mcmodding` com `minecraft_version` 1.20.1 e o código do jogo (`python lab/fonte_mc.py
   Classe --linhas A-B` ou `--busca texto`). O compilador decide.
5. **O build.** Na vaga leve, só `gradlew.bat :<mod>:test --tests <Classe>` das classes mudadas; o build inteiro só pelo trem, e nunca uma vaga
   leve durante o build do trem. Nenhum teste afirma tempo. Nenhuma dependência nova: o build é `--offline`.
6. **O custo** em M eq (1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem uma vez pelo `message.id`); o custo da
   transcrição a cada passo; no teto, o ponto seguro (o WIP commitado e a passagem).
7. **As digitais.** Nenhuma geração do mundo muda: o comportamento de hoje é o padrão de todo gancho; a prova é o build inteiro do 1º trem
   verde sem mudar nenhuma constante de digital. Os sais e os canais novos pelo grep e pelo `SaisTest`.
8. **As regras do dono** valem em toda linha (o `plano.md` 3.0 item 8); nenhuma restrição que o dono não deu.
9. **Nenhum corte calado**; os docs da família e as linhas do `00-mapa.md` ao integrador; o `python lab/t_docs.py` passa; o fim com o
   julgamento, o custo e a passagem.

## 2. O que o dono pediu

"já começar a fase de implementação e não se preocupar com a cota de tokens, porque eu quero que isso seja realizado, feito e finalizado o
mais rápido possível" (`docs/design/03-alpha-jogavel.md:105-107`). A R-A é o encaixe que deixa as 23 outras frentes rodarem em paralelo sem
brigar pelos arquivos quentes.

## 3. O que existe (FATO, conferido em 19/11/2026)

- O molde de mod novo: `lab/mod-teste/` (`docs/arquitetura/02-anatomia-de-um-mod.md`); os 9 lugares de um mod novo [lev-entidades §7.1]: o
  `include` em `mods/settings.gradle` (hoje: nucleo, terra, atmosfera, ruinas, carros, decoracao, dev); o `build.gradle` e o `fabric.mod.json`
  do mod (o Gradle no Temurin 25, o mod no Java 17: a lição gradle-no-25-mod-no-17); o `mods/dev/build.gradle` (a dependência e o grupo no
  `loom.mods`); o `depends` do `fabric.mod.json` do dev; a lista do `SaisTest` (`SaisTest.java:35`); a `MODS` do `lab/monta_modpack.py:18`
  e o doc 04 / o `00-mapa.md` (estes três ficam para depois da Q8).
- O dev só tem as execuções `client` e `server` (`mods/dev/build.gradle:69-77`) e carrega os módulos pelos source sets (`:36-67`); os pontos de
  entrada do dev ficam no `mods/dev/src/main/resources/fabric.mod.json:12`; o GameTest se registra no ponto de entrada `fabric-gametest`
  (`net/fabricmc/fabric/impl/gametest/FabricGameTestModInitializer.java:31`, pelo `python lab/fonte_mc.py --busca fabric-gametest`).
- `mods/gradle.properties:8-9` (`-Xmx2G`, `org.gradle.parallel=true`), `:19` (`mod_version=0.1.0`).
- A decoração (`mods/decoracao/src/main/java/com/devilsden/decoracao/`): o registro dá UM som por bloco, pela ferramenta (`BlocosDaDecoracao.java:38-40`); a
  classe sai do `m.duplo()` ANTES do `m.guardado()` (`:43-44`: o móvel de dois blocos não guarda); o tipo da ficha sai do `Mobilia::guardado`
  (`:56`); o `BlocosDaDecoracaoTest.java:52-53` amarra a madeira do Java à tag do machado, não ao som (fica igual). A ficha
  (`bloco/GuardadoBlockEntity.java`): 27 lugares fixos (`:29`, `:73-74`), o `ChestMenu.threeRows` (`:94`), o `isOwnContainer` só para o
  `ChestMenu` (`:46-47`), o som do barril (`:33`, `:38`). Os GUARDADOS: `Mobilia.java:376-384` (14 no conjunto, 19 com os das frentes).
- Os desenhistas: `CarroRenderer.java:56-57` (a distância dos veículos, 128; o avião 256), o `CancelaRenderer` (96), o `FiosRenderer` (128 e 256).
- A Atmosfera manda pacote ao cliente pelo `ServerPlayNetworking.send` (`Eventos.java:309`): o molde do `Medo`.
- A porta da CurseForge de 30/10/2026 está fora do main: o `CLAUDE.md`, o `docs/arquitetura/00-mapa.md` e o `lab/t_docs.py` modificados; o
  `docs/curseforge/` e o `lab/monta_modpack.py` fora do Git (o `git status` de 19/11). A sessão que a fez não é conhecida (a Q8).

## 4. O que entra

### R-A1 (o integrador, ~1 h; NÃO toca os 5 arquivos da porta da CurseForge)
1. **Os cascos** de `mods/criaturas` (`devilsden_criaturas`, "Devils Den: Criaturas", depende do núcleo e da Terra; o `main` e o `client`) e de
   `mods/graficos` (`devilsden_graficos`, "Devils Den: Gráficos", só cliente, depende do núcleo), do molde; o `include`; a dependência e o grupo
   no `mods/dev/build.gradle`; o `depends` do dev; a lista do `SaisTest`.
2. **O GameTest:** a execução `gametest` no `mods/dev/build.gradle` (o `-Dfabric-api.gametest`, ao lado da `server`); **uma classe de GameTest
   vazia por frente** (`GameTestsV0`, `GameTestsV4`, `GameTestsV5`, `GameTestsL1`, `GameTestsL2`, `GameTestsL3`) registrada no `fabric-gametest`
   do `fabric.mod.json` do dev, para nenhuma frente mexer nele depois.
3. **As raízes do `/dd`** no `DevilsDenDev`: `/dd criatura`, `/dd loot` (o `ComandosLoot` da L0 e as classes vazias `ComandosLootMoveis` (L1),
   `ComandosLootVeiculos` (L2) e `ComandosLootRuinas` (L3)), `/dd som`, `/dd graficos`.
4. **Os contratos do núcleo:** o `Medo` (o nível de 0 a 1 no cliente, com o decaimento; o pacote do servidor ao cliente; o receptor no cliente
   do núcleo; quem escreve é o diretor da V5, pelo servidor; quem lê é a S2; ninguém mais) e o `Desenho` (o fator da distância de desenho dos
   BERs, 1,0); o `som/Material` (o enum da tabela da [pesq-som §7.5], mais o `METAL_AGUDO`, o METAL de hoje) e o `som/SonsDosMateriais` (o
   abrir e o fechar por material; hoje o barril).
5. **Os nomes:** os ids, os sais e os canais novos (o grep e o `SaisTest`); os mundos `teste_alpha_<id>` e `medida_alpha_<id>_<n>`; as travas
   das famílias da 4.1 do plano.
6. **O commit no main**, com os relatórios, o plano, as críticas e os pedidos desta pasta; o hash nos pedidos.
7. **A mensagem 1 ao dono** (o `plano.md` 5.1), com o custo, o calendário e as Q1 a Q9; a lista dos downloads da Q1 com o nome, a fonte, o
   tamanho e a licença de cada um. Depois, a mensagem 2 (5.2 a 5.4).
8. **Depois da resposta da Q8:** os docs 21 a 24 (as criaturas, o loot, o som, os gráficos) com as linhas no `00-mapa.md` e no `lab/t_docs.py`; o
   catálogo `docs/modpack/00-catalogo.md` pelo medido (o zip de 30/10: 6 mods e a Fabric API).

### R-A2 (um agente de contexto limpo, ~2-3 h, em paralelo à V0)
1. **Na decoração:** o `MateriaisDaMobilia` (o material de cada móvel e de cada variante; hoje: o `madeira()` dá MADEIRA, senão METAL_AGUDO) e o
   `GuardaDaMobilia` (o jeito de guardar: NADA, GUARDADO com o número de lugares, VASCULHAR, CAMA; e o papel: COMIDA, ROUPA, ARMA, GERAL,
   REMÉDIO; hoje os 19 guardados com 27 e o resto NADA).
2. **O registro passa a ler os dois:** o som pelo `MateriaisDaMobilia`; **a escolha da classe e do tipo da ficha pelo `GuardaDaMobilia`** (os de
   dois blocos que guardam passam a ser possíveis; hoje nenhum); a ferramenta e a dureza ainda pelo `madeira()`.
3. **O `getSoundType(BlockState)` no `BlocoMovel`** (as classes `bloco/BlocoMovel*.java`), lendo o `MateriaisDaMobilia` pelo estado (a S0 enche
   as variantes).
4. **A ficha lê o tamanho** do `GuardaDaMobilia` no `getContainerSize` e no `load` (hoje 27 para todos); o menu e o `isOwnContainer` ficam
   como estão (são da L1).
5. **Nos desenhistas:** o `CarroRenderer`, o `CancelaRenderer` e o `FiosRenderer` passam a distância pelo `Desenho.distancia(Tipo, blocos)`
   (o contrato como ficou na R-A1: um fator por tipo, `VEICULO`, `AVIAO`, `FIOS`, `CANCELA`, todos em 1,0; o `LEIA.md` desta pasta).
6. A nota do que mudou no doc 14 (a decoração) e no 09 (o Carros), pelo trem.

## 5. Os arquivos e as famílias (a trava)

- R-A1: **dev** (`DevilsDenDev`, `mods/dev/build.gradle`, o `fabric.mod.json` do dev, o `SaisTest`), **build** (`mods/settings.gradle`), **N**
  (`Medo`, `Desenho`, `som/Material`, `som/SonsDosMateriais`), os cascos `mods/criaturas` e `mods/graficos`, os docs desta pasta.
- R-A2: **D-r** (`Mobilia`, `BlocosDaDecoracao`, `BlocoMovel*`), **D-gu** (`GuardaDaMobilia`, criado aqui), **D-ma** (`MateriaisDaMobilia`,
  criado aqui), o `GuardadoBlockEntity` só no tamanho, **rend** (os três desenhistas, só o gancho).
- **Não muda:** o `Arquiteto`, a `Construcao`, o `Mobiliar`, o `TipoDeCarro`, os mixins da Atmosfera; os 5 arquivos da porta da CurseForge
  até a Q8.

## 6. Os contratos

- O `Medo`: a V5 escreve pelo pacote; a S2 lê. O `Desenho`: a G3 escreve o fator de cada tipo pelo degrau (`Desenho.definir(Tipo, f)`). O `Material` e o `SonsDosMateriais`: a S0 enche; a L1
  e a L2 chamam no abrir.
- O `GuardaDaMobilia`: a L1 muda os valores (os novos guardados, o vasculhar, as camas); o `MateriaisDaMobilia`: a S0 o gera.
- As classes de GameTest e de comando vazias: cada frente escreve só na sua.

## 7. As provas

- A R-A1: a compilação dos mods tocados (`gradlew.bat build -x test`, ~2 min); o `python lab/t_docs.py`.
- A R-A2: os testes da decoração (`:decoracao:test --tests BlocosDaDecoracaoTest`, `GuardadosTest`) na vaga leve; as digitais exatas pelo 1º
  trem (o build inteiro verde sem mudar constante).

## 8. As digitais

Nenhuma geração muda; todo gancho começa com o comportamento de hoje. Se uma digital andar, é defeito da R-A2.

## 9. Os riscos

O gancho que muda o comportamento sem querer (o som, a classe, o tamanho): o build inteiro e os testes da decoração pegam; a porta da
CurseForge de outra sessão (a R-A1 não a toca até a Q8).

## 10. O custo e os pacotes

Alvo 22, teto 35 M eq (a R-A1 ~8 a 10; a R-A2 ~10 a 15); ~3 a 5 h; nenhum build próprio (a R-A2 vai no 1º trem, o expresso). 2 pacotes: a R-A1
(o integrador) e a R-A2 (um agente limpo, depois do commit da R-A1).

## 11. Pronto quando

A R-A1 no main com o hash nos pedidos; a mensagem 1 enviada; a R-A2 no 1º trem verde, com as digitais exatas; os docs 21 a 24 depois da Q8.

## 12. Ler só se precisar

[lev-entidades §7.1] (os 9 lugares); [lev-processo §3] (as famílias); [pesq-som §7.5] (a tabela dos materiais); `docs/arquitetura/02-anatomia-de-um-mod.md`.
