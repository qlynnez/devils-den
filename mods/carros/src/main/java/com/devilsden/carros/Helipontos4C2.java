package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * O HELICÓPTERO DE RESGATE NO HELIPONTO DO HOSPITAL (a 2ª parte da frente 4C, a seção I, 13/11/2026; a linha `heliponto_completo` da lista, SA 38:
 * "o helicóptero pousado (a pintura de resgate do `helicoptero_amarrado_e_de_resgate`)"; ⚑ os números são proposta do agente). O lugar é o
 * CONTRATO da 4R (Obras4R.heliponto: o meio do H pintado na laje, o y do pouso; a biruta, as luzes de borda e a tela são dela): em NO_HELIPONTO
 * dos hospitais com o H, o HELICOPTERO de hoje com os acessórios de socorro da 1ª parte da 4C (a cruz, as macas, o guincho em metade), na COR DE
 * RESGATE (o branco da ambulância, liso: a pintura 2 da camuflagem desligada; sem número), POUSADO: os esquis dentro do quadrado amarelo, de
 * frente para o vento que a biruta mostra (a meia afina para onde o vento vai: o nariz para o outro lado; sem a biruta, um rumo sorteado), o rotor
 * parado (o inteiro, o AMARRADO com as meias, as cordas e as argolas na laje, ou o TORTO com as pás caídas).
 * <p>
 * Ele só fica onde CABE DE VERDADE, na conta das células do desenho (Volume): cada peça do modelo (as caixas da colisão e as só de desenho: os
 * esquis, os estabilizadores, o rotor de cauda, o guincho, as pás, as cordas) pega as células que o retângulo dela toca, e cada uma tem de ser
 * de ar (a luz de borda só onde a caixa dela, de 6 px, não encosta) e ter a laje embaixo: NADA FORA DA BEIRA (nem a ponta da pá passa da beira
 * do prédio) e nada atravessando a mureta, a casinha da escada, a caixa d'água, a biruta ou a tela. Procura o rumo de 5 em 5 graus, do vento
 * para fora, e o meio dos esquis a até meio bloco do meio do H; o primeiro que serve. Sem nenhum, o hospital fica sem (a laje curta das vilas).
 * Na regra de antes da 4R o contrato vem vazio (o hospital sem o H da 4R), e o helicóptero some junto.
 * <p>
 * Uma troca nenhuma: o helicóptero é um veículo NOVO da lista do chunk (o Estacionar, sob a RegraDa4C2); nenhum sorteio de antes anda. Conta
 * pura, guardada pelo hospital.
 */
public final class Helipontos4C2 {
	public static final long SAL_DO_HELIPONTO = 0xCA77_00A4L;
	/**
	 * O helicóptero nos hospitais com o H (⚑ a ficha: "raríssimo, 1 em 15"; o raro da frente, de 20 a 60%: a ponta de baixo). O lugar ainda
	 * recusa uns 15% dos sorteados (a laje curta das vilas): ⛑ 13/11/2026, com 0,35 o medido deu 21 dos 65 helipontos (32%).
	 */
	static final double NO_HELIPONTO = 0.25;
	/** O rotor (⚑): o amarrado (o estacionado direito) e o torto (as pás caídas); o resto, o inteiro. As capas, só no amarrado. */
	static final double ROTOR_AMARRADO = 0.25;
	static final double ROTOR_TORTO = 0.20;
	static final double CAPAS = 0.5;
	/** O guincho sobre a porta da direita; a porta de correr aberta (a da direita, as macas à mostra; a da esquerda). */
	static final double GUINCHO = 0.5;
	static final double PORTA_DA_DIREITA = 0.55;
	static final double PORTA_DA_ESQUERDA = 0.15;
	/** Os brancos do resgate (os da ambulância, Pinturas.AMBULANCIA): a cruz no quadrado branco se funde na lataria, fica a cruz vermelha. */
	static final int[] BRANCOS = {0xD8D6CE, 50, 0xE2DFD6, 30, 0xCEC6B0, 20};
	/** O quanto o rumo sai do vento (graus, para cada lado). */
	static final double FOLGA_DO_VENTO = 15;
	/** O passo dos rumos tentados (graus) e os deslocamentos do meio dos esquis em relação ao meio do H (blocos, para a frente e para o lado). */
	static final int PASSO_DO_RUMO = 5;
	private static final double[][] DESLOCAMENTOS;
	/** O meio dos esquis no modelo (px, em z: eles vão de -74 a 12): o que se assenta no meio do H. */
	static final double MEIO_DOS_ESQUIS = -31;
	/** O mastro do rotor no modelo (px, em z) e o giro de cada rotor no gerador (graus: lab/veiculos/helicoptero.py). */
	static final double Z_DO_MASTRO = -16;
	static final double GIRO_DO_ROTOR = 28;
	static final double GIRO_DO_AMARRADO = 8;
	static final double GIRO_DO_TORTO = 62;
	/** A luz de borda (LuzDePista: a caixa de 5 a 11 px, 5 px de alto), com 1 px de folga. */
	private static final double LUZ_DE = 4 / 16.0;
	private static final double LUZ_ATE = 12 / 16.0;
	private static final double LUZ_ALTA = 6 / 16.0;
	private static final double EPS = 1e-4;

	static {
		List<double[]> l = new ArrayList<>();
		for (double a : new double[] {0, 0.25, -0.25, 0.5, -0.5}) {
			for (double b : new double[] {0, 0.25, -0.25, 0.5, -0.5}) {
				l.add(new double[] {a, b});
			}
		}
		l.sort((p, q) -> Double.compare(Math.hypot(p[0], p[1]), Math.hypot(q[0], q[1])));
		DESLOCAMENTOS = l.toArray(new double[0][]);
	}

	/** O helicóptero pousado e a cena (o rotor: "rotor_inteiro", "rotor_amarrado", "rotor_torto"). */
	public record Pouso(Carro helicoptero, String cena) {
	}

	/**
	 * Uma peça do desenho deitada no chão do modelo (px): o meio (cx, cz), o eixo 'a' (unitário) com a meia medida ha, o eixo 'b' com a hb, e a
	 * faixa de altura de y0 a y1 acima do chão. Os esquis vêm marcados (eles assentam no H).
	 */
	record Caixa(double cx, double cz, double ax, double az, double ha, double bx, double bz, double hb, double y0, double y1, boolean esqui) {
		/** A caixa do modelo alinhada aos eixos (px). */
		static Caixa reta(double x0, double y0, double z0, double x1, double y1, double z1) {
			return new Caixa((x0 + x1) / 2, (z0 + z1) / 2, 1, 0, (x1 - x0) / 2, 0, 1, (z1 - z0) / 2, y0, y1, false);
		}

		/** A caixa do grupo girado (o rotor): a de x0..x1 e z0..z1 girada 'graus' em volta do mastro (o giro em Y do Blockbench, Rz·Ry·Rx). */
		static Caixa girada(double x0, double y0, double z0, double x1, double y1, double z1, double graus) {
			double c = Math.cos(Math.toRadians(graus));
			double s = Math.sin(Math.toRadians(graus));
			double dx = (x0 + x1) / 2;
			double dz = (z0 + z1) / 2 - Z_DO_MASTRO;
			// _aviao.rot_y: x' = c·x + s·z, z' = -s·x + c·z (em volta do pivô do grupo: o mastro, x 0)
			return new Caixa(c * dx + s * dz, Z_DO_MASTRO - s * dx + c * dz, c, -s, (x1 - x0) / 2, s, c, (z1 - z0) / 2, y0, y1, false);
		}
	}

	private static final Map<Long, Optional<Pouso>> DOS_HOSPITAIS = new ConcurrentHashMap<>();
	/** Os blocos de mentira da vitrine (o H pintado e as luzes), por helicóptero: {x, y, z, o que é (0 amarelo, 1 branco, 2 a luz)}. */
	private static final Map<Carro, List<int[]>> DA_VITRINE = new ConcurrentHashMap<>();

	private Helipontos4C2() {
	}

	static void esquecer() {
		DOS_HOSPITAIS.clear();
	}

	// ============================================================================================== o chunk
	/** Os helicópteros dos hospitais que encostam no chunk de (x0, z0), somados em 'carros' (o Estacionar.veiculosDoChunk, sob a RegraDa4C2). */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		for (Carro c : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			if (!carros.contains(c)) {
				carros.add(c);
			}
		}
	}

	/** Os helicópteros dos hospitais que encostam no retângulo (o helicóptero fica todo em cima da laje: o lote do hospital o contém). */
	static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return l;
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.HOSPITAL && p.encosta(x0, z0, x1, z1, 0)) {
					Pouso ps = doHospital(rodovias, planta, p);
					if (ps != null) {
						l.add(ps.helicoptero());
					}
				}
			}
		}
		return l;
	}

	/** O helicóptero do hospital 'p' (o desenho pedido só se o sorteio deu), guardado pelo hospital; null: nenhum. */
	public static Pouso doHospital(Rodovias rodovias, Planta planta, Predio p) {
		if (!RegraDa4C2.ativa() || p.tipo() != Predio.Tipo.HOSPITAL) {
			return null;
		}
		// o primeiro dado é o do pousar: o hospital que não sorteou nem pede o desenho
		if (new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_HELIPONTO)).nextDouble() >= NO_HELIPONTO) {
			return null;
		}
		Optional<Pouso> g = DOS_HOSPITAIS.get(p.semente());
		if (g != null) {
			return g.orElse(null);
		}
		if (DOS_HOSPITAIS.size() > 2048) {
			DOS_HOSPITAIS.clear();
		}
		// fora do computeIfAbsent: o Volume vem de outro mapa guardado (o do Rodovias)
		Optional<Pouso> novo = Optional.ofNullable(pousar(p, rodovias.volume(p, planta.explosoes())));
		Optional<Pouso> antes = DOS_HOSPITAIS.putIfAbsent(p.semente(), novo);
		return (antes != null ? antes : novo).orElse(null);
	}

	// ============================================================================================== o pouso
	/**
	 * O POUSO no hospital 'p' de desenho 'v' (a conta pura): o sorteio (NO_HELIPONTO), o helicóptero (todos os dados antes de procurar o lugar:
	 * a sequência não depende de onde ele cabe) e o primeiro rumo e deslocamento em que ele cabe na laje. Null: o hospital sem o H (ou fora da
	 * 4R), o sorteio, ou nenhum lugar.
	 */
	static Pouso pousar(Predio p, Volume v) {
		Obras4R.Heliponto h = Obras4R.heliponto(p, v);
		if (h == null) {
			return null;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_HELIPONTO));
		if (q.nextDouble() >= NO_HELIPONTO) {
			return null;
		}
		double uRotor = q.nextDouble();
		boolean capas = q.nextDouble() < CAPAS;
		boolean guincho = q.nextDouble() < GUINCHO;
		double uPorta = q.nextDouble();
		int cor = Pinturas.tom(Pinturas.pesado(BRANCOS, q.nextDouble()), q);
		int ferrugem = Pinturas.ferrugemDeServico(q);
		double uVidro = q.nextDouble();
		double uRumo = q.nextDouble();
		double folga = (q.nextDouble() * 2 - 1) * FOLGA_DO_VENTO;
		long semente = q.nextLong();
		String rotor = uRotor < ROTOR_AMARRADO ? "rotor_amarrado" : uRotor < ROTOR_AMARRADO + ROTOR_TORTO ? "rotor_torto" : "rotor_inteiro";
		int extras = extras(rotor, capas, guincho);
		int aberta = uPorta < PORTA_DA_DIREITA ? 1 : uPorta < PORTA_DA_DIREITA + PORTA_DA_ESQUERDA ? 0 : -1;
		int vidro = uVidro < 0.40 ? 0 : uVidro < 0.85 ? 1 : 2;
		// de frente para o vento: a meia da biruta afina para onde ele vai (Biruta: o FACING), o nariz aponta para o outro lado
		int[] biruta = biruta(v);
		double rumo0 = biruta != null ? 180 + 90 * ((biruta[3] + 2) & 3) + folga : uRumo * 360;
		List<Caixa> caixas = caixas(TipoDeCarro.HELICOPTERO, extras, rotor);
		int yh = h.y() - p.piso() - 1;
		for (int k = 0; k < 360 / PASSO_DO_RUMO; k++) {
			// do vento para fora, um lado e o outro: 0, +5, -5, +10, -10...
			int passo = (k + 1) / 2 * PASSO_DO_RUMO * (k % 2 == 1 ? 1 : -1);
			float rumo = (float) (((rumo0 + passo) % 360 + 360) % 360);
			double fx = -Math.sin(Math.toRadians(rumo));
			double fz = Math.cos(Math.toRadians(rumo));
			for (double[] d : DESLOCAMENTOS) {
				// o meio dos esquis no meio do H, deslocado d[0] ao longo do rumo e d[1] de lado (os dois sinais são tentados)
				double mx = h.x() + 0.5 + fx * d[0] - fz * d[1];
				double mz = h.z() + 0.5 + fz * d[0] + fx * d[1];
				// a origem do modelo fica 31 px atrás do meio dos esquis
				double ox = mx + fx * MEIO_DOS_ESQUIS / 16;
				double oz = mz + fz * MEIO_DOS_ESQUIS / 16;
				Carro c = new Carro(TipoDeCarro.HELICOPTERO, ox, oz, h.y(), rumo, 0, 0, Postura.Apoio.CHAO, cor, cor, ferrugem, vidro, 0, aberta, -1, 0, extras, 0,
						semente);
				if (cabe(c, caixas, p, v, h, yh) && Pegada.temMeio(c) && meioNoAr(c, p, v)) {
					return new Pouso(c, rotor);
				}
			}
		}
		return null;
	}

	/** Os acessórios do de resgate: a cauda inteira, a cruz, as macas, o guincho em metade e o rotor da cena; nenhum número, a pintura lisa. */
	static int extras(String rotor, boolean capas, boolean guincho) {
		TipoDeCarro t = TipoDeCarro.HELICOPTERO;
		int e = t.bit("cauda") | t.bit("socorro_cruz") | t.bit("socorro_macas") | (guincho ? t.bit("socorro_guincho") : 0);
		e |= switch (rotor) {
			case "rotor_amarrado" -> t.bit("travas_rotor") | (capas ? t.bit("travas_capas") : 0);
			case "rotor_torto" -> t.bit("rotor_torto");
			default -> t.bit("rotor");
		};
		// a pintura 2 (a camuflagem) desligada: a lataria lisa, na cor 1
		return TipoDeCarro.comVariantePintura2(e, 0);
	}

	/** A biruta do heliponto no desenho ({x, y, z, rumo}: o rumo é o FACING, para onde o vento vai), ou null (o heliponto sem ela). */
	static int[] biruta(Volume v) {
		for (int[] c : Obras4R.celulas(v, Peca.BIRUTA_DO_HELIPONTO)) {
			return new int[] {c[0], c[1], c[2], v.rumo(c[0], c[1], c[2])};
		}
		return null;
	}

	// ============================================================================================== as peças do desenho
	/**
	 * As PEÇAS do helicóptero (px, no modelo): as caixas da colisão da ficha (TipoDeCarro.caixas, com os acessórios dele) e as só de desenho
	 * (lab/veiculos/helicoptero.py): os esquis com as pontas, o fim da cabine com o trilho e a porta corrida, o escape, os estabilizadores, o
	 * rotor de cauda e o patim, o guincho e o rotor da cena (as duas pás no giro do grupo; as do amarrado com as meias, as cordas e as argolas;
	 * as do torto caídas, em pedaços).
	 */
	static List<Caixa> caixas(TipoDeCarro t, int extras, String rotor) {
		// as que vão mais longe primeiro (o rotor, a cauda, os esquis): a conferência para na primeira célula que não serve
		List<Caixa> l = new ArrayList<>();
		switch (rotor) {
			case "rotor_amarrado" -> {
				double g = GIRO_DO_AMARRADO;
				l.add(Caixa.girada(-4, 58, -128, 4, 59, -19, g));
				l.add(Caixa.girada(-4, 58, -13, 4, 59, 96, g));
				// as meias nas pontas, as cordas até a laje e as argolas no chão
				l.add(Caixa.girada(-5, 57, -127, 5, 60, -119, g));
				l.add(Caixa.girada(-5, 57, 88, 5, 60, 96.3, g));
				l.add(Caixa.girada(-0.5, 1, -124, 0.5, 57, -123, g));
				l.add(Caixa.girada(-0.5, 1, 92.3, 0.5, 57, 93.3, g));
				l.add(Caixa.girada(-1.5, 0, -125, 1.5, 1, -122, g));
				l.add(Caixa.girada(-1.5, 0, 91.3, 1.5, 1, 94.3, g));
			}
			case "rotor_torto" -> {
				// as pás caídas em volta do cubo (a da frente desce 14 px na ponta, a de trás 30), em 6 pedaços cada
				for (int k = 0; k < 2; k++) {
					double desce = Math.asin((k == 0 ? 14 : 30) / 112.0);
					int sentido = k == 0 ? -1 : 1;
					for (int j = 0; j < 6; j++) {
						double da = 3 + 109.0 * j / 6;
						double db = 3 + 109.0 * (j + 1) / 6;
						double za = Z_DO_MASTRO + sentido * da * Math.cos(desce);
						double zb = Z_DO_MASTRO + sentido * db * Math.cos(desce);
						double ya = 58.5 - da * Math.sin(desce);
						double yb = 58.5 - db * Math.sin(desce);
						l.add(Caixa.girada(-4, Math.min(ya, yb) - 0.6, Math.min(za, zb), 4, Math.max(ya, yb) + 0.6, Math.max(za, zb), GIRO_DO_TORTO));
					}
				}
			}
			default -> {
				l.add(Caixa.girada(-4, 58, -128, 4, 59, -19, GIRO_DO_ROTOR));
				l.add(Caixa.girada(-4, 58, -13, 4, 59, 96, GIRO_DO_ROTOR));
			}
		}
		if ((extras & t.bit("cauda")) != 0) {
			l.add(Caixa.reta(-5, 39, 79, -1.5, 68, 108));
			l.add(Caixa.reta(-18, 32, 66, 18, 33, 74));
			l.add(Caixa.reta(-0.5, 20, 92, 0.5, 28, 96));
		}
		l.add(new Caixa(0, -31, 1, 0, 17, 0, 1, 43, 0, 5, true));
		for (double[] k : t.caixas(0, 0, extras)) {
			l.add(Caixa.reta(k[0] * 16, k[1] * 16, k[2] * 16, k[3] * 16, k[4] * 16, k[5] * 16));
		}
		l.add(Caixa.reta(-17, 10, 8, 17, 40, 12));
		l.add(Caixa.reta(-4, 42, 6, 4, 48, 12));
		if ((extras & t.bit("socorro_guincho")) != 0) {
			l.add(Caixa.reta(12, 23, -37, 23, 43, -33));
		}
		return l;
	}

	// ============================================================================================== a conferência
	/**
	 * O helicóptero 'c' cabe na laje do hospital? Cada peça (a caixa no mundo, pela pose: Postura.matriz) pega as células que o retângulo dela
	 * toca, nas alturas dela; cada uma tem de estar dentro do desenho, ter a laje embaixo (a coluna com o bloco da laje no y 'yh': nada fora da
	 * beira, nada sobre um buraco do estrago) e ser de ar (a luz de borda só onde a caixa dela não encosta). Os esquis, dentro do quadrado do H.
	 */
	static boolean cabe(Carro c, List<Caixa> caixas, Predio p, Volume v, Obras4R.Heliponto h, int yh) {
		Postura.Matriz m = Postura.matriz(c);
		double[] o = m.noMundo(0, 0, 0);
		double[] ex = m.noMundo(1, 0, 0);
		double[] ez = m.noMundo(0, 0, 1);
		double exx = ex[0] - o[0];
		double exz = ex[2] - o[2];
		double ezx = ez[0] - o[0];
		double ezz = ez[2] - o[2];
		for (Caixa k : caixas) {
			// o meio e os eixos da peça no mundo (blocos)
			double[] w = m.noMundo(k.cx() / 16, 0, k.cz() / 16);
			double cx = c.x() + w[0];
			double cz = c.z() + w[2];
			double ax = exx * k.ax() + ezx * k.az();
			double az = exz * k.ax() + ezz * k.az();
			double bx = exx * k.bx() + ezx * k.bz();
			double bz = exz * k.bx() + ezz * k.bz();
			double ha = k.ha() / 16;
			double hb = k.hb() / 16;
			double rx = Math.abs(ax) * ha + Math.abs(bx) * hb;
			double rz = Math.abs(az) * ha + Math.abs(bz) * hb;
			// a altura no mundo: o chão, o assento da pose (o o[1]: os esquis no y 0) e a da peça
			double baixo = c.chao() + o[1] + k.y0() / 16;
			int ly0 = (int) Math.floor(baixo + EPS) - p.piso();
			int ly1 = (int) Math.floor(c.chao() + o[1] + k.y1() / 16 - EPS) - p.piso();
			for (int i = (int) Math.floor(cx - rx); i <= (int) Math.floor(cx + rx); i++) {
				for (int j = (int) Math.floor(cz - rz); j <= (int) Math.floor(cz + rz); j++) {
					if (!toca(cx, cz, ax, az, ha, bx, bz, hb, i + 0.5, j + 0.5, 0.5)) {
						continue;
					}
					if (k.esqui() && (Math.abs(i - h.x()) > 3 || Math.abs(j - h.z()) > 3)) {
						return false;
					}
					int lx = i - p.x0();
					int lz = j - p.z0();
					if (!v.em(lx, yh, lz).solida()) {
						return false;
					}
					for (int ly = ly0; ly <= ly1; ly++) {
						Peca e = v.em(lx, ly, lz);
						if (e == Peca.AR || e == Peca.NADA) {
							continue;
						}
						// a luz de borda: só a caixa dela (de 4 a 12 px com a folga, até 6 px de alto) conta
						if (e == Peca.LUZ_DO_HELIPONTO && (baixo - (p.piso() + ly) >= LUZ_ALTA
								|| !toca(cx, cz, ax, az, ha, bx, bz, hb, i + (LUZ_DE + LUZ_ATE) / 2, j + (LUZ_DE + LUZ_ATE) / 2, (LUZ_ATE - LUZ_DE) / 2))) {
							continue;
						}
						return false;
					}
				}
			}
		}
		return true;
	}

	/** A célula do bloco do meio é de ar no desenho? O Estacionar a escreve sempre (por cima do que estiver): nunca numa luz de borda. */
	static boolean meioNoAr(Carro c, Predio p, Volume v) {
		Peca e = v.em(c.mestreX() - p.x0(), c.mestreY() - p.piso(), c.mestreZ() - p.z0());
		return e == Peca.AR || e == Peca.NADA;
	}

	/**
	 * O retângulo (o meio, os eixos unitários a e b com as meias medidas ha e hb) toca o quadrado alinhado de meio (qx, qz) e meia medida 'r'?
	 * A separação pelos quatro eixos (os do mundo e os do retângulo); encostar na beira não conta.
	 */
	static boolean toca(double cx, double cz, double ax, double az, double ha, double bx, double bz, double hb, double qx, double qz, double r) {
		double dx = cx - qx;
		double dz = cz - qz;
		if (Math.abs(dx) >= r + Math.abs(ax) * ha + Math.abs(bx) * hb - EPS) {
			return false;
		}
		if (Math.abs(dz) >= r + Math.abs(az) * ha + Math.abs(bz) * hb - EPS) {
			return false;
		}
		if (Math.abs(dx * ax + dz * az) >= ha + r * (Math.abs(ax) + Math.abs(az)) - EPS) {
			return false;
		}
		return Math.abs(dx * bx + dz * bz) < hb + r * (Math.abs(bx) + Math.abs(bz)) - EPS;
	}

	// ============================================================================================== a busca e a vitrine
	/** O texto da cena (a busca do /dd). */
	static String texto(Pouso ps) {
		Carro c = ps.helicoptero();
		String porta = c.portaAberta() == 1 ? "a porta da direita aberta" : c.portaAberta() == 0 ? "a porta da esquerda aberta" : "as portas fechadas";
		return String.format(Locale.ROOT, "%s, %s", ps.cena(), porta);
	}

	/**
	 * A busca do /dd veiculos4c (Busca4C2: "helicoptero_no_heliponto"): os helicópteros dos hospitais das cidades (as plantas célula a célula) que
	 * ficam no retângulo, pela mesma conta do mundo (o doHospital). O alvo é o meio do helicóptero, no chão da laje.
	 */
	static void achar(Rodovias r, List<Planta> cidades, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		for (Planta planta : cidades) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.HOSPITAL || p.x1() < x0 || p.x0() > x1 || p.z1() < z0 || p.z0() > z1) {
					continue;
				}
				Pouso ps = doHospital(r, planta, p);
				if (ps == null) {
					continue;
				}
				Carro c = ps.helicoptero();
				l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT, "%s (no heliponto: %s) em (%.1f, %.1f, %.1f)",
						c.tipo().nome(), texto(ps), c.x(), c.chao(), c.z())), c, null, null));
			}
		}
	}

	/** Um item da vitrine: o helicóptero e a cena (o nome). */
	public record NaVitrine(Carro carro, String cena) {
	}

	/**
	 * Os helicópteros da vitrine do /dd veiculos4c (o devilsden_dev, VitrineDa4C), um a cada 'passo' blocos a partir de (x, z), no chão 'y',
	 * no 'rumo' (o da fileira): o de resgate com o rotor inteiro, o guincho e a porta da direita aberta, e o amarrado com as capas e as portas
	 * fechadas; o H pintado e as luzes de borda (de mentira, debaixo dos esquis) vão pelo porDaVitrine.
	 */
	public static List<NaVitrine> vitrine(double x, double passo, double z, int y, float rumo) {
		List<NaVitrine> l = new ArrayList<>();
		TipoDeCarro t = TipoDeCarro.HELICOPTERO;
		String[] rotores = {"rotor_inteiro", "rotor_amarrado"};
		for (int i = 0; i < rotores.length; i++) {
			boolean inteiro = i == 0;
			int cor = Pinturas.tom(BRANCOS[2 * i], new SplittableRandom(0x4E11_0001L + i));
			Carro c = new Carro(t, x + i * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, cor, cor, 1 + i, 0, 0, inteiro ? 1 : -1, -1, 0,
					extras(rotores[i], !inteiro, inteiro), 0, 0x4E11_0010L + i);
			// o H de mentira debaixo dos esquis: o meio deles 31 px à frente da origem
			double fx = -Math.sin(Math.toRadians(rumo));
			double fz = Math.cos(Math.toRadians(rumo));
			int hx = (int) Math.floor(c.x() - fx * MEIO_DOS_ESQUIS / 16);
			int hz = (int) Math.floor(c.z() - fz * MEIO_DOS_ESQUIS / 16);
			List<int[]> blocos = new ArrayList<>();
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					boolean borda = Math.max(Math.abs(dx), Math.abs(dz)) == 3;
					boolean letra = Math.abs(dx) == 2 && Math.abs(dz) <= 2 || dz == 0 && Math.abs(dx) <= 1;
					if (borda || letra) {
						blocos.add(new int[] {hx + dx, y - 1, hz + dz, borda ? 0 : 1});
					}
					if (borda && (Math.abs(dx) == 3 && (dz == 0 || Math.abs(dz) == 3) || Math.abs(dz) == 3 && dx == 0)) {
						blocos.add(new int[] {hx + dx, y, hz + dz, 2});
					}
				}
			}
			DA_VITRINE.put(c, List.copyOf(blocos));
			l.add(new NaVitrine(c, inteiro ? "helicóptero de resgate no heliponto: o branco liso, a cruz, as macas, o guincho, a porta da direita aberta"
					: "helicóptero de resgate no heliponto, amarrado: as pás nas meias, as cordas nas argolas, as capas, as portas fechadas"));
		}
		return l;
	}

	/** Os blocos de mentira do helicóptero 'c' da vitrine (o H pintado no chão e as luzes de borda), antes dele. Nada para os outros veículos. */
	public static void porDaVitrine(WorldGenLevel level, Carro c, BlockPos.MutableBlockPos pos) {
		List<int[]> blocos = c == null ? null : DA_VITRINE.get(c);
		if (blocos == null) {
			return;
		}
		for (int[] b : blocos) {
			level.setBlock(pos.set(b[0], b[1], b[2]), switch (b[3]) {
				case 0 -> BlocosRuinas.PAINEL_AMARELO.defaultBlockState();
				case 1 -> BlocosRuinas.PAINEL_BRANCO.defaultBlockState();
				default -> BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState();
			}, 2);
		}
	}
}
