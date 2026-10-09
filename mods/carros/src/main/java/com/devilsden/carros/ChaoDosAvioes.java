package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Coisa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O CHÃO DOS AVIÕES (M4A2e2, 08/10/2026; a crítica do M4A2, 2 e 6): o chão do aeroporto pela conta da planta (o Trens.Chao, o chão da
 * ferrovia, devolvia o chão cru do gerador longe do trilho, a 5,5 blocos de H em média). A altura de cada coluna é a de cima das duas
 * hipóteses de bioma (PlantaDoAeroporto.chaoDoDestroco: a planta não sabe o bioma, e o monte da duna e o buraco do asfalto mudam com
 * ele): nada do avião entra no chão em nenhuma das duas. O APOIO (a roda, a barriga, a peça encostada) só vai no FIRME (os dois iguais:
 * PlantaDoAeroporto.firmeParaDestroco) e fora da mobília; a coluna que a conta não sabe (fora da cerca, longe do corredor do acidente)
 * não recebe nada. Também o que fica proibido para o avião e as peças: o lote (menos o hangar onde o avião está), a rua (a faixa e a
 * calçada) e, fora da fase das posições, o pátio (o dos veículos do pátio: NoAeroporto). E as CAIXAS da mobília alta (os mastros de luz,
 * as birutas, as luzes de aproximação, as de borda, os tambores), com a altura de cada uma (objetosEm). Guarda o que mediu. Conta pura.
 */
final class ChaoDosAvioes implements PoseNosApoios.Chao {
	private static final int[] NADA = new int[0];
	final PlantaDoAeroporto p;
	private final int h;
	private final Map<Long, int[]> colunas = new HashMap<>();
	private final Map<Long, Byte> firmes = new HashMap<>();
	private final Map<Long, Byte> proibidas = new HashMap<>();
	private final List<double[]> caixasDasRuas = new ArrayList<>();

	ChaoDosAvioes(PlantaDoAeroporto p) {
		this.p = p;
		this.h = p.altura();
		for (Trecho t : p.ruas()) {
			double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = 0; i < t.xs().length; i++) {
				c[0] = Math.min(c[0], t.xs()[i]);
				c[1] = Math.min(c[1], t.zs()[i]);
				c[2] = Math.max(c[2], t.xs()[i]);
				c[3] = Math.max(c[3], t.zs()[i]);
			}
			this.caixasDasRuas.add(c);
		}
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** {o topo mais baixo, o mais alto} da coluna nas duas hipóteses de bioma (o y do bloco de cima), ou null se a conta não sabe. */
	int[] coluna(int x, int z) {
		int[] c = this.colunas.computeIfAbsent(chave(x, z), k -> {
			int[] d = this.p.chaoDoDestroco(x, z);
			return d == null ? NADA : d;
		});
		return c.length == 0 ? null : c;
	}

	/** A conta sabe o chão da coluna? */
	boolean conhecido(int x, int z) {
		return this.coluna(x, z) != null;
	}

	/** A altura do chão (blocos: o topo do bloco de cima) no ponto: a de cima das duas hipóteses; H + 1 onde a conta não sabe. */
	@Override
	public double altura(double x, double z) {
		int[] c = this.coluna((int) Math.floor(x), (int) Math.floor(z));
		return c == null ? this.h + 1 : c[1] + 1;
	}

	/** O mesmo, numa coluna. */
	double altura(int x, int z) {
		int[] c = this.coluna(x, z);
		return c == null ? this.h + 1 : c[1] + 1;
	}

	/** A coluna é chão firme para um apoio: o mesmo topo nas duas hipóteses, fora da linha da cerca e sem mobília (objetoNa)? */
	boolean firme(int x, int z) {
		return this.firmes.computeIfAbsent(chave(x, z), k -> (byte) (this.p.firmeParaDestroco(x, z) && !this.p.objetoNa(x, z) ? 1 : 0)) == 1;
	}

	/**
	 * A coluna é proibida para o avião e as peças? A conta não sabe o chão; num lote ('hangar': o lote do hangar onde o avião está fica
	 * de fora da proibição); perto de uma rua (a faixa e a calçada, mais 1); e, fora da fase das posições ('patio' falso), no pátio.
	 */
	boolean proibida(int x, int z, Predio hangar, boolean patio) {
		if (hangar != null && hangar.contem(x, z)) {
			return !this.conhecido(x, z);
		}
		byte b = this.proibidas.computeIfAbsent(chave(x, z), k -> (byte) ((!this.conhecido(x, z) ? 1 : 0) | (this.emLote(x, z) ? 2 : 0)
				| (this.pertoDeRua(x, z) ? 4 : 0) | (this.p.patio(x, z) ? 8 : 0)));
		return (b & 7) != 0 || !patio && (b & 8) != 0;
	}

	/** A coluna fica num lote de prédio? */
	boolean emLote(int x, int z) {
		for (Predio q : this.p.predios()) {
			if (q.contem(x, z)) {
				return true;
			}
		}
		return false;
	}

	/** A coluna fica a menos de 1 da faixa de uma rua de dentro (a calçada vai a 4,5 do eixo)? */
	private boolean pertoDeRua(int x, int z) {
		double px = x + 0.5;
		double pz = z + 0.5;
		double r = 5.5;
		for (int i = 0; i < this.caixasDasRuas.size(); i++) {
			double[] c = this.caixasDasRuas.get(i);
			if (px < c[0] - r || px > c[2] + r || pz < c[1] - r || pz > c[3] + r) {
				continue;
			}
			Povoados.Posicao q = Povoados.posicao(this.p.ruas().get(i), px, pz);
			if (q != null && Math.abs(q.lado()) < r) {
				return true;
			}
		}
		return false;
	}

	/**
	 * As CAIXAS da mobília no retângulo (com a altura: a crítica do M4A2, 6.4: "nada em lote, rua ou mobília alta"): a coluna de cada
	 * objeto do chão do aeroporto até o alto dele (o mastro inteiro, a altura; o toco, 3; o caído, 1 e as colunas deitadas; a biruta de
	 * pé, o mastro e a coluna do pano; a luz de borda, o tambor e os pneus, 1), e a coroa do mastro inteiro, 1 para cada lado, no alto.
	 */
	List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
		List<CaixaAlta> saida = new ArrayList<>();
		double base = this.h + 1;
		for (Objeto o : this.p.objetosEm(x0, z0, x1, z1)) {
			int alto;
			if (o.coisa() == Coisa.MASTRO) {
				alto = o.estado() == 0 ? o.altura() : o.estado() == 1 ? 3 : 1;
			} else if (o.coisa() == Coisa.APROXIMACAO) {
				alto = o.estado() == 0 ? Math.max(3, o.altura()) : o.estado() == 1 ? 2 : 1;
			} else if (o.coisa() == Coisa.BIRUTA) {
				alto = o.estado() == 3 ? 1 : Math.max(3, o.altura());
			} else {
				alto = 1;
			}
			saida.add(coluna(o.x(), o.z(), base, base + alto));
			int[] d = PlantaDoAeroporto.passo(o.rumo());
			int n = o.coisa() == Coisa.BIRUTA && o.estado() != 3 ? 1 : o.deitado();
			for (int k = 1; k <= n; k++) {
				boolean pano = o.coisa() == Coisa.BIRUTA && o.estado() != 3;
				saida.add(coluna(o.x() + d[0] * k, o.z() + d[1] * k, pano ? base + alto - 2 : base, pano ? base + alto : base + 1));
			}
			if (o.coisa() == Coisa.MASTRO && o.estado() == 0) {
				saida.add(new CaixaAlta(new Trens.Caixa(o.x() + 0.5, o.z() + 0.5, 0, 1, 1.5, 1.5), base + alto - 2, base + alto + 1));
			}
		}
		return saida;
	}

	private static CaixaAlta coluna(int x, int z, double y0, double y1) {
		return new CaixaAlta(new Trens.Caixa(x + 0.5, z + 0.5, 0, 1, 0.5, 0.5), y0, y1);
	}
}
