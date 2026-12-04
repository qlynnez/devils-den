package com.devilsden.criaturas.nether.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * O QUE O UUID DECIDE NA CARA DE UM PIGLIN (a retexturização, 03/12/2026; a especificação 06, seção 4.1). A conta pura, sem classe do
 * cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine} a usa no servidor para achar o UUID de cada variante.
 * <p>
 * As chances (PROPOSTA, a pergunta 13.6 ao dono): as presas, as duas 55%, uma quebrada 30%, nenhuma 15%; a orelha rasgada 30% de cada lado;
 * o tumor 25% (o lado sorteado); a estaca atravessada 15%; a ombreira 30% (no braço de fora da arma, decidido no quadro pelo
 * {@code getMainArm()}); a tanga 40%; as mangas 70%. Os ângulos de cada um: a mandíbula em repouso de 0,05 a 0,20 rad, torta (o zRot
 * ±0,12) em 25%; as sobrancelhas de −0,15 a +0,25 rad, cada lado à parte.
 * <p>
 * O BRUTO ({@link #deBruto}, o ajuste da crítica de arte de 03/12/2026): as mesmas contas e, por cima, a textura dele (as 4 da couraça, uma
 * por pele: a {@code 12 + textura / 3}), a mandíbula maior (a escala de 1,15 a 1,35, do indivíduo) e sempre uma peça que quebra a silhueta,
 * a estaca OU o tumor (quem não sorteou nenhuma das duas ganha a estaca em 55% e o tumor em 45%, o lado sorteado).
 */
public record AparenciaDoPiglin(int textura, Presas presas, boolean quebradaAEsquerda, boolean orelhaERasgada, boolean orelhaDRasgada,
		int tumor, float tumorDy, float tumorDz, boolean estaca, boolean estacaAEsquerda, boolean ombreira, boolean tanga, boolean mangas,
		float mandibulaRepouso, float mandibulaZ, float sobrancelhaE, float sobrancelhaD, boolean bruto, float escalaMandibula) {

	public static final int TEXTURAS = 12;
	/** As texturas do bruto (as 4 peles com a couraça): os arquivos {@code piglin_13} a {@code piglin_16}. */
	public static final int TEXTURAS_BRUTO = 4;
	public static final double P_BRUTO_ESTACA = 0.55;
	public static final double P_DUAS = 0.55;
	public static final double P_UMA_QUEBRADA = 0.30;
	public static final double P_ORELHA = 0.30;
	public static final double P_TUMOR = 0.25;
	public static final double P_ESTACA = 0.15;
	public static final double P_OMBREIRA = 0.30;
	public static final double P_TANGA = 0.40;
	public static final double P_MANGAS = 0.70;
	public static final double P_TORTA = 0.25;
	/** Os cubos e os planos que todo piglin desenha (a cabeça, o focinho, as 2 orelhas, a mandíbula, as 2 sobrancelhas, o corpo, a jaqueta, os
	 * 2 braços, as 2 pernas e as 2 calças; os 3 planos: os 2 dos dentes e a goela, desde o ajuste da crítica de arte). */
	public static final int CUBOS_FIXOS = 15;
	public static final int PLANOS_FIXOS = 3;
	/** O teto de vértices por piglin (a correção 1 dos críticos: 22 cubos e 4 planos; era 540 antes da goela). */
	public static final int TETO_VERTICES = 544;
	/** O piglin do jogo: 16 cubos. */
	public static final int VERTICES_DO_JOGO = 16 * 24;

	/** Os sais (únicos: o teste confere). */
	public static final List<String> SAIS = List.of("piglin/textura", "piglin/presas", "piglin/presa_lado", "piglin/orelha_e",
			"piglin/orelha_d", "piglin/tumor", "piglin/tumor_lado", "piglin/tumor_dy", "piglin/tumor_dz", "piglin/estaca",
			"piglin/estaca_lado", "piglin/ombreira", "piglin/tanga", "piglin/mangas", "piglin/mandibula", "piglin/torta",
			"piglin/torta_lado", "piglin/sobrancelha_e", "piglin/sobrancelha_d", "piglin/bruto_peca", "piglin/bruto_mandibula");

	public enum Presas {
		DUAS, UMA_QUEBRADA, NENHUMA
	}

	public static AparenciaDoPiglin de(UUID u) {
		double p = VariacaoDoNether.unidade(u, "piglin/presas");
		Presas presas = p < P_DUAS ? Presas.DUAS : p < P_DUAS + P_UMA_QUEBRADA ? Presas.UMA_QUEBRADA : Presas.NENHUMA;
		boolean tumorSim = VariacaoDoNether.chance(u, "piglin/tumor", P_TUMOR);
		int tumor = !tumorSim ? 0 : VariacaoDoNether.chance(u, "piglin/tumor_lado", 0.5) ? 1 : 2;
		boolean torta = VariacaoDoNether.chance(u, "piglin/torta", P_TORTA);
		float mz = !torta ? 0F : (VariacaoDoNether.chance(u, "piglin/torta_lado", 0.5) ? 0.12F : -0.12F);
		return new AparenciaDoPiglin(
				VariacaoDoNether.indice(u, "piglin/textura", TEXTURAS),
				presas,
				VariacaoDoNether.chance(u, "piglin/presa_lado", 0.5),
				VariacaoDoNether.chance(u, "piglin/orelha_e", P_ORELHA),
				VariacaoDoNether.chance(u, "piglin/orelha_d", P_ORELHA),
				tumor,
				VariacaoDoNether.faixa(u, "piglin/tumor_dy", -1.5F, 1.5F),
				VariacaoDoNether.faixa(u, "piglin/tumor_dz", -2.0F, 2.0F),
				VariacaoDoNether.chance(u, "piglin/estaca", P_ESTACA),
				VariacaoDoNether.chance(u, "piglin/estaca_lado", 0.5),
				VariacaoDoNether.chance(u, "piglin/ombreira", P_OMBREIRA),
				VariacaoDoNether.chance(u, "piglin/tanga", P_TANGA),
				VariacaoDoNether.chance(u, "piglin/mangas", P_MANGAS),
				VariacaoDoNether.faixa(u, "piglin/mandibula", 0.05F, 0.20F),
				mz,
				VariacaoDoNether.faixa(u, "piglin/sobrancelha_e", -0.15F, 0.25F),
				VariacaoDoNether.faixa(u, "piglin/sobrancelha_d", -0.15F, 0.25F),
				false, 1F);
	}

	/** O bruto: as contas do piglin e, por cima, a mandíbula maior e sempre a estaca ou o tumor (o lado e a posição sorteados). */
	public static AparenciaDoPiglin deBruto(UUID u) {
		AparenciaDoPiglin a = de(u);
		boolean estaca = a.estaca;
		int tumor = a.tumor;
		if (!estaca && tumor == 0) {
			if (VariacaoDoNether.chance(u, "piglin/bruto_peca", P_BRUTO_ESTACA)) {
				estaca = true;
			} else {
				tumor = VariacaoDoNether.chance(u, "piglin/tumor_lado", 0.5) ? 1 : 2;
			}
		}
		return new AparenciaDoPiglin(a.textura, a.presas, a.quebradaAEsquerda, a.orelhaERasgada, a.orelhaDRasgada, tumor, a.tumorDy, a.tumorDz,
				estaca, a.estacaAEsquerda, a.ombreira, a.tanga, a.mangas, a.mandibulaRepouso, a.mandibulaZ, a.sobrancelhaE, a.sobrancelhaD, true,
				VariacaoDoNether.faixa(u, "piglin/bruto_mandibula", 1.15F, 1.35F));
	}

	/** O índice do arquivo da textura (de 0): o piglin, a {@code textura}; o bruto, a couraça da mesma pele ({@code 12 + textura / 3}). */
	public int arquivo() {
		return bruto ? TEXTURAS + textura / 3 : textura;
	}

	/** Os cubos desenhados (sem os planos). */
	public int cubos() {
		return CUBOS_FIXOS + (presas == Presas.NENHUMA ? 0 : 2) + (tumor != 0 ? 1 : 0) + (estaca ? 1 : 0) + (ombreira ? 1 : 0) + (mangas ? 2 : 0);
	}

	public int planos() {
		return PLANOS_FIXOS + (tanga ? 1 : 0);
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida (quem mede é o {@code MedidorDoDesenho}). */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + presas + "/" + orelhaERasgada + orelhaDRasgada + "/" + tumor + "/" + estaca + ombreira + tanga + mangas;
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add("presas:" + presas.name().toLowerCase(java.util.Locale.ROOT));
		if (orelhaERasgada) {
			l.add("orelha_e_rasgada");
		}
		if (orelhaDRasgada) {
			l.add("orelha_d_rasgada");
		}
		if (tumor != 0) {
			l.add(tumor == 1 ? "tumor_e" : "tumor_d");
		}
		if (estaca) {
			l.add("estaca");
		}
		if (ombreira) {
			l.add("ombreira");
		}
		if (tanga) {
			l.add("tanga");
		}
		if (mangas) {
			l.add("mangas");
		}
		if (mandibulaZ != 0F) {
			l.add("mandibula_torta");
		}
		if (bruto) {
			l.add(String.format(java.util.Locale.ROOT, "bruto:mandibula_x%.2f", escalaMandibula));
		}
		return l;
	}

	/** Os traços pedidos pelo {@code /dd tex vitrine} ("maximo", "minimo", "presas=0", "presas=1", "presas=2", "tumor"...)? */
	public boolean cumpre(String traco) {
		return switch (traco) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> cubos() == CUBOS_FIXOS && planos() == PLANOS_FIXOS;
			case "presas=0" -> presas == Presas.NENHUMA;
			case "presas=1" -> presas == Presas.UMA_QUEBRADA;
			case "presas=2" -> presas == Presas.DUAS;
			case "tumor" -> tumor != 0;
			case "estaca" -> estaca;
			case "ombreira" -> ombreira;
			case "tanga" -> tanga;
			case "sem_mangas" -> !mangas;
			case "orelhas" -> orelhaERasgada && orelhaDRasgada;
			case "torta" -> mandibulaZ != 0F;
			default -> true;
		};
	}
}
