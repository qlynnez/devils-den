# Pedido da frente AA: a autoauditoria da Alpha

atualizado: 19/11/2026
cobre: o pedido pronto da AA (anel 1; todos os pedidos), em 2 pacotes: a medida e os consertos (o medidor cheio, o censo, as noites com tudo junto, os consertos aos mesmos agentes, a 2ª noite do dono) e a revisão independente com a reverificação; os fatos, as famílias, os contratos, as provas, o pronto quando, o alvo e o teto, e as regras do pedido comum que valem aqui

> O integrador cola este arquivo inteiro num subagente novo para o pacote 1 **quando as frentes do corte que o dono escolher (Q5) estiverem no
> main**, e monta o pacote 2 (o workflow só de leitura) depois. O plano é `docs/design/estudos/alpha-jogavel/plano.md` (a 3.7); o pedido comum
> canônico é a seção 3.0.

## 1. As regras que valem aqui (do pedido comum; o canônico é o `plano.md` 3.0)

1. **Quem e o que ler.** Você é o subagente de UM pacote desta frente do projeto Devils Den: um modpack de Minecraft 1.20.1, Fabric, nomes
   Mojmap. Escreva sempre em português. Leia o `CLAUDE.md` da raiz, o pedido do dono inteiro (`docs/design/03-alpha-jogavel.md`), este pedido,
   o plano (as seções 1, 2 e 3) e as listas das frentes (`lista-<id>.md`). Abra um relatório só pela seção que precisar; o contexto abaixo de
   ~250 mil tokens. Nunca leia nem liste `_Produtor de Conteúdo LinkedIn/`; nunca imprima `*.env`; a lore é intocável.
2. **Do começo ao fim do pacote** você confere e julga; **os consertos voltam aos MESMOS agentes das frentes** (o SendMessage, pelo integrador);
   você não conserta o código das frentes.
3. **O ramo.** Só leitura nas famílias de todas; o worktree de medida fora do OneDrive (`C:\Users\pedro\.devilsden-build\wt-alpha-aa`); nenhum
   commit no main.
4. **O build** pelo trem; as medidas com a trava `maquina-sozinha`; as noites medidas uma por roteiro, num mundo `medida_alpha_aa_<n>`, com o passo
   `limite`; cada chamada do `rodada_em.sh` abaixo de 90 min.
5. **O custo** em M eq, pela transcrição (1,25 × o cache novo + 0,1 × o cache lido + 5 × a saída, cada mensagem uma vez pelo `message.id`); **o
   custo dos workflows sempre em M eq pela transcrição, nunca em tokens da notificação**; no teto, o ponto seguro.
6. **As digitais:** o conserto que anda a digital de outra frente volta pelo trem, que remede.
7. **As regras do dono** valem em toda linha (o `plano.md` 3.0 item 8); a lógica aprovada: a lista, a variação medida, as fotos, a autoauditoria
   com a revisão independente ([[decoracao-aprovada-replicar]]).
8. **Nenhum corte calado;** o salvamento (o fsck, o bundle, a memória) e os docs pelo integrador; o fim com o julgamento, o custo e a passagem.

## 2. O que o dono pediu

"o jogador, ele tem que ter medo da noite" (`:39`); a lógica que ele aprovou na decoração: "a lista, a variação medida, as fotos, a autoauditoria"
([[decoracao-aprovada-replicar]]); os 4 pedidos e a publicação (`:57-97`).

## 3. O que existe (FATO)

- A autoauditoria da decoração (13 e 14/11/2026): o medidor cheio e 11 consertos; **a revisão independente (um workflow só de leitura, um cético por
  achado) achou 9 problemas que os testes verdes escondiam**; a reverificação achou 20 miudezas; tudo voltou à mesma agente; a agente custou ~76,6 M
  eq e a frente inteira ~92,8 M eq; com a revisão e a reverificação convertidas, ~130 M eq ([[autoauditoria-final-feita]]; [[estimar-custo-antes]],
  a 20ª medida) [crit-proc 2.10].
- O passo `entregar` do roteiro termina sem fechar o jogo e devolve o teclado e o mouse ao dono (`docs/arquitetura/05-ferramentas-de-teste.md:37`).
- As listas das frentes (`lista-<id>.md`), o censo da L0, o jogador sintético e as noites medidas da V5, o FPS da E1, da G0, da G1 e da G3, as
  gravações da S0 a S2 e da V6.
- O que a noite parada prova e o que só o jogador de teste, o sintético e o dono provam está no doc 21 (a V5).

## 4. O que entra

### Pacote 1: a medida e os consertos
1. **O medidor cheio:** todas as listas (as criaturas, o loot, o som, os gráficos) conferidas no mundo e nas medidas, com a meta de zero cortes; cada
   "não feito" com o porquê e a frente.
2. **O censo:** 0 baús do jogo numa amostra que tinha baús; todo papel × nível com loot; os vasculháveis da decoração, do Carros e das Ruínas.
3. **As noites medidas com tudo junto** (a criatura, o loot, o som, o shader), uma por roteiro, com o jogador de teste; o jogador sintético de novo
   (as metas por política); nada no disco ao meio-dia; o custo do tique.
4. **Os consertos** devolvidos aos MESMOS agentes (pelo integrador).
5. **A 2ª noite do dono** (Q23), depois dos consertos: um mundo novo do zero, pelo `entregar`, com a lista do que olhar e as 3 notas por noite (medo,
   tédio, frustração); as ressalvas dele viram pacotes.
6. **As pranchas** do dono numa leva só (as criaturas, o loot, os degraus) e o kit de escuta final (o eco, o vento, a voz).

### Pacote 2: a revisão independente e a reverificação
1. **A revisão independente:** um workflow só de leitura, um cético por achado (o molde da decoração), sobre o corte inteiro (o código, as provas, as
   listas, os docs).
2. **A reverificação** dos consertos.
3. O custo de cada workflow em M eq, pela transcrição.

## 5. Os arquivos e as famílias

Só leitura nas famílias de todas; os consertos voltam às frentes donas; os docs e a memória pelo integrador.

## 6. Os contratos

Com todas as frentes (os consertos pelo integrador); com a P1 (a lista da instalação limpa e o servidor de fumaça); com o dono (a 2ª noite, as
pranchas, o kit).

## 7. As provas

O medidor cheio verde; o censo; as noites medidas com tudo junto e o sintético dentro das metas; a revisão e a reverificação resolvidas; a noite do
dono feita.

## 8. As digitais

Remedidas pelo trem a cada conserto.

## 9. Os riscos

Os testes verdes que escondem defeito (a revisão independente achou 9 na decoração); o conserto que anda a digital de outra frente (o trem remede);
a noite do dono na fila dele (o vão da cota).

## 10. O custo e os pacotes

Alvo 120, teto 160 M eq (a AA da decoração mediu ~130); ~14 a 22 h; 2 a 3 builds; 2 a 3 rodadas. **2 pacotes em série**: o 1 (a medida e os
consertos, ~80, teto ~105) e o 2 (a revisão e a reverificação, ~40, teto ~55). Corre sobre o corte que o dono escolher (Q5).

## 11. Pronto quando

A lista inteira conferida; a revisão e a reverificação resolvidas; a 2ª noite do dono feita e as ressalvas em pacotes; o salvamento feito.

## 12. Ler só se precisar

[lev-processo §5.2] (a revisão da decoração); a memória [[autoauditoria-final-feita]]; o `plano.md` 2.1 (a tabela dos números) e 4.5 (a cota).
