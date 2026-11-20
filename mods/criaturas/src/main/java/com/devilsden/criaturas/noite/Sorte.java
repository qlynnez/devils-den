package com.devilsden.criaturas.noite;

import com.devilsden.criaturas.genoma.Genomas;

/**
 * A SORTE do diretor da noite (a V5, 20/11/2026): o SplitMix64 (o passo dourado e o misturador do {@link Genomas#mistura}), conta pura, a
 * mesma em qualquer máquina e em qualquer JVM. Toda semente em {@code long}. O plano da noite ({@link PlanoDaNoite}) e a mente
 * ({@link MenteDaNoite}) sorteiam só por ela: a mesma semente dá a mesma noite (o teste das 1.000 noites e a noite que volta depois de
 * recarregar o mundo).
 */
public final class Sorte {
	private long estado;

	public Sorte(long semente) {
		this.estado = semente;
	}

	/** O próximo número de 64 bits. */
	public long proximo() {
		this.estado += 0x9E3779B97F4A7C15L;
		return Genomas.mistura(this.estado);
	}

	/** Um inteiro de {@code a} a {@code b}, os dois inclusive ({@code b < a} dá {@code a}). */
	public int entre(int a, int b) {
		if (b <= a) {
			return a;
		}
		return a + (int) Long.remainderUnsigned(this.proximo(), (long) b - a + 1L);
	}

	/** Um número em [0, 1) com 53 bits. */
	public double unidade() {
		return (this.proximo() >>> 11) * 0x1.0p-53;
	}

	/** Um número em [a, b). */
	public double entre(double a, double b) {
		return a + (b - a) * this.unidade();
	}

	/** Verdadeiro com a chance {@code p} (0 a 1). */
	public boolean chance(double p) {
		return this.unidade() < p;
	}
}
