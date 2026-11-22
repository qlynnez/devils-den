---
title: Ficha — YOSBR (os padrões das opções na 1ª abertura)
atualizado: 22/11/2026
cobre: a ficha do YOSBR ("Your Options Shall Be Respected") no pack da Alpha: o arquivo exato da CurseForge (374274 / 4581910) e do Modrinth, o sha512 do cache, o lado, o que o fabric.mod.json declara, o que ele faz com a pasta config/yosbr do pack (os padrões da G3 e da S1) e o risco do options.txt criado antes pelo app
---

# YOSBR

- **Nome e origem:** YOSBR, "Your Options Shall Be Respected", de shedaniel. CurseForge: o projeto 374274
  (`https://www.curseforge.com/minecraft/mc-mods/yosbr`). Modrinth: o projeto `WwbubTsV`, a versão `KMOzdYko`.
- **Versão exata:** 0.1.2, o arquivo **4581910** da CurseForge (`yosbr-0.1.2.jar`, Release, 17.373 bytes, enviado em 12/06/2023; a
  CurseForge o marca para as versões 1.14 a 1.21.10, a 1.20.1 entre elas). Conferido na API pública da CurseForge
  (`www.curseforge.com/api/v1/mods/374274/files/4581910`) em 20/11 e em 22/11/2026. Baixado uma vez, com o sim do dono (a Q1,
  20/11/2026), para o cache fora do OneDrive (`C:\Users\pedro\.devilsden-build\cache-mods\yosbr-0.1.2\`; o sha512 começa com
  `254f2225f6446523`, o do `manifesto.json` de lá, conferido contra o Modrinth).
- **Lado:** o `environment` é `*`; na prática, cliente (o que ele copia são as opções do cliente e as configs do Iris e do Sound
  Physics).
- **Depende de:** só o Fabric Loader (`fabricloader >=0.7.8+build.189`, o `fabric.mod.json` do jar). Não pede o Fabric API.
- **O que ele mexe:** nenhum mixin e nenhum registro. Ele entra como um adaptador de linguagem (`fake_yosbr`), o gancho mais cedo do
  Loader: antes do jogo ler as opções, copia cada arquivo da pasta `config/yosbr/` para o mesmo caminho na pasta do jogo **só se o
  destino não existe**. O que o jogador já escolheu nunca é sobrescrito, nem numa versão nova do pack.
- **Licença:** LGPL-3.0-only (o `fabric.mod.json`). O pack só o referencia pelo manifest: nada é redistribuído.
- **O que o pack põe na pasta dele** (o `pack/config/yosbr/` do repositório; o único override do pack publicado, a 2.5 do plano da
  Alpha): o `options.txt` com a versão de dados 3465 da 1.20.1, as opções do degrau Baixo e o áudio direcional ligado; o
  `config/iris.properties` com o nosso shader desligado até a escolha da 1ª abertura (a G3, [[../arquitetura/24-os-graficos]]); e os 3
  arquivos do preset do Sound Physics (a S1, [[sound-physics-remastered]]). O `lab/monta_modpack.py` leva a pasta inteira aos zips de
  teste e confere o zip exportado do app contra ela (o modo `confere-export`).
- **Conflitos conhecidos:** nenhum com os outros mods do pack. ⚠ **O risco (a P1, sem medida ainda):** se o app da CurseForge criar o
  `options.txt` da instância antes da 1ª abertura, o YOSBR não copia o nosso (ele só copia o que falta). A prova é a instalação limpa
  da P1: as linhas `Applying default options for <arquivo>` do YOSBR no `latest.log` (ele escreve uma por arquivo copiado; e
  `Failed to apply default options.` se falhar) e o botão do áudio direcional já ON na tela da 1ª abertura, antes de qualquer
  clique. A tela "Escolha a qualidade gráfica" em si prova a 1ª abertura da G3 (ela nasce da falta do
  `config/devilsden/graficos.json`), não o YOSBR. No jogo de teste do dev ele não entra (a
  cópia se fez à mão, como ele faz).
- **Por que está no pack:** os padrões da Alpha jogável (o pedido do dono de 19/11/2026, [[pedido-alpha-jogavel]]) chegam ao jogador
  na 1ª abertura sem apagar as escolhas dele nas versões seguintes.

Volta para: [[00-catalogo]]
