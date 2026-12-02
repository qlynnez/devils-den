# Devils Den — como achar a resposta antes de procurar

## O que é este projeto (e o que não é)

Devils Den é um universo literário do dono, um sonho de infância, que vira **mods e um modpack de
Minecraft**. Desde 02/12/2026 (a mudança de rota do dono), o mundo é o teto do Nether de um MMORPG
em realidade virtual: um inferno frio, o lixão dos desenvolvedores, de onde o jogador escapa por um
portal (`docs/lore/03-o-teto-do-nether.md`). A lore anterior, a do holocausto nuclear, ficou como histórico. Plataforma fechada: **Fabric + Minecraft 1.20.1**. Nada está publicado
ainda: não há servidor nem página.

**Intocáveis:** a lore (`docs/lore/`) e a escolha Fabric 1.20.1. Só se alteram por pedido
explícito do dono.

Responder sempre em **português**. O dono dita por voz: nomes estranhos podem ser erro de
transcrição.

## A ordem de consulta. Siga antes de abrir qualquer outra coisa.

| se a pergunta é sobre… | vá para | exemplo |
|---|---|---|
| uma IDEIA NOVA, ou "já tentamos isso?" | `docs/aprendizados/00-indice.md` | "e se a gente fizesse X?" |
| código de modding que NÃO COMPILA, ou exemplo do MCP/tutorial | `docs/aprendizados/00-indice.md` (a busca reversa) | "copiei do wiki e deu erro" |
| CONFLITO entre mods, ou o IMPACTO de mudar/adicionar algo | `docs/modpack/00-catalogo.md` | "esse mod briga com aquele?" |
| como o ambiente e os mods funcionam hoje | `docs/arquitetura/00-mapa.md` | "como eu compilo um mod?" |
| a HISTÓRIA do universo (somente leitura) | `docs/lore/00-canone.md` | "isso combina com a lore?" |
| o que o dono PEDIU, o que falta, a ORDEM dos marcos | `docs/design/00-capitulos.md` | "o que vem depois da atmosfera?" |
| um VÍDEO para as redes: o que já foi feito, onde está o final, como pedir um novo | `docs/video/00-videos.md` | "faz um Reel da metrópole" |
| a PUBLICAÇÃO na CurseForge: o zip do modpack, o texto da página, o estado do envio, como lançar versão nova | `docs/curseforge/00-curseforge.md` | "o modpack já está na CurseForge?" |
| o que foi decidido, e por quê | a memória: `MEMORY.md` em `C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\` (fora do projeto; os `[[links]]` sem pasta nos documentos apontam para lá) | "por que Fabric e não NeoForge?" |
| como REGISTRAR algo novo | a seção "Como adicionar conhecimento" abaixo | "aprendi algo, onde escrevo?" |

Não troque os acervos: a documentação descreve o presente, a memória guarda o porquê.

## Antes de escrever código de modding

1. **Não confie na memória do modelo para API de Fabric.** Consulte o MCP `mcmodding`
   (ferramentas `mcp__mcmodding__*`). Para nome exato de classe ou método, use `search_mappings`
   ou `get_class_details` com `minecraft_version` 1.20.1.
2. Confira a versão de cada resultado: a busca de docs devolve a 26.x primeiro
   (`docs/aprendizados/mcp-devolve-a-versao-mais-nova.md`). Quase nada documenta o 1.20.1: a
   fonte de verdade é o código do próprio jogo, consultado com `python lab/fonte_mc.py Classe` ou
   `python lab/fonte_mc.py --busca texto` (`docs/arquitetura/03-fontes-para-1-20-1.md`).
3. Nosso código usa nomes **Mojmap**; tutorial com Identifier ou Item.Settings é Yarn
   (`docs/aprendizados/yarn-nao-e-mojmap.md`).
4. Quem decide é o compilador: `gradlew.bat build` na pasta do mod. Mod novo nasce copiando o
   molde `lab/mod-teste/` (`docs/arquitetura/02-anatomia-de-um-mod.md`).

## Trava de coerência

Se algo lido divergir do que está rodando, do build ou do dado medido: **PARE**, cite as duas
versões e pergunte ao dono qual vale. Não escolha sozinho, não corrija em silêncio. Vale também
para o que você mesmo afirmou antes: se a medida desmentir, diga.

## Como adicionar conhecimento

| o que é | onde |
|---|---|
| fato datado, decisão, medida, pedido ou correção do dono, o porquê | memória, um arquivo por fato, mais a linha no `MEMORY.md` |
| regra que responde uma classe de propostas futuras | lição em `docs/aprendizados/`, mais as duas linhas do `00-indice.md` (regras e busca reversa) |
| um mod entrou, saiu ou mudou de versão no pack; conflito descoberto | ficha em `docs/modpack/` e a linha no `00-catalogo.md` |
| como o ambiente ou um mod funciona hoje | editar o documento de `docs/arquitetura/` que já existe |
| texto novo da lore enviado pelo dono | `docs/lore/`, só copiando o que o dono mandou, mais a linha no `00-canone.md` |
| pedido novo do dono para o jogo (um capítulo, uma mecânica) | `docs/design/`, fiel ao que ele disse; ideia do agente marcada como proposta |
| marco do roteiro concluído | a situação no `docs/design/02-roteiro-capitulo-1.md` e o "como funciona" em `docs/arquitetura/` |
| script novo no `lab/` | a tabela de ferramentas em `docs/arquitetura/01-ambiente.md` |
| pedido de vídeo novo, ou o andamento de um vídeo | o documento da peça em `docs/video/` (pedido, análise, plano, levantamento, registro), mais a linha no `00-videos.md`; o vídeo final em `docs/video/reels/` |

Passos de toda escrita:
1. **Procurar** antes: existe? Atualize. Está errado? Corrija.
2. **Copiar o molde** de um vizinho do mesmo tipo (o manual está em `MANUAL-SEGUNDO-CEREBRO.md`).
3. **Ligar nos dois sentidos** e pôr a linha na porta (ou no `MEMORY.md`).
4. **Atualizar as contagens** ("são N lições"), em todo lugar onde aparecem.
5. Datas sempre absolutas (DD/MM/AAAA). Número só com fonte e data.

Pasta nova em `docs/`: só quando nenhum acervo couber. No mesmo dia: porta, a lista do
`lab/t_docs.py`, o `00-mapa.md`, esta tabela, a junção no cofre `C:\Users\pedro\Obsidian\DevilsDen`
e o `000-INICIO.md` do cofre.

## Antes de dar por terminado

- `python lab/t_docs.py` tem de passar.
- Mexeu na memória: `python lab/backup_memoria.py`.
- Mexeu num mod: `gradlew.bat build` passou na pasta dele.
