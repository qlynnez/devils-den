package com.devilsden.ruinas.industria;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * UMA OBRA DA INDÚSTRIA (M4A5, 16/10/2026): o desenho bloco a bloco de um lote inteiro (ou da entrada), numa caixa local de u (ao longo
 * da frente), y (de 0, o primeiro bloco acima do chão do distrito, para cima) e v (o fundo: v = 0 é a frente, virada para a rua). Como o
 * Volume dos prédios, mas só com o Material da indústria e o 'dir' de cada célula (Material.Jeito). Depois de desenhada: o SUPORTE (tudo
 * o que não encosta no chão por uma cadeia de blocos sai: nada voando) e a COMPACTAÇÃO (só as células cheias, por coluna: Pronta).
 * <p>
 * O dado de cada célula (o estrago, as manchas) sai da posição e da semente (dado): o mesmo desenho dá sempre a mesma obra.
 */
public final class Obra {
	public final int lu;
	public final int la;
	public final int lv;
	private final short[] celulas;
	private final long semente;

	public Obra(int lu, int la, int lv, long semente) {
		this.lu = lu;
		this.la = la;
		this.lv = lv;
		this.celulas = new short[lu * la * lv];
		this.semente = semente;
	}

	/** O código de uma célula: o material (8 bits), o dir (2) e o extra (4). */
	static short codigo(Material m, int dir, int extra) {
		return (short) (m.ordinal() | (dir & 3) << 8 | (extra & 15) << 10);
	}

	public static Material material(int codigo) {
		return Material.values()[codigo & 0xFF];
	}

	public static int dir(int codigo) {
		return codigo >> 8 & 3;
	}

	public static int extra(int codigo) {
		return codigo >> 10 & 15;
	}

	public boolean dentro(int u, int y, int v) {
		return u >= 0 && y >= 0 && v >= 0 && u < this.lu && y < this.la && v < this.lv;
	}

	private int indice(int u, int y, int v) {
		return (y * this.lv + v) * this.lu + u;
	}

	public Material em(int u, int y, int v) {
		return this.dentro(u, y, v) ? material(this.celulas[this.indice(u, y, v)]) : Material.NADA;
	}

	public int codigoEm(int u, int y, int v) {
		return this.dentro(u, y, v) ? this.celulas[this.indice(u, y, v)] & 0xFFFF : 0;
	}

	public void por(int u, int y, int v, Material m) {
		this.por(u, y, v, m, 0, 0);
	}

	public void por(int u, int y, int v, Material m, int dir) {
		this.por(u, y, v, m, dir, 0);
	}

	public void por(int u, int y, int v, Material m, int dir, int extra) {
		if (this.dentro(u, y, v)) {
			this.celulas[this.indice(u, y, v)] = codigo(m, dir, extra);
		}
	}

	/** Só onde ainda não há nada sólido. */
	public void porSeVazio(int u, int y, int v, Material m, int dir) {
		if (!this.em(u, y, v).solido()) {
			this.por(u, y, v, m, dir, 0);
		}
	}

	public void tirar(int u, int y, int v) {
		this.por(u, y, v, Material.NADA, 0, 0);
	}

	/** Um número de 0 a 1 que só depende da semente da obra, da posição e do canal. */
	public double dado(int u, int y, int v, int canal) {
		long h = this.semente ^ (u * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (v * 0x165667B19E3779F9L) ^ (canal * 0x27D4EB2F165667C5L);
		h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
		h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
		h ^= h >>> 31;
		return (h >>> 11) * 0x1.0p-53;
	}

	// ============================================================================================ as formas
	/** A caixa cheia [u0, u1] × [y0, y1] × [v0, v1]. */
	public void caixa(int u0, int y0, int v0, int u1, int y1, int v1, Material m) {
		for (int y = y0; y <= y1; y++) {
			for (int v = v0; v <= v1; v++) {
				for (int u = u0; u <= u1; u++) {
					this.por(u, y, v, m);
				}
			}
		}
	}

	/** As quatro paredes da caixa (sem o piso e o teto); 'paineis' põe o painel no eixo da parede (o vidro, a grade). */
	public void paredes(int u0, int y0, int v0, int u1, int y1, int v1, Material m) {
		boolean painel = m.jeito == Material.Jeito.PAINEL || m.jeito == Material.Jeito.TRELICA;
		for (int y = y0; y <= y1; y++) {
			for (int u = u0; u <= u1; u++) {
				this.por(u, y, v0, m, painel ? 0 : 0);
				this.por(u, y, v1, m, painel ? 0 : 0);
			}
			for (int v = v0; v <= v1; v++) {
				this.por(u0, y, v, m, painel ? 2 : 0);
				this.por(u1, y, v, m, painel ? 2 : 0);
			}
		}
	}

	/** A coluna (du, dv) está no disco de raio r (o círculo arredondado: du² + dv² ≤ r² + r)? */
	public static boolean noDisco(int du, int dv, int r) {
		return du * du + dv * dv <= r * r + r;
	}

	/**
	 * O CILINDRO de pé com o meio na coluna (cu, cv), de raio r, de y0 a y1: só a casca (oco) ou cheio. O 'tampa' fecha o topo (o disco
	 * inteiro em y1).
	 */
	public void cilindro(int cu, int cv, int r, int y0, int y1, Material m, boolean oco, boolean tampa) {
		for (int du = -r; du <= r; du++) {
			for (int dv = -r; dv <= r; dv++) {
				if (!noDisco(du, dv, r)) {
					continue;
				}
				boolean casca = !noDisco(du, dv, r - 1) || r == 0;
				for (int y = y0; y <= y1; y++) {
					if (!oco || casca || tampa && y == y1) {
						this.por(cu + du, y, cv + dv, m);
					}
				}
			}
		}
	}

	/** O CILINDRO DEITADO ao longo de u (de u0 a u1), com o meio em (cy, cv), de raio r: a casca e as duas tampas. */
	public void cilindroEmU(int u0, int u1, int cy, int cv, int r, Material m) {
		for (int dy = -r; dy <= r; dy++) {
			for (int dv = -r; dv <= r; dv++) {
				if (!noDisco(dy, dv, r)) {
					continue;
				}
				boolean casca = !noDisco(dy, dv, r - 1) || r == 0;
				for (int u = u0; u <= u1; u++) {
					if (casca || u == u0 || u == u1) {
						this.por(u, cy + dy, cv + dv, m);
					}
				}
			}
		}
	}

	/** O mesmo, ao longo de v. */
	public void cilindroEmV(int v0, int v1, int cy, int cu, int r, Material m) {
		for (int dy = -r; dy <= r; dy++) {
			for (int du = -r; du <= r; du++) {
				if (!noDisco(dy, du, r)) {
					continue;
				}
				boolean casca = !noDisco(dy, du, r - 1) || r == 0;
				for (int v = v0; v <= v1; v++) {
					if (casca || v == v0 || v == v1) {
						this.por(cu + du, cy + dy, v, m);
					}
				}
			}
		}
	}

	/** A reta de blocos de (u0, y0, v0) a (u1, y1, v1) (os passos do maior eixo), com o material e o dir. */
	public void linha(int u0, int y0, int v0, int u1, int y1, int v1, Material m, int dir) {
		int n = Math.max(Math.abs(u1 - u0), Math.max(Math.abs(y1 - y0), Math.abs(v1 - v0)));
		for (int i = 0; i <= n; i++) {
			double t = n == 0 ? 0 : (double) i / n;
			this.por((int) Math.round(u0 + (u1 - u0) * t), (int) Math.round(y0 + (y1 - y0) * t), (int) Math.round(v0 + (v1 - v0) * t), m, dir);
		}
	}

	// ============================================================================================ o suporte
	/**
	 * O SUPORTE: tira toda célula sólida que não chega ao chão (y = 0, a camada do chão, ou y = 1, o que está em cima dele) por uma cadeia de células sólidas encostadas (as 6 vizinhas). O que
	 * o estrago soltou no ar sai; o que caiu de propósito já está no chão. Devolve quantas saíram.
	 */
	public int suporte() {
		int n = this.celulas.length;
		boolean[] preso = new boolean[n];
		ArrayDeque<Integer> fila = new ArrayDeque<>();
		for (int y = 0; y <= Math.min(1, this.la - 1); y++) {
			for (int v = 0; v < this.lv; v++) {
				for (int u = 0; u < this.lu; u++) {
					int i = this.indice(u, y, v);
					if (material(this.celulas[i]).solido()) {
						preso[i] = true;
						fila.add(i);
					}
				}
			}
		}
		int area = this.lu * this.lv;
		while (!fila.isEmpty()) {
			int i = fila.poll();
			int y = i / area;
			int resto = i % area;
			int v = resto / this.lu;
			int u = resto % this.lu;
			int[][] viz = {{u + 1, y, v}, {u - 1, y, v}, {u, y + 1, v}, {u, y - 1, v}, {u, y, v + 1}, {u, y, v - 1}};
			for (int[] q : viz) {
				if (!this.dentro(q[0], q[1], q[2])) {
					continue;
				}
				int j = this.indice(q[0], q[1], q[2]);
				if (!preso[j] && material(this.celulas[j]).solido()) {
					preso[j] = true;
					fila.add(j);
				}
			}
		}
		int tiradas = 0;
		for (int i = 0; i < n; i++) {
			if (!preso[i] && material(this.celulas[i]).solido()) {
				this.celulas[i] = 0;
				tiradas++;
			}
		}
		return tiradas;
	}

	/** Quantas células têm o material. */
	public int contar(Material m) {
		int c = 0;
		for (short s : this.celulas) {
			if (material(s) == m) {
				c++;
			}
		}
		return c;
	}

	/** A obra só com as células que põem algo, por coluna (u, v): imutável e leve. */
	public Pronta compactar() {
		short[][] colunas = new short[this.lu * this.lv][];
		int altura = 0;
		for (int v = 0; v < this.lv; v++) {
			for (int u = 0; u < this.lu; u++) {
				int k = 0;
				for (int y = 0; y < this.la; y++) {
					if (material(this.celulas[this.indice(u, y, v)]).poe()) {
						k++;
					}
				}
				if (k == 0) {
					continue;
				}
				short[] c = new short[2 * k];
				int j = 0;
				for (int y = 0; y < this.la; y++) {
					short s = this.celulas[this.indice(u, y, v)];
					if (material(s).poe()) {
						c[j++] = (short) y;
						c[j++] = s;
						altura = Math.max(altura, y + 1);
					}
				}
				colunas[v * this.lu + u] = c;
			}
		}
		return new Pronta(this.lu, altura, this.lv, colunas, List.copyOf(this.fios));
	}

	// ============================================================================================ os fios da obra (a base 7)
	/**
	 * UM FIO DA OBRA (a base 7 da decoração parte 3, a frente 2B, 30/10/2026): o fio (a FichaDosFios.Fio, com os pontos no quadro LOCAL da obra:
	 * x = u, y, z = v, contínuos; a ponta de lá conferida em (cx, cy, cz) local) e a célula que o guarda (u, y, v: a âncora do estai, o nó dos
	 * fios). O chunk passa os dois para o mundo pela colocada e grava no FiosBlockEntity da célula (ObrasDaBase).
	 */
	public record FioNaObra(int u, int y, int v, com.devilsden.ruinas.estrada.FichaDosFios.Fio fio) {
	}

	private final List<FioNaObra> fios = new ArrayList<>();

	/** Prende o fio (no quadro local) na célula (u, y, v), que tem de guardar fios (o nó, a âncora). */
	public void prenderFio(int u, int y, int v, com.devilsden.ruinas.estrada.FichaDosFios.Fio fio) {
		this.fios.add(new FioNaObra(u, y, v, fio));
	}

	/** Os fios presos até aqui. */
	public List<FioNaObra> fios() {
		return List.copyOf(this.fios);
	}

	/** A obra compactada: as colunas (os pares y, código), de u e v; desde a base 7, os fios presos nela (vazio na obra de antes). */
	public record Pronta(int lu, int la, int lv, short[][] colunas, List<FioNaObra> fios) {
		/** A obra sem fio (a de antes). */
		public Pronta(int lu, int la, int lv, short[][] colunas) {
			this(lu, la, lv, colunas, List.of());
		}

		/** Os pares (y, código) da coluna (u, v), ou null. */
		public short[] coluna(int u, int v) {
			return u < 0 || v < 0 || u >= this.lu || v >= this.lv ? null : this.colunas[v * this.lu + u];
		}

		/** O material em (u, y, v) (NADA fora). */
		public Material em(int u, int y, int v) {
			short[] c = this.coluna(u, v);
			if (c == null) {
				return Material.NADA;
			}
			for (int i = 0; i < c.length; i += 2) {
				if (c[i] == y) {
					return material(c[i + 1]);
				}
			}
			return Material.NADA;
		}
	}
}
