package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * OS INTERIORES DO COMÉRCIO EM TODOS OS TAMANHOS (a revisão de 16/10/2026): o InterioresTest sorteia o banco e a oficina de 10 a 20 de
 * frente; a escolha dos lotes aceita de 10 x 9 até 24 x 24 (e a feira, o quarteirão da vila, até 40 x 40). Em cada tamanho e nas quatro
 * frentes: nenhuma exceção, nenhum móvel em cima do fosso da oficina (no mundo, o fosso é AR), dentro de uma peça do desenho ou fora do lote,
 * nem dois na mesma célula.
 */
class InterioresDoComercioTest {
	/**
	 * As provas desta classe são as das frentes de antes, na regra de antes da 4S (12/11/2026: a 4S muda o hospital, a farmácia, a
	 * delegacia, o quartel, o presídio e os públicos do abrigo de mangueira; a prova dela é o Frente4STest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}

	@Test
	void todosOsTamanhos() {
		SplittableRandom r = new SplittableRandom(51740);
		int predios = 0;
		int moveis = 0;
		for (Tipo tipo : new Tipo[] {Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA}) {
			boolean feira = tipo == Tipo.FEIRA;
			int max = feira ? 40 : 24;
			for (int w = feira ? 15 : 10; w <= max; w++) {
				for (int d = feira ? 15 : 9; d <= max; d++) {
					Frente frente = Frente.values()[(w * 7 + d) & 3];
					boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
					int lx = troca ? d : w;
					int lz = troca ? w : d;
					int andares = tipo == Tipo.BANCO && d >= 11 && r.nextBoolean() ? 2 : feira ? 0 : 1;
					Predio p = new Predio(tipo, 800, 1600, 800 + lx - 1, 1600 + lz - 1, andares, 70, Predio.Estilo.CONCRETO, frente,
							0.2 + 0.75 * r.nextDouble(), r.nextLong());
					Volume v = Arquiteto.projetar(p, List.of());
					List<Interiores.Movel> lista = Interiores.de(p, v);
					predios++;
					Set<Long> celulas = new HashSet<>();
					for (Interiores.Movel m : lista) {
						moveis++;
						String quem = tipo + " " + w + " x " + d + " " + frente + ": " + m;
						assertTrue(p.contem(m.x(), m.z()), quem + " fora do lote");
						// o de parede da parte 2 (17/10/2026) vai no bloco de cima do piso: a célula dele é a de cima
						int acima = m.mobilia().naParede() ? 1 : 0;
						assertTrue(celulas.add(((long) m.x() << 40) ^ ((long) (m.y() + acima) << 20) ^ m.z()), quem + " em cima de outro");
						int x = m.x() - p.x0();
						int y = m.y() - p.piso();
						int z = m.z() - p.z0();
						Peca embaixo = v.em(x, y - 1, z);
						assertTrue(embaixo != Peca.FOSSO && embaixo != Peca.FOSSO_DEGRAU, quem + " em cima do fosso");
						assertTrue(embaixo.solida(), quem + " voando");
						assertTrue(!v.em(x, y, z).solida() || v.em(x, y, z) == Peca.NADA, quem + " dentro de " + v.em(x, y, z));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os interiores do comércio em todos os tamanhos: %d prédios, %d móveis, nenhum fora do lugar%n",
				predios, moveis);
		assertTrue(moveis > predios, "poucos móveis: " + moveis);
	}
}
