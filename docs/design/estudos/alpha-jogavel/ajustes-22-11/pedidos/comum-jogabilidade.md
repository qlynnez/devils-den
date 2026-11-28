# O pedido comum das frentes da jogabilidade (26/11/2026)

atualizado: 28/11/2026
cobre: as regras que valem para as 4 frentes da jogabilidade pedida pelo dono depois de jogar a Alpha (J1 a J4): o que muda em relação ao `comum.md` dos 5 defeitos, os nomes, os sais, os arquivos de costura, a ordem entre as frentes e o que vai ao dono

> O dono, em 26/11/2026 ~19:15: "Comece a jogabilidade e a versão 0.2.1". As 4 frentes saem do main de agora. O escopo de cada uma é a
> seção G1 a G4 do `../escopo.md` (o workflow `wf_a7047263-b7c`, de 22/11/2026). As decisões do dono estão no
> `docs/design/04-ajustes-da-alpha.md`; o resto segue o padrão escrito no pedido de cada frente.

1. **Vale tudo do `comum.md`** (nesta pasta): o que ler, do começo ao fim, a API, o build na vaga leve, as fotos num mundo novo, as
   digitais, as regras do dono, a lista, o fim e o relatório. Leia-o primeiro. Abaixo vêm só as diferenças e o que é novo.
2. **Os nomes.**

   | frente | o item | a seção do escopo |
   |---|---|---|
   | J1 | onde o jogador nasce, pela dificuldade, e a Q49 (b) | G1 |
   | J2 | os assentamentos 30% maiores, na área | G2 |
   | J3 | o susto que mata no escuro | G3 |
   | J4 | as tochas que apagam e a Q50 (b) | G4 |

   - O "G" do escopo colide com as frentes dos gráficos da Alpha (a G0, a G1 e a G3, com as listas `lista-g1.md` e `lista-g3.md`).
     Por isso as frentes se chamam J1 a J4.
   - O ramo é `ajuste-j<n>`; o worktree, `C:\Users\pedro\.devilsden-build\wt-ajuste-j<n>`; a pasta de build,
     `C:\Users\pedro\.devilsden-build\wt-ajuste-j<n>-build`.
   - A lista da frente fica em `docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-j<n>.md`.
3. **O worktree.** O comando do `comum.md`, item 3, com uma correção: no Git Bash, o caminho que começa com `/` vira `C:/Program Files/Git/...`
   no sparse-checkout (medido em 26/11/2026). Use o `MSYS_NO_PATHCONV=1`:

       cd "/c/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den"
       git worktree add --no-checkout -b ajuste-j<n> /c/Users/pedro/.devilsden-build/wt-ajuste-j<n> main
       cd /c/Users/pedro/.devilsden-build/wt-ajuste-j<n>
       MSYS_NO_PATHCONV=1 git sparse-checkout set --no-cone '/*' '!/docs/design/fotos/' '!/docs/video/'
       git checkout -f ajuste-j<n>

   Confira com `git sparse-checkout list` (sem `Program Files`) e com `ls mods`.
4. **Os sais.** A faixa nova de cada frente é `0xA1FA_XXNNL`, com XX = 60 (J1), 61 (J2), 62 (J3) e 63 (J4). Elas estavam livres no grep de
   26/11/2026. Não mexa no javadoc do `SaisTest`: o integrador põe as 4 faixas na junção.
5. **As famílias e os arquivos de costura.**
   - Cada pedido lista as famílias da frente. Tome a trava delas antes de mudar um arquivo e mude só esses arquivos.
   - Os **arquivos de costura** são de mais de uma frente e não têm trava. Neles, só acréscimos pequenos, em lugar próprio (um bloco
     novo, uma linha nova), sem reescrever o que já existe. O integrador resolve o conflito na junção. São eles:
     - nas criaturas: `DevilsDenCriaturas.java`, `client/DevilsDenCriaturasClient.java`, os `devilsden_criaturas*.mixins.json` e o
       `lang/pt_br.json` e o `lang/en_us.json`;
     - no dev: o `src/main/resources/fabric.mod.json` (a lista dos GameTests);
     - nos docs: o `21-as-criaturas.md` (J3 e J4), o `08-cidades-e-estradas.md` e o `05-ferramentas-de-teste.md` (J1 e J2), o
       `01-ambiente.md` (as ferramentas do `lab/`), o `guia-para-jogar.md` (J1 e J4), e o `perguntas-ao-dono.md`, o `plano.md` e o
       `pedidos/V5.md` da Alpha (J3 e J4).
   - **Só o integrador** escreve no `04-ajustes-da-alpha.md`, na `lista-do-depois.md` e na memória. A lição nova entra com as duas
     linhas do índice; a contagem de lições o integrador acerta na junção.
6. **A ordem entre as frentes.**
   - **A J1 e a J2.** A J1 escolhe a cidade pelo mapa dos povoados, e a J2 faz o mapa crescer. A J1 lê o mapa SEMPRE pela mesma entrada
     que o jogo usa (o `SalDosPovoados` e o `Rodovias.de(level)`), nunca por um `new Povoados(...)` próprio. Assim o mundo da J2
     passa sozinho para a J1. Os centros dos povoados não mudam com a J2; os raios mudam: nenhum teste da J1 fixa raio. A prova da J1
     no jogo roda primeiro com as cidades de hoje (para achar defeito cedo); a prova final, com as duas juntas, é do integrador na junção.
   - **A J3 e a J4.** As duas mexem nas criaturas e usam a mesma luz: o susto lê a luz do momento, e a tocha que a J4 apaga deixa o
     lugar escuro. A J4 é dona do `ParametrosDaNoite`, do `LugarDeNascer` e da pasta `goals/abrigo/`; a J3 é dona da pasta
     `goals/caca/`, do diretor e da `Percepcao`. As duas se medem juntas nas arenas da V5-p2 depois da junção.
     A fração das encenações perto do fogo, da J4, não sai nas arenas: a caçadora ocupa a vaga principal, e o único fogo fica aos
     pés dela (a revisão da J4, 28/11/2026). Ela virou o GameTest `aFracaoDasEncenacoesPertoDoFogo`, no `GameTestsTochas`.
7. **O build e o trem.** As vagas leves de sempre. O build inteiro, os GameTests de todos e as digitais vão no expresso do integrador,
   na junção das frentes prontas. Em 26/11/2026 ~19:20 roda o 33º expresso (a versão 0.2.1): a vaga leve espera sozinha.
8. **O perfil da CurseForge é do dono.** Nenhuma frente mexe em `C:\Users\pedro\curseforge\`; ler o `latest.log` do perfil é permitido.
9. **O que vai ao dono.** As pranchas e as capturas vão ao integrador, que as mostra ao dono. O que muda o que ele vê e ouve (a cena do
   susto, a tocha queimada, o lugar de nascer) traz a prancha ANTES/DEPOIS e, no susto, o som.
