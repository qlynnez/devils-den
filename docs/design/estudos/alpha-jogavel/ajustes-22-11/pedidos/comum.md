# O pedido comum das frentes dos 5 defeitos (22/11/2026)

atualizado: 28/11/2026
cobre: as regras que valem para as 5 frentes dos defeitos que o dono achou jogando a Alpha (B1 a B5): o que ler, o ramo, as travas, o build, as fotos, as digitais, o custo, o relatório

> O integrador manda cada subagente ler este arquivo e o pedido da frente dele (`B1.md` a `B5.md`, nesta pasta). O dono decidiu às ~19:05
> de 22/11/2026: "só os 5 defeitos primeiro"; a jogabilidade (o nascer pela dificuldade, os assentamentos, o susto, as tochas) vem depois.

1. **Quem e o que ler.** Você é o subagente de UMA frente do projeto Devils Den, um modpack de Minecraft 1.20.1 com Fabric e nomes Mojmap.
   Escreva sempre em português.
   - Leia o `CLAUDE.md` da raiz, o pedido do dono (`docs/design/04-ajustes-da-alpha.md`), este arquivo, o pedido da sua frente e a seção do
     seu item no escopo (`docs/design/estudos/alpha-jogavel/ajustes-22-11/escopo.md`). O escopo tem a causa com o arquivo:linha, o conserto
     proposto e os riscos; confira tudo no código antes de mudar.
   - Mantenha o contexto abaixo de ~250 mil tokens.
   - Nunca leia nem liste `_Produtor de Conteúdo LinkedIn/`; nunca imprima `*.env`; a lore (`docs/lore/`) é intocável.
2. **Do começo ao fim.** Você cria, verifica e julga. As ressalvas do integrador e da revisão voltam a você pelo SendMessage.
3. **O ramo.** O worktree sai do main de agora (o `main`, com estes pedidos), fora do OneDrive e sem as pastas pesadas:

       cd "/c/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den"
       git worktree add --no-checkout -b ajuste-<id> /c/Users/pedro/.devilsden-build/wt-ajuste-<id> main
       cd /c/Users/pedro/.devilsden-build/wt-ajuste-<id>
       git sparse-checkout set --no-cone '/*' '!/docs/design/fotos/' '!/docs/video/' && git checkout ajuste-<id>

   - A pasta de build é `C:\Users\pedro\.devilsden-build\wt-ajuste-<id>-build` (o `DEVILSDEN_BUILD`).
   - Antes de mudar um arquivo, tome a trava das famílias do seu pedido:
     `bash /c/Users/pedro/.devilsden-build/integrador/familia.sh toma <id> <família...>`. Solte só no fim.
   - Mude só os arquivos das suas famílias.
   - Nenhum commit no main. Faça um commit de WIP no seu ramo a cada passo, com a linha `Co-Authored-By: Claude Opus 5.5
     <noreply@anthropic.com>` no fim da mensagem.
4. **A API.** Consulte o MCP `mcmodding` (o 1.20.1) e o código do jogo (`python lab/fonte_mc.py Classe`). Quem decide é o compilador.
5. **O build.**
   - Na vaga leve, rode só os testes das classes que você mudou:
     `bash /c/Users/pedro/.devilsden-build/integrador/vaga_leve.sh <id> <worktree>/mods <pasta de build> :<módulo>:test --tests '<Classe>'`.
   - As suítes inteiras, o build inteiro e os GameTests vão no trem do integrador. Nunca rode uma vaga leve enquanto ele roda (a vaga
     espera sozinha).
   - Use `--offline` (a vaga já põe). Nenhum teste afirma tempo.
   - Uma vaga leve por worktree de cada vez: duas no mesmo worktree apagam os resultados uma da outra (a J2, 28/11/2026). Para parar
     uma vaga, mate o processo dela pelo PID: o `TaskStop` não mata o `vaga_leve.sh` filho.
6. **As fotos no jogo.**
   - As fotos vêm de um roteiro em `mods/dev/roteiros/`, num MUNDO NOVO: o `rodada_em.sh` apaga o save `teste_*` antes, porque a foto só
     prova em mundo novo (a lição `foto-de-mudanca-so-em-mundo-novo`). O comando:
     `bash /c/Users/pedro/.devilsden-build/integrador/rodada_em.sh <worktree> <pasta de build> <roteiro>`.
   - A rodada espera a vez sozinha, na fila do cliente. Cada chamada fica abaixo de 90 min.
   - As medidas de FPS vão dentro do `maquina_sozinha.sh`.
   - As fotos vão para a prancha (`python /c/Users/pedro/.devilsden-build/integrador/prancha_fotos.py`), sempre ANTES e DEPOIS, do mesmo
     lugar e de perto.
7. **As digitais.** As 79 digitais do mundo (`digitais-*.txt` no trem) só mudam onde o seu pedido diz. Toda mudança tem prova.
8. **As regras do dono.**
   - Nenhuma água gerada, nenhum mob nem baú do jogo, nada gerado aceso.
   - Nada com cara de padrão, o envelhecimento de 200 anos e nenhuma restrição inventada.
   - O que for escolha sua e não do dono, marque como proposta. O padrão escrito no seu pedido vale até o dono mudar.
9. **A lista.** A 1ª tarefa é a lista da frente (`docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-<id>.md`). Cada linha diz o que
   muda, onde (o arquivo:linha) e a prova. Ela vai junto no 1º commit, e o trabalho segue sem esperar o integrador.
10. **O fim.**
    - Nenhum corte calado.
    - O documento da arquitetura que descreve o que você mudou fica atualizado. Uma lição nova (em `docs/aprendizados/`, com as duas
      linhas do índice e a contagem) entra só se ela responder uma classe de propostas futuras.
    - O `python lab/t_docs.py` passa no worktree. Solte as travas das famílias.
    - O custo vem do `python /c/Users/pedro/.devilsden-build/integrador/custo_da_frente.py <a sua transcrição .jsonl>`; ~9 M eq fazem 1
      ponto da semanal. Ao chegar no teto do seu pedido, pare num ponto seguro e relate.
    - O relatório final é a sua resposta. Ele traz:
      - o ramo e o último commit;
      - o que mudou, com os arquivos;
      - os testes rodados e o resultado;
      - as pranchas (os caminhos);
      - o que as digitais devem fazer no trem;
      - o custo;
      - os riscos;
      - o que o integrador precisa conferir.
