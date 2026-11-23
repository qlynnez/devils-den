package com.devilsden.decoracao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A CAIXA REAL DE CADA MÓVEL (a frente B4 dos ajustes da Alpha, 22/11/2026: "nada dentro de nada"; o pedido do dono, "um objeto não pode
 * entrar dentro do outro"), sem o jogo: a tabela que o lab/caixas_reais.py escreve a partir dos modelos (o
 * data/devilsden_decoracao/caixas_reais.json; o BlocosDaDecoracaoTest a refaz dos JSON e reprova a velha) e as contas dela:
 * <ul>
 * <li>a GEOMETRIA de cada móvel x estado x variante x parte, virada pelo rumo: as caixas dos elementos com o giro (a alinhada e a orientada,
 * a de 22,5 e 45 graus: o envelope dela seria maior que ela) e a máscara das 27 células (a dele e as 26 vizinhas) em que cada uma entra
 * mais que a TOLERÂNCIA;</li>
 * <li>a PENETRAÇÃO de duas caixas (o eixo separador: a menor sobreposição nos 15 eixos), em px;</li>
 * <li>o BLOCO do mundo de cada móvel (a regra do Mobiliar.porNoLugar: o de parede no bloco de cima do piso, o pendurado e o do ar no y
 * dele, o quadro no de cima);</li>
 * <li>as BRIGAS de uma lista de peças: cada par de blocos em que um modelo entra no outro mais que a TOLERÂNCIA (encostar não conta), fora
 * as exceções de propósito (DE_PROPOSITO: as duas metades do duplo, as fileiras que emendam, o dominó da porta-pallet, a cortina de
 * trilho de 3 blocos).</li>
 * </ul>
 * Só a decoração contra a decoração (o pedido): a parede, o chão, o entulho e os emprestados das Ruínas e dos Carros ficam fora (outra
 * família: a conta contra o Volume e o mundo).
 */
public final class CaixasDaMobilia {
	/** Encostar não conta: a caixa que entra até 0,05 px na outra só encosta (a do lab). */
	public static final double TOLERANCIA = 0.05;
	/** O recurso da tabela (no jar do mod; nos testes, o src/main/resources). */
	static final String RECURSO = "/data/devilsden_decoracao/caixas_reais.json";
	/** O bit da célula do móvel na máscara das 27 (dx = dy = dz = 0). */
	static final int DELA = 13;

	/**
	 * As FILEIRAS QUE EMENDAM (de propósito: a vizinha do mesmo móvel encosta e passa um pouco, a barra ou o tampo correm o bloco inteiro): o
	 * par do MESMO móvel fica fora da regra. Os emendados que o código declara: o assento de embarque (0,2 px de cada lado), a longarina, o
	 * check-in e a esteira dele, o console de radar (o tampo), o balcão refrigerado (os módulos), o espelho falso e o quadro da investigação
	 * (de 1 a 3), a esteira de roletes, a passarela rolante, a mesa do refeitório (as fileiras coladas), o organizador de fila (a fita até o
	 * próximo), a grade da cela e a porta dela, o corrimão, a faixa-guia, o trilho de ganchos, o cordão das bandeirinhas e o pneu pintado do
	 * parquinho (a fileira meio enterrada); os DOMINÓS (as tombadas apoiadas na seguinte): a porta-pallet da 3I ("as tombadas se apertam 1,2
	 * px") e, proposta da B4, a gôndola do mercado saqueado (as três tombadas da 1D, 0,2 px); e, proposta da B4, as cédulas espalhadas (a
	 * camada que continua na célula vizinha, 0,1 px: o banco).
	 */
	static final Set<Mobilia> EMENDAM = EnumSet.of(Mobilia.ASSENTO_DE_EMBARQUE, Mobilia.CADEIRA_EM_LONGARINA, Mobilia.BALCAO_DE_CHECK_IN,
			Mobilia.ESTEIRA_DE_BAGAGEM, Mobilia.CONSOLE_DE_RADAR, Mobilia.BALCAO_REFRIGERADO, Mobilia.ESPELHO_FALSO, Mobilia.QUADRO_DE_INVESTIGACAO,
			Mobilia.ESTEIRA_DE_ROLETES, Mobilia.ESTEIRA_ROLANTE_PLANA, Mobilia.MESA_DE_REFEITORIO, Mobilia.ORGANIZADOR_DE_FILA, Mobilia.GRADE_DE_CELA,
			Mobilia.PORTA_DE_CELA, Mobilia.CORRIMAO_DE_PAREDE, Mobilia.FAIXA_GUIA_NO_PISO, Mobilia.TRILHO_DE_GANCHOS, Mobilia.BANDEIRINHAS,
			Mobilia.PNEU_PINTADO, Mobilia.PRATELEIRA_PORTA_PALLET, Mobilia.GONDOLA, Mobilia.CEDULAS_ESPALHADAS);
	/**
	 * Os COMPOSTOS (proposta da B4): o par de dois móveis diferentes que o código põe um colado no outro de propósito, como uma peça só: a
	 * grade da cela e a porta dela ("a porta aberta no meio" da grade, a 3ª leva: 0,77 px) e o pórtico detector ao lado do túnel do raio-x
	 * ("o vão no sentido da esteira", a 2A: a esteira passa 0,4 px para a célula do pórtico; 1,77 px na variante 2). Pela regra pura, a porta
	 * sairia da cela e o pórtico de 46% das revistas. E a coifa caída ao lado do fogão industrial (a 4D: o Comercio4D a põe sempre "ao lado"
	 * dele, e o desenho dela passa 0,38 px de cada lado): pela regra pura, nenhuma coifa caída ficaria no jogo.
	 */
	static final Set<Set<Mobilia>> COMPOSTOS = Set.of(EnumSet.of(Mobilia.GRADE_DE_CELA, Mobilia.PORTA_DE_CELA),
			EnumSet.of(Mobilia.ESTEIRA_DE_RAIO_X, Mobilia.PORTICO_DETECTOR), EnumSet.of(Mobilia.COIFA, Mobilia.FOGAO_INDUSTRIAL));
	/** Os que ficam fora da regra inteira: a cortina de trilho de 3 blocos (o pano desce pela célula do chão, que fica livre de propósito). */
	static final Set<Mobilia> FORA_DA_REGRA = EnumSet.of(Mobilia.CORTINA_DE_TRILHO);

	private CaixasDaMobilia() {
	}

	// ============================================================================================================== a tabela

	/**
	 * Uma CAIXA de verdade (px, no bloco dela: de 0 a 16), já virada pelo rumo: a alinhada (min e max) ou a orientada (o centro, os três eixos
	 * unitários, as meias medidas; e o min e o max do envelope, para a conta rápida); a máscara das 27 células em que ela entra.
	 */
	static final class Caixa {
		final int mascara;
		final boolean alinhada;
		final double[] min = new double[3];
		final double[] max = new double[3];
		final double[] centro = new double[3];
		final double[][] eixos = new double[3][3];
		final double[] meias = new double[3];

		private Caixa(int mascara, boolean alinhada) {
			this.mascara = mascara;
			this.alinhada = alinhada;
		}
	}

	/** O modelo de um estado virado pelo rumo: as caixas, a máscara de todas e o volume (px³, a soma das caixas: o tamanho do móvel). */
	public static final class Geometria {
		final Caixa[] caixas;
		final int mascara;
		final double volume;
		/** A mais baixa e a mais alta das caixas (px, no bloco dele). */
		final double base;
		final double topo;

		private Geometria(Caixa[] caixas) {
			this.caixas = caixas;
			int m = 0;
			double vol = 0;
			double b = Double.MAX_VALUE;
			double t = -Double.MAX_VALUE;
			for (Caixa c : caixas) {
				m |= c.mascara;
				vol += 8 * c.meias[0] * c.meias[1] * c.meias[2];
				b = Math.min(b, c.min[1]);
				t = Math.max(t, c.max[1]);
			}
			this.mascara = m;
			this.volume = vol;
			this.base = b;
			this.topo = t;
		}

		/**
		 * A CAMADA do chão (proposta da B4): o desenho inteiro rente ao piso, até 1 px de altura (a papelada, as folhas, as cédulas soltas, o
		 * lixo espalhado, os cacos, o forro caído deitado). A camada que passa por baixo da beira de outro móvel é o papel debaixo dele, não um
		 * objeto dentro do outro: fica fora da regra.
		 */
		public boolean camada() {
			return this.base >= -TOLERANCIA && this.topo <= 1 + TOLERANCIA;
		}

		/** O modelo passa da célula dele (entra em alguma das 26 vizinhas mais que a tolerância)? */
		public boolean passaDaCelula() {
			return (this.mascara & ~(1 << DELA)) != 0;
		}

		/** Entra na célula vizinha (dx, dy, dz) mais que a tolerância? */
		public boolean entraEm(int dx, int dy, int dz) {
			return (this.mascara & (1 << bit(dx, dy, dz))) != 0;
		}
	}

	static int bit(int dx, int dy, int dz) {
		return (dy + 1) * 9 + (dz + 1) * 3 + (dx + 1);
	}

	/** A tabela carregada (uma vez: a classe de dentro só carrega no primeiro uso, e a JVM garante a linha única). */
	private static final class Tabela {
		static final Tabela T = new Tabela();
		/** As geometrias da tabela, viradas: [índice][rumo]. */
		final Geometria[][] viradas;
		/** Por bloco: a chave "estado/variante/parte" -> o índice da geometria. */
		final Map<String, Map<String, Integer>> blocos = new HashMap<>();
		final double tolerancia;

		private Tabela() {
			JsonObject j;
			try (InputStream in = CaixasDaMobilia.class.getResourceAsStream(RECURSO)) {
				if (in == null) {
					throw new IllegalStateException("sem a tabela das caixas reais: " + RECURSO + " (python lab/caixas_reais.py)");
				}
				try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
					j = JsonParser.parseReader(r).getAsJsonObject();
				}
			} catch (IOException e) {
				throw new IllegalStateException("a tabela das caixas reais não abriu", e);
			}
			this.tolerancia = j.get("tolerancia").getAsDouble();
			JsonArray geos = j.getAsJsonArray("geometrias");
			this.viradas = new Geometria[geos.size()][4];
			for (int g = 0; g < geos.size(); g++) {
				JsonArray caixas = geos.get(g).getAsJsonArray();
				for (int rumo = 0; rumo < 4; rumo++) {
					Caixa[] cs = new Caixa[caixas.size()];
					for (int k = 0; k < cs.length; k++) {
						cs[k] = virada(caixas.get(k).getAsJsonArray(), rumo);
					}
					this.viradas[g][rumo] = new Geometria(cs);
				}
			}
			for (Map.Entry<String, JsonElement> b : j.getAsJsonObject("blocos").entrySet()) {
				Map<String, Integer> dele = new HashMap<>();
				for (Map.Entry<String, JsonElement> e : b.getValue().getAsJsonObject().entrySet()) {
					dele.put(e.getKey(), e.getValue().getAsInt());
				}
				this.blocos.put(b.getKey(), dele);
			}
		}
	}

	/** O ponto (px) girado pelo rumo em volta do meio do bloco (o y = 90 x rumo do blockstate: o norte vira o leste no rumo 1). */
	private static void girar(double[] p, int rumo) {
		for (int q = 0; q < (rumo & 3); q++) {
			double x = p[0];
			p[0] = 16 - p[2];
			p[2] = x;
		}
	}

	/** O vetor girado pelo rumo (sem o meio). */
	private static void girarVetor(double[] d, int rumo) {
		for (int q = 0; q < (rumo & 3); q++) {
			double x = d[0];
			d[0] = -d[2];
			d[2] = x;
		}
	}

	/** A máscara das 27 células girada pelo rumo (a célula (dx, dz) vira (-dz, dx) a cada quarto de volta). */
	static int girarMascara(int m, int rumo) {
		int r = m;
		for (int q = 0; q < (rumo & 3); q++) {
			int n = 0;
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					for (int dx = -1; dx <= 1; dx++) {
						if ((r & (1 << bit(dx, dy, dz))) != 0) {
							n |= 1 << bit(-dz, dy, dx);
						}
					}
				}
			}
			r = n;
		}
		return r;
	}

	/** A caixa da linha da tabela (virada para o norte), virada pelo rumo. */
	private static Caixa virada(JsonArray l, int rumo) {
		int mascara = girarMascara(l.get(0).getAsInt(), rumo);
		if (l.size() == 7) {
			Caixa c = new Caixa(mascara, true);
			double[] a = {l.get(1).getAsDouble(), l.get(2).getAsDouble(), l.get(3).getAsDouble()};
			double[] b = {l.get(4).getAsDouble(), l.get(5).getAsDouble(), l.get(6).getAsDouble()};
			girar(a, rumo);
			girar(b, rumo);
			for (int k = 0; k < 3; k++) {
				c.min[k] = Math.min(a[k], b[k]);
				c.max[k] = Math.max(a[k], b[k]);
				c.centro[k] = (c.min[k] + c.max[k]) / 2;
				c.meias[k] = (c.max[k] - c.min[k]) / 2;
				c.eixos[k][k] = 1;
			}
			return c;
		}
		Caixa c = new Caixa(mascara, false);
		double[] centro = {l.get(1).getAsDouble(), l.get(2).getAsDouble(), l.get(3).getAsDouble()};
		girar(centro, rumo);
		System.arraycopy(centro, 0, c.centro, 0, 3);
		for (int i = 0; i < 3; i++) {
			double[] u = {l.get(4 + 3 * i).getAsDouble(), l.get(5 + 3 * i).getAsDouble(), l.get(6 + 3 * i).getAsDouble()};
			girarVetor(u, rumo);
			c.eixos[i] = u;
			c.meias[i] = l.get(13 + i).getAsDouble();
		}
		for (int k = 0; k < 3; k++) {
			double rr = 0;
			for (int i = 0; i < 3; i++) {
				rr += c.meias[i] * Math.abs(c.eixos[i][k]);
			}
			c.min[k] = c.centro[k] - rr;
			c.max[k] = c.centro[k] + rr;
		}
		return c;
	}

	/** A chave da tabela: o estado, a variante (a do bloco: de 0 ao número de variantes menos 1, até 15) e a parte. */
	static String chave(Mobilia m, Mobilia.Estado e, int variante, boolean pes) {
		int v = Math.max(0, Math.min(Math.min(15, m.variantes() - 1), variante));
		return e.name().toLowerCase(Locale.ROOT) + "/" + v + "/" + (m.duplo() ? pes ? "pes" : "cabeceira" : "-");
	}

	/**
	 * A GEOMETRIA do móvel no estado, na variante, na parte e virado pelo rumo, ou null (o bloco fora da tabela: o BlocosDaDecoracaoTest
	 * reprova a tabela velha antes).
	 */
	public static Geometria geometria(Mobilia m, Mobilia.Estado e, int variante, boolean pes, int rumo) {
		Map<String, Integer> dele = Tabela.T.blocos.get(m.id());
		if (dele == null) {
			return null;
		}
		Integer g = dele.get(chave(m, e, variante, pes));
		if (g == null) {
			// o bloco sem a propriedade da variante (a tabela só tem a 0)
			g = dele.get(e.name().toLowerCase(Locale.ROOT) + "/0/" + (m.duplo() ? pes ? "pes" : "cabeceira" : "-"));
		}
		return g == null ? null : Tabela.T.viradas[g][rumo & 3];
	}

	/** A tolerância gravada na tabela (o lab e o Java têm de dizer o mesmo). */
	static double toleranciaDaTabela() {
		return Tabela.T.tolerancia;
	}

	// ============================================================================================================== a conta

	/**
	 * A PENETRAÇÃO (px) da caixa a na caixa b, com b deslocada de (dx, dy, dz) px: a menor sobreposição nos eixos separadores (os 3 de cada
	 * uma e os 9 cruzados). Negativa ou até a tolerância: não entra.
	 */
	static double penetracao(Caixa a, Caixa b, double dx, double dy, double dz) {
		double[] d = {dx, dy, dz};
		double menor = Double.MAX_VALUE;
		for (int k = 0; k < 3; k++) {
			// a distância de empurrar para fora nos eixos do mundo (a mesma conta do eixo separador: a porta que atravessa o tampo fino entra
			// a distância de tirá-la dele, não a espessura do tampo)
			menor = Math.min(menor, Math.min(a.max[k] - (b.min[k] + d[k]), b.max[k] + d[k] - a.min[k]));
		}
		if (menor <= TOLERANCIA || a.alinhada && b.alinhada) {
			return menor;
		}
		double[] cb = {b.centro[0] + dx, b.centro[1] + dy, b.centro[2] + dz};
		for (int i = 0; i < 3; i++) {
			menor = Math.min(menor, sobreposicao(a, b, cb, a.eixos[i]));
			menor = Math.min(menor, sobreposicao(a, b, cb, b.eixos[i]));
			if (menor <= TOLERANCIA) {
				return menor;
			}
		}
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				double[] u = a.eixos[i];
				double[] v = b.eixos[j];
				double[] w = {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
				double n = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
				if (n < 1e-9) {
					continue;
				}
				w[0] /= n;
				w[1] /= n;
				w[2] /= n;
				menor = Math.min(menor, sobreposicao(a, b, cb, w));
				if (menor <= TOLERANCIA) {
					return menor;
				}
			}
		}
		return menor;
	}

	/** A sobreposição das projeções das duas caixas no eixo n (o centro de b já deslocado). */
	private static double sobreposicao(Caixa a, Caixa b, double[] cb, double[] n) {
		double pa = a.centro[0] * n[0] + a.centro[1] * n[1] + a.centro[2] * n[2];
		double pb = cb[0] * n[0] + cb[1] * n[1] + cb[2] * n[2];
		double ra = 0;
		double rb = 0;
		for (int i = 0; i < 3; i++) {
			ra += a.meias[i] * Math.abs(a.eixos[i][0] * n[0] + a.eixos[i][1] * n[1] + a.eixos[i][2] * n[2]);
			rb += b.meias[i] * Math.abs(b.eixos[i][0] * n[0] + b.eixos[i][1] * n[1] + b.eixos[i][2] * n[2]);
		}
		return Math.min(pa + ra - (pb - rb), pb + rb - (pa - ra));
	}

	/**
	 * Quanto a geometria a (no bloco a) e a b (no bloco b) entram uma na outra (px; até a tolerância: não entram). Só as caixas que dividem uma
	 * célula (a máscara de cada uma) são medidas.
	 */
	public static double penetracao(Geometria a, int ax, int ay, int az, Geometria b, int bx, int by, int bz) {
		int ddx = bx - ax;
		int ddy = by - ay;
		int ddz = bz - az;
		if (Math.abs(ddx) > 2 || Math.abs(ddy) > 2 || Math.abs(ddz) > 2 || a == null || b == null) {
			return 0;
		}
		// as células (relativas ao bloco a) em que as duas entram
		int comum = 0;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dx = -1; dx <= 1; dx++) {
					int ex = dx - ddx;
					int ey = dy - ddy;
					int ez = dz - ddz;
					if (a.entraEm(dx, dy, dz) && Math.abs(ex) <= 1 && Math.abs(ey) <= 1 && Math.abs(ez) <= 1 && b.entraEm(ex, ey, ez)) {
						comum |= 1 << bit(dx, dy, dz);
					}
				}
			}
		}
		if (comum == 0) {
			return 0;
		}
		double maior = 0;
		for (Caixa ca : a.caixas) {
			if ((ca.mascara & comum) == 0) {
				continue;
			}
			for (Caixa cb : b.caixas) {
				if ((deslocada(cb.mascara, ddx, ddy, ddz) & ca.mascara & comum) == 0) {
					continue;
				}
				maior = Math.max(maior, penetracao(ca, cb, 16.0 * ddx, 16.0 * ddy, 16.0 * ddz));
			}
		}
		return maior;
	}

	/** A máscara de uma caixa do bloco b, nas células relativas ao bloco a (b = a + d); o que sai das 27 de a se perde. */
	private static int deslocada(int m, int ddx, int ddy, int ddz) {
		int n = 0;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dx = -1; dx <= 1; dx++) {
					if ((m & (1 << bit(dx, dy, dz))) == 0) {
						continue;
					}
					int x = dx + ddx;
					int y = dy + ddy;
					int z = dz + ddz;
					if (Math.abs(x) <= 1 && Math.abs(y) <= 1 && Math.abs(z) <= 1) {
						n |= 1 << bit(x, y, z);
					}
				}
			}
		}
		return n;
	}

	// ============================================================================================================== as peças e as brigas

	/** O y do BLOCO do móvel no mundo (a regra do Mobiliar.porNoLugar e do ondePor). */
	public static int yDoBloco(Interiores.Movel m) {
		Mobilia mo = m.mobilia();
		if (mo.naParede() && !mo.noChaoNaVariante(m.variante())) {
			return m.y() + 1;
		}
		if (mo == Mobilia.BANDEIRINHAS && !Praca3D.noChaoDoCordao(m.variante())) {
			return m.y();
		}
		if (mo.noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
			return m.y();
		}
		return mo.noBlocoDeCima() ? m.y() + 1 : m.y();
	}

	/** Uma PEÇA na conta das brigas: o móvel, o bloco dele no mundo e o estado (que o passe final pode voltar). */
	public static final class Peca {
		public final Mobilia mobilia;
		public final int variante;
		public final boolean pes;
		public final int rumo;
		public final int x;
		public final int y;
		public final int z;
		Mobilia.Estado estado;
		/** Saiu na briga (o passe final). */
		boolean fora;
		/** É o móvel das receitas de sempre (o que define o cômodo: no empate de dois do chão, ele fica). */
		boolean daReceita;

		public Peca(Mobilia mobilia, Mobilia.Estado estado, int variante, boolean pes, int rumo, int x, int y, int z) {
			this.mobilia = mobilia;
			this.estado = estado;
			this.variante = variante;
			this.pes = pes;
			this.rumo = rumo & 3;
			this.x = x;
			this.y = y;
			this.z = z;
		}

		/** A peça do móvel do Interiores, no bloco dele. */
		public static Peca de(Interiores.Movel m) {
			return new Peca(m.mobilia(), m.estado(), m.variante(), m.pes(), m.rumo(), m.x(), yDoBloco(m), m.z());
		}

		public Mobilia.Estado estado() {
			return this.estado;
		}

		Geometria geometria() {
			return CaixasDaMobilia.geometria(this.mobilia, this.estado, this.variante, this.pes, this.rumo);
		}

		@Override
		public String toString() {
			return this.mobilia.id() + "[" + this.estado.name().toLowerCase(Locale.ROOT) + ",v" + this.variante + ",r" + this.rumo
					+ (this.mobilia.duplo() ? this.pes ? ",pes" : ",cabeceira" : "") + "]@" + this.x + "," + this.y + "," + this.z;
		}
	}

	/** As duas peças são as duas metades do mesmo móvel de dois blocos (a cabeceira e os pés à frente dela, no mesmo rumo)? */
	static boolean mesmoDuplo(Peca a, Peca b) {
		if (a.mobilia != b.mobilia || !a.mobilia.duplo() || a.pes == b.pes || a.rumo != b.rumo || a.y != b.y) {
			return false;
		}
		Peca cab = a.pes ? b : a;
		Peca pes = a.pes ? a : b;
		return pes.x == cab.x + Comodos.DX[cab.rumo] && pes.z == cab.z + Comodos.DZ[cab.rumo];
	}

	/**
	 * A peça vai NO ALTO, fora do chão da célula: o de parede (no bloco de cima do piso; o caído no chão pela variante, não), o pendurado no
	 * teto (o tombado dele está no chão), o cordão das bandeirinhas no ar e o quadro (no bloco de cima).
	 */
	public static boolean noAlto(Peca p) {
		Mobilia m = p.mobilia;
		return m.naParede() && !m.noChaoNaVariante(p.variante) || m.noTeto() && p.estado != Mobilia.Estado.TOMBADO
				|| m == Mobilia.BANDEIRINHAS && !Praca3D.noChaoDoCordao(p.variante) || m.noBlocoDeCima();
	}

	/** A peça é uma CAMADA do chão (Geometria.camada; o de parede, o pendurado e o do ar nunca)? */
	static boolean camada(Peca p) {
		Geometria g = p.geometria();
		return g != null && !noAlto(p) && g.camada();
	}

	/**
	 * O par é de PROPÓSITO (fora da regra): as metades do duplo, as fileiras que emendam do mesmo móvel, a cortina de trilho e, proposta da
	 * B4, a camada do chão (o papel debaixo da beira do móvel).
	 */
	static boolean deProposito(Peca a, Peca b) {
		return FORA_DA_REGRA.contains(a.mobilia) || FORA_DA_REGRA.contains(b.mobilia) || mesmoDuplo(a, b)
				|| a.mobilia == b.mobilia && EMENDAM.contains(a.mobilia) || a.mobilia != b.mobilia && COMPOSTOS.contains(EnumSet.of(a.mobilia, b.mobilia))
				|| camada(a) || camada(b);
	}

	/** Quanto as duas peças entram uma na outra (px), já com as exceções (o de propósito: 0). */
	static double briga(Peca a, Peca b) {
		if (a.fora || b.fora || deProposito(a, b)) {
			return 0;
		}
		return penetracao(a.geometria(), a.x, a.y, a.z, b.geometria(), b.x, b.y, b.z);
	}

	/** Uma BRIGA: as duas peças (o índice na lista) e quanto uma entra na outra (px). */
	public record Briga(int a, int b, double px) {
	}

	/** A chave do bloco no mundo (para o mapa das células). */
	static long chaveDoBloco(int x, int y, int z) {
		return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
	}

	/**
	 * As BRIGAS da lista (as peças fora não entram): cada par de peças em que uma entra na outra mais que a tolerância, fora o de propósito,
	 * na ordem da lista (a menor primeiro). A conta: cada peça se inscreve nas células em que entra (a máscara); só as peças da mesma célula
	 * são medidas (também as duas que entram na mesma célula vazia).
	 */
	public static List<Briga> brigas(List<Peca> pecas) {
		Map<Long, List<Integer>> porCelula = new HashMap<>();
		for (int i = 0; i < pecas.size(); i++) {
			Peca p = pecas.get(i);
			Geometria g = p.fora ? null : p.geometria();
			if (g == null) {
				continue;
			}
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					for (int dx = -1; dx <= 1; dx++) {
						if (g.entraEm(dx, dy, dz)) {
							porCelula.computeIfAbsent(chaveDoBloco(p.x + dx, p.y + dy, p.z + dz), k -> new ArrayList<>()).add(i);
						}
					}
				}
			}
		}
		Set<Long> vistos = new HashSet<>();
		List<Briga> l = new ArrayList<>();
		for (List<Integer> aqui : porCelula.values()) {
			for (int s = 0; s < aqui.size(); s++) {
				for (int t = s + 1; t < aqui.size(); t++) {
					int i = Math.min(aqui.get(s), aqui.get(t));
					int j = Math.max(aqui.get(s), aqui.get(t));
					if (i == j || !vistos.add(((long) i << 32) | j)) {
						continue;
					}
					double px = briga(pecas.get(i), pecas.get(j));
					if (px > TOLERANCIA) {
						l.add(new Briga(i, j, px));
					}
				}
			}
		}
		l.sort((u, w) -> u.a() != w.a() ? Integer.compare(u.a(), w.a()) : Integer.compare(u.b(), w.b()));
		return l;
	}

	/** As brigas dos móveis (em coordenadas do mundo) de um prédio, de uma base ou de uma rua. */
	public static List<Briga> brigasDosMoveis(List<Interiores.Movel> moveis) {
		List<Peca> l = new ArrayList<>(moveis.size());
		for (Interiores.Movel m : moveis) {
			l.add(Peca.de(m));
		}
		return brigas(l);
	}
}
