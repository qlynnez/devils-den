---
title: O build inteiro divide a pasta e o executor: parar o bash não para o gradle, e o mundo num campo estático (ou num mapa fraco cujo valor segura a chave) vive até o fim da suíte
atualizado: 28/11/2026
forca: ÚTIL
tema: build
responde: "matei o build e o seguinte deu NoClassDefFoundError" · "o build caiu sem memória nas últimas classes" · "como paro um build da vaga?" · "o teste guarda o mundo para os outros casos" · "matei o daemon e o build seguinte deu Failed to remap 55 mods" · "quem segura a memória do executor dos testes?" · "posso guardar isto num WeakHashMap pelo mundo?"
---

## A regra
- **Parar o build da vaga é parar o gradle, não o bash.** Matar o bash do script de vaga não para o gradle: o cliente java segue vivo, o
  daemon continua o build na mesma pasta, e o build seguinte, na mesma pasta, dá `NoClassDefFoundError`. Para parar de verdade: o
  TaskStop do comando, o Stop-Process dos `java` que têm a pasta de build na linha de comando, e apagar a vaga se o `quem` dela for seu.
- **O executor dos testes de um módulo é um só para a suíte inteira.** Um mundo guardado num campo estático de um teste (para os outros
  casos da classe) vive até o fim da suíte do módulo e soma com os das outras classes. Solte-o no `@AfterAll`, e não deixe mapas
  estáticos crescendo.
- **Um mapa fraco só solta se o valor não segura a chave.** O `WeakHashMap` segura o VALOR forte: se o valor lê a chave (um campo, ou
  uma lambda que a captura), a entrada nunca sai, e o mundo inteiro fica vivo até o fim da JVM. O que é de um mundo se guarda no próprio
  mundo (o `sitioDaVariacao` do `Rodovias`).
- **Quem segura se acha pela medida, não pela leitura:** o JFR só com o `jdk.OldObjectSample` e o caminho até a raiz mostra o campo
  estático que segura cada objeto velho (o doc 05, "A memória dos testes e os guardados por bytes").
- **O daemon morto no meio deixa a trava do Loom "disowned".** O build seguinte do mesmo projeto refaz o cache do Loom e, no Windows,
  falha se outra sessão tem o `mappings.jar` aberto ("Failed to remap 55 mods", "Failed to setup mappings"). O conserto, sem nenhum
  gradle vivo na pasta: apagar a trava do Loom (`~/.gradle/caches/fabric-loom/.<hash>.lock`) e o `loom-cache` da pasta de build do
  projeto, e rodar de novo.

## O que foi medido
- **31/10/2026, a frente 3R:** um build parado pelo bash seguiu rodando no daemon e quebrou o seguinte na mesma pasta. Depois, o build
  inteiro caiu sem memória no executor das Ruínas, porque o `Frente3RTest` guardava num campo estático o mundo das 137 cidades até o fim
  da suíte. O conserto foi um `@AfterAll` que solta o mundo, e as defensas amassadas saíram de um mapa estático e passaram a ficar no
  `Rodovias`. O build seguinte passou: 1.104 casos em 184 classes.
- **31/10/2026, a frente 3C:** testes parciais do Carros e do dev rodados durante o build inteiro, na mesma pasta, apagaram os resultados
  dele (o `NoSuchFileException` do `in-progress-results-generic.bin`) e misturaram os recursos: 3 casos do `QuedasNaMetropoleTest` caíram
  e, sozinhos, passam.
- **06/11/2026, a frente 4C (a trava e o executor):** o `TaskStop` do build enfileirado não parou o `vaga_de_build.sh`, que esperava
  a rodada acabar. A trava `vagas/cliente-modpack` foi apagada à mão, achando-a velha, com o `rodada_em.sh` vivo, e o build entrou NA
  MESMA PASTA da rodada: o jogo levou 5,5 min para abrir, o mundo 7 min para nascer, e a passada esgotou o tempo. Antes de dar uma trava
  por abandonada, confira os processos (o `rodada_em.sh`, o `vaga_de_build.sh` e os `java` da pasta); desde 06/11/2026 a vaga do build
  guarda o PID. E o executor do Carros, com 2.560 MB, caiu sem memória nas MESMAS 3 últimas classes da integração da onda 1 (o
  `TrensTest`, o `VagoesDoMetroTest` e o `VariacoesTest`): os 12 tipos novos (os desenhos que o `DesenhoDoModelo` guarda até o fim da
  suíte) e as contas da 4C no `Estacionar` somaram ao que as classes de antes deixam vivo. Foi a 3.584 MB; o que segura memória entre
  as classes segue para investigar.
- **11/11/2026, a frente 4A (o executor da decoração):** o 1º build inteiro da 4A caiu sem memória no executor dos testes da
  decoração, ainda nos 512 MB do Gradle. Foi a 2.560 MB, e o build de 12/11/2026 passou: 1.164 casos em 201 classes, nenhuma falha.
- **10 a 13/11/2026, a frente 4R (o executor, o `--tests` e o XML em dia):**
  - O executor dos testes das Ruínas e o do dev foram a 2.560 MB, porque caíam sem memória no fim do build inteiro.
  - O `--tests` depois do `build`, na mesma linha do Gradle, falha: o filtro pede o `:carros:test` antes.
  - Um teste em dia guarda o XML do build anterior. No build final, as Ruínas não rodaram (as entradas eram iguais às do build da
    junção), e o XML delas é o daquele build.
- **13/11/2026, a 2ª parte da frente 4C (o Carros a 6.144 MB):**
  - O executor dos testes do Carros caiu sem memória com 3.584 MB (na 17ª classe) e com 4.608 MB (no 233º teste, o `NaMineradoraTest`: o
    `OutOfMemoryError` no Roteador das Ruínas).
  - Com 6.144 MB e o `forkEvery` de 40 (a JVM renova a cada 40 classes), o build final passou: 1.233 casos em 221 classes.
  - Os testes rodados sozinhos na mesma pasta de build apagaram os XML do Carros do build inteiro: as medidas saem do build inteiro.
- **28/11/2026, a junção 35 (o executor do Carros a cada 20 classes):** com a J2 (as cidades 30% maiores na área) e a F6 provada no
  mapa do jogo (o `ArticuladosNoMapaDoJogoTest`), o executor dos testes do Carros, com 6.144 MB e o `forkEvery` de 40, caiu sem memória
  no 35º expresso (o `OutOfMemoryError` na classe `Material` do próprio jogo) depois de 136 min no `:carros:test`, com 3 classes sem rodar. Com o
  `forkEvery` de 20 e a mesma memória, o 35b passou: 384 casos em 69 min. O que cada classe deixa vivo nos guardados das Ruínas cresce
  com o mundo; quando o mundo cresce, a renovação mais frequente do executor vem antes de mais memória, porque o build inteiro roda os
  executores dos módulos juntos. ⛑ Superada pela B1 (abaixo): o que crescia era um vazamento, achado e solto; sem ele, o vivo não cresce
  de classe em classe, e o pico é de uma classe só, que o `forkEvery` não baixa.
- **28/11/2026, a frente F6 da rota nova (o Loom):** o daemon do Gradle parado no meio de um build deixou a trava do Loom do projeto
  "disowned". O build seguinte refez o cache do Loom e caiu com o "Failed to remap 55 mods" e o "Failed to setup mappings", com o
  `mappings.jar` aberto por outra sessão. Passou depois de apagar a trava e o `loom-cache` da pasta de build
  (`docs/design/estudos/rota-nova/lista-f6.md`, a lição candidata).

- **28/11/2026, a B1 da rota nova (quem segurava):** o JFR no fim de cada executor do Carros apontou o `IndustriasDoMundo.POR_MUNDO`
  (64, 88, 72, 66, 56 e 70% das amostras dos 6 executores): um `WeakHashMap` pelo `Rodovias` cujo valor segurava a chave pelas lambdas
  dos postos e da junção; e o campo estático do `ArticuladosNoMapaDoJogoTest` (31% no 1º executor). Com o `forkEvery` de 20 e 6.144 MB, o
  vivo chegava a 3,4 GB, com até 29 `Rodovias` vivos. Os dois soltos, o executor do Carros desceu para 3.072 MB, um só para as 68 classes:
  o pico (o `ArticuladosTest`, com os mundos 11 e 22 juntos) fica entre 45 e 51% do executor, e o tempo é o do 35b. O mesmo defeito
  estava no jogo (o `Rodovias.POR_MUNDO`, pelo `ServerLevel`: o mundo de antes preso a cada troca de mundo) e no dev (o `PorMundo`): a
  revisão da B1 (29/11/2026) os soltou, com o `RodoviasDoMundoSoltoTest` e o roteiro `b1-mundos`.

## Como usar
- Para parar um build: TaskStop, depois os `java` da pasta e por fim a vaga (só a sua).
- Se o build seguinte a um daemon parado no meio cair no Loom ("Failed to remap", "Failed to setup mappings"): apague a trava do Loom e o
  `loom-cache` da pasta (sem gradle vivo nela) e rode de novo; não é defeito do código.
- Nenhum gradle na pasta enquanto o build inteiro dela roda: o teste parcial vai para outra pasta, ou espera.
- Teste que monta um mundo grande para vários casos: `@BeforeAll` para montar e `@AfterAll` para soltar, nunca um campo estático sem
  dono.
- O que é de um mundo (os distritos, os sítios, as contas pela semente): guarde no próprio `Rodovias` (o `sitioDaVariacao`), nunca num
  mapa estático, nem fraco.
- O executor cresce de classe em classe: o `lab/memoria_do_executor/` (o log do GC, o JFR dos objetos velhos e o histograma) diz quem
  segura antes de subir a memória. O executor cai com um vivo que NÃO cresce (o pico de uma classe): a alavanca é o `maxHeapSize`, ou um
  mundo de teste menor, nunca o `forkEvery`; o gatilho para remedir é o pico perto de 2/3 do executor.
- Conta pela semente num mapa estático só com teto (o `GuardadoPorBytes`) e esquecida no LOAD do mundo (o `DevilsDenCarros`).

## Os limites
- As medidas de 31/10 a 13/11/2026 são das Ruínas, e as de 28/11/2026 são do Carros (desde a B1, o Carros tem 3.072 MB e as Ruínas, a
  decoração e o dev, 2.560 MB). Nas Ruínas e na decoração ainda há mundos em campos estáticos de teste (o doc 05, "O que ficou para
  depois").

## De onde veio
O `Frente3RTest` e o `Defensas` das Ruínas · o script da vaga (`vaga_de_build.sh`, em `C:\Users\pedro\.devilsden-build\integrador\`)
· [[../arquitetura/05-ferramentas-de-teste]] · a frente 3R no `docs/design/estudos/decoracao3/LEIA.md` · a memória do executor do
Carros (a integração da onda 1): [[../arquitetura/13-os-avioes]]
