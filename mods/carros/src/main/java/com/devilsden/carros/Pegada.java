package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;

/**
 * Os blocos que um veículo ocupa (a colisão). O volume é o das caixas do perfil do tipo (o capô, a cabine, o
 * porta-malas; TipoDeCarro.caixas), posto na pose do carro pela mesma conta do desenho (Postura): o rumo, a
 * inclinação da rua, o assento e a rolagem (de rodas, na diagonal, de lado, capotado). Em cada coluna de
 * bloco, 16 retas verticais (os meios dos quartos) cortam o volume; a coluna entra se 3 ou mais acertam, da
 * base mais baixa ao topo mais alto, uma célula por bloco, com a altura em oitavos (a de cima, só até o topo).
 * De rodas e sem subida, dá as mesmas células da conta antiga (CarrosTest). Conta pura.
 */
public final class Pegada {
	/** Uma célula: o bloco e a altura do carro nele, em oitavos de bloco (1 a 8). */
	public record Celula(int x, int y, int z, int altura) {
	}

	private Pegada() {
	}

	public static List<Celula> celulas(Carro c) {
		return varrer(c, null, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE);
	}

	/**
	 * A varredura das colunas: as células, e, se 'comRaios' não é null, as mesmas células com os raios da coluna ({x, y, z, altura,
	 * raios}: a conta do 'raios', feita uma vez por coluna aqui mesmo). Só as colunas de x0 a x1 e de z0 a z1 (inclusive).
	 */
	private static List<Celula> varrer(Carro c, List<int[]> comRaios, int x0, int x1, int z0, int z1) {
		Postura.Matriz m = Postura.matriz(c);
		double[][] caixas = c.tipo().caixas(c.rodas(), c.amassado(), c.extras());
		double minX = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double minZ = Double.MAX_VALUE;
		double maxZ = -Double.MAX_VALUE;
		for (double[] k : caixas) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				minX = Math.min(minX, w[0]);
				maxX = Math.max(maxX, w[0]);
				minZ = Math.min(minZ, w[2]);
				maxZ = Math.max(maxZ, w[2]);
			}
		}
		double[] d = m.direcaoNoModelo(0, 1, 0);
		List<Celula> celulas = new ArrayList<>();
		for (int bx = Math.max(x0, (int) Math.floor(c.x() + minX)); bx <= Math.min(x1, (int) Math.floor(c.x() + maxX)); bx++) {
			for (int bz = Math.max(z0, (int) Math.floor(c.z() + minZ)); bz <= Math.min(z1, (int) Math.floor(c.z() + maxZ)); bz++) {
				int acertos = 0;
				double base = Double.MAX_VALUE;
				double topo = -Double.MAX_VALUE;
				for (int i = 0; i < 4; i++) {
					for (int j = 0; j < 4; j++) {
						double[] corte = cortar(m.noModelo(bx + (i + 0.5) / 4 - c.x(), 0, bz + (j + 0.5) / 4 - c.z()), d, caixas);
						if (corte != null) {
							acertos++;
							base = Math.min(base, corte[0]);
							topo = Math.max(topo, corte[1]);
						}
					}
				}
				if (acertos < 3) {
					continue;
				}
				double baixo = c.chao() + base;
				double alto = c.chao() + topo;
				for (int y = (int) Math.floor(baixo + 0.5); y < alto - 0.05; y++) {
					int altura = Math.max(1, Math.min(8, (int) Math.ceil(Math.min(1, alto - y) * 8 - 1e-9)));
					celulas.add(new Celula(bx, y, bz, altura));
					if (comRaios != null) {
						comRaios.add(new int[] {bx, y, bz, altura, acertos});
					}
				}
			}
		}
		return celulas;
	}

	/**
	 * As células com os RAIOS da coluna de cada uma (M4A2a: o dono da célula disputada entre duas seções do avião é o de mais raios,
	 * Montagem.donos): {x, y, z, altura, raios}, na mesma ordem e com as mesmas células de 'celulas'.
	 */
	public static List<int[]> celulasComRaios(Carro c) {
		// ⛑ 08/10/2026, a revisão do M4A2a: os raios saem da mesma varredura (antes, o 'raios' refazia a pose e as caixas em cada coluna)
		return celulasComRaios(c, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE);
	}

	/** O mesmo, só nas colunas de x0 a x1 e de z0 a z1 (inclusive: a vizinha no desmontar, Montagem.queSaem). */
	public static List<int[]> celulasComRaios(Carro c, int x0, int x1, int z0, int z1) {
		List<int[]> saida = new ArrayList<>();
		varrer(c, saida, x0, x1, z0, z1);
		return saida;
	}

	/** Quantas das 16 retas de pé da coluna (bx, bz) cortam o volume do veículo (a mesma conta de 'celulas'). */
	public static int raios(Carro c, int bx, int bz) {
		Postura.Matriz m = Postura.matriz(c);
		double[][] caixas = c.tipo().caixas(c.rodas(), c.amassado(), c.extras());
		double[] d = m.direcaoNoModelo(0, 1, 0);
		int acertos = 0;
		for (int i = 0; i < 4; i++) {
			for (int j = 0; j < 4; j++) {
				if (cortar(m.noModelo(bx + (i + 0.5) / 4 - c.x(), 0, bz + (j + 0.5) / 4 - c.z()), d, caixas) != null) {
					acertos++;
				}
			}
		}
		return acertos;
	}

	/**
	 * A coluna do meio (mestreX, mestreZ) tem uma célula? O bloco que desenha o veículo (o do meio, com a ficha) só entra numa
	 * célula dela (Estacionar); sem nenhuma, o veículo vira só pedaços invisíveis: a colisão sem o desenho (⛑ 07/10/2026, a
	 * revisão do ajuste do M4A1: a paleteira e o caminhão da escada tombados, com a coluna do meio no vão da seção, e a paleteira
	 * no cais, com os garfos de 2 px abaixo da primeira célula). Quem põe o veículo confere (NoAeroporto.comMeio).
	 */
	public static boolean temMeio(Carro c) {
		int mx = c.mestreX();
		int mz = c.mestreZ();
		for (Celula cel : celulas(c)) {
			if (cel.x() == mx && cel.z() == mz) {
				return true;
			}
		}
		return false;
	}

	/** O bloco do meio (onde fica a ficha): a célula mais baixa da coluna do meio do carro. */
	public static int mestreY(Carro c) {
		int mx = c.mestreX();
		int mz = c.mestreZ();
		int menor = Integer.MAX_VALUE;
		for (Celula cel : celulas(c)) {
			if (cel.x() == mx && cel.z() == mz) {
				menor = Math.min(menor, cel.y());
			}
		}
		if (menor != Integer.MAX_VALUE) {
			return menor;
		}
		Postura.Matriz m = Postura.matriz(c);
		double[] corte = cortar(m.noModelo(0, 0, 0), m.direcaoNoModelo(0, 1, 0), c.tipo().caixas(c.rodas(), c.amassado(), c.extras()));
		return (int) Math.ceil(c.chao() + (corte != null ? corte[0] : 0) - 1e-9);
	}

	/**
	 * A reta q0 + y·d (y, a altura no mundo acima do chão do carro) contra as caixas do modelo, pelo método das
	 * placas: {a entrada mais baixa, a saída mais alta}, ou null se não acerta nenhuma.
	 */
	static double[] cortar(double[] q0, double[] d, double[][] caixas) {
		double entrada = Double.MAX_VALUE;
		double saida = -Double.MAX_VALUE;
		boolean algum = false;
		for (double[] k : caixas) {
			double tMin = -1e9;
			double tMax = 1e9;
			boolean ok = true;
			for (int i = 0; i < 3 && ok; i++) {
				double lo = k[i];
				double hi = k[i + 3];
				if (Math.abs(d[i]) < 1e-12) {
					ok = q0[i] >= lo && q0[i] <= hi;
				} else {
					double t1 = (lo - q0[i]) / d[i];
					double t2 = (hi - q0[i]) / d[i];
					tMin = Math.max(tMin, Math.min(t1, t2));
					tMax = Math.min(tMax, Math.max(t1, t2));
					ok = tMin <= tMax;
				}
			}
			if (ok) {
				algum = true;
				entrada = Math.min(entrada, tMin);
				saida = Math.max(saida, tMax);
			}
		}
		return algum ? new double[] {entrada, saida} : null;
	}
}
