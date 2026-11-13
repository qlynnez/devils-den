package com.devilsden.carros;

import java.util.Locale;
import java.util.SplittableRandom;

/**
 * OS AMASSADOS (ajuste do M4a; o dono, 06/10/2026: "melhorar a física das batidas, dos amassados e das
 * variações de amassados"). O veículo tem cinco ZONAS (a frente, a traseira, o teto, o lado esquerdo e o
 * direito), cada uma numa FORMA: a normal (0) ou uma amassada. O modelo (lab/amassados.py) tem um grupo por
 * forma, "<pai>__<zona>_<forma>", e o jogo mostra uma por zona (ModeloDoCarro.amassar). A ficha cabe num int:
 * 3 bits por zona (a frente nos bits 0-2...) e o bit 15, ENCOSTADO (o carro da fila que bateu no da frente).
 *
 * As formas (o índice é o do gerador; os dois têm de concordar, o CarrosTest confere pelo .bbmodel):
 * - frente: 1 leve, 2 parede, 3 quina esquerda, 4 quina direita, 5 poste, 6 leve "b", 7 parede torta;
 * - traseira: 1 leve, 2 parede, 3 quina esquerda, 4 quina direita, 5 leve "b", 6 parede torta;
 * - teto: 1 leve, 2 afundado, 3 torto para a esquerda, 4 torto para a direita, 5 leve "b";
 * - lados: 1 leve, 2 pesada na frente, 3 pesada atrás, 4 raspada, 5 leve "b", 6 raspada "b".
 * As "b" são a segunda tomada das mais comuns ([[nada-com-cara-de-padrao]]): o sorteio escolhe uma das duas.
 *
 * Como cada situação amassa (as tabelas de sortear e daPostura) é proposta do agente; os números se ajustam
 * pelas fotos. Conta pura (CarrosTest).
 */
public final class Amassado {
	/** A ordem é a dos bits; o nome é o do grupo no .bbmodel. */
	public enum Zona {
		FRENTE, TRASEIRA, TETO, LADO_E, LADO_D;

		public String nome() {
			return this.name().toLowerCase(Locale.ROOT);
		}

		public boolean lado() {
			return this == LADO_E || this == LADO_D;
		}

		public boolean ponta() {
			return this == FRENTE || this == TRASEIRA;
		}
	}

	public static final int NADA = 0;
	public static final int LEVE = 1;
	public static final int PAREDE = 2;
	public static final int QUINA_E = 3;
	public static final int QUINA_D = 4;
	public static final int POSTE = 5;
	public static final int AFUNDADO = 2;
	public static final int TETO_E = 3;
	public static final int TETO_D = 4;
	public static final int PESADA_FRENTE = 2;
	public static final int PESADA_TRAS = 3;
	public static final int RASPADA = 4;
	/** O carro da fila que bateu no outro e ficou encostado nele (a Pegada dos dois quase se toca). */
	public static final int ENCOSTADO = 1 << 15;
	/** Todos os bits das zonas. */
	public static final int ZONAS = (1 << 15) - 1;

	/** Quantas formas cada zona tem (a normal inclusive), na ordem do gerador. */
	private static final int[] FORMAS = {8, 7, 6, 7, 7};
	/** A segunda tomada ("b") da forma leve e da parede, por zona (-1: não tem). */
	private static final int[] LEVE_B = {6, 5, 5, 5, 5};
	private static final int[] PAREDE_B = {7, 6, -1, -1, -1};
	private static final int RASPADA_B = 6;
	/**
	 * O recuo da ponta batida, em pixels, no canto esquerdo, no meio e no canto direito, pela forma (o RECUO de
	 * lab/amassados.py): leve (1, 1, 1), parede (4, 4, 4), quina esquerda (6, 3, 1), direita (1, 3, 6), poste
	 * (2, 7, 2), parede torta (3, 5, 4). A frente e a traseira têm os índices do "b" em lugares diferentes. A frente
	 * reta (o ônibus, o caminhão) não recua: o recuo do tipo é o TipoDeCarro.recuo.
	 */
	private static final int[][] RECUO_FRENTE = {{0, 0, 0}, {1, 1, 1}, {4, 4, 4}, {6, 3, 1}, {1, 3, 6}, {2, 7, 2}, {1, 1, 1}, {3, 5, 4}};
	private static final int[][] RECUO_TRASEIRA = {{0, 0, 0}, {1, 1, 1}, {4, 4, 4}, {6, 3, 1}, {1, 3, 6}, {1, 1, 1}, {3, 5, 4}, {0, 0, 0}};

	private Amassado() {
	}

	public static int forma(int a, Zona z) {
		return (a >>> (3 * z.ordinal())) & 7;
	}

	public static int com(int a, Zona z, int f) {
		int s = 3 * z.ordinal();
		return (a & ~(7 << s)) | ((f & 7) << s);
	}

	public static boolean encostado(int a) {
		return (a & ENCOSTADO) != 0;
	}

	/** Alguma zona amassada. */
	public static boolean algum(int a) {
		return (a & ZONAS) != 0;
	}

	/** Quantas formas a zona tem (o gerador e o modelo). */
	public static int formas(Zona z) {
		return FORMAS[z.ordinal()];
	}

	/** O grau da forma: 0 nada, 1 leve (a leve e a raspada), 2 pesada. */
	public static int grau(Zona z, int f) {
		if (f == NADA) {
			return 0;
		}
		if (f == LEVE || f == LEVE_B[z.ordinal()]) {
			return 1;
		}
		if (z.lado() && (f == RASPADA || f == RASPADA_B)) {
			return 1;
		}
		return 2;
	}

	public static boolean pesado(int a, Zona z) {
		return grau(z, forma(a, z)) == 2;
	}

	/** A forma base, sem a segunda tomada (o leve "b" é leve, a parede torta é parede, a raspada "b" é raspada). */
	public static int base(Zona z, int f) {
		if (f != NADA && f == LEVE_B[z.ordinal()]) {
			return LEVE;
		}
		if (f != NADA && f == PAREDE_B[z.ordinal()]) {
			return PAREDE;
		}
		if (z.lado() && f == RASPADA_B) {
			return RASPADA;
		}
		return f;
	}

	/** O recuo da ponta (pixels) no canto (0 o esquerdo, 1 o meio, 2 o direito). */
	public static int recuo(Zona z, int f, int canto) {
		int[][] tabela = z == Zona.FRENTE ? RECUO_FRENTE : z == Zona.TRASEIRA ? RECUO_TRASEIRA : null;
		return tabela == null || f < 0 || f >= tabela.length ? 0 : tabela[f][canto];
	}

	/** O menor recuo da ponta (o canto que mais avança: o que encosta no outro carro). */
	public static int recuoMinimo(Zona z, int f) {
		return Math.min(recuo(z, f, 0), Math.min(recuo(z, f, 1), recuo(z, f, 2)));
	}

	/** O quanto o teto desce (pixels): o afundado, o quanto o tipo afunda; o torto, 1. */
	public static int afundamento(TipoDeCarro t, int a) {
		int f = forma(a, Zona.TETO);
		return f == AFUNDADO ? t.afundaTeto : f == TETO_E || f == TETO_D ? 1 : 0;
	}

	// ------------------------------------------------------------------------------------ os sorteios

	/** Onde e como o carro ficou (decide a tabela). */
	public enum Situacao {
		/** sozinho, sem batida: o amassado antigo, de manobra e de abandono */
		PARADO,
		/** no estacionamento e no posto */
		VAGA,
		/** batido na beira da pista (de frente para fora) */
		BEIRA,
		/** batido atravessado na pista (levou a batida de lado) */
		ATRAVESSADO,
		/** batido de frente ou de ré, no meio da pista */
		DE_FRENTE
	}

	/** A forma leve da zona (uma das duas tomadas). */
	public static int leve(Zona z, SplittableRandom q) {
		return q.nextBoolean() ? LEVE : LEVE_B[z.ordinal()];
	}

	/** A parede (frente ou traseira: uma das duas tomadas). */
	public static int parede(Zona z, SplittableRandom q) {
		return q.nextBoolean() || PAREDE_B[z.ordinal()] < 0 ? PAREDE : PAREDE_B[z.ordinal()];
	}

	/** A raspada (lados: uma das duas tomadas). */
	public static int raspada(SplittableRandom q) {
		return q.nextBoolean() ? RASPADA : RASPADA_B;
	}

	/** O lado pesado (na frente ou atrás da porta). */
	private static int ladoPesado(SplittableRandom q) {
		return q.nextBoolean() ? PESADA_FRENTE : PESADA_TRAS;
	}

	private static Zona lado(boolean direita) {
		return direita ? Zona.LADO_D : Zona.LADO_E;
	}

	/** Uma zona leve a mais, numa zona ainda inteira (a frente e a traseira mais que os lados). */
	private static int maisUmaLeve(int a, SplittableRandom q) {
		double u = q.nextDouble();
		Zona z = u < 0.35 ? Zona.FRENTE : u < 0.7 ? Zona.TRASEIRA : u < 0.85 ? Zona.LADO_E : Zona.LADO_D;
		return forma(a, z) == NADA ? com(a, z, leve(z, q)) : a;
	}

	/** Um amassado pesado antigo (o parado e a vaga). */
	private static int pesadoAntigo(SplittableRandom q) {
		double u = q.nextDouble();
		if (u < 0.30) {
			return com(0, Zona.FRENTE, parede(Zona.FRENTE, q));
		}
		if (u < 0.45) {
			return com(0, Zona.FRENTE, QUINA_E);
		}
		if (u < 0.60) {
			return com(0, Zona.FRENTE, QUINA_D);
		}
		if (u < 0.85) {
			return com(0, Zona.TRASEIRA, parede(Zona.TRASEIRA, q));
		}
		return com(0, lado(q.nextBoolean()), ladoPesado(q));
	}

	/**
	 * Os amassados pela situação (q: o sorteio próprio do carro, que não mexe no da Frota). 'direita': na beira,
	 * a beira fica à direita do carro; atravessado, foi o lado direito que levou a batida.
	 * - PARADO: 82% nada; 13% uma zona leve (frente 35%, traseira 35%, cada lado 15%); 3% duas leves; 2% uma
	 *   pesada antiga.
	 * - VAGA: 90,5% nada; 7% leve na frente ou na traseira; 2% leve num lado; 0,5% uma pesada antiga.
	 * - BEIRA: a quina do lado da beira 60%, a parede 25%, o lado da beira pesado na frente 15%; mais a
	 *   traseira leve em 20%.
	 * - ATRAVESSADO: o lado batido pesado na frente 30% ou atrás 25%; a frente parede 25% ou numa quina 20%;
	 *   mais uma zona leve em 35%.
	 * - DE_FRENTE: a frente parede 35%, quina esquerda 20%, direita 20%; a traseira parede 15%, quina 10%; mais
	 *   uma zona leve em 35%.
	 */
	public static int sortear(Situacao s, SplittableRandom q, boolean direita) {
		double u = q.nextDouble();
		int a = 0;
		switch (s) {
			case PARADO -> {
				if (u < 0.82) {
					return 0;
				}
				if (u < 0.98) {
					a = maisUmaLeve(0, q);
					if (u >= 0.95) {
						a = maisUmaLeve(a, q);
					}
					return a;
				}
				return pesadoAntigo(q);
			}
			case VAGA -> {
				if (u < 0.905) {
					return 0;
				}
				if (u < 0.975) {
					Zona z = q.nextBoolean() ? Zona.FRENTE : Zona.TRASEIRA;
					return com(0, z, leve(z, q));
				}
				if (u < 0.995) {
					Zona z = lado(q.nextBoolean());
					return com(0, z, leve(z, q));
				}
				return pesadoAntigo(q);
			}
			case BEIRA -> {
				if (u < 0.60) {
					a = com(0, Zona.FRENTE, direita ? QUINA_D : QUINA_E);
				} else if (u < 0.85) {
					a = com(0, Zona.FRENTE, parede(Zona.FRENTE, q));
				} else {
					a = com(0, lado(direita), PESADA_FRENTE);
				}
				return q.nextDouble() < 0.20 ? com(a, Zona.TRASEIRA, leve(Zona.TRASEIRA, q)) : a;
			}
			case ATRAVESSADO -> {
				if (u < 0.30) {
					a = com(0, lado(direita), PESADA_FRENTE);
				} else if (u < 0.55) {
					a = com(0, lado(direita), PESADA_TRAS);
				} else if (u < 0.80) {
					a = com(0, Zona.FRENTE, parede(Zona.FRENTE, q));
				} else {
					a = com(0, Zona.FRENTE, q.nextBoolean() ? QUINA_E : QUINA_D);
				}
			}
			case DE_FRENTE -> {
				if (u < 0.35) {
					a = com(0, Zona.FRENTE, parede(Zona.FRENTE, q));
				} else if (u < 0.55) {
					a = com(0, Zona.FRENTE, QUINA_E);
				} else if (u < 0.75) {
					a = com(0, Zona.FRENTE, QUINA_D);
				} else if (u < 0.90) {
					a = com(0, Zona.TRASEIRA, parede(Zona.TRASEIRA, q));
				} else {
					a = com(0, Zona.TRASEIRA, q.nextBoolean() ? QUINA_E : QUINA_D);
				}
			}
		}
		return q.nextDouble() < 0.35 ? maisUmaLeve(a, q) : a;
	}

	/**
	 * Os amassados de quem virou, por cima dos da situação (a rolagem positiva desce o lado direito: o lado de
	 * baixo é o direito):
	 * - CAPOTADO: o teto leve 25%, afundado 45%, torto para um lado 30%; um lado raspado em 60% (o do tombo, se o
	 *   teto entortou); a frente leve em 30% (a frente reta virada fica com a do poste: frenteSemChao);
	 * - DE LADO ou TOMBADO: o lado de baixo raspado 70% ou pesado 30%; o teto torto para baixo 35%, leve 30%;
	 * - NA DIAGONAL: encostado num poste ou numa parede, o lado que encosta pesado 60% ou leve 40%; no barranco,
	 *   na areia, na calçada, o lado de baixo leve 40%, raspado 30%.
	 */
	public static int daPostura(int a, float rolagem, Postura.Apoio apoio, SplittableRandom q) {
		Postura.Jeito j = Postura.Jeito.de(rolagem);
		boolean direitaEmbaixo = rolagem > 0;
		Zona baixo = lado(direitaEmbaixo);
		switch (j) {
			case RODAS -> {
				return a;
			}
			case CAPOTADO -> {
				double u = q.nextDouble();
				int teto = u < 0.25 ? leve(Zona.TETO, q) : u < 0.70 ? AFUNDADO : u < 0.85 ? TETO_E : TETO_D;
				a = com(a, Zona.TETO, teto);
				if (q.nextDouble() < 0.60) {
					Zona z = teto == TETO_E ? Zona.LADO_E : teto == TETO_D ? Zona.LADO_D : lado(q.nextBoolean());
					a = mais(a, z, raspada(q));
				}
				if (q.nextDouble() < 0.30) {
					a = mais(a, Zona.FRENTE, leve(Zona.FRENTE, q));
				}
				return a;
			}
			case DE_LADO, TOMBADO -> {
				a = mais(a, baixo, q.nextDouble() < 0.70 ? raspada(q) : ladoPesado(q));
				double u = q.nextDouble();
				if (u < 0.35) {
					a = mais(a, Zona.TETO, direitaEmbaixo ? TETO_D : TETO_E);
				} else if (u < 0.65) {
					a = mais(a, Zona.TETO, leve(Zona.TETO, q));
				}
				return a;
			}
			default -> {
				// na diagonal
				double u = q.nextDouble();
				if (apoio == Postura.Apoio.POSTE || apoio == Postura.Apoio.PAREDE) {
					return mais(a, baixo, u < 0.60 ? ladoPesado(q) : leve(baixo, q));
				}
				if (u < 0.40) {
					return mais(a, baixo, leve(baixo, q));
				}
				return u < 0.70 ? mais(a, baixo, raspada(q)) : a;
			}
		}
	}

	/** Põe a forma na zona, sem trocar uma pesada que já estava por uma mais leve. */
	public static int mais(int a, Zona z, int f) {
		return grau(z, forma(a, z)) > grau(z, f) ? a : com(a, z, f);
	}

	/**
	 * A batida na fila (o engavetamento): {a forma da frente do de trás, a da traseira do da frente}. Leve ou
	 * pesada, meio a meio; a pesada é a parede ou uma quina, e o da frente leva a mesma quina (o mesmo lado). Se
	 * um pesa mais que o dobro do outro, o mais leve amassa um grau a mais e o mais pesado um a menos.
	 */
	public static int[] engavetamento(SplittableRandom q, TipoDeCarro deTras, TipoDeCarro daFrente) {
		boolean pesada = q.nextBoolean();
		double u = q.nextDouble();
		int canto = u < 0.5 ? 0 : u < 0.75 ? 1 : 2;
		int grauTras = pesada ? 2 : 1;
		int grauFrente = grauTras;
		if (deTras.massa > 2 * daFrente.massa) {
			grauTras--;
			grauFrente = Math.min(2, grauFrente + 1);
		} else if (daFrente.massa > 2 * deTras.massa) {
			grauFrente--;
			grauTras = Math.min(2, grauTras + 1);
		}
		return new int[] {formaDaPonta(Zona.FRENTE, grauTras, canto, q), formaDaPonta(Zona.TRASEIRA, grauFrente, canto, q)};
	}

	/** A forma da ponta pelo grau (0, 1 leve, 2 pesada) e pelo canto da pesada (0 a parede, 1 a esquerda, 2 a direita). */
	private static int formaDaPonta(Zona z, int grau, int canto, SplittableRandom q) {
		if (grau <= 0) {
			return NADA;
		}
		if (grau == 1) {
			return leve(z, q);
		}
		return canto == 0 ? parede(z, q) : canto == 1 ? QUINA_E : QUINA_D;
	}

	/**
	 * O carro coerente com os amassados: o lado pesado emperra a porta aberta daquele lado (em 25%, arrancada);
	 * a traseira pesada fecha o porta-malas; o teto amassado (afundado ou torto) e a ponta pesada trincam o vidro
	 * inteiro; o teto afundado estoura os vidros em metade das vezes; a frente reta do virado e do sem rodas não
	 * solta o para-choque (frenteSemChao).
	 */
	public static Carro coerente(Carro c, SplittableRandom q) {
		// só as formas que o modelo do tipo tem (o ônibus não amassa a traseira; a moto não amassa)
		int a = frenteSemChao(c, c.tipo().filtrar(c.amassado()));
		int aberta = c.portaAberta();
		int faltando = c.portaFaltando();
		int vidro = c.vidro();
		for (int porta = 0; porta < 2; porta++) {
			// ⛑ 07/10/2026 — a porta 0 emperrava pelo lado esquerdo também no ônibus, que tem as duas portas à direita
			if (aberta == porta && pesado(a, c.tipo().ladoDaPorta(porta))) {
				aberta = -1;
				if (q.nextDouble() < 0.25 && faltando < 0) {
					faltando = porta;
				}
			}
		}
		if (aberta == 2 && pesado(a, Zona.TRASEIRA)) {
			aberta = -1;
		}
		int teto = forma(a, Zona.TETO);
		boolean tetoAmassado = teto == AFUNDADO || teto == TETO_E || teto == TETO_D;
		if (vidro == 0 && (tetoAmassado || pesado(a, Zona.FRENTE) || pesado(a, Zona.TRASEIRA))) {
			vidro = 1;
		}
		if (teto == AFUNDADO && q.nextDouble() < 0.5) {
			vidro = 2;
		}
		return c.comEstado(vidro, aberta, faltando, a);
	}

	/**
	 * A frente reta (TipoDeCarro.frenteReta) solta o para-choque pelo chão do modelo: pendurado com a ponta perto do
	 * asfalto, ou deitado nele (lab/amassados.py, frente_reta). Isso só vale de rodas no chão, com os pneus ou os aros: no
	 * virado e no sem rodas, a forma que solta o para-choque vira a do poste (dobrado em V no lugar, sem depender do
	 * chão). ⛑ 07/10/2026 (a revisão) — no capotado, a ponta pendurada apontava para o céu; no deitado, o para-choque
	 * "no chão" ficava em pé, solto no ar; sem as rodas (o veículo desce até o fundo do para-choque), a ponta entrava
	 * 4,8 px no asfalto.
	 */
	public static int frenteSemChao(Carro c, int a) {
		int f = forma(a, Zona.FRENTE);
		boolean solta = f != NADA && f != POSTE;
		if (c.tipo().frenteReta && solta && (!c.deRodas() || c.rodas() == 2)) {
			return com(a, Zona.FRENTE, POSTE);
		}
		// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.4): o sem rodas de rodas para baixo assenta no fundo dele (o
		// TipoDeCarro.fundo), e nos tipos de PARA_CHOQUE_QUE_BAIXA a leve (e a "b") baixa o para-choque 2 px e as quinas 1,5 px: entravam no
		// chão (na frente e na traseira; o .bbmodel, o AutoauditoriaCarrosTest). Ali a leve vira a nada e a quina vira a parede (o grau
		// pesado fica); o de pneus, o de aros e o virado ficam como estavam
		if (RegraDaAutoauditoria.ativa() && c.deRodas() && c.rodas() == 2 && PARA_CHOQUE_QUE_BAIXA.contains(c.tipo())) {
			a = pontaSemChao(a, Zona.FRENTE);
			a = pontaSemChao(a, Zona.TRASEIRA);
		}
		return a;
	}

	/** Os tipos em que a leve e as quinas baixam o para-choque abaixo do fundo do sem rodas (a medida do .bbmodel, 13/11/2026). */
	static final java.util.Set<TipoDeCarro> PARA_CHOQUE_QUE_BAIXA = java.util.EnumSet.of(TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE,
			TipoDeCarro.VAN, TipoDeCarro.PICAPE_DUPLA, TipoDeCarro.POLICIA, TipoDeCarro.AMBULANCIA);

	/** A ponta do sem rodas sem a forma que baixa o para-choque: a leve (e a "b") vira a nada, a quina vira a parede. */
	private static int pontaSemChao(int a, Zona z) {
		int f = forma(a, z);
		if (f == LEVE || f == LEVE_B[z.ordinal()]) {
			return com(a, z, NADA);
		}
		return f == QUINA_E || f == QUINA_D ? com(a, z, PAREDE) : a;
	}
}
