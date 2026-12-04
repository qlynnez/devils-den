package com.devilsden.criaturas.nether.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * O QUE O UUID DECIDE NA CARA DE UM GHAST (a retexturização, 03/12/2026; a especificação 06, seção 4.2). A conta pura, sem classe do
 * cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine} a usa no servidor para achar o UUID de cada variante.
 * <p>
 * As chances (PROPOSTA, a especificação 4.2; as perguntas 13.7 e 13.8 ao dono): a textura, 1 de 12 (6 famílias de cor × 2 padrões de
 * buracos: a variante i usa a família i ÷ 2 e o padrão i mod 2); a ponta rasgada, 25% em CADA um dos 9 tentáculos; os tumores, 0 a 3
 * (25/35/25/15%), em 3 lugares fixos do corpo (o flanco esquerdo, o alto, as costas), cada um com a escala dele de 0,6 a 1,0 e um
 * deslocamento de até ±1,5; os feixes de ossos espetados (3 ossos cada), 0 a 2 (50/35/15%); o tamanho do desenho de 0,92 a 1,08 (só o desenho: a caixa de colisão
 * é a do jogo); a mandíbula em repouso de 0,28 a 0,40 rad (sempre entreaberta; a revisão de 04/12/2026).
 */
public record AparenciaDoGhast(int textura, float escala, int pontas, float pontaAngulo, int tumores, float tumor1, float tumor2,
		float tumor3, float tumorDa, float tumorDb, int ossos, float mandibulaRepouso) {

	public static final int TEXTURAS = 12;
	public static final int TENTACULOS = 9;
	public static final double P_PONTA = 0.25;
	/** 0, 1, 2 ou 3 tumores. */
	public static final double[] P_TUMORES = {0.25, 0.35, 0.25, 0.15};
	/** 0, 1 ou 2 ossos. */
	public static final double[] P_OSSOS = {0.50, 0.35, 0.15};
	public static final float ESCALA_MIN = 0.92F;
	public static final float ESCALA_MAX = 1.08F;
	/** O tamanho do ghast do jogo (o {@code GhastRenderer.scale}). */
	public static final float ESCALA_DO_JOGO = 4.5F;
	/** A mandíbula aberta no {@code isCharging()} (a especificação 4.2). */
	public static final float MANDIBULA_ATIRANDO = 0.8F;
	/** A mandíbula em repouso (a revisão de 04/12/2026, o crítico de arte: com 0,03 a 0,12 a boca não se via; agora sempre entreaberta). */
	public static final float MANDIBULA_REPOUSO_MIN = 0.28F;
	public static final float MANDIBULA_REPOUSO_MAX = 0.40F;
	/** Cada osso é um feixe de 3 ossos (a revisão de 04/12/2026). */
	public static final int OSSOS_POR_FEIXE = 3;
	/** Os cubos e os planos que todo ghast desenha: o corpo, os 9 tentáculos e a mandíbula; os 3 planos dos dentes. */
	public static final int CUBOS_FIXOS = 11;
	public static final int PLANOS_FIXOS = 3;
	/** O teto: os 9 tentáculos com a ponta, os 3 tumores e os 2 feixes de ossos (29 cubos e 3 planos). */
	public static final int TETO_VERTICES = (CUBOS_FIXOS + TENTACULOS + 3 + 2 * OSSOS_POR_FEIXE) * 24 + PLANOS_FIXOS * 4;
	/** O mínimo: nada opcional. */
	public static final int MINIMO_VERTICES = CUBOS_FIXOS * 24 + PLANOS_FIXOS * 4;
	/** O ghast do jogo: o corpo e os 9 tentáculos. */
	public static final int VERTICES_DO_JOGO = 10 * 24;

	/** Os sais (únicos: o teste confere). */
	public static final List<String> SAIS = List.of("ghast/textura", "ghast/escala", "ghast/ponta_0", "ghast/ponta_1", "ghast/ponta_2",
			"ghast/ponta_3", "ghast/ponta_4", "ghast/ponta_5", "ghast/ponta_6", "ghast/ponta_7", "ghast/ponta_8", "ghast/ponta_angulo",
			"ghast/tumores", "ghast/tumores_quais", "ghast/tumor_1", "ghast/tumor_2", "ghast/tumor_3", "ghast/tumor_da", "ghast/tumor_db",
			"ghast/ossos", "ghast/ossos_qual", "ghast/mandibula");

	public static AparenciaDoGhast de(UUID u) {
		int pontas = 0;
		for (int k = 0; k < TENTACULOS; k++) {
			if (VariacaoDoNether.chance(u, "ghast/ponta_" + k, P_PONTA)) {
				pontas |= 1 << k;
			}
		}
		int nTumores = sorteio(VariacaoDoNether.unidade(u, "ghast/tumores"), P_TUMORES);
		int quais = VariacaoDoNether.indice(u, "ghast/tumores_quais", 3);
		int tumores = switch (nTumores) {
			case 0 -> 0;
			case 1 -> 1 << quais;
			case 2 -> 0b111 & ~(1 << quais);
			default -> 0b111;
		};
		int nOssos = sorteio(VariacaoDoNether.unidade(u, "ghast/ossos"), P_OSSOS);
		int ossos = switch (nOssos) {
			case 0 -> 0;
			case 1 -> 1 << VariacaoDoNether.indice(u, "ghast/ossos_qual", 2);
			default -> 0b11;
		};
		return new AparenciaDoGhast(
				VariacaoDoNether.indice(u, "ghast/textura", TEXTURAS),
				VariacaoDoNether.faixa(u, "ghast/escala", ESCALA_MIN, ESCALA_MAX),
				pontas,
				VariacaoDoNether.faixa(u, "ghast/ponta_angulo", 0.20F, 0.55F),
				tumores,
				VariacaoDoNether.faixa(u, "ghast/tumor_1", 0.6F, 1.0F),
				VariacaoDoNether.faixa(u, "ghast/tumor_2", 0.6F, 1.0F),
				VariacaoDoNether.faixa(u, "ghast/tumor_3", 0.6F, 1.0F),
				VariacaoDoNether.faixa(u, "ghast/tumor_da", -1.5F, 1.5F),
				VariacaoDoNether.faixa(u, "ghast/tumor_db", -1.5F, 1.5F),
				ossos,
				VariacaoDoNether.faixa(u, "ghast/mandibula", MANDIBULA_REPOUSO_MIN, MANDIBULA_REPOUSO_MAX));
	}

	private static int sorteio(double x, double[] p) {
		double acc = 0;
		for (int i = 0; i < p.length; i++) {
			acc += p[i];
			if (x < acc) {
				return i;
			}
		}
		return p.length - 1;
	}

	/** A família de cor (0 a 5) da textura. */
	public int familia() {
		return textura / 2;
	}

	/** O padrão de buracos (0 ou 1) da textura. */
	public int padrao() {
		return textura % 2;
	}

	public boolean ponta(int k) {
		return (pontas >> k & 1) != 0;
	}

	public int quantasPontas() {
		return Integer.bitCount(pontas);
	}

	/** O tumor {@code i} de 1 a 3. */
	public boolean tumor(int i) {
		return (tumores >> (i - 1) & 1) != 0;
	}

	public float escalaDoTumor(int i) {
		return i == 1 ? tumor1 : i == 2 ? tumor2 : tumor3;
	}

	public int quantosTumores() {
		return Integer.bitCount(tumores);
	}

	/** O osso {@code i} de 1 a 2. */
	public boolean osso(int i) {
		return (ossos >> (i - 1) & 1) != 0;
	}

	public int quantosOssos() {
		return Integer.bitCount(ossos);
	}

	/** O tamanho do desenho (o do jogo × o do indivíduo). */
	public float escalaDoDesenho() {
		return ESCALA_DO_JOGO * escala;
	}

	public int cubos() {
		return CUBOS_FIXOS + quantasPontas() + quantosTumores() + quantosOssos() * OSSOS_POR_FEIXE;
	}

	public int planos() {
		return PLANOS_FIXOS;
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida. */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** A mandíbula: o repouso com o respirar lento, ou aberta no "atirando" (o alvo; o renderizador suaviza pelo tempo). */
	public float mandibula(boolean atirando, float t) {
		if (atirando) {
			return MANDIBULA_ATIRANDO + 0.04F * (float) Math.sin(t * 0.9F);
		}
		return mandibulaRepouso + 0.03F * (float) Math.sin(t * 0.07F);
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + pontas + "/" + tumores + "/" + ossos;
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		for (int k = 0; k < TENTACULOS; k++) {
			if (ponta(k)) {
				l.add("ponta_rasgada_" + k);
			}
		}
		for (int i = 1; i <= 3; i++) {
			if (tumor(i)) {
				l.add(String.format(Locale.ROOT, "tumor_%d(x%.2f)", i, escalaDoTumor(i)));
			}
		}
		for (int i = 1; i <= 2; i++) {
			if (osso(i)) {
				l.add("osso_" + i);
			}
		}
		l.add(String.format(Locale.ROOT, "escala x%.3f", escala));
		return l;
	}

	/**
	 * Os traços pedidos pelo {@code /dd tex vitrine}: "cheio" (3 tumores, 2 ossos e 3 ou mais pontas), "liso" (nada opcional), "pontas"
	 * (4 ou mais), "tumores=N", "ossos=N", "grande" (escala ≥ 1,05), "pequeno" (≤ 0,95).
	 */
	public boolean cumpre(String traco) {
		return switch (traco) {
			case "cheio" -> quantosTumores() == 3 && quantosOssos() == 2 && quantasPontas() >= 3;
			case "liso" -> quantosTumores() == 0 && quantosOssos() == 0 && quantasPontas() == 0;
			case "pontas" -> quantasPontas() >= 4;
			case "tumores=0" -> quantosTumores() == 0;
			case "tumores=1" -> quantosTumores() == 1;
			case "tumores=2" -> quantosTumores() == 2;
			case "tumores=3" -> quantosTumores() == 3;
			case "ossos=0" -> quantosOssos() == 0;
			case "ossos=1" -> quantosOssos() == 1;
			case "ossos=2" -> quantosOssos() == 2;
			case "grande" -> escala >= 1.05F;
			case "pequeno" -> escala <= 0.95F;
			default -> true;
		};
	}
}
