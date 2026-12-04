package com.devilsden.criaturas.nether.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * O QUE O UUID DECIDE NA CARA DE UM HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.3; os chifres refeitos pela correção
 * 3 do crítico de arte, 04/12/2026). A conta pura, sem classe do cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine} a usa
 * no servidor para achar o UUID de cada variante.
 * <p>
 * As chances (PROPOSTA, a pergunta 13.6 ao dono, a mesma régua do piglin): cada chifre com os 3 segmentos (inteiro) em 55%, partido no meio
 * (2 segmentos) em 25% e só o toco (a base) em 20%; a curva dos chifres (o xRot de cada segmento, de −0,50, para trás e para cima, a +0,30,
 * para a frente, de chifrar), a abertura para fora (o zRot da base, de 0,25 a 0,65) e o tamanho (a escala, de 0,85 a 1,20); o par de presas
 * de baixo em 35%; as costelas expostas num flanco sorteado, de 0 a 3 (0: 40%, 1: 25%, 2: 20%, 3: 15%); os espinhos de osso no lombo, de 0
 * a 3 (0: 45%, 1: 25%, 2: 18%, 3: 12%); o tumor na testa em 20% (o lado e o deslocamento sorteados). A mandíbula em repouso de 0,06 a 0,22
 * rad (a boca entreaberta), torta (o zRot ±0,10) em 25%.
 */
public record AparenciaDoHoglin(int textura, int chifreE, int chifreD, float chifreCurva, float chifreAbertura, float chifreEscala,
		boolean presasBaixas, int costelas, boolean costelasAEsquerda, int espinhos, int tumor, float tumorDz, float mandibulaRepouso,
		float mandibulaZ) {

	public static final int TEXTURAS = 8;
	/** As chances de 1, 2 e 3 segmentos em cada chifre (o toco, o partido, o inteiro; a soma é 1). */
	public static final double[] P_CHIFRE_SEGMENTOS = {0.20, 0.25, 0.55};
	public static final float CURVA_MIN = -0.50F;
	public static final float CURVA_MAX = 0.30F;
	public static final float ABERTURA_MIN = 0.25F;
	public static final float ABERTURA_MAX = 0.65F;
	public static final float ESCALA_MIN = 0.85F;
	public static final float ESCALA_MAX = 1.20F;
	public static final double P_PRESAS_BAIXAS = 0.35;
	/** As chances de 0, 1, 2 e 3 costelas (a soma é 1). */
	public static final double[] P_COSTELAS = {0.40, 0.25, 0.20, 0.15};
	/** As chances de 0, 1, 2 e 3 espinhos (a soma é 1). */
	public static final double[] P_ESPINHOS = {0.45, 0.25, 0.18, 0.12};
	public static final double P_TUMOR = 0.20;
	public static final double P_TORTA = 0.25;
	/** Os cubos que todo hoglin desenha: o corpo, a crina, a cabeça, as 2 orelhas, as 4 pernas, a mandíbula e a fileira dos dentes de cima
	 * da frente. Os chifres somam de 2 (os 2 tocos) a 6. Os 6 planos: os dentes de baixo e os de cima dos lados (2 + 2) e os 2 do olho que
	 * brilha (a passada dos olhos). */
	public static final int CUBOS_FIXOS = 11;
	public static final int PLANOS_FIXOS = 6;
	/** O teto de vértices por hoglin (04/12/2026, os chifres em segmentos e os dentes de cima): 26 cubos e 6 planos. */
	public static final int TETO_VERTICES = 648;
	/** O mínimo: os 2 tocos e nenhuma parte opcional (13 cubos e 6 planos). */
	public static final int MINIMO_VERTICES = 336;
	/** O hoglin do jogo: 11 cubos. */
	public static final int VERTICES_DO_JOGO = 11 * 24;

	/** Os sais (únicos: o teste confere, junto com os do piglin). */
	public static final List<String> SAIS = List.of("hoglin/textura", "hoglin/chifre_e", "hoglin/chifre_d", "hoglin/chifre_curva",
			"hoglin/chifre_abertura", "hoglin/chifre_escala", "hoglin/presas_baixas", "hoglin/costelas", "hoglin/costelas_lado",
			"hoglin/espinhos", "hoglin/tumor", "hoglin/tumor_lado", "hoglin/tumor_dz", "hoglin/mandibula", "hoglin/torta",
			"hoglin/torta_lado");

	public static AparenciaDoHoglin de(UUID u) {
		boolean tumorSim = VariacaoDoNether.chance(u, "hoglin/tumor", P_TUMOR);
		int tumor = !tumorSim ? 0 : VariacaoDoNether.chance(u, "hoglin/tumor_lado", 0.5) ? 1 : 2;
		boolean torta = VariacaoDoNether.chance(u, "hoglin/torta", P_TORTA);
		float mz = !torta ? 0F : (VariacaoDoNether.chance(u, "hoglin/torta_lado", 0.5) ? 0.10F : -0.10F);
		return new AparenciaDoHoglin(
				VariacaoDoNether.indice(u, "hoglin/textura", TEXTURAS),
				1 + quantos(VariacaoDoNether.unidade(u, "hoglin/chifre_e"), P_CHIFRE_SEGMENTOS),
				1 + quantos(VariacaoDoNether.unidade(u, "hoglin/chifre_d"), P_CHIFRE_SEGMENTOS),
				VariacaoDoNether.faixa(u, "hoglin/chifre_curva", CURVA_MIN, CURVA_MAX),
				VariacaoDoNether.faixa(u, "hoglin/chifre_abertura", ABERTURA_MIN, ABERTURA_MAX),
				VariacaoDoNether.faixa(u, "hoglin/chifre_escala", ESCALA_MIN, ESCALA_MAX),
				VariacaoDoNether.chance(u, "hoglin/presas_baixas", P_PRESAS_BAIXAS),
				quantos(VariacaoDoNether.unidade(u, "hoglin/costelas"), P_COSTELAS),
				VariacaoDoNether.chance(u, "hoglin/costelas_lado", 0.5),
				quantos(VariacaoDoNether.unidade(u, "hoglin/espinhos"), P_ESPINHOS),
				tumor,
				VariacaoDoNether.faixa(u, "hoglin/tumor_dz", -2.5F, 2.5F),
				VariacaoDoNether.faixa(u, "hoglin/mandibula", 0.06F, 0.22F),
				mz);
	}

	/** O número sorteado pela tabela acumulada (0 a n−1). */
	static int quantos(double x, double[] p) {
		double soma = 0;
		for (int i = 0; i < p.length; i++) {
			soma += p[i];
			if (x < soma) {
				return i;
			}
		}
		return p.length - 1;
	}

	/** Os cubos desenhados (sem os planos). */
	public int cubos() {
		return CUBOS_FIXOS + chifreE + chifreD + (presasBaixas ? 2 : 0) + costelas + espinhos + (tumor != 0 ? 1 : 0);
	}

	public int planos() {
		return PLANOS_FIXOS;
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida (quem mede é o {@code MedidorDoDesenho}). */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** Quantos chifres inteiros, com os 3 segmentos (0, 1 ou 2). */
	public int chifresInteiros() {
		return (chifreE == 3 ? 1 : 0) + (chifreD == 3 ? 1 : 0);
	}

	/** A curva do segmento k (1 a 3) do chifre: a base curva menos, a ponta mais. */
	public float curvaDoSegmento(int k) {
		return chifreCurva * (k == 1 ? 0.4F : k == 2 ? 1.0F : 1.2F);
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + chifreE + chifreD + "/" + (chifreCurva < -0.1F ? "tras" : chifreCurva > 0.1F ? "frente" : "meio") + "/"
				+ presasBaixas + "/" + costelas + (costelas > 0 ? costelasAEsquerda : "")
				+ "/" + espinhos + "/" + tumor + "/" + (mandibulaZ > 0 ? 1 : mandibulaZ < 0 ? -1 : 0);
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add("chifre_e:" + chifreE);
		l.add("chifre_d:" + chifreD);
		if (presasBaixas) {
			l.add("presas_baixas");
		}
		if (costelas > 0) {
			l.add(String.format(Locale.ROOT, "costelas_%s:%d", costelasAEsquerda ? "e" : "d", costelas));
		}
		if (espinhos > 0) {
			l.add("espinhos:" + espinhos);
		}
		if (tumor != 0) {
			l.add(tumor == 1 ? "tumor_e" : "tumor_d");
		}
		if (mandibulaZ != 0F) {
			l.add("mandibula_torta");
		}
		return l;
	}

	/** Os traços pedidos pelo {@code /dd tex vitrine} ("maximo", "minimo", "chifres=0", "tocos", "curva=tras", "presas", "costelas=3",
	 * "tumor"...)? */
	public boolean cumpre(String traco) {
		return switch (traco) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> vertices() == MINIMO_VERTICES;
			case "chifres=0" -> chifresInteiros() == 0;
			case "chifres=1" -> chifresInteiros() == 1;
			case "chifres=2" -> chifresInteiros() == 2;
			case "tocos" -> chifreE == 1 && chifreD == 1;
			case "curva=tras" -> chifreCurva < -0.30F;
			case "curva=frente" -> chifreCurva > 0.15F;
			case "presas" -> presasBaixas;
			case "costelas" -> costelas > 0;
			case "costelas=3" -> costelas == 3;
			case "espinhos" -> espinhos > 0;
			case "espinhos=3" -> espinhos == 3;
			case "tumor" -> tumor != 0;
			case "torta" -> mandibulaZ != 0F;
			default -> true;
		};
	}
}
