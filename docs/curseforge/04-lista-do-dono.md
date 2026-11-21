---
title: O que o dono clica — a fumaça do pack de hoje e o envio do projeto de mod
atualizado: 20/11/2026
cobre: os passos do dono, um por linha, em linguagem de jogador: a parte 1 importa o zip de teste numa instância nova do app da CurseForge (a Q4, ~10 min) e a parte 2 envia o projeto de mod "Devils Den Core" (espera o jar final da P1 e a resposta da Q46; com o sim dele, na hora; as recompensas desligadas); o que ele responde ao agente no fim de cada parte
---

# O que o dono clica

O agente prepara; **quem clica e envia é o dono**, com o sim dele, na hora ([[pedido-alpha-jogavel]]). Os valores de cada campo
estão em [[03-o-projeto-de-mod]]; os arquivos, em [[01-o-pacote]].

## Parte 1 — a fumaça: o pack de hoje numa instância nova (~10 min)

Serve para provar que o app baixa e instala o pack sozinho (o Fabric API certo, o Sodium, o Iris, o Sound Physics e o YOSBR) e
que o jogo abre com o nosso jar. Nada é enviado a lugar nenhum. O integrador entrega esta parte fora de uma medida da "máquina
sozinha" (o jogo do teste disputa a máquina com ela).

1. Se outro Minecraft estiver aberto, espere ele fechar (dois jogos juntos disputam a memória).
2. Abra o app da CurseForge e entre na parte do Minecraft.
3. Clique em **Import** (ao lado de **Create Custom Profile**) e escolha **Import Profile .zip**.
4. Escolha o arquivo `C:\Users\pedro\.devilsden-build\curseforge\teste\DevilsDen-teste-0.1.0.zip`.
5. Se o app avisar que há arquivo de fora da CurseForge, escolha **All Files** (é o nosso jar, só neste teste).
6. Espere o perfil **Devils Den teste 20261120** terminar de baixar.
7. Clique em **Play** e, no launcher, em **Play** de novo.
8. Na tela de título: **Options → Music & Sounds** e veja se **Directional Audio** está **ON** (o YOSBR copiou o padrão nosso).
9. **Singleplayer → Create New World**, modo Survival, e crie.
10. Ande um minuto pelo mundo e feche o jogo.
11. Responda ao agente em 3 linhas: o jogo abriu? o mundo nasceu? o Directional Audio estava ON? (O log o agente lê sozinho.)

Se o jogo **não abrir**, repita do passo 3 com `DevilsDen-teste-0.1.0-minimo.zip` (só o Fabric API, o YOSBR e o nosso jar) e diga
qual dos dois abriu.

## Parte 2 — o envio do projeto de mod (com o seu sim, na hora)

⚑ **O envio ESPERA duas coisas:** o jar final (a P1 o monta depois da onda de consertos e da autoauditoria, e o prova no servidor de fumaça) e a sua resposta à **Q46** (a licença dos sons do ElevenLabs). Os jars de 20/11 e de 21/11 são intermediários: **não envie nenhum deles**. A Q15 já está respondida ("ElevenLabs com crédito", 20/11/2026). Quando o agente disser que o jar final está pronto, com o MD5, siga os passos abaixo, com o seu sim.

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
13. Escolha o jar final que o agente indicar, na pasta `C:\Users\pedro\.devilsden-build\curseforge\envio\`.
14. **Depois** de o arquivo carregar (a página se redesenha): marque **1.20.1**, **Fabric**, **Client**, **Server** e **Java 17**.
15. **Display Name:** Devils Den Core, a versão do jar final e "(Alpha)" (o agente diz o texto).
16. **Release Type:** Release.
17. **Related Projects:** procure **Fabric API** e marque **Required Dependency**.
18. **Changelog:** cole o bloco de [[03-o-projeto-de-mod]] (ele já tem o crédito do ElevenLabs).
19. Envie. O arquivo fica em revisão (a moderação não tem prazo; ~2.000 projetos novos por semana).
20. Mande ao agente o número do projeto (Project ID) e o link: ele anota em [[00-curseforge]] e confere o MD5 do arquivo com o
    do jar final.

Se a CurseForge recusar o nome, use **Devils Den Mods** e avise o agente.

## Parte 3 — depois da aprovação do mod (a P1)

O pack da Alpha (o 1.1.0-alpha, Release) se monta **no app**: um perfil novo com o nosso mod aprovado, o Fabric API, o Sodium, o
Iris, o Sound Physics e o YOSBR, exportado pelo **Share Profile → Export**. A P1 traz essa lista quando o mod estiver aprovado.

Vizinhos: [[00-curseforge]] · [[01-o-pacote]] · [[03-o-projeto-de-mod]]   Origem: [[curseforge-modpack]]
