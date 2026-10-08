package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.PerfilDoTrilho.Obra;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Passagem;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Perfil;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.TrechoDeObra;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * AS OBRAS E O ESTRAGO de um trilho (M4A1a, rodada 2; trilho.md seções 7 e 10): o que o perfil (PerfilDoTrilho) diz em
 * trechos de obra vira, aqui, cada ponte, cada túnel e cada zona de passagem, com os sorteios de cada um; e o estrago ao
 * longo da via. Conta pura, uma vez por trilho (FerroviaNoChao guarda), sobre a semente do trilho com os sais próprios
 * (plano §3.1), nos canais 1020 a 1069 (a tabela CANAIS; o ObrasDoTrilhoTest confere que nenhum par (sal, canal) se
 * repete com os da Ferrovias). Tudo é proposta do agente, do estudo (trilho.md), para o dono julgar pelas fotos:
 *
 * AS PONTES (cada trecho VIADUTO do perfil):
 * - de aço treliçada (TRELICA) em 40% das que ficam inteiras numa perna reta de 0° ou 90°, com até 96 blocos e fora das
 *   zonas POR_CIMA e POR_BAIXO (na diagonal as paredes virariam escada; sobre a rodovia fica o concreto, e debaixo da
 *   ponte dela o banzo de cima bateria no tabuleiro); a Warren conta a partir da
 *   coordenada do mundo (a SOBE sobe para +x no eixo x e para +z no eixo z: o bloco Trelica);
 * - as de concreto com um pilar a cada VAO_DE a VAO_ATE blocos (sorteado por ponte), 60% em martelo e o resto duplo;
 *   o guarda-corpo de concreto (com falhas, pelo ruído) ou, em 35%, de grade em cima do meio-fio;
 * - o VÃO CAÍDO: 20% de cada vão entre dois apoios (fora das pontes que tocam as zonas POR_CIMA e POR_BAIXO e das pontas
 *   inteiras); o vão vizinho fica nos seus dois apoios, e nada fica solto ([[o-que-ficou-solto-desaba]]).
 * OS TÚNEIS (cada trecho TUNEL): de tijolo em 50% dos das linhas de dormente de madeira; um nicho a cada 24 a 30 blocos,
 * alternando o lado; cada boca entulhada em 15% (de 6 a 12 blocos para dentro); a cada 200 blocos, 20% de um
 * desabamento de 6 a 14 blocos (o monte de 2 a 4 e o buraco no teto). Nem boca entulhada nem desabamento nas pontas
 * inteiras.
 * AS ZONAS DE PASSAGEM (as passagens do perfil): NIVEL (com a diferença até o acostamento de cada lado, para a rampa),
 * POR_CIMA, POR_BAIXO e CORTADA (a da rodovia e a do outro trilho).
 * O ESTRAGO DA VIA: a cada 120 blocos, 25% (vezes o multiplicador da linha, de 0,5 a 1,5) de um pedaço arrancado de 8 a 40
 * (60% sobram os dormentes, o resto só o lastro; na curva, sempre só o lastro), com 2 a 6 trilhos soltos na berma em 30%
 * deles; a cada 64 blocos, 25% de areia ou poeira cobrindo a via (o Trilhos multiplica pela chance do bioma). Fica inteiro
 * nas pontas (INTEIRO_NAS_PONTAS) e nas zonas de NÍVEL. Os dormentes são de madeira em 60% dos trilhos.
 */
public final class ObrasDoTrilho {
	// ------------------------------------------------------------------ as pontes e os túneis (proposta do agente)
	public static final double CHANCE_TRELICA = 0.4;
	public static final double TRELICA_ATE = 96;
	/** A treliça sem pilar até isto; mais comprida, um pilar no meio. */
	public static final double TRELICA_SEM_PILAR = 48;
	public static final double VAO_DE = 16;
	public static final double VAO_ATE = 24;
	public static final double CHANCE_MARTELO = 0.6;
	public static final double CHANCE_GRADE = 0.35;
	public static final double CHANCE_VAO_CAIDO = 0.2;
	public static final double CHANCE_TIJOLO = 0.5;
	public static final double NICHO_DE = 24;
	public static final double NICHO_ATE = 30;
	public static final double CHANCE_BOCA_ENTULHADA = 0.15;
	public static final double CADA_DESABAMENTO = 200;
	public static final double CHANCE_DESABAMENTO = 0.2;
	// ------------------------------------------------------------------ o estrago (proposta do agente, trilho.md 10)
	public static final double CHANCE_MADEIRA = 0.6;
	public static final double CADA_ARRANCADO = 120;
	public static final double CHANCE_ARRANCADO = 0.25;
	public static final double CHANCE_SO_DORMENTES = 0.6;
	public static final double CHANCE_SOLTOS = 0.3;
	public static final double CADA_COBERTURA = 64;
	public static final double CHANCE_COBERTURA = 0.25;
	public static final double COBERTURA_MAXIMA = 0.75;
	/** Os blocos das pontas do trilho que ficam inteiros (o juiz). */
	public static final double INTEIRO_NAS_PONTAS = 80;

	// ------------------------------------------------------------------ os sorteios (plano §3.1)
	static final long SAL_OBRAS = 0x0B7A_5D0F_E770_1A01L;
	static final long SAL_ESTRAGO = 0xE57A_6070_0AD1_1C9BL;
	static final long C_DORMENTE = 1020;
	static final long C_TRELICA = 1021;
	static final long C_VAO = 1022;
	static final long C_MARTELO = 1023;
	static final long C_GRADE = 1024;
	static final long C_VAO_CAIDO = 1025;
	static final long C_TIJOLO = 1026;
	static final long C_NICHO = 1027;
	static final long C_BOCA = 1028;
	static final long C_BOCA_FUNDO = 1029;
	static final long C_DESABA = 1030;
	static final long C_DESABA_ONDE = 1031;
	static final long C_DESABA_TAMANHO = 1032;
	static final long C_DESABA_ALTURA = 1033;
	static final long C_MULTIPLICADOR = 1040;
	static final long C_ARRANCA = 1041;
	static final long C_ARRANCA_ONDE = 1042;
	static final long C_ARRANCA_TAMANHO = 1043;
	static final long C_SO_DORMENTES = 1044;
	static final long C_SOLTOS = 1045;
	static final long C_SOLTOS_QUANTOS = 1046;
	static final long C_SOLTOS_LADO = 1047;
	static final long C_SOLTO_POSE = 1048;
	static final long C_COBRE = 1050;
	static final long C_COBRE_CENTRO = 1051;
	static final long C_COBRE_MEIA = 1052;
	/**
	 * Os ruídos de coluna (Desgaste.ruido(x, z, escala, canal): o dado nas coordenadas da grade, como os da Estrada, com os
	 * canais da ferrovia): o guarda-corpo, as manchas do revestimento, o entulho do vão caído, a cobertura e o monte.
	 */
	public static final long R_GUARDA = 1060;
	public static final long R_REVESTIMENTO = 1061;
	public static final long R_ENTULHO = 1062;
	public static final long R_COBRE = 1063;
	public static final long R_MONTE = 1064;
	/** Os pares (sal, canal) dos sorteios das obras e do estrago: nenhum se repete, nem com os da Ferrovias (ObrasDoTrilhoTest). */
	public static final long[][] CANAIS = {{SAL_OBRAS, C_DORMENTE}, {SAL_OBRAS, C_TRELICA}, {SAL_OBRAS, C_VAO}, {SAL_OBRAS, C_MARTELO},
			{SAL_OBRAS, C_GRADE}, {SAL_OBRAS, C_VAO_CAIDO}, {SAL_OBRAS, C_TIJOLO}, {SAL_OBRAS, C_NICHO}, {SAL_OBRAS, C_BOCA}, {SAL_OBRAS, C_BOCA_FUNDO},
			{SAL_OBRAS, C_DESABA}, {SAL_OBRAS, C_DESABA_ONDE}, {SAL_OBRAS, C_DESABA_TAMANHO}, {SAL_OBRAS, C_DESABA_ALTURA},
			{SAL_ESTRAGO, C_MULTIPLICADOR}, {SAL_ESTRAGO, C_ARRANCA}, {SAL_ESTRAGO, C_ARRANCA_ONDE}, {SAL_ESTRAGO, C_ARRANCA_TAMANHO},
			{SAL_ESTRAGO, C_SO_DORMENTES}, {SAL_ESTRAGO, C_SOLTOS}, {SAL_ESTRAGO, C_SOLTOS_QUANTOS}, {SAL_ESTRAGO, C_SOLTOS_LADO},
			{SAL_ESTRAGO, C_SOLTO_POSE}, {SAL_ESTRAGO, C_COBRE}, {SAL_ESTRAGO, C_COBRE_CENTRO}, {SAL_ESTRAGO, C_COBRE_MEIA}};

	/**
	 * Uma zona de passagem, em estações do trilho: o tipo, a semente da outra via (a rodovia; ou o outro trilho, com
	 * 'deTrilho'), a estação do cruzamento no trilho e na outra via, o ângulo, a meia largura da zona, o topo do asfalto
	 * (no NÍVEL, a cota da passagem) e, no NÍVEL, a diferença entre o topo do acostamento e o perfil onde o eixo do trilho
	 * sai da faixa da rodovia antes e depois do cruzamento (a rampa: Estrada.TALUDE de cada lado; com a cota, EMBUTIDO).
	 */
	public record Zona(Tipo tipo, long outra, boolean deTrilho, double sTrilho, double sOutra, double teta, double zona, double asfalto, double difAntes,
			double difDepois) {
		public boolean contem(double s) {
			return Math.abs(s - this.sTrilho) <= this.zona;
		}
	}

	/**
	 * Uma ponte (o trecho VIADUTO do perfil): de s0 a s1, se é de treliça, se fica sobre a rodovia (a zona POR_CIMA), o
	 * pilar em martelo (ou duplo), o guarda-corpo de grade, os apoios (s0, os pilares, s1) e os vãos caídos (um por vão);
	 * na treliça, o eixo do mundo (0: x, 1: z) e a coordenada do começo (a Warren).
	 */
	public record Ponte(double s0, double s1, boolean trelica, boolean sobreRodovia, boolean martelo, boolean grade, double[] apoios, boolean[] caidos,
			int eixo, int inicio) {
		/** O vão (o índice em 'caidos') da estação, ou −1 fora dos vãos. */
		public int vao(double s) {
			for (int i = 0; i + 1 < this.apoios.length; i++) {
				if (s >= this.apoios[i] && s <= this.apoios[i + 1]) {
					return i;
				}
			}
			return -1;
		}

		/** Os pilares (os apoios de dentro). */
		public int pilares() {
			return Math.max(0, this.apoios.length - 2);
		}
	}

	/**
	 * Um túnel (o trecho TUNEL do perfil): de s0 a s1, de tijolo, o espaço e o começo dos nichos, quantos blocos de cada
	 * boca estão entulhados (0: livre) e os desabamentos {s0, s1, altura}.
	 */
	public record Tunel(double s0, double s1, boolean tijolo, double nicho, double primeiroNicho, double entulhoA, double entulhoB,
			List<double[]> desabamentos) {
	}

	/** Um pedaço arrancado: de s0 a s1, se sobram os dormentes (na reta), o lado dos trilhos soltos (0: nenhum) e quantos. */
	public record Arrancado(double s0, double s1, boolean soDormentes, int ladoDosSoltos, int soltos) {
	}

	private final Trilho trilho;
	private final Perfil perfil;
	private final Povoados povoados;
	private final long sementeDasObras;
	private final long sementeDoEstrago;
	private final boolean madeira;
	private final double multiplicador;
	private final List<Zona> zonas;
	private final List<Ponte> pontes;
	private final List<Tunel> tuneis;
	private final List<Arrancado> arrancados;

	private ObrasDoTrilho(Trilho trilho, Perfil perfil, Povoados povoados, List<Zona> zonas) {
		this.trilho = trilho;
		this.perfil = perfil;
		this.povoados = povoados;
		this.sementeDasObras = Povoados.mistura(trilho.semente() ^ SAL_OBRAS);
		this.sementeDoEstrago = Povoados.mistura(trilho.semente() ^ SAL_ESTRAGO);
		this.madeira = povoados.dado(this.sementeDasObras, 0, C_DORMENTE) < CHANCE_MADEIRA;
		this.multiplicador = 0.5 + povoados.dado(this.sementeDoEstrago, 0, C_MULTIPLICADOR);
		this.zonas = zonas;
		this.pontes = this.calcularPontes();
		this.tuneis = this.calcularTuneis();
		this.arrancados = this.calcularArrancados();
	}

	/** As obras e o estrago do trilho, pelo perfil dele; as zonas de NÍVEL leem o greide final da rodovia (a rampa). */
	public static ObrasDoTrilho de(Trilho t, Perfil perfil, Povoados povoados, Greide greide) {
		List<Zona> zonas = new ArrayList<>();
		for (Passagem p : perfil.passagens()) {
			PerfilDoTrilho.Cruzamento c = p.cruzamento();
			double dA = 0;
			double dD = 0;
			if (p.tipo() == Tipo.NIVEL && !c.trilho()) {
				dA = diferenca(t, perfil, greide, c, -1);
				dD = diferenca(t, perfil, greide, c, 1);
			}
			zonas.add(new Zona(p.tipo(), c.outro().semente(), c.trilho(), c.sTrilho(), c.sOutro(), c.teta(), p.zona(), p.asfalto(), dA, dD));
		}
		return new ObrasDoTrilho(t, perfil, povoados, List.copyOf(zonas));
	}

	/**
	 * A diferença entre o topo do acostamento (o bloco inteiro: Estrada, a faixa do acostamento) e o perfil do trilho onde o
	 * eixo do trilho sai da faixa da rodovia, andando do cruzamento no sentido 'lado' (−1 para as estações menores).
	 */
	static double diferenca(Trilho t, Perfil perfil, Greide greide, PerfilDoTrilho.Cruzamento c, int lado) {
		Trecho r = c.outro();
		double borda = r.via().borda;
		double comprimento = t.trecho().comprimento();
		double s = c.sTrilho();
		for (int k = 1; k <= 400; k++) {
			s = c.sTrilho() + lado * 0.25 * k;
			if (s <= 0 || s >= comprimento) {
				break;
			}
			double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
			int[] j = Povoados.indicesPerto(r, p[0], p[1], p[0], p[1], Povoados.PASSO + borda + 2);
			Posicao q = j == null ? null : Povoados.posicao(r, p[0], p[1], j[0], j[1]);
			if (q == null || Math.abs(q.lado()) >= borda) {
				double sr = q == null ? c.sOutro() : Math.max(0, Math.min(r.comprimento(), q.estacao()));
				return Math.floor(greide.altura(r, sr)) + 1 - perfil.altura(s);
			}
		}
		return 0;
	}

	// ---------------------------------------------------------------------------------- o que o chunk lê
	public Trilho trilho() {
		return this.trilho;
	}

	public Perfil perfil() {
		return this.perfil;
	}

	/** Os dormentes desta via são de madeira (senão, de concreto)? */
	public boolean madeira() {
		return this.madeira;
	}

	public List<Zona> zonas() {
		return this.zonas;
	}

	/** A outra via (a rodovia, ou o outro trilho) da zona k: a do cruzamento da passagem k do perfil (uma zona por passagem, na ordem). */
	public Trecho outraVia(int k) {
		return this.perfil.passagens().get(k).cruzamento().outro();
	}

	public List<Ponte> pontes() {
		return this.pontes;
	}

	public List<Tunel> tuneis() {
		return this.tuneis;
	}

	public List<Arrancado> arrancados() {
		return this.arrancados;
	}

	// ============================================================== a via contínua (o ajuste do dono, 07/10/2026)
	/**
	 * Na passagem de nível, a via encontra a pista com o topo do trilho no topo do trilho embutido (o boleto ACIMA_DO_PISO
	 * acima do acostamento): o topo do lastro chega à borda da pista isto (blocos) abaixo do topo do acostamento.
	 */
	public static final double EMBUTIDO = (GeometriaDoTrilho.TOPO_DO_TRILHO - GeometriaDoTrilho.ACIMA_DO_PISO) / 16.0;

	/**
	 * A rampa da passagem de nível vai até isto (blocos de trilho) por bloco de diferença, além da borda da pista (proposta do
	 * agente, a via contínua): a subida da rampa fica em até 1,5·16/RAMPA_DO_NIVEL = 0,25 px por bloco, e somada à do greide
	 * (até 1 em 30) cabe no px por passo que a curva guarda. Nunca menos que o talude da rodovia.
	 */
	public static final double RAMPA_DO_NIVEL = 96;

	/**
	 * ⚑ A ALTURA DA VIA (blocos, contínua) na estação: o perfil (PerfilDoTrilho, o greide linear) e, perto de uma passagem de
	 * NÍVEL, a rampa até a pista: a diferença até o topo do acostamento (menos EMBUTIDO: o topo do trilho de lastro encontra o
	 * do trilho embutido) inteira na pista e sumindo (Greide.suave) ao longo de max(talude, RAMPA_DO_NIVEL·|diferença|) blocos
	 * depois da borda dela (a borda: |s − s_cruzamento|·sen θ = a borda da rodovia). As rampas de duas passagens perto se
	 * somam (cada uma some na ponta dela: nenhum degrau). Uma conta só, da estação: o dono, as vizinhas, a obra e os trens
	 * leem daqui. ⚑ Desde a cota do trilho (o ajuste do dono de 07/10/2026), a rodovia fica plana na cota da passagem e o perfil
	 * fica em cota − EMBUTIDO no trecho plano: a diferença é zero (medido: 5,7e-15 blocos nas 146 passagens de nível do
	 * ViaContinuaTest), e a rampa sobra só para a cota que a rodovia recusou: desde a revisão de 08/10/2026 o trilho escolhe a
	 * cota na rodovia como os de mais prioridade a deixam (PerfilDoTrilho.vista), então só o trilho que cruza a MESMA rodovia
	 * duas vezes perto (a cota encostando no próprio fixo) cai aqui: nenhum nos mundos medidos.
	 */
	public double alturaDaVia(double s) {
		double h = this.perfil.altura(s);
		for (Zona z : this.zonas) {
			if (z.tipo() != Tipo.NIVEL || z.deTrilho()) {
				continue;
			}
			double sen = Math.max(0.05, StrictMath.sin(StrictMath.toRadians(z.teta())));
			double dif = (s < z.sTrilho() ? z.difAntes() : z.difDepois()) - EMBUTIDO;
			double fora = Math.abs(s - z.sTrilho()) - Povoados.Via.RODOVIA.borda / sen;
			double rampa = Math.max(Estrada.TALUDE / sen, RAMPA_DO_NIVEL * Math.abs(dif));
			if (fora >= rampa) {
				continue;
			}
			h += dif * (1 - Greide.suave(Math.max(0, fora) / rampa));
		}
		return h;
	}

	/**
	 * ⚑ O topo do lastro (px absolutos, inteiro) na BORDA de um passo, na estação b: a altura da via arredondada ao px. É o
	 * número que os dois donos vizinhos dividem: o de trás acaba nele e o da frente começa nele (a via contínua).
	 */
	public int topoNaBorda(double b) {
		return (int) Math.round(16 * this.alturaDaVia(b));
	}

	/**
	 * ⚑ O TOPO DO LASTRO CONTÍNUO (px, com fração) na estação s: em linha reta entre as bordas do passo do dono que a
	 * contém (Desenho.passo), o mesmo plano que o modelo desenha. O topo do trilho é este mais o TOPO_DO_TRILHO: é A
	 * função da altura do trilho, para os trens, as máquinas e os testes.
	 */
	public double topoDoLastro(double s) {
		Desenho.Passo p = Desenho.passo(this.trilho, s);
		int a = this.topoNaBorda(p.de());
		int b = this.topoNaBorda(p.ate());
		double u = Math.max(0, Math.min(1, (s - p.de()) / (p.ate() - p.de())));
		return a + (b - a) * u;
	}

	/**
	 * As bordas do dono {entrada, saída} (px absolutos) na orientação da forma: a ENTRADA é a borda da ponta −u da forma
	 * (GeometriaDoTrilho.pontasDoPasso), que pode ser a de estação maior quando o trilho anda contra o u.
	 */
	public int[] bordasDoDono(Desenho.Dono d, int forma) {
		Desenho.Passo p = Desenho.passo(this.trilho, d.estacao());
		int a = this.topoNaBorda(p.de());
		int b = this.topoNaBorda(p.ate());
		return paraFrente(p, forma) ? new int[] {a, b} : new int[] {b, a};
	}

	/**
	 * A forma é desenhada no sentido das estações (a entrada, a ponta −u dela, fica no começo do passo)? Na reta e na corda,
	 * pelo rumo da perna contra o u da direção; na dobra, pelo rumo de quem chega contra o u do meio que chega na forma.
	 */
	static boolean paraFrente(Desenho.Passo p, int forma) {
		FormasDoTrilho.Forma f = FormasDoTrilho.forma(forma);
		int[] v;
		double[] u;
		if (f.tipo() == FormasDoTrilho.Tipo.DOBRA) {
			v = Roteador.vetor(p.rumoQueChega());
			u = FormasDoTrilho.unitario(f.lado() == 0 ? f.direcao() : f.direcao() + 1);
		} else {
			v = Roteador.vetor(p.rumoQueSai());
			u = FormasDoTrilho.unitario(f.direcao());
		}
		return v[0] * u[0] + v[1] * u[1] > 0;
	}

	/**
	 * O topo (px, de 2 em 2) das camadas na estação: o da coluna vizinha de um dono com o topo do lastro aqui
	 * (GeometriaDoTrilho.topoDaVizinha), a referência da berma (− 8) e do talude.
	 */
	public int topo(double s) {
		return GeometriaDoTrilho.topoDaVizinha(this.topoNaBorda(s));
	}

	/** A zona de passagem que contém a estação (a primeira, pela estação do cruzamento), ou null. */
	public Zona zona(double s) {
		for (Zona z : this.zonas) {
			if (z.contem(s)) {
				return z;
			}
		}
		return null;
	}

	/** A zona de NÍVEL que contém a estação, ou null. */
	public Zona nivel(double s) {
		for (Zona z : this.zonas) {
			if (z.tipo() == Tipo.NIVEL && z.contem(s)) {
				return z;
			}
		}
		return null;
	}

	/** Aqui a via fica inteira: perto das pontas e nas zonas de NÍVEL. */
	public boolean inteiro(double s) {
		return s < INTEIRO_NAS_PONTAS || s > this.trilho.trecho().comprimento() - INTEIRO_NAS_PONTAS || this.nivel(s) != null;
	}

	/** A ponte que contém a estação, ou null. */
	public Ponte ponte(double s) {
		for (Ponte p : this.pontes) {
			if (s >= p.s0() && s <= p.s1()) {
				return p;
			}
		}
		return null;
	}

	/** O túnel que contém a estação, ou null. */
	public Tunel tunel(double s) {
		for (Tunel t : this.tuneis) {
			if (s >= t.s0() && s <= t.s1()) {
				return t;
			}
		}
		return null;
	}

	/** O pedaço arrancado que contém a estação (fora das partes inteiras), ou null. */
	public Arrancado arrancado(double s) {
		if (this.inteiro(s)) {
			return null;
		}
		for (Arrancado a : this.arrancados) {
			if (s >= a.s0() && s <= a.s1()) {
				return a;
			}
		}
		return null;
	}

	/** Quanto a via está coberta de areia ou poeira na estação, se a célula dela for coberta (de 0 a COBERTURA_MAXIMA). */
	public double cobre(double s) {
		if (this.inteiro(s)) {
			return 0;
		}
		long k = (long) Math.floor(s / CADA_COBERTURA);
		double centro = k * CADA_COBERTURA + 10 + this.povoados.dado(this.sementeDoEstrago, k, C_COBRE_CENTRO) * (CADA_COBERTURA - 20);
		double meia = 5 + this.povoados.dado(this.sementeDoEstrago, k, C_COBRE_MEIA) * 12;
		return COBERTURA_MAXIMA * Math.max(0, 1 - Math.abs(s - centro) / meia);
	}

	/**
	 * O dado da célula de cobertura da estação (de 0 a 1): coberta se ficar abaixo de CHANCE_COBERTURA vezes a chance do
	 * bioma (o Trilhos sabe o bioma: 1,6 no arenoso, 0,6 no de terra).
	 */
	public double sorteDaCobertura(double s) {
		return this.povoados.dado(this.sementeDoEstrago, (long) Math.floor(s / CADA_COBERTURA), C_COBRE);
	}

	/** A pose do trilho solto i do pedaço (erguido em 25%). */
	public boolean erguido(Arrancado a, int i) {
		return this.povoados.dado(this.sementeDoEstrago, Math.round(a.s0() * 8) + i, C_SOLTO_POSE) < 0.25;
	}

	// ---------------------------------------------------------------------------------- a conta
	private List<Ponte> calcularPontes() {
		List<Ponte> saida = new ArrayList<>();
		int i = 0;
		for (TrechoDeObra o : this.perfil.obras()) {
			if (o.obra() != Obra.VIADUTO) {
				continue;
			}
			long k = i++;
			double s0 = o.s0();
			double s1 = o.s1();
			boolean sobre = false;
			boolean sob = false;
			for (Zona z : this.zonas) {
				boolean toca = z.sTrilho() + z.zona() >= s0 && z.sTrilho() - z.zona() <= s1;
				sobre |= toca && z.tipo() == Tipo.POR_CIMA;
				sob |= toca && z.tipo() == Tipo.POR_BAIXO;
			}
			// debaixo da ponte da rodovia (POR_BAIXO), nem treliça (o banzo de cima, em Y + 5, bateria no tabuleiro dela) nem
			// vão caído (o entulho cairia na pista dela, e a borda partida ficaria sem o pilar que a faixa dela não deixa pôr)
			// (⛑ 07/10/2026, a revisão)
			boolean fica = sobre || sob;
			int[] eixo = this.eixoReto(s0, s1);
			boolean trelica = !fica && eixo != null && s1 - s0 <= TRELICA_ATE && this.dadoObra(k, C_TRELICA) < CHANCE_TRELICA;
			List<Double> apoios = new ArrayList<>();
			apoios.add(s0);
			if (trelica) {
				if (s1 - s0 > TRELICA_SEM_PILAR) {
					apoios.add((s0 + s1) / 2);
				}
			} else {
				double vao = VAO_DE + this.dadoObra(k, C_VAO) * (VAO_ATE - VAO_DE);
				int n = Math.max(1, (int) Math.round((s1 - s0) / vao));
				for (int j = 1; j < n; j++) {
					apoios.add(s0 + (s1 - s0) * j / n);
				}
			}
			apoios.add(s1);
			double[] a = new double[apoios.size()];
			for (int j = 0; j < a.length; j++) {
				a[j] = apoios.get(j);
			}
			boolean[] caidos = new boolean[a.length - 1];
			double comprimento = this.trilho.trecho().comprimento();
			for (int j = 0; j < caidos.length; j++) {
				boolean longeDasPontas = a[j] > INTEIRO_NAS_PONTAS && a[j + 1] < comprimento - INTEIRO_NAS_PONTAS;
				caidos[j] = !fica && longeDasPontas && this.povoados.dado(this.sementeDasObras, k * 64 + j, C_VAO_CAIDO) < CHANCE_VAO_CAIDO;
			}
			saida.add(new Ponte(s0, s1, trelica, sobre, this.dadoObra(k, C_MARTELO) < CHANCE_MARTELO, this.dadoObra(k, C_GRADE) < CHANCE_GRADE, a,
					caidos, eixo == null ? -1 : eixo[0], eixo == null ? 0 : eixo[1]));
		}
		return List.copyOf(saida);
	}

	/**
	 * Se o trecho [s0, s1] fica todo numa perna reta de 0° ou 90° (rumo32 0, 8, 16 ou 24): {eixo (0: x, 1: z), a menor
	 * coordenada do mundo da ponte nesse eixo}; senão null.
	 */
	private int[] eixoReto(double s0, double s1) {
		for (Perna p : this.trilho.pernas()) {
			if (s0 >= p.s0() - 1e-6 && s1 <= p.s0() + p.comprimento() + 1e-6) {
				if (p.rumo() % 8 != 0) {
					return null;
				}
				boolean emX = p.dx() != 0;
				double[] a = Povoados.pontoNaEstacao(this.trilho.trecho(), s0);
				double[] b = Povoados.pontoNaEstacao(this.trilho.trecho(), s1);
				int inicio = (int) Math.floor(emX ? Math.min(a[0], b[0]) : Math.min(a[1], b[1]));
				return new int[] {emX ? 0 : 1, inicio};
			}
		}
		return null;
	}

	private List<Tunel> calcularTuneis() {
		List<Tunel> saida = new ArrayList<>();
		int i = 0;
		double comprimento = this.trilho.trecho().comprimento();
		for (TrechoDeObra o : this.perfil.obras()) {
			if (o.obra() != Obra.TUNEL) {
				continue;
			}
			long k = i++;
			double s0 = o.s0();
			double s1 = o.s1();
			double nicho = NICHO_DE + this.dadoObra(k, C_NICHO) * (NICHO_ATE - NICHO_DE);
			double primeiro = s0 + 6 + this.dadoObra(k + 7, C_NICHO) * nicho;
			double entulhoA = this.dadoObra(2 * k, C_BOCA) < CHANCE_BOCA_ENTULHADA && s0 > INTEIRO_NAS_PONTAS
					? 6 + this.dadoObra(2 * k, C_BOCA_FUNDO) * 6 : 0;
			double entulhoB = this.dadoObra(2 * k + 1, C_BOCA) < CHANCE_BOCA_ENTULHADA && s1 < comprimento - INTEIRO_NAS_PONTAS
					? 6 + this.dadoObra(2 * k + 1, C_BOCA_FUNDO) * 6 : 0;
			List<double[]> desabamentos = new ArrayList<>();
			for (long c = 0; s0 + c * CADA_DESABAMENTO < s1; c++) {
				long chave = k * 4096 + c;
				if (this.dadoObra(chave, C_DESABA) >= CHANCE_DESABAMENTO) {
					continue;
				}
				double tamanho = 6 + this.dadoObra(chave, C_DESABA_TAMANHO) * 8;
				double centro = s0 + c * CADA_DESABAMENTO + tamanho / 2 + this.dadoObra(chave, C_DESABA_ONDE) * (CADA_DESABAMENTO - tamanho);
				if (centro + tamanho / 2 >= s1 - 2 || centro - tamanho / 2 <= s0 + 2) {
					continue;
				}
				// a via inteira nas pontas do trilho (⛑ 07/10/2026, a revisão: o túnel perto da garganta ou da agulha)
				if (centro - tamanho / 2 <= INTEIRO_NAS_PONTAS || centro + tamanho / 2 >= comprimento - INTEIRO_NAS_PONTAS) {
					continue;
				}
				desabamentos.add(new double[] {centro - tamanho / 2, centro + tamanho / 2, 2 + Math.floor(this.dadoObra(chave, C_DESABA_ALTURA) * 3)});
			}
			saida.add(new Tunel(s0, s1, this.madeira && this.dadoObra(k, C_TIJOLO) < CHANCE_TIJOLO, nicho, primeiro, entulhoA, entulhoB,
					List.copyOf(desabamentos)));
		}
		return List.copyOf(saida);
	}

	private List<Arrancado> calcularArrancados() {
		List<Arrancado> saida = new ArrayList<>();
		double comprimento = this.trilho.trecho().comprimento();
		for (long k = 0; k * CADA_ARRANCADO < comprimento; k++) {
			if (this.povoados.dado(this.sementeDoEstrago, k, C_ARRANCA) >= CHANCE_ARRANCADO * this.multiplicador) {
				continue;
			}
			double s0 = k * CADA_ARRANCADO + this.povoados.dado(this.sementeDoEstrago, k, C_ARRANCA_ONDE) * (CADA_ARRANCADO - 40);
			double s1 = s0 + 8 + this.povoados.dado(this.sementeDoEstrago, k, C_ARRANCA_TAMANHO) * 32;
			boolean soDormentes = this.povoados.dado(this.sementeDoEstrago, k, C_SO_DORMENTES) < CHANCE_SO_DORMENTES;
			int lado = 0;
			int soltos = 0;
			if (this.povoados.dado(this.sementeDoEstrago, k, C_SOLTOS) < CHANCE_SOLTOS) {
				lado = this.povoados.dado(this.sementeDoEstrago, k, C_SOLTOS_LADO) < 0.5 ? 1 : -1;
				soltos = 2 + (int) (this.povoados.dado(this.sementeDoEstrago, k, C_SOLTOS_QUANTOS) * 5);
			}
			saida.add(new Arrancado(s0, s1, soDormentes, lado, soltos));
		}
		return List.copyOf(saida);
	}

	private double dadoObra(long b, long canal) {
		return this.povoados.dado(this.sementeDasObras, b, canal);
	}

	/** O papel do trilho tem para-choque na ponta B? (as vias do pátio e o ramal; a linha liga dois pátios) */
	public boolean temParaChoque() {
		return this.trilho.papel() == Papel.PATIO || this.trilho.papel() == Papel.RAMAL;
	}
}
