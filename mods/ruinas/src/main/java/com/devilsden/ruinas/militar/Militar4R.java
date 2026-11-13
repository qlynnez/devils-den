package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS PEÇAS DA 4R NAS BASES MILITARES (a decoração parte 3, a onda 4, a frente 4R, 10/11/2026; ⚑ tudo proposta do agente): depois de tudo
 * (o acampamento depois da Campanha da 2B, a base depois da frente 2B), com o sorteio próprio (o SAL e os canais 2650 a 2669; a semente da
 * obra pela posição, Obra.dado: o sorteio de antes não anda); nada na regra de antes (RegraDa4R).
 * <ul>
 * <li>a PISTA DE OBSTÁCULOS (MI 35 ◆): 60% dos batalhões e 40% das bases aéreas, num retângulo livre de 28 × 9 (ou menor) dentro da cerca:
 * a raia de 4 no meio, de 3 a 5 dos 6 obstáculos em ordem sorteada (o muro de tábuas de 2, o pórtico com as correntes, as barras, a trave
 * de equilíbrio, o arame baixo de rastejar, a escada horizontal), o pórtico caído e a tábua podre; sem boneco nem alvo;</li>
 * <li>a MACA DE LONA (MI 10): de 2 a 6 na barraca grande hospital de pé (no corredor: no chão, nos cavaletes, dobrada, só a armação; uma de
 * pé encostada no fundo);</li>
 * <li>o EXTINTOR SOBRE RODAS (MI 21): na beira de 70% dos helipontos (no cascalho, num canto) e junto de 40% dos tanques deitados;</li>
 * <li>a CADEIRA DE CAMPANHA (MI 28): 1 ou 2 na frente da mesa dobrável de 60% dos acampamentos, 1 atrás dos sacos de 30% dos ninhos e 1 ou
 * 2 na mesa da barraca de comando (aberta, tombada, dobrada deitada, sem a lona; a verde-oliva ou a areia).</li>
 * </ul>
 */
public final class Militar4R {
	/** O sal das peças da 4R nas bases (os canais 2650 a 2669). */
	public static final long SAL = 0x0B3A_4E00_0004_2650L;
	static final int C_ACAMPAMENTO = 2650, C_BASE = 2652, C_PISTA = 2654;
	/** As chances (⚑ as fichas): a pista no batalhão e na base aérea, a cadeira na mesa e no ninho, o extintor no heliponto e nos tanques. */
	public static final double PISTA_NO_BATALHAO = 0.60, PISTA_NA_BASE_AEREA = 0.40, CADEIRA_NA_MESA = 0.60, CADEIRA_NO_NINHO = 0.30,
			EXTINTOR_NO_HELIPONTO = 0.70, EXTINTOR_NOS_TANQUES = 0.40;

	private Militar4R() {
	}

	/** O sorteio próprio de uma obra num lugar (u, v) e num canal (o molde da Campanha, com o sal da 4R). */
	static SplittableRandom sorteio(Obra o, int u, int v, int canal) {
		long a = (long) (o.dado(u, 0, v, canal) * (1L << 52));
		long b = (long) (o.dado(u, 1, v, canal + 1) * (1L << 52));
		return new SplittableRandom(Povoados.mistura(a ^ (b << 12) ^ SAL));
	}

	static int cadeira(SplittableRandom r, int cor) {
		double u = r.nextDouble();
		int forma = u < 0.60 ? BlocosDa4R.CADEIRA_ABERTA : u < 0.75 ? BlocosDa4R.CADEIRA_TOMBADA : u < 0.90 ? BlocosDa4R.CADEIRA_DOBRADA_DEITADA
				: BlocosDa4R.CADEIRA_SEM_LONA;
		return forma | (cor & 1) << 3;
	}

	/** O rumo (o dir da obra: 0 −v, 1 +u, 2 +v, 3 −u) de (u, v) para (tu, tv). */
	static int rumo(int u, int v, int tu, int tv) {
		int du = tu - u;
		int dv = tv - v;
		return Math.abs(du) >= Math.abs(dv) ? du > 0 ? 1 : 3 : dv > 0 ? 2 : 0;
	}

	static boolean livre(Obra o, int u, int v) {
		return o.em(u, 1, v) == Material.NADA && o.em(u, 2, v) == Material.NADA && o.em(u, 0, v) != Material.NADA;
	}

	/** Livre em cima, no chão da obra ou no chão do núcleo (o NADA da camada do chão é o terreno aplainado da base). */
	static boolean livreNoNucleo(Obra o, int u, int v) {
		return u >= 0 && v >= 0 && u < o.lu && v < o.lv && o.em(u, 1, v) == Material.NADA && o.em(u, 2, v) == Material.NADA && !o.em(u, 0, v).solido()
				|| livre(o, u, v);
	}

	// ============================================================================================ o acampamento
	/**
	 * A CADEIRA no acampamento (depois da Campanha): 1 ou 2 na frente da mesa (60%), viradas para ela; 1 atrás dos sacos de 30% dos ninhos.
	 * A cor da lona é a do acampamento (o 'cor' dele).
	 */
	static void noAcampamento(Obra o, int u0, int v0, int lu, int lv, List<Acampamento.Quadro> ninhos, int um, int vm, int cor) {
		if (!RegraDa4R.ativa()) {
			return;
		}
		SplittableRandom r = sorteio(o, u0, v0, C_ACAMPAMENTO);
		if (r.nextDouble() < CADEIRA_NA_MESA) {
			int quantas = 1 + (r.nextDouble() < 0.5 ? 1 : 0);
			int feitas = 0;
			int[][] lugares = {{um, vm + 1}, {um, vm - 1}, {um - 1, vm + 1}, {um + 1, vm + 1}, {um - 1, vm - 1}};
			for (int[] l : lugares) {
				if (feitas >= quantas) {
					break;
				}
				if (l[0] < u0 || l[0] >= u0 + lu || l[1] < v0 || l[1] >= v0 + lv || !livre(o, l[0], l[1]) || noNinho(ninhos, l[0], l[1])) {
					continue;
				}
				o.por(l[0], 1, l[1], Material.CADEIRA_DE_CAMPANHA, rumo(l[0], l[1], um, vm), cadeira(r, cor));
				feitas++;
			}
		}
		for (Acampamento.Quadro q : ninhos) {
			if (r.nextDouble() >= CADEIRA_NO_NINHO) {
				continue;
			}
			// atrás dos sacos (a fileira b = 1 ou 2 de dentro do ninho), virada para a frente (b = 0)
			for (int k = 0; k < 4; k++) {
				int a = 1 + r.nextInt(2);
				int b = 1 + r.nextInt(2);
				if (q.vazio(o, a, 1, b) && q.vazio(o, a, 2, b)) {
					q.por(o, a, 1, b, Material.CADEIRA_DE_CAMPANHA, 0, cadeira(r, cor));
					break;
				}
			}
		}
	}

	static boolean noNinho(List<Acampamento.Quadro> ninhos, int u, int v) {
		for (Acampamento.Quadro q : ninhos) {
			for (int a = 0; a < 4; a++) {
				for (int b = 0; b < 3; b++) {
					if (q.u(a, b) == u && q.v(a, b) == v) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// ============================================================================================ a pista de obstáculos
	/** Os obstáculos da pista. */
	enum Obstaculo { MURO, PORTICO, BARRAS, TRAVE, ARAME, ESCADA }

	/**
	 * A PISTA DE OBSTÁCULOS no retângulo (u0, v0) de w (ao longo de u) × d: o chão de terra batida (o cascalho), a raia de 4 no meio de d, e de
	 * 3 a 5 obstáculos em ordem sorteada ao longo de u, com os vãos de 2 a 3 entre eles; o pórtico caído (no lugar do de pé, 25%) e a tábua podre
	 * caída junto do muro (40%). Devolve os nomes postos (os testes).
	 */
	static List<String> pistaDeObstaculos(Obra o, int u0, int v0, int w, int d, SplittableRandom r) {
		List<String> postos = new ArrayList<>();
		for (int u = u0; u < u0 + w; u++) {
			for (int v = v0; v < v0 + d; v++) {
				o.por(u, 0, v, Material.CASCALHO);
			}
		}
		int l0 = v0 + (d - 4) / 2;
		int l1 = l0 + 3;
		List<Obstaculo> todos = new ArrayList<>(List.of(Obstaculo.values()));
		for (int i = todos.size() - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			Obstaculo t = todos.get(i);
			todos.set(i, todos.get(j));
			todos.set(j, t);
		}
		int quantos = 3 + r.nextInt(3);
		int u = u0 + 2;
		for (int k = 0; k < todos.size() && postos.size() < quantos; k++) {
			Obstaculo ob = todos.get(k);
			int comprimento = switch (ob) {
				case MURO, PORTICO, BARRAS -> 1;
				case TRAVE -> 4;
				case ARAME -> 4;
				case ESCADA -> 4;
			};
			if (u + comprimento > u0 + w - 2) {
				break;
			}
			switch (ob) {
				case MURO -> {
					for (int v = l0; v <= l1; v++) {
						o.por(u, 1, v, Material.OBSTACULO, 1, BlocosDa4R.MURO_DE_TABUAS);
						o.por(u, 2, v, Material.OBSTACULO, 1, BlocosDa4R.MURO_DE_TABUAS_ALTO);
					}
					if (r.nextDouble() < 0.4) {
						o.por(u + 1, 1, l1 + 1, Material.OBSTACULO, r.nextInt(4), BlocosDa4R.TABUA_CAIDA);
						postos.add("tábua caída");
					}
					postos.add("muro");
				}
				case PORTICO -> {
					if (r.nextDouble() < 0.25) {
						// o caído: a viga deitada atravessada na raia, as correntes amontoadas
						for (int v = l0; v <= l1; v++) {
							o.por(u, 1, v, Material.OBSTACULO, 1, BlocosDa4R.PORTICO_CAIDO);
						}
						postos.add("pórtico caído");
					} else {
						for (int y = 1; y <= 3; y++) {
							o.por(u, y, l0 - 1, Material.VIGA, 1, 0);
							o.por(u, y, l1 + 1, Material.VIGA, 1, 0);
						}
						for (int v = l0; v <= l1; v++) {
							o.por(u, 3, v, Material.VIGA, 2, 0);
						}
						// as correntes penduradas da viga (duas, de 1 de comprido)
						o.por(u, 2, l0 + 1, Material.CORRENTE, 1, 0);
						o.por(u, 2, l1 - 1, Material.CORRENTE, 1, 0);
						postos.add("pórtico");
					}
				}
				case BARRAS -> {
					for (int v = l0; v <= l1; v++) {
						o.por(u, 1, v, Material.OBSTACULO, 1, BlocosDa4R.BARRA);
					}
					postos.add("barras");
				}
				case TRAVE -> {
					for (int i = 0; i < comprimento; i++) {
						o.por(u + i, 1, l0 + 1, Material.OBSTACULO, 0, BlocosDa4R.TRAVE);
					}
					postos.add("trave");
				}
				case ARAME -> {
					for (int i = 0; i < comprimento; i++) {
						for (int v = l0 + 1; v <= l0 + 2; v++) {
							o.por(u + i, 1, v, Material.OBSTACULO, 0, BlocosDa4R.ARAME_BAIXO);
						}
					}
					postos.add("arame");
				}
				case ESCADA -> {
					for (int i = 0; i < comprimento; i++) {
						o.por(u + i, 1, l0 + 2, Material.OBSTACULO, 0, BlocosDa4R.ESCADA_HORIZONTAL);
					}
					postos.add("escada");
				}
			}
			u += comprimento + 2 + r.nextInt(2);
		}
		return postos;
	}

	// ============================================================================================ a barraca grande e os extintores
	/**
	 * As MACAS na barraca grande HOSPITAL de pé (a parte dela: a barraca em u0 + 1, v0 + 2, de fundo = a parte − 3): de 2 a 6 no corredor (a
	 * coluna 3: no chão, nos cavaletes, dobrada, só a armação), ao longo do fundo; uma de pé encostada no fundo (40%). Diz quantas.
	 */
	static int macasNaBarraca(Obra o, int u0, int v0, int fundo, SplittableRandom r) {
		int ultimo = fundo - 1;
		int bc = Math.max(1, ultimo / 2);
		int lona = Obra.extra(o.codigoEm(u0 + 1, 3, v0 + bc));
		boolean hospital = o.em(u0 + 1, 3, v0 + bc) == Material.LONA && (lona >> 1 & 7) == 3;
		boolean dePe = o.em(u0 + 2, 3, v0 + 3) == Material.VARA;
		if (!hospital || !dePe) {
			return 0;
		}
		int quantas = 2 + r.nextInt(5);
		int feitas = 0;
		for (int b = 1; b <= ultimo - 3 && feitas < quantas; b++) {
			if (o.em(u0 + 3, 1, v0 + b) != Material.NADA) {
				continue;
			}
			double u = r.nextDouble();
			int forma = u < 0.40 ? BlocosDa4R.MACA_NO_CHAO : u < 0.80 ? BlocosDa4R.MACA_NOS_CAVALETES : u < 0.90 ? BlocosDa4R.MACA_DOBRADA
					: BlocosDa4R.MACA_SO_ARMACAO;
			o.por(u0 + 3, 1, v0 + b, Material.MACA, forma == BlocosDa4R.MACA_DOBRADA ? 0 : 1, forma);
			feitas++;
		}
		if (r.nextDouble() < 0.4 && o.em(u0 + 2, 1, v0 + ultimo - 1) == Material.NADA) {
			o.por(u0 + 2, 1, v0 + ultimo - 1, Material.MACA, 0, BlocosDa4R.MACA_DE_PE);
			feitas++;
		}
		return feitas;
	}

	/** O EXTINTOR sobre rodas num canto livre do retângulo (u0, v0)-(u1, v1) (na beira dele), virado para dentro; diz se coube. */
	static boolean extintor(Obra o, int u0, int v0, int u1, int v1, SplittableRandom r) {
		return extintor(o, u0, v0, u1, v1, r, false);
	}

	/** O mesmo; 'noNucleo': o chão pode ser o do núcleo (o NADA da camada do chão). */
	static boolean extintor(Obra o, int u0, int v0, int u1, int v1, SplittableRandom r, boolean noNucleo) {
		int[][] cantos = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
		int c0 = r.nextInt(4);
		double x = r.nextDouble();
		int forma = x < 0.55 ? BlocosDa4R.EXTINTOR_DE_PE : x < 0.80 ? BlocosDa4R.EXTINTOR_MANGUEIRA_CAIDA : x < 0.92 ? BlocosDa4R.EXTINTOR_TOMBADO
				: BlocosDa4R.EXTINTOR_SEM_RODA;
		boolean desbotado = r.nextDouble() < 0.4;
		for (int k = 0; k < 4; k++) {
			int[] c = cantos[(c0 + k) & 3];
			if (noNucleo ? livreNoNucleo(o, c[0], c[1]) : livre(o, c[0], c[1])) {
				o.por(c[0], 1, c[1], Material.EXTINTOR, rumo(c[0], c[1], (u0 + u1) / 2, (v0 + v1) / 2), forma | (desbotado ? 4 : 0));
				return true;
			}
		}
		return false;
	}
}
