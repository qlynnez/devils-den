# Manual do Segundo Cérebro

Como montar e manter a memória secundária de qualquer projeto, para que nenhuma sessão de IA
comece do zero.

**Para o agente que recebeu este arquivo:** ele é uma instrução completa. Leia até o fim, faça as
perguntas da seção 3.1 ao dono do projeto e execute a instalação da seção 3. Não copie exemplos ao
pé da letra: adapte os nomes dos acervos ao assunto do projeto, mantendo a lógica.

---

## 1. O que é, e o problema que resolve

Uma conversa com IA some quando termina. O que não foi escrito é refeito do zero na sessão
seguinte, com custo de tempo, de tokens e, pior, com conclusões diferentes das anteriores.

O segundo cérebro é um conjunto de **arquivos Markdown ligados entre si**, com três propriedades:

1. **Um agente sem contexto acha a resposta em poucos passos**, porque cada tipo de pergunta tem
   um lugar e cada lugar tem uma porta de entrada.
2. **Um humano navega tudo no Obsidian**, porque os arquivos se ligam por `[[links]]` e formam um
   grafo.
3. **Ele não apodrece em silêncio**, porque um teste automático reprova link quebrado, documento
   órfão e citação de código que não existe mais.

## 2. Os princípios (são eles que decidem os casos não previstos)

1. **Cada acervo responde um tipo de pergunta.** Misturar acervos dá resposta desatualizada ou
   sem o motivo. A tabela "pergunta → acervo" fica no arquivo de instruções do agente.
2. **Um acervo, uma porta.** Toda pasta tem um arquivo `00-...` que é o índice dela. Começa-se
   sempre pela porta; dali os links levam ao documento certo.
3. **A documentação descreve o presente; a memória guarda o porquê e o histórico.** Nunca escreva
   a mesma coisa nos dois: um aponta para o outro.
4. **A realidade ganha do escrito.** Se um documento divergir do código que roda, do dado medido
   ou do estado real do sistema, o agente para, cita as duas versões e pergunta ao dono. Não
   escolhe sozinho nem corrige em silêncio.
5. **Procure antes de escrever.** Se o fato já existe, atualize aquele arquivo. Duplicata é o pior
   caso: duas versões, uma delas velha, e ninguém sabe qual.
6. **Estar no acervo não é estar no índice.** Documento que a porta não aponta não existe para a
   próxima sessão. Todo arquivo novo entra na porta no mesmo dia.
7. **Ligue nos dois sentidos.** O documento novo cita os vizinhos, e os vizinhos apontam de volta.
8. **Data absoluta, sempre.** `02/10/2026`, nunca "ontem" ou "semana passada".
9. **Número só entra com fonte e data. Diga o que NÃO foi verificado.** Leitura de código ou de
   material externo não é achado medido; escreva o limite no próprio documento.
10. **Feche cada tema com o registro.** Terminou um assunto: memória datada e, se virou regra
    reutilizável, uma lição.

## 3. Instalação num projeto novo

### 3.1 Perguntas ao dono (antes de criar qualquer coisa)

- O que é o projeto, em duas frases, e o que ele **não** é?
- Quais decisões já estão tomadas e não devem ser reabertas?
- O que é **intocável** (partes que o agente só altera por pedido explícito)?
- Existe um sistema rodando (produção)? Onde, e como se confere o estado real dele?
- Que tipos de pergunta você faz com mais frequência? (Isso define os acervos.)
- O projeto está numa pasta sincronizada por nuvem (OneDrive, Dropbox, iCloud)? Ver seção 8.

### 3.2 A estrutura de pastas

```
<projeto>/
├── CLAUDE.md  (ou AGENTS.md)      instruções do agente: a ordem de consulta e as regras
├── docs/
│   ├── arquitetura/               como o sistema funciona HOJE
│   │   ├── 00-mapa.md             a porta; também aponta para as outras pastas
│   │   └── 01-..., 02-...
│   ├── aprendizados/              lições transferíveis (uma regra por arquivo)
│   │   └── 00-indice.md           tabela "a regra, em uma frase" + busca reversa
│   ├── ferramental/               o que já existe: scripts, ferramentas, perguntas já respondidas
│   │   └── 00-manual.md
│   └── <outros acervos>/          só quando houver um tipo de pergunta que nenhum acima responde
│       └── 00-porta.md
├── memoria/                       fatos datados, decisões, o porquê  (ver 3.3)
│   ├── MEMORY.md                  o índice: uma linha por memória
│   └── <slug>.md                  um arquivo por fato
└── lab/t_docs.py                  o teste que impede o apodrecimento (seção 6)
```

Os acervos, e a pergunta que cada um responde:

| acervo | responde | comece com ele? |
|---|---|---|
| **memória** | "o que foi decidido, e por quê?" | sim |
| **arquitetura** | "como isso funciona hoje?" · "por que X não aconteceu?" | sim |
| **aprendizados** | "essa ideia nova já tem resposta?" | sim |
| **ferramental** | "já existe script ou ferramenta que faz isso?" | quando houver mais de ~10 scripts |
| **interface / produto** (site, app, API) | "de onde vem o que aparece na tela?" | se o projeto tiver uma |
| **fontes externas** (vídeos, artigos, entrevistas, documentos de terceiros) | "isso já apareceu em outra fonte?" | se houver estudo de material externo |
| **sessões** | "em qual conversa eu tratei disso?" | se houver várias conversas longas em paralelo |
| **índice de símbolos** (grafo de código ou busca) | "onde mora a função X?" | se houver código |

Comece pelos três primeiros. Acervo vazio é ruído: crie os outros quando a primeira pergunta
daquele tipo aparecer. Arquivo solto na raiz de `docs/` é proibido: tudo mora dentro de um acervo.

### 3.3 Onde mora a memória

- Se o agente tem memória persistente própria (no Claude Code, a pasta
  `~/.claude/projects/<projeto>/memory/`), use-a: ela é carregada sozinha em toda sessão.
- Caso contrário, crie `memoria/` no projeto e mande o arquivo de instruções ler
  `memoria/MEMORY.md` no início de toda sessão.
- Em qualquer dos casos, mantenha **uma cópia de segurança** em outro disco ou pasta, somente
  leitura, atualizada por script depois de cada escrita.

### 3.4 O cofre do Obsidian

O cofre é uma pasta **separada do projeto**, que só contém atalhos para as pastas reais e uma
página inicial. Assim o Obsidian vê tudo como um grafo único, sem mover nenhum arquivo.

Windows (PowerShell), uma junção por acervo:

```powershell
New-Item -ItemType Junction -Path "C:\Users\<voce>\Obsidian\<Cofre>\<pasta>" -Target "<projeto>\docs\<pasta>"
New-Item -ItemType Junction -Path "C:\Users\<voce>\Obsidian\<Cofre>\memoria" -Target "<pasta real da memoria>"
```

macOS / Linux:

```bash
ln -s "<projeto>/docs/<pasta>" "$HOME/Obsidian/<Cofre>/<pasta>"
```

Crie no cofre um `000-INICIO.md` (arquivo real) com um link para a porta de cada acervo. Duas
consequências que pegam de surpresa: pasta nova em `docs/` fica invisível até ganhar a própria
junção, e a edição se faz sempre pelo caminho real (o atalho só espelha).

### 3.5 Ordem de execução

1. Fazer as perguntas da 3.1.
2. Criar as pastas e as portas (mesmo que cada porta tenha uma linha só).
3. Criar a memória, o `MEMORY.md` e o script de cópia de segurança.
4. Escrever o bloco do arquivo de instruções (molde 4.6).
5. Criar o cofre do Obsidian e as junções; abrir e conferir que os links resolvem.
6. Escrever o teste de documentação (seção 6) e provar que ele **reprova** quando deve: quebre
   um link de propósito e veja o teste falhar antes de confiar nele.
7. Primeira carga: documentar a arquitetura lendo o sistema real, e registrar na memória as
   decisões que o dono ditou em 3.1.

## 4. Os moldes

### 4.1 Porta de um acervo (`00-mapa.md`, `00-indice.md`, `00-porta.md`)

```markdown
---
title: <Nome do acervo> — a porta de entrada
atualizado: DD/MM/AAAA
cobre: <que tipo de pergunta esta pasta responde>
---

# <Nome do acervo>

Comece aqui. Se a sua pergunta é "<exemplo>", vá para [[01-...]].

| documento | responde |
|---|---|
| [[01-nome]] | <uma frase> |
| [[02-nome]] | <uma frase> |

Outros acervos: [[../aprendizados/00-indice]] · [[../ferramental/00-manual]]
```

### 4.2 Documento de arquitetura (o presente)

```markdown
---
title: <o que descreve>
atualizado: DD/MM/AAAA
cobre: <arquivos, módulos ou processos descritos>
---

# <Título>

## O que é
## Como funciona (passo a passo)
## Onde quebra, e como se percebe
## O que conferir antes de mexer

Vizinhos: [[02-...]] · [[03-...]]   Origem: [[slug-da-memoria]]
```

Cite código por **função e trecho**, não por número de linha: o número envelhece a cada linha
inserida.

### 4.3 Lição transferível (`docs/aprendizados/<slug>.md`)

Uma lição não é um relato: é uma regra que responde uma **classe** de propostas futuras.

```markdown
---
title: <a regra, em poucas palavras>
atualizado: DD/MM/AAAA
forca: FUNDAMENTAL | FORTE | ÚTIL
tema: <uma palavra da lista de temas do índice>
responde: "<a pergunta que alguém vai fazer>" · "<outra forma de perguntar>"
---

## A regra
<uma ou duas frases>

## O que foi medido
<números, com fonte e data>

## Como usar
<quando alguém propuser X, faça Y>

## Os limites
<o que NÃO foi verificado; onde a regra pode não valer>

## De onde veio
[[slug-da-memoria]] · <script, experimento ou documento de origem>
```

Força: **FUNDAMENTAL** decide sozinha (proposta que a contraria morre ali); **FORTE** decide quase
sempre ou troca a pergunta; **ÚTIL** poupa trabalho.

O `00-indice.md` tem duas tabelas: a das regras (lição, regra em uma frase, força, tema) e a
**busca reversa** ("se a proposta é do tipo... leia..."). Lição nova entra nas duas. Regra de uso:
ler a coluna "a regra" **antes** de investigar qualquer ideia nova.

### 4.4 Memória (`<slug-em-kebab-case>.md`)

```markdown
---
name: <o mesmo slug do nome do arquivo>
description: <uma linha, COM A DATA — é o que decide a relevância numa busca>
metadata:
  type: user | feedback | project | reference
---

<o fato, a decisão ou a medida, em prosa livre>

**Why:** <a razão>
**How to apply:** <quando isso muda o que se faz>

Ligações: [[outra-memoria]] · documento: `docs/<acervo>/<arquivo>.md`
```

Tipos: `user` (quem é o dono, como trabalha), `feedback` (correção ou confirmação de como
trabalhar), `project` (decisão, prazo, estado), `reference` (onde achar algo fora do projeto).

**Não vai para a memória:** o que se deduz lendo o código, histórico do git, receita de conserto
(mora no código e no commit), estado passageiro da conversa, e **nenhuma credencial, token ou
cookie** (segredo mora numa pasta própria fora do versionamento e é citado só pelo nome).

### 4.5 `MEMORY.md` (o índice)

Carregado em toda sessão, então é curto: **uma linha por memória, sem conteúdo dentro**.

```markdown
# Memória

> ⚑ <as 3 a 5 regras que valem para qualquer tarefa, uma linha cada, com link>

## Quem é o usuário
- [Título](arquivo.md) — gancho de uma linha

## Como está rodando agora
- [Título](arquivo.md) — gancho

## Decisões e regras
## Como os achados foram validados
## Encerrado
```

Marcadores: ⚑ regra que decide · ⛑ armadilha que já custou caro. Capítulo encerrado continua no
índice, marcado como HISTÓRICO, para que ninguém o reabra por engano.

### 4.6 Bloco para o arquivo de instruções do agente (`CLAUDE.md` / `AGENTS.md`)

```markdown
# <Projeto> — como achar a resposta antes de procurar

## O que é este projeto (e o que não é)
<duas frases> · Intocáveis: <lista>. Só se altera por pedido explícito do dono.

## A ordem de consulta. Siga antes de abrir qualquer outra coisa.

| se a pergunta é sobre… | vá para | exemplo |
|---|---|---|
| uma IDEIA NOVA | `docs/aprendizados/00-indice.md` | "e se a gente fizesse X?" |
| como o sistema funciona | `docs/arquitetura/00-mapa.md` | "por que não aconteceu Y?" |
| o que já existe pronto | `docs/ferramental/00-manual.md` | "já temos script para isso?" |
| o que foi decidido, e por quê | a memória (`MEMORY.md`) | "por que escolhemos Z?" |
| como REGISTRAR algo novo | seção "Como adicionar conhecimento" | "aprendi algo — onde escrevo?" |

Não troque os acervos: a documentação descreve o presente, a memória guarda o porquê.

## Trava de coerência
Se algo lido divergir do que está rodando ou do dado medido: PARE, cite as duas versões e
pergunte ao dono qual vale. Não escolha sozinho, não corrija em silêncio.

## Como adicionar conhecimento
<a tabela da seção 5.2 deste manual, com os caminhos reais do projeto>

## Antes de dar por terminado
`python lab/t_docs.py` tem de passar.
```

Mantenha esse arquivo como **mapa**, não como conteúdo: ele diz aonde ir. Se o agente suportar
ganchos (hooks), vale forçar a leitura da porta antes de mexer nas pastas críticas.

### 4.7 Ficha de fonte externa (só se houver esse acervo)

O caminho é sempre: **fonte → ficha → padrão → hipótese → verificação → lição**.

```markdown
---
title: <fonte>
atualizado: DD/MM/AAAA
origem: <link ou arquivo>   autor: <quem>
---
## O que a fonte DECLARA
## O que foi OBSERVADO de fato (e onde diverge do declarado)
## Termos usados (ligar ao vocabulário do acervo)
## Candidatos a hipótese
```

Ficha não é achado. Um padrão só existe quando aparece em mais de uma fonte independente, e só
vira regra depois de verificado.

## 5. As rotinas

### 5.1 Ler (toda sessão)

1. O arquivo de instruções e o `MEMORY.md` já estão carregados: confira as regras do topo.
2. Classifique a pergunta pela tabela de consulta e abra **a porta** do acervo certo.
3. Siga os links até o documento. Só depois abra código ou investigue.
4. Antes de agir com base no que leu, confira contra a realidade se for barato conferir.

### 5.2 Escrever (para onde vai cada coisa)

| o que é | onde |
|---|---|
| fato datado, decisão, medida, pedido ou correção do dono, o porquê | memória, um arquivo por fato |
| regra que responde uma classe de propostas futuras | lição em `aprendizados/` + as duas linhas do índice |
| como o sistema funciona hoje | editar o documento de arquitetura que já existe |
| script ou ferramenta nova | ficha no catálogo do ferramental, no mesmo dia |
| material externo estudado | ficha no acervo de fontes |

Passos de toda escrita:

1. **Procurar** (busca por palavra-chave na memória e em `docs/`). Existe? Atualize. Está errado?
   Corrija ou apague.
2. **Copiar o molde** de um vizinho do mesmo tipo.
3. **Ligar nos dois sentidos** e acrescentar a linha na porta (ou no `MEMORY.md`).
4. **Atualizar as contagens** que citam o total ("as N lições", "N documentos"): elas vivem em
   vários arquivos e envelhecem sozinhas. Busque o número antigo e corrija todos.
5. **Rodar o teste** e a cópia de segurança da memória.

### 5.3 Sintaxe de link (Obsidian)

- mesma pasta: `[[nome]]` (sem `.md`, sem caminho)
- outra pasta: `[[../aprendizados/nome]]`
- memória: `[[slug]]`
- seção: `[[nome#Título da seção]]`

O alvo de um link para **documento** tem de existir. Link para memória ainda não escrita é
permitido: marca algo a registrar depois.

### 5.4 Manutenção

- Quando uma decisão muda, **atualize** a memória antiga (ou marque como HISTÓRICO com a data);
  não empilhe uma nova ao lado.
- Periodicamente: fundir duplicatas, podar o `MEMORY.md`, conferir se as portas listam tudo.
- Se o dono tiver um caderno pessoal de ideias dentro da memória, ele é **somente leitura** para o
  agente: o agente deriva dele uma lista de pendências em outro arquivo, esse sim editável.

## 6. O teste que impede o apodrecimento

Um script (`lab/t_docs.py` ou equivalente) que roda antes de qualquer entrega e reprova quando:

1. um `[[link]]` para documento aponta para arquivo que não existe;
2. um documento de um acervo não é alcançável a partir da porta dele;
3. uma pasta de `docs/` não está na lista de acervos do teste, ou não tem porta;
4. uma citação `arquivo:linha` aponta para linha vazia ou comentário;
5. menos de ~85% dos trechos entre crases que parecem código (têm `(`, `=`, `[` ou são
   `snake_case`) existem de fato no repositório.

Para não tropeçar no item 5, em prosa cite o nome sem parênteses, ou não use crases.

Se houver catálogo de scripts, um segundo teste reprova quando um script não tem ficha.

⚠ Antes de confiar no teste, **prove que ele reprova**: introduza cada defeito de propósito e veja
a falha. Um teste que passa sem rodar nenhuma verificação é pior que não ter teste.

## 7. Pasta nova em `docs/` (raro)

Só quando nenhum acervo existente couber. No mesmo dia: criar a pasta **com a porta dentro**;
registrá-la no teste; fazer o mapa da arquitetura apontar para ela; criar a junção no cofre do
Obsidian; acrescentar a linha na tabela de consulta e no `000-INICIO.md`.

## 8. Armadilhas que já custaram caro

- **Sincronização de nuvem pode reverter arquivos** para versões antigas sem avisar. Prefira
  manter o projeto fora da pasta sincronizada; se não der, tenha um comando que compare o local
  com a referência (produção ou versionamento) e rode-o antes de qualquer trabalho. A memória
  fica fora da pasta sincronizada, com cópia de segurança.
- **Duas mãos no mesmo arquivo.** Não edite um arquivo enquanto outro agente o lê para
  descrevê-lo: as citações saem tortas.
- **Afirmar o esperado em vez de medir.** Se conferir custa uma chamada, confira antes de escrever.
- **Contagens espalhadas.** O número certo num arquivo e errado em quatro outros é incoerência que
  trava a sessão seguinte.
- **Documento descritivo usado como histórico** (ou memória usada como descrição do presente):
  a resposta vem sem o motivo, ou desatualizada.
- **Segredo em documento.** Nunca.

## 9. Pronto quando

- [ ] O arquivo de instruções tem a tabela de consulta, a trava de coerência e o caminho de escrita.
- [ ] Cada acervo tem porta, e toda porta lista todos os documentos da pasta.
- [ ] `MEMORY.md` existe, com uma linha por memória e as regras gerais no topo.
- [ ] O cofre do Obsidian abre, e o grafo mostra os acervos ligados entre si.
- [ ] O teste de documentação passa, e foi visto reprovando um defeito plantado.
- [ ] Há cópia de segurança da memória, atualizada por script.
- [ ] Um agente sem contexto, recebendo só uma pergunta, chega ao documento certo em até três
      passos. Teste isso de verdade com uma sessão nova.
