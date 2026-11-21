package com.devilsden.ruinas.guardam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.guardam.PortaDoConteiner.Peca;
import com.devilsden.ruinas.guardam.PortaDoConteiner.Porta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A PORTA DO CONTÊINER PELA GEOMETRIA (a 3ª onda da revisão independente da Alpha, 21/11/2026: o D16, o D24 e a porta atravessada do
 * integrador), sem o jogo: as pilhas montadas à mão, com a porta virada para o norte (z = 1) e o corpo atrás (z = 2), o chão em y = 0. A
 * esquerda de quem olha a porta de fora é o anti-horário da frente: o oeste (x menor). O GameTestsL3 prova o mesmo no jogo, no trem.
 */
class PortaDoConteinerTest {
	private static final Direction NORTE = Direction.NORTH;

	/** O mundo do teste: as peças pela posição; y < 1 é o chão; o resto, o ar. */
	private static final class Mundo implements PortaDoConteiner.Leitor {
		final Map<BlockPos, Peca> pecas = new HashMap<>();

		@Override
		public Peca peca(BlockPos p) {
			return this.pecas.get(p);
		}

		@Override
		public boolean ar(BlockPos p) {
			return p.getY() >= 1 && !this.pecas.containsKey(p);
		}

		/** Um contêiner de porta ao norte, de x0 a x0+1, de y0 a y0+1, a porta 'parte' em z = 1 e o corpo em z = 2 e 3. */
		Mundo conteiner(int x0, int y0, String parte, String cor) {
			for (int x = x0; x <= x0 + 1; x++) {
				for (int y = y0; y <= y0 + 1; y++) {
					this.pecas.put(new BlockPos(x, y, 1), new Peca(parte, NORTE, cor));
					this.pecas.put(new BlockPos(x, y, 2), new Peca("lado", NORTE, cor));
					this.pecas.put(new BlockPos(x, y, 3), new Peca("lado", NORTE, cor));
				}
			}
			return this;
		}

		/** Quebra o bloco da porta (ar). */
		Mundo quebra(int x, int y) {
			this.pecas.remove(new BlockPos(x, y, 1));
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
			return PortaDoConteiner.achar(this, new BlockPos(x, y, 1), NORTE);
		}
	}

	private static void eA(Mundo m, int x, int y, int cx, int cy, boolean inteira, String caso) {
		Porta p = m.porta(x, y);
		assertEquals(new BlockPos(cx, cy, 1), p.canto(), caso + ": o canto da porta do bloco (" + x + ", " + y + ")");
		assertEquals(inteira, p.inteira(), caso + ": a porta do bloco (" + x + ", " + y + ") inteira");
	}

	@Test
	void aPortaSozinhaInteira() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul");
		for (int x = 1; x <= 2; x++) {
			for (int y = 1; y <= 2; y++) {
				eA(m, x, y, 1, 1, true, "a porta sozinha");
			}
		}
	}

	/** A pilha de 2 fechados da MESMA cor: cada bloco é da porta do seu contêiner (nunca a de baixo em cima e a de cima embaixo). */
	@Test
	void aPilhaDeDoisFechadosDaMesmaCor() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul");
		for (int x = 1; x <= 2; x++) {
			eA(m, x, 1, 1, 1, true, "a pilha");
			eA(m, x, 2, 1, 1, true, "a pilha");
			eA(m, x, 3, 1, 3, true, "a pilha");
			eA(m, x, 4, 1, 3, true, "a pilha");
		}
	}

	/** A porta com um bloco quebrado (o contêiner sozinho): nenhum bloco que sobra acha a porta inteira. */
	@Test
	void aPortaQuebradaNuncaEInteira() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").quebra(1, 1);
		eA(m, 2, 1, 1, 1, false, "a quebrada");
		eA(m, 1, 2, 1, 1, false, "a quebrada");
		eA(m, 2, 2, 1, 1, false, "a quebrada");
	}

	/** O D16: a pilha de 2, a de baixo vasculhada (aberta) e as DUAS colunas de baixo dela quebradas; a de cima, intacta, é inteira. */
	@Test
	void oD16APilhaComAsDuasColunasDeBaixoQuebradas() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(1, 3, "porta", "azul").abre(1, 1).quebra(1, 1).quebra(2, 1);
		for (int x = 1; x <= 2; x++) {
			eA(m, x, 3, 1, 3, true, "o D16");
			eA(m, x, 4, 1, 3, true, "o D16");
		}
	}

	/** O D24: a pilha do pátio, a de baixo ABERTA de fábrica e a de cima fechada, os dois blocos mais baixos quebrados. */
	@Test
	void oD24ADeBaixoAbertaEOsDoisBlocosMaisBaixosQuebrados() {
		Mundo m = new Mundo().conteiner(1, 1, "aberta", "verde").conteiner(1, 3, "porta", "verde").quebra(1, 1).quebra(2, 1);
		for (int x = 1; x <= 2; x++) {
			eA(m, x, 3, 1, 3, true, "o D24");
			eA(m, x, 4, 1, 3, true, "o D24");
		}
	}

	/** O D16 de lado: dois lado a lado, o da esquerda vasculhado (aberto) e a coluna da esquerda dele quebrada inteira; o da direita é inteiro. */
	@Test
	void oD16DeLado() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").abre(1, 1).quebra(1, 1).quebra(1, 2);
		for (int x = 3; x <= 4; x++) {
			eA(m, x, 1, 3, 1, true, "o D16 de lado");
			eA(m, x, 2, 3, 1, true, "o D16 de lado");
		}
	}

	/**
	 * A PORTA ATRAVESSADA (o caso do integrador): A (x 1-2) e B (x 3-4) lado a lado, da mesma cor e frente, os dois fechados; A com a coluna x = 1
	 * quebrada inteira. O quadrado {2-3} (meia A, meia B) é fechado e inteiro, mas não é o das âncoras: o bloco x = 2 é de A (quebrada, "já
	 * revirado") e o x = 3 é de B (inteira, sorteia pelo {3-4}).
	 */
	@Test
	void aPortaAtravessadaNaoSorteia() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").quebra(1, 1).quebra(1, 2);
		for (int y = 1; y <= 2; y++) {
			eA(m, 2, y, 1, 1, false, "a atravessada: o resto de A");
			eA(m, 3, y, 3, 1, true, "a atravessada: B");
			eA(m, 4, y, 3, 1, true, "a atravessada: B");
		}
	}

	/** O espelho: B (x 3-4) com a coluna x = 4 quebrada inteira e A intacta: A sorteia pelo {1-2}; o resto de B, "já revirado". */
	@Test
	void aPortaAtravessadaEspelhadaNaoSorteia() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul").quebra(4, 1).quebra(4, 2);
		for (int y = 1; y <= 2; y++) {
			eA(m, 1, y, 1, 1, true, "a espelhada: A");
			eA(m, 2, y, 1, 1, true, "a espelhada: A");
			eA(m, 3, y, 3, 1, false, "a espelhada: o resto de B");
		}
	}

	/**
	 * Sem o corpo atrás (quebrado), as âncoras são ambíguas e a porta dá "já revirado" (antes isso que um quadrado atravessado): o bloco sem o
	 * corpo atrás e o vizinho dele na mesma altura (a fileira do corpo fica ímpar); na altura de cima, o corpo está inteiro e a porta é achada.
	 */
	@Test
	void semOCorpoAtrasEJaRevirado() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul");
		m.pecas.remove(new BlockPos(1, 1, 2));
		assertFalse(m.porta(1, 1).inteira(), "sem o corpo atrás do bloco clicado");
		assertFalse(m.porta(2, 1).inteira(), "a fileira do corpo de 1 (o vizinho quebrado) não diz de que lado é o par");
		eA(m, 1, 2, 1, 1, true, "a altura de cima, com o corpo inteiro");
	}

	/** O corpo quebrado ao lado (o de A, junto de B): A fica ambígua nessa altura, B não; na altura de cima, A é achada. */
	@Test
	void aFileiraImparEAmbiguaSoNaAlturaDela() {
		Mundo m = new Mundo().conteiner(1, 1, "porta", "azul").conteiner(3, 1, "porta", "azul");
		m.pecas.remove(new BlockPos(2, 1, 2));
		assertFalse(m.porta(1, 1).inteira(), "a fileira do corpo de 1 (o 2 quebrado)");
		assertFalse(m.porta(2, 1).inteira(), "sem o corpo atrás");
		eA(m, 3, 1, 3, 1, true, "B, com a fileira do corpo dele inteira");
		eA(m, 1, 2, 1, 1, true, "A pela altura de cima");
	}
}
