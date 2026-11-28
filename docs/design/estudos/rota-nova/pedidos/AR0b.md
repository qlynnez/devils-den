# Pedido da frente AR0b da rota nova: a medida da oferta da Floresta Morta

atualizado: 28/11/2026
cobre: o invólucro do pedido da AR0b (a linha da AR0b na lista-area-rural): o que ler, o worktree no main da 0.2.2, a família, a medida, as provas, o custo e o relatório

> O dono, em 27/11/2026 ~23:00, recomeçou a rota nova pelo item que consome menos tokens. A AR0 (o estudo da área rural, no main
> `316358ea`) deixou a AR0b como a 1ª frente da área rural: a medida que o estudo não fez, antes das perguntas P38 a P40. É a mais barata
> que pode rodar agora. As outras esperam:
> - a F2 espera a F3;
> - a F5 espera a F6;
> - a B1 espera a J2 no main;
> - a 8.20a (a varredura das larguras) fica para perto da 8.21, porque a lista dela envelheceria antes do uso.

## 1. O que ler

1. O `CLAUDE.md` da raiz.
2. A AR0b na `docs/design/estudos/rota-nova/lista-area-rural.md` (a seção "AR0b — A medida da oferta"). No
   `estudo-area-rural.md`, leia:
   - a seção 5.1 (a oferta, "Quantas" e "A medida da oferta");
   - o porte (a P40) e as perguntas P38 a P40 (a seção 7).

   É ali que a medida decide: se der menos de ~1 grande por mundo de 98 × 98 km, o armazém de grãos e a colheitadeira descem também para
   a média.
3. O plano, `plano.md`: a seção 3.8 (a área rural) e as regras de toda frente na seção 3.0.
4. As ferramentas:
   - o `/dd biomas RAIO PASSO NOME` (`mods/dev/src/main/java/com/devilsden/dev/mapa/AmostraBiomas.java`): pergunta direto à fonte de
     biomas, sem gerar terreno, e salva o `biomas_amplo.png` (1 pixel por amostra) e o `biomas_amplo.json`;
   - o `lab/analisa_biomas.py`;
   - o doc 05 (o `/dd biomas`, os roteiros, a seção da B4 da rota).
   - O molde é o roteiro `mods/dev/roteiros/rota-b4-antes.txt`, que rodou o `/dd biomas 16384 64 b4_clima` no código do main.
5. O doc 06 (o chão do mundo: a Floresta Morta, o clima e as águas secas). É para lá que a medida vai.
6. A operação da fábrica, a mesma das frentes da Alpha: `docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/comum.md`, os itens 4
   a 10. O item 3 não vale, porque o seu worktree já existe.

## 2. O worktree e o nome

- **O worktree:** `C:\Users\pedro\.devilsden-build\wt-rota-ar0b`, no ramo `rota-ar0b`, saído do main com este pedido (a 0.2.2), com o
  sparse de sempre (sem `docs/design/fotos/` e `docs/video/`).
- **A pasta de build:** `C:\Users\pedro\.devilsden-build\wt-rota-ar0b-build`.
- **O t_docs:** no worktree, 1 falha conhecida: a pasta `docs/video/`. Desde 28/11/2026, os links para ela saem à parte. Qualquer outra
  falha é sua.
- **O código dos mods é o do main.** A AR0b não muda nada em `mods/`; o roteiro novo vai em `mods/dev/roteiros/rota-ar0b.txt`. Não há sal
  nem digital.
- **Os mundos:** novos, um por semente, com o nome `teste_rn_ar0b_<a semente>`. As 2 sementes:
  - a `20261003`, a das fotos da rota;
  - a `-977011983113982915`, a do dono, a mesma do mundo da J2.

  Se a fonte de biomas pedir outra coisa, diga por quê.

## 3. A família (a trava: `familia.sh toma AR0b <família>`)

- **L-analisa-biomas:** o `lab/analisa_biomas.py` e o teste dele.

Os docs (o 06, o 05 se o roteiro entrar lá, a lista e o estudo) não têm trava: a costura é do integrador na junção.

## 4. A medida (o que entra)

1. **O `/dd biomas` nas 2 sementes,** numa área de ~33 × 33 km em volta da origem (o raio 16.384).
   - O passo tem de resolver o raio inscrito de 25 blocos: 8 ou menos.
   - Antes, meça o tempo num raio pequeno. Se o passo 8 nas 2 sementes passar de ~1 h de máquina, use o 16, com a faixa de 25 anotada
     como grosseira.
   - O roteiro roda pela fila do cliente, como as rodadas das outras frentes.
2. **O `lab/analisa_biomas.py` ganha a transformada de distância** (euclidiana, em blocos) sobre a máscara da Floresta Morta. Para cada
   semente:
   - a fração da área de Floresta com o raio inscrito de 25, 50, 80, 150 e 250 ou mais (80, 150 e 250 são as meias pegadas do sítio, da
     média e da grande);
   - as manchas por 100 km² em cada faixa. Uma mancha é um componente conexo de Floresta; a faixa dela é a do maior raio inscrito dentro
     dela;
   - quantas grandes (o raio 250) cabem num mundo de 98 × 98 km, pela densidade medida (a reserva da P40).

   A borda da área corta manchas e subestima o raio. Conte à parte as que tocam a borda, ou meça numa área interna, e diga qual escolheu.
3. **A prova do lab** (um pytest ao lado dos que existem):
   - um disco sintético de raio conhecido dá esse raio, com a tolerância de 1 passo;
   - dois discos separados dão 2 manchas;
   - a mancha cortada pela borda é tratada como você escolheu no item 2.
4. **A saída:**
   - a tabela, no doc 06: as 2 sementes, a área, o passo, o tempo de cada rodada e as faixas;
   - uma prancha pequena com a máscara da Floresta pintada pelas faixas do raio (as duas sementes lado a lado), em
     `docs/design/estudos/rota-nova/ar0b-floresta-faixas.jpg`;
   - a linha da AR0b na `lista-area-rural.md`, marcada, com o resultado;
   - no `estudo-area-rural.md`, a seção 5.1 com a consequência. Se der menos de ~1 grande por mundo de 98 × 98 km, a reserva da P40
     vale. Isso vai ao dono, com o padrão.

## 5. O que não fazer

- Nada em `mods/` além do roteiro. Nada de gerar chunks além do que a câmera do roteiro já gera.
- Nunca abra os mundos ou os perfis do dono.
- Não decida as P38 a P40: a medida só as informa.

## 6. O custo e o relatório

- **O custo:** alvo 9 e teto 16 M eq. O fixo dela é de 5 a 8: sem mudança de mod e sem build inteiro; o dev compila para a rodada. Se for
  passar do teto, pare e avise o integrador.
- **O relatório ao integrador:**
  - os commits (locais no `rota-ar0b`, sem push, com o `Co-Authored-By` de sempre);
  - a tabela das 2 sementes;
  - o tempo das rodadas;
  - a prancha;
  - o pytest verde;
  - o t_docs, com só a falha conhecida;
  - o custo;
  - o que não deu, com o porquê.
