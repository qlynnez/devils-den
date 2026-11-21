---
title: Sound Physics Remastered — a ficha (o eco da Alpha, a S1)
atualizado: 21/11/2026
cobre: o Sound Physics Remastered no pack (a Alpha jogável, a frente S1): a origem, as versões (o 1.5.1 e o 1.4.10 de reserva, com o sha512 do cache), o lado, o que depende e o que quebra, o que ele mexe no jogo (os mixins, o EFX do OpenAL, a cópia do mundo), a licença GPL, a configuração e o preset do Devils Den, os conflitos conhecidos com a fonte e a data, o aviso do Linux com o JACK e o nosso teste no jogo
---

# Sound Physics Remastered

O eco e a reverberação dos lugares fechados: o pedido 3 do dono (19/11/2026, [[../design/03-alpha-jogavel]]: "dentro de um espaço
fechado, o barulho dos seus passos faz eco, e o barulho da criatura exibindo algum som também faz eco"), a frente S1 do plano da Alpha
(`docs/design/estudos/alpha-jogavel/plano.md`, a 2.3). O mod é de fora: nenhum código nosso muda por ele.

## Nome e origem

- **Sound Physics Remastered**, de Sonic Ether, vlad2305m, Max Henkel e Saint; o código em `github.com/henkelmax/sound-physics-remastered`.
- CurseForge: o projeto 535489. Modrinth: o projeto `qyVF9oeo`.
- Baixado UMA vez, com o sim do dono (a Q1, 20/11/2026 ~14:30), para o cache fora do OneDrive
  (`C:\Users\pedro\.devilsden-build\cache-mods\`, um por pasta, com o `manifesto.json` e o sha512 conferido).

## A versão exata (Fabric 1.20.1)

| | o arquivo | os bytes | o sha512 (início) | o Modrinth | a CurseForge |
|---|---|---|---|---|---|
| **o principal** | `sound-physics-remastered-fabric-1.20.1-1.5.1.jar` (alpha, 25/09/2025: conserta a direção longe e o travamento com muitos sons) | 205.569 | `3889b1e8e5448b36` | a versão `sCsWXt85` | o arquivo 7032237 |
| a reserva | `sound-physics-remastered-fabric-1.20.1-1.4.10.jar` (beta) | 202.462 | `d699725544789695` | a versão `e5jXJ6q4` | o arquivo 6352921 |

O `fabric.mod.json` dos dois diz `"minecraft": "1.20.1"`.

## O lado

O `environment` é `*`. O eco, o abafado e a absorção são do cliente: o pack de um jogador só precisa dele no cliente. No servidor, só
dois ajustes valem (o `sound_distance_allowance` e o `attenuation_factor`: "só no singleplayer ou com o mod no servidor", diz o próprio
mod).

## Depende de / quebra com (o `fabric.mod.json`)

- **Depende de:** o Fabric Loader 0.14.21 ou mais novo, o Minecraft 1.20.1 e o Java 17. **Não pede o Fabric API.**
- **Sugere:** o Mod Menu, o Cloth Config 11.0.99 ou mais novo (a tela de configuração) e o Simple Voice Chat 1.20.1-2.3.0 ou mais novo.
- **Quebra com:** o Sound Physics antigo (`soundphysics`) e o Simple Voice Chat abaixo de 1.20.1-2.3.0.
- A biblioteca de configuração vem embutida (o `configbuilder` do Max Henkel, em outro pacote).

## O que ele mexe

- **Os mixins** (`sound_physics_remastered.mixins.json`): no comum, `EntityMixin` e `SoundEventMixin`; no cliente, `SoundSystemMixin`,
  `SourceMixin`, `LibraryMixin`, `ChannelAccessor`, `ClientLevelMixin`, `LocalPlayerMixin`, `MinecraftMixin`,
  `ClientPacketListenerMixin` e `DebugRendererMixin`; mais um access widener. Nenhum registro novo, nenhum worldgen.
- **O áudio:** liga o EFX do OpenAL (o jogo puro não usa: 0 ocorrências de `EXTEfx` no 1.20.1), com 4 slots de reverberação e os filtros
  passa-baixa, em todo som com posição (os passos, a criatura, os blocos, as rajadas da S2). Pula os ids `ambient.*` (o padrão
  `^[a-zA-Z0-9_\-\.]+:ambient\..*$`, lido no jar: o `evaluate_ambient_sounds` falso), o som além do `max_sound_processing_distance` e o
  que passa do limite do `sound_rates.properties`.
- **Os raios:** 32 raios com 4 rebatidas por som (o `environment_evaluation_ray_count` e o `environment_evaluation_ray_bounces`),
  e até 16 de oclusão. Fora da linha do jogo, numa cópia do mundo de 4 chunks em volta (o `level_clone_range`).
- **A configuração** fica em `config/sound_physics_remastered/`: o `soundphysics.properties`, o `reflectivity.properties`, o
  `occlusion.properties` e o `sound_rates.properties` (o `allowed_sounds.properties` antigo ele renomeia). Ao carregar, ele junta os
  padrões que faltam e reescreve o arquivo inteiro, em ordem.
- **A refletividade e a oclusão por bloco:** procura o id do bloco, depois a tag (a linha `\#devilsden_nucleo\:som/madeira=0.4`), depois o SoundType e por fim o
  padrão (0,5 e 1,0). O SoundType criado por um mod não tem nome no mapa dele e cai no padrão.

## A licença

GPL (o `fabric.mod.json` diz `"license": "GPL"`; o repositório, a GPL-3.0). O pack não modifica nem redistribui o código: a página da
CurseForge aponta o arquivo dela.

## O preset do Devils Den

Os 3 arquivos em `pack/config/yosbr/config/sound_physics_remastered/` (o YOSBR os copia para `config/` na 1ª abertura, se o jogador ainda
não tem; o `sound_rates.properties` fica com o padrão que o mod escreve): o `reverb_gain` 1,0 ("padrão", a Q38) e as 15 linhas por tag dos materiais da S0 (`#devilsden_nucleo:som/*`) na refletividade e
na oclusão. A tabela, o porquê de cada valor e a medida estão em `docs/design/estudos/alpha-jogavel/docs-novos/23-o-som.md` (a seção da S1, "O eco").

## Os conflitos conhecidos (as issues lidas em 19/11/2026, a pesquisa do som)

- **O Linux com o JACK:** o Java cai (SIGFPE) pelo backend JACK do OpenAL Soft (as issues #143 e #285 do mod, "wontfix"; o autor não
  reproduz). **O contorno, para a página da P1:** abrir o jogo com a variável de ambiente ALSOFT_DRIVERS valendo pulse. Nenhum relato no Windows.
- **O Sodium:** o crash da #285 é o mesmo do JACK, só no Linux; o autor diz que usa o mod com o Sodium (#172).
- **O Iris:** nenhuma issue achada.
- **O Create** (fora do pack): se marca incompatível pela leitura fora da thread (#172, #208, #245).
- **O Dynamic Surroundings** (fora do pack): no 1.20.4 os dois brigavam pelo mesmo método de áudio, até o DS 1.20.4-0.0.8 (24/12/2023).
- **Outros:** o Flashback perde os passos da gravação (#297); o Etched não toca a música; o "Sounds" com o "Make Bubbles Pop" (#232).

## O nosso teste (20/11/2026, a S1; o detalhe e os números no doc 23 do som)

- **Carrega no jogo de teste** (a chave `-Pdevilsden.som` do `mods/dev/build.gradle`): "Loading 69 mods" com o
  `sound_physics_remastered 1.20.1-1.5.1`; "EFX Extension recognized", "Max auxiliary sends: 4", os 4 slots e "EFX ready"; nenhum
  "Mixin apply failed" nem exceção do mod nas aberturas com ele; as 15 linhas por tag leram sem aviso.
- **O eco:** com o mod, o RT60 de um estalo no quarto, na igreja, no mercado, no túnel do metrô e nas salas de prova é maior que o do ar
  livre (o EDT de 0,07 a 1,2 s contra 0,031 s); sem o mod, todo lugar soa igual ao ar livre.
- **O custo no FPS** (a avenida da metrópole e o túnel do metrô, andando, o FPS livre, a máquina sozinha): no dispositivo de som de
  verdade, **nenhum** (de -1,7% a +1,3% contra o jogo sem o mod; o 1.4.10 e o 24 raios e 3 rebatidas, o mesmo). ⚠ Com o escritor
  "wave" do OpenAL Soft (o WAV das medidas de som), o EFX tira ~5 ms de cada quadro (22 a 26%): o FPS não se mede com o escritor.
- **O Presence Footsteps junto** (Q40): carrega (com o Kirin de dentro do jar), mas soma o passo dele ao da nossa criatura e troca o do
  jogador: fica fora (o doc 23).

## Por que está no pack

O pedido 3 do dono ([[pedido-alpha-jogavel]]): o eco e a reverberação. Descartados: o eco nosso por mixin no áudio, as variantes já
mixadas e o Dynamic Surroundings; o Sound Physics Perfected (MIT) é o plano B se a medida reprovar (o plano da Alpha, 2.3).
