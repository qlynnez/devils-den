---
title: O que o dono clica — a fumaça do pack de hoje e o envio do projeto de mod
atualizado: 22/11/2026
cobre: os passos do dono, um por linha, em linguagem de jogador: a parte 1 é a instalação limpa da P1 (a Q4, ~1 h 20 min, o roteiro na lista-p1; a fumaça curta de antes nunca rodou); a parte 2 envia o projeto de mod "Devils Den Core" (o jar devilsden-0.2.0+1.20.1.jar; espera o jar final da P1 e a resposta da Q46; com o sim dele, na hora; as recompensas desligadas); a parte 3, depois da aprovação do mod, monta o pack no app, faz a 2ª importação e o envia; o que ele responde ao agente no fim de cada parte
---

# O que o dono clica

O agente prepara; **quem clica e envia é o dono**, com o sim dele, na hora ([[pedido-alpha-jogavel]]). Os valores de cada campo
estão em [[03-o-projeto-de-mod]]; os arquivos, em [[01-o-pacote]].

## Parte 1 — a instalação limpa (a P1; ~1 h 20 min)

⚑ **A fumaça curta de 10 min que estava aqui (o zip de teste de 20/11 numa instância nova) nunca rodou:** em 22/11/2026, a pasta
`C:\Users\pedro\curseforge\minecraft\Instances` só tem o outro pack (Chocolate Edition). A instalação limpa da P1 a substitui, com o
jar exato que vai à CurseForge.

O roteiro, passo a passo, com o que conferir e o tempo de cada passo, é a seção 1 de `docs/design/estudos/alpha-jogavel/lista-p1.md`:
23 passos em 7 partes (importar o `DevilsDen-teste-0.2.0.zip` num perfil novo com 6 GB; a 1ª abertura com a tela da qualidade
gráfica; um mundo novo na semente 20261003; o dia na metrópole; uma noite; a memória em 4 e 8 GB; a resposta ao agente). O agente
diz quando o zip estiver pronto. Nada é enviado a lugar nenhum: o app só baixa os mods do pack.

## Parte 2 — o envio do projeto de mod (com o seu sim, na hora)

⚑ **O envio ESPERA duas coisas:** o jar final, `devilsden-0.2.0+1.20.1.jar` (a P1 o monta depois da onda de consertos e da autoauditoria, e o prova no servidor de fumaça) e a sua resposta à **Q46** (a licença dos sons do ElevenLabs). Os jars de 20/11 e de 21/11 (os `devilsden-0.1.0+1.20.1.jar`) são intermediários: **não envie nenhum deles**. A Q15 já está respondida ("ElevenLabs com crédito", 20/11/2026). Quando o agente disser que o jar final está pronto, com o MD5, siga os passos abaixo, com o seu sim. Os valores de cada campo, numa tabela: a seção 2 de
`docs/design/estudos/alpha-jogavel/lista-p1.md`.

1. Entre na CurseForge pelo navegador, na sua conta de autor.
2. Clique em **Create Project**.
3. Escolha **Minecraft** e a classe **Mods**.
4. **Name:** Devils Den Core.
5. **Summary:** copie a frase de [[03-o-projeto-de-mod]].
6. **Main category:** World Gen; as outras: Structures, Biomes, Mobs, Adventure and RPG.
7. **Logo:** escolha `C:\Users\pedro\.devilsden-build\curseforge\logo-400.png` (se a página recarregar, escolha de novo).
8. **Description:** cole o bloco inteiro de [[03-o-projeto-de-mod]] (o inglês em cima, o português embaixo, com a linha do crédito
   do ElevenLabs nos dois).
9. **License:** All Rights Reserved.
10. ⚑ **Deixe as recompensas (Rewards) da CurseForge DESLIGADAS neste projeto.** Os sons da criatura são do plano gratuito do
    ElevenLabs, que só permite o uso não comercial, e as recompensas podem contar como uso comercial.
11. Salve. O projeto nasce, ainda sem arquivo.
12. Abra a aba **Files** e clique em **Upload File**.
13. Escolha o jar final, `devilsden-0.2.0+1.20.1.jar`, na pasta `C:\Users\pedro\.devilsden-build\curseforge\envio\` (o único que
    fica nela).
14. **Depois** de o arquivo carregar (a página se redesenha): marque **1.20.1**, **Fabric**, **Client**, **Server** e **Java 17**.
15. **Display Name:** `Devils Den Core 0.2.0+1.20.1 (Alpha)`.
16. **Release Type:** Release.
17. **Related Projects:** procure **Fabric API** e marque **Required Dependency**.
18. **Changelog:** cole o bloco de [[03-o-projeto-de-mod]] (ele já tem o crédito do ElevenLabs).
19. Envie. O arquivo fica em revisão (a moderação não tem prazo; ~2.000 projetos novos por semana).
20. Mande ao agente o número do projeto (Project ID) e o link: ele anota em [[00-curseforge]] e confere o MD5 do arquivo com o
    do jar final.

Se a CurseForge recusar o nome, use **Devils Den Mods** e avise o agente.

## Parte 3 — depois da aprovação do mod (a P1)

O pack da Alpha (o 1.1.0-alpha, "Devils Den Alpha 1.1", Release) se monta **no app**: um perfil novo com o nosso mod aprovado, o
Fabric API, o Sodium, o Iris, o Sound Physics e o YOSBR, cada um no arquivo exato (o Sound Physics é o 1.5.1, um arquivo Alpha: o
app pode oferecer o 1.4.10 antes), a pasta `config/yosbr` e a memória medida na parte 1, exportado pelo **Share Profile → Export**
com só o `config/yosbr` marcado. O agente confere o zip exportado (`python lab/monta_modpack.py confere-export <zip>`); depois vêm a
2ª importação curta do zip exportado e o envio dele, com o seu sim. Os passos, com o que conferir e o tempo (~50 min): a seção 3 de
`docs/design/estudos/alpha-jogavel/lista-p1.md`.

Vizinhos: [[00-curseforge]] · [[01-o-pacote]] · [[03-o-projeto-de-mod]]   Origem: [[curseforge-modpack]]
