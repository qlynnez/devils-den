# A crítica da cobertura: o pedido da Alpha e as regras do dono contra o plano

atualizado: 19/11/2026
cobre: a crítica independente (só leitura) da cobertura do `plano-rascunho.md` da Alpha jogável. Ela compara o pedido de 19/11/2026, frase a frase, com o plano: o que ficou de fora, o que foi reduzido sem o sim do dono e o que o plano inventou como requisito. Confere também as regras do dono na memória e a trava de coerência (as duas versões e um padrão em cada conflito). São 20 achados, cada um com a correção

19/11/2026, à noite · o crítico de cobertura da frota de planejamento da Alpha. Só leitura no projeto e na memória; o único arquivo
escrito é este. **FATO** = lido, medido ou citado (`caminho:linha`); **PROPOSTA** = ideia deste crítico, para o planejador e o dono.
As linhas do pedido vêm como `:NN` (`docs/design/03-alpha-jogavel.md:NN`); as do plano, como `plano:NN` (`plano-rascunho.md`).

---

## 0. Em uma tela

**O veredito.** O plano cobre os 4 pedidos e a publicação, com uma frente para cada frase importante. Os padrões estão escritos, e 8
conflitos com regras antigas aparecem na 1.3, cada um com as duas versões e um padrão. Mas a cobertura tem três furos graves:

1. **C1 (alta):** a leitura estrita do loot tira **o balde de água e as sementes**. O plano diz que "as consequências estão na 1.3"
   (`plano:220`), mas a 1.3 não as traz. Pela decisão do dono de 03/10/2026, o balde do loot é **a única água do jogo**
   ([[agua-nao-gerada]]), e "a comida vem do loot e das plantas" ([[sem-mobs-comuns]]).
2. **C2 (alta):** o diretor do plano **encerra a caçada** no pico e manda a criatura ao bastidor. A lore intocável diz que ela "não vai
   parar até isso conseguir te infectar" (`docs/lore/02-o-virus-noturno.md:40-41`), e o dono diz "tudo o que você pode fazer é só
   deixá-la meio atordoada" (`:40`). O conflito não aparece na 1.3, e nenhuma pergunta o leva ao dono.
3. **C3 (alta):** dos blocos das Ruínas que guardariam, cerca de 23 no levantamento, o plano cobre só 2, e na parte 2. Nenhuma frente
   toca o resto. O dono disse "**Todos** os blocos de decoração que, teoricamente, conseguem guardar um item" (`:74-75`), e o próprio
   plano promete "a lista inteira [...] não uma parte" (`plano:194`).

| gravidade | quantos | os achados |
|---|---|---|
| alta | 3 | C1, C2, C3 |
| média | 10 | C4 a C13 |
| baixa | 7 | C14 a C20 |

**O que corrigir antes de o plano ir ao dono:** primeiro os três de alta (as linhas novas na 1.3 e o escopo da L1). Depois vêm a C6
(o fogo e a luz lidos contra o `:40`), a C13 (as perguntas que a frase do dono já responde) e a C4 (a ordem dos 4 pedidos). O resto
cabe nas frentes.

---

## 1. Como li

- **O pedido:** inteiro. **O plano:** inteiro (1.768 linhas).
- **Os relatórios:** os trechos que decidem a cobertura:
  - `levantamento-loot.md` §2 e §3;
  - `levantamento-criatura.md` §2, §9 a §12;
  - `pesquisa-loot.md` §1 e §8;
  - `pesquisa-terror.md` §0 e §1, e as linhas 284, 477 e 498;
  - `pesquisa-som.md` §0, §4.2, §9 e §10;
  - `pesquisa-shaders.md` (as linhas 123 a 139, 167 e 449 a 450);
  - `pesquisa-pacote.md` §1.5 e §6;
  - `levantamento-processo.md` §2.
- **A memória:**
  - as 11 regras do pedido desta crítica;
  - `pedido-alpha-jogavel`, `ambientacao-guardada-para-depois`, `plano-antigo-em-espera`;
  - `narracao-pelo-elevenlabs`, `arte-texturas-e-modelos`, `medido-no-jogo-vale`;
  - `cota-semanal-ate-75`, `semana-dupla-19-a-26-11`, `ordem-depois-do-m4a2`, `respostas-dos-75`, `letras-e-simbolos-liberados`;
  - `estimar-custo-antes` (o começo).
- **A lore:** `docs/lore/00` a `02`, só lida.
- **O código e os dados, para conferir antes de afirmar:**
  - `lab/gera_loot.py` (o cabeçalho e as tabelas);
  - o `BlocoGuardado.java` e as 282 tabelas de drop dos blocos da decoração;
  - `lab/gera_terra.py` (o cascalho);
  - `ermo_de_pedra.json`;
  - `docs/arquitetura/06-o-chao-do-mundo.md` (o vulcão);
  - `docs/design/02-roteiro-capitulo-1.md` (a proporção dos biomas);
  - `docs/video/trailer-03-fora-das-cidades.md`;
  - `docs/design/estudos/decoracao3/lista.md:1389-1390`;
  - `docs/curseforge/00-curseforge.md:27`.
- **A régua da gravidade:**
  - **alta**: uma frase ou regra do dono quebrada ou cortada sem o sim dele, ou um conflito com regra antiga sem as duas versões;
  - **média**: um corte ou acréscimo tratado pela metade (perguntado sem o contexto, ou o plano contradizendo a si mesmo);
  - **baixa**: uma linha que falta ou a precisão do texto, com o padrão já certo.
- **O que não fiz:** nada compilou, nada abriu o jogo, nada foi baixado. A pasta `_Produtor de Conteúdo LinkedIn/` não foi lida.

---

## 2. O pedido, frase a frase, contra o plano

| a frase do dono | no plano | a cobertura | achado |
|---|---|---|---|
| publicar "de forma que os jogadores consigam jogar" (`:18-21`, `:104-105`); "sobreviver às noites" (`:11`, `:81-82`) | P0, P1, todas | coberto | — |
| guardar a ambientação na memória (`:23-28`, `:99-102`) | não está na 1.1 | coberto **fora** do plano. FATO: a memória `ambientacao-guardada-para-depois` foi gravada em 19/11/2026 às 20:02 | C15 |
| a ordem: "começar adicionando inimigos" (`:30`), "focasse nessa frente agora" (`:44`), "o primeiro recurso" (`:57`), "segunda edição" (`:59`), "terceiro" (`:84`), "quarta edição" (`:90-91`) | a 1.1 cita só o `:57` (`plano:121`); a 1ª leva tem pacotes dos pedidos 1, 2, 3 e 4 | **não registrada** | C4 |
| "essa criatura" da sessão de conteúdo (`:30-32`) | V1 (o `lab/video/criatura.py`) | coberto; a Q1 pergunta o que a frase já diz | C13 |
| "pele meio escura" (`:31`) × a lore "toda preta" | Q2 | coberto com pergunta; fora da 1.3 | C14 |
| "aparece apenas à noite" (`:34`) | V0, V5 (o relógio) | coberto | — |
| sem dormir (`:34-36`) | V0 item 7 (o `ALLOW_SLEEPING`; a cama marca o ponto, Q19) | coberto | — |
| "não tão rara, mas não tão comum [...] sabe medir" (`:36-37`) | V5 (o diretor, a calibração), Q11 | coberto com padrão e pergunta; a escalada é acréscimo perguntado | — |
| "tem que ter medo da noite" (`:39`) | V5, V6, S2, G1 | coberto | — |
| "não pode ser facilmente eliminada [...] só deixá-la meio atordoada [...] volta a te perseguir" (`:39-41`) | V0, V4 | o não morrer está coberto. Mas o "tudo o que você pode fazer" esbarra no bastidor (C2) e nas zonas de luz e calor (C6) | C2, C6 |
| a fraqueza: "o fogo, calor e a luz do sol" (`:41-42`) | V4, V5 | coberto. O "ela apaga o fogo" vai contra ela (C6); os vulcões viram abrigo (C7) | C6, C7 |
| "nunca se sinta no mesmo lugar duas vezes [...] para os inimigos" (`:44-47`) | V2, V5 | coberto; o timbre de alarme comum a todas vai contra | C8 |
| o vírus que gera matéria "para crescer e se expandir" (`:50-51`) | V2 (a massa, a idade fixa) | **reduzido**: o crescer de uma noite para outra saiu | C5 |
| "as formas mais bizarras, mais grotescas [...] nunca [...] a mesma criatura duas vezes" (`:52-55`) | V2 (o genoma, a memória por jogador) | coberto no genoma. Reduzido: os planos 4 a 6 (Q3) e os restos do hospedeiro (a Q4 com o padrão "não"). E o "volta a MESMA" contradiz | C5, C10, C20 |
| "caçam o jogador [...] dificultar um pouco mais a sobrevivência" (`:57`) | V4 | coberto | — |
| "remover todo o baú de madeira [...] do jogo. Não existem mais esses baús no mapa" (`:59-60`) | L0, L1 (a rede, as receitas, o bônus, o censo) | coberto; a Q41 é redundante | C13 |
| "gaveteiros, estantes, gavetas, bolsas, malas, mochilas" (`:62-67`) | L1, L2 | coberto; o "vasculhar" das gavetas e das estantes não foi perguntado | C19 |
| "carros, motos, caminhões, aviões, etc." (`:68-72`); "qualquer tipo de veículo pode ter loot" (`:74`) | L2 | **reduzido**: "com compartimento"; as motos sem linha; os trens e os contêineres na parte 2 | C11 |
| "Todos os blocos de decoração que, teoricamente, conseguem guardar" (`:74-75`) | L1 | **reduzido em silêncio**: das Ruínas, só 2 blocos, na parte 2 | C3 |
| "puramente em comida e armas de defesa padrão [...] espadas, armadura e comida" (`:77-79`) | L0 (a leitura estrita; o escudo, Q29) | coberto. A consequência na água e na plantação não passou pela trava | C1 |
| o eco "dos seus passos" e "da criatura" (`:84-86`) | S1 (o Sound Physics Remastered) | coberto | — |
| "o barulho do vento não ser repetitivo" (`:86-87`) | S2 | coberto (o humor das ruínas é acréscimo, dentro da "ambientação sonora") | — |
| o metal soa metal, a madeira soa madeira (`:87-89`) | S0 | coberto em parte: os materiais novos usam os sons do jogo em outro tom; a gravação ficou para depois sem a linha "não feito"; o Presence Footsteps saiu | C18, C20 |
| "configurar a qualidade dos gráficos, do mais baixo até o mais alto [...] do mais realista ao mais básico" (`:92-94`) | G0 a G3 | coberto. O Ultra perdeu a sombra dos veículos; o Sodium Extra e o Distant Horizons ficaram fora sem pergunta | C12, C18 |
| "usar algum recurso de shader [...] baixar isso e criar o nosso próprio" (`:96-97`) | G1, G2 (o Photon no último commit MIT) | coberto (o sim do download na Q60) | — |
| "planejar [...] já começar a fase de implementação e não se preocupar com a cota" (`:105-107`) | 0.5, 4.4, 4.5 | coberto; o custo não vai na mensagem única | C16 |

---

## 3. As regras do dono na memória

| a regra | o que diz (FATO) | o que o plano faz | as duas versões e o padrão? | achado |
|---|---|---|---|---|
| [[sem-mobs-comuns]] | "nenhum mob comum"; "sem animais, a comida vem do loot e das plantas" (`sem-mobs-comuns.md:23`) | os mobs do jogo seguem fora (`plano:238`) | sim para os mobs; **não** para a comida "das plantas" | C1 |
| [[agua-nao-gerada]] | a água "só não é **gerada**"; o balde do loot "funciona normalmente"; "a água vira um recurso raro do loot" (`agua-nao-gerada.md:16-21`) | tira o balde do loot (`plano:220`, Q28); escreve "água nenhuma" no pedido comum (`plano:695`) | **não** | C1, C17 |
| [[sem-minerios-por-enquanto]] | nenhum minério; "sem ferro, não há balde" (`:23-25`) | nenhum minério novo; o ferro vem do derretido (`plano:241`) | sim, para a lanterna. O "sem diamante" usa a regra além do que ela diz | C10 |
| [[nada-com-cara-de-padrao]] | "nenhum detalhe obrigatório em todos"; "uma chance por objeto [...] e meça" (`:21-23`) | a V2 diz "nenhum traço em 100%" (`plano:928-929`), mas a V6 põe "o timbre de alarme comum a todas" (`plano:1079-1080`) | **não** | C8 |
| [[lore-intocavel]] e `docs/lore/02` | não alterar, não completar; "ancorar na lore e citar o trecho" (`lore-intocavel.md:23-25`) | a lore não muda. Mas três mecânicas vão contra ela ou adiantam o que ela adiou: o bastidor contra o "não vai parar" (`:40-41`), os vulcões que ela guardou "para outro momento" (`:43-47`) e o "toda preta" (`:38`) | **não** nos três | C2, C7, C14 |
| [[sem-restricoes-inventadas]] | "Se não for [a regra dele], o item entra" (`:67-70`); "um mod gratuito, não comercial" (`:14-15`); as perguntas inúteis "irritam o dono" (`:66`) | a Q4 com o padrão "não" sem razão; o "sem diamante" como status quo; a Q42 ignora o "não comercial"; oito perguntas já respondidas; "nenhuma marca real" | **não** | C9, C10, C13, C17 |
| [[decoracao-aprovada-replicar]] | a lista, a variação medida, as fotos, a autoauditoria; os 200 anos em todo material (`:26-30`) | o pedido comum 3.0 nos itens 9 e 10, e a AA; o loot "sempre gasto" | sim. As listas agora nascem dentro de cada frente, conferidas pelo integrador: uma adaptação aceitável | — |
| [[virus-noturno-e-dia-z]] | "a lanterna e a fogueira são defesa (quando apagam, ela avança)" (`:25-26`) | lido como "ela apaga a tocha e a fogueira" (`plano:211`, `:365`, Q10) | a luz, sim (`plano:235`); o "apagam", lido ao contrário | C6 |
| [[loot-overhaul-futuro]] | sem baú do jogo; itens exclusivos depois (`:13-15`, `:33-35`) | a 1.3 na linha 3 (`plano:237`) | sim | — |
| [[lancamentos-e-trailers]] | o Fear The Reaper era o terror (`:15-16`, `:36-37`) | a 1.3 na linha 2 (`plano:236`), a Q55. A versão "Alpha 1.1" tem razão (a 1.0 foi enviada em 30/10: `docs/curseforge/00-curseforge.md:27`) | sim | — |
| [[sem-fogo-nem-lava]] | as quedas só com o queimado; "nada aceso" no que se gera | a 1.3 na linha 6 (`plano:240`): a regra é da geração. FATO: o mundo já gera o fogo verde nos vulcões (`06-o-chao-do-mundo.md:150`, `:174`), anterior à regra | sim | (C7) |
| [[medido-no-jogo-vale]] | "vale o medido, sem perguntar"; "as perguntas só para o que muda o jogo de verdade" (`:11-17`) | a Q6 pergunta os ~2,4 m do texto contra os 2,2 m medidos | não se aplica (a regra manda não perguntar) | C13 |
| [[narracao-pelo-elevenlabs]] | o gratuito "não tem licença comercial e pede o crédito 'elevenlabs.io' [...] avisar o dono antes de publicar" (`:27-28`) | a Q42 e o portão da V6 (`plano:1083-1084`); o crédito não está nos créditos da V6 | parcial | C9 |
| [[cota-semanal-ate-75]] | o teto de 75% voltou em 14/11; suspenso para a Alpha (`:58-60`, `:71-73`) | a 1.1 (`plano:201`) | só na 1.1 | C14 |
| [[letras-e-simbolos-liberados]] | "a resposta 12 [...] segue" (a marca sem o nome: `:17-18`) | "nenhuma marca real" (`plano:695`) | mais estrito que o dono | C17 |
| [[ordem-depois-do-m4a2]] | as animações por último | a 1.3 na linha 5 (`plano:239`) | sim | — |
| [[plano-antigo-em-espera]] | o M4b: "o botão direito abre o porta-malas (por trás) ou a porta (pelo lado) [...] uns já saqueados" (`:22-25`) | a L2 (o lado do clique, os saqueados) | sim | — |

---

## 4. Os achados

### C1 · ALTA · O balde de água e as sementes saem do loot sem passar pela trava
- **Onde:** `plano:220` (a 1.2 diz "as consequências estão na 1.3"); a 1.3 (`plano:229-242`, só a linha da lanterna, `:241`); a Q28
  (`plano:1646`); o pedido comum, item 8 (`plano:695`, "água nenhuma").
- **O problema (FATO):**
  - O cabeçalho do gerador registra as duas regras do dono:
    - "A comida importa: nao ha animais (memoria sem-mobs-comuns), a comida vem do loot e das plantas" (`lab/gera_loot.py:13`);
    - "O balde de agua e' raro, e funciona normalmente (memoria agua-nao-gerada)" (`:14`).
  - As tabelas de hoje têm o balde de água (`:51`, `:62`, `:72`, `:141`) e as sementes (`:48-49`, `:71-72`).
  - O dono escolheu, em 03/10/2026, que o balde achado no loot "funciona normalmente". A razão registrada: "a água vira um recurso
    raro do loot" (`agua-nao-gerada.md:16-21`).
  - Sem água gerada, o balde do loot é a única água do jogo, e dois baldes fazem uma fonte infinita. A pesquisa do loot avisou que
    "as sementes, o balde de água, as pepitas" sustentam a sobrevivência (`pesquisa-loot.md:118-119`, `:127-133`, `:604-606`).
  - O plano tira o balde e as sementes. A 1.2 promete as consequências na 1.3, e a 1.3 não as traz. A Q28 lista "o balde, as
    sementes" sem dizer ao dono que, sem eles, **não há água nenhuma no jogo**: nem fonte, nem plantação irrigada. A batata e a
    cenoura ainda plantam a seco, mais devagar: 1 em 7 contra 1 em 3 por tique, pela conta da pesquisa (`pesquisa-loot.md:131-133`).
  - O "água nenhuma" do pedido comum, colado nas 23 frentes, apaga a diferença entre "não gerada" e "não existe".
- **A correção (PROPOSTA):**
  - Uma linha nova na 1.3, com as duas versões:
    - de um lado, [[agua-nao-gerada]] (03/10/2026: o balde do loot funciona; a água é "recurso raro do loot"),
      [[sem-mobs-comuns]] ("a comida vem do loot e das plantas") e `lab/gera_loot.py:13-14`;
    - do outro, o `:77-79`, "puramente em comida e armas de defesa [...] espadas, armadura e comida".
  - O padrão até a resposta: **o balde de água e as sementes ficam, raros, nas tabelas de COMIDA**; o resto sai (o papel, o barbante,
    a vela...). A razão: o "puramente" vem dito junto da recusa das armas de fogo (`:78-79`), e tirar a única água do jogo muda uma
    decisão antiga dele sem perguntar.
  - A Q28 reescrita com a consequência de cada lado.
  - O item 8 do pedido comum: "nenhuma água **gerada** (o balde do loot funciona)".

### C2 · ALTA · O diretor encerra a caçada, e a lore diz que ela "não vai parar até isso conseguir te infectar"
- **Onde:**
  - a arquitetura (`plano:345`): "no pico (3 a 5 s), a criatura vai ao bastidor (90 a 180 s)";
  - a V5, item 1 (`plano:1028-1030`): "no pico ≥ 70, segura 3 a 5 s e encerra a caçada"; o medidor de presença "recolhe a
    criatura mesmo sem pico";
  - os números (`plano:395-396`): a perseguição com teto de 90 s, depois o bastidor;
  - a Q17 (`plano:1630`, a infecção);
  - a 1.3 (`plano:233-242`), que não traz nada disso.
- **O problema (FATO):**
  - A lore, intocável: "O jogador só sabe que isso te persegue durante a noite, que não vai parar até isso conseguir te infectar"
    (`docs/lore/02-o-virus-noturno.md:40-41`).
  - O dono: "Tudo o que você pode fazer é só deixá-la meio atordoada ali por algum tempo, mas depois, logo em seguida, ela volta a te
    perseguir" (`:40-41`). O único respiro dado pelo dono é o atordoamento.
  - O plano cria um segundo respiro, tirado do Left 4 Dead e do Alien: Isolation: a caçada acaba no pico de intensidade, e a criatura
    vai ao bastidor.
  - A pesquisa do terror registrou a tensão ("A lore diz que ela não para até infectar", `pesquisa-terror.md:498-499`). O plano não
    a leva à 1.3, e nenhuma pergunta mostra as duas leituras ao dono. A Q8, a Q11 e a Q16 não tocam o "não para". A Q17 trata a
    infecção, mas fora da trava.
- **A correção (PROPOSTA):**
  - Uma linha na 1.3, com as duas versões (a lore `:40-41` e o pedido `:40-41`, contra o bastidor do plano) e uma pergunta nova ao
    dono.
  - O padrão fiel às duas: **a caçada começada só acaba pelo atordoamento** (e ela volta), **pelo sol ou pelo amanhecer, ou pela
    morte do jogador**. Perdido o jogador de vista, ela segue procurando pelo som até o amanhecer.
  - O diretor dosa o ritmo **entre** as caçadas (a 1ª pista, os sinais, os vultos, quando a próxima sai), nunca cortando uma caçada
    em curso. O alívio da frustração vem dos degraus do atordoamento e da graça ao renascer.
  - O risco desse padrão ("a repetição gasta o medo", `pesquisa-terror.md:477`) vai escrito na pergunta, para o dono escolher.
  - A Q17 (o dano contra a infecção da lore) sobe para a 1.3.

### C3 · ALTA · Os blocos das Ruínas que guardariam ficaram de fora, e o plano diz que cobre a lista inteira
- **Onde:**
  - a 1.1 (`plano:194`: "a lista inteira dos candidatos [lev-loot §2.2 a §2.4], não uma parte");
  - a 2.2 (`plano:441-444`: "nas Ruínas, a caixa militar fechada e a porta fechada do contêiner");
  - a L1, item 6 (`plano:1155`, os dois na "parte 2 declarada"), e o "Toca" da L1 (`plano:1156-1157`);
  - as famílias (`plano:1515`: só o Ru-s e o Ru-mil).
- **O problema (FATO):**
  - O levantamento lista, nas Ruínas: o contêiner (a porta fechada), a caixa militar, os cunhetes, o equipamento de soldado, os
    galões, as gavetas e a porta do cofre, o caixa eletrônico, o porta-objetos, a gaiola de botijões, as três lixeiras da calçada (a
    com tampa "CHEIA, a sacola dentro"), as duas caçambas, o tambor de óleo, o IBC, a bombona, o latão de leite, a banca de jornal, a
    banca da feira (os caixotes), a máquina de bilhetes e o guichê (`levantamento-loot.md:263-277`).
  - A pesquisa pôs a "banca de caixotes" na tabela de COMIDA (`pesquisa-loot.md:432`). Também propôs o "revirar" **nas Ruínas**, "o
    mod de baixo que o Carros e a decoração usam" (`pesquisa-loot.md:578`, `:324`).
  - O plano enumera só 2 desses blocos e os põe na parte 2. Nenhuma frente tem a família dos outros: a L1 toca a decoração, a L2 o
    Carros, a S0 só o som das Ruínas.
  - O dono disse "Todos" (`:74-75`), e os blocos são "de decoração que você adicionou no mod pack" (`:60`). Isso é um corte calado,
    contra a regra 16 do próprio pedido comum (`plano:720-721`).
- **A correção (PROPOSTA):**
  - Na L1, ou numa L3 das Ruínas, a tabela de cada candidato das Ruínas: guarda ou não guarda, e por quê. O vazio por desenho, como
    os cunhetes "vazios", o IBC "vazio" e o caixa eletrônico arrombado, é razão válida.
  - Uma família Ru-g na 4.1, e o "vasculhar" no mod das Ruínas, para a decoração e o Carros usarem o mesmo.
  - A caixa militar e a porta do contêiner fora da parte 2.
  - Na Q31, os nomes das Ruínas, para o dono ver o que "todos" inclui.

### C4 · MÉDIA · A ordem que o dono deu (1º, 2ª, 3º, 4ª) não está registrada, e o paralelo gasta a cota em todos
- **Onde:**
  - a 1.1 (sem a linha da ordem); `plano:121` (só o `:57`);
  - a primeira leva (`plano:163-170`, `:1579-1586`: V1, V0, L0, S2, G0 e E1; a V4, a V5 e a V6 só depois da S0);
  - `plano:114-115` ("para que uma parada por cota deixe o jogável pronto"); o caso do meio (`plano:151-153`).
- **O problema (FATO):**
  - O dono numerou os pedidos: "começar adicionando inimigos" (`:30`), "focasse nessa frente agora" (`:44`), "o primeiro recurso"
    (`:57`), "a nossa segunda edição" (`:59`), "o terceiro recurso" (`:84`), "o último [...] a quarta edição" (`:90-91`).
  - O plano põe o som e os gráficos na 1ª leva, antes da caça, do diretor e dos sons da criatura.
  - No caso do meio (cerca de 240 pontos), a 2ª cota acaba entre 21 e 23/11 e a obra para até 26/11. A parada pega os 4 pedidos pela
    metade. O "jogável pronto" na parada não está definido, e nenhuma regra segura o som e os gráficos se a régua apontar o caso do
    meio ou o de cima.
- **A correção (PROPOSTA):**
  - Uma linha na 1.2: "a ordem do dono (1 a 4)". O padrão: o paralelo fica, mas as criaturas, e o loot, que o "sobreviver às noites"
    pede, têm a prioridade na pista pesada e na cota.
  - Com o 1º lote medido, se a régua der o caso (b) ou (c), a S2, a G1 e a G2 esperam a V0 a V5 e a L0 a L2 no main.
  - A "Alpha mínima" de uma parada definida: os pedidos 1 e 2 jogáveis.
  - Uma pergunta ao dono: o paralelo, ou a ordem dele.

### C5 · MÉDIA · "Ela volta a te perseguir" contra "nunca [...] a mesma criatura duas vezes": o paradoxo saiu do plano
- **Onde:** a 1.2 (`plano:209`: "volta a MESMA [...] com a crosta do queimado se o fogo a pegou; cada noite traz criaturas novas,
  e nada fica no save"); a Q8 (`plano:1621`); a V2 e a V4 (`plano:363`, `:995`).
- **O problema (FATO):**
  - O levantamento da criatura achou o paradoxo: "a mesma criatura VOLTA (ela não morre). Se ela voltar igual, o jogador a
    reconhece. Por isso ela muda ao voltar (V16, V24, V25)" (`levantamento-criatura.md:399-400`). É também o risco 10 (`:494`) e a
    pergunta 9 (`:511`).
  - O plano ficou com a criatura igual na volta, salvo a crosta do fogo. Sem dizer, tirou o broto que cresce (V16) e o crescer de uma
    noite para a outra (V25), que respondem ao "consumir recursos ali para crescer e se expandir" (`:50-51`).
  - A Q8 não mostra a tensão entre o `:41` e o `:53-55`.
  - Há ainda uma contradição interna. O degrau do sol diz "se enterra até a noite seguinte" (`plano:357-358`), e a 1.2 e o amanhecer
    dizem "cada noite traz criaturas novas" e "nada fica no save" (`plano:209`, `:374`).
- **A correção (PROPOSTA):**
  - Na 1.2, as duas frases do dono lado a lado.
  - A opção "volta mudada": todo atordoamento deixa uma marca (o membro perdido vira toco e depois broto, a crosta, o broto que
    cresce), com custo baixo a médio pelo levantamento (`levantamento-criatura.md:422`, `:430`). Ela entra na V2 e na V4.
  - A Q8 reescrita com o paradoxo e o padrão "volta mudada".
  - O degrau do sol acertado: ela se enterra e sai do mundo.

### C6 · MÉDIA · O fogo e a luz viram abrigo permanente contra o `:40`, e o remendo "ela apaga a luz" foi lido ao contrário
- **Onde:**
  - `plano:368` e `:997` (a luz de bloco ≥ 8 "a faz evitar o lugar");
  - `plano:212` e `:997` (a tocha na mão: "recua 1 a 2 s e guarda 4 a 6 blocos");
  - `plano:211` e `:365` (o calor "repele num raio de 4 a 6 blocos");
  - `plano:211`, `:365`, `:999` (da 5ª noite, "ela pode apagar a tocha e a fogueira");
  - a Q10 e a Q12 (`plano:1623`, `:1625`).
- **O problema (FATO):**
  - Somados, os padrões fazem de todo cômodo com tocha, do raio da fogueira e da tocha na mão uma proteção permanente. É mais que o
    "Tudo o que você pode fazer é só deixá-la meio atordoada ali por algum tempo" (`:40`).
  - O remendo do plano, a criatura que apaga a tocha e a fogueira, vai contra o "A fraqueza dela vai ser o fogo" (`:41`): a fraca ao
    fogo vai até ele para apagá-lo.
  - A fonte citada pelo plano diz o contrário: "A lanterna e a fogueira são a defesa, e a criatura avança **quando elas apagam**. A
    fogueira quase apagando é por que a porta se abre" (`docs/video/trailer-03-fora-das-cidades.md:85-86`). A luz apaga sozinha, e
    ela avança. O "ela apaga" veio de dois mods de terror (`pesquisa-terror.md:284`).
  - A pesquisa ofereceu outros caminhos, que o plano não leva ao dono:
    - "a luz fixa impede o surgimento ali, mas não a passagem" (`pesquisa-terror.md:27`, `:284`);
    - "o lugar seguro é um cômodo coberto com calor que queima combustível (2 a 6 min por carga)" (`:28`).
  - A Q12 só pergunta a tocha na mão; a zona de luz ≥ 8 não passa por pergunta.
- **A correção (PROPOSTA):** na 1.2, citar o `:40`, o `:41`, a lore e o trailer, e reescrever a Q10 e a Q12 com três opções:
  - **(a)** a luz e o fogo atordoam e fazem recuar **no contato ou no facho**, sem zona permanente: a luz impede o nascer ali, não a
    passagem. Ela recua, volta, recua de novo; é o "atordoada [...] e volta".
  - **(b)** a luz que **apaga sozinha** (a fogueira e a tocha do jogador com combustível: "quando apagam, ela avança").
  - **(c)** o padrão de hoje, com o "ela apaga".
  - O padrão PROPOSTO é a (a), fiel ao `:40-41` sem inventar o apagar; a (b) fica como opção do dono.

### C7 · MÉDIA · Os vulcões e os lagos de lava viram abrigo já na Alpha: a ideia que a lore guardou "para outro momento"
- **Onde:** `plano:211`, `:365`, `:997-998` (a lava, o magma e o fogo verde repelem num raio de 4 a 6 blocos; a luz ≥ 8 afasta). A
  palavra "vulcão" só aparece no plano no nome de um roteiro (`plano:1050-1051`).
- **O problema (FATO):**
  - A lore: "os **vulcões**, mesmo perigosos, serão **as áreas mais seguras contra o vírus** [...] O dono: 'isso vai para outro
    momento'" (`docs/lore/02-o-virus-noturno.md:43-47`).
  - O mundo de hoje já tem:
    - um vulcão por quadrado de 4 km, 5,1% do mapa (`docs/design/02-roteiro-capitulo-1.md:182`, `:190`);
    - a caldeira de magma (`docs/arquitetura/06-o-chao-do-mundo.md:148`);
    - 1.848 blocos de fogo verde por vulcão, que "queima para sempre", com luz 12 (`:150`, `:174`);
    - os lagos de lava na superfície do ermo (`mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/ermo_de_pedra.json:43-47`).
  - Com o calor e a luz do plano, a região vulcânica vira o abrigo do jogo inteiro na Alpha. O plano não registra isso, nem na 1.3 nem
    como risco.
- **A correção (PROPOSTA):**
  - Uma linha na 1.3 com as duas versões (a lore adiou; a mecânica do calor a traz agora).
  - O padrão: aceitar, porque segue do "calor" do dono e a lore concorda, registrando que a ideia dos vulcões entra agora.
  - Uma noite medida no bioma vulcânico, no CSV da V5, para ver se vira refúgio fácil demais.
  - A pergunta ao dono.

### C8 · MÉDIA · "O timbre de alarme comum a todas": um traço em 100% das criaturas
- **Onde:** a V6, item 3 (`plano:1079-1080`); contra a V2, item 3 (`plano:928-929`, "nenhum traço em 100% dos indivíduos"); `plano:1035`.
- **O problema (FATO):**
  - [[nada-com-cara-de-padrao]]: "ao propor um detalhe para uma classe inteira [...] faça dele uma chance por objeto [...] e meça a
    variedade" (`nada-com-cara-de-padrao.md:21-23`).
  - O dono, para os inimigos: "Para evitar a repetitividade [...] isso também se aplique" (`:44-47`).
  - O timbre comum é um detalhe obrigatório em todas, escolhido por legibilidade. Não aparece em pergunta, nem na trava.
- **A correção (PROPOSTA):** o timbre da família vira uma chance medida, de 60 a 80% das criaturas, no medidor da V2, com as outras com
  o alarme só delas. Ou entra na trava, com a pergunta ao dono, mostrando a troca entre o terror reconhecível e o "nada com cara de
  padrão".

### C9 · MÉDIA · A licença dos sons do ElevenLabs: a pergunta ignora o que o dono disse em 18/10
- **Onde:** a V6, item 5 (`plano:1083-1084`); a Q42 (`plano:1665`: "O modpack na CurseForge conta como uso comercial para o
  senhor?"); os créditos da V6 (`plano:1074-1075`).
- **O problema (FATO):**
  - O dono, em 18/10/2026: "O jogo: é um mod gratuito, não comercial, sem implicação legal [...] verificou que não há impedimento
    algum" (`sem-restricoes-inventadas.md:14-15`).
  - A regra da narração: o gratuito "não tem licença comercial e pede o crédito 'elevenlabs.io' [...] avisar o dono antes de publicar"
    (`narracao-pelo-elevenlabs.md:27-28`).
  - A pesquisa partiu de "um pack que pode virar comercial" (`pesquisa-som.md:4`), sem citar o 18/10.
  - O padrão tira do zip publicado os sons de verdade da criatura, o "som bizarro [...] de filme de terror" da lore (`:40`), e deixa
    a reserva com os sons do jogo em outro tom. Os créditos da V6 não trazem o "elevenlabs.io".
- **A correção (PROPOSTA):**
  - Uma linha na 1.3 com as duas versões.
  - A Q42 reescrita: "Em 18/10 o senhor disse que o mod é gratuito e não comercial. O plano gratuito permite o uso não comercial com o
    crédito 'elevenlabs.io'. Publicamos os sons com esse crédito?"
  - O ponto a conferir antes, não um FATO: se as recompensas da CurseForge ligadas ao projeto contam como uso comercial.
  - O crédito "elevenlabs.io" no arquivo de créditos. O portão fica até a resposta.

### C10 · MÉDIA · Padrões que mantêm restrições que o dono não deu (a Q4 e a Q30)
- **Onde:** a Q4 (`plano:1617`: restos do hospedeiro, o padrão "não na Alpha", sem razão); a 1.2 e a Q30 (`plano:221`: "o status
  quo das tabelas (`lab/gera_loot.py:171`)"; `plano:1648`).
- **O problema (FATO):**
  - O resto do hospedeiro, uma bota ou um capacete fundidos e pretos, custa "baixo" no levantamento (o V21,
    `levantamento-criatura.md:427`). Serve ao "as formas mais bizarras, mais grotescas" (`:52`) e à pilha de corpos da lore
    (`docs/lore/02:19-22`).
  - O dono só recusa "sangue, violência extrema, conteúdo NSFW" (`sem-restricoes-inventadas.md:25`), e manda: "Se não for [a regra
    dele], o item entra" (`:67-70`).
  - O "sem diamante" é "regra do agente ligada aos minérios, não do dono" (`pesquisa-loot.md:120-121`). A regra dos minérios fala de
    minério, não de espada (`sem-minerios-por-enquanto.md:11-12`). O plano o chama de "status quo".
- **A correção (PROPOSTA):** a Q4 com o padrão "sim, raro (o V21), tudo preto". Na Q30, dizer que o "sem diamante" é escolha do
  agente; o padrão pode ficar por equilíbrio, marcado como PROPOSTA de equilíbrio, não como regra.

### C11 · MÉDIA · Os veículos: "com compartimento" contra "qualquer tipo de veículo"; as motos sem linha; os trens na parte 2
- **Onde:** `plano:51-52` ("em todo veículo com compartimento"); a Q33 (`plano:1651`: "Todo veículo tem chance de loot? sim"); a L2
  (`plano:1180-1195`); a parte 2 da L2 (`plano:1205`: "os trens e os contêineres de veículo").
- **O problema (FATO):**
  - O dono: "carros, motos, caminhões, aviões" (`:68-71`); "qualquer tipo de veículo pode ter loot dentro dele" (`:74`).
  - São 142 tipos em 12 categorias (`levantamento-loot.md:297-301`).
  - O levantamento dá "nada" para a bicicleta, o patinete, as peças, a gôndola, a plataforma e as máquinas de pátio (`:355`; a
    MAQUINA tem 32 tipos). Para a moto, "o bauleto (25%) ou o baú de entrega (0,7%) | o banco" (`:352`).
  - A L2 não diz quais categorias entram. A moto, nomeada pelo dono, não tem linha. O vagão fechado, o metrô e os contêineres podem
    ficar fora da Alpha pela parte 2. O 0.1 e a Q33 dizem coisas diferentes.
- **A correção (PROPOSTA):**
  - Na L2, a tabela por categoria: entra ou não, o compartimento e a razão. "Sem um dentro" vale para a bicicleta, o patinete e as
    peças.
  - A moto explícita (o banco, o bauleto).
  - Os trens e os contêineres na parte principal.
  - As máquinas com cabine (a empilhadeira, o trator) decididas.
  - O 0.1 e a Q33 alinhados.

### C12 · MÉDIA · O Ultra sem a sombra dos veículos: "o mais realista" reduzido por um custo não medido
- **Onde:** `plano:576` e `:1349` (`shadowBlockEntities=false` "em todos os perfis"); `plano:557-558` (o Photon em `b7a37418` tem "a
  sombra dos BEs só no ultra"); `plano:580` (os degraus acertados pela 680M).
- **O problema (FATO):**
  - O dono pediu "do mais baixo até o mais alto [...] do mais realista ao mais básico", como um jogo da Steam (`:92-94`). O degrau de
    cima é o das máquinas fortes.
  - A razão do corte, "dobraria o custo do desenho" (`pesquisa-shaders.md:129`), não foi medida. O FPS nunca foi medido (`plano:612`).
  - Os veículos, centenas por metrópole, são block entities: no Ultra, o carro fica sem sombra. Nenhuma das perguntas Q47 a Q54 toca
    isso.
- **A correção (PROPOSTA):** o ULTRA mantém a sombra dos BEs, como o Photon original, com o FPS medido na 680M anotado e o aviso "pede
  placa forte" no menu. Do ALTO para baixo, sem ela. Ou uma pergunta.

### C13 · MÉDIA · Oito perguntas que a frase do dono ou uma regra dele já respondem
- **Onde:** a Q1 (`plano:1614`), a Q6 (`:1619`), a Q9 (`:1622`), a Q31 (`:1649`), a Q33 na 1ª parte (`:1651`), a Q34 na 1ª parte
  (`:1652`), a Q36 (`:1654`) e a Q41 (`:1659`). São 64 perguntas numa mensagem só (`plano:1606-1608`).
- **O problema (FATO):**

  | a pergunta | já respondida por |
  |---|---|
  | Q1, o visual do trailer | "adicionar essa criatura" (`:30-34`) |
  | Q6, a altura do texto contra a medida | a regra "vale o medido, sem perguntar" (`medido-no-jogo-vale.md:11-17`) |
  | Q9, o sol expulsa ou destrói | "Não tem um jeito definitivo de matá-la" (`:40`), que o próprio plano cita (`plano:210`) |
  | Q31, todos os móveis que guardam | "Todos" (`:74-75`), "as palavras do dono" (`plano:218`) |
  | Q33 e Q34, na 1ª parte, e Q36 | "qualquer tipo de veículo" e "Todos" (`:74-75`) |
  | Q41, o baú bônus | "Não existem mais esses baús no mapa" (`:59-60`) |

  O dono dita por voz. Ele disse que as perguntas inúteis o irritam (`sem-restricoes-inventadas.md:66-70`) e quer "as perguntas só
  para o que muda o jogo de verdade" (`medido-no-jogo-vale.md:15-16`).
- **A correção (PROPOSTA):** essas oito viram uma lista curta, "o que o senhor disse e como fica", sem pergunta. Ficam só as
  ambiguidades de verdade, na ordem do impacto. As primeiras: as da C1, da C2, da C6 e da C5.

### C14 · BAIXA · A 1.3 sem três conflitos menores
- **Onde:** a 1.3 (`plano:233-242`).
- **O problema (FATO):**
  - (a) A lore diz "uma figura toda preta" (`docs/lore/02:38`); o dono, "pele meio escura" (`:31`). O levantamento o registrou
    (`levantamento-criatura.md:474`, "manda a lore"); a Q2 pergunta, mas a 1.3 não o traz.
  - (b) A resposta 2 do dono sobre o armário de armas: "Futuramente, o jogador poderá abri-los para obter armas, que estarão
    visíveis" (`sem-restricoes-inventadas.md:43`). O aberto mostra as armas (`docs/design/estudos/decoracao3/lista.md:1389-1390`), e
    na Alpha "o aberto é o vazio" (`plano:451`).
  - (c) O teto de 75% ([[cota-semanal-ate-75]]) contra o "não se preocupar com a cota" (`:106`) aparece só na 1.1 (`plano:201`).
- **A correção (PROPOSTA):** três linhas na 1.3, com os padrões:
  - (a) quase preta, pegando a luz;
  - (b) o fechado dá espadas e armaduras; o aberto com as armas desenhadas fica vazio até as armas de fogo;
  - (c) sem o teto na Alpha; a memória já o diz (`cota-semanal-ate-75.md:71-73`).

### C15 · BAIXA · A 1.1 sem a frase "compacta tudo isso e guarda na memória"
- **Onde:** a 1.1 (`plano:176-201`).
- **O problema (FATO):** o `:23-28` e o `:99-102` pedem guardar a ambientação. Foi feito antes da frota: a memória
  `ambientacao-guardada-para-depois`, gravada em 19/11/2026 às 20:02. A 1.1, que promete o pedido frase a frase, não tem a linha.
- **A correção (PROPOSTA):** uma linha "feito antes da frota", com o link, para a 1.1 cobrir o pedido inteiro.

### C16 · BAIXA · A mensagem única ao dono vai sem o custo e o calendário
- **Onde:** a R-A, item 6 (`plano:757-759`: "a lista dos downloads [...] e as perguntas").
- **O problema (FATO):**
  - A regra: "ANTES de começar, calcular [...] quantos tokens e quanto tempo [...] e dizer a ele" (`estimar-custo-antes.md:11-15`).
  - Na Alpha: "dizer o custo e medir cada frente" (`pedido-alpha-jogavel.md:61-62`).
  - O plano tem os números (`plano:100-117`, `:148-157`), mas a mensagem não os leva.
- **A correção (PROPOSTA):** a mensagem abre com o custo (de ~140 a ~400 pontos, os 3 calendários) e com a nota de que a obra não
  espera o sim, porque o dono liberou a cota.

### C17 · BAIXA · O pedido comum, colado em 23 frentes, diz "água nenhuma" e "nenhuma marca real"
- **Onde:** o item 8 da 3.0 (`plano:694-699`).
- **O problema (FATO):** a regra é que a água não é **gerada**, e o balde funciona ([[agua-nao-gerada]]). A da marca é "uma garrafa
  de Coca-Cola pode aparecer, contanto que o nome não seja exibido" (`sem-restricoes-inventadas.md:56`;
  `letras-e-simbolos-liberados.md:17-18`). O texto curto é mais estrito que o dono, e cada frente o lê como regra.
- **A correção (PROPOSTA):** "nenhuma água gerada (o balde do loot funciona)"; "o objeto que lembra uma marca pode; o nome dela não
  aparece".

### C18 · BAIXA · Mods deixados fora sem pergunta, e o Presence Footsteps que passou de "opcional" para "fora"
- **Onde:** `plano:61-64` ("O que a Alpha NÃO tem"); a Q46 (`plano:1669`).
- **O problema (FATO):**
  - O Sodium Extra e o Distant Horizons ficaram fora pela razão da pesquisa (a neblina e o terror, `pesquisa-shaders.md:449-450`),
    sem pergunta. Ambos mexem no "configurar [...] do mais realista ao mais básico" (`:93-94`).
  - O Presence Footsteps faz o passo por material, o que serve direto ao `:87-89`. A pesquisa o deixou "opcional, depois de testado
    com a criatura" (`pesquisa-som.md:29-30`, `:676`, `:684-685`). O plano mudou o padrão para "fora".
- **A correção (PROPOSTA):** a Q46 com o padrão da pesquisa ("opcional, depois de testado"), e uma linha nas perguntas dos gráficos
  para o Sodium Extra e o Distant Horizons, com a razão como PROPOSTA.

### C19 · BAIXA · A Q32 pergunta o "vasculhar" só das bolsas, e o plano o aplica às gavetas e às estantes
- **Onde:** a Q32 (`plano:1650`); a 2.2 (`plano:445-449`: "o vasculhar para os pequenos e os numerosos").
- **O problema (FATO):** o vasculhar, o clique que solta de 1 a 3 itens, vale para as prateleiras, as gôndolas, as mesas com gaveta, a
  gaveta no chão e as lixeiras. Entre elas estão as "estantes" e as "gavetas" que o dono nomeou (`:63-64`, "os itens são encontrados
  dentro"). A pergunta só cobre as malas, as bolsas e as mochilas.
- **A correção (PROPOSTA):** a Q32 sobre o conjunto inteiro, com a lista de quem abre a tela e de quem se vasculha.

### C20 · BAIXA · Os adiamentos sem o custo: os planos de corpo, o teto e o som gravado dos materiais
- **Onde:** a Q3 (`plano:1616`), a Q7 (`plano:1620`); a S0 (`plano:528-529`: "a gravação orgânica deles [...] fica para depois").
- **O problema (FATO):**
  - O dono disse "não se preocupar com a cota" (`:106`) e também "o mais rápido possível" (`:107`). A troca entre os dois é dele.
  - A Q3 (a erguida, a emendada, a pilha) e a Q7 (andar no teto) adiam sem dizer quanto custariam a mais.
  - A gravação dos materiais novos (o plástico, o papel, a borracha) sai da Alpha sem a linha "não feito" (a regra 16, `plano:720`).
- **A correção (PROPOSTA):** cada adiamento com o M eq e os dias a mais, para o dono escolher; a linha "não feito" na S0, com o porquê
  e a frente futura.

---

## 5. O que o plano acrescentou ao pedido, e se perguntou

| o acréscimo | onde | perguntado? | nota |
|---|---|---|---|
| a escalada da 1ª à 8ª noite; as portas da 5ª | `plano:207`, V5 | Q11, Q15, Q16 | ok |
| o bastidor e o medidor de presença | `plano:345`, `:1028-1030` | **não** | C2 |
| a criatura que apaga a tocha e a fogueira | `plano:211`, `:365`, `:999` | Q10, sem o contexto | C6 |
| a luz de bloco ≥ 8 como zona evitada | `plano:368`, `:997` | **não** (a Q12 é só a tocha na mão) | C6 |
| o timbre de alarme comum | `plano:1079` | **não** | C8 |
| os pulsos de Escuridão | V5, item 8 | Q53 | ok |
| a dificuldade (o Fácil e o Difícil mudam o diretor) | `plano:1038-1039` | não | PROPOSTA de partida; não muda o pedido |
| a graça ao renascer; a noite mais calma depois de uma morte | V5, item 7 | Q20, Q11 | ok |
| o escudo | L0 | Q29 | ok |
| o vasculhar | 2.2, L1, L2 | Q32, só as bolsas | C19 |
| o humor das ruínas | S2, item 4 | não | dentro da "ambientação sonora" (`:86`) |
| o servidor dedicado | P1, item 4 | Q62 | ok |
| a primeira abertura; a simulação fixa | G3 | Q47, Q49 | ok |
| o projeto de mod; a página em inglês primeiro | P0 | Q58; o inglês é regra da CurseForge (`pesquisa-pacote.md:77-78`) | ok |
| o Sodium Extra e o Distant Horizons fora | 0.1 | **não** | C18 |

---

## 6. O que está bem coberto (FATO: para o planejador não mexer)

- Os 4 pedidos, cada um com as frentes, as palavras e as linhas do dono (a 1.1).
- A 1.3 com 8 conflitos tratados direito: a luz da lore, o Fear The Reaper, os itens exclusivos, os mobs, as animações, o fogo e a
  lava, a lanterna, e "o baú" que o dono viu, provado pelo censo (`plano:242`).
- O "não morre" sobre o código do jogo; o relógio no lugar do `isNight()`; o sono pelo `ALLOW_SLEEPING`.
- O fim dos baús, com a rede de segurança e o censo que tem de dar 0 numa amostra que tinha baús (sem o "zero que não prova nada").
- O jogador continua com onde guardar: os móveis soltam o próprio item quando quebrados (as 282 tabelas em
  `mods/decoracao/src/main/resources/data/devilsden_decoracao/loot_tables/blocks/`, como a `gaveteiro.json`), e o `BlocoGuardado`
  aceita ser posto, com o `setPlacedBy`.
- A pederneira se faz mesmo com a leitura estrita: o mundo gera cascalho (`lab/gera_terra.py:164`, `:183-196`), e o ferro vem do
  derretido (`plano:241`).
- O download só com o sim do dono (a Q60) e o envio à CurseForge só com o sim, na hora.
- A lore sem mudança; o `lab/video/` só lido.

---

## 7. As fontes

- **O pedido:** `docs/design/03-alpha-jogavel.md` (inteiro).
- **O plano:** `docs/design/estudos/alpha-jogavel/plano-rascunho.md` (inteiro, 1.768 linhas).
- **Os relatórios:**
  - `levantamento-loot.md` (§2, §3);
  - `levantamento-criatura.md` (§2, §9 a §12);
  - `levantamento-processo.md` (§2);
  - `pesquisa-loot.md` (§1, §8);
  - `pesquisa-terror.md` (§0, §1; as linhas 284, 477, 498-499);
  - `pesquisa-som.md` (§0, §4.2, §9, §10);
  - `pesquisa-shaders.md` (as linhas 123-139, 167, 449-450);
  - `pesquisa-pacote.md` (as linhas 15-27, 77-78, 378-384).
- **A memória** (`C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`):
  - as 11 do pedido desta crítica: `sem-mobs-comuns`, `agua-nao-gerada`, `sem-minerios-por-enquanto`, `nada-com-cara-de-padrao`,
    `lore-intocavel`, `sem-restricoes-inventadas`, `decoracao-aprovada-replicar`, `virus-noturno-e-dia-z`, `loot-overhaul-futuro`,
    `lancamentos-e-trailers`, `sem-fogo-nem-lava`;
  - as que a Alpha toca: `pedido-alpha-jogavel`, `ambientacao-guardada-para-depois`, `plano-antigo-em-espera`;
  - as do processo: `narracao-pelo-elevenlabs`, `arte-texturas-e-modelos`, `medido-no-jogo-vale`, `cota-semanal-ate-75`,
    `semana-dupla-19-a-26-11`, `ordem-depois-do-m4a2`, `respostas-dos-75`, `letras-e-simbolos-liberados`, `estimar-custo-antes`.
- **A lore** (só leitura): `docs/lore/00-canone.md`, `01-resumo-do-dono.md`, `02-o-virus-noturno.md`.
- **O código e os dados:**
  - `lab/gera_loot.py` (as linhas 1-60 e 171);
  - `mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/BlocoGuardado.java`;
  - `mods/decoracao/src/main/resources/data/devilsden_decoracao/loot_tables/blocks/` (contadas: 282);
  - `lab/gera_terra.py` (o cascalho);
  - `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/ermo_de_pedra.json:40-50`;
  - o grep de `fogo_verde` nos mods.
- **Os documentos:**
  - `docs/arquitetura/06-o-chao-do-mundo.md:148-174`;
  - `docs/design/02-roteiro-capitulo-1.md:174-200`;
  - `docs/video/trailer-03-fora-das-cidades.md:85-86`, `:157`;
  - `docs/design/estudos/decoracao3/lista.md:1389-1390`;
  - `docs/design/estudos/rota-nova/plano.md:386-399`;
  - `docs/curseforge/00-curseforge.md:27-42`.
- **O que não foi feito:** nada compilou, nada abriu o jogo, nada foi baixado; nenhum arquivo do projeto mudou além deste.

Vizinhos: [[plano-rascunho]] · [[../../03-alpha-jogavel]] · [[levantamento-loot]] · [[levantamento-criatura]] · [[pesquisa-terror]]
