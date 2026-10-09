package com.devilsden.carros;

import java.util.SplittableRandom;
import java.util.function.Function;

import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * O ACABAMENTO DO INTERMUNICIPAL (M4A2b, 08/10/2026; o pedido do dono: os voos de até uma hora, o "teco-teco", com as cores e os
 * modelos variados, a ferrugem, os amassados e a destruição): o que a Montagem não liga sozinha nas famílias teco_teco, bimotor e
 * turboelice_regional (FamiliasIntermunicipais). Quem põe um avião destas famílias no mundo (a vitrine, a parte e2) usa o
 * {@link #acabamento}: a pintura (as PARTICULARES no teco-teco e no bimotor; as das companhias no turbo-hélice, PinturasDeAviao), a
 * ferrugem e o vidro pelo grau de destruição, as rodas, e o que varia de avião para avião, sempre por chance (nada com cara de
 * padrão): a hélice inteira, torta ou que falta (cada motor a sua), a porta aberta, a carenagem das rodas do teco-teco, os tanques
 * das pontas do bimotor, a lona rasgada da asa do teco-teco e a escada embutida do turbo-hélice. As formas da destruição de cada cena
 * (a ruptura, o nariz no chão) a cena põe por cima ({@link #com}). Proposta do agente.
 * <p>
 * A HÉLICE (lab/veiculos/_intermunicipal.py): nos MOTORES, ela mora no grupo "porta_direita" (a "porta que falta" é a hélice que
 * falta) e a torta é a forma "bocal_amassado" da frente; no teco-teco, a torta é a forma "radome_rachado" da frente da cabine e a que
 * falta é a "radome_arrancado" (o capô arrancado, o motor à mostra). A ESCADA do turbo-hélice: a porta de trás que falta (a da
 * esquerda) e o acessório "escada" (a porta deitada até o chão).
 */
public final class Intermunicipais {
	/** As famílias (os ids). */
	public static final String TECO_TECO = "teco_teco";
	public static final String BIMOTOR = "bimotor";
	public static final String TURBOELICE = "turboelice_regional";
	/** Os "comprimentos" do teco-teco: o modelo (o triciclo e a bequilha). */
	public static final int TRICICLO = 1;
	public static final int BEQUILHA = 2;

	/** Os padrões das pinturas particulares (a variante da pintura 2 de cada tipo sai deles: variante). */
	public enum Padrao {
		FAIXA, BARRIGA, CAPO, DERIVA
	}

	/** Uma pintura particular: o nome (P1 a P12, para a contagem), a cor do corpo, a cor 2, o padrão e se é só da bequilha. */
	public record Particular(String nome, int corpo, int cor2, Padrao padrao, boolean soBequilha) {
	}

	private static final int BRANCO = 0xD8D6CE;
	private static final int GELO = 0xCEC6B0;
	/** O amarelo dos teco-tecos de bequilha (o plano, 3.3: o amarelo-teco 0xC8A23A, só na bequilha). */
	static final int AMARELO_TECO = 0xC8A23A;

	/**
	 * As 12 PARTICULARES (o plano do M4A2, 3.3; o teco-teco e o bimotor): o branco com a faixa (P1 a P7, 55%), o colorido (P8 a P10,
	 * 30%), o amarelo-teco só na bequilha (P11, 10%) e o metal sem tinta (P12, 5%). Só cores e faixas, sem letra, número nem matrícula;
	 * a cor 2 sempre escura ou desbotada.
	 */
	static final Particular[] PARTICULARES = {
		new Particular("P1", BRANCO, 0x2E4262, Padrao.FAIXA, false),
		new Particular("P2", BRANCO, 0x8E3328, Padrao.FAIXA, false),
		new Particular("P3", BRANCO, 0x3C5646, Padrao.BARRIGA, false),
		new Particular("P4", BRANCO, 0x6E4A32, Padrao.FAIXA, false),
		new Particular("P5", GELO, 0x6884A0, Padrao.CAPO, false),
		new Particular("P6", BRANCO, 0x2E2F31, Padrao.DERIVA, false),
		new Particular("P7", BRANCO, 0x7A2A2C, Padrao.BARRIGA, false),
		new Particular("P8", 0x9A4A3A, BRANCO, Padrao.FAIXA, false),
		new Particular("P9", 0x4E6B52, GELO, Padrao.BARRIGA, false),
		new Particular("P10", 0x3F5C80, BRANCO, Padrao.CAPO, false),
		new Particular("P11", AMARELO_TECO, 0x2E2F31, Padrao.FAIXA, true),
		new Particular("P12", PinturasDeAviao.ALUMINIO, 0x2E4262, Padrao.FAIXA, false),
	};
	/** O peso de cada grupo das particulares: o branco com a faixa, o colorido, o amarelo-teco e o metal. */
	static final double[] GRUPOS = {0.55, 0.30, 0.10, 0.05};

	/** A chance da carenagem das rodas do teco-teco (a polaina). */
	static final double POLAINA = 0.45;
	/** A chance dos tanques das pontas do bimotor. */
	static final double TANQUES = 0.30;
	/** A chance da porta aberta (o teco-teco e o bimotor: a da esquerda; ela falta em PORTA_FALTA). */
	static final double PORTA_ABERTA = 0.22;
	static final double PORTA_FALTA = 0.05;
	/** A chance da escada embutida do turbo-hélice no chão (a porta de trás aberta), do parado (D0 e D1). */
	static final double ESCADA = 0.45;
	/** A lona rasgada da asa do teco-teco, por grau de destruição (D0 a D3). */
	static final double[] LONA_RASGADA = {0.08, 0.25, 0.5, 0.6};
	/** A hélice, por grau de destruição (D0 a D3): {inteira, torta} (o resto: falta). */
	static final double[][] HELICE = {{0.80, 0.12}, {0.55, 0.30}, {0.25, 0.45}, {0.10, 0.40}};

	private Intermunicipais() {
	}

	/** A pintura particular pelo nome (P1 a P12), ou null. */
	public static Particular particular(String nome) {
		for (Particular p : PARTICULARES) {
			if (p.nome().equals(nome)) {
				return p;
			}
		}
		return null;
	}

	/** A família é uma do intermunicipal? */
	public static boolean daFamilia(FamiliaDeAviao f) {
		return f != null && (TECO_TECO.equals(f.id()) || BIMOTOR.equals(f.id()) || TURBOELICE.equals(f.id()));
	}

	/**
	 * A pintura particular de um teco-teco ou de um bimotor: o branco com a faixa 55%, o colorido 30%, o amarelo-teco 10% (só na
	 * bequilha: nos outros, o peso dele vai para os demais) e o metal 5%; dentro do grupo, uma das pinturas.
	 */
	public static Particular escolherParticular(boolean bequilha, SplittableRandom q) {
		double[] pesos = GRUPOS.clone();
		if (!bequilha) {
			pesos[2] = 0;
		}
		double soma = pesos[0] + pesos[1] + pesos[2] + pesos[3];
		double v = q.nextDouble() * soma;
		int g = 0;
		while (g < 3 && v >= pesos[g]) {
			v -= pesos[g];
			g++;
		}
		int[][] doGrupo = {{0, 7}, {7, 10}, {10, 11}, {11, 12}};
		int i = doGrupo[g][0] + q.nextInt(doGrupo[g][1] - doGrupo[g][0]);
		return PARTICULARES[i];
	}

	/**
	 * A VARIANTE da pintura 2 de cada tipo pelo padrão da particular (os PNG de cada tipo: lab/veiculos/_intermunicipal.py): a cabine 1 a
	 * faixa, 2 a barriga, 3 o capô (o nariz no bimotor); a asa 1 as pontas, 2 a faixa do bordo; a cauda 1 a faixa, 2 a barriga, 3 a
	 * deriva, 4 as pontas; o motor do bimotor 1 o capô. 'q' sorteia o que é de chance (as pontas da asa na faixa, o capô do motor).
	 */
	public static int variante(Padrao p, Papel papel, SplittableRandom q) {
		return switch (papel) {
			case NARIZ -> switch (p) {
				case FAIXA -> 1;
				case BARRIGA -> 2;
				case CAPO -> 3;
				case DERIVA -> q.nextDouble() < 0.5 ? 1 : 0;
			};
			case CAUDA -> switch (p) {
				case FAIXA -> 1;
				case BARRIGA -> 2;
				case DERIVA -> 3;
				case CAPO -> 4;
			};
			case TONEL_ASA -> switch (p) {
				case CAPO -> 1;
				case FAIXA -> q.nextDouble() < 0.4 ? 1 : 0;
				case BARRIGA -> q.nextDouble() < 0.3 ? 2 : 0;
				case DERIVA -> 0;
			};
			case MOTOR -> p == Padrao.BARRIGA ? 0 : q.nextDouble() < 0.6 ? 1 : 0;
			default -> 0;
		};
	}

	/** A forma pelo nome na zona do papel, somada ao amassado (a que o papel não tem: o amassado fica). */
	public static int com(int amassado, Papel p, Amassado.Zona z, String forma) {
		int i = AmassadoDoAviao.indice(p, z, forma);
		return i <= 0 ? amassado : Amassado.com(amassado, z, i);
	}

	/**
	 * O ACABAMENTO de cada seção de um avião destas famílias ('n': o comprimento; 'grau': o de destruição, de 0 a 3; 'fogo': o
	 * queimado), pela semente do avião: a pintura (as particulares; as companhias no turbo-hélice, pela classe do aeroporto, a cor da
	 * cidade e a semente do mundo), a ferrugem (PinturasDeAviao.ferrugem; os motores e os tonéis do turbo-hélice em g ± 1 em 30%, só
	 * entre 1 e 3), o vidro, as rodas, a hélice de cada motor, a porta, a polaina, os tanques, a lona rasgada e a escada. As formas da
	 * cena vão por cima (a cena soma: com).
	 */
	public static Function<Montagem.Parte, Montagem.Acabamento> acabamento(FamiliaDeAviao f, int n, long semente, int grau, boolean fogo,
			PinturasDeAviao.Classe classe, int corDaCidade, long mundo) {
		return acabamento(f, n, semente, grau, fogo, classe, corDaCidade, mundo, null);
	}

	/** O mesmo, com a pintura particular dada ('particular': null, a do sorteio; a vitrine mostra as pinturas de propósito). */
	public static Function<Montagem.Parte, Montagem.Acabamento> acabamento(FamiliaDeAviao f, int n, long semente, int grau, boolean fogo,
			PinturasDeAviao.Classe classe, int corDaCidade, long mundo, Particular forcada) {
		SplittableRandom q = new SplittableRandom(semente ^ 0x1A7E_2026_0B0BL);
		boolean turbo = TURBOELICE.equals(f.id());
		int g = Math.max(0, Math.min(3, grau));
		int[] cores;
		PinturasDeAviao.Esquema esquema = null;
		Particular particular = null;
		if (turbo) {
			esquema = PinturasDeAviao.escolher(classe, mundo, corDaCidade, q);
			cores = PinturasDeAviao.cores(esquema, q);
		} else {
			particular = escolherParticular(TECO_TECO.equals(f.id()) && n == BEQUILHA, q);
			if (forcada != null) {
				particular = forcada;
			}
			int corpo = Pinturas.tom(particular.corpo(), q);
			int cor2 = Pinturas.tom(particular.cor2(), q);
			if (q.nextDouble() < 0.6) {
				cor2 = PinturasDeAviao.desbotar(cor2, 0.12);
			}
			// a asa da cor do corpo (os pequenos são pintados inteiros)
			cores = new int[] {corpo, cor2, corpo};
		}
		int ferrugem = PinturasDeAviao.ferrugem(g, fogo, q);
		int vidro = PinturasDeAviao.vidro(g, q);
		int rodas = g >= 2 ? 2 : PinturasDeAviao.rodas(q);
		boolean polaina = q.nextDouble() < POLAINA;
		boolean tanques = q.nextDouble() < TANQUES;
		double vp = q.nextDouble();
		int portaAberta = g <= 1 && vp < PORTA_ABERTA ? 0 : -1;
		int portaFalta = vp >= PORTA_ABERTA && vp < PORTA_ABERTA + PORTA_FALTA * (1 + g) ? 0 : -1;
		boolean escada = g <= 1 && q.nextDouble() < ESCADA;
		boolean lona = q.nextDouble() < LONA_RASGADA[g];
		long sal = q.nextLong();
		final PinturasDeAviao.Esquema e = esquema;
		final Particular pa = particular;
		final int[] cs = cores;
		return p -> {
			SplittableRandom r = new SplittableRandom(sal ^ ((long) p.ordem() * 0x2545F4914F6CDD1DL));
			Papel papel = p.secao().papel();
			int cor;
			int cor2;
			int variante;
			if (e != null) {
				PinturasDeAviao.Pintura t = PinturasDeAviao.daSecao(e, cs, papel);
				cor = t.cor();
				cor2 = t.cor2();
				variante = t.variante();
			} else {
				cor = cs[0];
				cor2 = cs[1];
				variante = variante(pa.padrao(), papel, r);
				if (papel == Papel.MOTOR && pa.corpo() == PinturasDeAviao.ALUMINIO) {
					variante = 0;
				}
			}
			int fer = ferrugem;
			if (fer >= 1 && fer <= 3 && (papel == Papel.MOTOR || papel == Papel.TONEL || papel == Papel.ASA_EXT) && r.nextDouble() < 0.3) {
				fer = Math.max(1, Math.min(3, fer + (r.nextBoolean() ? 1 : -1)));
			}
			if (fer == PinturasDeAviao.QUEIMADO) {
				cor = PinturasDeAviao.queimada(cor);
				cor2 = cor2 < 0 ? -1 : PinturasDeAviao.queimada(cor2);
			}
			int amassado = 0;
			int mais = 0;
			int menos = 0;
			int aberta = -1;
			int falta = -1;
			TipoDeCarro t = p.tipo();
			// a hélice (cada motor a sua; a do teco-teco na frente da cabine)
			double h = r.nextDouble();
			int helice = h < HELICE[g][0] ? 0 : h < HELICE[g][0] + HELICE[g][1] ? 1 : 2;
			if (papel == Papel.MOTOR) {
				if (helice == 1) {
					amassado = com(amassado, papel, Amassado.Zona.FRENTE, "bocal_amassado");
				} else if (helice == 2) {
					falta = 1;
				}
			}
			if (papel == Papel.NARIZ && TECO_TECO.equals(f.id())) {
				if (helice == 1) {
					amassado = com(amassado, papel, Amassado.Zona.FRENTE, "radome_rachado");
				} else if (helice == 2) {
					amassado = com(amassado, papel, Amassado.Zona.FRENTE, "radome_arrancado");
				}
				mais |= polaina ? t.bit("carenagem_das_rodas") : 0;
			}
			if (papel == Papel.NARIZ && !turbo) {
				aberta = portaAberta;
				falta = portaFalta;
			}
			if (papel == Papel.TONEL_ASA && TECO_TECO.equals(f.id()) && lona) {
				amassado = com(amassado, papel, Amassado.Zona.TETO, "sem_coroa");
			}
			if (papel == Papel.TONEL_ASA && BIMOTOR.equals(f.id()) && tanques) {
				mais |= t.bit("tanques_de_ponta");
			}
			if (papel == Papel.CAUDA && turbo && escada) {
				mais |= t.bit("escada");
				falta = 0;
			}
			return new Montagem.Acabamento(cor, cor2, variante, fer, vidro, rodas, amassado, aberta, falta, mais, menos);
		};
	}

	/**
	 * Os 3 apoios do avião de rodas (o D0): a roda do nariz (na bequilha, a "roda_nariz" é a bequilha) e as duas principais. A pose
	 * pelos 3 apoios põe a bequilha com o nariz para cima (PoseNosApoios).
	 */
	public static java.util.List<String> apoiosDeRodas() {
		return java.util.List.of("roda_nariz", "principal_e", "principal_d");
	}
}
