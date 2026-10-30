package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * O QUARTEL, A DELEGACIA E O PRESÍDIO DA FRENTE 2R (a decoração parte 3, a onda 2, 30/10/2026; ⚑ proposta do agente):
 * <ul>
 * <li>o POSTE DE DESCIDA (EM 28 ◆) em 50% dos quartéis: o cano de latão do chão da garagem ao teto do alojamento, no fundo da garagem, junto da
 * escada, passando pelo FURO na laje (o guarda-corpo de tubo vermelho em volta, a portinhola aberta para dentro), e embaixo o tapete de
 * borracha. Inteiro 50%; arrancado 20% (o cano deitado no chão da garagem e o furo aberto em cima: o jogador pode cair); o furo tapado com as
 * tábuas mortas 12%; só o tapete 10% (o cano e o furo nunca existiram ali); o guarda-corpo torto 8%;</li>
 * <li>a SIRENE DE ALERTA (EM 32) no alto da torre de treino, em 40% dos quartéis: o mastro curto no telhado da torre e a cabeça (as 4
 * cornetas, as 3 ou o cogumelo);</li>
 * <li>as PAREDES DE DENTRO do andar de cima da delegacia de 2 andares (a base 11 ◆): a parede de través que separa o hall da escada dos
 * dois cômodos do outro lado, e a que os separa entre si, com uma porta de cada cômodo para o hall (para os cômodos da 2A: o interrogatório,
 * a sala de provas e o cartório);</li>
 * <li>a BASE 11, os retângulos que as Ruínas publicam para os outros mods (no mundo, a partir do Volume do prédio, girado como no mundo): o
 * PÁTIO DE TRÁS da delegacia (dentro do muro), as BAIAS do quartel (o espaço livre de cada uma, da porta até o primeiro obstáculo) e o PÁTIO
 * DE TRÁS dele, e a ADMINISTRAÇÃO, a SALA DA REVISTA e os PAVILHÕES do presídio.</li>
 * </ul>
 * O sorteio é próprio (a semente do prédio com SAL; fora do sorteio do desenho): o resto do desenho é o de antes, peça a peça. Na regra de
 * antes (RegraDa2R), nada disso.
 */
public final class QuartelEDelegacia {
	/** O sal do quartel e da delegacia da 2R. */
	public static final long SAL = 0x0BB0_DE11_0002_2300L;
	static final double POSTE_DE_DESCIDA = 0.50;
	static final double SIRENE_NA_TORRE = 0.40;
	/** Os estados do poste de descida. */
	public static final int INTEIRO = 0, ARRANCADO = 1, TAPADO = 2, SO_O_TAPETE = 3, TORTO = 4;
	private static final int A = Predio.ALTURA_DO_ANDAR;

	private QuartelEDelegacia() {
	}

	static double dado(long semente, long k) {
		return (Povoados.mistura(semente ^ SAL ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L)) >>> 11) * 0x1.0p-53;
	}

	/** O estado do poste de descida deste quartel (pela semente do prédio), ou −1 (sem). */
	public static int posteDeDescida(long semente) {
		if (!RegraDa2R.ativa() || dado(semente, 1) >= POSTE_DE_DESCIDA) {
			return -1;
		}
		double u = dado(semente, 2);
		return u < 0.50 ? INTEIRO : u < 0.70 ? ARRANCADO : u < 0.82 ? TAPADO : u < 0.92 ? SO_O_TAPETE : TORTO;
	}

	/** A sirene na torre de treino deste quartel: a forma (0 as 4 cornetas, 1 as 3, 2 o cogumelo), ou −1 (sem). */
	public static int sireneNaTorre(long semente) {
		if (!RegraDa2R.ativa() || dado(semente, 3) >= SIRENE_NA_TORRE) {
			return -1;
		}
		double u = dado(semente, 4);
		return u < 0.5 ? 0 : u < 0.75 ? 1 : 2;
	}

	/** Quantos blocos a mais o desenho do quartel pede em cima (o mastro e a cabeça da sirene na torre). */
	static int alturaAMais(long semente) {
		return sireneNaTorre(semente) >= 0 ? 2 : 0;
	}

	/**
	 * O que a 2R põe no desenho do quartel (no fim, sem sortear com o r do desenho): o poste de descida no fundo da garagem, na coluna bx0 + 3,
	 * junto da escada (na fileira bz1 − 1, a última de dentro), e a sirene no telhado da torre (o mastro e a cabeça). O desenho olha para o
	 * norte: a garagem de bx0 a bx1, de bz0 a bz1, o alojamento em cima (a laje em A, o teto em 2A), a torre no canto do fundo até th.
	 */
	static void noQuartel(Volume v, long semente, int bx0, int bz0, int bx1, int bz1, int th) {
		int e = posteDeDescida(semente);
		if (e >= 0) {
			int x = bx0 + 3;
			int z = bz1 - 1;
			int rumo = Estabelecimentos.N;
			switch (e) {
				case INTEIRO, TORTO -> {
					v.por(x, 1, z, Peca.DESCIDA_TAPETE, rumo);
					for (int y = 2; y < 2 * A - 1; y++) {
						v.por(x, y, z, y == A + 1 ? (e == TORTO ? Peca.DESCIDA_GUARDA_CORPO_TORTO : Peca.DESCIDA_GUARDA_CORPO) : Peca.DESCIDA_CANO, rumo);
					}
					v.por(x, 2 * A - 1, z, Peca.DESCIDA_TOPO, rumo);
				}
				case ARRANCADO -> {
					// o cano deitado no chão da garagem, para dentro dela; o furo aberto em cima, só o guarda-corpo
					v.por(x, 1, z, Peca.DESCIDA_TAPETE, rumo);
					v.por(x, 1, z - 1, Peca.DESCIDA_DEITADO, rumo);
					v.por(x, 1, z - 2, Peca.DESCIDA_DEITADO, rumo);
					v.por(x, A, z, Peca.AR);
					v.por(x, A + 1, z, Peca.DESCIDA_FURO_ABERTO, rumo);
				}
				case TAPADO -> {
					v.por(x, 1, z, Peca.DESCIDA_SO_TAPETE, rumo);
					v.por(x, A, z, Peca.TABUAS_NO_FURO);
				}
				default -> v.por(x, 1, z, Peca.DESCIDA_SO_TAPETE, rumo);
			}
		}
		int s = sireneNaTorre(semente);
		if (s >= 0 && th + 2 < v.altura) {
			int tx = bx1 - 1;
			int tz = bz1 - 1;
			v.por(tx, th + 1, tz, Peca.POSTE);
			v.por(tx, th + 2, tz, s == 0 ? Peca.SIRENE_QUATRO : s == 1 ? Peca.SIRENE_TRES : Peca.SIRENE_COGUMELO, Estabelecimentos.N);
		}
	}

	/**
	 * As paredes de dentro do andar de cima da delegacia (a base 11 ◆; só na de 2 andares): a parede em x = bx0 + 5 (o hall da escada fica do
	 * lado de bx0) e a parede em z = meio, do outro lado, com uma porta de cada cômodo para o hall. O desenho olha para o norte: o corpo de bx0 a
	 * bx1, de bz0 a bz1, a laje do 1º andar em A.
	 */
	static void naDelegacia(Volume v, long semente, int bx0, int bz0, int bx1, int bz1, int andares) {
		if (!RegraDa2R.ativa() || andares < 2 || bx1 - bx0 < 10 || bz1 - bz0 < 7) {
			return;
		}
		int xc = bx0 + 5;
		int zc = (bz0 + bz1) / 2;
		for (int y = A + 1; y <= 2 * A - 1; y++) {
			for (int z = bz0 + 1; z <= bz1 - 1; z++) {
				v.por(xc, y, z, Peca.PAREDE);
			}
			for (int x = xc + 1; x <= bx1 - 1; x++) {
				v.por(x, y, zc, Peca.PAREDE);
			}
		}
		// as portas: uma para cada cômodo do outro lado, no meio dele
		for (int y = A + 1; y <= A + 2; y++) {
			v.por(xc, y, (bz0 + 1 + zc - 1) / 2, Peca.AR);
			v.por(xc, y, (zc + 1 + bz1 - 1) / 2, Peca.AR);
		}
	}

	// ============================================================================================ a base 11 (os retângulos)
	/** Um retângulo no mundo: de (x0, z0) a (x1, z1), o y do piso (o chão onde se pisa: o bloco de cima do chão) e o eixo comprido (0 x, 1 z). */
	public record Retangulo(int x0, int z0, int x1, int z1, int y, int eixo) {
		public boolean contem(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}
	}

	/** O Volume (o girado, como no mundo) visto no desenho (olhando para o norte): a peça do desenho em (xd, y, zd). */
	private record Visto(Predio p, Volume v, int wd, int dd) {
		Peca em(int xd, int y, int zd) {
			int[] w = PrediosDoPresidio.noMundo(this.p, xd, zd);
			return this.v.em(w[0] - this.p.x0(), y, w[1] - this.p.z0());
		}

		/** O retângulo do desenho (xd0..xd1, zd0..zd1) no mundo. */
		Retangulo noMundo(int xd0, int zd0, int xd1, int zd1) {
			int[] a = PrediosDoPresidio.noMundo(this.p, xd0, zd0);
			int[] b = PrediosDoPresidio.noMundo(this.p, xd1, zd1);
			int x0 = Math.min(a[0], b[0]);
			int x1 = Math.max(a[0], b[0]);
			int z0 = Math.min(a[1], b[1]);
			int z1 = Math.max(a[1], b[1]);
			return new Retangulo(x0, z0, x1, z1, this.p.piso() + 1, x1 - x0 >= z1 - z0 ? 0 : 1);
		}
	}

	private static Visto visto(Predio p, Volume v) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		return new Visto(p, v, troca ? p.profundidade() : p.largura(), troca ? p.largura() : p.profundidade());
	}

	/** O fundo do corpo do prédio no desenho: a última fileira z com a parede de pé em y 3 (o muro do pátio só vai a 2) em boa parte da largura. */
	private static int fundoDoCorpo(Visto vi) {
		for (int z = vi.dd() - 2; z > 0; z--) {
			int paredes = 0;
			for (int x = 1; x < vi.wd() - 1; x++) {
				Peca pc = vi.em(x, 3, z);
				if (pc == Peca.PAREDE || pc == Peca.PILAR || pc == Peca.BASE || pc == Peca.PAREDE_GASTA) {
					paredes++;
				}
			}
			if (paredes >= 6) {
				return z;
			}
		}
		return -1;
	}

	/**
	 * O PÁTIO DE TRÁS DA DELEGACIA (a base 11; o molde do PrediosDoPresidio.patioDosVeiculos): dentro do muro, do fundo do prédio + 2 ao muro
	 * do fundo − 1, de um muro do lado ao outro; os tambores e os pneus jogados ficam dentro (o Vagas.cabe do mod Carros desvia deles). Null se
	 * não é delegacia ou não sobra pátio de 3 de fundo.
	 */
	public static Retangulo patioDeTrasDaDelegacia(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.DELEGACIA || v == null) {
			return null;
		}
		Visto vi = visto(p, v);
		int fundo = fundoDoCorpo(vi);
		if (fundo < 0 || vi.dd() - 2 - (fundo + 2) < 2) {
			return null;
		}
		return vi.noMundo(1, fundo + 2, vi.wd() - 2, vi.dd() - 2);
	}

	/**
	 * AS BAIAS DO QUARTEL (a base 11): da porta de cada uma (as colunas entre os pilares da frente) para o fundo, até o primeiro obstáculo na
	 * coluna (a escada, o poste de descida, a parede do escritório): o espaço livre do caminhão. Vazia se não é quartel.
	 */
	public static List<Retangulo> baiasDoQuartel(Predio p, Volume v) {
		List<Retangulo> l = new ArrayList<>();
		if (p.tipo() != Predio.Tipo.BOMBEIROS || v == null) {
			return l;
		}
		// os pilares e o fundo pelo desenho cru (o estrago pode ter levado um pilar); o livre, pelo Volume do mundo
		Visto cru = visto(p, Arquiteto.desenhoCru(p).volume());
		Visto vi = visto(p, v);
		int bz0 = 3;
		int fundo = fundoDoCorpo(cru);
		if (fundo < 0) {
			return l;
		}
		List<Integer> pilares = new ArrayList<>();
		for (int x = 0; x < vi.wd(); x++) {
			if (cru.em(x, 1, bz0) == Peca.PILAR) {
				pilares.add(x);
			}
		}
		for (int i = 0; i + 1 < pilares.size(); i++) {
			int xa = pilares.get(i) + 1;
			int xb = pilares.get(i + 1) - 1;
			if (xb - xa < 2 || xb - xa > 5 || !portaoDaGaragem(cru, xa, xb, bz0)) {
				continue;
			}
			int z1 = bz0;
			for (int z = bz0 + 1; z < fundo; z++) {
				boolean livre = true;
				for (int x = xa; x <= xb && livre; x++) {
					for (int y = 1; y <= 3; y++) {
						if (vi.em(x, y, z).solida()) {
							livre = false;
							break;
						}
					}
				}
				if (!livre) {
					break;
				}
				z1 = z;
			}
			if (z1 > bz0) {
				l.add(vi.noMundo(xa, bz0 + 1, xb, z1));
			}
		}
		return l;
	}

	/** A frente da baia no desenho cru é a porta de aço (o portão ou o vão dela), não a parede do escritório com a porta. */
	private static boolean portaoDaGaragem(Visto cru, int xa, int xb, int bz0) {
		for (int x = xa; x <= xb; x++) {
			for (int y = 1; y <= 3; y++) {
				Peca pc = cru.em(x, y, bz0);
				if (pc != Peca.PORTAO && pc != Peca.AR) {
					return false;
				}
			}
		}
		return true;
	}

	/** O PÁTIO DE TRÁS DO QUARTEL (a base 11): o quintal atrás do corpo, de um lado do lote ao outro, do fundo + 1 à beira. Null se não sobra. */
	public static Retangulo patioDeTrasDoQuartel(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.BOMBEIROS || v == null) {
			return null;
		}
		Visto vi = visto(p, v);
		int fundo = fundoDoCorpo(vi);
		if (fundo < 0 || vi.dd() - 1 - (fundo + 1) < 1) {
			return null;
		}
		return vi.noMundo(0, fundo + 1, vi.wd() - 1, vi.dd() - 1);
	}

	/** O miolo do presídio visto no desenho do miolo (a origem em FAIXA, ESPLANADA do sítio). */
	private record Miolo(Visto vi, int wm, int dm) {
		Peca em(int xm, int y, int zm) {
			return this.vi.em(PrediosDoPresidio.FAIXA + xm, y, PrediosDoPresidio.ESPLANADA + zm);
		}

		Retangulo noMundo(int x0, int z0, int x1, int z1) {
			return this.vi.noMundo(PrediosDoPresidio.FAIXA + x0, PrediosDoPresidio.ESPLANADA + z0, PrediosDoPresidio.FAIXA + x1,
					PrediosDoPresidio.ESPLANADA + z1);
		}
	}

	private static Miolo miolo(Predio p, Volume v) {
		Visto vi = visto(p, v);
		return new Miolo(vi, vi.wd() - 2 * PrediosDoPresidio.FAIXA, vi.dd() - PrediosDoPresidio.ESPLANADA - PrediosDoPresidio.FAIXA);
	}

	/**
	 * A ADMINISTRAÇÃO DO PRESÍDIO (a base 11): o de dentro do prédio de 2 andares à esquerda da eclusa (do lado de dentro das paredes), o
	 * térreo (o y do piso). Null se o presídio não a tem (o lote estreito).
	 */
	public static Retangulo administracaoDoPresidio(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.PRESIDIO || v == null) {
			return null;
		}
		Miolo mi = miolo(p, v);
		int m = mi.wm() / 2;
		int az0 = PrediosDoPresidio.FRENTE + 1;
		int az1 = PrediosDoPresidio.FRENTE + 7;
		int ax1 = m - 4;
		// o canto da guarita da frente (maciça) ou o ar de dentro da administração
		int ax0 = mi.em(2, 2, az0 + 2) == Peca.AR ? 1 : PrediosDoPresidio.GUARITA;
		if (ax1 - ax0 < 5 || mi.em(ax0 + 2, 2, az0 + 2).solida() && mi.em(ax0 + 3, 2, az0 + 3).solida()) {
			return null;
		}
		return mi.noMundo(ax0 + 1, az0 + 1, ax1 - 1, az1 - 1);
	}

	/** A SALA DA REVISTA DO PRESÍDIO (a base 11): o de dentro da sala de 1 andar à direita da eclusa. Null se não tem. */
	public static Retangulo revistaDoPresidio(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.PRESIDIO || v == null) {
			return null;
		}
		Miolo mi = miolo(p, v);
		int m = mi.wm() / 2;
		int az0 = PrediosDoPresidio.FRENTE + 1;
		int az1 = PrediosDoPresidio.FRENTE + 7;
		int sx0 = m + 3;
		int sx1 = sx0;
		while (sx1 + 1 < mi.wm() - 1 && mi.em(sx1 + 1, 2, az0 + 2) == Peca.AR) {
			sx1++;
		}
		sx1++;
		if (sx1 - sx0 < 4 || mi.em(sx0, 2, az0 + 2) == Peca.AR) {
			return null;
		}
		return mi.noMundo(sx0 + 1, az0 + 1, sx1 - 1, az1 - 1);
	}

	/** OS PAVILHÕES DO PRESÍDIO (a base 11): o retângulo de cada pavilhão (as celas e o corredor), de 1 ou 2. */
	public static List<Retangulo> pavilhoesDoPresidio(Predio p, Volume v) {
		List<Retangulo> l = new ArrayList<>();
		if (p.tipo() != Predio.Tipo.PRESIDIO || v == null) {
			return l;
		}
		Miolo mi = miolo(p, v);
		int z0 = PrediosDoPresidio.PAVILHOES_Z0;
		int z1 = mi.dm() - 2;
		for (int x0 : new int[] {1, mi.wm() - 1 - PrediosDoPresidio.LARGURA_DO_PAVILHAO}) {
			if (mi.em(x0 + PrediosDoPresidio.LARGURA_DO_PAVILHAO / 2, A, z0 + 3).solida()) {
				l.add(mi.noMundo(x0, z0, x0 + PrediosDoPresidio.LARGURA_DO_PAVILHAO - 1, z1));
			}
		}
		return l;
	}
}
