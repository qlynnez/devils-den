---
title: Ficha — Devils Den (o jar único com os nossos módulos)
atualizado: 21/11/2026
cobre: a ficha do nosso mod no pack: o jar único com os 8 módulos (jar-in-jar), a versão, o lado, as dependências, o que ele mexe no jogo (os mixins), os conflitos conhecidos e por que está no pack
---

# Devils Den (o jar único)

- **Nome e origem:** o nosso código, `mods/` deste repositório; na CurseForge, o projeto de mod "Devils Den Core" (preparado em
  20/11/2026, ainda não enviado: [[../curseforge/03-o-projeto-de-mod]]). O id do jar é `devilsden`.
- **Versão exata:** `devilsden-0.1.0+1.20.1.jar` (66,0 MB), montado pelo `lab/monta_modpack.py` do build verde do trem
  ([[../curseforge/01-o-pacote]]); Fabric, Minecraft 1.20.1.
- **O que tem dentro:** os 8 módulos, cada um com o próprio `fabric.mod.json`: o `devilsden_nucleo`, o `devilsden_terra`, o
  `devilsden_atmosfera`, o `devilsden_ruinas`, o `devilsden_carros`, o `devilsden_decoracao`, o `devilsden_criaturas` e o
  `devilsden_graficos` (só no cliente). O módulo dev nunca entra.
- **Lado:** ambos (cliente e servidor).
- **Depende de:** o Fabric Loader 0.19.5 ou mais novo, o Minecraft 1.20.1, o Java 17 e o Fabric API ([[fabric-api]]).
- **O que ele mexe:** registros novos (blocos, itens, entidades, biomas, sons, estruturas) e mixins em classes do jogo. Na Terra:
  o servidor sem o Nether, o portal que não acende, o frasco que não enche nas águas contaminada e radioativa, os spawners do
  phantom, da patrulha, do gato, do cerco e do mercador desligados. Na Atmosfera: a chuva no chão; no cliente, a neblina (o `FogRenderer`), o tremor (o
  `GameRenderer`), o céu nublado (o `ClientLevel`) e a música da noite (o `Minecraft`). Nas Criaturas: o bloco posto, a
  fogueira, o ouvido do mundo (o `ServerLevel.gameEvent`), a navegação da aranha, o rastreio da entidade e, desde 21/11/2026, o
  evento de nível do servidor (o `ServerLevel.levelEvent`: um `@Inject` cancelável na cabeça, a quebra calada da silenciosa, que só
  desvia o 2001 dentro da zona dela; fora dela, o jogo segue igual); e, desde 22/11/2026, a colisão da porta e do alçapão abertos (o
  `PortaAbertaMixin` acrescenta ao `DoorBlock` e ao `TrapDoorBlock`, que no 1.20.1 não têm `getCollisionShape` próprio, a colisão vazia
  só para a criatura, com a porta ou o alçapão ABERTOS; a forma, o desenho, o caminho, o jogador e os outros bichos ficam como no jogo,
  e a porta fechada segue fechada). A conferir com outro mod: um que também mexa na colisão dessas duas classes, e as portas de outros
  mods com a colisão própria (essas ficam fora do conserto, e a folha aberta delas a segura).
- **Conflitos conhecidos:** nenhum medido. A conferir na frente dos gráficos: o Sodium e o Iris contra a neblina e o céu da
  Atmosfera (o shader desenha a névoa e o céu do jeito dele).
- **Por que está no pack:** é o pack ([[ambientacao-e-a-base]], [[pedido-alpha-jogavel]]).

Volta para: [[00-catalogo]]
