package com.devilsden.carros;

import java.util.SplittableRandom;

/**
 * AS PINTURAS DOS AVIÕES (M4A2a, 08/10/2026; o plano do M4A2, 3.3; o estudo dos tipos, 6): só cores e faixas, sem letra, número,
 * matrícula, bandeira nem emblema. A cor 1 é o corpo (a pintura, que o jogo tinge com a cor da seção); a cor 2 é o acento (a pintura 2
 * em VARIANTES: o casco tem a faixa das janelas ou a barriga larga, a deriva tem a inteira, a diagonal, a ponta ou a dividida em pé, a
 * nacele tem a carenagem; a variante 0 é sem a passada). Os esquemas: a companhia LOCAL (a cor 2 é a cor do ônibus da cidade, a
 * mesma do Pinturas), as NACIONAIS (o mundo escolhe 3 ou 4) e as INTERNACIONAIS (o mundo escolhe 5 ou 6), e o ARRENDADO (todo
 * branco). Tudo desbotado (o Pinturas.tom, uma vez por avião: as seções do mesmo avião têm a mesma cor). Proposta do agente.
 * <p>
 * Nada com cara de padrão (a crítica, 18): a asa é do cinza-alumínio em ASA_CINZA dos aviões (nos outros, da cor do corpo); a
 * barriga larga da cor 2 é uma variante, não uma regra; a barriga SUJA (os pontos escuros da parte de baixo da fuselagem e da nacele)
 * mora nas camadas 2 e 3 da ferrugem (lab/veiculos/_aviao.py, desgaste), e sai nos aviões com a ferrugem 2 ou 3 (80% dos D0
 * e D1: ferrugem; ⛑ 08/10/2026, a revisão do M4A2a: estava na pintura de toda seção, em 100% dos aviões). ⛑ 08/10/2026 (a
 * crítica, 22): o L4 do estudo (branco, com a cauda e a nacele laranja) lembrava de cara uma companhia real: saiu; as cores vivas dos esquemas são as desbotadas, e nenhum esquema usa duas cores vivas.
 */
public final class PinturasDeAviao {
	/** A classe do aeroporto (quem escolhe os esquemas). */
	public enum Classe {
		REGIONAL, INTERNACIONAL
	}

	/** As variantes da pintura 2 (o k do <tipo>_pintura2_<k>.png): o casco, a deriva e a nacele. */
	public static final int SEM = 0;
	public static final int FAIXA_DAS_JANELAS = 1;
	public static final int BARRIGA = 2;
	public static final int CAUDA_INTEIRA = 1;
	public static final int CAUDA_DIAGONAL = 2;
	public static final int CAUDA_PONTA = 3;
	public static final int CAUDA_DIVIDIDA = 4;
	public static final int NACELE_COR2 = 1;
	/**
	 * A cor do alumínio (a asa, a nacele de metal). ⛑ 08/10/2026, a revisão do desgaste: a FULIGEM (0x2E2C2A, a cor do queimado de
	 * antes: a pintura nesta cor com a ferrugem 3) saiu; o fogo é a ferrugem QUEIMADO com a cor queimada (os métodos ferrugem e queimada).
	 */
	public static final int ALUMINIO = 0xA9ABAD;
	/**
	 * A FERRUGEM DOS AVIÕES além das 3 dos veículos (⛑ 08/10/2026, o desgaste refeito; o dono viu as fotos do M4A2a, a ferrugem em
	 * manchas laranja grandes, e escolheu "Mais fina e menos"): de 1 a 3, o avião PARADO (D0 e D1), a pintura desbotada e suja com a
	 * ferrugem em pontos e escorridos (lab/veiculos/_aviao.py, desgaste); o DESTROÇO (D2 e D3), a corrosão pesada em manchas (o
	 * &lt;tipo&gt;_ferrugem_4.png: tons de cinza, em meia resolução); o QUEIMADO, a fuligem por cima da pintura desbotada pelo calor
	 * (queimada), sem laranja (o &lt;tipo&gt;_ferrugem_5.png: tons de cinza, em um quarto da resolução, com a regra dela desde a revisão
	 * do desgaste: o fogo sobe, das janelas, das portas, da coroa e da borda rasgada; _aviao.py, camada_do_queimado). O CarroRenderer
	 * tinge cada uma com a TINTA dela.
	 */
	public static final int DESTROCO = 4;
	public static final int QUEIMADO = 5;
	/**
	 * As tintas das camadas em tons de cinza: a ferrugem pesada (a 4) e a fuligem (a 5; ⛑ 08/10/2026, a revisão do desgaste: era
	 * 0x3E3C3A, e a borda da fuligem saía num degrau escuro por cima da cor queimada). As mesmas do _aviao.py: o AvioesBaseTest confere.
	 */
	public static final int TINTA_DO_DESTROCO = 0x9C5424;
	public static final int TINTA_DO_QUEIMADO = 0x56524E;
	/** O desbote do calor no queimado: a cor puxada QUEIMA para o CALOR (o _aviao.py, queimada, faz a mesma conta na prévia). */
	static final int CALOR = 0x5C564E;
	static final double QUEIMA = 0.75;
	/** A chance da asa cinza-alumínio (nos outros aviões, a asa tem a cor do corpo). */
	public static final double ASA_CINZA = 0.8;
	/** A chance de o arrendado aparecer (todo branco, a nacele cinza). */
	public static final double ARRENDADO = 0.08;

	/**
	 * Um esquema: o nome (para a contagem), a cor do corpo, a cor 2 (-1: a da cidade), a variante da deriva, a do casco e a da
	 * nacele (0: o corpo; 1: a cor 2; 2: o metal).
	 */
	public record Esquema(String nome, int corpo, int cor2, int cauda, int casco, int nacele) {
	}

	/** O que uma seção recebe: a cor, a cor 2 e a variante da pintura 2. */
	public record Pintura(int cor, int cor2, int variante) {
	}

	private static final int BRANCO = 0xD8D6CE;
	private static final int GELO = 0xCEC6B0;
	private static final int CINZA_CLARO = 0xB8B8B3;
	private static final int METAL = 0xA9ABAD;

	/** As companhias locais (a cor 2 é a da cidade: -1). */
	static final Esquema[] LOCAIS = {
		new Esquema("L1", BRANCO, -1, CAUDA_INTEIRA, FAIXA_DAS_JANELAS, 1),
		new Esquema("L2", BRANCO, -1, CAUDA_DIAGONAL, BARRIGA, 0),
		new Esquema("L3", GELO, -1, CAUDA_DIVIDIDA, FAIXA_DAS_JANELAS, 0),
		new Esquema("L4", CINZA_CLARO, -1, CAUDA_PONTA, SEM, 1),
		new Esquema("L5", BRANCO, -1, CAUDA_DIVIDIDA, BARRIGA, 2),
	};
	/** As nacionais (o mundo escolhe 3 ou 4). */
	static final Esquema[] NACIONAIS = {
		new Esquema("NA1", BRANCO, 0x2E4262, CAUDA_INTEIRA, SEM, 1),
		new Esquema("NA2", BRANCO, 0xB0652F, CAUDA_DIAGONAL, BARRIGA, 0),
		new Esquema("NA3", 0x3F5C80, BRANCO, CAUDA_PONTA, SEM, 0),
		new Esquema("NA4", BRANCO, 0x5A5D60, CAUDA_DIAGONAL, SEM, 1),
		new Esquema("NA5", BRANCO, 0x3C5646, CAUDA_DIVIDIDA, FAIXA_DAS_JANELAS, 1),
		new Esquema("NA6", BRANCO, 0x7A2A2C, CAUDA_DIVIDIDA, FAIXA_DAS_JANELAS, 0),
		new Esquema("NA7", GELO, 0x6E4A32, CAUDA_INTEIRA, BARRIGA, 0),
		new Esquema("NA8", METAL, 0x6884A0, CAUDA_INTEIRA, FAIXA_DAS_JANELAS, 2),
	};
	/**
	 * As internacionais (o mundo escolhe 5 ou 6). ⛑ 08/10/2026 (M4A2d; a crítica do M4A2, 22: o próprio critério nas pinturas): o IN3
	 * (branco, a barriga e a cauda inteira azul-marinho) lembrava de cara uma companhia real, e o IN12 (branco, a barriga, a cauda
	 * e a nacele marrons) a transportadora de encomendas: o IN3 passou a marfim com a faixa das janelas e a cauda diagonal, e o IN12 a
	 * branco com a faixa das janelas e a ponta da cauda marrons.
	 */
	static final Esquema[] INTERNACIONAIS = {
		new Esquema("IN1", BRANCO, 0x3F5C80, CAUDA_PONTA, SEM, 1),
		new Esquema("IN2", BRANCO, 0x8E3328, CAUDA_DIVIDIDA, SEM, 1),
		new Esquema("IN3", GELO, 0x2E4262, CAUDA_DIAGONAL, FAIXA_DAS_JANELAS, 2),
		new Esquema("IN4", CINZA_CLARO, 0x556B4A, CAUDA_INTEIRA, FAIXA_DAS_JANELAS, 2),
		new Esquema("IN5", BRANCO, 0xB0802E, CAUDA_DIAGONAL, BARRIGA, 0),
		new Esquema("IN6", 0x2E5A62, BRANCO, CAUDA_PONTA, BARRIGA, 0),
		new Esquema("IN7", BRANCO, 0x5E4870, CAUDA_DIVIDIDA, SEM, 1),
		new Esquema("IN8", METAL, 0xA65038, CAUDA_INTEIRA, FAIXA_DAS_JANELAS, 2),
		new Esquema("IN9", BRANCO, 0x4E8A80, CAUDA_DIAGONAL, FAIXA_DAS_JANELAS, 0),
		new Esquema("IN10", BRANCO, 0x2E2F31, CAUDA_PONTA, SEM, 1),
		new Esquema("IN11", GELO, 0x3C5646, CAUDA_DIAGONAL, BARRIGA, 0),
		new Esquema("IN12", BRANCO, 0x6E4A32, CAUDA_PONTA, FAIXA_DAS_JANELAS, 0),
	};

	/** As 12 internacionais, na ordem (a vitrine do internacional mostra todas: M4A2d). */
	public static java.util.List<Esquema> internacionais() {
		return java.util.List.of(INTERNACIONAIS);
	}
	/** O arrendado: todo branco, sem a pintura 2, a nacele cinza. */
	static final Esquema ARRENDADO_ESQUEMA = new Esquema("arrendado", BRANCO, METAL, SEM, SEM, 2);

	private PinturasDeAviao() {
	}

	/**
	 * O esquema de um avião: no aeroporto REGIONAL, a companhia local da cidade 55%, as nacionais 30%, o arrendado 8%, a local de
	 * outra cidade 7%; no INTERNACIONAL, as internacionais 50%, as nacionais 35%, o arrendado 8%, a local 7%. As nacionais e as
	 * internacionais do mundo saem da semente do mundo (3 ou 4, e 5 ou 6); a local, da cor da cidade (a do ônibus).
	 */
	public static Esquema escolher(Classe classe, long mundo, int corDaCidade, SplittableRandom q) {
		double v = q.nextDouble();
		boolean regional = classe == Classe.REGIONAL;
		if (v < ARRENDADO) {
			return ARRENDADO_ESQUEMA;
		}
		v -= ARRENDADO;
		double local = regional ? 0.55 : 0.07;
		double outraLocal = regional ? 0.07 : 0;
		double nacional = regional ? 0.30 : 0.35;
		if (v < local || v < local + outraLocal) {
			int cor = v < local ? corDaCidade : Pinturas.CIDADE[q.nextInt(Pinturas.CIDADE.length)];
			Esquema e = LOCAIS[q.nextInt(LOCAIS.length)];
			return new Esquema(e.nome(), e.corpo(), cor, e.cauda(), e.casco(), e.nacele());
		}
		v -= local + outraLocal;
		if (v < nacional) {
			return doMundo(NACIONAIS, mundo, 1, 3 + (int) (Math.abs(mundo % 2)), q);
		}
		return doMundo(INTERNACIONAIS, mundo, 2, 5 + (int) (Math.abs((mundo >> 3) % 2)), q);
	}

	/**
	 * O sal da escolha do mundo (as nacionais, 'lista' 1; as internacionais, 2): o da ficha e da pintura de cada seção
	 * (Montagem.SAL_FICHA, 0xCA77_0014: o plano, 6.4) com o índice da lista nos 32 bits de cima. ⛑ 08/10/2026, a revisão do M4A2a:
	 * eram dois sais à parte, 0x0A_C1 e 0x0A_C2, fora da faixa 0xCA77_00xx e da lista do doc 13.
	 */
	static long salDoMundo(int lista) {
		return Montagem.SAL_FICHA + ((long) lista << 32);
	}

	/** Um dos 'quantos' esquemas que o mundo escolheu da lista (a semente do mundo, misturada: nunca a crua). */
	private static Esquema doMundo(Esquema[] lista, long mundo, int indice, int quantos, SplittableRandom q) {
		SplittableRandom m = new SplittableRandom(mundo ^ (salDoMundo(indice) * 0x9E3779B97F4A7C15L));
		int[] ordem = new int[lista.length];
		for (int i = 0; i < ordem.length; i++) {
			ordem[i] = i;
		}
		for (int i = ordem.length - 1; i > 0; i--) {
			int j = m.nextInt(i + 1);
			int t = ordem[i];
			ordem[i] = ordem[j];
			ordem[j] = t;
		}
		return lista[ordem[q.nextInt(Math.min(quantos, lista.length))]];
	}

	/**
	 * As cores do avião, desbotadas uma vez (as seções do mesmo avião ficam iguais): {o corpo, a cor 2, a cor da asa}. A asa é do
	 * alumínio em ASA_CINZA (nos outros, do corpo). As cores vivas caem no tom mais desbotado em 60% das vezes (o Pinturas.tom já
	 * desbota e põe a poeira).
	 */
	public static int[] cores(Esquema e, SplittableRandom q) {
		int corpo = Pinturas.tom(e.corpo(), q);
		int cor2 = e.cor2() < 0 ? -1 : Pinturas.tom(e.cor2(), q);
		if (cor2 >= 0 && q.nextDouble() < 0.6) {
			cor2 = desbotar(cor2, 0.12);
		}
		int asa = q.nextDouble() < ASA_CINZA ? Pinturas.tom(ALUMINIO, q) : corpo;
		return new int[] {corpo, cor2, asa};
	}

	/** Puxa a cor para o cinza ('quanto' de 0 a 1). */
	static int desbotar(int cor, double quanto) {
		int r = (cor >> 16) & 255;
		int g = (cor >> 8) & 255;
		int b = cor & 255;
		int cinza = (r + g + b) / 3;
		r = (int) Math.round(r + (cinza - r) * quanto);
		g = (int) Math.round(g + (cinza - g) * quanto);
		b = (int) Math.round(b + (cinza - b) * quanto);
		return (r << 16) | (g << 8) | b;
	}

	/** A pintura de uma seção do avião (as cores de 'cores': {o corpo, a cor 2, a asa}). */
	public static Pintura daSecao(Esquema e, int[] cores, FamiliaDeAviao.Papel p) {
		int corpo = cores[0];
		int cor2 = cores[1] >= 0 ? cores[1] : corpo;
		boolean temCor2 = cores[1] >= 0;
		return switch (p) {
			case NARIZ, TONEL, TONEL_ASA, CAUDA -> new Pintura(corpo, cor2, temCor2 ? e.casco() : SEM);
			case DERIVA -> new Pintura(corpo, cor2, temCor2 ? e.cauda() : SEM);
			case MOTOR -> e.nacele() == 2 ? new Pintura(Pinturas.tom(ALUMINIO, new SplittableRandom(corpo)), cor2, SEM)
					: new Pintura(corpo, cor2, e.nacele() == 1 && temCor2 ? NACELE_COR2 : SEM);
			case ASA_INT, ASA_EXT, PROFUNDOR -> new Pintura(cores[2], cor2, SEM);
		};
	}

	/**
	 * A ferrugem do avião (o plano, 4.1, com o desgaste refeito de 08/10/2026): no inteiro e no avariado (D0 e D1), o parado, pouca
	 * 20%, média 40%, muita 40% (a muita também é de pontos: só os destroços têm a pesada); no partido (D2), a muita 30% e o DESTROCO
	 * 70%; no destroçado (D3), sempre o DESTROCO; com o fogo, o QUEIMADO. Proposta do agente. O sorteio gasta um número no D0, no D1 e
	 * no D2 (como antes: o vidro e o resto que vêm depois não mudam).
	 */
	public static int ferrugem(int grauDeDestruicao, boolean fogo, SplittableRandom q) {
		if (fogo) {
			return QUEIMADO;
		}
		if (grauDeDestruicao >= 3) {
			return DESTROCO;
		}
		double v = q.nextDouble();
		if (grauDeDestruicao == 2) {
			return v < 0.30 ? 3 : DESTROCO;
		}
		return v < 0.20 ? 1 : v < 0.60 ? 2 : 3;
	}

	/** A tinta com que o CarroRenderer pinta a camada do destroço ou a do queimado (pela ferrugem da ficha), em 0xRRGGBB. */
	public static int tinta(int ferrugem) {
		return ferrugem >= QUEIMADO ? TINTA_DO_QUEIMADO : TINTA_DO_DESTROCO;
	}

	/**
	 * A camada que o CarroRenderer desenha para a ferrugem da ficha: 0, nenhuma; de 1 a 3, o &lt;tipo&gt;_ferrugem_&lt;k&gt;.png; DESTROCO, a
	 * camada 4; QUEIMADO, a camada 5. A que o tipo não tem cai na de baixo: o queimado sem a 5 desenha a 4 (tingida com a fuligem pela
	 * tinta da ficha: sem laranja, mas com as manchas do destroço), e a 4 sem a camada 4 (ou a 5 sem nenhuma das duas) desenha a 3, a
	 * muita do parado (os pontos finos em vez da corrosão pesada; os outros veículos nunca recebem mais que 3).
	 */
	public static int camada(int ferrugem, boolean temDestroco, boolean temQueimado) {
		if (ferrugem <= 0) {
			return 0;
		}
		if (ferrugem >= QUEIMADO && temQueimado) {
			return QUEIMADO;
		}
		if (ferrugem >= DESTROCO && temDestroco) {
			return DESTROCO;
		}
		return Math.min(3, ferrugem);
	}

	/**
	 * A cor desbotada pelo calor (o queimado: a cor e a cor 2 de toda seção que o fogo pegou; por cima, a fuligem da camada 5): puxada
	 * QUEIMA (75%) para o CALOR, um cinza pardo escuro. Nenhum esquema sai laranja (o AvioesBaseTest confere).
	 */
	public static int queimada(int cor) {
		int r = (cor >> 16) & 255;
		int g = (cor >> 8) & 255;
		int b = cor & 255;
		r = (int) Math.round(r + (((CALOR >> 16) & 255) - r) * QUEIMA);
		g = (int) Math.round(g + (((CALOR >> 8) & 255) - g) * QUEIMA);
		b = (int) Math.round(b + ((CALOR & 255) - b) * QUEIMA);
		return (r << 16) | (g << 8) | b;
	}

	/** O vidro do avião: inteiro 20%, trincado 45%, sem 35% (como os de serviço); do partido em diante, sem em 70%. */
	public static int vidro(int grauDeDestruicao, SplittableRandom q) {
		double v = q.nextDouble();
		if (grauDeDestruicao >= 2) {
			return v < 0.70 ? 2 : v < 0.90 ? 1 : 0;
		}
		return v < 0.20 ? 0 : v < 0.65 ? 1 : 2;
	}

	/** Os pneus: com o pneu 45%, murcho (só o aro) 45%, sem as rodas 10%. */
	public static int rodas(SplittableRandom q) {
		double v = q.nextDouble();
		return v < 0.45 ? 0 : v < 0.90 ? 1 : 2;
	}
}
