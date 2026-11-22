package com.devilsden.ruinas.guardam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.guardam.PortaDoConteiner.Peca;
import com.devilsden.ruinas.guardam.PortaDoConteiner.Porta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A PORTA DO CONTÊINER PELA VOTAÇÃO (a 3ª onda da revisão independente da Alpha, 21/11/2026: o D16, o D24 e a porta atravessada do
 * integrador; a 4ª onda: os cenários de borda da 3ª reverificação), sem o jogo: as pilhas montadas à mão, com a porta virada para o norte
 * (z = 1) e o corpo atrás (z = 2 até z = 6: o contêiner de 6), o chão em y = 0. A "esquerda" é o anti-horário da frente: o oeste (x menor),
 * a esquerda de quem olha para fora pela porta (para quem olha a porta de fora, é a direita). O bloco "posto pelo jogador" aqui não tem a
 * marca (o Mundo não a conhece): a votação sozinha aguenta, e no jogo ele nem entra (o GameTestsL3 prova o mesmo no jogo, no trem).
 */
class PortaDoConteinerTest {
	private static final Direction NORTE = Direction.NORTH;

	/** O mundo do teste: as peças pela posição; o resto é o chão (y < 1), a terra posta ou o ar. */
	private static final class Mundo implements PortaDoConteiner.Leitor {
		final Map<BlockPos, Peca> pecas = new HashMap<>();
		/** A terra (ou a tocha) posta acima do chão. */
		final Set<BlockPos> terra = new HashSet<>();
		/** O chão cavado (y < 1). */
		final Set<BlockPos> cavados = new HashSet<>();

		@Override
		public Peca peca(BlockPos p) {
			return this.pecas.get(p);
		}

		/**
		 * O ar. O leitor de antes (até a 3ª onda: a base descia pelo ar) também perguntava por ele; o de agora só pergunta pela peça. O Mundo
		 * ainda responde para os mesmos casos rodarem no código de antes (o vermelho antes da 4ª onda).
		 */
		public boolean ar(BlockPos p) {
			if (this.pecas.containsKey(p)) {
				return false;
			}
			return p.getY() >= 1 ? !this.terra.contains(p) : this.cavados.contains(p);
		}

		/** Um contêiner de 6 de porta ao norte, de x0 a x0+1, de y0 a y0+1: a porta 'parte' em z = 1 e o corpo de z = 2 a z = 6. */
		Mundo conteiner(int x0, int y0, String parte, String cor) {
			return this.conteiner(x0, y0, parte, cor, 6);
		}

		/** O mesmo, de 'comprimento' (6 ou 12, como a geração): o corpo de z = 2 a z = comprimento. */
		Mundo conteiner(int x0, int y0, String parte, String cor, int comprimento) {
			return this.conteiner(x0, y0, parte, cor, comprimento, 1);
		}

		/** O mesmo, com a porta no plano z = zPorta (a geração começa cada fileira por si): o corpo de zPorta + 1 a zPorta + comprimento - 1. */
		Mundo conteiner(int x0, int y0, String parte, String cor, int comprimento, int zPorta) {
			for (int x = x0; x <= x0 + 1; x++) {
				for (int y = y0; y <= y0 + 1; y++) {
					this.pecas.put(new BlockPos(x, y, zPorta), new Peca(parte, NORTE, cor));
					for (int z = zPorta + 1; z < zPorta + comprimento; z++) {
						this.pecas.put(new BlockPos(x, y, z), new Peca("lado", NORTE, cor));
					}
				}
			}
			return this;
		}

		/** Quebra o bloco da porta (ar). */
		Mundo quebra(int x, int y) {
			this.pecas.remove(new BlockPos(x, y, 1));
			return this;
		}

		/** Quebra o bloco do corpo (ar). */
		Mundo tira(int x, int y, int z) {
			this.pecas.remove(new BlockPos(x, y, z));
			return this;
		}

		/** Troca o bloco do corpo por terra (ou uma tocha): para o leitor de agora, o mesmo que o ar; para o de antes, o chão. */
		Mundo terra(int x, int y, int z) {
			this.pecas.remove(new BlockPos(x, y, z));
			this.terra.add(new BlockPos(x, y, z));
			return this;
		}

		/** Cava o chão debaixo de (x, z). */
		Mundo cava(int x, int z) {
			this.cavados.add(new BlockPos(x, 0, z));
			return this;
		}

		/** O jogador põe um bloco de contêiner (o item põe o lado), aqui da mesma frente e da mesma cor do vizinho: o pior caso. */
		Mundo poe(int x, int y, int z, String cor) {
			this.pecas.put(new BlockPos(x, y, z), new Peca("lado", NORTE, cor));
			return this;
		}

		/** Abre a porta toda do contêiner de canto (x0, y0) (como o revirar faz). */
		Mundo abre(int x0, int y0) {
			for (BlockPos p : PortaDoConteiner.posicoes(new BlockPos(x0, y0, 1), NORTE)) {
				Peca q = this.pecas.get(p);
				if (q != null) {
					this.pecas.put(p, new Peca("aberta", q.frente(), q.cor()));
				}
			}
			return this;
		}

		Porta porta(int x, int y) {
			return this.porta(x, y, 1);
		}

		/** O clique no bloco de porta (x, y, z): a porta no plano z. */
		Porta porta(int x, int y, int z) {
			return PortaDoConteiner.achar(this, new BlockPos(x, y, z), NORTE);
		}
	}

	/** O bloco (x, y) acha a porta inteira de canto (cx, cy). */
	private static void eA(Mundo m, int x, int y, int cx, int cy, String caso) {
		Porta p = m.porta(x, y);
		assertEquals(new BlockPos(cx, cy, 1), p.canto(), caso + ": o canto da porta do bloco (" + x + ", " + y + ")");
		assertEquals(true, p.inteira(), caso + ": a porta do bloco (" + x + ", " + y + ") inteira");
	}

	/** Os 4 blocos da porta de canto (cx, cy) acham essa porta, inteira. */
	private static void todos(Mundo m, int cx, int cy, String caso) {
		for (int x = cx; x <= cx + 1; x++) {
			for (int y = cy; y <= cy + 1; y++) {
				eA(m, x, y, cx, cy, caso);
			}
		}
	}

	/** O bloco (x, y) dá "já revirado" (a porta quebrada ou ambígua). */
	private static void ja(Mundo m, int x, int y, String caso) {
		assertFalse(m.porta(x, y).inteira(), caso + ": o bloco (" + x + ", " + y + ") achou uma porta inteira");
	}

	@Test
	void aPortaSozinhaInteira() {
		todos(new Mundo().conteiner(1, 1, "porta", "azul"), 1, 1, "a porta sozinha");
	}

	/** A pilha de 2 fechados da MESMA cor: cada bloco é da porta do seu contêiner (nunca a de baixo em cima e a de cima embaixo). */
	@Test
	void aPilhaDeDoisFechadosDaMesmaCor() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul");
		todos(m, 1, 1, "a pilha, a de baixo");
		todos(m, 1, 3, "a pilha, a de cima");
	}

	/** A porta com um bloco quebrado (o contêiner sozinho): nenhum bloco que sobra acha a porta inteira. */
	@Test
	void aPortaQuebradaNuncaEInteira() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").quebra(1, 1);
		ja(m, 2, 1, "a quebrada");
		ja(m, 1, 2, "a quebrada");
		ja(m, 2, 2, "a quebrada");
	}

	/** O D16: a pilha de 2, a de baixo vasculhada (aberta) e as DUAS colunas de baixo dela quebradas; a de cima, intacta, é inteira. */
	@Test
	void oD16APilhaComAsDuasColunasDeBaixoQuebradas() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").abre(1, 1).quebra(1, 1).quebra(2, 1);
		todos(m, 1, 3, "o D16");
	}

	/** O D24: a pilha do pátio, a de baixo ABERTA de fábrica e a de cima fechada, os dois blocos mais baixos quebrados. */
	@Test
	void oD24ADeBaixoAbertaEOsDoisBlocosMaisBaixosQuebrados() {
		Mundo m = new Mundo().conteiner(1, 1, "aberta", "verde").conteiner(1, 3, "porta", "verde").quebra(1, 1).quebra(2, 1);
		todos(m, 1, 3, "o D24");
	}

	/** O D16 de lado: dois lado a lado, o da esquerda vasculhado (aberto) e a coluna da esquerda dele quebrada inteira; o da direita é inteiro. */
	@Test
	void oD16DeLado() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").abre(1, 1).quebra(1, 1).quebra(1, 2);
		todos(m, 3, 1, "o D16 de lado");
	}

	/**
	 * A PORTA ATRAVESSADA (o caso do integrador): A (x 1-2) e B (x 3-4) lado a lado, da mesma cor e frente, os dois fechados; A com a coluna x = 1
	 * da porta quebrada. O quadrado {2-3} (meia A, meia B) é fechado e inteiro, mas o corpo vota contra ele: o resto de A dá "já revirado" e B
	 * é achada pelo {3-4}.
	 */
	@Test
	void aPortaAtravessadaNaoSorteia() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").quebra(1, 1).quebra(1, 2);
		for (int y = 1; y <= 2; y++) {
			ja(m, 2, y, "a atravessada: o resto de A");
		}
		todos(m, 3, 1, "a atravessada: B");
	}

	/** O espelho: B (x 3-4) com a coluna x = 4 da porta quebrada e A intacta: A é achada pelo {1-2}; o resto de B, "já revirado". */
	@Test
	void aPortaAtravessadaEspelhadaNaoSorteia() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").quebra(4, 1).quebra(4, 2);
		todos(m, 1, 1, "a espelhada: A");
		for (int y = 1; y <= 2; y++) {
			ja(m, 3, y, "a espelhada: o resto de B");
		}
	}

	/** Um bloco do corpo quebrado atrás do clicado (na 3ª onda: "sem o corpo atrás", "já revirado"): as outras fatias votam, e a porta é achada. */
	@Test
	void oCorpoQuebradoAtrasDoBlocoNaoMataAPorta() {
		todos(new Mundo().conteiner(1, 1, "porta", "azul").tira(1, 1, 2), 1, 1, "o corpo quebrado atrás de (1, 1)");
	}

	/** A primeira fatia do corpo cortada inteira (o túnel de 2 × 2 logo atrás da porta): sem o corpo atrás, "já revirado" em todo bloco. */
	@Test
	void semNenhumaFatiaDeCorpoAtrasEJaRevirado() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").tira(1, 1, 2).tira(2, 1, 2).tira(1, 2, 2).tira(2, 2, 2);
		for (int x = 1; x <= 2; x++) {
			for (int y = 1; y <= 2; y++) {
				ja(m, x, y, "sem o corpo atrás");
			}
		}
	}

	/** O corpo de A quebrado junto de B (na 3ª onda, a fileira ímpar e "já revirado" nessa altura): nada muda, A e B são achadas. */
	@Test
	void oCorpoQuebradoJuntoDoVizinhoNaoMudaNada() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").tira(2, 1, 2);
		todos(m, 1, 1, "A");
		todos(m, 3, 1, "B");
	}

	// ------------------------------------------------------------------------------------- a 4ª onda: os cenários de borda da 3ª reverificação

	/**
	 * O item 0 (a): A e B lado a lado, da mesma cor; a coluna de FORA do corpo de A quebrada na fatia logo atrás da porta, (1, 1, 2) e
	 * (1, 2, 2). B, intacto, é achado (na 3ª onda: a fileira do corpo ímpar, "já revirado" para sempre); A também, pelas outras fatias.
	 */
	@Test
	void oCorpoDeForaDeAQuebradoNaoMataB() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").tira(1, 1, 2).tira(1, 2, 2);
		todos(m, 3, 1, "B");
		todos(m, 1, 1, "A");
	}

	/** O item 0 (a'): o D16 de lado com o túnel de 1 × 2 na coluna x = 1 de A (a porta e a fatia do corpo): B, intacto, é achado. */
	@Test
	void oTunelNaColunaDeANaoMataB() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").abre(1, 1).quebra(1, 1).quebra(1, 2).tira(1, 1, 2)
				.tira(1, 2, 2);
		todos(m, 3, 1, "B");
	}

	/**
	 * O item 0 (b) e o item 3 (a): dois blocos de contêiner postos encostados no corpo de A, sozinho, nas 2 alturas, de um lado e do outro
	 * ((3, y, 2) e (0, y, 2)). A é achado nos dois casos (na 3ª onda: a fileira de 3, "já revirado" nos 4 blocos).
	 */
	@Test
	void doisBlocosPostosEncostadosNoCorpoNaoMatamAPorta() {
		todos(new Mundo().conteiner(1, 1, "porta", "azul").poe(3, 1, 2, "azul").poe(3, 2, 2, "azul"), 1, 1, "os postos à direita");
		todos(new Mundo().conteiner(1, 1, "porta", "azul").poe(0, 1, 2, "azul").poe(0, 2, 2, "azul"), 1, 1, "os postos à esquerda");
	}

	/** O item 3 (a): A e B lado a lado; a coluna de FORA do corpo de B quebrada logo atrás da porta, (4, 1, 2) e (4, 2, 2): A é achado (antes, 0). */
	@Test
	void oCorpoDeForaDeBQuebradoNaoMataA() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").tira(4, 1, 2).tira(4, 2, 2);
		todos(m, 1, 1, "A");
		todos(m, 3, 1, "B");
	}

	/**
	 * O item 3 (b) e o 101 (1), A ATRAVESSADA PELO CORPO: A e B da mesma cor; as duas colunas de fora do corpo quebradas na MESMA altura,
	 * (1, 1, 2) e (4, 1, 2), ou dois blocos postos nas pontas, (0, 1, 2) e (5, 1, 2). Na 3ª onda o (2, 1) achava o quadrado {2-3}, inteiro, e
	 * ele sorteava; agora a fatia de cima e as do fundo votam contra ele: A e B são achadas, cada uma pelo seu.
	 */
	@Test
	void osDoisCorposDeForaNaMesmaAlturaNuncaAtravessam() {
		Mundo quebrados = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").tira(1, 1, 2).tira(4, 1, 2);
		todos(quebrados, 1, 1, "os quebrados: A");
		todos(quebrados, 3, 1, "os quebrados: B");
		Mundo postos = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").poe(0, 1, 2, "azul").poe(5, 1, 2, "azul");
		todos(postos, 1, 1, "os postos: A");
		todos(postos, 3, 1, "os postos: B");
	}

	/**
	 * O item 1 (c) e a variante do item 5, sem o chão: a pilha de 2 da mesma cor com o corpo de baixo trocado por terra (ou uma tocha) logo
	 * atrás da porta, em (1, 1, 2) e (2, 1, 2). Na 3ª onda a base parava na terra, e o 1º clique em (1, 2) achava o {y 2-3}, atravessado:
	 * agora cada bloco acha a porta do seu contêiner.
	 */
	@Test
	void aPilhaComOCorpoDeBaixoTrocadoNuncaAtravessa() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").terra(1, 1, 2).terra(2, 1, 2);
		eA(m, 1, 2, 1, 1, "o 1º clique, em (1, 2)");
		todos(m, 1, 1, "a de baixo");
		todos(m, 1, 3, "a de cima");
	}

	/**
	 * O item 1 (c) e os itens 4 e 5: o chão CAVADO debaixo do corpo, numa coluna e nas duas, no contêiner sozinho e na pilha de 2 da mesma
	 * cor. O leitor de agora nem vê o chão (o trecho para no último contêiner); o vermelho é o do código de antes, que descia pelo ar.
	 */
	@Test
	void oChaoCavadoDebaixoDoCorpoNaoMudaNada() {
		todos(new Mundo().conteiner(1, 1, "porta", "azul").cava(1, 2).cava(2, 2), 1, 1, "sozinho, as 2 colunas cavadas");
		todos(new Mundo().conteiner(1, 1, "porta", "azul").cava(1, 2), 1, 1, "sozinho, a coluna x = 1 cavada");
		Mundo pilha = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").cava(1, 2);
		eA(pilha, 1, 2, 1, 1, "a pilha, o 1º clique em (1, 2)");
		todos(pilha, 1, 1, "a pilha, a de baixo");
		todos(pilha, 1, 3, "a pilha, a de cima");
	}

	/**
	 * O pedido do integrador (a 4ª onda): o PÁTIO inteiro, as 2 fileiras da mesma cor encostadas, em pilhas de 2, nada quebrado. Cada porta é
	 * achada pelos seus 4 blocos: a votação não mata o caso comum.
	 */
	@Test
	void oPatioInteiroDaMesmaCor() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").conteiner(1, 3, "porta", "azul")
				.conteiner(3, 3, "porta", "azul");
		todos(m, 1, 1, "embaixo à esquerda");
		todos(m, 3, 1, "embaixo à direita");
		todos(m, 1, 3, "em cima à esquerda");
		todos(m, 3, 3, "em cima à direita");
	}

	/**
	 * A pilha de 3 da mesma cor (o pórtico), a do meio intacta, com a de baixo e a de cima cortadas na mesma coluna (os dois lados do trecho)
	 * em 2 das 5 fatias: essas 2 leituras erram, as outras 10 acertam, e a do meio é achada (a maioria; na concordância, ela morreria).
	 */
	@Test
	void aPilhaDeTresComOsVizinhosCortadosEmDuasFatias() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").conteiner(1, 5, "porta", "azul");
		for (int z = 2; z <= 3; z++) {
			m.tira(1, 1, z).tira(1, 6, z);
		}
		todos(m, 1, 3, "a do meio");
	}

	/** O vizinho de outra cor nunca entra na conta: B verde com a coluna de fora quebrada no comprimento inteiro, e A azul é achado. */
	@Test
	void oVizinhoDeOutraCorNaoEntraNaConta() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "verde");
		for (int y = 1; y <= 2; y++) {
			m.quebra(4, y);
			for (int z = 2; z <= 6; z++) {
				m.tira(4, y, z);
			}
		}
		todos(m, 1, 1, "A, azul");
	}

	/**
	 * O LIMITE (o doc 22 e a lista-l3): A, B e C lado a lado, da mesma cor, com as colunas de FORA de A e de C destruídas no comprimento
	 * inteiro (a porta e as 5 fatias). O que sobra é, bloco a bloco, o mesmo que 2 contêineres inteiros em x 2-3 e x 4-5: o leitor não tem como
	 * saber, e nenhuma regra sem um dado no próprio bloco tem. A resposta é a mesma nos dois mundos (os quadrados {2-3} e {4-5}); nunca sai loot
	 * a mais: são 2 sorteios para 3 portas fechadas geradas.
	 */
	@Test
	void oLimiteAsColunasDeForaDestruidasNoComprimentoInteiro() {
		Mundo destruido = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").conteiner(5, 1, "porta", "azul");
		for (int y = 1; y <= 2; y++) {
			for (int z = 1; z <= 6; z++) {
				destruido.tira(1, y, z).tira(6, y, z);
			}
		}
		Mundo inteiros = new Mundo().conteiner(2, 1, "porta", "azul").conteiner(4, 1, "porta", "azul");
		assertEquals(inteiros.pecas, destruido.pecas, "os dois mundos não são iguais bloco a bloco");
		for (int x = 2; x <= 5; x++) {
			for (int y = 1; y <= 2; y++) {
				assertEquals(inteiros.porta(x, y), destruido.porta(x, y), "o bloco (" + x + ", " + y + ")");
			}
		}
		todos(destruido, 2, 1, "o limite");
		todos(destruido, 4, 1, "o limite");
	}

	/**
	 * O LIMITE DE UM LADO SÓ, na pilha (a 4ª reverificação, 21/11/2026): não precisa da porta e alcança a pilha inteira da mesma cor. A pilha
	 * de 3 azul, intacta, e o jogador tira só a camada de cima do CORPO do contêiner do topo (y = 6, x 1-2, z 2-6: 10 blocos). Em cada fatia
	 * do corpo, a coluna vira um trecho de 5, ímpar, que não vota; sobra a fatia da porta, +2, abaixo da VANTAGEM: as 3 portas dão "já
	 * revirado", também A e B, que nem encostam no estrago (sem marca e sem loot a mais). Com um bloco de volta, as 3 são achadas: só no Mundo,
	 * que não conhece a marca (no jogo o bloco posto nasce marcado e não vota; o que dá o mesmo é um bloco que ficou, 9 dos 10 tirados). Com a
	 * camada y = 5 também tirada (o trecho volta a ser par), A e B voltam, e C, a da ponta, perde o sorteio de vez: sem a camada de fora, o
	 * corpo dela nunca vota a favor, e sem corpo ela nem tem fatia.
	 */
	@Test
	void oLimiteDeUmLadoSoACamadaDeCimaDoCorpoDoTopo() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").conteiner(1, 5, "porta", "azul");
		for (int x = 1; x <= 2; x++) {
			for (int z = 2; z <= 6; z++) {
				m.tira(x, 6, z);
			}
		}
		for (int x = 1; x <= 2; x++) {
			for (int y = 1; y <= 6; y++) {
				ja(m, x, y, "a camada de cima do corpo do topo tirada");
			}
		}
		m.pecas.put(new BlockPos(1, 6, 2), new Peca("lado", NORTE, "azul"));
		todos(m, 1, 1, "um bloco de volta: A");
		todos(m, 1, 3, "um bloco de volta: B");
		todos(m, 1, 5, "um bloco de volta: C");
		m.tira(1, 6, 2);
		for (int x = 1; x <= 2; x++) {
			for (int z = 2; z <= 6; z++) {
				m.tira(x, 5, z);
			}
		}
		todos(m, 1, 1, "a camada y = 5 também tirada: A");
		todos(m, 1, 3, "a camada y = 5 também tirada: B");
		ja(m, 1, 5, "a camada y = 5 também tirada: C, sem corpo");
	}

	/**
	 * O LIMITE DE UM LADO SÓ, de lado: A e B lado a lado, da mesma cor, e o jogador tira a coluna de fora do CORPO de A no comprimento inteiro
	 * (x = 1, y 1-2, z 2-6: 10 blocos), sem tocar na porta. Os trechos das linhas do corpo ficam de 3, ímpares; sobra a fatia da porta, +2: A e
	 * B dão "já revirado". Com o corte só na 1ª fatia (o oCorpoDeForaDeAQuebradoNaoMataB), as outras 4 votam, e as duas são achadas.
	 */
	@Test
	void oLimiteDeUmLadoSoAColunaDeForaDoCorpoDeA() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul");
		for (int y = 1; y <= 2; y++) {
			for (int z = 2; z <= 6; z++) {
				m.tira(1, y, z);
			}
		}
		for (int x = 1; x <= 4; x++) {
			for (int y = 1; y <= 2; y++) {
				ja(m, x, y, "a coluna de fora do corpo de A tirada");
			}
		}
	}

	/**
	 * O ALCANCE do limite de um lado só, de lado (a 5ª reverificação), com as portas no mesmo plano: o vizinho mais comprido tem fatias fora
	 * do corpo do da ponta, e elas votam por ele (o alcance é pelas fatias: o oAlcanceDoLimiteDeUmLadoSoEPelasFatias). A de 6 (x 1-2) e B de 12
	 * (x 3-4) lado a lado, da mesma cor, as portas no mesmo plano (a geração sorteia cada fileira do pátio por si). O jogador tira a coluna de
	 * fora do corpo de A (x = 1, y 1-2, z 2-6: 10 blocos): A dá "já revirado", mas B é achado, porque as fatias de z = 7 a z = 12, além do corpo
	 * de A, só têm o corpo dele, um trecho de 2, que vota. Cortada a coluna de fora do corpo de B (x = 4, z 2-12: 22 blocos), os dois ficam sem sorteio.
	 */
	@Test
	void oLimiteDeUmLadoSoNaoAlcancaOVizinhoMaisComprido() {
		Mundo cortadoA = new Mundo().conteiner(1, 1, "porta", "azul", 6).conteiner(3, 1, "porta", "azul", 12);
		for (int y = 1; y <= 2; y++) {
			for (int z = 2; z <= 6; z++) {
				cortadoA.tira(1, y, z);
			}
		}
		for (int x = 1; x <= 2; x++) {
			for (int y = 1; y <= 2; y++) {
				ja(cortadoA, x, y, "A, de 6, com a coluna de fora do corpo tirada");
			}
		}
		todos(cortadoA, 3, 1, "B, de 12, ao lado de A cortada");
		Mundo cortadoB = new Mundo().conteiner(1, 1, "porta", "azul", 6).conteiner(3, 1, "porta", "azul", 12);
		for (int y = 1; y <= 2; y++) {
			for (int z = 2; z <= 12; z++) {
				cortadoB.tira(4, y, z);
			}
		}
		for (int x = 1; x <= 4; x++) {
			for (int y = 1; y <= 2; y++) {
				ja(cortadoB, x, y, "B, de 12, com a coluna de fora do corpo tirada (22 blocos)");
			}
		}
	}
	/** Os 4 blocos da porta de canto (cx, cy, cz) acham essa porta, inteira; ou nenhum acha porta inteira (já revirado). */
	private static void naPorta(Mundo m, int cx, int cy, int cz, boolean achada, String caso) {
		for (int x = cx; x <= cx + 1; x++) {
			for (int y = cy; y <= cy + 1; y++) {
				Porta p = m.porta(x, y, cz);
				if (achada) {
					assertEquals(new BlockPos(cx, cy, cz), p.canto(), caso + ": o canto da porta do bloco (" + x + ", " + y + ", " + cz + ")");
					assertEquals(true, p.inteira(), caso + ": a porta do bloco (" + x + ", " + y + ", " + cz + ") inteira");
				} else {
					assertFalse(p.inteira(), caso + ": o bloco (" + x + ", " + y + ", " + cz + ") achou uma porta inteira");
				}
			}
		}
	}

	/**
	 * O ALCANCE do limite de um lado só é pelas FATIAS, não pelo comprimento (a conferência da 6ª onda): para de sortear o vizinho cujo corpo
	 * fica TODO ao lado do corpo do da ponta; o que passa dele segue, porque as fatias fora do corpo do da ponta votam por ele. A geração
	 * começa cada fileira por si, e as portas dos dois lados muitas vezes ficam em planos diferentes:
	 * <ul>
	 * <li>A de 6 com a porta em z = 1 e B de 6 com a porta em z = 3 (o corpo de B vai até z = 8): cortada a coluna de fora do corpo de A
	 * (10 blocos), A dá "já revirado" e B é achado pelas fatias z = 7 e 8;</li>
	 * <li>E de 12 com a porta em z = 1 e N de 6 com a porta DENTRO do corpo de E, em z = 4 (o corpo de N, de z = 5 a 9, todo ao lado do de E):
	 * cortada a coluna de fora do corpo de E (22 blocos), os dois dão "já revirado"; antes do corte, os dois são achados.</li>
	 * </ul>
	 */
	@Test
	void oAlcanceDoLimiteDeUmLadoSoEPelasFatias() {
		Mundo planos = new Mundo().conteiner(1, 1, "porta", "azul", 6, 1).conteiner(3, 1, "porta", "azul", 6, 3);
		naPorta(planos, 1, 1, 1, true, "A, a porta em z = 1, antes do corte");
		naPorta(planos, 3, 1, 3, true, "B, a porta em z = 3, antes do corte");
		for (int y = 1; y <= 2; y++) {
			for (int z = 2; z <= 6; z++) {
				planos.tira(1, y, z);
			}
		}
		naPorta(planos, 1, 1, 1, false, "A, com a coluna de fora do corpo tirada");
		naPorta(planos, 3, 1, 3, true, "B, a porta noutro plano, o corpo passa do de A");
		Mundo dentro = new Mundo().conteiner(3, 1, "porta", "azul", 12, 1).conteiner(1, 1, "porta", "azul", 6, 4);
		naPorta(dentro, 3, 1, 1, true, "E, de 12, antes do corte");
		naPorta(dentro, 1, 1, 4, true, "N, de 6, a porta dentro do corpo de E, antes do corte");
		for (int y = 1; y <= 2; y++) {
			for (int z = 2; z <= 12; z++) {
				dentro.tira(4, y, z);
			}
		}
		naPorta(dentro, 3, 1, 1, false, "E, com a coluna de fora do corpo tirada (22 blocos)");
		naPorta(dentro, 1, 1, 4, false, "N, o corpo todo ao lado do de E");
	}
}
