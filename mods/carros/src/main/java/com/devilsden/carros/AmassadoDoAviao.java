package com.devilsden.carros;

import java.util.Map;

/**
 * OS AMASSADOS DO AVIÃO (M4A2a, 08/10/2026; o plano do M4A2, 4.2): o mesmo Amassado de 3 bits por zona (a ficha guarda num int), com as
 * formas de cada zona pelo PAPEL da seção. Os índices moram aqui e no FORMAS_AVIAO do lab/amassados.py (os grupos do .bbmodel:
 * "<pai>__<zona>_<índice>"); o AvioesBaseTest lê a tabela do Python e trava os dois. A forma 0 é sempre a normal. As formas que
 * preparam a destruição (a RUPTURA das pontas da fuselagem, a coroa queimada, a raiz rasgada da asa solta, a ponta arrancada, o
 * radome arrancado, o cone de cauda arrancado) são as que a montagem do avião partido e do destroçado escolhe; as outras, o desgaste.
 * Proposta do agente.
 * <p>
 * As ZONAS no avião (o espaço de cada seção): a frente e a traseira são as pontas da seção (a ponta que encosta na vizinha, ou o
 * radome, o cone de cauda, o bordo de ataque, a superfície que se mexe); o teto, a coroa (a de cima da fuselagem, o topo da deriva,
 * o pilone); os lados, os do casco e, na peça plana (a asa esquerda), o lado_e é a PONTA (o -x da peça) e o lado_d, a RAIZ.
 */
public final class AmassadoDoAviao {
	// a fuselagem (os tonéis e o tonel da asa); o nariz e a cauda usam as mesmas nas zonas em que têm
	public static final int RUPTURA = 1;
	public static final int AFUNDADO = 1;
	public static final int SEM_COROA = 2;
	public static final int MOSSA = 1;
	public static final int RASPADO = 2;
	// o nariz, a frente
	public static final int RADOME_RACHADO = 1;
	public static final int RADOME_ARRANCADO = 2;
	public static final int CABINE_ESTOURADA = 3;
	// a cauda, a traseira
	public static final int CONE_ARRANCADO = 1;
	public static final int TOQUE_DE_CAUDA = 2;
	// a deriva
	public static final int BORDO_AMASSADO = 1;
	public static final int LEME_CAIDO = 1;
	public static final int TOPO_PARTIDO = 1;
	// as asas e o profundor
	public static final int FLAP_PENDURADO = 1;
	public static final int FLAP_FALTANDO = 2;
	/** O flap pendurado da peça do lado direito (a esquerda girada 180 graus: o "avesso" pende para o +y dela; a crítica, 11). */
	public static final int FLAP_PENDURADO_AVESSO = 3;
	public static final int PONTA_ARRANCADA = 1;
	public static final int PONTA_TORTA = 2;
	public static final int RAIZ_RASGADA = 1;
	// o motor
	public static final int BOCAL_AMASSADO = 1;
	public static final int ESCAPE_AMASSADO = 1;
	public static final int PILONE_TORTO = 1;
	public static final int CARENAGEM_ABERTA = 1;
	public static final int CARENAGEM_FALTANDO = 2;

	/** Os nomes das formas de cada zona (frente, traseira, teto, lado_e, lado_d), por papel: os do FORMAS_AVIAO do lab/amassados.py. */
	private static final Map<String, String[][]> NOMES = Map.of(
			"fuselagem", new String[][] {{"normal", "ruptura"}, {"normal", "ruptura"}, {"normal", "afundado", "sem_coroa"}, {"normal", "mossa", "raspado"},
				{"normal", "mossa", "raspado"}},
			"nariz", new String[][] {{"normal", "radome_rachado", "radome_arrancado", "cabine_estourada"}, {"normal", "ruptura"},
				{"normal", "afundado", "sem_coroa"}, {"normal"}, {"normal"}},
			"cauda", new String[][] {{"normal", "ruptura"}, {"normal", "cone_arrancado", "toque_de_cauda"}, {"normal"}, {"normal", "mossa", "raspado"},
				{"normal", "mossa", "raspado"}},
			"deriva", new String[][] {{"normal", "bordo_amassado"}, {"normal", "leme_caido"}, {"normal", "topo_partido"}, {"normal"}, {"normal"}},
			"asa_int", new String[][] {{"normal", "bordo_amassado"}, {"normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"},
				{"normal"}, {"normal", "ruptura"}, {"normal", "raiz_rasgada"}},
			"asa_ext", new String[][] {{"normal", "bordo_amassado"}, {"normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"},
				{"normal"}, {"normal", "ponta_arrancada", "ponta_torta"}, {"normal", "ruptura"}},
			"profundor", new String[][] {{"normal", "bordo_amassado"}, {"normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"},
				{"normal"}, {"normal", "ponta_arrancada", "ponta_torta"}, {"normal", "raiz_rasgada"}},
			"motor", new String[][] {{"normal", "bocal_amassado"}, {"normal", "escape_amassado"}, {"normal", "pilone_torto"},
				{"normal", "carenagem_aberta", "carenagem_faltando"}, {"normal", "carenagem_aberta", "carenagem_faltando"}});

	private AmassadoDoAviao() {
	}

	/** A chave das formas do papel (a do FORMAS_AVIAO: os tonéis e o tonel da asa são a "fuselagem"). */
	public static String chave(FamiliaDeAviao.Papel p) {
		return switch (p) {
			case NARIZ -> "nariz";
			case TONEL, TONEL_ASA -> "fuselagem";
			case CAUDA -> "cauda";
			case DERIVA -> "deriva";
			case PROFUNDOR -> "profundor";
			case ASA_INT -> "asa_int";
			case ASA_EXT -> "asa_ext";
			case MOTOR -> "motor";
		};
	}

	/** Os nomes das formas da zona, pelo papel (a forma 0 é a normal). */
	public static String[] nomes(String chave, Amassado.Zona z) {
		return NOMES.get(chave)[z.ordinal()].clone();
	}

	/** As chaves que a tabela tem. */
	public static java.util.Set<String> chaves() {
		return NOMES.keySet();
	}

	/** O índice da forma pelo nome na zona do papel (-1 se não tem). */
	public static int indice(FamiliaDeAviao.Papel p, Amassado.Zona z, String forma) {
		String[] n = NOMES.get(chave(p))[z.ordinal()];
		for (int i = 0; i < n.length; i++) {
			if (n[i].equals(forma)) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * O flap pendurado do lado (a crítica, 11): a peça plana do lado direito (lado > 0) é a esquerda girada 180 graus, e o flap
	 * pendurado dela penderia para cima; ela leva o "avesso".
	 */
	public static int flapPendurado(int lado) {
		return lado > 0 ? FLAP_PENDURADO_AVESSO : FLAP_PENDURADO;
	}

	/**
	 * A ponta rasgada na zona da ponta da seção (a ruptura da fuselagem; na asa e no profundor, a raiz rasgada ou a ruptura da
	 * junta; nas que não têm, a normal). 'frente': a ponta de -z da seção (a da frente).
	 */
	public static int ruptura(FamiliaDeAviao.Papel p, boolean frente) {
		return switch (p) {
			case TONEL, TONEL_ASA -> RUPTURA;
			case NARIZ -> frente ? 0 : RUPTURA;
			case CAUDA -> frente ? RUPTURA : 0;
			default -> 0;
		};
	}
}
