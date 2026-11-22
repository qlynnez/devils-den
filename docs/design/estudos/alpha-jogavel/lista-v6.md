# A lista da V6: os sons da criatura

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente V6 (os sons da criatura da Alpha jogável): cada evento de som (o parado pela faixa da voz, o alarme da família e o só dela, o bote, o grito, o levantar, o recuo, o golpe sem efeito, a ferida, o atordoado, o queimar, o sair da terra, o enterrar, os passos com o material do chão, o roer, o arranhar, o chamado do crepúsculo e os sons do diretor), as 3 camadas pela distância, os pedaços de cada um, a chance, o crédito e o mínimo e o teto que o teste confere

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, as legendas), salvo as palavras do dono citadas no pedido
> (`pedidos/V6.md` §2: "o barulho da criatura exibindo algum som também faz eco"; a lore, "um som bizarro, um som de uma criatura mesmo de
> filme de terror"). O pedido é o `pedidos/V6.md`; a arquitetura, o `plano.md` 2.3 ("Os sons da criatura" e "As fontes legais").

## 1. As regras que valem para todas as linhas

- **O som orgânico vem de gravação, nunca do código** (a lição `o-som-organico-nao-sai-do-codigo`): todo pedaço sai das tomadas do ElevenLabs
  que o dono gerou para o Trailer 3 (o zip `Sons Eleven Labs - Trailer 3.zip`, só lido); o código só CORTA, filtra (a distância), iguala o
  nível e escolhe. O que é ruído do mundo (a terra, o fogo, o passo do material) é o som do JOGO por referência ao evento, em outro tom, nunca
  o arquivo, e nunca o do Warden nem o do sculk.
- **A música "GHOSTEMANE - BONESAW" nunca entra:** o script recusa a fonte pelo nome e pela duração (> 10 s); o teste confere que nenhum
  arquivo e nenhuma linha de crédito a citam.
- **O formato:** OGG Vorbis MONO, 44,1 kHz, q4 (o molde do `lab/gera_sons.py`); de 0,5 a 2,0 s a voz, de 0,10 a 0,50 s o passo e o roer; as
  "camadas longas" (o chamado e o presságio, só a camada longe) até 4,0 s.
- **Tudo é decidido no CLIENTE, por quem ouve** (PROPOSTA): o servidor só manda o estado (a semente, a fase, os eventos 100 a 105); o cliente
  de cada jogador escolhe a camada pela distância DELE, a silenciosa, o tom e o pedaço. Os sons do servidor ficam só para os ganchos de fora
  (o abrigo da V4, pacote 2, e o diretor da V5), pelos eventos do `SonsDaCriatura`.
- **Nada com cara de padrão:** cada criatura tem o subconjunto dela dos pedaços da faixa, o tom dela (0,75 a 1,25), o ritmo dela e, em 30%, o
  alarme só dela; o mesmo pedaço nunca toca duas vezes seguidas na mesma criatura.
- **A categoria** é Hostis (`SoundSource.HOSTILE`), como todo `Monster`.
- **Os sais** da faixa da V6: `0xA1FA_0600L` a `0xA1FA_06FFL` (o `SaisTest`).
- **Nenhuma geração muda:** nenhuma digital.

## 2. As 3 camadas pela distância (o cliente)

| a camada | a distância de quem ouve | o arquivo | a atenuação (`attenuation_distance`) |
|---|---|---|---|
| perto | < 16 blocos | o pedaço inteiro (só o passa-alta de 60 Hz) | 24 |
| médio | 16 a 32 | o pedaço com o passa-baixa de 4 kHz, −1,5 dB | 48 |
| longe | 32 a 96, o alcance fixo (o evento com o `createFixedRangeEvent(96)`) | o passa-baixa de 1,2 kHz (o ar come o agudo), −3 dB | 96 |

O volume de cada toque segue UMA curva pela distância (−5 dB a cada distância dobrada a partir de 4 blocos), descontada a atenuação linear do
OpenAL da camada (`Channel.linearAttenuation`, `SoundEngine.java:338`; com o Sound Physics Remastered, a referência em M/2 que ele põe: o
fator 2·(1 − d/M), que passa de 1 antes de M/2, com o produto pelo volume cortado em 1, desde 21/11/2026): o nível não pula na troca de camada (16 e 32 blocos). Além de 96
blocos, nada (a criatura é desenhada e rastreada até 96: a V0).

## 3. As linhas

| id | o som | quando | as camadas | os pedaços (a fonte) | a chance e a variação | o que o teste confere (o mínimo e o teto) |
|---|---|---|---|---|---|---|
| V6-01 | a voz parada, a da caça e a da procura (a faixa da voz) | o relógio do cliente: na ESPREITA de 160 a 300 tiques, na PROCURA de 90 a 180, na CACA de 50 a 110, ÷ o ritmo (0,7 a 1,3), × o temperamento (a barulhenta 0,6, a paciente 1,3, a que espreita 1,2) | 3 | por faixa: os ESTALOS, a RESPIRAÇÃO, o GEMIDO, a ÁSPERA (as 4 tomadas, cortadas) | a faixa é do genoma (27/26/25/22%); o subconjunto dela = 60% dos pedaços da faixa (o mínimo 2), pela semente | o tom de 0,75 a 1,25 (±3% a cada vez); cada faixa ≥ 4 pedaços; o subconjunto de 2 ao todo; nenhum pedaço em > 75% das criaturas da faixa; o intervalo de 23 a 557 tiques |
| V6-02 | o alarme ("achou você") da FAMÍLIA | o aviso do bote (o evento 102, o giro: 0,6 a 1,0 s antes do bote) | perto, médio | o x01 (o começo do grito, de 0,38 a 1,05 s do `Inhuman_creature_shr_#4`), em 2 entradas (a 2ª no tom 0,94); o x02 e o x04 do grito começam no mesmo ponto (corrigido em 21/11/2026: a lista dizia "o rosnado que sobe", em 3 camadas) | em 70% das criaturas (o gene `timbreDaFamilia` da V2; a Q27) | a fatia de 60 a 80% em 10.000 genomas |
| V6-03 | o alarme SÓ DELA | o mesmo evento, nas outras | perto, médio | 16 receitas (o pedaço, a volta ao contrário, o tom) das tomadas | 30%; a receita é o gene `alarme` (0 a 15) | as 16 receitas distintas; a do gene sempre a mesma |
| V6-04 | o bote | o evento 100 | perto, médio | o ataque do grito e o estouro da tomada 1 (0,5 a 0,8 s) | o pedaço pela semente e pela vez | ≥ 3 pedaços |
| V6-05 | o grito | o evento 101 (o fogo, o sol, a barulhenta) | 3 | o grito (`Inhuman_creature_shr_#4`), 4 cortes | idem | ≥ 3 pedaços; ≤ 2,0 s |
| V6-06 | o levantar | o evento 103 | perto, médio | a subida da tomada 4 (do silêncio ao rosnado) e o gemido da tomada 2 | idem | ≥ 2 pedaços |
| V6-07 | o recuo do facho | o evento 104 | perto, médio | o fim do grito e o chiado da tomada 3 | idem | ≥ 2 pedaços |
| V6-08 | o golpe sem efeito (o baque surdo) | o evento 105 | perto | o impacto do golpe no aço (`Monster_slamming_int_#4`), com o passa-baixa de 450 Hz | o tom de 0,8 a 1,1 por toque | ≥ 2 pedaços |
| V6-09 | a ferida | o golpe que fere (o `handleDamageEvent` do cliente) | perto, médio | os estalos curtos (o osso do grito, o estouro das tomadas 1, 3 e 4) | no máximo 1 a cada 8 tiques | ≥ 4 pedaços |
| V6-10 | o atordoado | a fase ATORDOADA começa | perto, médio | o gemido que cai (o fim da tomada 1, a tomada 2) | idem | ≥ 2 pedaços |
| V6-11 | o queimar | só a ferida pelo fogo (no lugar da V6-09); a fuga começa com o grito (o evento 101) (corrigido em 21/11/2026: a lista dizia também a fase da fuga, que o cliente não toca) | perto, médio | o grito no tom baixo + o chiado do fogo do JOGO por referência (`entity.generic.burn`, o tom 0,7) | idem | o evento do jogo não é do Warden nem do sculk |
| V6-12 | o sair da terra | a fase EMERGINDO começa | perto, médio, longe | o gemido baixo + a terra do JOGO por referência (`block.rooted_dirt.break`, `block.gravel.break`, o tom 0,5 a 0,7) | idem | idem |
| V6-13 | o enterrar | a fase ENTERRANDO (e a SUMIDA) começa | perto, médio | o gemido que cai + a terra do jogo por referência | idem | idem |
| V6-14 | os passos | a cada 0,8 a 1,5 bloco andado no chão (o andar do genoma), alongado acima de 2,5 blocos/s (a cadência ≤ 5 passos/s na caçada) | perto | o passo do MATERIAL do chão (o `SoundType` do bloco debaixo; o da S0 quando ela entrar), no tom × 0,75, + a camada molhada nossa (o `passo` do genoma: MOLHADO, SECO, ESTALADO) | o tipo é do genoma (40/30/30%) | ≥ 3 pedaços por tipo; de 0,10 a 0,50 s; o passo do metal e o da madeira tocam (a rodada) |
| V6-15 | o roer (o abrigo da V4, pacote 2) | o roer, 1 a cada segundo | perto | os estalos molhados | idem | ≥ 3 pedaços |
| V6-16 | o arranhar (idem) | o arranhar na parede | perto | o raspar do golpe no aço e o chiado da tomada 3 | idem | ≥ 2 pedaços |
| V6-17 | o chamado do crepúsculo (a V5) | o diretor, ~60 s antes das 13.000, só para o jogador | longe (a atenuação 16: o diretor manda o volume 3,5, o alcance 56) | as camadas longas: as tomadas 1, 2 e 4 inteiras com o passa-baixa | idem | ≤ 4,0 s |
| V6-18 | o som longe do sinal, o aviso e o presságio (a V5) | o diretor | longe (a atenuação 16) | os pedaços longe da voz, o alarme da família longe e o chamado no tom 0,7 | idem | idem |
| V6-19 | a silenciosa | sempre | — | — | 8% dos genomas (a V2); nunca nas noites 1 e 2 | NENHUM som a ≥ 8 blocos: a voz, os eventos, os passos e, no abrigo (21/11/2026, a revisão e as duas reverificações), tudo o que ela faz soar: os sons do tocador (o roer, o arranhar, a batida e o rangido extra da porta, a terra, o cavar; desde a 3ª onda, decididos por QUEM faz o som, o `quem` do contrato `SonsDoAbrigo`, sem a geometria), a porta que ela abre (o som da porta, nos BLOCOS), o bloco que ela rói (o 2001; as partículas de 8 a 64 blocos) e o que quebra por tabela com ele (a outra metade da porta de ferro, a escada, a placa, o botão, a alavanca, a planta comum, a moldura, o quadro: a `QuebraCalada`; o pendurado nas mesmas condições do jogo; no pilar que afunda, o da base fica preso no bloco que desceu, se ele o segura; senão, cai como no jogo), fica de fora o que quebra num tique depois, pelo tique agendado: a cana-de-açúcar, o cacto, o bambu já crescido, as trepadeiras-choronas, as retorcidas e as das cavernas, a alga (e o talo de alga), a planta e a flor do coro, o caule da plantaforma grande, o andaime, o espeleotema pontiagudo em pé e o bloco que cai; e o que se apoia neles quebra junto, no tique deles, também fora da zona (por exemplo, a folha da plantaforma grande em cima do caule; a tocha, a placa, o botão, a alavanca ou a escada presos no bloco que cai, que estouram com o som do jogo); a muda de bambu e a trepadeira comum quebram na hora e já saem caladas (o doc 23 V6.4); a < 8, todos (o `RevisaoDosSonsTest`; os GameTests da `GameTestsV6` e da `GameTestsV4Abrigo`). O sinal do diretor é da V5 |
| V6-20 | as legendas vagas | cada evento | — | "Estalos molhados", "Algo se arrasta", "Uma respiração", "Um gemido ao longe"... (pt_br e en_us) | — | toda legenda existe nas duas línguas |
| V6-21 | os créditos | cada .ogg | — | a origem, o autor, a licença, a data e a fonte (a tomada e o trecho); o "elevenlabs.io" nos do ElevenLabs | — | uma linha por .ogg, e nenhuma linha sem arquivo |
| V6-22 | o portão da licença (Q15) | a montagem do zip publicado | — | `python lab/sons_da_criatura.py --portao`: sai com 1 se um .ogg de origem sem o sim do dono está no mod | a origem é DADO (`lab/criaturas/sons_da_criatura.json`): trocar = editar a lista e rodar o script, sem mexer no Java | o teste da lista; a troca para a reserva (CC0 ou os eventos do jogo) sem mudar uma linha de Java |

## 4. A paleta

Hoje, das 4 tomadas, do grito e do golpe (o que o zip tem da criatura): **77 cortes em 159 .ogg** (as camadas), com a volta ao contrário
nos 16 alarmes só dela e o tom do `sounds.json` (0,68 a 1,12) por cima do tom da criatura. A meta do pedido, **40 a 80 pedaços**, vem com as tomadas novas do prompt da V6
(o estalo molhado, o arranhar, o respirar perto, o "achou você", o atordoado, o levantar, o roer, o chamado longe): o dono gera, o script
corta, nenhuma linha de Java muda.

## 5. As provas

- **O teste sem o jogo** (`SonsDaCriaturaTest`, na vaga leve): todo .ogg mono, 44,1 kHz, ≤ 2,0 s (as longas ≤ 4,0 s), com a linha de
  crédito; nenhum arquivo nem crédito da música; o `sounds.json` e o catálogo do Java iguais; cada legenda nas duas línguas; a voz em 10.000
  genomas (o tom, a fatia do timbre de 60 a 80%, a silenciosa de 5 a 10% e muda a ≥ 8 blocos, as camadas pela distância, a curva sem pulo
  > 1,5 dB nas trocas, o subconjunto, os 16 alarmes distintos).
- **A rodada** (o mundo `teste_alpha_v6`, a semente 20261003): a criatura a 5, 15 e 30 blocos, no metal e na madeira, as linhas `[som]` do
  log (o som, a camada, a distância, o volume, o tom) e, com o escritor "wave" (o `som_wav.sh` dentro da `maquina_sozinha.sh`), o nível pela
  distância e o espectrograma. O eco (dentro e fora) é da S1 (o Sound Physics Remastered).
- **O kit de escuta ao dono** (as camadas, a voz de 6 criaturas): os .ogg numa pasta fora do Git, com a lista do que ouvir.

**O feito (20/11/2026):** o teste 6 de 6 e a suíte das criaturas 65 de 65; a rodada 1 (o log) e a rodada 2 (o WAV só dos hostis): a voz
a −7,4, −13,9 e −20,3 dB a 15, 30 e 60 blocos (a curva pede −7,5, −13,0 e −18,1), o centroide de 1.289 a 846 Hz, a silenciosa muda a 12
blocos, os passos no ferro (1.738 Hz) e nas tábuas (1.016 Hz); o doc 23, V6.13.
