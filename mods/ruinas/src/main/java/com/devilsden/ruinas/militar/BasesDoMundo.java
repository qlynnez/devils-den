package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;

import net.minecraft.server.level.ServerLevel;

/**
 * AS BASES MILITARES E OS BLOQUEIOS MILITARES DE UM MUNDO (16/10/2026): o sítio de cada base (Bases, a conta pura) e a planta
 * (PlantaDaBase), os bloqueios das entradas das metrópoles (BloqueiosMilitares), feitos uma vez e guardados, e o que o resto pergunta por
 * retângulo (as obras do chunk, os veículos, o terreno reservado, a Frota pelas reservas, o dev). Um objeto por Rodovias, guardado no
 * próprio Rodovias (Rodovias.bases: um mapa estático fraco por Rodovias o prenderia na memória, porque as contas daqui o leem).
 * <p>
 * ⚑ A ordem de leitura: o sítio lê os povoados, a ferrovia, os aeroportos, as pistas de terra, as quedas, os DISTRITOS INDUSTRIAIS e os
 * postos das rodovias e o chão cru; os bloqueios das entradas leem as rodovias, o greide, o desgaste, os postos, a sinalização da rodovia,
 * os trilhos e o alcance das pistas, das quedas, dos distritos e das BASES. Nenhuma outra conta lê as bases nem os bloqueios militares
 * (só a Frota da rodovia, que descarta o carro sorteado em cima de um bloqueio; e, no jogo, a cratera e o espinho da Terra, pelo terreno
 * reservado: o alcance das bases e, desde 16/10/2026, o acampamento dos bloqueios).
 */
public final class BasesDoMundo {
	private static final int PLANTAS = 64;
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	private final Bases bases;
	private final Povoados povoados;
	private final Function<Trecho, List<Predio>> postos;
	private final ToIntFunction<double[]> alturaDaJuncao;
	private final BloqueiosMilitares.Leitura leitura;
	private final Map<Long, Optional<PlantaDaBase>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, BloqueiosMilitares> bloqueios = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDaBase>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDaBase>> mais) {
			return this.size() > 2048;
		}
	};

	/**
	 * As bases de um mundo de conta: a Bases pronta, os postos de cada rodovia, a altura do asfalto na junção do acesso e o que os bloqueios
	 * leem do mundo ('leitura': o alcance das bases é somado aqui, no 'evitar').
	 */
	public BasesDoMundo(Bases bases, Function<Trecho, List<Predio>> postos, ToIntFunction<double[]> alturaDaJuncao, BloqueiosMilitares.Leitura leitura) {
		this.bases = bases;
		this.povoados = bases.povoados();
		this.postos = postos;
		this.alturaDaJuncao = alturaDaJuncao;
		BasesDoMundo eu = this;
		this.leitura = new BloqueiosMilitares.Leitura() {
			@Override
			public List<Trecho> rodoviasPerto(int x0, int z0, int x1, int z1, double folga) {
				return leitura.rodoviasPerto(x0, z0, x1, z1, folga);
			}

			@Override
			public double altura(Trecho t, double s) {
				return leitura.altura(t, s);
			}

			@Override
			public int chao(int x, int z) {
				return leitura.chao(x, z);
			}

			@Override
			public boolean destruido(Trecho t, double s) {
				return leitura.destruido(t, s);
			}

			@Override
			public List<int[]> postos(Trecho t) {
				return leitura.postos(t);
			}

			@Override
			public List<double[]> reservasDaSinalizacao(Trecho t) {
				return leitura.reservasDaSinalizacao(t);
			}

			@Override
			public List<int[]> evitar(int x0, int z0, int x1, int z1, double folga) {
				List<int[]> c = new ArrayList<>(leitura.evitar(x0, z0, x1, z1, folga));
				for (Sitio s : eu.bases.sitiosPerto(x0, z0, x1, z1, folga)) {
					c.add(s.alcance());
				}
				return c;
			}

			@Override
			public boolean trilhoPerto(double x, double z, double folga) {
				return leitura.trilhoPerto(x, z, folga);
			}

			@Override
			public List<Povoado> cidadesPerto(double x, double z) {
				return leitura.cidadesPerto(x, z);
			}
		};
	}

	/** As bases do mundo do Rodovias (guardadas no próprio Rodovias: Rodovias.bases). */
	public static BasesDoMundo de(Rodovias r) {
		return r.bases();
	}

	public static BasesDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** As bases de um Rodovias novo (só o Rodovias.bases chama: uma por mundo). */
	public static BasesDoMundo criar(Rodovias r) {
		Pistas pistas = r.pistas().pistas();
		QuedasDoMundo quedas = r.quedas();
		Industrias.Caixas dasPistas = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Pistas.Sitio s : pistas.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		Industrias.Caixas dasQuedas = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (QuedasDoMundo.Queda q : quedas.perto(x0, z0, x1, z1, folga)) {
				c.add(q.caixa());
			}
			return c;
		};
		Function<Trecho, List<Predio>> postos = t -> r.plantaDaRodovia(t).predios();
		Industrias.Caixas dosPostos = (x0, z0, x1, z1, folga) -> IndustriasDoMundo.postosPerto(r.povoados(), postos, x0, z0, x1, z1, folga);
		// os sítios dos distritos industriais pela conta deles (uma Industrias própria, igual à do IndustriasDoMundo: a conta é pura; o mapa
		// fraco do IndustriasDoMundo prenderia o Rodovias de quem só pede a Frota)
		Industrias industrias = new Industrias(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm, dasPistas,
				dasQuedas, dosPostos);
		Industrias.Caixas dosDistritos = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Industrias.Sitio s : industrias.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		Bases b = new Bases(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm, dasPistas, dasQuedas, dosDistritos,
				dosPostos);
		Ferrovias ferrovias = r.ferrovias();
		BloqueiosMilitares.Leitura leitura = new BloqueiosMilitares.Leitura() {
			@Override
			public List<Trecho> rodoviasPerto(int x0, int z0, int x1, int z1, double folga) {
				List<Trecho> saida = new ArrayList<>();
				for (Trecho t : r.povoados().trechosPerto(x0, z0, x1, z1, folga)) {
					if (!t.rua() && !t.ferrovia()) {
						saida.add(t);
					}
				}
				return saida;
			}

			@Override
			public double altura(Trecho t, double s) {
				return r.greide().altura(t, s);
			}

			@Override
			public int chao(int x, int z) {
				return r.greide().chaoEm(x, z);
			}

			@Override
			public boolean destruido(Trecho t, double s) {
				return r.desgaste().destruido(t, s);
			}

			@Override
			public List<int[]> postos(Trecho t) {
				List<int[]> c = new ArrayList<>();
				for (Predio p : postos.apply(t)) {
					c.add(new int[] {p.x0(), p.z0(), p.x1(), p.z1()});
				}
				return c;
			}

			@Override
			public List<double[]> reservasDaSinalizacao(Trecho t) {
				return r.sinalizacaoDaRodovia(t).reservas(t);
			}

			@Override
			public List<int[]> evitar(int x0, int z0, int x1, int z1, double folga) {
				List<int[]> c = new ArrayList<>();
				c.addAll(dasPistas.perto(x0, z0, x1, z1, folga));
				c.addAll(dasQuedas.perto(x0, z0, x1, z1, folga));
				c.addAll(dosDistritos.perto(x0, z0, x1, z1, folga));
				// os aeroportos (a revisão, 16/10/2026: o MilitaresSemSobreposicaoTest achou um bloqueio no acesso de um aeroporto, que entra na
				// metrópole ao lado das rodovias): o alcance e cada pedaço do acesso, como caixas
				c.addAll(caixasDosAeroportos(r.aeroportos().aeroportos(), x0, z0, x1, z1, folga));
				return c;
			}

			@Override
			public boolean trilhoPerto(double x, double z, double folga) {
				return trilhoAte(ferrovias, x, z, folga);
			}

			@Override
			public List<Povoado> cidadesPerto(double x, double z) {
				return r.povoados().nosPerto((int) Math.floor(x), (int) Math.floor(z), 1);
			}
		};
		return new BasesDoMundo(b, postos, a -> {
			Trecho t = trechoDaJuncao(r.povoados(), a);
			return t == null ? (int) Math.round(r.greide().chaoEm((int) Math.floor(a[2]), (int) Math.floor(a[3]))) : (int) Math.floor(r.greide().altura(t, a[5]));
		}, leitura);
	}

	/** As caixas dos aeroportos a até 'folga' do retângulo: o alcance e a caixa de cada pedaço do acesso (a curva até a metrópole). */
	static List<int[]> caixasDosAeroportos(com.devilsden.ruinas.povoado.Aeroportos aeroportos, int x0, int z0, int x1, int z1, double folga) {
		List<int[]> c = new ArrayList<>();
		if (aeroportos == null) {
			return c;
		}
		for (com.devilsden.ruinas.povoado.Aeroportos.Sitio s : aeroportos.sitiosPerto(x0, z0, x1, z1, folga, true)) {
			c.add(s.alcance());
			Trecho t = s.acesso();
			for (int i = 0; i + 1 < t.xs().length; i++) {
				double ax = t.xs()[i];
				double az = t.zs()[i];
				double bx = t.xs()[i + 1];
				double bz = t.zs()[i + 1];
				if (Math.max(ax, bx) < x0 - folga - 8 || Math.min(ax, bx) > x1 + folga + 8 || Math.max(az, bz) < z0 - folga - 8
						|| Math.min(az, bz) > z1 + folga + 8) {
					continue;
				}
				c.add(new int[] {(int) Math.floor(Math.min(ax, bx)) - 6, (int) Math.floor(Math.min(az, bz)) - 6, (int) Math.ceil(Math.max(ax, bx)) + 6,
						(int) Math.ceil(Math.max(az, bz)) + 6});
			}
		}
		return c;
	}

	/** Algum trilho a menos de 'folga' do ponto? (os pontos do trecho do trilho) */
	public static boolean trilhoAte(Ferrovias ferrovias, double x, double z, double folga) {
		if (ferrovias == null) {
			return false;
		}
		int f = (int) Math.ceil(folga) + 16;
		for (Ferrovias.Trilho tr : ferrovias.trilhosPerto((int) Math.floor(x) - f, (int) Math.floor(z) - f, (int) Math.floor(x) + f, (int) Math.floor(z) + f, 0)) {
			Trecho t = tr.trecho();
			for (int i = 0; i + 1 < t.xs().length; i++) {
				if (Roteador.distanciaAoSegmento(x, z, t.xs()[i], t.zs()[i], t.xs()[i + 1], t.zs()[i + 1]) < folga + Math.max(tr.meiaEsquerda(), tr.meiaDireita())) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O trecho da rodovia da junção do acesso candidato ({px, pz, jx, jz, semente do trecho, estação}), ou null.
	 * ⛑ 17/10/2026 (a atualização de variação, frente 1C; a lição a-semente-no-double-perde-os-bits): a semente do trecho vai no double[] do
	 * acesso, que só guarda 53 bits; o "(long) a[4]" de antes quase nunca dava a semente de 64 bits, o trecho não era achado e a junção
	 * ficava na altura do chão cru (o plano B), não na do asfalto da rodovia (num aterro ou num corte, o degrau na ponta do acesso). Agora
	 * compara como double, só as rodovias (o conserto do presídio, PresidiosDoMundo.trechoDaJuncao); o BasesTest confere o trecho achado
	 * em todo acesso e a altura da junção igual ao greide dele.
	 */
	static Trecho trechoDaJuncao(Povoados povoados, double[] a) {
		int x = (int) Math.floor(a[2]);
		int z = (int) Math.floor(a[3]);
		for (Trecho t : povoados.trechosPerto(x - 16, z - 16, x + 16, z + 16, 16)) {
			if (!t.rua() && !t.ferrovia() && (double) t.semente() == a[4]) {
				return t;
			}
		}
		return null;
	}

	public Bases bases() {
		return this.bases;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A planta da base da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDaBase planta(Povoado cidade) {
		Sitio s = this.bases.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDaBase planta(Sitio s) {
		long chave = s.cidade().semente();
		Optional<PlantaDaBase> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDaBase p = PlantaDaBase.de(s, this.povoados, this.lotesAEvitar(s), this.alturaDaJuncao, this.leitura);
		Optional<PlantaDaBase> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** O que o acesso não atravessa: os postos das rodovias perto dos acessos candidatos e o núcleo com a mistura das OUTRAS bases. */
	List<int[]> lotesAEvitar(Sitio s) {
		List<int[]> lotes = new ArrayList<>();
		if (s.acessos().isEmpty()) {
			return lotes;
		}
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] t : s.acessos()) {
			c[0] = Math.min(c[0], Math.min(t[0], t[2]));
			c[1] = Math.min(c[1], Math.min(t[1], t[3]));
			c[2] = Math.max(c[2], Math.max(t[0], t[2]));
			c[3] = Math.max(c[3], Math.max(t[1], t[3]));
		}
		for (Sitio o : this.bases.sitiosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 16)) {
			if (o.cidade().semente() != s.cidade().semente()) {
				lotes.add(new int[] {o.x0() - Bases.MISTURA, o.z0() - Bases.MISTURA, o.x1() + Bases.MISTURA, o.z1() + Bases.MISTURA});
			}
		}
		for (Trecho t : this.povoados.trechosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 64)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (Predio p : this.postos.apply(t)) {
				lotes.add(new int[] {p.x0(), p.z0(), p.x1(), p.z1()});
			}
		}
		return lotes;
	}

	/** As plantas cujo alcance (o núcleo, a mistura e o acesso), alargado de 'folga', encosta no retângulo. */
	public List<PlantaDaBase> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDaBase> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDaBase> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDaBase p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.sitio().cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.bases.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDaBase> saida = new ArrayList<>();
		for (PlantaDaBase p : candidatas) {
			int[] a = p.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	/**
	 * O retângulo encosta no alcance de alguma base ou, desde 16/10/2026, no ACAMPAMENTO de algum bloqueio militar (o terreno reservado: a
	 * cratera e o espinho da Terra não nascem ali; a revisão do acampamento: a cratera debaixo dele deixava as colunas fundas sem a parte
	 * dela, a barraca no ar, e o espinho atravessava a lona)? Desde 17/10/2026, o retângulo do acampamento tem o anel do talude, e a RAMPA
	 * da pista até ele também é reservada.
	 */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		if (!this.bases.sitiosPerto(x0, z0, x1, z1, 0).isEmpty()) {
			return true;
		}
		for (BloqueiosMilitares.Bloqueio b : this.bloqueiosPerto(x0, z0, x1, z1, 0)) {
			for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
				int[] r = a.retangulo();
				if (r[0] <= x1 && r[2] >= x0 && r[1] <= z1 && r[3] >= z0) {
					return true;
				}
			}
			for (int[] r : b.rampa()) {
				if (r[0] <= x1 && r[0] >= x0 && r[1] <= z1 && r[1] >= z0) {
					return true;
				}
			}
		}
		return false;
	}

	private List<PlantaDaBase> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDaBase> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDaBase> lista = new ArrayList<>();
		for (Sitio s : this.bases.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDaBase> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDaBase> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}

	// ============================================================================================ os bloqueios militares
	/** Os bloqueios das entradas da metrópole, feitos uma vez e guardados (vazio fora das metrópoles). */
	public BloqueiosMilitares bloqueios(Povoado c) {
		if (c.tipo() != Povoados.Tipo.METROPOLE) {
			return BloqueiosMilitares.NENHUM;
		}
		BloqueiosMilitares b = this.bloqueios.get(c.semente());
		if (b != null) {
			return b;
		}
		if (this.bloqueios.size() > 2000) {
			this.bloqueios.clear();
		}
		BloqueiosMilitares novo = BloqueiosMilitares.daMetropole(c, this.povoados, this.leitura);
		BloqueiosMilitares antes = this.bloqueios.putIfAbsent(c.semente(), novo);
		return antes != null ? antes : novo;
	}

	/** A leitura do mundo que os bloqueios usam (os testes). */
	public BloqueiosMilitares.Leitura leitura() {
		return this.leitura;
	}

	/**
	 * O ACAMPAMENTO do bloqueio do acesso vai além do alcance da planta (a estrada da base com FOLGA_DO_ACESSO, 11, de cada lado; o
	 * acampamento vai a até ~26 do eixo dela): as plantas são buscadas até isto mais longe, e a caixa do bloqueio decide (⛑ 16/10/2026,
	 * a revisão: o chunk de fora do alcance não achava a planta, e a parte de lá do acampamento não nascia; o
	 * BloqueiosMilitaresTest.todoChunkDoAcampamentoAchaOBloqueio).
	 */
	static final int ALEM_DO_ALCANCE = 32;

	/** Todos os bloqueios militares (os das entradas e os dos acessos das bases) cuja caixa encosta no retângulo alargado de 'folga'. */
	public List<BloqueiosMilitares.Bloqueio> bloqueiosPerto(int x0, int z0, int x1, int z1, double folga) {
		List<BloqueiosMilitares.Bloqueio> saida = new ArrayList<>();
		double alcance = 600 + BloqueiosMilitares.ATE + 120 + folga;
		int celulas = (int) Math.ceil((Math.max(x1 - x0, z1 - z0) / 2.0 + alcance) / Povoados.CELULA_VILA) + 1;
		for (Povoado c : this.povoados.nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), celulas)) {
			if (c.tipo() != Povoados.Tipo.METROPOLE || Industrias.distancia(x0, z0, x1, z1, c.x(), c.z()) > c.raio() + BloqueiosMilitares.ATE + 120 + folga) {
				continue;
			}
			for (BloqueiosMilitares.Bloqueio b : this.bloqueios(c).lista()) {
				if (encosta(b, x0, z0, x1, z1, folga)) {
					saida.add(b);
				}
			}
		}
		for (PlantaDaBase p : this.perto(x0, z0, x1, z1, folga + ALEM_DO_ALCANCE)) {
			BloqueiosMilitares.Bloqueio b = p.bloqueio();
			if (b != null && encosta(b, x0, z0, x1, z1, folga)) {
				saida.add(b);
			}
		}
		return saida;
	}

	private static boolean encosta(BloqueiosMilitares.Bloqueio b, int x0, int z0, int x1, int z1, double folga) {
		int[] c = b.caixa();
		return c[0] - folga <= x1 && c[2] + folga >= x0 && c[1] - folga <= z1 && c[3] + folga >= z0;
	}

	/** As reservas dos bloqueios militares no trecho de rodovia (as das metrópoles das duas pontas); vazio na rua e na ferrovia. */
	public List<double[]> reservas(Trecho t) {
		if (t.rua() || t.ferrovia()) {
			return List.of();
		}
		List<double[]> r = new ArrayList<>();
		for (Povoado c : new Povoado[] {t.a(), t.b()}) {
			if (c.tipo() == Povoados.Tipo.METROPOLE) {
				r.addAll(this.bloqueios(c).reservas(t));
			}
		}
		return r;
	}
}
