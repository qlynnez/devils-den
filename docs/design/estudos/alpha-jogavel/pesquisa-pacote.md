# Pesquisa: publicar a Alpha jogável na CurseForge, com mods de terceiros e shaders

atualizado: 19/11/2026
cobre: o formato do zip da CurseForge (manifest.json, overrides, shaders, configs padrão sem atropelar o jogador), os IDs dos mods de terceiros para 1.20.1 Fabric, o teste do zip nesta máquina, o que a moderação exige e recusa, a próxima versão, e os bloqueios achados no pacote atual

> Legenda: **FATO** = lido no projeto, medido nesta máquina ou lido na web com a URL (todas as consultas em 19/11/2026).
> **PROPOSTA** = sugestão deste agente, a decidir. **não confirmado** = procurado e não achado. Relatório da frota de
> planejamento da Alpha jogável ([[../../03-alpha-jogavel]]); só leitura: nada foi mudado, baixado nem enviado.

## 0. Em uma tela

1. ⚠ **O manifest de todos os pacotes aponta para o Fabric API da 26.3** (FATO, trava de coerência, §1.1): o arquivo
   9295874 é o Fabric API 0.165.0+26.3; o 0.92.12+1.20.1 é o **8784061**. Um zip montado hoje instala o Fabric API errado.
2. **Os 6 mods próprios dentro de `overrides/mods` levam à recusa** (FATO, §1.2): só entra mod hospedado na CurseForge
   ou da lista aprovada. Saída (PROPOSTA): o nosso código vira projeto de mod na CurseForge e entra pelo manifest.
3. **O manifest tem de sair do app da CurseForge** (Share Profile → Export), não do `lab/monta_modpack.py` (FATO, §1.3).
4. **Arquivo do tipo Alpha não aparece no app**: o projeto precisa de ao menos um arquivo Release (FATO, §1.4). O nome
   do arquivo pode continuar "Alpha 1.1".
5. **A página só em português**: nome, resumo e descrição pedem o inglês primeiro (FATO, §1.5).
6. **Shaders entram pelo manifest** como projetos da classe Shaders (classe 6552, pasta `shaderpacks`; FATO, medido num
   pack publicado instalado nesta máquina, §2.3). O Complementary proíbe subir o zip direto (FATO, licença 1.8).
7. **Padrões sem atropelar o jogador**: nada de `options.txt` nem `config/iris.properties` na raiz do overrides; usar o
   YOSBR (`config/yosbr/...`, copia só o que falta) (FATO sobre o mod; PROPOSTA o uso, §2.5).
8. **IDs conferidos** de 13 projetos para 1.20.1 Fabric, 12 deles com o arquivo (§3). O Indium não é preciso hoje
   (FATO no nosso código).
9. **Teste**: o app da CurseForge está nesta máquina e já tem o Fabric 0.19.5 para 1.20.1 (FATO, §4).
10. **Versão**: 1.1.0-alpha, "Devils Den Alpha 1.1" (PROPOSTA, §6). **A ordem rápida** (§7): abrir já o projeto de mod
    na CurseForge, porque cada versão passa por duas filas de moderação (o mod, depois o pack).

## 1. Os bloqueios achados no pacote atual

### 1.1 O Fabric API do manifest é o da 26.3 (as duas versões, para o dono decidir)

- **O que o projeto diz** (FATO): `lab/monta_modpack.py:4-5` (o docstring: projeto 306612, arquivo 9295874 =
  0.92.12+1.20.1, "conferido na página da CurseForge em 30/10/2026"), `lab/monta_modpack.py:30` (o `files` com o
  fileID 9295874) e `docs/curseforge/01-o-pacote.md:16`. O manifest de dentro de
  `C:\Users\pedro\.devilsden-build\curseforge\DevilsDen-1.0.2-alpha.zip`, lido hoje, tem o mesmo 9295874.
- **O que a CurseForge diz hoje** (FATO): https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/9295874 é o
  "[26.3] Fabric API 0.165.0+26.3" (fabric-api-0.165.0+26.3.jar, só 26.3, enviado em 23/10/2026). O 0.92.12+1.20.1 é
  https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/8784061 (fabric-api-0.92.12+1.20.1.jar, enviado em
  01/09/2026, Release). O 9295874 saiu uma semana antes da conferência de 30/10: provavelmente foi lido o "arquivo mais
  novo" da página principal (inferência).
- **Consequência provável (não testada)**: o app baixa o Fabric API da 26.3 para a instância 1.20.1 e o Fabric Loader
  não abre o jogo. Vale para o 1.0.0 enviado em 30/10 e para o 1.0.1 e o 1.0.2 locais.
- A correção (8784061 no script e no doc) é de quem implementa; este relatório só aponta.

### 1.2 Os mods próprios dentro do zip

- FATO: `lab/monta_modpack.py:44-46` põe os 6 jars em `overrides/mods`; `docs/curseforge/01-o-pacote.md:23-25` já
  marcava o risco como não medido.
- FATO (Moderation Policies, modificado em 22/10/2026): mod não hospedado na CurseForge e fora da lista "Non-CurseForge
  Approved" não pode entrar em modpack. O artigo de exportação (modificado em 03/02/2026) diz que, fora das duas, o pack
  é rejeitado; a lista só aceita mod com licença MIT/GPL ou equivalente, ou com permissão escrita para o cliente e os
  packs da CurseForge, sem condição além do crédito, com o link do site oficial de download; permissão pessoal não vale.
- Os nossos mods são All-Rights-Reserved (`mods/nucleo/src/main/resources/fabric.mod.json:10`) e não têm site: a lista
  aprovada não serve. O caminho é publicar o código como projeto de mod na CurseForge (§7).
- FATO (artigo 9000197912, modificado em 13/10/2026): ao importar, o app marca os arquivos não hospedados na CurseForge
  e recomenda "CurseForge Files Only", que instalaria o pack **sem** os nossos mods; "All Files" exige marcar o risco.

### 1.3 O manifest feito por script

FATO (Moderation Policies): o modpack tem de ser criado no app da CurseForge, e edições manuais no manifest que o app
gera não são aceitas. O nosso sai de `lab/monta_modpack.py:20-37`. Diferença visível (FATO, medida): o `manifest.json`
que o app guardou na pasta de um pack publicado instalado nesta máquina traz, nos itens de `files`, também o campo
`isLocked` (§2.1); o nosso não traz. Se o campo vem do export do autor ou do app ao instalar, e se a moderação detecta
um manifest feito à mão: não confirmado.

### 1.4 O tipo do arquivo (Release, Beta, Alpha)

FATO: o projeto precisa de ao menos um arquivo Release para sincronizar com o app (artigo 9000197241, modificado em
24/09/2024); Beta e Alpha só chegam a quem pede esses tipos (artigo 9000197242, modificado em 09/07/2026); na API, o
campo `isAvailable` (busca) fica falso quando o projeto só tem arquivos alpha (swagger da API). O único arquivo enviado
é Alpha (`docs/curseforge/00-curseforge.md:27`): mesmo aprovado, o Devils Den não aparece na busca do app.

### 1.5 O idioma da página

FATO (Moderation Policies; blog "How to pass moderation review", 09/02/2025): o nome tem de ser em inglês; descrição e
resumo podem ter outros idiomas, desde que o inglês venha antes. O resumo (`docs/curseforge/02-pagina-e-texto.md:21`) e
a descrição (`:28-57`) estão só em português, e a descrição diz que não há mob nenhum (`:43`) e que a noite perigosa é
do futuro Fear The Reaper (`:45-47`): as duas frases ficam falsas com a Alpha jogável.

### 1.6 Fora do Git

FATO (`git status`, 19/11/2026): `docs/curseforge/` e `lab/monta_modpack.py` aparecem como não rastreados; nunca
entraram num commit. Só existem no OneDrive.

## 2. (a) O formato do pacote

### 2.1 O zip e o manifest.json

FATO (artigo de exportação 9000197908, 03/02/2026; Moderation Policies): o zip tem `manifest.json` e a pasta
`overrides` na raiz, sem pasta raiz em volta; configs, scripts e outras pastas vão dentro de `overrides`; .rar e .7z
são recusados; perfil Vanilla não é aceito, só Forge ou Fabric. A CurseForge não publica o esquema do manifest: o
formato abaixo vem do nosso zip, do manifest de um pack publicado instalado nesta máquina e do documento do GDLauncher
(https://gdlauncher.com/docs/modpack-manifest-format/).

| campo | o que é | no nosso zip (1.0.2) | num pack publicado (medido aqui) |
|---|---|---|---|
| `minecraft.version` | versão do jogo | "1.20.1" | "1.19.2" |
| `minecraft.modLoaders[]` | `{"id": "<loader>-<versão>", "primary": true}` | "fabric-0.19.5" | "forge-43.5.0" |
| `manifestType` / `manifestVersion` | "minecraftModpack" / 1 | iguais | iguais |
| `name` / `version` / `author` | nome, versão do pack, autor | "Devils Den" / "1.0.2-alpha" / "qlynnez" | iguais em forma |
| `files[]` | projectID, fileID, required (+ `isLocked` no que o app guardou) | só o Fabric API, com o ID errado | 376 itens, todos `required: true`, `isLocked: false` |
| `overrides` | a pasta copiada por cima da instância depois dos downloads | "overrides" | "overrides" |

- O pack medido é o "Chocolate Edition Minecraft" 1.9.3 em `C:\Users\pedro\curseforge\minecraft\Instances\` (o
  `manifest.json` e o `minecraftinstance.json` que o app gravou ao instalar).
- O manifest não diz a classe de cada projeto. Quem decide a pasta é o app, pela classe do projeto (FATO, medido no
  `minecraftinstance.json`: classe 6 = Mods, 12 = Resource Packs, 6552 = Shaders, com a pasta `shaderpacks`).
- `required: false`: o que o app oficial faz com isso não está documentado (não confirmado).
- A RAM recomendada e a versão do Java do perfil se definem no app ao exportar (FATO: notas do app 1.275, 25/03/2025;
  newsletter de 26/06/2026). O nome do campo no manifest: não confirmado (o pack medido não tem).
- PROPOSTA, o manifest-alvo da Alpha (ilustração; o real sai do export do app, nunca à mão):

```json
{
  "minecraft": { "version": "1.20.1", "modLoaders": [{ "id": "fabric-0.19.5", "primary": true }] },
  "manifestType": "minecraftModpack", "manifestVersion": 1,
  "name": "Devils Den", "version": "1.1.0-alpha", "author": "qlynnez",
  "files": [
    { "projectID": 306612, "fileID": 8784061, "required": true },
    { "projectID": 394468, "fileID": 6260639, "required": true },
    { "projectID": 455508, "fileID": 6258195, "required": true },
    { "projectID": 374274, "fileID": 4581910, "required": true },
    { "projectID": 627557, "fileID": 9687811, "required": true },
    { "projectID": "<o nosso mod na CurseForge>", "fileID": "<o arquivo aprovado>", "required": true }
  ],
  "overrides": "overrides"
}
```

Mais os mods de som e o que as frentes da criatura pedirem (§3). O overrides fica só com `config/yosbr/...` (§2.5).

### 2.2 Os mods que não permitem distribuição por terceiros

- FATO: a API da CurseForge tem o campo `allowModDistribution` por mod (swagger:
  https://api.curseforge.com/swagger/v1/swagger.json). Os launchers de terceiros relatam que, quando o autor desliga,
  eles não baixam e o jogador baixa à mão (commit do PollyMC; issue no GitLab, nas fontes).
- FATO, medido no pack publicado instalado aqui: 19 dos 377 projetos têm `allowModDistribution: false`, e o app instalou
  todos. Ou seja, o flag não impede o pack na CurseForge nem a instalação pelo app; pesa só para quem instala o nosso
  zip por Prism, ATLauncher e afins.
- Mod que não está na CurseForge: só pela lista aprovada (§1.2). Todos os mods de terceiros da §3 estão na CurseForge.

### 2.3 Os shaders

FATO:
- No pack publicado instalado aqui, o shader "Complementary Shaders - Reimagined" (projeto 627557) está no `files` do
  manifest, e o app o instalou como projeto da classe 6552 ("Shaders"), na pasta `shaderpacks`
  (`ComplementaryReimagined_r5.4.zip`). Na web, packs publicados listam shaders como "Include" nas dependências
  ("Shaders Shaders Shaders!" com o Complementary Reimagined e o Unbound; "Immersed With Shaders" com o Reimagined e o
  Bliss), e a newsletter de 26/06/2026 diz que a aba Content do modpack mostra mods, resource packs e shaders.
- No perfil do app: Add More Content e trocar o filtro de Mods para Shaders; confere-se na aba Shaders do perfil (blog
  da CurseForge, 18/08/2025).
- O outro caminho, `overrides/shaderpacks/*.zip`: o issue 5426 do Prism (aberto em 17/04/2026) relata que o app da
  CurseForge não reconhece o shader vindo como arquivo local e o marca como modificado, enquanto o baixado pelo próprio
  app funciona.
- A licença do Complementary (Complementary License Agreement 1.8, no repositório e no License.txt): pode entrar em
  modpack **sem nenhuma modificação**, pelos sistemas da CurseForge ou do Modrinth, com crédito visível na descrição se
  vier ligado por padrão; subir o arquivo direto não é permitido. O pack **modificado** (o "nosso próprio") tem outras
  regras: nome sem "Complementary" e com 3+ letras de diferença, crédito com link, o License.txt mantido e atualizado,
  visual visivelmente diferente (inclusive no overworld de dia), nenhuma outra licença, e uma quantidade significativa de
  código escrito por humanos que mude o visual.
- As licenças de outros shaders (Modrinth API): MakeUp Ultra Fast LGPL-3.0-or-later; Miniature Shader MIT; BSL, Bliss,
  Solas e Sildur's Vibrant All Rights Reserved; Photon e Super Duper Vanilla licenças próprias.

PROPOSTA:
- Shader de terceiros sempre pelo manifest (classe Shaders), nunca em `overrides/shaderpacks`.
- Um shader "nosso": partir de base com licença aberta (MakeUp Ultra Fast, LGPL; Miniature, MIT) e publicá-lo como
  projeto próprio da classe Shaders, referenciado pelo manifest. Derivar do Complementary esbarra na exigência de código
  escrito por humanos (aqui o código é do agente): pergunta ao dono, ou consulta ao autor (EminGT).

### 2.4 As configurações do Iris

FATO (o código do Iris no branch 1.20.1, `net/irisshaders/iris/config/IrisConfig.java` e `net/irisshaders/iris/Iris.java`):
- O arquivo é `config/iris.properties`. As chaves e os padrões quando faltam: `shaderPack` (sem valor, nenhum pack
  externo), `enableShaders` (ligado; só "false" desliga), `enableDebugOptions` (false), `disableUpdateMessage` (false),
  `maxShadowRenderDistance` (32), `colorSpace` (SRGB).
- As opções de cada pack ficam em `shaderpacks/<nome do arquivo>.txt` (para o r5.10:
  `shaderpacks/ComplementaryReimagined_r5.10.zip.txt`).
- Se o pack do `shaderPack` não existe, o Iris registra o erro e volta a desenhar sem shader (não trava).
- Os perfis do Complementary (`shaders/shaders.properties` do repositório): POTATO, VERYLOW, LOW, MEDIUM, HIGH, VERYHIGH,
  ULTRA e COMPLEMENTARY.
- Medido no pack publicado instalado aqui: a pasta tem `shaderpacks/ComplementaryReimagined_r5.4.zip.txt` com a data de
  04/05/2026 no fuso EDT, enquanto esta máquina grava em BRT (o `config/oculus.properties` local): veio no pack
  (inferência pelo fuso). São 9 opções de qualidade baixa (sombra, reflexos, nuvens, FXAA). O arquivo guarda os valores
  das opções, não o nome do perfil. É o precedente de pack que define o padrão do shader.
- Um pack da FTB que trouxe o `iris.properties` com o shader ligado ligou o shader para todos; a correção sugerida foi
  desligado por padrão (issue 10981 da FTB, achado pela busca).

Consequências (PROPOSTA):
- O `shaderPack=` tem de ser o nome exato do arquivo que o app baixa. Se uma atualização trocar a versão do shader, o
  nome muda e quem já jogava fica sem shader (o recuo acima). Na Alpha, fixar a versão do shader; se trocar, o changelog
  avisa para escolher de novo em Opções > Vídeo > Shader Packs.
- Distribuir o `.txt` de opções do Complementary pode contar como modificação pela licença 1.8 (ela cita até a troca
  simples de variáveis): não confirmado. Sem o `.txt`, o jogador escolhe o perfil na tela do shader.

### 2.5 Os padrões sem atropelar o jogador numa atualização

FATO:
- Ao trocar a versão do modpack, as mudanças do jogador no conteúdo do pack são sobrescritas, a menos que ele atualize
  para um perfil separado (artigo 9000206622, 01/04/2026). Com "Allow content management" ligado, o pack nem atualiza
  (artigo 9000197148, 18/08/2025).
- Um `options.txt` inteiro dentro do pack sobrescreve o do jogador (teclas, som, gráfico); um parcial devolve o resto ao
  padrão (página do Options Enforcer; esse mod é Forge e parou no 1.19).
- No 1.20.1: sem `options.txt` valem os padrões (`net/minecraft/client/Options.java:1172-1176`, o `load()`); com o
  arquivo, a chave `version` decide o conversor de dados (`Options.java:1299-1307`; sem ela, roda desde a versão 0);
  o `save()` grava a `version` (`Options.java:1312`); a do 1.20.1 é 3465 (`net/minecraft/SharedConstants.java:18`,
  `WORLD_VERSION`). Chave que falta fica no padrão. Lido por `python lab/fonte_mc.py Options` e `SharedConstants`.
- YOSBR (Your Options Shall Be Respected), Fabric, só cliente, LGPL-3.0, sem Fabric API: copia `config/yosbr/options.txt`
  para `options.txt`, e `config/yosbr/config/<x>` para `config/<x>`, só quando o destino não existe (páginas no Modrinth
  e na CurseForge). Na CurseForge: projeto 374274, arquivo 4581910 (v0.1.2, a lista de versões inclui 1.20.1).
- O porte YOMBR (NeoForge 1.21.1) existe porque alguns launchers criam o `options.txt` antes do jogo (para o idioma, por
  exemplo) e aí o YOSBR pula a cópia; ele lembra também que o padrão precisa da chave `version`. Se o app da CurseForge
  cria o `options.txt` antes: não confirmado.
- Outra saída: o Default Options (requer o Balm; ARR), que salva os padrões pelo comando `/defaultoptions`.

PROPOSTA, o overrides da Alpha:

```
overrides/
  config/yosbr/options.txt                  só as chaves que importam, com "version:3465"
  config/yosbr/config/iris.properties       shaderPack=<arquivo exato>, enableShaders=<decisão do dono>, disableUpdateMessage=true
  config/yosbr/config/<config de outro mod> se a frente do som pedir
  (nada de options.txt, config/iris.properties, saves/ ou servers.dat na raiz)
```

- A testar: se o YOSBR original copia caminhos fora de `config/` (por exemplo `config/yosbr/shaderpacks/...`); a página
  só dá os dois exemplos acima (não confirmado).
- No export do app, marcar só `config/yosbr` e as configs fixas, nunca a pasta `config` inteira de um perfil já jogado
  (levaria o `iris.properties` e o `sodium-options.json` gerados).

## 3. (b) Os IDs na CurseForge (Minecraft 1.20.1, Fabric), conferidos em 19/11/2026

O número do link `/download/` é o File ID (conferido na página de cada arquivo). A listagem do site esconde os arquivos
Alpha: os do Sound Physics só apareceram com `showAlphaFiles=show`.

| projeto | Project ID | arquivo mais novo para 1.20.1 Fabric | File ID | enviado | tipo | depende de (Modrinth API) | entra? |
|---|---|---|---|---|---|---|---|
| Fabric API | 306612 | fabric-api-0.92.12+1.20.1.jar | **8784061** | 01/09/2026 | Release | — | sim: os nossos mods pedem `fabric-api` |
| Sodium | 394468 | sodium-fabric-0.5.13+mc1.20.1.jar | 6260639 | 03/03/2025 | Release | nenhuma declarada | sim: o Iris exige |
| Iris | 455508 | iris-1.7.6+mc1.20.1.jar | 6258195 | 03/03/2025 | Release | Sodium | pedido 4 |
| Indium | 459496 | indium-1.0.36+mc1.20.1.jar | 6237037 | 25/02/2025 | Release | — | não hoje |
| Sound Physics Remastered | 535489 | ...-fabric-1.20.1-1.4.10.jar / -1.5.1.jar | 6352921 / 7032237 | 26/03/2025 / 25/09/2025 | Beta / Alpha | só opcionais: Simple Voice Chat, Cloth Config, Mod Menu | pedido 3 |
| Presence Footsteps | 334259 | PresenceFootsteps-1.10.1+1.20.1.jar | 5956100 | 02/12/2024 | Release | Fabric API; Kirin embutido | pedido 3 |
| AmbientSounds | 254284 | AmbientSounds_FABRIC_v6.3.11_mc1.20.1.jar | 9254820 | 19/10/2026 | Release | CreativeCore e Fabric API | pedido 3 |
| CreativeCore | 257814 | CreativeCore_FABRIC_v2.12.42_mc1.20.1.jar | 9542662 | 10/11/2026 | Release | — | se o AmbientSounds entrar |
| LambDynamicLights | 393442 | lambdynamiclights-4.4.0+1.20.1.jar | 7010532 | 18/09/2025 | Release | Fabric API; incompatível com Sodium Dynamic Lights e RyoamicLights | se a luz na mão entrar |
| GeckoLib | 388172 | geckolib-fabric-1.20.1-4.8.4.jar | 8285786 | 20/06/2026 | Release | Fabric API | se a criatura usar |
| YOSBR | 374274 | yosbr-0.1.2.jar | 4581910 | 12/06/2023 | Release | só o Fabric Loader | PROPOSTA (§2.5) |
| Complementary Reimagined (Shaders) | 627557 | ComplementaryReimagined_r5.10.zip | 9687811 | 18/11/2026 | Release | Iris ou OptiFine; a lista inclui 1.20.1 | pedido 4, se escolhido |
| Complementary Unbound (Shaders) | 385587 | arquivo não conferido | — | — | — | — | idem |

Notas (FATO, salvo marcação):
- O changelog do Sodium 0.5.13 pede o Indium 1.0.36 ou mais e o Iris 1.7.6 ou mais; o Iris 1.7.6 diz ter
  compatibilidade com o Sodium 0.5.12, e no Modrinth a dependência aponta para o 0.5.12 beta 2. Os dois saíram no mesmo
  dia: a dupla 0.5.13 + 1.7.6 é a esperada, a confirmar no teste.
- O Indium só serve a mods que usam a API de renderização do Fabric. O nosso código não usa:
  `mods/ruinas/src/client/java/com/devilsden/ruinas/client/ModelosDosTrilhos.java:61-66` ("nada de FabricBakedModel,
  nada de Indium"), e nenhum FabricBakedModel, QuadEmitter ou RendererAccess em `mods/`. Volta se entrar um mod que use.
- O LambDynamicLights é só de cliente (Modrinth: servidor não suportado): a luz na mão é visual, o servidor não vê luz
  nova. Uma criatura que foge da luz pela luz do bloco no servidor **não reage** à tocha na mão só com ele; o código da
  criatura teria de olhar o item na mão (aviso para a frente dos inimigos).
- Sodium, Iris, Presence Footsteps, AmbientSounds, YOSBR e LambDynamicLights são só de cliente; Sound Physics e GeckoLib,
  cliente obrigatório e servidor opcional (Modrinth). Importa só para um futuro server pack, que vai como "Additional
  File" do arquivo do pack (Moderation Policies).
- O Sound Physics não tem arquivo Release para 1.20.1 (só Beta e Alpha): no app, escolher o arquivo à mão.
- Licenças (só informativas: referência no manifest não é redistribuição nossa): Sound Physics GPL-3.0; GeckoLib MIT;
  YOSBR LGPL-3.0; Iris LGPL-3.0; LambDynamicLights licença própria; Presence Footsteps MIT na CurseForge e Polyform Shield
  no Modrinth; CreativeCore e AmbientSounds LGPL-2.1 na CurseForge e LGPL-3.0 no Modrinth (os dois sites divergem).
- Fabric Loader 0.19.5: o perfil que o app da CurseForge baixou nesta máquina traz `releaseTime` 28/08/2026 e o Mixin
  0.17.4 (medido em `Install\versions\fabric-loader-0.19.5-1.20.1\`).

## 4. (c) Como testar nesta máquina

### 4.1 O que existe (FATO, medido em 19/11/2026)

- O app da CurseForge, em `C:\Users\pedro\curseforge\minecraft\`: `Install\versions` tem `1.20.1` e
  `fabric-loader-0.19.5-1.20.1` (pasta de 30/09/2026, antes do projeto; provavelmente do DarkRPG, Fabric 1.20.1,
  citado em [[quem-e-o-dono]]); `Install\java` tem `java-runtime-gamma` e `Jre_21`. O loader do nosso manifest já
  está no app.
- Instâncias: só a "Chocolate Edition Minecraft" (Forge 1.19.2). Nenhuma do Devils Den: o zip nunca foi importado
  (bate com `docs/curseforge/00-curseforge.md:23`).
- O launcher oficial (`%APPDATA%\.minecraft`, a variante da Microsoft Store): versões 26.3, 26.3-forge e snapshots 26.4;
  nada de 1.20.1 nem de Fabric. Há uma pasta `mods` (não aberta).
- Os pacotes locais: `C:\Users\pedro\.devilsden-build\curseforge\DevilsDen-1.0.0-alpha.zip`, `-1.0.1-alpha.zip` e
  `-1.0.2-alpha.zip` (42,1 / 42,1 / 42,2 MB; o jar dos carros tem 37,3 MB); as logos `logo-devils-den-800.png`
  (800x800) e `logo-400.png` (400x400), medidas no cabeçalho do PNG.

### 4.2 No app da CurseForge

FATO (artigos 9000197912, 9000198501, 9000196904 de 02/12/2025):
- Importar: Import → Import Profile .zip → Choose .zip file; vira um perfil novo na aba Minecraft. Os arquivos de fora
  da CurseForge são marcados ("CurseForge Files Only" ou, marcando o risco, "All Files"). "Invalid file" quando o zip
  não segue a estrutura do export.
- Criar perfil: Minecraft → Create → nome, versão do jogo e do loader (a mais nova vem marcada) → My Modpacks → o perfil
  → Add More Content.
- Exportar: menu de três pontos do perfil → Share Profile → Export as .zip, marcando as pastas.

PROPOSTA, o roteiro:
1. Um zip de teste com o Fabric API 8784061 (o atual traria o da 26.3).
2. Importar e escolher "All Files" (os nossos jars, só no teste local).
3. Antes do primeiro Play, olhar se já existe `options.txt` na pasta do perfil (se o app cria, o YOSBR não copia).
4. Conferir na tela do perfil: 1.20.1, Fabric 0.19.5, a lista de mods e de shaders.
5. Play e ler `C:\Users\pedro\curseforge\minecraft\Instances\<perfil>\logs\latest.log`.
6. A atualização só se testa com duas versões no projeto (Change Version). Dá para subir a segunda como Alpha e o
   testador ligar o recebimento de alphas no app; o que o app faz com o overrides na atualização não está documentado.
- Regras do projeto: o jogo da sessão de vídeos pode estar aberto ([[instancia-do-jogo-separada]]); o perfil da
  CurseForge é outra pasta, mas a RAM e a GPU são as mesmas. Um build inteiro por vez ([[vaga-um-build-por-vez]]).

### 4.3 No launcher oficial com o Fabric

FATO (docs do Fabric para Windows): baixar o instalador .exe, fechar o jogo e o launcher, escolher a versão do jogo,
Install com "Create Profile" marcado. Se o instalador escreve o perfil na variante da Microsoft Store: não confirmado.
PROPOSTA: um perfil com pasta de jogo própria (por exemplo `C:\Users\pedro\.devilsden-build\teste-launcher`), para não
misturar com o `.minecraft\mods` de hoje; copiar o `overrides` e baixar cada jar da §3 à mão (o launcher não lê o
manifest). Simula quem joga sem o app. Os downloads ficam com o dono.

### 4.4 O teste rápido no jogo de desenvolvimento (PROPOSTA)

O Modrinth Maven (`https://api.modrinth.com/maven`, grupo `maven.modrinth`, configuração `modLocalRuntime` do Loom; FATO
nos docs do Modrinth) põe o Sodium, o Iris, os mods de som e o YOSBR no jogo de teste do `mods/dev`, sem o app. Ele não
traz as dependências transitivas: o CreativeCore e o resto entram à mão. É o ciclo mais curto para achar conflito com o
Sodium e o Iris antes de montar o pack; quem decide é o compilador e o log.

### 4.5 A lista de conferência do teste (PROPOSTA)

- A tela de título abre e o log não tem erro de mixin. Os nossos mixins de cliente
  (`mods/atmosfera/src/client/resources/devilsden_atmosfera.client.mixins.json`) mexem no `FogRenderer`
  (`NeblinaMixin.java:26-45`, o setupFog e o setupColor), no `GameRenderer.bobHurt` e no céu do `ClientLevel`
  (`CeuNubladoMixin.java:22-44`). O shader desenha a névoa e o céu do jeito dele: a neblina da manhã e o céu nublado com
  o shader ligado são o ponto a olhar.
- O mundo Devils Den nasce; cidades, carros e fios aparecem com o Sodium (os renderizadores de bloco das Ruínas e dos
  Carros).
- O shader: cada perfil, de POTATO a ULTRA, e o desligado; FPS e RAM em cada um (base para a RAM recomendada).
- O som: o eco em lugar fechado (Sound Physics), os passos (Presence Footsteps), o vento (AmbientSounds) e o custo de
  CPU do Sound Physics.
- A criatura, o loot nos móveis e nos veículos (o que as outras frentes entregarem).
- O YOSBR: o `options.txt` e o `iris.properties` nascem com os nossos padrões; mudar uma opção, reiniciar, e ela fica.

## 5. (d) O que a moderação exige e o que recusa

FATO (Moderation Policies, 22/10/2026; artigo de exportação, 03/02/2026; blog de 09/02/2025; artigos 9000197241 e
9000197242):

**Exige**
- O modpack criado no app da CurseForge, com o manifest que o app gera, sem edição manual.
- Zip (não .rar nem .7z), sem pasta raiz, com `manifest.json` e `overrides` (configs e scripts).
- Só mods do mesmo loader; marcar todos os loaders compatíveis; todo arquivo de mod da CurseForge existente e aprovado
  (projeto ou arquivo apagado ou arquivado não serve).
- Mod de fora só da lista aprovada, listado e creditado na descrição.
- Avatar 400x400 (o artigo de exportação: no mínimo 400x400, quadrado); sem cor sólida ou gradiente simples, sem NSFW,
  sem arte de terceiros; evitar WebP.
- Nome em inglês, sem o nome do jogo, da classe ou versões.
- Resumo de uma frase, sem copiar a descrição; inglês primeiro.
- Descrição que diga o que o pack faz e o que tem de único (lista de mods não basta; "meus mods favoritos" não serve);
  inglês antes dos outros idiomas; links de redes no fim e menores.
- Changelog em todo arquivo.
- Server pack, se houver, como "Additional File" do arquivo do pack.
- Para aparecer no app: ao menos um arquivo Release.

**Recusa**
- Mod fora da CurseForge e fora da lista aprovada (o motivo provável de recusa do 1.0.0, §1.2).
- Jar de mod da CurseForge dentro do overrides (recusa automática; a correção é adicionar pelo app e exportar de novo).
- Perfil Vanilla; pack que mistura loaders (não suportado).
- Conteúdo NSFW ou fora da categoria; link externo de download; música sem direito de redistribuição; conteúdo de
  terceiros sem licença; imagem de vitrine feita ou editada por IA sem aviso visível.
- Reenvio sem mudança, mudança mínima, atualização falsa, projetos repetidos de baixo esforço.
- Apagar e reenviar para driblar uma recusa (o caminho é o ticket).
- Prazo: nenhum documentado; a equipe revisa cerca de 2.000 projetos novos por semana (blog, 09/02/2025).

**Aplicado ao Devils Den (PROPOSTA)**: resolver §1.1 a §1.5 antes do próximo envio; a criatura "grotesca" é terror, não
NSFW, mas as imagens da página sem gore extremo; os sons novos só com licença clara (CC0 ou CC-BY com o crédito na
descrição), o que vale também para o que a frente do som trouxer.

## 6. (e) A versão

FATO: pelo SemVer (https://semver.org/), o MINOR sobe com funcionalidade nova compatível, o pré-lançamento vem depois do
hífen, e 1.0.2-alpha < 1.1.0-alpha < 1.1.0. Os pacotes locais são 1.0.0, 1.0.1 e 1.0.2-alpha
(`docs/curseforge/00-curseforge.md:28-29`); o enviado é só o "Devils Den Alpha 1.0", tipo Alpha. Os nossos mods estão
todos em 0.1.0 (`mods/gradle.properties:19`). A estrutura do dono: Alpha 1.0, Urban Explorer 1 a 3, e o Fear The
Reaper, que seria a fase em que a noite fica perigosa (`docs/curseforge/00-curseforge.md:41-42`; [[lancamentos-e-trailers]]).

PROPOSTA:
- O pack: `1.1.0-alpha`, arquivo "Devils Den Alpha 1.1". O 1.0.1 e o 1.0.2 não precisam subir (o SemVer permite pular).
- O tipo do arquivo na CurseForge: Release, para o app mostrar (o nome continua dizendo Alpha). Decisão do dono.
- Os nossos mods: `mod_version=0.2.0`, arquivo com o sufixo `+1.20.1`; cada envio do projeto de mod leva versão e
  changelog.
- O changelog avisa "comece um mundo novo" se a troca dos baús e o loot nos móveis só valerem para chunks novos (a
  confirmar com a frente do loot).
- Depois: 1.1.x-alpha para consertos, 1.2.0-alpha para o próximo recurso. Quando o dono decidir o nome das fases (o
  terror saiu do Fear The Reaper para a Alpha), atualizar `docs/curseforge/00-curseforge.md:41-42` e
  `docs/video/02-nomes-e-legendas.md`.

## 7. O caminho, na ordem que deixa tudo mais rápido (PROPOSTA)

1. **Hoje**: as respostas do dono (§9), em especial o estado do projeto 1774805, o tipo Release ou Beta e o formato do
   projeto de mod.
2. **Consertar o pacote**: o Fabric API 8784061 em `lab/monta_modpack.py` e no doc; `docs/curseforge/` e o script no Git.
   O script fica só para o teste local; o zip que sobe sai do app.
3. **O projeto de mod na CurseForge, já** (a moderação corre em paralelo ao desenvolvimento). Duas formas:
   - um projeto só, com um jar que embute os módulos pelo jar-in-jar do Loom (a configuração `include`, que entra no
     `remapJar`; docs do Loom), como o próprio Fabric API faz. Uma fila de moderação, um nome ("Devils Den Core", em
     inglês), e menos risco de parecer "projetos repetidos de baixo esforço" (o núcleo quase não tem conteúdo);
   - ou um projeto por mod (seis filas, seis páginas).
   Avatar 400x400, resumo e descrição com o inglês primeiro, licença ARR, changelog. O primeiro envio pode ser o código de
   hoje, só para abrir o projeto. Se o `include` entre subprojetos funciona no nosso build: o compilador decide.
4. **O ciclo de teste local** (§4.4) com Sodium, Iris, sons e YOSBR; depois o zip importado no app (§4.2).
5. **Montar o pack no app**: Create (1.20.1, Fabric 0.19.5) → Add More Content (Fabric API, Sodium, Iris, Sound Physics,
   Presence Footsteps, AmbientSounds com CreativeCore, YOSBR, o LambDynamicLights e o GeckoLib se as frentes pedirem, o
   nosso mod já aprovado) → Shaders (o escolhido) → copiar `config/yosbr/...` para a pasta do perfil → testar → Share
   Profile → Export as .zip (só `config/yosbr`; a RAM recomendada medida).
6. **Subir o arquivo do pack**: "Devils Den Alpha 1.1", tipo Release (ou Beta), Fabric, 1.20.1, changelog em inglês e
   português; a página nova com o inglês primeiro e o crédito do shader; atualizar `docs/curseforge/`.
7. **A cada versão**: o mod primeiro (esperar a aprovação), depois o pack, porque o pack só aceita arquivos aprovados.
   São duas filas por versão.

## 8. Riscos

1. O Fabric API da 26.3 no manifest (§1.1): todo zip montado desde 30/10 provavelmente não abre.
2. O pack recusado enquanto os nossos mods estiverem no overrides; e quem escolher "CurseForge Files Only" instalaria
   sem eles.
3. Duas filas de moderação por versão (mod e pack), sem prazo documentado: o gargalo do "o mais rápido possível".
4. O manifest feito por script contra a regra do app; e a dependência de passos manuais no app (o dono, ou o agente com
   o controle do computador e a permissão dele).
5. O arquivo Alpha invisível no app (§1.4).
6. A licença do Complementary: modificar cai nas regras do pack modificado (código humano); distribuir o `.txt` de
   opções pode contar como modificação.
7. Uma atualização do shader muda o nome do arquivo e o shader some para quem já jogava (o recuo do Iris).
8. O YOSBR pula a cópia se o launcher criar o `options.txt` antes (não confirmado no app); o padrão sem `version:3465`
   passa pelo conversor desde a versão 0.
9. O shader troca a névoa e o céu: a neblina e o céu nublado da Atmosfera podem sumir com ele ligado.
10. Sound Physics sem arquivo Release para 1.20.1 e caro em CPU; Sodium, Iris e Indium do 1.20.1 parados desde 03/2025.
11. O LambDynamicLights é só visual: a luz na mão não existe para o servidor.
12. `docs/curseforge/` e `lab/monta_modpack.py` fora do Git.
13. A página só em português e com frases que ficaram falsas ("nenhum mob").
14. Os IDs da §3 valem para 19/11/2026: conferir de novo na montagem (sai versão nova, muda o arquivo mais novo).

## 9. Perguntas ao dono

1. O projeto 1774805: o "Devils Den Alpha 1.0" foi aprovado, recusado ou segue em "Processing"? O 1.0.1 ou o 1.0.2
   subiram? (Esta frota não abriu a página do projeto.)
2. A trava de coerência: o doc e o script dizem 9295874 = Fabric API 0.92.12+1.20.1 (30/10/2026); a CurseForge hoje diz
   9295874 = 0.165.0+26.3 e 8784061 = 0.92.12+1.20.1. Vale o 8784061?
3. O nosso código vira projeto de mod público na CurseForge (qualquer um poderá baixar só o mod)? Um projeto com os
   módulos dentro, ou um por mod?
4. O tipo do arquivo na CurseForge: Release (aparece no app para todos) ou Beta (só para quem pede betas)? O nome segue
   "Alpha".
5. A versão "Alpha 1.1" (1.1.0-alpha) serve? E o Fear The Reaper, que era a fase do terror, muda de nome ou de conteúdo?
6. O padrão gráfico da primeira abertura: shader desligado (mais leve) ou ligado num perfil médio? E qual shader (a frente
   dos gráficos traz a lista)?
7. O "shader nosso": pode partir de um shader de licença aberta (MakeUp Ultra Fast, Miniature) em vez do Complementary,
   cuja licença pede código escrito por humanos no derivado? Ou prefere pedir permissão ao autor do Complementary?
8. A página com o texto em inglês primeiro e o português embaixo, como a CurseForge exige: pode?
9. A RAM recomendada a gravar no export: medir no teste (o texto de hoje diz 6 GB sem medida).
10. O teste no launcher oficial exige baixar o instalador do Fabric e os jars: autoriza, ou fica só o app da CurseForge?

## 10. Fontes (consultadas em 19/11/2026)

**CurseForge, suporte e blog**
- https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies
- https://support.curseforge.com/support/solutions/articles/9000197908-exporting-a-modpack-for-curseforge-project-submission
- https://support.curseforge.com/support/solutions/articles/9000198500-exporting-a-modpack-for-curseforge-project-submission
- https://support.curseforge.com/en/support/solutions/articles/9000197912
- https://support.curseforge.com/support/solutions/articles/9000198501-exporting-modpacks
- https://support.curseforge.com/en/support/solutions/articles/9000196904
- https://support.curseforge.com/en/support/solutions/articles/9000197148
- https://support.curseforge.com/support/solutions/articles/9000206622-how-to-update-change-a-modpack-s-version
- https://support.curseforge.com/support/solutions/articles/9000197241
- https://support.curseforge.com/en/support/solutions/articles/9000197242
- https://blog.curseforge.com/how-to-pass-moderation-review-on-curseforge-2/
- https://blog.curseforge.com/curseforge-june-newsletter-your-modpack-just-got-smarter/
- https://blog.curseforge.com/curseforge-app-release-notes-1-275-2
- https://blog.curseforge.com/how-to-install-shaders-in-minecraft-a-step-by-step-guide/
- https://api.curseforge.com/swagger/v1/swagger.json
- https://docs.google.com/spreadsheets/d/176Wv-PZUo9hFxy6oC6N8tWdquBLPRtSuLbNK-r0_byM/edit#gid=0 (a lista aprovada, citada pelo artigo; não aberta)

**CurseForge, arquivos e páginas de projeto**
- https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/9295874
- https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/8784061
- https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/all?version=1.20.1&gameVersionTypeId=4
- https://www.curseforge.com/minecraft/mc-mods/sodium/files/6260639
- https://www.curseforge.com/minecraft/mc-mods/irisshaders/files/6258195
- https://www.curseforge.com/minecraft/mc-mods/indium/files/6237037
- https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered/files/6352921
- https://www.curseforge.com/minecraft/mc-mods/sound-physics-remastered/files/all?version=1.20.1&gameVersionTypeId=4&showAlphaFiles=show
- https://www.curseforge.com/minecraft/mc-mods/presence-footsteps/files/5956100
- https://www.curseforge.com/minecraft/mc-mods/ambientsounds/files/9254820
- https://www.curseforge.com/minecraft/mc-mods/creativecore/files/9542662
- https://www.curseforge.com/minecraft/mc-mods/lambdynamiclights/files/7010532
- https://www.curseforge.com/minecraft/mc-mods/geckolib/files/8285786
- https://www.curseforge.com/minecraft/mc-mods/yosbr/files/4581910
- https://www.curseforge.com/minecraft/mc-mods/yosbr
- https://www.curseforge.com/minecraft/mc-mods/yombr
- https://www.curseforge.com/minecraft/mc-mods/options-enforcer
- https://www.curseforge.com/minecraft/shaders/complementary-reimagined/files/9687811
- https://www.curseforge.com/minecraft/shaders/complementary-reimagined/files/all
- https://www.curseforge.com/minecraft/modpacks/shaders-shaders-shaders/relations/dependencies
- https://www.curseforge.com/minecraft/modpacks/immersed-with-shaders/relations/dependencies

**Modrinth**
- https://api.modrinth.com/v2/project/sound-physics-remastered/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/presence-footsteps/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/ambientsounds/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/lambdynamiclights/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/geckolib/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/iris/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/project/sodium/version?game_versions=%5B%221.20.1%22%5D&loaders=%5B%22fabric%22%5D
- https://api.modrinth.com/v2/version/ryOMVRuG
- https://api.modrinth.com/v2/projects (consultas por ids: as dependências, as licenças dos shaders, cliente e servidor)
- https://modrinth.com/mod/yosbr
- https://modrinth.com/mod/default-options
- https://support.modrinth.com/en/articles/8801191-modrinth-maven
- https://docs.modrinth.com/docs/tutorials/maven/

**Iris, Complementary, Fabric, SemVer e outros**
- https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/config/IrisConfig.java
- https://raw.githubusercontent.com/IrisShaders/Iris/1.20.1/src/main/java/net/irisshaders/iris/Iris.java
- https://github.com/IrisShaders/Iris/branches/all
- https://github.com/ComplementaryDevelopment/ComplementaryReimagined
- https://raw.githubusercontent.com/ComplementaryDevelopment/ComplementaryReimagined/main/License.txt
- https://raw.githubusercontent.com/ComplementaryDevelopment/ComplementaryReimagined/main/shaders/shaders.properties
- https://github.com/PrismLauncher/PrismLauncher/issues/5426
- https://github.com/ftbteam/ftb-modpack-issues/issues/10981 (pela busca)
- https://gdlauncher.com/docs/modpack-manifest-format/
- https://wiki.download.fo/update-instructions/reset-options
- https://git.plan9.rocks/fn2006/PollyMC/commit/92e8aaf36f72b7527322add169b253d0698939d0.diff (pela busca)
- https://gitlab.com/kreezxil/BadWitherNoCookie/-/issues/15 (pela busca)
- https://docs.fabricmc.net/players/installing-fabric/windows
- https://docs.fabricmc.net/develop/loom/
- https://semver.org/

**Locais (só leitura)**
- `lab/monta_modpack.py`, `docs/curseforge/00-curseforge.md`, `01-o-pacote.md`, `02-pagina-e-texto.md`,
  `mods/gradle.properties`, os `fabric.mod.json`, os mixins da Atmosfera, `ModelosDosTrilhos.java`.
- O código do jogo 1.20.1 por `python lab/fonte_mc.py` (`Options`, `SharedConstants`).
- `C:\Users\pedro\.devilsden-build\curseforge\` (o manifest do 1.0.2 e as logos).
- `C:\Users\pedro\curseforge\minecraft\` (as versões instaladas, o `manifest.json`, o `minecraftinstance.json`, o
  `shaderpacks\` e o `config\oculus.properties` do pack publicado "Chocolate Edition Minecraft").
- `%APPDATA%\.minecraft\versions` (o launcher oficial).

Vizinhos: [[../../03-alpha-jogavel]] · [[../../../curseforge/00-curseforge]] · [[../../../curseforge/01-o-pacote]] · [[../../../curseforge/02-pagina-e-texto]]   Origem: [[curseforge-modpack]]
