package com.devilsden.ruinas.residuos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.ruinas.residuos.AterrosSanitarios.Sitio;

/**
 * A PLANTA DE UM ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; o desenho do estudo da rua e da energia, §3.2),
 * feita uma vez a partir do sítio (AterrosSanitarios) e guardada (AterrosSanitariosDoMundo). Conta pura, numa caixa local de u (ao longo
 * da frente) e v (o fundo: v = 0 é a portaria, virada para a cidade), girada para o mundo pela frente do sítio (o jeito da Colocada da
 * indústria). O que cada coluna é (chao, alvo, topo) e as obras pequenas (DesenhosDoAterroSanitario, postas pela Colocada):
 * <ul>
 * <li>a FAIXA DA ENTRADA (v &lt; ENTRADA): a portaria (a guarita e a cancela de tubo) no meio da frente, a pista de asfalto para dentro, a
 * BALANÇA rodoviária (a laje de 3 × 16 no nível da pista, o tabuleiro de chapa, e a cabine de 2 × 3 com a janela) e a ADMINISTRAÇÃO (8 × 6);
 * o resto, o pátio de cascalho e terra batida;</li>
 * <li>o MACIÇO em degraus: os níveis de 5 de altura (2 ou 3 na metrópole), o talude de 1 em 2 e a berma de 3 com a canaleta (a meia laje de
 * concreto no pé do talude de cima); por dentro, 2 de lixo compactado e 1 de terra, em camadas (quem cava vê); as células fechadas
 * cobertas com o chão do bioma e o mato seco;</li>
 * <li>a RAMPA de cascalho na diagonal da face da frente (de 1 em 6 a 1 em 8, cortada no talude de um lado e aterrada do outro) até a FRENTE
 * DE TRABALHO, o setor do topo com o lixo à mostra (os sacos por cima são da decoração; os caminhões, do mod Carros);</li>
 * <li>os DRENOS de gás apagados (o tubo, a coroa de brita e a tampa do queimador) no topo e nas bermas, a cada 14 a 18 com o sorteio de
 * ±2 (nada em grade); 1 ou 2 LAGOAS de chorume SECAS (o talude forrado com a manta preta, o fundo de lodo seco rachado, o tubo que chega do
 * pé do maciço: nada líquido); o ALAMBRADO nos mourões, com os buracos; o CINTURÃO de árvores mortas por fora, em 2 ou 3 lados;</li>
 * <li>o ESTRAGO pelo estado do sítio: o dreno torto ou caído, a manta rasgada, a guarita sem teto.</li>
 * </ul>
 * Sem água, sem fogo (o queimador apagado), sem palavra (a balança sem visor aceso), sem mob. Os sorteios: a semente do sítio, nos canais
 * 1935 a 1959 (CANAIS; reservados no plano da variação §9.4). Todos os números são proposta do agente.
 */
public final class PlantaDoAterroSanitario {
	/** O acesso de fora: 7 de asfalto e o talude dele. */
	public static final double MEIO_ACESSO = 3.5;
	public static final double TALUDE_DO_ACESSO = 6;
	public static final int FOLGA_DO_ACESSO = (int) Math.ceil(MEIO_ACESSO + TALUDE_DO_ACESSO) + 1;
	/** A faixa da entrada (a portaria, a balança, a administração), do alambrado da frente para dentro. */
	static final int ENTRADA = 30;
	/** A rua de serviço entre o alambrado e o maciço (e entre o maciço e as lagoas). */
	static final int MARGEM = 6;
	/** A faixa das lagoas, num dos lados do maciço. */
	static final int FAIXA_DAS_LAGOAS = 28;
	/** Cada nível: o talude de 1 em 2 (TALUDE colunas para 5 de altura) e a berma; o passo é a soma. */
	static final int ALTURA_DO_NIVEL = 5;
	static final int TALUDE = 10;
	static final int BERMA = 3;
	static final int PASSO = TALUDE + BERMA;
	/** A meia largura da rampa (5 de cascalho). */
	static final double MEIA_RAMPA = 2.5;
	/** Os drenos de gás ficam a isto ou mais uns dos outros (o vizinho mais perto de 14 a ~20: o "a cada 14 a 18" do estudo, sem grade). */
	static final double LONGE_ENTRE_DRENOS = 14;
	/** O portão da frente: as colunas a até isto do meio ficam sem alambrado (a pista entra). */
	static final int MEIO_PORTAO = 4;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1935 a 1959)
	static final long C_LAGOAS = 1935;
	static final long C_LADO_DAS_LAGOAS = 1936;
	static final long C_LAGOA = 1937;
	static final long C_RAMPA = 1938;
	static final long C_FRENTE = 1939;
	static final long C_DRENO = 1940;
	static final long C_DRENO_ESTRAGO = 1941;
	static final long C_CINTURAO = 1942;
	static final long C_ARVORE = 1943;
	static final long C_OBRAS = 1944;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): as manchas do pátio, o mato seco, os buracos do alambrado, a manta rasgada. */
	static final long R_MANCHA = 1945;
	static final long R_MATO = 1946;
	static final long R_BURACO = 1947;
	static final long R_MANTA = 1948;
	static final long R_RACHADO = 1949;
	/** Os pares (sal, canal) do desenho; nenhum se repete com os do sítio nem com os de outra conta (AterrosSanitariosTest). */
	public static final long[][] CANAIS = {{AterrosSanitarios.SAL_ATERRO_SANITARIO, C_LAGOAS}, {AterrosSanitarios.SAL_ATERRO_SANITARIO, C_LADO_DAS_LAGOAS},
			{AterrosSanitarios.SAL_ATERRO_SANITARIO, C_LAGOA}, {AterrosSanitarios.SAL_ATERRO_SANITARIO, C_RAMPA},
			{AterrosSanitarios.SAL_ATERRO_SANITARIO, C_FRENTE}, {AterrosSanitarios.SAL_ATERRO_SANITARIO, C_DRENO},
			{AterrosSanitarios.SAL_ATERRO_SANITARIO, C_DRENO_ESTRAGO}, {AterrosSanitarios.SAL_ATERRO_SANITARIO, C_CINTURAO},
			{AterrosSanitarios.SAL_ATERRO_SANITARIO, C_ARVORE}, {AterrosSanitarios.SAL_ATERRO_SANITARIO, C_OBRAS}, {0, R_MANCHA}, {0, R_MATO},
			{0, R_BURACO}, {0, R_MANTA}, {0, R_RACHADO}};

	/** O que a coluna é. */
	public enum Chao {
		FORA, MISTURA, PATIO, PISTA, BALANCA, MACICO, RAMPA, FRENTE, LAGOA, CERCA, ACESSO, TALUDE
	}

	/** Um dreno de gás: a coluna do tubo (no mundo), o chão dele (o topo do maciço), a altura do tubo e se caiu (o estrago). */
	public record Dreno(int x, int z, int chao, int altura, boolean caido) {
	}

	/** Uma lagoa seca: o retângulo local (inclusivo). */
	record Lagoa(int u0, int v0, int u1, int v1) {
		boolean contem(int u, int v) {
			return u >= this.u0 && u <= this.u1 && v >= this.v0 && v <= this.v1;
		}

		int borda(int u, int v) {
			return Math.min(Math.min(u - this.u0, this.u1 - u), Math.min(v - this.v0, this.v1 - v));
		}
	}

	/** Um marco para a câmera do dev: o nome (a cena), o ponto {x, z}, o y e o rumo para olhar. */
	public record Marco(String nome, double x, double z, double y, float rumo) {
	}

	private final Sitio sitio;
	private final double[] acesso;
	private final int w;
	private final int d;
	private final int h;
	private final int niveis;
	/** O maciço, local inclusivo. */
	private final int mu0;
	private final int mv0;
	private final int mu1;
	private final int mv1;
	/** A rampa: o começo em u, o sentido (+1 ou −1), o comprimento em u e quantos blocos de u por bloco de subida. */
	private final int rampaU;
	private final int sentido;
	private final int rampaL;
	private final double grade;
	/** A frente de trabalho, local inclusiva. */
	private final int fu0;
	private final int fv0;
	private final int fu1;
	private final int fv1;
	private final List<Lagoa> lagoas = new ArrayList<>();
	private final boolean lagoasNoMais;
	private final Map<Long, Dreno> drenos = new HashMap<>();
	private final List<Dreno> listaDeDrenos = new ArrayList<>();
	/** Os lados com o cinturão de árvores (0 a frente, 1 o fundo, 2 o u menor, 3 o u maior). */
	private final boolean[] cinturao = new boolean[4];
	private final List<Colocada> obras = new ArrayList<>();
	private final List<Marco> marcos = new ArrayList<>();
	private final List<AterrosSanitariosDoMundo.LugarDoCaminhao> lugares = new ArrayList<>();
	private final boolean guaritaSemTeto;

	private PlantaDoAterroSanitario(Sitio s, double[] acesso, Povoados povoados) {
		this.sitio = s;
		this.acesso = acesso;
		this.w = s.largura();
		this.d = s.fundo();
		this.h = s.altura();
		long semente = s.semente();
		// as lagoas num dos lados (1 ou 2), o maciço no resto
		int quantas = povoados.dado(semente, 0, C_LAGOAS) < 0.45 ? 2 : 1;
		this.lagoasNoMais = povoados.dado(semente, 0, C_LADO_DAS_LAGOAS) < 0.5;
		int faixa = FAIXA_DAS_LAGOAS;
		this.mu0 = MARGEM + (this.lagoasNoMais ? 0 : faixa);
		this.mu1 = this.w - 1 - MARGEM - (this.lagoasNoMais ? faixa : 0);
		this.mv0 = ENTRADA + 4;
		this.mv1 = this.d - 1 - MARGEM;
		int largM = this.mu1 - this.mu0 + 1;
		int fundM = this.mv1 - this.mv0 + 1;
		// os níveis que cabem: a rampa (de 1 em 6 a 1 em 8) e o topo com a frente de trabalho
		int n = s.niveis();
		while (n > 1 && ((largM - 2 * PASSO * n - 10) / (double) (ALTURA_DO_NIVEL * n) < 6 || fundM < 2 * PASSO * n + 30)) {
			n--;
		}
		this.niveis = n;
		this.grade = Math.max(4, Math.min(8, (largM - 2 * PASSO * n - 10) / (double) (ALTURA_DO_NIVEL * n)));
		this.rampaL = (int) Math.round(this.grade * ALTURA_DO_NIVEL * n);
		this.sentido = povoados.dado(semente, 0, C_RAMPA) < 0.5 ? 1 : -1;
		this.rampaU = this.sentido > 0 ? this.mu0 + 8 : this.mu1 - 8;
		// a frente de trabalho: logo atrás do fim da rampa, no topo, voltada para o começo dela
		int fimU = this.rampaU + this.sentido * this.rampaL;
		int fw = 20 + (int) (povoados.dado(semente, 1, C_FRENTE) * 21);
		int fd = 20 + (int) (povoados.dado(semente, 2, C_FRENTE) * 11);
		int topo = PASSO * n - BERMA;
		fd = Math.max(8, Math.min(fd, fundM - 2 * topo - 4));
		int a = fimU;
		int b = fimU - this.sentido * fw;
		this.fu0 = Math.max(this.mu0 + topo + 2, Math.min(a, b));
		this.fu1 = Math.min(this.mu1 - topo - 2, Math.max(a, b));
		this.fv0 = this.mv0 + topo + 2;
		this.fv1 = this.fv0 + fd - 1;
		// as lagoas: na faixa do lado, a partir do começo do maciço
		int lu0 = this.lagoasNoMais ? this.mu1 + 1 + 4 : MARGEM;
		int lu1 = this.lagoasNoMais ? this.w - 1 - MARGEM : this.mu0 - 1 - 4;
		int v = this.mv0 + 2;
		for (int i = 0; i < quantas; i++) {
			int largura = Math.min(lu1 - lu0 + 1, 14 + (int) (povoados.dado(semente, i, C_LAGOA) * 7));
			int comprimento = 18 + (int) (povoados.dado(semente, i + 8, C_LAGOA) * 9);
			if (v + comprimento - 1 > this.mv1 || largura < 8) {
				break;
			}
			int du = (lu1 - lu0 + 1 - largura) / 2;
			this.lagoas.add(new Lagoa(lu0 + du, v, lu0 + du + largura - 1, v + comprimento - 1));
			v += comprimento + 4;
		}
		// o cinturão de árvores mortas em 2 ou 3 lados (nunca só a frente)
		int lados = povoados.dado(semente, 0, C_CINTURAO) < 0.5 ? 2 : 3;
		int primeiro = (int) (povoados.dado(semente, 1, C_CINTURAO) * 4);
		for (int i = 0; i < lados; i++) {
			this.cinturao[(primeiro + i) & 3] = true;
		}
		this.guaritaSemTeto = s.estado() < 0.45;
		this.drenos(povoados, semente);
		this.obras(povoados, semente);
		this.lugaresEMarcos();
	}

	/**
	 * A planta do sítio: o acesso é o primeiro candidato que não passa perto de 'lotesAEvitar' ({x0, z0, x1, z1}); sem nenhum, o aterro fica
	 * sem acesso (o asfalto nunca por dentro do lote de outro).
	 */
	public static PlantaDoAterroSanitario de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar) {
		double[] escolhido = null;
		for (double[] a : s.acessos()) {
			boolean livre = true;
			for (int[] l : lotesAEvitar) {
				if (cruza(a, l, MEIO_ACESSO + TALUDE_DO_ACESSO)) {
					livre = false;
					break;
				}
			}
			if (livre) {
				escolhido = a;
				break;
			}
		}
		return new PlantaDoAterroSanitario(s, escolhido, povoados);
	}

	// ============================================================================================ o giro (local e mundo)
	/** A coluna do mundo {x, z} da coluna local (u, v) (o jeito da Colocada: v = 0 na frente). */
	static int[] mundoDaColuna(Frente f, int x0, int z0, int w, int d, int u, int v) {
		return switch (f) {
			case NORTE -> new int[] {x0 + u, z0 + v};
			case LESTE -> new int[] {x0 + d - 1 - v, z0 + u};
			case SUL -> new int[] {x0 + w - 1 - u, z0 + d - 1 - v};
			case OESTE -> new int[] {x0 + v, z0 + w - 1 - u};
		};
	}

	/** A coluna local {u, v} da coluna do mundo (x, z). */
	static int[] local(Frente f, int x0, int z0, int w, int d, int x, int z) {
		int dx = x - x0;
		int dz = z - z0;
		return switch (f) {
			case NORTE -> new int[] {dx, dz};
			case LESTE -> new int[] {dz, d - 1 - dx};
			case SUL -> new int[] {w - 1 - dx, d - 1 - dz};
			case OESTE -> new int[] {w - 1 - dz, dx};
		};
	}

	/** O ponto contínuo do mundo {x, z} do ponto local (u, v) contínuo. */
	static double[] mundo(Frente f, int x0, int z0, int w, int d, double u, double v) {
		return switch (f) {
			case NORTE -> new double[] {x0 + u, z0 + v};
			case LESTE -> new double[] {x0 + (d - v), z0 + u};
			case SUL -> new double[] {x0 + (w - u), z0 + (d - v)};
			case OESTE -> new double[] {x0 + v, z0 + (w - u)};
		};
	}

	/** A direção do mundo {dx, dz} da direção local (du, dv). */
	static double[] direcao(Frente f, double du, double dv) {
		return switch (f) {
			case NORTE -> new double[] {du, dv};
			case LESTE -> new double[] {-dv, du};
			case SUL -> new double[] {-du, -dv};
			case OESTE -> new double[] {dv, -du};
		};
	}

	private int[] local(int x, int z) {
		return local(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, x, z);
	}

	private int[] mundoDaColuna(int u, int v) {
		return mundoDaColuna(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, u, v);
	}

	private double[] mundo(double u, double v) {
		return mundo(this.sitio.frente(), this.sitio.x0(), this.sitio.z0(), this.w, this.d, u, v);
	}

	/** O yaw do jogo (0 sul, 90 oeste) da direção local (du, dv). */
	private float yaw(double du, double dv) {
		double[] m = direcao(this.sitio.frente(), du, dv);
		return (float) Math.toDegrees(Math.atan2(-m[0], m[1]));
	}

	/** A Colocada de uma obra local com o canto (u0, v0), girada com o sítio (o u e o v dela são os do sítio). */
	private Colocada colocar(com.devilsden.ruinas.industria.Obra.Pronta obra, int u0, int v0) {
		int[] a = this.mundoDaColuna(u0, v0);
		int[] b = this.mundoDaColuna(u0 + obra.lu() - 1, v0 + obra.lv() - 1);
		return new Colocada(obra, Math.min(a[0], b[0]), Math.min(a[1], b[1]), this.h, this.sitio.frente());
	}

	// ============================================================================================ o desenho
	/** A distância de (u, v) à borda do maciço, para dentro (negativa fora): a do retângulo, em colunas. */
	private int dentroDoMacico(int u, int v) {
		return Math.min(Math.min(u - this.mu0, this.mu1 - u), Math.min(v - this.mv0, this.mv1 - v));
	}

	/** O perfil dos degraus a 'dd' colunas da borda do maciço: H fora; o talude de 1 em 2, a berma e o topo plano. */
	int perfil(int dd) {
		if (dd < 0) {
			return this.h;
		}
		int j = dd / PASSO;
		int r = dd % PASSO;
		if (j >= this.niveis || j == this.niveis - 1 && r >= TALUDE) {
			return this.h + ALTURA_DO_NIVEL * this.niveis;
		}
		return this.h + ALTURA_DO_NIVEL * j + Math.min(ALTURA_DO_NIVEL, r / 2 + 1);
	}

	/** O topo do maciço (o plano de cima). */
	public int topoDoMacico() {
		return this.h + ALTURA_DO_NIVEL * this.niveis;
	}

	/** A coluna é a berma (o plano entre dois taludes), e o r dela (TALUDE a PASSO − 1)? −1 se não. */
	private int berma(int dd) {
		if (dd < 0) {
			return -1;
		}
		int j = dd / PASSO;
		int r = dd % PASSO;
		return j < this.niveis - 1 && r >= TALUDE ? r : -1;
	}

	/** O t da rampa (a distância em u do começo, no sentido dela), ou −1 fora do comprimento. */
	private double tDaRampa(int u) {
		double t = (u - this.rampaU) * this.sentido;
		return t < 0 || t > this.rampaL ? -1 : t;
	}

	/** O centro da rampa (a distância da borda da frente do maciço) para o t: a reta da face, 13 colunas por nível de 5. */
	private double centroDaRampa(double t) {
		return (PASSO / (double) ALTURA_DO_NIVEL) * (t / this.grade) - 1;
	}

	/** A altura da rampa no t (degraus de 1 bloco a cada 'grade' colunas). */
	private int alturaDaRampa(double t) {
		return this.h + Math.min(ALTURA_DO_NIVEL * this.niveis, (int) Math.floor(t / this.grade));
	}

	private boolean naFrente(int u, int v) {
		return u >= this.fu0 && u <= this.fu1 && v >= this.fv0 && v <= this.fv1;
	}

	private Lagoa lagoa(int u, int v) {
		for (Lagoa l : this.lagoas) {
			if (l.contem(u, v)) {
				return l;
			}
		}
		return null;
	}

	/** A pista de dentro: do portão até a frente do maciço (asfalto, 7 de largura) e a rua de serviço até o começo da rampa (cascalho). */
	private boolean naPista(int u, int v) {
		int meio = this.w / 2;
		if (Math.abs(u - meio) <= 3 && v >= 0 && v <= this.mv0 - 4) {
			return true;
		}
		int ua = Math.min(meio, this.rampaU);
		int ub = Math.max(meio, this.rampaU);
		return v >= this.mv0 - 6 && v <= this.mv0 - 2 && u >= ua - 2 && u <= ub + 2;
	}

	/** A balança rodoviária: a faixa de 3 × 16 na mão de quem entra (a laje no nível da pista). */
	private boolean naBalanca(int u, int v) {
		int meio = this.w / 2;
		return u >= meio && u <= meio + 2 && v >= 8 && v <= 23;
	}

	/** A cerca (o alambrado): a borda do núcleo, menos o portão da frente. */
	private boolean naCerca(int u, int v) {
		boolean borda = u == 0 || u == this.w - 1 || v == 0 || v == this.d - 1;
		return borda && !(v == 0 && Math.abs(u - this.w / 2) <= MEIO_PORTAO);
	}

	/** O que a coluna é. */
	public Chao chao(int x, int z) {
		if (this.sitio.noNucleo(x, z)) {
			int[] uv = this.local(x, z);
			int u = uv[0];
			int v = uv[1];
			if (this.naCerca(u, v)) {
				return Chao.CERCA;
			}
			if (this.lagoa(u, v) != null) {
				return Chao.LAGOA;
			}
			int dd = this.dentroDoMacico(u, v);
			if (dd >= 0) {
				if (this.naFrente(u, v)) {
					return Chao.FRENTE;
				}
				double t = this.tDaRampa(u);
				if (t >= 0 && Math.abs((v - this.mv0) - this.centroDaRampa(t)) <= MEIA_RAMPA) {
					return Chao.RAMPA;
				}
				return Chao.MACICO;
			}
			double t = this.tDaRampa(u);
			if (t >= 0 && Math.abs((v - this.mv0) - this.centroDaRampa(t)) <= MEIA_RAMPA) {
				return Chao.RAMPA;
			}
			if (this.naBalanca(u, v)) {
				return Chao.BALANCA;
			}
			return this.naPista(u, v) ? Chao.PISTA : Chao.PATIO;
		}
		double dAc = this.distanciaAoAcesso(x + 0.5, z + 0.5);
		if (dAc <= MEIO_ACESSO) {
			return Chao.ACESSO;
		}
		if (dAc <= MEIO_ACESSO + TALUDE_DO_ACESSO) {
			return Chao.TALUDE;
		}
		if (this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5) <= AterrosSanitarios.MISTURA) {
			return Chao.MISTURA;
		}
		return Chao.FORA;
	}

	/** O y do topo do chão da coluna, dado o natural. */
	public int alvo(int x, int z, int natural) {
		Chao c = this.chao(x, z);
		switch (c) {
			case FORA -> {
				return natural;
			}
			case ACESSO -> {
				return this.alturaDoAcesso(x + 0.5, z + 0.5);
			}
			case TALUDE -> {
				double dAc = this.distanciaAoAcesso(x + 0.5, z + 0.5);
				double t = suave((dAc - MEIO_ACESSO) / TALUDE_DO_ACESSO);
				int base = this.alturaDoAcesso(x + 0.5, z + 0.5);
				double fora = this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5);
				int alvoDaMistura = fora <= AterrosSanitarios.MISTURA ? this.misturado(fora, natural) : natural;
				return (int) Math.round(base + (alvoDaMistura - base) * t);
			}
			case MISTURA -> {
				return this.misturado(this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5), natural);
			}
			default -> {
				int[] uv = this.local(x, z);
				return this.alvoLocal(uv[0], uv[1], c);
			}
		}
	}

	/** O y do topo na coluna local do núcleo (o maciço, a rampa e o corte e o aterro dela, a frente, a lagoa, o pátio). */
	int alvoLocal(int u, int v, Chao c) {
		int dd = this.dentroDoMacico(u, v);
		int perfil = this.perfil(dd);
		switch (c) {
			case LAGOA -> {
				Lagoa l = this.lagoa(u, v);
				return this.h - Math.min(3, l.borda(u, v));
			}
			case FRENTE -> {
				return this.topoDoMacico() - 1;
			}
			case RAMPA -> {
				return this.alturaDaRampa(this.tDaRampa(u));
			}
			default -> {
				// perto da rampa: o corte (do lado de cima) e o aterro (do lado de baixo), de 1 em 1, até encontrar o perfil
				double t = this.tDaRampa(u);
				if (t >= 0 && (c == Chao.MACICO || c == Chao.PATIO || c == Chao.PISTA)) {
					double fora = (v - this.mv0) - this.centroDaRampa(t);
					int hr = this.alturaDaRampa(t);
					if (fora > MEIA_RAMPA) {
						return Math.min(perfil, hr + (int) Math.ceil(fora - MEIA_RAMPA));
					}
					if (fora < -MEIA_RAMPA) {
						return Math.max(perfil, hr - (int) Math.ceil(-MEIA_RAMPA - fora));
					}
				}
				return perfil;
			}
		}
	}

	/** O que vai no topo da coluna do maciço: a canaleta (a meia laje de concreto no pé do talude de cima, na berma)? */
	public boolean canaleta(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return false;
		}
		int[] uv = this.local(x, z);
		return this.berma(this.dentroDoMacico(uv[0], uv[1])) == PASSO - 1;
	}

	/** A camada de terra no meio do lixo (a cada 3 de altura, 2 de lixo e 1 de terra, contando de H)? */
	public boolean camadaDeTerra(int y) {
		return Math.floorMod(y - this.h, 3) == 0;
	}

	/** A lagoa: a coluna é o talude forrado (a manta por cima) ou o fundo (o lodo seco)? 0 fora, 1 o talude, 2 o fundo. */
	public int lagoaEm(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return 0;
		}
		int[] uv = this.local(x, z);
		Lagoa l = this.lagoa(uv[0], uv[1]);
		if (l == null) {
			return 0;
		}
		return l.borda(uv[0], uv[1]) >= 3 ? 2 : 1;
	}

	/** O tubo que chega do pé do maciço na lagoa (deitado, no meio dela, ao longo de u): o eixo do mundo é x? null se a coluna não tem. */
	public Boolean tuboDaLagoa(int x, int z) {
		if (!this.sitio.noNucleo(x, z) || this.lagoas.isEmpty()) {
			return null;
		}
		int[] uv = this.local(x, z);
		Lagoa l = this.lagoas.get(0);
		int vm = (l.v0() + l.v1()) / 2;
		boolean entre = this.lagoasNoMais ? uv[0] > this.mu1 && uv[0] < l.u0() : uv[0] > l.u1() && uv[0] < this.mu0;
		if (uv[1] != vm || !entre) {
			return null;
		}
		double[] dir = direcao(this.sitio.frente(), 1, 0);
		return Math.abs(dir[0]) > 0.5;
	}

	/**
	 * O ALAMBRADO na coluna da cerca: 0 nada (fora da cerca, ou o portão), 1 o mourão (nos cantos e a cada 4), 2 o painel correndo ao longo
	 * de x do mundo, 3 ao longo de z. Os buracos são do chunk (o ruído da coluna).
	 */
	public int alambrado(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return 0;
		}
		int[] uv = this.local(x, z);
		int u = uv[0];
		int v = uv[1];
		if (!this.naCerca(u, v)) {
			return 0;
		}
		boolean aoLongoDeU = v == 0 || v == this.d - 1;
		boolean canto = (u == 0 || u == this.w - 1) && (v == 0 || v == this.d - 1);
		if (canto || Math.floorMod(aoLongoDeU ? u : v, 4) == 0) {
			return 1;
		}
		double[] dir = direcao(this.sitio.frente(), aoLongoDeU ? 1 : 0, aoLongoDeU ? 0 : 1);
		return Math.abs(dir[0]) > 0.5 ? 2 : 3;
	}

	/** O dreno cuja coluna é esta, ou null. */
	public Dreno dreno(int x, int z) {
		return this.drenos.get(chave(x, z));
	}

	/** A coluna é da coroa de brita de algum dreno de pé (as 8 em volta)? */
	public boolean coroa(int x, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				Dreno dr = this.drenos.get(chave(x + dx, z + dz));
				if ((dx != 0 || dz != 0) && dr != null && !dr.caido()) {
					return true;
				}
			}
		}
		return false;
	}

	/** A árvore morta do cinturão nesta coluna (a altura do tronco), ou 0. Por fora do alambrado, a 3 ou 4 dele, uma a cada 6 a 9. */
	public int arvore(int x, int z, Povoados povoados) {
		Sitio s = this.sitio;
		if (s.noNucleo(x, z) || s.distanciaAoNucleo(x + 0.5, z + 0.5) > 5) {
			return 0;
		}
		int[] uv = this.local(x, z);
		int u = uv[0];
		int v = uv[1];
		int lado;
		int ao;
		int fora;
		if (v < 0 && u >= 0 && u < this.w) {
			lado = 0;
			ao = u;
			fora = -v;
		} else if (v >= this.d && u >= 0 && u < this.w) {
			lado = 1;
			ao = u;
			fora = v - this.d + 1;
		} else if (u < 0 && v >= 0 && v < this.d) {
			lado = 2;
			ao = v;
			fora = -u;
		} else if (u >= this.w && v >= 0 && v < this.d) {
			lado = 3;
			ao = v;
			fora = u - this.w + 1;
		} else {
			return 0;
		}
		if (!this.cinturao[lado] || lado == 0 && Math.abs(u - this.w / 2) < 16) {
			return 0;
		}
		long k = s.semente() ^ lado * 0x9E37L;
		int passo = 7;
		int i = Math.floorDiv(ao, passo);
		int desvio = (int) (povoados.dado(k, i, C_ARVORE) * 3);
		int qualFora = 3 + (int) (povoados.dado(k, i + 4096, C_ARVORE) * 2);
		if (ao != i * passo + desvio || fora != qualFora || povoados.dado(k, i + 8192, C_ARVORE) < 0.2) {
			return 0;
		}
		return 2 + (int) (povoados.dado(k, i + 12288, C_ARVORE) * 4);
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * Os drenos: no topo, sorteados um a um e aceitos só a LONGE_ENTRE_DRENOS ou mais dos outros (a amostra de Poisson: o vizinho mais perto
	 * fica de 14 a ~20, nada em grade), e ao longo de cada berma (a cada 14 a 18, um em cada quatro pulado), longe da rampa, da frente de
	 * trabalho e das bordas. O estrago: caído com a chance (1 − estado) × 0,5.
	 */
	private void drenos(Povoados povoados, long semente) {
		int topo = PASSO * this.niveis - BERMA;
		int u0 = this.mu0 + topo + 3;
		int u1 = this.mu1 - topo - 3;
		int v0 = this.mv0 + topo + 3;
		int v1 = this.mv1 - topo - 3;
		int tentativas = Math.max(0, (u1 - u0 + 1) * (v1 - v0 + 1)) / 120;
		for (int i = 0; i < tentativas; i++) {
			int u = u0 + (int) (povoados.dado(semente, i, C_DRENO) * (u1 - u0 + 1));
			int v = v0 + (int) (povoados.dado(semente, i + 65536, C_DRENO) * (v1 - v0 + 1));
			this.talvezUmDreno(povoados, semente, u, v, i);
		}
		int i = tentativas;
		for (int j = 0; j < this.niveis - 1; j++) {
			int dd = j * PASSO + TALUDE + 1;
			int[][] cantos = {{this.mu0 + dd, this.mv0 + dd}, {this.mu1 - dd, this.mv0 + dd}, {this.mu1 - dd, this.mv1 - dd}, {this.mu0 + dd, this.mv1 - dd}};
			for (int lado = 0; lado < 4; lado++) {
				int[] a = cantos[lado];
				int[] b = cantos[(lado + 1) & 3];
				int comprimento = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]);
				double s = 6 + povoados.dado(semente, i, C_DRENO) * 8;
				while (s < comprimento - 6) {
					double f = s / comprimento;
					if (povoados.dado(semente, i + 65536, C_DRENO_ESTRAGO) >= 0.25) {
						this.talvezUmDreno(povoados, semente, (int) Math.round(a[0] + (b[0] - a[0]) * f), (int) Math.round(a[1] + (b[1] - a[1]) * f), i);
					}
					s += 14 + povoados.dado(semente, i + 4096, C_DRENO) * 4;
					i++;
				}
			}
		}
	}

	private void talvezUmDreno(Povoados povoados, long semente, int u, int v, int i) {
		int dd = this.dentroDoMacico(u, v);
		if (dd < 0) {
			return;
		}
		boolean plano = this.perfil(dd) == this.topoDoMacico() || this.berma(dd) >= 0;
		if (!plano || this.naFrente(u, v) || Math.abs(u - this.fu0) < 3 && v >= this.fv0 - 3 && v <= this.fv1 + 3
				|| Math.abs(u - this.fu1) < 3 && v >= this.fv0 - 3 && v <= this.fv1 + 3) {
			return;
		}
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (this.perfil(this.dentroDoMacico(u + a, v + b)) != this.perfil(dd) || this.naFrente(u + a, v + b)) {
					return;
				}
			}
		}
		double t = this.tDaRampa(u);
		for (int k = -4; k <= 4 && t >= 0; k++) {
			double tk = this.tDaRampa(u + k);
			if (tk >= 0 && Math.abs((v - this.mv0) - this.centroDaRampa(tk)) <= MEIA_RAMPA + 4) {
				return;
			}
		}
		int[] p = this.mundoDaColuna(u, v);
		for (Dreno o : this.listaDeDrenos) {
			if (Math.hypot(o.x() - p[0], o.z() - p[1]) < LONGE_ENTRE_DRENOS) {
				return;
			}
		}
		int altura = povoados.dado(semente, i, C_DRENO_ESTRAGO) < 0.5 ? 2 : 3;
		boolean caido = povoados.dado(semente, i + 4096, C_DRENO_ESTRAGO) < (1 - this.sitio.estado()) * 0.5;
		Dreno dr = new Dreno(p[0], p[1], this.perfil(dd), altura, caido);
		this.drenos.put(chave(p[0], p[1]), dr);
		this.listaDeDrenos.add(dr);
	}

	/** As obras pequenas da faixa da entrada (a guarita, a cancela, a cabine da balança e a administração). */
	private void obras(Povoados povoados, long semente) {
		int meio = this.w / 2;
		double e = this.sitio.estado();
		long so = Povoados.mistura(semente ^ C_OBRAS);
		this.obras.add(this.colocar(DesenhosDoAterroSanitario.guarita(so, e, this.guaritaSemTeto), meio + 6, 1));
		this.obras.add(this.colocar(DesenhosDoAterroSanitario.cancela(so, e), meio - 4, 4));
		this.obras.add(this.colocar(DesenhosDoAterroSanitario.cabine(so, e), meio + 4, 14));
		this.obras.add(this.colocar(DesenhosDoAterroSanitario.administracao(so, e), meio - 16, 5));
	}

	private void lugaresEMarcos() {
		double tMeio = this.rampaL / 2.0;
		double[] r = this.mundo(this.rampaU + this.sentido * tMeio + 0.5, this.mv0 + this.centroDaRampa(tMeio) + 0.5);
		float aoLongo = this.yaw(this.sentido, PASSO / (double) ALTURA_DO_NIVEL / this.grade);
		int yRampa = this.alturaDaRampa(tMeio) + 1;
		this.lugares.add(new AterrosSanitariosDoMundo.LugarDoCaminhao(r[0], r[1], yRampa, aoLongo, AterrosSanitariosDoMundo.Cena.RAMPA));
		double[] f = this.mundo((this.fu0 + this.fu1 + 1) / 2.0, this.fv0 + 3.5);
		this.lugares.add(new AterrosSanitariosDoMundo.LugarDoCaminhao(f[0], f[1], this.topoDoMacico(), this.yaw(0, -1),
				AterrosSanitariosDoMundo.Cena.PLATAFORMA));
		if (this.sitio.estado() < 0.6) {
			double[] q = this.mundo(this.rampaU - this.sentido * 6 + 0.5, this.mv0 - 4.5);
			this.lugares.add(new AterrosSanitariosDoMundo.LugarDoCaminhao(q[0], q[1], this.h + 1, this.yaw(1, 0.4), AterrosSanitariosDoMundo.Cena.TOMBADO));
		}
		int meio = this.w / 2;
		float paraDentro = this.yaw(0, 1);
		double[] c = this.mundo(this.w / 2.0, this.d / 2.0);
		this.marcos.add(new Marco("inteiro", c[0], c[1], this.topoDoMacico(), paraDentro));
		double[] p = this.mundo(meio + 0.5, 2.5);
		this.marcos.add(new Marco("portaria", p[0], p[1], this.h + 1, paraDentro));
		double[] b = this.mundo(meio + 1.5, 16);
		this.marcos.add(new Marco("balanca", b[0], b[1], this.h + 1, paraDentro));
		double[] a = this.mundo(meio - 12, 8);
		this.marcos.add(new Marco("administracao", a[0], a[1], this.h + 2, paraDentro));
		double[] dg = this.mundo((this.mu0 + this.mu1) / 2.0 + this.sentido * -20, this.mv0 + PASSO / 2.0);
		this.marcos.add(new Marco("degraus", dg[0], dg[1], this.h + ALTURA_DO_NIVEL, paraDentro));
		this.marcos.add(new Marco("rampa", r[0], r[1], yRampa, aoLongo));
		this.marcos.add(new Marco("frente", f[0], f[1], this.topoDoMacico(), this.yaw(0, 1)));
		for (Dreno dr : this.listaDeDrenos) {
			this.marcos.add(new Marco("drenos", dr.x() + 0.5, dr.z() + 0.5, dr.chao() + 1, paraDentro));
		}
		for (Lagoa l : this.lagoas) {
			double[] q = this.mundo((l.u0() + l.u1() + 1) / 2.0, (l.v0() + l.v1() + 1) / 2.0);
			this.marcos.add(new Marco("lagoa", q[0], q[1], this.h - 2, paraDentro));
		}
		double[] k = this.mundo(this.cinturao[2] ? -4 : this.w + 4, this.d / 2.0);
		this.marcos.add(new Marco("cinturao", k[0], k[1], this.h + 2, this.yaw(this.cinturao[2] ? 1 : -1, 0)));
	}

	// ============================================================================================ o acesso
	/** O acesso {px, pz, kx, kz, jx, jz, ...} (a portaria, a curva, a junção) passa a menos de 'folga' do retângulo l? */
	public static boolean cruza(double[] a, int[] l, double folga) {
		for (int k = 0; k <= 2; k += 2) {
			double comprimento = Math.hypot(a[k + 2] - a[k], a[k + 3] - a[k + 1]);
			int n = (int) Math.ceil(comprimento);
			for (int i = 0; i <= n; i++) {
				double t = n == 0 ? 0 : (double) i / n;
				if (Industrias.distancia(l[0], l[1], l[2], l[3], a[k] + (a[k + 2] - a[k]) * t, a[k + 1] + (a[k + 3] - a[k + 1]) * t) < folga) {
					return true;
				}
			}
		}
		return false;
	}

	/** O comprimento do acesso: a saída reta da portaria até a curva, mais a reta da curva até a junção. */
	public static double comprimento(double[] a) {
		return Math.hypot(a[2] - a[0], a[3] - a[1]) + Math.hypot(a[4] - a[2], a[5] - a[3]);
	}

	/** Soma ao alcance {x0, z0, x1, z1} os três pontos do acesso, com a folga do asfalto e do talude. */
	static void somarAoAlcance(int[] a, double[] t) {
		int f = FOLGA_DO_ACESSO;
		for (int k = 0; k <= 4; k += 2) {
			a[0] = Math.min(a[0], (int) Math.floor(t[k]) - f);
			a[1] = Math.min(a[1], (int) Math.floor(t[k + 1]) - f);
			a[2] = Math.max(a[2], (int) Math.floor(t[k]) + f);
			a[3] = Math.max(a[3], (int) Math.floor(t[k + 1]) + f);
		}
	}

	public double distanciaAoAcesso(double px, double pz) {
		double[] a = this.acesso;
		if (a == null) {
			return Double.MAX_VALUE;
		}
		return Math.min(Roteador.distanciaAoSegmento(px, pz, a[0], a[1], a[2], a[3]), Roteador.distanciaAoSegmento(px, pz, a[2], a[3], a[4], a[5]));
	}

	/** A altura do asfalto do acesso no ponto: de H na portaria até a da junção, em rampa pelo comprimento. */
	public int alturaDoAcesso(double px, double pz) {
		double[] a = this.acesso;
		if (a == null) {
			return this.h;
		}
		double l1 = Math.hypot(a[2] - a[0], a[3] - a[1]);
		double total = comprimento(a);
		boolean noPrimeiro = Roteador.distanciaAoSegmento(px, pz, a[0], a[1], a[2], a[3]) <= Roteador.distanciaAoSegmento(px, pz, a[2], a[3], a[4], a[5]);
		int k = noPrimeiro ? 0 : 2;
		double dx = a[k + 2] - a[k];
		double dz = a[k + 3] - a[k + 1];
		double l2 = dx * dx + dz * dz;
		double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - a[k]) * dx + (pz - a[k + 1]) * dz) / l2));
		double ao = noPrimeiro ? t * l1 : l1 + t * Math.sqrt(l2);
		double u = total < 1e-9 ? 0 : ao / total;
		return (int) Math.round(this.h + (this.alturaDaJuncao() - this.h) * u);
	}

	private int misturado(double dist, int natural) {
		double t = suave(dist / AterrosSanitarios.MISTURA);
		return (int) Math.round(this.h + (natural - this.h) * t);
	}

	private static double suave(double u) {
		double t = Math.max(0, Math.min(1, u));
		return t * t * (3 - 2 * t);
	}

	// ============================================================================================ o que os outros leem
	public Sitio sitio() {
		return this.sitio;
	}

	public Povoado cidade() {
		return this.sitio.cidade();
	}

	/** A altura H do núcleo (o pátio). */
	public int altura() {
		return this.h;
	}

	/** Os níveis do maciço que couberam (o sítio pede 2 ou 3; a rampa e o topo decidem). */
	public int niveis() {
		return this.niveis;
	}

	/** O acesso escolhido {px, pz, kx, kz, jx, jz, semente do trecho, estação, altura da junção}, ou null (sem acesso). */
	public double[] acesso() {
		return this.acesso;
	}

	public int alturaDaJuncao() {
		return this.acesso == null ? this.h : (int) this.acesso[8];
	}

	/** O que o aterro mexe {x0, z0, x1, z1}: o núcleo com a mistura e o acesso escolhido com o talude. */
	public int[] alcance() {
		Sitio s = this.sitio;
		int[] a = {s.x0() - AterrosSanitarios.MISTURA, s.z0() - AterrosSanitarios.MISTURA, s.x1() + AterrosSanitarios.MISTURA,
				s.z1() + AterrosSanitarios.MISTURA};
		if (this.acesso != null) {
			somarAoAlcance(a, this.acesso);
		}
		return a;
	}

	/** As obras pequenas (a guarita, a cancela, a cabine da balança, a administração), postas pela Colocada. */
	public List<Colocada> obras() {
		return this.obras;
	}

	public List<Dreno> drenos() {
		return this.listaDeDrenos;
	}

	public int lagoas() {
		return this.lagoas.size();
	}

	/** A frente de trabalho no mundo {x0, z0, x1, z1, y} (y: o primeiro bloco de ar em cima do lixo à mostra). */
	public int[] frenteDeTrabalho() {
		int[] a = this.mundoDaColuna(this.fu0, this.fv0);
		int[] b = this.mundoDaColuna(this.fu1, this.fv1);
		return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1]), this.topoDoMacico()};
	}

	public List<AterrosSanitariosDoMundo.LugarDoCaminhao> lugaresDoCaminhao() {
		return this.lugares;
	}

	public List<Marco> marcos() {
		return this.marcos;
	}

	/** O yaw (0 sul, 90 oeste) da face da colocada: a frente das obras. */
	public static float yaw(int rumo) {
		return PlantaDaIndustria.yaw(rumo);
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%s: %d níveis (o topo em %d), a rampa de 1 em %.1f, a frente de trabalho %d x %d, %d drenos, %d lagoas, %s",
				this.sitio, this.niveis, this.topoDoMacico(), this.grade, this.fu1 - this.fu0 + 1, this.fv1 - this.fv0 + 1, this.listaDeDrenos.size(),
				this.lagoas.size(), this.acesso == null ? "sem acesso" : String.format(Locale.ROOT, "o acesso de %.0f blocos (a junção em y %d)",
						comprimento(this.acesso), this.alturaDaJuncao()));
	}
}
