package com.devilsden.criaturas.corpo;

import java.util.ArrayList;
import java.util.List;

/**
 * Os NOMES DOS OSSOS da criatura: o contrato da V0 (19/11/2026) com a V1 (o corpo: a biblioteca de peças em {@code .bbmodel}), a V2 (o
 * fenótipo: liga, desliga e escala as partes) e a V3 (as ações: animam os mesmos ossos).
 * <p>
 * Cada nome é ÚNICO na árvore inteira: o {@code PartDefinition.addOrReplaceChild} troca em silêncio o filho de mesmo nome, e a animação
 * acha o osso pelo nome em qualquer galho e pula o que falta (o plano da Alpha, 2.1 "O modelo"). São os 44 ossos e os 47 caroços do corpo do
 * Trailer 3 ({@code assets/devilsden_criaturas/models/criatura/corpo_trailer.bbmodel}, da V1, conferido pelo {@code OssosTest}). Os alvos do
 * IK ({@code alvo_*}) não vão ao jogo.
 * <p>
 * Lado: {@code _e} é a esquerda da criatura, {@code _d} a direita.
 */
public final class Ossos {
	public static final String RAIZ = "raiz";
	public static final String QUADRIL = "quadril";
	public static final String TRONCO_A = "tronco_a";
	public static final String TRONCO_B = "tronco_b";
	public static final String PESCOCO_A = "pescoco_a";
	public static final String PESCOCO_B = "pescoco_b";
	public static final String CABECA = "cabeca";
	public static final String MANDIBULA = "mandibula";

	/** As pernas: a coxa, a canela e o pé de cada lado. */
	public static final List<String> PERNAS = List.of("coxa_e", "canela_e", "pe_e", "coxa_d", "canela_d", "pe_d");

	/** Os encaixes dos braços (o par a e o par b no tronco, o par c no meio), na ordem do trailer. */
	public static final List<String> ENCAIXES = List.of("a_e", "a_d", "b_e", "b_d", "c_d", "c_e");

	/** Os brotos (o broto 2 é filho do broto 1) e os caroços (os blocos que mudam com a forma). */
	public static final int BROTOS = 2;
	public static final int CAROCOS = 47;

	private Ossos() {
	}

	/** Quantos ossos tem o braço do encaixe, sem a mão: os pares a e b têm 4; o par c, 3. */
	public static int ossosDoBraco(String encaixe) {
		return encaixe.startsWith("c") ? 3 : 4;
	}

	/** O osso {@code n} (de 1 em diante) do braço do encaixe. */
	public static String braco(String encaixe, int n) {
		return "braco_" + encaixe + "_" + n;
	}

	public static String mao(String encaixe) {
		return "mao_" + encaixe;
	}

	public static String broto(int n) {
		return "broto_" + n;
	}

	public static String caroco(int n) {
		return "caroco_" + n;
	}

	/** Os 44 ossos (sem os caroços). */
	public static List<String> ossos() {
		List<String> l = new ArrayList<>(List.of(RAIZ, QUADRIL, TRONCO_A, TRONCO_B, PESCOCO_A, PESCOCO_B, CABECA, MANDIBULA));
		l.addAll(PERNAS);
		for (int n = 1; n <= BROTOS; n++) {
			l.add(broto(n));
		}
		for (String encaixe : ENCAIXES) {
			for (int n = 1; n <= ossosDoBraco(encaixe); n++) {
				l.add(braco(encaixe, n));
			}
			l.add(mao(encaixe));
		}
		return l;
	}

	/** Todos os nomes: os 44 ossos e os 47 caroços (91 partes). */
	public static List<String> todos() {
		List<String> l = ossos();
		for (int n = 1; n <= CAROCOS; n++) {
			l.add(caroco(n));
		}
		return l;
	}
}
