# A lista da frente B1 da rota nova: a memória dos testes e os guardados por bytes

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente B1 (o invólucro em `pedidos/B1.md`; o pedido na seção "B1" do `plano.md`, a 3.2): o que muda, onde (o arquivo:linha do main `67d7ce83`, a 0.2.3) e a prova de cada linha; a medida de antes; o que fica de fora, com a razão

> O pedido: achar quem segura o mundo das Ruínas na memória dos testes do Carros e soltá-lo; baixar o executor dos testes do Carros
> (hoje 6.144 MB e o `forkEvery` de 20); trocar os guardados com teto que esvaziam inteiros por LRU por BYTES, seguros entre threads, com
> o orçamento escrito; a seção no doc 05. Nenhuma digital muda: só a CPU e a memória mudam. Os orçamentos e o teto do heap do jogo são
> PROPOSTA do agente. Os caminhos são relativos a `mods/`.

## A medida (antes de mexer)

- **A M1 (o antes):** o `:carros:test` sozinho pela vaga1 (`DD_TAREFAS=":carros:test"`), no código do main e com o executor de hoje
  (6.144 MB, `forkEvery` 20), com três instrumentos que não mexem no `build.gradle` (um init script do Gradle na pasta de build da
  frente, `b1/medida-m1.gradle`): o log do GC de cada executor (`gc-<pid>.log`), o JFR só com o `jdk.OldObjectSample` (os objetos
  velhos vivos e o caminho de cada um até a raiz, gravado no fim de cada executor) e o histograma das classes (`jcmd GC.class_histogram`,
  depois de um GC completo) de cada executor a cada 150 s (`b1/amostra.sh`). A análise das raízes: `b1/raizes.py`.
- O resultado (quem segura, de quais classes, com quanto) entra aqui e no doc 05 quando a M1 acabar.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | **A medida M1** (o histograma no começo, no meio e no fim de cada executor; as raízes pelo JFR) | a pasta de build `wt-rota-b1-build/b1/` (fora do Git) | os números aqui e no doc 05 |
| 2 | **Soltar o que fica preso** entre as classes do Carros: o que a M1 apontar (os campos estáticos dos testes no `@AfterAll`, os mapas estáticos do código com referência fraca ou com o teto por bytes da linha 4) | a decidir pela M1 | o histograma de depois (o vivo do executor não cresce de classe em classe) |
| 3 | **O executor do Carros menor**: a memória e/ou o `forkEvery` até onde o build inteiro passa com folga; o número e a folga medida (o maior vivo depois de um GC completo contra o `maxHeapSize`) | `carros/build.gradle:47-50` | o build inteiro verde; o log do GC |
| 4 | **Os volumes por bytes**: o `ConcurrentHashMap` que esvazia inteiro acima de 4.000 vira um LRU por bytes (o `CacheBuilder` do Guava do jogo, o `maximumWeight` com o peso do `Volume`), seguro entre threads | `ruinas/.../estrada/Rodovias.java:124-126`, `:675-686` | as digitais iguais; o peso medido do `Volume` |
| 5 | **As sinalizações e os bloqueios por bytes**: os das cidades e os das rodovias (2.000 cada, esvaziam inteiros) e os bloqueios (2.000) | `Rodovias.java:132-135`, `:142`, `:718-731`, `:734-752`, `:805-815` | as digitais iguais; o peso medido da `Sinalizacao` |
| 6 | **O mapa das plantas com teto por bytes** (hoje sem teto: as vilas, as ruínas, os postos e as metrópoles) | `Rodovias.java:113-116`, `:629-648`, `:707-716`, `:862-` | as digitais iguais; o peso medido das plantas; nenhuma planta sai no meio de uma conta que a guarda pela identidade |
| 7 | **O mobiliado por bytes** (o estático que esvazia inteiro acima de 1.500 prédios; os baús e os móveis da indústria, iguais) | `decoracao/.../Mobiliar.java:60-64`, `:79-81`, `:93-95`, `:113-115` | as digitais iguais; o peso medido do `Mobiliado` |
| 8 | **A `Frota.cidade` por bytes** (8.192 ruas, esvazia inteiro) e os carros de cada trecho (os `GUARDADAS`, 8.192) | `carros/.../Frota.java:68-69`, `:85-88`, `:133-135` | as digitais iguais |
| 9 | **O orçamento escrito** de cada guardado e a soma abaixo de um teto do heap do jogo (PROPOSTA) | o javadoc de cada guardado e o doc 05 | a soma no doc 05 |
| 10 | **O doc 05**: a seção da memória dos testes (quem segura o quê, o executor, os guardados por bytes e os orçamentos), o histograma de antes e de depois | `docs/arquitetura/05-ferramentas-de-teste.md` | o `t_docs` |

## As provas

- Todas as digitais iguais às da 0.2.3 (`wt-alpha-trem-build/digitais-3b7b29f4.txt`, 87 linhas).
- O build inteiro verde com o executor menor; o tempo antes (o 35b: o build em 69 min 57 s, o `:carros:test` em 69 min 41 s) e depois.
- O histograma antes e depois, aqui e no doc 05.
- O plano B, se o vazamento não se achar até o teto: o executor de hoje fica e o vazamento vira dívida, com o que se mediu.
