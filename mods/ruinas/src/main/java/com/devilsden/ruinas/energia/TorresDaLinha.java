package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;

/**
 * A TORRE DA LINHA DE ALTA TENSÃO (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 D): a torre de transmissão
 * da indústria (Desenhos.corpoDaTorre e bracosDaTorre: um desenho por objeto real), numa Obra pequena, com os braços DE TRAVÉS da linha:
 * o giro 0 ao longo de x, o 1 ao longo de z (a Colocada virada para o leste), o 2 e o 3 nas diagonais (a VIGA_DIAGONAL de canto a canto). A
 * PONTA_DA_TORRE no alto do mastro guarda os cabos (FiosBlockEntity). Os estados: a inteira, a sem um braço, a PARTIDA (o corpo até 45 a 60%
 * da altura e o alto caído ao lado, o monte de vigas no chão) e a que SÓ TEM AS PERNAS (o furto do metal: até 5 a 7).
 */
public final class TorresDaLinha {
	private TorresDaLinha() {
	}

	/** O giro dos braços para a normal (nx, nz) da linha: 0 (ao longo de x), 1 (z), 2 (a diagonal +x +z), 3 (a diagonal +x −z). */
	public static int giro(double nx, double nz) {
		double ax = Math.abs(nx);
		double az = Math.abs(nz);
		double tan = Math.min(ax, az) / Math.max(1e-9, Math.max(ax, az));
		if (tan > Math.tan(Math.toRadians(22.5))) {
			return nx * nz > 0 ? 2 : 3;
		}
		return ax >= az ? 0 : 1;
	}

	/** O tamanho local {lu, lv} da obra (a reta: os braços de ±7 e as pernas de ±3; a diagonal: 11 × 11). */
	static int[] tamanho(int giro) {
		return giro >= 2 ? new int[] {11, 11} : new int[] {15, 7};
	}

	private static Frente frente(int giro) {
		return giro == 1 || giro == 3 ? Frente.LESTE : Frente.NORTE;
	}

	/** O canto da Colocada {x0, z0} para o meio da torre em (x, z). */
	private static int[] canto(int x, int z, int giro) {
		int[] t = tamanho(giro);
		int cu = t[0] / 2;
		int cv = t[1] / 2;
		return frente(giro) == Frente.LESTE ? new int[] {x - (t[1] - 1 - cv), z - cu} : new int[] {x - cu, z - cv};
	}

	/** O retângulo do mundo {x0, z0, x1, z1} da torre de meio (x, z). */
	public static int[] retangulo(int x, int z, int giro) {
		int[] t = tamanho(giro);
		int[] c = canto(x, z, giro);
		boolean troca = frente(giro) == Frente.LESTE;
		return new int[] {c[0], c[1], c[0] + (troca ? t[1] : t[0]) - 1, c[1] + (troca ? t[0] : t[1]) - 1};
	}

	/** O desenho da torre (a obra local) pelo estado. */
	public static Obra.Pronta desenho(LinhasDeTransmissao.Torre torre) {
		int[] t = tamanho(torre.giro());
		int h = torre.altura();
		Obra o = new Obra(t[0], h + 6, t[1], torre.x() * 31L + torre.z());
		int cu = t[0] / 2;
		int cv = t[1] / 2;
		boolean diagonal = torre.giro() >= 2;
		switch (torre.estado()) {
			case INTEIRA, SEM_BRACO -> {
				// a tampa liga o mastro e a ponta às pernas (sem ela, o suporte tirava os dois: nenhum cabo; a revisão da 1E, 17/10/2026)
				Desenhos.corpoDaTorre(o, cu, cv, h, h);
				Desenhos.tampaDaTorre(o, cu, cv, h);
				o.por(cu, h + 4, cv, Material.PONTA_DA_TORRE);
			}
			case PARTIDA -> {
				int ate = (int) (h * (0.45 + 0.15 * ((torre.indice() * 7) % 10) / 10.0));
				Desenhos.corpoDaTorre(o, cu, cv, h, ate);
				// o alto caído ao lado: o monte de vigas no chão, do lado de +u (dentro da obra)
				for (int u = cu + 4; u < t[0] - 1; u++) {
					for (int v = Math.max(0, cv - 1); v <= Math.min(t[1] - 1, cv + 1); v++) {
						if ((u + v) % 3 != 0) {
							o.por(u, 1, v, Material.VIGA, (u + v) % 2 == 0 ? 0 : 2);
						}
					}
				}
			}
			case SO_AS_PERNAS -> Desenhos.corpoDaTorre(o, cu, cv, h, 5 + torre.indice() % 3);
		}
		o.suporte();
		if (torre.dePe()) {
			// os braços com as correntes DEPOIS do suporte (a revisão da 1E, 17/10/2026): as vigas da diagonal só se tocam pelos cantos (o
			// modelo de 45 graus), e o suporte, pelas 6 vizinhas, as tirava todas; os braços retos saem iguais
			Desenhos.bracosDaTorre(o, cu, cv, h, torre.estado() == LinhasDeTransmissao.EstadoDaTorre.SEM_BRACO, diagonal);
		}
		return o.compactar();
	}

	/** A torre posta no mundo (a Colocada: o canto, o chão e a frente). */
	public static Colocada colocada(LinhasDeTransmissao.Torre torre) {
		int[] c = canto(torre.x(), torre.z(), torre.giro());
		return new Colocada(desenho(torre), c[0], c[1], torre.y0(), frente(torre.giro()));
	}

	/** O bloco da ponta do mastro {x, y, z} (o que guarda os cabos). */
	public static int[] ponta(LinhasDeTransmissao.Torre torre) {
		return new int[] {torre.x(), torre.y0() + torre.altura() + 4, torre.z()};
	}

	/**
	 * Onde os cabos prendem (no mundo, {x, y, z}), na ordem: o para-raios (o alto do mastro) e os 4 condutores (o pé das correntes dos
	 * braços: o de cima −, o de cima +, o de baixo −, o de baixo +); null no braço que falta (a sem um braço) e tudo null na torre caída.
	 */
	public static List<double[]> pontas(LinhasDeTransmissao.Torre torre) {
		List<double[]> pontas = new ArrayList<>();
		int[] t = tamanho(torre.giro());
		int[] c = canto(torre.x(), torre.z(), torre.giro());
		Colocada col = new Colocada(new Obra.Pronta(t[0], torre.altura() + 6, t[1], new short[t[0] * t[1]][]), c[0], c[1], torre.y0(), frente(torre.giro()));
		int h = torre.altura();
		int cu = t[0] / 2;
		int cv = t[1] / 2;
		if (!torre.dePe()) {
			for (int i = 0; i < 5; i++) {
				pontas.add(null);
			}
			return pontas;
		}
		double[] m = col.mundo(cu + 0.5, cv + 0.5);
		pontas.add(new double[] {m[0], torre.y0() + h + 4 + 0.9, m[1]});
		boolean diagonal = torre.giro() >= 2;
		boolean semBraco = torre.estado() == LinhasDeTransmissao.EstadoDaTorre.SEM_BRACO;
		for (int by : new int[] {h - 1, h - 6}) {
			int alcance = diagonal ? (by == h - 1 ? Desenhos.ALCANCE_NA_DIAGONAL[0] : Desenhos.ALCANCE_NA_DIAGONAL[1])
					: by == h - 1 ? Desenhos.ALCANCE_DOS_BRACOS[0] : Desenhos.ALCANCE_DOS_BRACOS[1];
			for (int k : new int[] {-alcance, alcance}) {
				if (semBraco && by == h - 6 && k > 0) {
					pontas.add(null);
					continue;
				}
				double[] w = col.mundo(cu + k + 0.5, (diagonal ? cv + k : cv) + 0.5);
				pontas.add(new double[] {w[0], torre.y0() + by - 2 + 0.25, w[1]});
			}
		}
		return pontas;
	}
}
