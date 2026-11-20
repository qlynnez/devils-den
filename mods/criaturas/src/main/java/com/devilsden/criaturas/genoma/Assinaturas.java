package com.devilsden.criaturas.genoma;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Genoma.Andar;
import com.devilsden.criaturas.genoma.Genoma.Direcao;
import com.devilsden.criaturas.genoma.Genoma.FaixaDaVoz;
import com.devilsden.criaturas.genoma.Genoma.Lado;
import com.devilsden.criaturas.genoma.Genoma.Onde;
import com.devilsden.criaturas.genoma.Genoma.Plano;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;

import org.jetbrains.annotations.Nullable;

/**
 * A ASSINATURA GROSSA, a MEMÓRIA por jogador e a ESCOLHA da semente (a V2, pacote 1, 20/11/2026; o pedido da V2, 4.5, 4.7 e 4.8; o plano da
 * Alpha, 2.1 "O genoma"): o "nunca a mesma criatura duas vezes" do dono ({@code docs/design/03-alpha-jogavel.md:52-55}). Conta pura.
 * <p>
 * <b>A assinatura</b> ({@link #de(Genoma)}): os 9 eixos que o jogador distingue de longe e no escuro (o plano, a faixa de braços, a de
 * tamanho, a cabeça, o lado, a quebra, o andar, o temperamento, a faixa da voz), 6 bits cada, num {@code long} (a {@link #VERSAO} no byte de
 * cima). O produto dos eixos: {@value #CLASSES} classes. <b>A distância</b> ({@link #distancia}): quantos eixos diferem.
 * <p>
 * <b>A memória</b> ({@link Memoria}): todas as assinaturas que o jogador viu (8 bytes cada; o {@code long[]} vai no {@code EstadoDaNoite} da
 * V5) e as últimas {@value Memoria#CURTA} para a distância. <b>A escolha</b> ({@link #escolher}, a V5 a chama no nascer, ANTES do
 * {@code addFreshEntity}): nunca uma assinatura já vista, nunca o temperamento da última, ≥ {@value Memoria#DISTANCIA_MINIMA} eixos de
 * diferença de cada uma das últimas, o contexto da V5 (a que escala, a que cava, a pegada) e o peso da noite (o crescer pelas noites).
 */
public final class Assinaturas {
	/** Os eixos da assinatura (os índices). */
	public static final int PLANO = 0;
	public static final int BRACOS = 1;
	public static final int TAMANHO = 2;
	public static final int CABECA = 3;
	public static final int LADO = 4;
	public static final int QUEBRA = 5;
	public static final int ANDAR = 6;
	public static final int TEMPERAMENTO = 7;
	public static final int VOZ = 8;
	public static final int EIXOS = 9;
	/** Os valores de cada eixo (a cabeça: 5 formas × 4 giros + a sem cabeça; a quebra: a nenhuma + 3 lugares × 3 quantos × 3 direções). */
	public static final int[] VALORES = {3, 4, 5, 21, 4, 28, 4, 5, 4};
	/** O produto dos eixos: 3 × 4 × 5 × 21 × 4 × 28 × 4 × 5 × 4. */
	public static final long CLASSES = 11_289_600L;
	public static final String[] NOMES = {"plano", "braços", "tamanho", "cabeça", "lado", "quebra", "andar", "temperamento", "voz"};
	static final int BITS = 6;
	static final long MASCARA = (1L << BITS) - 1;
	/** A versão da assinatura (o byte de cima): a da V0 (provisória) era um número pequeno, sem versão. */
	public static final long VERSAO = 2L;

	// os sais (a faixa da V2)
	static final long SAL_CANDIDATA = 0xA1FA_0220L;
	static final long SAL_NOITE = 0xA1FA_0221L;

	/** As candidatas que a escolha olha antes de aceitar a melhor com folga. */
	public static final int TENTATIVAS = 2_048;
	/** O crescer pelas noites: a inclinação do peso, de −{@value #INCLINACAO} na noite 1 a +{@value #INCLINACAO} da noite 30 em diante. */
	public static final float INCLINACAO = 4.0F;
	public static final int NOITE_DO_MEIO = 15;
	public static final int NOITE_DO_TETO = 30;

	/** Os filtros do contexto (a V5 pede ao genoma): a que escala, a que cava, sem as gigantes. */
	public static final Predicate<Genoma> ESCALA = Genoma::escalador;
	public static final Predicate<Genoma> CAVA = Genoma::cavadora;
	public static final Predicate<Genoma> SEM_GIGANTES = g -> !g.gigante();
	public static final Predicate<Genoma> QUALQUER = g -> true;

	private Assinaturas() {
	}

	/** A pegada até {@code blocos} (a V5: nos interiores, 1,5 × a largura do corredor). */
	public static Predicate<Genoma> pegadaAte(double blocos) {
		return g -> g.pegada() <= blocos;
	}

	// ---------------------------------------------------------------- a assinatura

	/** A assinatura grossa do genoma. */
	public static long de(Genoma g) {
		int[] v = eixos(g);
		long a = VERSAO << 56;
		for (int i = 0; i < EIXOS; i++) {
			a |= (long) v[i] << (BITS * i);
		}
		return a;
	}

	/** Os 9 eixos do genoma (os valores da assinatura). */
	public static int[] eixos(Genoma g) {
		int[] v = new int[EIXOS];
		v[PLANO] = g.plano().ordinal();
		v[BRACOS] = Genomas.faixaDosBracos(g.bracos().size());
		v[TAMANHO] = Genomas.faixaDoTamanho(g.escala());
		int forma = Genomas.formaDaCabeca(g.cabeca());
		v[CABECA] = forma == 5 ? 20 : forma * 4 + Genomas.faixaDoGiro(g.cabeca().giro());
		v[LADO] = g.lado().ordinal();
		Onde onde = g.quebra().onde();
		if (onde == Onde.NENHUMA) {
			v[QUEBRA] = 0;
		} else {
			Direcao d = g.quebra().direcao();
			int direcao = d == Direcao.FRENTE ? 0 : d == Direcao.TRAS ? 2 : 1;
			v[QUEBRA] = 1 + (onde.ordinal() - 1) * 9 + Genomas.faixaDoQuanto(g.quebra().quanto()) * 3 + direcao;
		}
		v[ANDAR] = g.andar().ordinal();
		v[TEMPERAMENTO] = g.temperamento().ordinal();
		v[VOZ] = g.voz().faixa().ordinal();
		return v;
	}

	/** O valor do eixo na assinatura. */
	public static int eixo(long assinatura, int eixo) {
		return (int) ((assinatura >>> (BITS * eixo)) & MASCARA);
	}

	/** A distância em eixos: quantos dos 9 diferem (0 a 9). */
	public static int distancia(long a, long b) {
		int d = 0;
		for (int i = 0; i < EIXOS; i++) {
			if (eixo(a, i) != eixo(b, i)) {
				d++;
			}
		}
		return d;
	}

	/** O temperamento da assinatura. */
	public static Temperamento temperamento(long assinatura) {
		return Temperamento.values()[eixo(assinatura, TEMPERAMENTO)];
	}

	static final String[] FORMAS_DA_CABECA = {"em cima", "no peito", "nas costas", "pendurada", "duas cabeças"};
	static final String[] GIROS = {"60-90°", "90-120°", "120-150°", "150-180°"};
	static final String[] ONDES = {"cintura", "peito", "as duas"};
	static final String[] QUANTOS = {"20-50°", "50-80°", "80-110°"};
	static final String[] DIRECOES = {"frente", "lado", "trás"};
	static final String[] FAIXAS_DOS_BRACOS = {"2-3", "4-5", "6-7", "8-9"};
	static final String[] TAMANHOS = {"pequena", "média-pequena", "média", "grande", "gigante"};

	/** A assinatura em palavras (os registros e o {@code /dd criatura}). */
	public static String texto(long a) {
		int cabeca = eixo(a, CABECA);
		String c = cabeca == 20 ? "sem cabeça" : FORMAS_DA_CABECA[cabeca / 4] + " " + GIROS[cabeca % 4];
		int q = eixo(a, QUEBRA);
		String quebra = q == 0 ? "reta" : ONDES[(q - 1) / 9] + " " + QUANTOS[((q - 1) % 9) / 3] + " " + DIRECOES[(q - 1) % 3];
		return String.format(Locale.ROOT, "%s, %s braços, %s, %s, %s, %s, %s, %s, %s",
				Plano.values()[eixo(a, PLANO)].name().toLowerCase(Locale.ROOT), FAIXAS_DOS_BRACOS[eixo(a, BRACOS)], TAMANHOS[eixo(a, TAMANHO)], c,
				Lado.values()[eixo(a, LADO)].name().toLowerCase(Locale.ROOT), quebra,
				Andar.values()[eixo(a, ANDAR)].name().toLowerCase(Locale.ROOT),
				Temperamento.values()[eixo(a, TEMPERAMENTO)].name().toLowerCase(Locale.ROOT),
				FaixaDaVoz.values()[eixo(a, VOZ)].name().toLowerCase(Locale.ROOT));
	}

	// ---------------------------------------------------------------- o crescer pelas noites

	/**
	 * A complexidade do genoma, de 0 a 1: a média do tamanho, da massa (a grossura e os tumores), do número de braços e da idade (cada um de 0
	 * a 1). O peso da noite a usa.
	 */
	public static float complexidade(Genoma g) {
		float tamanho = (g.escala() - Genoma.ESCALA_MIN) / (Genoma.ESCALA_MAX - Genoma.ESCALA_MIN);
		float massa = 0.5F * g.tumores().size() / Genomas.TUMORES_MAX + 0.5F * (g.massa() - 0.75F) / 0.60F;
		float bracos = (g.bracos().size() - Genomas.BRACOS_MIN) / (float) (Genomas.BRACOS_MAX - Genomas.BRACOS_MIN);
		float idade = g.idade().ordinal() / 2.0F;
		return Math.max(0.0F, Math.min(1.0F, (tamanho + massa + bracos + idade) / 4.0F));
	}

	/** A inclinação da noite {@code noite} (a 1ª é a 1): −{@value #INCLINACAO} na 1, 0 na ~15, +{@value #INCLINACAO} da 30 em diante. */
	public static float inclinacao(int noite) {
		if (!Genomas.Q14_CRESCER_PELAS_NOITES) {
			return 0.0F;
		}
		float t = (noite - (NOITE_DO_MEIO + 0.5F)) / (NOITE_DO_TETO - (NOITE_DO_MEIO + 0.5F));
		return INCLINACAO * Math.max(-1.0F, Math.min(1.0F, t));
	}

	/**
	 * O peso da noite (de 0 a 1): a chance de a candidata ser aceita (a amostragem por rejeição). As noites cedo pesam contra a complexidade, as
	 * tardias a favor; nunca 0 (nenhum traço some, nenhum fica em 100%).
	 */
	public static float pesoDaNoite(Genoma g, int noite) {
		float b = inclinacao(noite);
		float c = complexidade(g);
		return (float) (b >= 0.0F ? StrictMath.exp(b * (c - 1.0F)) : StrictMath.exp(b * c));
	}

	/** A criatura pode nascer na noite {@code noite} do jogador? (a silenciosa nunca na 1 e na 2) */
	public static boolean permitidaNaNoite(Genoma g, int noite) {
		return !Genomas.Q26_TEMPERAMENTOS || Temperamentos.permitidoNaNoite(g.temperamento(), noite);
	}

	// ---------------------------------------------------------------- a escolha

	/** O que a escolha relaxou para achar (a V5 decide o que fazer; o registro a anota). */
	public enum Folga {
		/** Nada: todas as regras. */
		NENHUMA,
		/** A distância de ≥ 3 eixos das últimas (ficou a candidata mais distante). */
		DISTANCIA,
		/** O peso da noite (ficou a 1ª que passou no resto). */
		NOITE,
		/** O contexto da V5 (nenhuma candidata o tinha; a V5 decide se põe). */
		CONTEXTO
	}

	/**
	 * A semente escolhida.
	 *
	 * @param tentativas as candidatas olhadas
	 */
	public record Escolha(long semente, Genoma genoma, long assinatura, int tentativas, Folga folga) {
	}

	/**
	 * A ESCOLHA da semente de uma criatura nova (a V5 a chama no nascer e grava a semente ANTES do {@code addFreshEntity}; depois, quando o
	 * jogador a vê, o {@link Memoria#viu}). As candidatas saem da {@code base} (a semente da noite: o mundo, o jogador e a noite), uma a uma;
	 * aceita a 1ª que passa em tudo:
	 * <ol>
	 * <li>a silenciosa nunca nas noites 1 e 2;</li>
	 * <li>nunca o temperamento da última vista;</li>
	 * <li>nunca uma assinatura já vista pelo jogador;</li>
	 * <li>o peso da noite (o crescer pelas noites: a candidata é aceita com a chance {@link #pesoDaNoite});</li>
	 * <li>o contexto (a V5: a que escala, a que cava, a pegada, sem as gigantes);</li>
	 * <li>≥ {@value Memoria#DISTANCIA_MINIMA} eixos de diferença de cada uma das últimas {@value Memoria#CURTA}.</li>
	 * </ol>
	 * As 3 primeiras nunca relaxam. Se nenhuma das {@value #TENTATIVAS} candidatas passa em tudo, fica a melhor com a folga dita
	 * ({@link Escolha#folga()}): a mais distante; senão a que falhou só no peso da noite; senão a que falhou no contexto.
	 *
	 * @param noite    a noite do jogador (a 1ª é a 1)
	 * @param memoria  a memória do jogador (null: um jogador que não viu nenhuma)
	 * @param contexto o filtro da V5 (null: qualquer)
	 */
	public static Escolha escolher(long base, int noite, @Nullable Memoria memoria, @Nullable Predicate<Genoma> contexto) {
		Memoria m = memoria != null ? memoria : new Memoria();
		Predicate<Genoma> ctx = contexto != null ? contexto : QUALQUER;
		Temperamento ultimo = Genomas.Q26_TEMPERAMENTOS ? m.ultimoTemperamento() : null;
		long estado = Genomas.mistura(base ^ SAL_CANDIDATA);
		Escolha distante = null;
		int maiorDistancia = -1;
		Escolha semNoite = null;
		Escolha semContexto = null;
		int k = 0;
		for (; k < TENTATIVAS || (distante == null && semNoite == null && semContexto == null && k < 16 * TENTATIVAS); k++) {
			estado += Genomas.DOURADO;
			long s = Genomas.mistura(estado);
			Genoma g = Genomas.sortear(s);
			if (!permitidaNaNoite(g, noite) || g.temperamento() == ultimo) {
				continue;
			}
			long a = de(g);
			if (m.jaViu(a)) {
				continue;
			}
			boolean passaNaNoite = Genomas.unidade(Genomas.mistura(s ^ SAL_NOITE)) < pesoDaNoite(g, noite);
			boolean passaNoContexto = ctx.test(g);
			if (passaNaNoite && passaNoContexto) {
				int d = m.distanciaMinima(a);
				if (d >= Memoria.DISTANCIA_MINIMA) {
					return new Escolha(s, g, a, k + 1, Folga.NENHUMA);
				}
				if (d > maiorDistancia) {
					maiorDistancia = d;
					distante = new Escolha(s, g, a, 0, Folga.DISTANCIA);
				}
			} else if (passaNoContexto) {
				if (semNoite == null) {
					semNoite = new Escolha(s, g, a, 0, Folga.NOITE);
				}
			} else if (semContexto == null) {
				semContexto = new Escolha(s, g, a, 0, Folga.CONTEXTO);
			}
		}
		Escolha e = distante != null ? distante : semNoite != null ? semNoite : semContexto;
		if (e == null) {
			throw new IllegalStateException("nenhuma candidata nova em " + k + " (a memória tem " + m.quantas() + " assinaturas)");
		}
		return new Escolha(e.semente(), e.genoma(), e.assinatura(), k, e.folga());
	}

	// ---------------------------------------------------------------- a memória

	/**
	 * A MEMÓRIA de um jogador: as assinaturas que ele viu, na ordem, sem repetir. É a "memória" do vírus, não da criatura (a lore: a criatura
	 * não tem memória); a V5 a guarda no {@code EstadoDaNoite} ({@link #paraLongs()}, {@link #deLongs(long[])}: 8 bytes por criatura vista).
	 */
	public static final class Memoria {
		/** As últimas que contam na distância (o pedido: "as últimas 20 a 30"). */
		public static final int CURTA = 24;
		/** Os eixos de diferença de cada uma das últimas (o pedido: "≥ 3 eixos"). */
		public static final int DISTANCIA_MINIMA = 3;

		private long[] vistas = new long[16];
		private int quantas;
		private final Set<Long> conjunto = new HashSet<>();

		/** O jogador viu a criatura da assinatura {@code a}: entra no fim (a repetida não entra de novo). Devolve se era nova. */
		public boolean viu(long a) {
			if (!this.conjunto.add(a)) {
				return false;
			}
			if (this.quantas == this.vistas.length) {
				this.vistas = Arrays.copyOf(this.vistas, this.vistas.length * 2);
			}
			this.vistas[this.quantas++] = a;
			return true;
		}

		public boolean jaViu(long a) {
			return this.conjunto.contains(a);
		}

		public int quantas() {
			return this.quantas;
		}

		/** A última vista, ou 0. */
		public long ultima() {
			return this.quantas == 0 ? 0L : this.vistas[this.quantas - 1];
		}

		/** O temperamento da última vista, ou null. */
		@Nullable
		public Temperamento ultimoTemperamento() {
			return this.quantas == 0 ? null : temperamento(this.ultima());
		}

		/** A menor distância de {@code a} às últimas {@value #CURTA} ({@value Assinaturas#EIXOS} se não viu nenhuma). */
		public int distanciaMinima(long a) {
			int d = EIXOS;
			for (int i = Math.max(0, this.quantas - CURTA); i < this.quantas; i++) {
				d = Math.min(d, distancia(a, this.vistas[i]));
			}
			return d;
		}

		/** As vistas, na ordem (para o NBT: o {@code putLongArray}). */
		public long[] paraLongs() {
			return Arrays.copyOf(this.vistas, this.quantas);
		}

		/** A memória de volta do NBT (o {@code getLongArray}). */
		public static Memoria deLongs(long[] vistas) {
			Memoria m = new Memoria();
			for (long a : vistas) {
				m.viu(a);
			}
			return m;
		}
	}
}
