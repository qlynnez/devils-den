# A lista da S1: o eco e a reverberação (o Sound Physics Remastered, o preset, a medida, o RT60, o kit)

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente S1 (o anel 2; o pedido 3 do dono): o mod no jogo de teste pela chave `-Pdevilsden.som` (o 1.5.1, o 1.4.10 de reserva, o Presence Footsteps só para o teste), o preset do Devils Den (os 3 arquivos no pack; o sound_rates fica com o padrão do mod; a linha por tag de cada um dos 15 materiais da S0), a medida do custo no FPS, a prova do eco pelo RT60 (dentro contra fora, com e sem o mod), o kit de escuta dos 3 presets (Q38), o teste do Presence Footsteps com a criatura (Q40), a ficha e o doc 23, cada linha com o onde, a medida e o critério

> O que está aqui é **PROPOSTA do agente** (os números, os lugares, os critérios), salvo as palavras do dono ("dentro de um espaço fechado,
> o barulho dos seus passos faz eco, e o barulho da criatura exibindo algum som também faz eco", `docs/design/03-alpha-jogavel.md:84-86`)
> e o pedido da frente (`pedidos/S1.md`). O mod é de fora: **nenhum código nosso muda**, nenhuma geração muda.

## 1. O mod no jogo de teste

| id | o quê | o onde | o critério |
|---|---|---|---|
| S1.1 | a chave `-Pdevilsden.som` (o 1.5.1; `=1.4.10` a reserva; `=1.5.1,passos` com o Presence Footsteps) | `mods/dev/build.gradle`, o bloco "a S1" no fim: o `modLocalRuntime files(...)` do jar do cache `C:\Users\pedro\.devilsden-build\cache-mods\` (o `manifesto.json` com o sha512) | sem a chave, nada muda; com ela, o log do jogo diz "Initializing Sound Physics" e "EFX Extension recognized"; nenhum "Mixin apply failed", "InvalidInjectionException" nem exceção do `com.sonicether` |
| S1.2 | a escolha da versão | a medida (S1.4 a S1.6) | o 1.5.1 fica se passar; o 1.4.10 só se o 1.5.1 reprovar (o erro no log ou o custo) |

## 2. O preset do Devils Den

Os arquivos em `pack/config/yosbr/config/sound_physics_remastered/` (o YOSBR copia para `config/` na 1ª abertura, se o jogador ainda não
tem o arquivo). O Sound Physics lê o arquivo, junta os padrões que faltam e o reescreve inteiro, em ordem (o `BlockSoundConfigBase.load`
e o `saveSync` do 1.5.1, lidos no jar): o preset que vai ao pack é o arquivo como o mod o reescreve, para a releitura não mudar nada.

| id | o arquivo | o que muda contra o padrão do mod | o critério |
|---|---|---|---|
| S1.3a | `soundphysics.properties` | nada: o `reverb_gain` 1,0 é o padrão do mod ("padrão", Q38); os raios 32 e as rebatidas 4 (o padrão) até a medida; o `evaluate_ambient_sounds` falso (o padrão: os fundos `ambient.*` da S2 ficam sem o eco) | o jogo lê sem aviso; o arquivo reescrito pelo mod é igual ao do pack |
| S1.3b | `reflectivity.properties` | as 15 linhas por tag (a tabela abaixo) | nenhum "Block definition ... not found" nem "Failed to parse" no log |
| S1.3c | `occlusion.properties` | as 15 linhas por tag | o mesmo |
| S1.3d | `sound_rates.properties` | **não vai no pack** (decidido no ensaio, 20/11/2026): nada a mudar nele (a linha `tempestade.rajada=0` perdeu o sentido: a S2 toca a rajada nova na abertura) e o mod o escreve inteiro na 1ª abertura (1.530 linhas, uma por evento de som, os nossos em -1) | o padrão do mod |

**As linhas por tag** (as tags `#devilsden_nucleo:som/*` da S0, nos três mods: 613 blocos em 15 tags). No mod, o id do bloco vem
primeiro, depois a tag, depois o SoundType e por fim o padrão (0,5 e 1,0): a tag vale sobre o SoundType. O SoundType nosso (o vidro, o
plástico, o papel, a borracha, o saco) não tem nome no mod e cairia no padrão sem a linha. O bloco que está em duas tags fica com a 1ª em
ordem alfabética (o mapa das tags é ordenado pela chave).

| tag | blocos | o SoundType (S0) | o mod daria | refletividade | oclusão | por quê |
|---|---|---|---|---|---|---|
| `som/aco_pesado` | 36 | NETHERITE_BLOCK | 1,5 e 1,0 | 1,5 | 1,0 | o aço grosso reflete como a pedra (o valor do mod) |
| `som/chapa` | 181 | COPPER | 1,25 e 1,0 | 1,25 | 1,0 | a chapa reflete como o metal do mod |
| `som/grade` | 11 | CHAIN | 0,5 e 0 | 0,3 | 0 | a grade é vazada: reflete pouco e não abafa (a corrente do mod tem a oclusão 0) |
| `som/metal_miudo` | 26 | LANTERN | 0,5 e 1,0 | 0,75 | 0,5 | metal, mas pequeno: reflete mais que o padrão e abafa pouco |
| `som/madeira` | 55 | WOOD | 0,4 e 1,0 | 0,4 | 1,0 | o valor do mod |
| `som/madeira_leve` | 8 | BAMBOO_WOOD | 0,5 e 1,0 | 0,4 | 0,75 | madeira fina: reflete como a madeira e abafa menos |
| `som/madeira_velha` | 4 | NETHER_WOOD | 0,5 e 1,0 | 0,3 | 0,8 | a madeira podre de 200 anos é porosa |
| `som/tecido` | 58 | WOOL | 0,1 e 1,5 | 0,1 | 1,5 | o estofado da pesquisa (o valor da lã no mod) |
| `som/ceramica` | 9 | DECORATED_POT | 0,5 e 1,0 | 1,0 | 1,0 | a louça é dura (a pesquisa, §3.9) |
| `som/vidro` | 17 | o nosso | 0,5 e 1,0 | 0,75 | 0,1 | o vidro do mod (GLASS): reflete e deixa passar |
| `som/plastico` | 77 | o nosso | 0,5 e 1,0 | 0,4 | 0,5 | a pesquisa, §3.9 |
| `som/papel` | 28 | o nosso | 0,5 e 1,0 | 0,2 | 0,3 | a pesquisa, §3.9 |
| `som/borracha` | 12 | o nosso | 0,5 e 1,0 | 0,15 | 0,8 | a pesquisa, §3.9 |
| `som/saco` | 11 | o nosso | 0,5 e 1,0 | 0,2 | 1,25 | o saco de lixo e a sacola (os 7 blocos que só estão nesta tag; o saco de areia é tecido, e o de cimento, papel): macios e leves, refletem pouco e abafam como a lã, um pouco menos (PROPOSTA a ouvir). São blocos de forma parcial: o mod multiplica a oclusão deles pelo `non_full_block_occlusion_factor` 0,25 (~0,31 por bloco, menos que a parede de concreto, 1,0). Os outros 4 da tag estão em mais de uma e ficam com a 1ª em ordem alfabética: a caixa de papelão com o papel; o fardo de reciclável, a lixeira de coleta seletiva e os produtos no chão com a chapa (a reverificação, 21/11/2026) |
| `som/entulho` | 80 | STONE | 1,5 e 1,0 | 1,5 | 1,0 | o concreto, o asfalto e o entulho refletem como a pedra (o valor do mod) |

## 3. A medida do custo (o FPS)

| id | o quê | o onde | o critério |
|---|---|---|---|
| S1.4 | o FPS livre (o `medir_fps 300 NOME fundo`, 5 min) andando a mesma rota, com e sem o mod, na mesma abertura de cada lado (o WAV ligado nas duas) | a avenida da metrópole do FPS de base (a rua N-S em x = -2713,9, de z = -4654 a -4594, ida e volta: o ensaio) e o túnel do metrô em (-2716,5; 54; -4641,5) (o terceiro trilho; 6 blocos livres para o oeste, ida e volta); o mundo `teste_alpha_s1_*`, a semente 20261003; com a trava `maquina-sozinha` | **aprova** se a perda do FPS médio ficar abaixo de 10% em cada lugar; o p95 e o 1% mais lento anotados; o tempo de cada som no log (o `performance_logging` ligado só na cópia da medida: "Evaluated environment for sound ... in ... ms") |
| S1.4b | se reprovar | o `environment_evaluation_ray_count` 24 e o `environment_evaluation_ray_bounces` 3, medidos de novo | abaixo de 10%; senão, o plano B (o Sound Physics Perfected, MIT: pede o sim do dono para baixar) |

## 4. A prova do eco (o RT60)

| id | o quê | o onde | o critério |
|---|---|---|---|
| S1.5a | o estalo (3 vezes o `block.note_block.hat` e 1 o `entity.firework_rocket.blast`, 5 s um do outro: a 3 s, o 2º caía na cauda da sala no ensaio) com o vento e o clima desligados (o `volume ambiente 0`, o `volume clima 0`): o `gravar_som 14` e o `lab/analisa_som.py rt60` (o EDT, o T20, o T30) | o quarto pequeno (`dd decoracao ir quarto 0`), o salão (`dd decoracao ir igreja 0` e `dd decoracao ir mercado 0`), o túnel do metrô, o ar livre (o ermo em (289, 338)) e as duas salas de prova feitas no ar (a pequena de pedra, 9 × 6 × 9, e o galpão de pedra, 31 × 12 × 31) | **com o mod: o RT60 (o EDT; o T20 quando a faixa deixa) de cada cômodo maior que o do ar livre**; sem o mod (o controle): dentro e fora iguais (a diferença do mod é o eco) |
| S1.5b | os passos do jogador (o `andar` no chão) e a criatura (o `summon` com `NoAI` e a `fase:"CACA"` da V6, a 5 blocos) dentro e fora | o quarto, o salão e o ar livre | a cauda dos passos e da voz mais longa dentro que fora (o `rt60` em cada evento); o ouvido do dono no kit |

## 5. O kit de escuta (Q38)

| id | o quê | o onde | o critério |
|---|---|---|---|
| S1.6 | o mesmo trecho (o estalo, os passos e a criatura no quarto e no salão, e no ar livre) em "sutil" (`reverb_gain` 0,7), "padrão" (1,0) e "catedral" (1,4): 3 aberturas do jogo, a mesma rota | `C:\Users\pedro\.devilsden-build\kit-escuta\S1\` (fora do OneDrive): os WAV e os espectrogramas numerados e o `OUVIR.txt` (o `analisa_som.py kit`); no Git, só os espectrogramas comprimidos (a prancha) | os 3 presets com o mesmo trecho; o RT60 crescendo do sutil ao catedral; o "padrão" vale até a resposta do dono |

## 6. O Presence Footsteps (Q40: "entra se o teste com a criatura passar")

| id | o quê | o onde | o critério |
|---|---|---|---|
| S1.7 | o jogo com o Sound Physics e o Presence Footsteps (`-Pdevilsden.som=1.5.1,passos`): o log; os passos do jogador nos materiais da S0; a criatura andando (os passos dela, da V6) e a silenciosa | o mesmo roteiro do kit, mais a criatura andando (o `dd criatura invocar`) | **passa** se: nenhum erro no log; os passos da criatura (a camada molhada e o material do chão, da V6) seguem tocando; a silenciosa segue muda; nenhum custo a mais acima de 10%. Senão, fica fora, com o porquê; a licença (o jar diz MIT; o Modrinth e o GitHub dizem PolyForm Shield 1.0.0) vai ao dono |

## 7. Os docs

| id | o quê | o onde |
|---|---|---|
| S1.8 | a ficha do Sound Physics Remastered (a versão, o lado, o depende de, os mixins, a licença GPL-3.0, os conflitos com a fonte e a data, o aviso do Linux com o JACK: o contorno `ALSOFT_DRIVERS=pulse`, para a página da P1) e a linha no catálogo | `docs/modpack/` |
| S1.9 | a seção da S1 (o eco) | `docs/design/estudos/alpha-jogavel/docs-novos/23-o-som.md`, sem apagar as outras |
| S1.10 | os roteiros da medida | `mods/dev/roteiros/alpha-s1-*.txt` |

## 8. O pronto

O eco medido (o RT60 dentro maior que fora, com o mod; igual sem ele), o custo abaixo de 10%, o preset no pack, o kit ao dono, o Presence
Footsteps julgado, a ficha e o doc 23; o `python lab/t_docs.py` sem falha nova.

## 9. O feito (20/11/2026; o detalhe e os números no doc 23, a seção da S1)

| id | o feito | a medida |
|---|---|---|
| S1.1 | ✓ a chave no `mods/dev/build.gradle` (o bloco "a S1") | o 1.5.1 carrega: o "EFX ready", nenhum erro de mixin nas 9 aberturas (8 com o 1.5.1, 1 com o 1.4.10) |
| S1.2 | ✓ o 1.5.1 fica | o 1.4.10 também medido (o mesmo custo: nenhum) |
| S1.3a a c | ✓ os 3 arquivos como o mod os reescreve, com as 15 linhas por tag | nenhum "Block definition ... not found" nem "Failed to parse" |
| S1.3d | ✓ o `sound_rates.properties` fora do pack (o padrão do mod) | |
| S1.4 | ✓ **aprovado no dispositivo de verdade** (a perda de -1,7% a +1,3%); ⚠ com o escritor wave, 22 a 26% (o escritor com o EFX, não o mod sozinho) | o 24 e 3 não muda nada |
| S1.5a | ✓ o RT60 dentro maior que fora nos 6 lugares fechados, só com o mod; sem ele, todo lugar igual ao ar livre | a igreja de madeira, a cauda curta |
| S1.5b | ✓ os passos (os 5 viram 1 evento dentro) e a criatura (o T20 dela de 1,67 fora a 2,0 a 3,1 s dentro) | o ouvido no kit |
| S1.6 | ✓ o kit (o sem, o sutil, o padrão, o catedral) | o EDT cresce do sutil ao catedral; o T20 quase não muda |
| S1.7 | ✓ **reprova: fica fora** (soma o passo dele ao da criatura, dá passo à silenciosa, troca o passo do jogador) | o log: 51 contra 89 sons na criatura; 41 contra 68 na silenciosa |
| S1.8 a S1.10 | ✓ a ficha, a linha no catálogo, o doc 23 e os roteiros | |
