package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDaPista.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;

/**
 * O CHÃO DOS AVIÕES NA PISTA DE TERRA (M4A2g, 09/10/2026): a mesma regra do chão do aeroporto (ChaoDosAvioes), pela conta da planta da
 * pista (PlantaDaPista.chaoDoAviao: o topo de cada coluna do núcleo nas duas hipóteses de bioma; a mistura e a trilha a conta não sabe, e
 * nada vai nelas). No LOTE do hangarzinho, o piso dele (o Construcao põe o piso em H e limpa o que fica acima). O APOIO só no FIRME (as
 * duas hipóteses iguais, sem objeto da mobília: PlantaDaPista.firme); proibido: o que a conta não sabe e o lote (menos o hangar onde o
 * avião está). A MOBÍLIA com a altura de cada objeto (a biruta e a manga dela, os postes da cerca, os pneus, os tambores e o estrado).
 * Guarda o que mediu (o plano de uma pista é feito numa thread só). Conta pura.
 */
final class ChaoDaPistaDeTerra extends ChaoDosAvioes {
	final PlantaDaPista pista;
	private final Map<Long, int[]> colunas = new HashMap<>();
	private final Map<Long, Byte> firmes = new HashMap<>();

	ChaoDaPistaDeTerra(PlantaDaPista pista) {
		super(pista.altura());
		this.pista = pista;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	@Override
	int[] coluna(int x, int z) {
		int[] c = this.colunas.computeIfAbsent(chave(x, z), k -> {
			Predio q = this.lote(x, z);
			if (q != null) {
				return new int[] {q.piso(), q.piso()};
			}
			int[] d = this.pista.chaoDoAviao(x, z);
			return d == null ? new int[0] : d;
		});
		return c.length == 0 ? null : c;
	}

	/**
	 * A altura (o topo do bloco de cima + 1) no ponto: a de cima das duas hipóteses; onde a conta não sabe (a mistura, a trilha, o mundo
	 * em volta), uma PAREDE alta: nenhum pedaço do desenho fica por cima do chão que a conta não sabe (o destroço da pista que passava da
	 * beira da faixa ficava no ar, ou dentro do chão da mistura). O aeroporto não precisa: a cerca é mobília e fecha o chão dele.
	 */
	@Override
	public double altura(double x, double z) {
		return this.altura((int) Math.floor(x), (int) Math.floor(z));
	}

	@Override
	double altura(int x, int z) {
		int[] c = this.coluna(x, z);
		return c == null ? this.pista.altura() + PAREDE : c[1] + 1;
	}

	/** A altura da parede do chão que a conta não sabe (blocos acima de H). */
	static final int PAREDE = 48;

	@Override
	Predio lote(int x, int z) {
		for (Predio q : this.pista.predios()) {
			if (q.contem(x, z)) {
				return q;
			}
		}
		return null;
	}

	@Override
	boolean naDuna(int x, int z) {
		return this.pista.cobertaPelaDuna(x, z);
	}

	@Override
	boolean firme(int x, int z) {
		return this.firmes.computeIfAbsent(chave(x, z), k -> (byte) (this.pista.firme(x, z) ? 1 : 0)) == 1;
	}

	@Override
	boolean proibida(int x, int z, Predio hangar, boolean patio) {
		if (hangar != null && hangar.contem(x, z)) {
			return !this.conhecido(x, z);
		}
		return !this.conhecido(x, z) || this.emLote(x, z);
	}

	@Override
	int altoDaCerca(int x, int z) {
		return 0;
	}

	/**
	 * As CAIXAS da mobília no retângulo, com a altura (o chão é H; a base, H + 1): a biruta de pé (o poste e a manga em cima, 1,25 bloco;
	 * a coluna da manga, no alto), a caída (o toco e o cano no chão), o poste da cerca (a altura dele), o pneu e o estrado (1) e o tambor (no
	 * chão ou em cima do estrado).
	 */
	@Override
	List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
		List<CaixaAlta> saida = new ArrayList<>();
		double base = this.pista.altura() + 1;
		for (Objeto o : this.pista.objetosEm(x0, z0, x1, z1)) {
			switch (o.coisa()) {
				case BIRUTA -> {
					int[] d = PlantaDoAeroporto.passo(o.rumo());
					if (o.estado() == 3) {
						saida.add(coluna(o.x(), o.z(), base, base + 1));
						for (int k = 1; k <= o.deitado(); k++) {
							saida.add(coluna(o.x() + d[0] * k, o.z() + d[1] * k, base, base + 1));
						}
					} else {
						saida.add(coluna(o.x(), o.z(), base, base + o.altura() + 1.25));
						saida.add(coluna(o.x() + d[0], o.z() + d[1], base + o.altura() - 1, base + o.altura() + 1.25));
					}
				}
				case POSTE -> saida.add(coluna(o.x(), o.z(), base, base + o.altura()));
				case TAMBOR -> saida.add(coluna(o.x(), o.z(), base + o.altura() - 1, base + o.altura()));
				default -> saida.add(coluna(o.x(), o.z(), base, base + 1));
			}
		}
		return saida;
	}

	private static CaixaAlta coluna(int x, int z, double y0, double y1) {
		return new CaixaAlta(new Trens.Caixa(x + 0.5, z + 0.5, 0, 1, 0.5, 0.5), y0, y1);
	}
}
