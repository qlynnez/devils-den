package com.devilsden.criaturas.navegacao;

/**
 * A MEDIDA DAS BUSCAS de caminho dela (a V4, pacote 2; o risco da V4 "o custo do avaliador com vários jogadores (medido)"): os nós
 * visitados e o tempo de cada busca, a última e o pior, por navegação. O teto dos nós é o do jogo: o seguir × 16
 * ({@code PathNavigation.java:59}: 768 com o seguir 48). Nenhum teste afirma tempo: o tempo só se anota.
 */
public final class MedidaDasBuscas {
	private int buscas;
	private int ultimosNos;
	private long ultimosNanos;
	private int maisNos;
	private long maisNanos;
	private long somaNanos;

	/** Anota uma busca. */
	public void anotar(int nos, long nanos) {
		this.buscas++;
		this.ultimosNos = nos;
		this.ultimosNanos = nanos;
		this.maisNos = Math.max(this.maisNos, nos);
		this.maisNanos = Math.max(this.maisNanos, nanos);
		this.somaNanos += nanos;
	}

	public int buscas() {
		return this.buscas;
	}

	public int ultimosNos() {
		return this.ultimosNos;
	}

	public long ultimosNanos() {
		return this.ultimosNanos;
	}

	/** O maior número de nós visitados numa busca. */
	public int maisNos() {
		return this.maisNos;
	}

	public long maisNanos() {
		return this.maisNanos;
	}

	/** O tempo médio de uma busca, em microssegundos. */
	public double mediaMicros() {
		return this.buscas == 0 ? 0.0 : this.somaNanos / 1000.0 / this.buscas;
	}

	@Override
	public String toString() {
		return String.format(java.util.Locale.ROOT, "%d buscas; a pior com %d nós e %.0f µs; a média %.0f µs", this.buscas, this.maisNos,
				this.maisNanos / 1000.0, this.mediaMicros());
	}
}
