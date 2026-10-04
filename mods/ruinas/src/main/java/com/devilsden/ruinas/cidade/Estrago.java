package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.estrada.Desgaste;

/**
 * O ESTRAGO de um prédio, coluna por coluna: quantos blocos de parede sobraram em pé e até onde as
 * lajes de dentro ficaram. Conta pura, que só depende da ficha do prédio, das explosões e da
 * semente: a coluna de um chunk concorda com a do vizinho, seja qual for gerado primeiro.
 *
 * As regras (pedido do dono: "evitar blocos voando"):
 * - o alto do prédio cai mais quanto menor o estado, com a borda irregular; os cantos aguentam mais;
 * - uma explosão corta a parede onde a esfera a pega, e TUDO o que estava acima cai junto: parede
 *   não fica pendurada sobre um buraco;
 * - a laje de dentro só fica até a altura que as quatro paredes em volta ainda alcançam.
 */
public final class Estrago {
	private final Desgaste desgaste;

	public Estrago(Desgaste desgaste) {
		this.desgaste = desgaste;
	}

	/** Quantos blocos de parede (ou de pilar) sobram na coluna (x, z), contando do piso. */
	public int alturaDaParede(Predio p, int x, int z, List<Explosao> explosoes) {
		int total = p.altura();
		if (total == 0) {
			return 0;
		}
		double base = total * (0.3 + 0.7 * p.estado());
		double ruga = (this.desgaste.ruido(x, z, 3.0, 50 + (p.semente() & 15)) - 0.5) * 2 * (1 - p.estado()) * total * 0.6;
		boolean canto = (x == p.x0() || x == p.x1()) && (z == p.z0() || z == p.z1());
		double h = Math.min(base + ruga + (canto ? 2 : 0), this.corte(p, x, z, explosoes));
		return (int) Math.max(0, Math.min(total, Math.floor(h)));
	}

	/** Até onde (contando do piso) as lajes de dentro ficam: o que as quatro paredes em volta ainda alcançam. */
	public int alturaDentro(Predio p, int x, int z, List<Explosao> explosoes) {
		int h = Math.min(Math.min(this.alturaDaParede(p, p.x0(), z, explosoes), this.alturaDaParede(p, p.x1(), z, explosoes)),
				Math.min(this.alturaDaParede(p, x, p.z0(), explosoes), this.alturaDaParede(p, x, p.z1(), explosoes)));
		return (int) Math.max(0, Math.min(h, Math.floor(this.corte(p, x, z, explosoes))));
	}

	/**
	 * A altura (do piso) onde a explosão mais baixa pega a coluna: dali para cima, caiu tudo. A borda
	 * da esfera é irregular (de 85% a 115% do raio). Sem explosão na coluna, um número enorme.
	 */
	public double corte(Predio p, int x, int z, List<Explosao> explosoes) {
		double corte = Double.MAX_VALUE;
		for (Explosao e : explosoes) {
			double r = e.raio() * (0.85 + 0.3 * this.desgaste.ruido(x, z, 2.0, 61));
			double d = e.distancia(x, z);
			if (d < r) {
				corte = Math.min(corte, Math.max(0, e.y() - Math.sqrt(r * r - d * d) - p.piso()));
			}
		}
		return corte;
	}

	/** Um número de 0 a 1 só desta posição e deste canal (o "dado" do prédio). */
	public double dado(int x, int y, int z, long canal) {
		return this.desgaste.dado(x * 0x632BE59BL + z, y, canal);
	}

	/** Ruído suave de 0 a 1 (ver Desgaste.ruido). */
	public double ruido(int x, int z, double escala, long canal) {
		return this.desgaste.ruido(x, z, escala, canal);
	}
}
