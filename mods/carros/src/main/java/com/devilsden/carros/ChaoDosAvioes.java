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
 * ele): nada do avião entra no chão em nenhuma das duas. No LOTE de um prédio, o piso dele (o Construcao põe o piso e limpa o que fica
 * acima dele: o monte da duna sai; ⛑ 08/10/2026, a revisão da e2: o hangar pegava a altura da duna, H + 2, e um avião sentado na cauda
 * ficava com o cone de cauda a 1,05 bloco do piso de verdade). O APOIO (a roda, a barriga, a peça encostada) só vai no FIRME (os dois
 * iguais: PlantaDoAeroporto.firmeParaDestroco) e fora da mobília; a coluna que a conta não sabe (fora da cerca, longe do corredor do
 * acidente) não recebe nada. Também o que fica proibido para o avião e as peças: o lote (menos o hangar onde o avião está), a rua (a
 * faixa e a calçada) e, fora da fase das posições, o pátio (o dos veículos do pátio: NoAeroporto). E as CAIXAS da mobília alta (os
 * mastros de luz, as birutas, as luzes de aproximação, as de borda, os tambores), com a altura de cada uma (objetosEm), e a da CERCA (o
 * poste e o alambrado: ⛑ 08/10/2026, a revisão da e2, os destroços de fora da pista atravessavam a cerca). Guarda o que mediu. Conta
 * pura.
 */
class ChaoDosAvioes implements PoseNosApoios.Chao {
	private static final int[] NADA = new int[0];
	final PlantaDoAeroporto p;
	private final int h;
	private final int[] cerca;
	private final Map<Long, int[]> colunas = new HashMap<>();
	private final Map<Long, Byte> firmes = new HashMap<>();
	private final Map<Long, Byte> proibidas = new HashMap<>();
	private final Map<Long, Byte> dunas = new HashMap<>();
	private final Map<Long, Integer> altasDaCerca = new HashMap<>();
	private final List<double[]> caixasDasRuas = new ArrayList<>();

	ChaoDosAvioes(PlantaDoAeroporto p) {
		this.p = p;
		this.h = p.altura();
		this.cerca = p.sitio().cerca();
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

	/**
	 * O chão de FORA do aeroporto, sem a planta dele (09/10/2026: as quedas do M4A2f, ChaoDasQuedas, e a pista de terra do M4A2g,
	 * ChaoDaPistaDeTerra): quem herda responde pela coluna, pelo lote, pelo firme, pelo proibido, pela duna e pela mobília (os
	 * métodos que leem a planta). 'h': a altura de quem a conta não sabe (a de altura).
	 */
	ChaoDosAvioes(int h) {
		this.p = null;
		this.h = h;
		this.cerca = new int[] {0, 0, -1, -1};
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * O chão no CONTEXTO da cena (M4A2h-d, 10/10/2026; a crítica do plano do M4A2h, 8: "o chão do avião é de duas dimensões", uma altura por
	 * coluna e um hangar por Contexto): com os andares dos prédios do Contexto, o chão que abre o lote de cada um no nível dele (o da queda
	 * na metrópole: ChaoDaMetropole). Aqui (o aeroporto, o ermo, a pista de terra) o contexto não muda o chão: o mesmo objeto.
	 */
	ChaoDosAvioes em(Avioes.Contexto ctx) {
		return this;
	}

	/**
	 * {o topo mais baixo, o mais alto} da coluna nas duas hipóteses de bioma (o y do bloco de cima), ou null se a conta não sabe; no lote
	 * de um prédio, o piso dele nas duas.
	 */
	int[] coluna(int x, int z) {
		int[] c = this.colunas.computeIfAbsent(chave(x, z), k -> {
			Predio q = this.lote(x, z);
			if (q != null) {
				return new int[] {q.piso(), q.piso()};
			}
			int[] d = this.p.chaoDoDestroco(x, z);
			return d == null ? NADA : d;
		});
		return c.length == 0 ? null : c;
	}

	/** O prédio de cujo lote a coluna é, ou null. */
	Predio lote(int x, int z) {
		for (Predio q : this.p.predios()) {
			if (q.contem(x, z)) {
				return q;
			}
		}
		return null;
	}

	/** A duna cobre a coluna em alguma das duas hipóteses de bioma (PlantaDoAeroporto.cobertaPelaDuna)? O fogo não queima ali. */
	boolean naDuna(int x, int z) {
		return this.dunas.computeIfAbsent(chave(x, z), k -> (byte) (this.p.cobertaPelaDuna(x, z) ? 1 : 0)) == 1;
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
		return this.lote(x, z) != null;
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
	 * O alto da CERCA na coluna (o maior do poste e do alambrado, em blocos acima de H: o ChaoDoAeroporto.mobiliar põe os dois de H + 1 até
	 * ele), ou 0 sem cerca ali (o rombo, a porta, o trecho sem nada).
	 */
	int altoDaCerca(int x, int z) {
		return this.altasDaCerca.computeIfAbsent(chave(x, z), k -> {
			PlantaDoAeroporto.Cerca c = this.p.cerca(x, z);
			return c == null ? 0 : Math.max(c.poste(), c.painel());
		});
	}

	/**
	 * As CAIXAS da mobília no retângulo (com a altura: a crítica do M4A2, 6.4: "nada em lote, rua ou mobília alta"): a coluna de cada
	 * objeto do chão do aeroporto até o alto dele (o mastro inteiro, a altura; o toco, 3; o caído, 1 e as colunas deitadas; a biruta de
	 * pé, o mastro e a coluna do pano; a luz de borda, o tambor e os pneus, 1), a coroa do mastro inteiro, 1 para cada lado, no alto, e
	 * cada coluna da CERCA (as da borda do retângulo dela) até o alto dela (altoDaCerca).
	 */
	List<CaixaAlta> mobilia(int x0, int z0, int x1, int z1) {
		List<CaixaAlta> saida = new ArrayList<>();
		double base = this.h + 1;
		// a cerca: só as colunas da borda do retângulo dela que caem no retângulo pedido
		int[] ce = this.cerca;
		for (int x = Math.max(x0, ce[0]); x <= Math.min(x1, ce[2]); x++) {
			for (int z : new int[] {ce[1], ce[3]}) {
				if (z >= z0 && z <= z1 && this.altoDaCerca(x, z) > 0) {
					saida.add(coluna(x, z, base, base + this.altoDaCerca(x, z)));
				}
			}
		}
		for (int z = Math.max(z0, ce[1] + 1); z <= Math.min(z1, ce[3] - 1); z++) {
			for (int x : new int[] {ce[0], ce[2]}) {
				if (x >= x0 && x <= x1 && this.altoDaCerca(x, z) > 0) {
					saida.add(coluna(x, z, base, base + this.altoDaCerca(x, z)));
				}
			}
		}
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
