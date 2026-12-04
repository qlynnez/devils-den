package com.devilsden.criaturas.nether.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * O QUE O UUID DECIDE NO CORPO DE UM WITHER SKELETON (a retexturização, 03/12/2026; a especificação 06, seção 4.4). A conta pura, sem classe
 * do cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine} a usa no servidor para achar o UUID de cada variante.
 * <p>
 * As chances (PROPOSTA; o dono pode mudar): o capuz de trapos 35%; o braço SEM a arma partido no cotovelo 30% (nunca o da arma: o lado se
 * decide no quadro pelo {@code getMainArm()}); as costelas quebradas para fora 0 (40%), 1 (35%) ou 2 (25%), cada uma num dos 4 lugares do
 * peito; a lasca do fêmur 25% (a perna sorteada); a mandíbula torta (o {@code zRot} ±0,10) 30%; os olhos de brasa em 1 de cada 3. Os
 * ângulos de cada um: a mandíbula em repouso de 0,04 a 0,16 rad; o antebraço partido pendurado de 0,45 a 1,05 rad para a frente e de 0,15 a
 * 0,45 rad para fora.
 */
public record AparenciaDoWither(int textura, boolean capuz, boolean bracoPartido, int costelas, int costela1, int costela2, boolean lasca,
		boolean lascaAEsquerda, float mandibulaRepouso, float mandibulaZ, boolean olhos, float partidoX, float partidoZ) {

	public static final int TEXTURAS = 8;
	public static final double P_CAPUZ = 0.35;
	public static final double P_PARTIDO = 0.30;
	public static final double P_COSTELA_0 = 0.40;
	public static final double P_COSTELA_1 = 0.35;
	public static final double P_LASCA = 0.25;
	public static final double P_TORTA = 0.30;
	public static final double P_OLHOS = 1.0 / 3.0;
	/** Os 4 lugares das costelas quebradas no peito: (x, y) no corpo, o y de cima para baixo. */
	public static final float[][] LUGARES_DAS_COSTELAS = {{2.0F, 3.5F}, {-2.0F, 3.5F}, {2.5F, 6.5F}, {-2.5F, 6.5F}};
	/** A mandíbula aberta no ataque ({@code isAggressive()}), e o tremor. */
	public static final float MANDIBULA_AGRESSIVO = 0.40F;
	public static final float MANDIBULA_MAX = 0.50F;
	/** Os cubos e os planos que todo wither desenha (a cabeça, o corpo, as 2 pernas, o braço da arma, o outro braço inteiro OU o partido,
	 * a mandíbula; os 2 planos dos dentes). O partido troca 1 cubo por 3. */
	public static final int CUBOS_FIXOS = 7;
	public static final int PLANOS_FIXOS = 2;
	/** O mínimo e o máximo pela conta (a especificação 06, 4.4: de 176 a 320). */
	public static final int MINIMO_VERTICES = 176;
	public static final int TETO_VERTICES = 320;
	/** Os olhos de brasa: a cabeça, a mandíbula e os 2 planos dos dentes, numa passada a mais. */
	public static final int VERTICES_DOS_OLHOS = 56;
	/** O wither do jogo: a cabeça, o chapéu, o corpo, os 2 braços e as 2 pernas = 7 cubos. */
	public static final int VERTICES_DO_JOGO = 7 * 24;

	/** Os sais (únicos: o teste confere). */
	public static final List<String> SAIS = List.of("wither/textura", "wither/capuz", "wither/partido", "wither/costelas", "wither/costela_1",
			"wither/costela_2", "wither/lasca", "wither/lasca_lado", "wither/mandibula", "wither/torta", "wither/torta_lado", "wither/olhos",
			"wither/partido_x", "wither/partido_z");

	public static AparenciaDoWither de(UUID u) {
		double c = VariacaoDoNether.unidade(u, "wither/costelas");
		int costelas = c < P_COSTELA_0 ? 0 : c < P_COSTELA_0 + P_COSTELA_1 ? 1 : 2;
		int c1 = VariacaoDoNether.indice(u, "wither/costela_1", 4);
		// a segunda num dos outros 3 lugares
		int c2 = (c1 + 1 + VariacaoDoNether.indice(u, "wither/costela_2", 3)) % 4;
		boolean torta = VariacaoDoNether.chance(u, "wither/torta", P_TORTA);
		float mz = !torta ? 0F : (VariacaoDoNether.chance(u, "wither/torta_lado", 0.5) ? 0.10F : -0.10F);
		return new AparenciaDoWither(
				VariacaoDoNether.indice(u, "wither/textura", TEXTURAS),
				VariacaoDoNether.chance(u, "wither/capuz", P_CAPUZ),
				VariacaoDoNether.chance(u, "wither/partido", P_PARTIDO),
				costelas, c1, c2,
				VariacaoDoNether.chance(u, "wither/lasca", P_LASCA),
				VariacaoDoNether.chance(u, "wither/lasca_lado", 0.5),
				VariacaoDoNether.faixa(u, "wither/mandibula", 0.04F, 0.16F),
				mz,
				VariacaoDoNether.chance(u, "wither/olhos", P_OLHOS),
				VariacaoDoNether.faixa(u, "wither/partido_x", 0.45F, 1.05F),
				VariacaoDoNether.faixa(u, "wither/partido_z", 0.15F, 0.45F));
	}

	/** Os cubos desenhados (sem os planos e sem a passada dos olhos). */
	public int cubos() {
		return CUBOS_FIXOS + (bracoPartido ? 2 : 0) + (capuz ? 1 : 0) + costelas + (lasca ? 1 : 0);
	}

	public int planos() {
		return PLANOS_FIXOS;
	}

	/** Os vértices montados por quadro no corpo (24 por cubo, 4 por plano): a conta, não a medida. */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** Os vértices com a passada dos olhos de brasa (a mais, no indivíduo sorteado). */
	public int verticesComOsOlhos() {
		return vertices() + (olhos ? VERTICES_DOS_OLHOS : 0);
	}

	/** A mandíbula: o repouso com a respiração lenta, ou aberta no ataque com o tremor (o alvo, antes da suavização). */
	public static float mandibula(boolean agressivo, float repouso, float t) {
		float m = agressivo ? MANDIBULA_AGRESSIVO + 0.06F * (float) Math.sin(t * 1.1F) : repouso + 0.02F * (float) Math.sin(t * 0.07F);
		return Math.max(0F, Math.min(MANDIBULA_MAX, m));
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		String cs = costelas == 0 ? "-" : costelas == 1 ? "" + costela1 : Math.min(costela1, costela2) + "" + Math.max(costela1, costela2);
		return textura + "/" + capuz + bracoPartido + "/" + cs + "/" + (lasca ? (lascaAEsquerda ? "e" : "d") : "-") + "/"
				+ Math.signum(mandibulaZ) + "/" + olhos;
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		if (capuz) {
			l.add("capuz");
		}
		if (bracoPartido) {
			l.add("braco_partido");
		}
		if (costelas > 0) {
			l.add("costelas:" + costelas);
		}
		if (lasca) {
			l.add(lascaAEsquerda ? "lasca_e" : "lasca_d");
		}
		if (mandibulaZ != 0F) {
			l.add("mandibula_torta");
		}
		if (olhos) {
			l.add("olhos");
		}
		return l;
	}

	/** Os traços pedidos pelo {@code /dd tex vitrine} ("maximo", "minimo", "olhos", "sem_olhos", "partido", "capuz"...). */
	public boolean cumpre(String traco) {
		return switch (traco.toLowerCase(Locale.ROOT)) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> vertices() == MINIMO_VERTICES;
			case "olhos" -> olhos;
			case "sem_olhos" -> !olhos;
			case "partido" -> bracoPartido;
			case "inteiro" -> !bracoPartido;
			case "capuz" -> capuz;
			case "sem_capuz" -> !capuz;
			case "costelas=0" -> costelas == 0;
			case "costelas=1" -> costelas == 1;
			case "costelas=2" -> costelas == 2;
			case "lasca" -> lasca;
			case "torta" -> mandibulaZ != 0F;
			default -> true;
		};
	}
}
