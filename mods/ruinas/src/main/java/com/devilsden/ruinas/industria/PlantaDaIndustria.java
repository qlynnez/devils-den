package com.devilsden.ruinas.industria;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias.LoteLocal;
import com.devilsden.ruinas.industria.Industrias.Sitio;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A PLANTA DE UM DISTRITO INDUSTRIAL (M4A5, 16/10/2026), feita uma vez a partir do sítio (Industrias) e guardada (IndustriasDoMundo): os
 * LOTES no mundo (cada um com a frente para a espinha e a Obra pronta do tipo dele, Desenhos), a ENTRADA (a guarita, a cancela, o
 * escritório, o refeitório, a caixa d'água, o estacionamento), o ACESSO escolhido (a reta da portaria até a beira da rodovia, com a altura
 * da junção), a CERCA (o alambrado ou o muro, a 2 da borda, aberta na espinha), o ESTADO de cada lote e os VEÍCULOS pedidos pelos
 * desenhos, no mundo. E o que cada coluna é (chao): a rua, o lote, a entrada, o pátio de dentro da cerca, a faixa de fora, a mistura, o
 * acesso. Conta pura: o chunk (ObrasDaIndustria) só lê.
 */
public final class PlantaDaIndustria {
	/** A meia largura do asfalto do acesso e o talude dele (até onde a altura volta ao chão natural). */
	public static final double MEIO_ACESSO = 3.5;
	public static final double TALUDE_DO_ACESSO = 6;
	/** Até onde o acesso mexe, da reta dele (o asfalto, o talude e 1 de sobra): o alcance da planta e o do sítio (o terreno reservado). */
	public static final int FOLGA_DO_ACESSO = (int) Math.ceil(MEIO_ACESSO + TALUDE_DO_ACESSO) + 1;
	/** A cerca fica a isto da borda do núcleo. */
	public static final int CERCA = 2;
	/** O estado dos lotes (o que sobrou: de 0 a 1), de ESTADO[0] a ESTADO[1] (proposta do agente). */
	static final double[] ESTADO = {0.25, 0.9};

	/** O que uma coluna é no distrito. */
	public enum Chao {
		/** Fora do distrito: nada muda. */
		FORA,
		/** A volta ao natural em volta do núcleo. */
		MISTURA,
		/** A faixa de fora da cerca (o cascalho e o mato), a cerca, o pátio de dentro (o concreto gasto e a terra). */
		BEIRA, CERCA, PATIO,
		/** A rua (a espinha e a cruz), o chão dos lotes, o da entrada. */
		RUA, LOTE, ENTRADA,
		/** O asfalto do acesso e o talude dele. */
		ACESSO, TALUDE
	}

	/**
	 * Uma obra posta no mundo: a Pronta, o canto do mundo (x0, z0: a menor coluna), o y da camada do chão (H) e a frente (a regra do
	 * Volume.girado: a frente desenhada, v = 0, vai para o lado 'frente').
	 */
	public record Colocada(Obra.Pronta obra, int x0, int z0, int y0, Frente frente) {
		public int voltas() {
			return switch (this.frente) {
				case NORTE -> 0;
				case LESTE -> 1;
				case SUL -> 2;
				case OESTE -> 3;
			};
		}

		private boolean troca() {
			return this.frente == Frente.LESTE || this.frente == Frente.OESTE;
		}

		/** A largura no mundo (em x) e a profundidade (em z). */
		public int wx() {
			return this.troca() ? this.obra.lv() : this.obra.lu();
		}

		public int wz() {
			return this.troca() ? this.obra.lu() : this.obra.lv();
		}

		/** O retângulo do mundo {x0, z0, x1, z1}. */
		public int[] retangulo() {
			return new int[] {this.x0, this.z0, this.x0 + this.wx() - 1, this.z0 + this.wz() - 1};
		}

		/** A coluna local {u, v} da coluna do mundo (x, z). */
		public int[] local(int x, int z) {
			int dx = x - this.x0;
			int dz = z - this.z0;
			int lu = this.obra.lu();
			int lv = this.obra.lv();
			return switch (this.frente) {
				case NORTE -> new int[] {dx, dz};
				case LESTE -> new int[] {dz, lv - 1 - dx};
				case SUL -> new int[] {lu - 1 - dx, lv - 1 - dz};
				case OESTE -> new int[] {lu - 1 - dz, dx};
			};
		}

		/** O ponto contínuo do mundo {x, z} do ponto local (u, v) contínuo. */
		public double[] mundo(double u, double v) {
			int lu = this.obra.lu();
			int lv = this.obra.lv();
			return switch (this.frente) {
				case NORTE -> new double[] {this.x0 + u, this.z0 + v};
				case LESTE -> new double[] {this.x0 + (lv - v), this.z0 + u};
				case SUL -> new double[] {this.x0 + (lu - u), this.z0 + (lv - v)};
				case OESTE -> new double[] {this.x0 + v, this.z0 + (lu - u)};
			};
		}

		/** O rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste) do rumo local. */
		public int rumo(int local) {
			return (local + this.voltas()) & 3;
		}

		/** O eixo do mundo (0 x, 1 y, 2 z) do eixo local (0 u, 1 y, 2 v). */
		public int eixo(int local) {
			if (local == 1) {
				return 1;
			}
			boolean impar = (this.voltas() & 1) == 1;
			return local == 0 ? (impar ? 2 : 0) : (impar ? 0 : 2);
		}

		/** O + do eixo local (0 u, 2 v) vai para o − do eixo do mundo? (a treliça troca a barra que sobe pela que desce) */
		public boolean invertido(int local) {
			int v = this.voltas();
			return local == 0 ? v == 2 || v == 3 : v == 1 || v == 2;
		}
	}

	/** Um lote no mundo: o desenho local, o retângulo, a frente, o estado e a obra pronta. */
	public record LoteNoMundo(LoteLocal local, int x0, int z0, int x1, int z1, Frente frente, double estado, Colocada colocada, String descricao) {
		public TipoDePlanta tipo() {
			return this.local.tipo();
		}

		public boolean contem(int x, int z) {
			return x >= this.x0 && x <= this.x1 && z >= this.z0 && z <= this.z1;
		}
	}

	/** Um marco no mundo (a câmera do dev): o nome, o meio {x, z} contínuo, o y do meio da coisa, o rumo para a rua e o lote. */
	public record Marco(String nome, double x, double z, double y, float rumo, String doLote) {
	}

	/** Um veículo no mundo: o tipo (o nome do TipoDeCarro), o meio, o chão (o topo do bloco debaixo) e o rumo (0 sul, 90 oeste). */
	public record Veiculo(String tipo, double x, double z, double chao, float rumo, long semente) {
	}

	private final Sitio sitio;
	private final List<LoteNoMundo> lotes = new ArrayList<>();
	private final Colocada entrada;
	private final String descricaoDaEntrada;
	private final List<Veiculo> veiculos = new ArrayList<>();
	private final List<Marco> marcos = new ArrayList<>();
	private final double[] acesso;
	private final int alturaDaJuncao;
	private final boolean muro;
	private final int ladoDoEstacionamento;

	private PlantaDaIndustria(Sitio s, double[] acesso, int alturaDaJuncao, Povoados povoados) {
		this.sitio = s;
		this.acesso = acesso;
		this.alturaDaJuncao = alturaDaJuncao;
		long semente = s.semente();
		int h = s.altura();
		this.muro = povoados.dado(semente, 0, Industrias.C_CERCA) < 0.35;
		this.ladoDoEstacionamento = povoados.dado(semente, 1, Industrias.C_CERCA) < 0.5 ? 1 : -1;
		// o saque do cobre da 3O (a decoração parte 3, 31/10/2026): no máximo um por distrito (~1 em 3), num lote com subestação (o lote
		// SUBESTACAO e as plantas com a subestação delas); na regra de antes, nenhum
		int loteDoSaque = -1;
		if (RegraDa3O.ativa() && povoados.dado(semente, 0, Industrias.C_SAQUE_3O) < Obras3O.CHANCE_DO_SAQUE) {
			List<Integer> comSubestacao = new ArrayList<>();
			for (int i = 0; i < s.desenho().lotes().size(); i++) {
				if (s.desenho().lotes().get(i).tipo() != Industrias.TipoDePlanta.ARMAZEM) {
					comSubestacao.add(i);
				}
			}
			if (!comSubestacao.isEmpty()) {
				loteDoSaque = comSubestacao.get((int) (povoados.dado(semente, 1, Industrias.C_SAQUE_3O) * comSubestacao.size()));
			}
		}
		int k = 0;
		for (LoteLocal l : s.desenho().lotes()) {
			int b0 = l.lado() > 0 ? Industrias.MEIA_RUA + 1 : -(Industrias.MEIA_RUA + l.fundo());
			int b1 = l.lado() > 0 ? Industrias.MEIA_RUA + l.fundo() : -(Industrias.MEIA_RUA + 1);
			int[] r = s.retangulo(l.a0(), l.a1(), b0, b1);
			Frente frente = s.emX() ? (l.lado() > 0 ? Frente.NORTE : Frente.SUL) : (l.lado() > 0 ? Frente.OESTE : Frente.LESTE);
			double estado = ESTADO[0] + (ESTADO[1] - ESTADO[0]) * povoados.dado(semente, k, Industrias.C_ESTADO);
			long sl = Povoados.mistura(semente ^ (k + 1) * 0x9E3779B97F4A7C15L);
			Desenhos.Lote d = k == loteDoSaque ? Desenhos.plantaComSaque(l.tipo(), l.a1() - l.a0() + 1, l.fundo(), sl, estado)
					: Desenhos.planta(l.tipo(), l.a1() - l.a0() + 1, l.fundo(), sl, estado);
			Colocada c = new Colocada(d.obra(), r[0], r[1], h, frente);
			this.lotes.add(new LoteNoMundo(l, r[0], r[1], r[2], r[3], frente, estado, c, d.descricao()));
			this.somarVeiculos(c, d.veiculos(), sl);
			this.somarMarcos(c, d.marcos(), l.tipo().name().toLowerCase(Locale.ROOT));
			k++;
		}
		// a entrada: de través de bMenos a bMais, da borda da portaria até o fim da zona da entrada
		int fundo = Industrias.MARGEM + Industrias.ENTRADA;
		int bMenos = s.desenho().bMenos();
		int bMais = s.desenho().bMais();
		int[] r = s.retangulo(0, fundo - 1, bMenos, bMais);
		Frente frente = s.emX() ? (s.portariaNoMenor() ? Frente.OESTE : Frente.LESTE) : (s.portariaNoMenor() ? Frente.NORTE : Frente.SUL);
		int largura = bMais - bMenos + 1;
		Colocada prova = new Colocada(new Obra.Pronta(largura, 1, fundo, new short[largura * fundo][]), r[0], r[1], h, frente);
		int[] meio = s.noMundo(0, 0);
		int[] maisUm = s.noMundo(0, 1);
		int uMeio = prova.local(meio[0], meio[1])[0];
		boolean cresce = prova.local(maisUm[0], maisUm[1])[0] > uMeio;
		double estadoDaEntrada = ESTADO[0] + (ESTADO[1] - ESTADO[0]) * povoados.dado(semente, 99, Industrias.C_ESTADO);
		long se = Povoados.mistura(semente ^ 0xE47AD4L);
		Desenhos.Lote d = Desenhos.entrada(largura, fundo, uMeio, cresce ? this.ladoDoEstacionamento : -this.ladoDoEstacionamento, se, estadoDaEntrada);
		this.entrada = new Colocada(d.obra(), r[0], r[1], h, frente);
		this.descricaoDaEntrada = d.descricao();
		this.somarVeiculos(this.entrada, d.veiculos(), se);
		this.somarMarcos(this.entrada, d.marcos(), "entrada");
	}

	private void somarMarcos(Colocada c, List<Desenhos.Marco> pedidos, String doLote) {
		float paraARua = yaw(c.rumo(0));
		for (Desenhos.Marco m : pedidos) {
			double[] p = c.mundo(m.u(), m.v());
			this.marcos.add(new Marco(m.nome(), p[0], p[1], this.sitio.altura() + m.altura(), paraARua, doLote));
		}
	}

	/** O yaw do jogo (0 sul, 90 oeste, 180 norte, 270 leste) do rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste). */
	public static float yaw(int rumo) {
		return switch (rumo & 3) {
			case 0 -> 180;
			case 1 -> 270;
			case 2 -> 0;
			default -> 90;
		};
	}

	/** Os marcos das obras (a chaminé, o alto-forno, os tanques, os silos, a torre de transmissão, o escritório...), no mundo. */
	public List<Marco> marcos() {
		return this.marcos;
	}

	private void somarVeiculos(Colocada c, List<Desenhos.Veiculo> pedidos, long semente) {
		int i = 0;
		for (Desenhos.Veiculo v : pedidos) {
			double[] p = c.mundo(v.u(), v.v());
			float yaw = yaw(c.rumo(v.face()));
			this.veiculos.add(new Veiculo(v.tipo(), p[0], p[1], this.sitio.altura() + 1, yaw, Povoados.mistura(semente ^ (i + 7) * 0x632BE59BD9B4E019L)));
			i++;
		}
	}

	/**
	 * A planta do sítio: o acesso é o primeiro candidato que não cai em nenhum dos 'lotesAEvitar' (os postos da beira da rodovia: {x0, z0,
	 * x1, z1}); 'alturaDaJuncao' dá a altura do asfalto da rodovia no ponto da junção (o acesso candidato inteiro: {px, pz, jx, jz,
	 * semente do trecho, estação}).
	 */
	public static PlantaDaIndustria de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar, java.util.function.ToIntFunction<double[]> alturaDaJuncao) {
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
		int yj = escolhido == null ? s.altura() : alturaDaJuncao.applyAsInt(escolhido);
		return new PlantaDaIndustria(s, escolhido, yj, povoados);
	}

	/** A reta do acesso (a[0..3]) passa a menos de 'folga' do retângulo l? */
	static boolean cruza(double[] a, int[] l, double folga) {
		double comprimento = Math.hypot(a[2] - a[0], a[3] - a[1]);
		int n = (int) Math.ceil(comprimento);
		for (int i = 0; i <= n; i++) {
			double t = n == 0 ? 0 : (double) i / n;
			double x = a[0] + (a[2] - a[0]) * t;
			double z = a[1] + (a[3] - a[1]) * t;
			if (Industrias.distancia(l[0], l[1], l[2], l[3], x, z) < folga) {
				return true;
			}
		}
		return false;
	}

	public Sitio sitio() {
		return this.sitio;
	}

	public int altura() {
		return this.sitio.altura();
	}

	public List<LoteNoMundo> lotes() {
		return this.lotes;
	}

	public Colocada entrada() {
		return this.entrada;
	}

	public String descricaoDaEntrada() {
		return this.descricaoDaEntrada;
	}

	public List<Veiculo> veiculos() {
		return this.veiculos;
	}

	/** O acesso escolhido {px, pz, jx, jz, ...} (null: nenhum serviu; o distrito fica sem o asfalto até a rodovia). */
	public double[] acesso() {
		return this.acesso;
	}

	public int alturaDaJuncao() {
		return this.alturaDaJuncao;
	}

	/** A cerca é o muro de concreto (e não o alambrado)? */
	public boolean muro() {
		return this.muro;
	}

	/** As obras postas: a entrada e os lotes. */
	public List<Colocada> colocadas() {
		List<Colocada> c = new ArrayList<>();
		c.add(this.entrada);
		for (LoteNoMundo l : this.lotes) {
			c.add(l.colocada());
		}
		return c;
	}

	/** O que o distrito mexe {x0, z0, x1, z1}: o núcleo com a mistura e o acesso escolhido com o talude. */
	public int[] alcance() {
		Sitio s = this.sitio;
		int[] a = {s.x0() - Industrias.MISTURA, s.z0() - Industrias.MISTURA, s.x1() + Industrias.MISTURA, s.z1() + Industrias.MISTURA};
		if (this.acesso != null) {
			int f = FOLGA_DO_ACESSO;
			a[0] = Math.min(a[0], (int) Math.floor(Math.min(this.acesso[0], this.acesso[2])) - f);
			a[1] = Math.min(a[1], (int) Math.floor(Math.min(this.acesso[1], this.acesso[3])) - f);
			a[2] = Math.max(a[2], (int) Math.floor(Math.max(this.acesso[0], this.acesso[2])) + f);
			a[3] = Math.max(a[3], (int) Math.floor(Math.max(this.acesso[1], this.acesso[3])) + f);
		}
		return a;
	}

	// ============================================================================================ o chão
	/** O que a coluna é (Chao). */
	public Chao chao(int x, int z) {
		Sitio s = this.sitio;
		if (s.noNucleo(x, z)) {
			int[] ab = s.local(x, z);
			int a = ab[0];
			int b = ab[1];
			int l = s.comprimento();
			int bMenos = s.desenho().bMenos();
			int bMais = s.desenho().bMais();
			boolean naRua = Math.abs(b) <= Industrias.MEIA_RUA && a < l - Industrias.MARGEM;
			int cruz = s.desenho().cruz();
			boolean naCruz = cruz >= 0 && a >= cruz && a <= cruz + 2 * Industrias.MEIA_RUA && b > bMenos + CERCA && b < bMais - CERCA;
			boolean naLinhaDaCerca = a == CERCA || a == l - 1 - CERCA || b == bMenos + CERCA || b == bMais - CERCA;
			boolean dentro = a > CERCA && a < l - 1 - CERCA && b > bMenos + CERCA && b < bMais - CERCA;
			if (naLinhaDaCerca && !(a == CERCA && Math.abs(b) <= Industrias.MEIA_RUA + 1) && a >= CERCA && a <= l - 1 - CERCA && b >= bMenos + CERCA
					&& b <= bMais - CERCA) {
				return Chao.CERCA;
			}
			if (naRua && a <= CERCA) {
				return Chao.RUA;
			}
			if (!dentro) {
				return Chao.BEIRA;
			}
			if (naRua || naCruz) {
				return Chao.RUA;
			}
			for (LoteNoMundo lote : this.lotes) {
				if (lote.contem(x, z)) {
					return Chao.LOTE;
				}
			}
			if (a < Industrias.MARGEM + Industrias.ENTRADA) {
				return Chao.ENTRADA;
			}
			return Chao.PATIO;
		}
		double d = this.distanciaAoAcesso(x + 0.5, z + 0.5);
		if (d <= MEIO_ACESSO) {
			return Chao.ACESSO;
		}
		if (d <= MEIO_ACESSO + TALUDE_DO_ACESSO) {
			return Chao.TALUDE;
		}
		if (s.distanciaAoNucleo(x + 0.5, z + 0.5) <= Industrias.MISTURA) {
			return Chao.MISTURA;
		}
		return Chao.FORA;
	}

	/** A distância do ponto contínuo à reta do acesso (infinito sem acesso). */
	public double distanciaAoAcesso(double px, double pz) {
		if (this.acesso == null) {
			return Double.MAX_VALUE;
		}
		return com.devilsden.ruinas.povoado.Roteador.distanciaAoSegmento(px, pz, this.acesso[0], this.acesso[1], this.acesso[2], this.acesso[3]);
	}

	/** A altura do asfalto do acesso no ponto contínuo (da portaria, H, até a junção, a altura da rodovia), pela fração ao longo dele. */
	public int alturaDoAcesso(double px, double pz) {
		double[] a = this.acesso;
		double dx = a[2] - a[0];
		double dz = a[3] - a[1];
		double l2 = dx * dx + dz * dz;
		double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - a[0]) * dx + (pz - a[1]) * dz) / l2));
		return (int) Math.round(this.altura() + (this.alturaDaJuncao - this.altura()) * t);
	}

	/**
	 * O y do topo do chão da coluna, dado o chão natural dela ('natural'): H no núcleo; o acesso na altura dele, o talude e a mistura
	 * voltando ao natural (a curva suave). Fora, o natural.
	 */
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
				double d = this.distanciaAoAcesso(x + 0.5, z + 0.5);
				double t = suave((d - MEIO_ACESSO) / TALUDE_DO_ACESSO);
				int base = this.sitio.noNucleo(x, z) ? this.altura() : this.alturaDoAcesso(x + 0.5, z + 0.5);
				double fora = this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5);
				int alvoDaMistura = fora <= Industrias.MISTURA ? this.misturado(fora, natural) : natural;
				return (int) Math.round(base + (alvoDaMistura - base) * t);
			}
			case MISTURA -> {
				return this.misturado(this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5), natural);
			}
			default -> {
				return this.altura();
			}
		}
	}

	private int misturado(double d, int natural) {
		double t = suave(d / Industrias.MISTURA);
		return (int) Math.round(this.altura() + (natural - this.altura()) * t);
	}

	private static double suave(double u) {
		double t = Math.max(0, Math.min(1, u));
		return t * t * (3 - 2 * t);
	}

	/** As colocadas que encostam no retângulo. */
	public List<Colocada> colocadasEm(int x0, int z0, int x1, int z1) {
		List<Colocada> saida = new ArrayList<>();
		for (Colocada c : this.colocadas()) {
			int[] r = c.retangulo();
			if (r[0] <= x1 && r[2] >= x0 && r[1] <= z1 && r[3] >= z0) {
				saida.add(c);
			}
		}
		return saida;
	}

	@Override
	public String toString() {
		StringBuilder t = new StringBuilder(String.format(Locale.ROOT, "%s: %s, %s", this.sitio, this.muro ? "muro" : "alambrado",
				this.acesso == null ? "sem acesso" : String.format(Locale.ROOT, "o acesso de %.0f blocos (a junção em y %d)",
						Math.hypot(this.acesso[2] - this.acesso[0], this.acesso[3] - this.acesso[1]), this.alturaDaJuncao)));
		for (LoteNoMundo l : this.lotes) {
			t.append(String.format(Locale.ROOT, "; %s (estado %.2f)", l.descricao(), l.estado()));
		}
		return t.toString();
	}
}
