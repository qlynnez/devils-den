---
title: O projeto de mod "Devils Den Core" — o arquivo, a página e o formulário
atualizado: 22/11/2026
cobre: o projeto de mod da CurseForge que leva os nossos 8 módulos num jar só (a Q3 do dono): o arquivo, o nome, o resumo, a descrição em inglês e em português, a licença, as categorias, a dependência, o changelog e cada campo do formulário, pronto para o dono copiar; a Q15 respondida (os sons do ElevenLabs com o crédito) e as recompensas desligadas
---

# O projeto de mod

Comece aqui quando a pergunta for "o que vai na página do mod?" ou "o que eu preencho no formulário?". O passo a passo do
que o dono clica está em [[04-lista-do-dono]]. **Nada aqui foi enviado:** o envio é do dono, na hora, com o sim dele
([[pedido-alpha-jogavel]]).

> ⚑ **Por que um projeto de mod (a Q3, 20/11/2026):** o pack é recusado com mod de fora da CurseForge em `overrides/mods`, e os
> nossos são All Rights Reserved, sem a lista aprovada. Com o mod na CurseForge, o pack o pega pelo manifest. A moderação do mod é a
> fila mais longa; por isso ele vai cedo, com os módulos de hoje, e o arquivo novo entra depois pela mesma página.

## A Q15 respondida: os sons do ElevenLabs entram, com o crédito

Os 159 sons da criatura saíram do **ElevenLabs, plano gratuito**: o uso é só não comercial e pede o crédito "elevenlabs.io". O dono
respondeu a Q15 em 20/11/2026, ~15:30: **"ElevenLabs com crédito"**. Desde então:

- a lista dos sons (`lab/criaturas/sons_da_criatura.json`) tem o "publica" na origem do ElevenLabs, e o portão
  (`python lab/sons_da_criatura.py --portao`) está **aberto**; o `lab/monta_modpack.py` o roda antes de montar o jar de envio;
- o crédito "elevenlabs.io" está em quatro lugares: a descrição da página (em inglês e em português, abaixo), o changelog do
  arquivo, o `creditos.txt` do módulo das criaturas (uma linha por som) e a descrição do próprio jar (o `fabric.mod.json`);
- ⚑ **as recompensas (Rewards) da CurseForge ficam DESLIGADAS neste projeto**: o plano gratuito do ElevenLabs só permite o uso
  não comercial, e as recompensas podem contar como uso comercial;
- ⚑ **a Q46 (a licença dos sons do ElevenLabs) está aberta em 21/11/2026: o envio espera a resposta dela.**

## O arquivo

| | |
|---|---|
| o arquivo | **o jar final da P1** (depois da onda de consertos e da autoauditoria), na pasta `C:\Users\pedro\.devilsden-build\curseforge\envio\`; o de 21/11/2026 (do main `71ad5ffc`, 66.058.673 bytes) é intermediário e não se envia |
| as digitais | as do jar final (a P1 diz; a CurseForge mostra o MD5 na página do arquivo: conferir depois do envio); as do intermediário de 21/11: sha256 `9dc037a4…`, MD5 `de7db999…` |
| o que tem dentro | os 8 módulos em jar-in-jar (núcleo, terra, atmosfera, ruínas, carros, decoração, criaturas e gráficos); o dev nunca |
| a versão | **0.2.0+1.20.1**: o `mod_version=0.2.0` (aprovado pelo integrador em 22/11/2026); o jar final é o `devilsden-0.2.0+1.20.1.jar` |
| a prova | a trava do commit (cada jar é do main) e o servidor de fumaça de produção ([[01-o-pacote]]) |

## Os campos do formulário

O formulário de criar projeto (o artigo 9000197241 da CurseForge, de 24/09/2024): o nome, o resumo, a descrição, a licença, a
classe, a categoria principal, até 4 categorias a mais e a logo; depois a aba dos arquivos.

| campo | o valor |
|---|---|
| Game / Class | Minecraft / Mods |
| Name | **Devils Den Core** (PROPOSTA: a CurseForge recusa nome já usado, e o modpack já se chama Devils Den, projeto 1774805; o "Core" diz a quem procura que o jogo é o modpack) |
| Summary | The core mod of the Devils Den modpack: a post-apocalyptic wasteland with ruined cities, loot inside furniture and vehicles, and creatures that hunt you at night. |
| Main category | World Gen |
| Additional categories | Structures, Biomes, Mobs, Adventure and RPG (se o nome no formulário for outro, o mais próximo) |
| Project License | All Rights Reserved (a mesma dos módulos) |
| Logo Image | `C:\Users\pedro\.devilsden-build\curseforge\logo-400.png` (400 x 400, o mínimo da CurseForge) |
| a descrição | o bloco "Description" abaixo: o inglês primeiro, o português embaixo |

**A aba dos arquivos** (Upload File):

| campo | o valor |
|---|---|
| o arquivo | o jar final da P1, na pasta `C:\Users\pedro\.devilsden-build\curseforge\envio\` |
| Display Name | Devils Den Core 0.2.0+1.20.1 (Alpha) |
| Release Type | **Release** (PROPOSTA, o padrão do plano: só o Release aparece no app para todos, e o dono precisa achar o mod no app para montar o pack; a outra escolha é Beta) |
| Supported Version | 1.20.1; Fabric; Client e Server; Java 17 (marcar **depois** de escolher o arquivo: a página se redesenha) |
| Related Projects | Fabric API, como **Required Dependency** (o app baixa sozinho) |
| Changelog | o bloco "Changelog" abaixo |
| Release Options | publicar sozinho quando aprovado (a escolha é do dono) |

## Description (copiar daqui)

> **Devils Den Core** is the content of the **Devils Den** modpack in a single jar: a post-apocalyptic Minecraft where electricity
> is currency and Devils Den is the last city standing. Made in Brazil. This is an Alpha, with more than a year of development
> still ahead.
>
> 👉 **To play, install the Devils Den modpack.** It brings this mod together with the right settings, the performance mods and
> the sound. This page exists so the modpack can use the mod.
>
> **What this mod adds**
> - **The night creatures.** Born from a virus, they only come out at night and hunt you. Grotesque, and never the same twice.
>   They can't be killed for good: knock one down and it gets back up. Fire, heat and sunlight are their weakness, and light
>   makes them back away.
> - **No sleeping.** The night has to pass. Beds only set where you respawn. Count the nights you survive.
> - **Loot in the furniture and in the vehicles.** No vanilla chests: food, swords, armor and shields are inside drawers,
>   shelves, cabinets, bags, suitcases, backpacks and vehicles.
> - **The wasteland.** Five dry biomes with no clean water, morning fog, sandstorms, acid rain, dry lightning, earthquakes
>   and a volcano eruption. No vanilla mobs and no Nether.
> - **The ruins.** Broken highways with abandoned traffic jams, ruined villages and metropolises, subway, railways, airports with
>   crashed planes, prisons, military bases, mines and industrial plants.
> - **The vehicles.** Cars, trucks, buses and planes left behind, rusted and dented.
> - **The interiors.** Shops, markets, pharmacies, hospitals, offices and houses with old, looted furniture.
> - **The sound of each material.** Metal sounds like metal, wood like wood, and the wind never repeats.
>
> **Inside this jar** (Fabric jar-in-jar): the modules Núcleo (core), Terra (terrain), Atmosfera (weather), Ruínas (ruins), Carros
> (vehicles), Decoração (furniture), Criaturas (creatures) and Gráficos (graphics, client only).
>
> **Requirements:** Minecraft Java 1.20.1, Fabric Loader 0.19.5 or newer, Fabric API and Java 17. Client and server. Start a new
> world: the loot is placed when the land is generated.
>
> **Credits:** the creature sounds were made with ElevenLabs (elevenlabs.io).
>
> **Follow the development:** Instagram @qlynnez_was_taken, with a development diary at every trailer.
>
> ---
>
> **Devils Den Core** é o conteúdo do modpack **Devils Den** num jar só: um Minecraft pós-apocalíptico em que a energia elétrica
> virou moeda e Devils Den é a última cidade de pé. Feito no Brasil. É uma Alpha, com mais de 1 ano de desenvolvimento pela frente.
>
> 👉 **Para jogar, instale o modpack Devils Den.** Ele traz este mod com as configurações certas, os mods de desempenho e o som.
> Esta página existe para o modpack poder usar o mod.
>
> **O que este mod traz**
> - **As criaturas da noite.** Nascidas de um vírus, só saem à noite e caçam você. Grotescas, e nunca a mesma duas vezes. Não
>   morrem de vez: derrube uma e ela se levanta. A fraqueza delas é o fogo, o calor e a luz do sol, e a luz faz elas recuarem.
> - **Sem dormir.** A noite tem de passar. A cama só marca onde você renasce. Conte as noites que você sobrevive.
> - **O loot nos móveis e nos veículos.** Nenhum baú do jogo: comida, espadas, armaduras e escudos ficam dentro de gaveteiros,
>   estantes, armários, bolsas, malas, mochilas e veículos.
> - **O ermo.** Cinco biomas secos, sem água limpa, com neblina de manhã, tempestade de areia, chuva ácida, raio seco, terremoto
>   e a erupção do vulcão. Nenhum mob do jogo e nada de Nether.
> - **As ruínas.** Rodovias quebradas com engarrafamentos abandonados, vilas e metrópoles em ruínas, metrô, ferrovias, aeroportos
>   com aviões caídos, presídios, bases militares, mineradoras e plantas industriais.
> - **Os veículos.** Carros, caminhões, ônibus e aviões largados, enferrujados e amassados.
> - **Os interiores.** Lojas, mercados, farmácias, hospitais, escritórios e casas com os móveis velhos e saqueados.
> - **O som de cada material.** O metal soa metal, a madeira soa madeira, e o vento nunca se repete.
>
> **Dentro deste jar** (jar-in-jar do Fabric): os módulos Núcleo, Terra, Atmosfera, Ruínas, Carros, Decoração, Criaturas e
> Gráficos (só no cliente).
>
> **Requisitos:** Minecraft Java 1.20.1, Fabric Loader 0.19.5 ou mais novo, Fabric API e Java 17. Cliente e servidor. Comece um
> mundo novo: o loot nasce junto com o terreno.
>
> **Créditos:** os sons da criatura foram feitos com o ElevenLabs (elevenlabs.io).
>
> **Acompanhe:** Instagram @qlynnez_was_taken, com um Diário de Desenvolvimento a cada trailer.
>
> *Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft. / Não é um produto oficial do
> Minecraft. Não é aprovado pela Mojang nem pela Microsoft, nem associado a elas.*

## Changelog (copiar daqui)

> **Devils Den Core 0.2.0 — the Alpha 1.1.** The content of the Devils Den modpack in one jar: the wasteland, the ruined cities, the
> vehicles and the furniture, and now the playable Alpha: the night creatures (born from a virus, never the same twice; knock one
> down and it gets back up; fire, heat and sunlight are their weakness), no sleeping, the night counter, loot inside furniture and
> vehicles instead of chests (food, swords, armor and shields), the sound of each material and the wind, and the Graphics Quality
> menu with 5 presets (Devils Den Shaders, based on Photon by sixthsurge, MIT; it needs Iris). Requires Fabric API. Start a new world.
> Creature sounds made with ElevenLabs (elevenlabs.io).
>
> **Devils Den Core 0.2.0 — a Alpha 1.1.** O conteúdo do modpack Devils Den num jar só: o ermo, as cidades em ruína, os veículos e
> os móveis, e agora a Alpha jogável: as criaturas da noite (nascidas de um vírus, nunca a mesma duas vezes; derrube uma e ela se
> levanta; a fraqueza é o fogo, o calor e a luz do sol), sem dormir, a contagem das noites, o loot dentro dos móveis e dos veículos no
> lugar dos baús (comida, espadas, armaduras e escudos), o som de cada material e o vento, e o menu Qualidade gráfica com 5 degraus
> (o Devils Den Shaders, baseado no Photon, de sixthsurge, MIT; pede o Iris). Pede o Fabric API. Comece um mundo novo. Os sons da
> criatura foram feitos com o ElevenLabs (elevenlabs.io).

O changelog de 22/11/2026 (a P1) substitui o de 20/11, que dizia "o módulo dos gráficos ainda é só a casca": falso desde a G1 e a G3.
⚑ A frase do ElevenLabs depende da Q46: fica com a resposta (a), sai ou muda com a (b), a (c) ou a (d).

## O que cada frase da descrição tem por trás (a conferência de 20/11/2026)

Nenhuma frase promete o que o main `afc70385` não tem (conferido de novo no `71ad5ffc` em 21/11/2026, de onde sai o jar): a criatura, o "sem dormir", a contagem das noites e as conquistas
(`mods/criaturas/src/main/resources/assets/devilsden_criaturas/lang/en_us.json`); o loot nos móveis e nos veículos e o fim dos baús
(as frentes L0 a L3, os GameTests verdes do trem de 20/11); o clima (o `fabric.mod.json` da Atmosfera); nenhum mob do jogo e nada de
Nether (os mixins da Terra); o som de cada material e o vento (as frentes S0 e S2, no main). O eco, o Sodium e o Iris
**não** são deste mod: ficam na página do pack ([[02-pagina-e-texto]]). O shader (o Devils Den Shaders, o fork do Photon) e o menu
Qualidade gráfica são do módulo dos gráficos, dentro deste jar (a G1 e a G3), e pedem o Iris: o changelog de 22/11/2026 os diz.

Vizinhos: [[00-curseforge]] · [[01-o-pacote]] · [[02-pagina-e-texto]] · [[04-lista-do-dono]]   Origem: [[curseforge-modpack]]
