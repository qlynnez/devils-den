package com.devilsden.criaturas.nether.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * O QUE O UUID DECIDE NA CARA DE UM HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.3). A conta pura, sem classe do
 * cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine} a usa no servidor para achar o UUID de cada variante.
 * <p>
 * As chances (PROPOSTA, a pergunta 13.6 ao dono, a mesma régua do piglin): o chifre (a presa grande de cima) inteiro em 70% de cada lado,
 * senão o toco quebrado; o par de presas de baixo em 35%; as costelas expostas num flanco sorteado, de 0 a 3 (0: 40%, 1: 25%, 2: 20%,
 * 3: 15%); os espinhos de osso no lombo, de 0 a 3 (0: 45%, 1: 25%, 2: 18%, 3: 12%); o tumor na testa em 20% (o lado e o deslocamento
 * sorteados). Os ângulos de cada um: a mandíbula em repouso de 0,06 a 0,22 rad (a boca entreaberta, os dentes da frente aparecem), torta
 * (o zRot ±0,10) em 25%.
 */
public record AparenciaDoHoglin(int textura, boolean chifreEInteiro, boolean chifreDInteiro, boolean presasBaixas, int costelas,
		boolean costelasAEsquerda, int espinhos, int tumor, float tumorDz, float mandibulaRepouso, float mandibulaZ) {

	public static final int TEXTURAS = 8;
	public static final double P_CHIFRE_INTEIRO = 0.70;
	public static final double P_PRESAS_BAIXAS = 0.35;
	/** As chances de 0, 1, 2 e 3 costelas (a soma é 1). */
	public static final double[] P_COSTELAS = {0.40, 0.25, 0.20, 0.15};
	/** As chances de 0, 1, 2 e 3 espinhos (a soma é 1). */
	public static final double[] P_ESPINHOS = {0.45, 0.25, 0.18, 0.12};
	public static final double P_TUMOR = 0.20;
	public static final double P_TORTA = 0.25;
	/** Os cubos que todo hoglin desenha: o corpo, a crina, a cabeça, as 2 orelhas, as 4 pernas, a mandíbula e os 2 chifres (inteiros ou o
	 * toco). Os 2 planos: os dentes de baixo, um de cada lado. */
	public static final int CUBOS_FIXOS = 12;
	public static final int PLANOS_FIXOS = 2;
	/** O teto de vértices por hoglin (a correção 1 dos críticos): 21 cubos e 2 planos. */
	public static final int TETO_VERTICES = 512;
	/** O hoglin do jogo: 11 cubos. */
	public static final int VERTICES_DO_JOGO = 11 * 24;

	/** Os sais (únicos: o teste confere, junto com os do piglin). */
	public static final List<String> SAIS = List.of("hoglin/textura", "hoglin/chifre_e", "hoglin/chifre_d", "hoglin/presas_baixas",
			"hoglin/costelas", "hoglin/costelas_lado", "hoglin/espinhos", "hoglin/tumor", "hoglin/tumor_lado", "hoglin/tumor_dz",
			"hoglin/mandibula", "hoglin/torta", "hoglin/torta_lado");

	public static AparenciaDoHoglin de(UUID u) {
		boolean tumorSim = VariacaoDoNether.chance(u, "hoglin/tumor", P_TUMOR);
		int tumor = !tumorSim ? 0 : VariacaoDoNether.chance(u, "hoglin/tumor_lado", 0.5) ? 1 : 2;
		boolean torta = VariacaoDoNether.chance(u, "hoglin/torta", P_TORTA);
		float mz = !torta ? 0F : (VariacaoDoNether.chance(u, "hoglin/torta_lado", 0.5) ? 0.10F : -0.10F);
		return new AparenciaDoHoglin(
				VariacaoDoNether.indice(u, "hoglin/textura", TEXTURAS),
				VariacaoDoNether.chance(u, "hoglin/chifre_e", P_CHIFRE_INTEIRO),
				VariacaoDoNether.chance(u, "hoglin/chifre_d", P_CHIFRE_INTEIRO),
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
		return CUBOS_FIXOS + (presasBaixas ? 2 : 0) + costelas + espinhos + (tumor != 0 ? 1 : 0);
	}

	public int planos() {
		return PLANOS_FIXOS;
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida (quem mede é o {@code MedidorDoDesenho}). */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** Quantos chifres inteiros (0, 1 ou 2). */
	public int chifresInteiros() {
		return (chifreEInteiro ? 1 : 0) + (chifreDInteiro ? 1 : 0);
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + chifreEInteiro + chifreDInteiro + "/" + presasBaixas + "/" + costelas + (costelas > 0 ? costelasAEsquerda : "")
				+ "/" + espinhos + "/" + tumor + "/" + (mandibulaZ > 0 ? 1 : mandibulaZ < 0 ? -1 : 0);
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add(chifreEInteiro ? "chifre_e" : "chifre_e_quebrado");
		l.add(chifreDInteiro ? "chifre_d" : "chifre_d_quebrado");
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

	/** Os traços pedidos pelo {@code /dd tex vitrine} ("maximo", "minimo", "chifres=0", "presas", "costelas=3", "tumor"...)? */
	public boolean cumpre(String traco) {
		return switch (traco) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> cubos() == CUBOS_FIXOS;
			case "chifres=0" -> chifresInteiros() == 0;
			case "chifres=1" -> chifresInteiros() == 1;
			case "chifres=2" -> chifresInteiros() == 2;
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
