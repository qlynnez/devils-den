package com.devilsden.ruinas.industria;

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
import com.devilsden.ruinas.industria.Industrias.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;

import net.minecraft.server.level.ServerLevel;

/**
 * OS DISTRITOS INDUSTRIAIS DE UM MUNDO (M4A5, 16/10/2026): o sítio de cada um (Industrias, a conta pura) e a planta (PlantaDaIndustria),
 * feitos uma vez e guardados, e o que o resto pergunta por retângulo (as obras do chunk, os veículos, o terreno reservado, o dev). Um
 * objeto por Rodovias (o mundo), guardado no próprio Rodovias pelo sitioDaVariacao (o gancho que já existe; o Rodovias não muda).
 * ⛑ A B1 da rota nova (28/11/2026): até ali, o guardado ficava AQUI, num WeakHashMap estático pelo Rodovias, e o valor segurava a chave (os
 * postos e a altura da junção leem o Rodovias): o mapa fraco nunca soltava, e todo mundo que pediu os distritos ficava vivo até o fim da JVM
 * (56 a 88% das amostras do JFR nos executores dos testes do Carros, o doc 05). No Rodovias, os distritos vivem e morrem com o mundo
 * (no jogo, o Rodovias sai no SERVER_STOPPED: o Rodovias.esquecerOsMundos).
 * <p>
 * ⚑ A ordem de leitura: o sítio lê os povoados, a ferrovia, os sítios dos aeroportos, os das pistas de terra (o Pistas do Rodovias: a
 * caixa de cada uma), as QUEDAS de avião (o QuedasDoMundo do Rodovias: a caixa do chão de cada uma), os POSTOS das rodovias (a
 * PlantaDaRodovia: o núcleo longe deles) e o chão cru; a planta lê o sítio, os POSTOS perto do acesso e os SÍTIOS dos outros distritos (para
 * o acesso desviar deles) e a altura do greide na junção. Nenhuma outra conta lê os distritos.
 */
public final class IndustriasDoMundo {
	private static final int PLANTAS = 64;
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	private final Industrias industrias;
	private final Povoados povoados;
	private final Function<Trecho, List<Predio>> postos;
	private final ToIntFunction<double[]> alturaDaJuncao;
	private final Map<Long, Optional<PlantaDaIndustria>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDaIndustria>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDaIndustria>> mais) {
			return this.size() > 2048;
		}
	};

	/**
	 * Os distritos de um mundo de conta: a Industrias pronta, os postos de cada rodovia ('postos': a planta da rodovia) e a altura do
	 * asfalto na junção do acesso ('alturaDaJuncao', do acesso candidato inteiro: {px, pz, jx, jz, semente do trecho, estação}).
	 */
	public IndustriasDoMundo(Industrias industrias, Function<Trecho, List<Predio>> postos, ToIntFunction<double[]> alturaDaJuncao) {
		this.industrias = industrias;
		this.povoados = industrias.povoados();
		this.postos = postos;
		this.alturaDaJuncao = alturaDaJuncao;
	}

	/** Os distritos do mundo do Rodovias, com os vulcões dados (os testes passam os do mundo de teste). */
	public static IndustriasDoMundo de(Rodovias r, Ferrovias.Vulcoes vulcoes) {
		return r.sitioDaVariacao(IndustriasDoMundo.class, mundo -> novo(mundo, vulcoes));
	}

	/** Os distritos do mundo do jogo (os vulcões pelo sal do mundo, como o Rodovias.de). */
	public static IndustriasDoMundo de(ServerLevel level) {
		return Rodovias.de(level).sitioDaVariacao(IndustriasDoMundo.class, mundo -> {
			long sal = SalDosVulcoes.de(level);
			return novo(mundo, (x0, z0, x1, z1) -> centrosDosVulcoes(sal, x0, z0, x1, z1));
		});
	}

	/** Os centros dos vulcões (um por quadrado de Vulcoes.CELULA) cujo quadrado encosta no retângulo: {x, z} (o mesmo do Rodovias). */
	static List<double[]> centrosDosVulcoes(long sal, double x0, double z0, double x1, double z1) {
		List<double[]> centros = new ArrayList<>();
		for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
			for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
				Vulcoes.Centro c = Vulcoes.centroDaCelula(sal, cx, cz);
				centros.add(new double[] {c.x() + 0.5, c.z() + 0.5});
			}
		}
		return centros;
	}

	private static IndustriasDoMundo novo(Rodovias r, Ferrovias.Vulcoes vulcoes) {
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
		// os prédios da beira das rodovias (os postos, até ~50 do meio da pista): o núcleo fica longe deles (a revisão do M4A5, 16/10/2026)
		Industrias.Caixas dosPostos = (x0, z0, x1, z1, folga) -> postosPerto(r.povoados(), t -> r.plantaDaRodovia(t).predios(), x0, z0, x1, z1, folga);
		Industrias ind = new Industrias(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), vulcoes, r.greide()::chaoEm, dasPistas, dasQuedas,
				dosPostos);
		return new IndustriasDoMundo(ind, t -> r.plantaDaRodovia(t).predios(), a -> {
			Trecho t = trechoDaJuncao(r.povoados(), a);
			return t == null ? (int) Math.round(r.greide().chaoEm((int) Math.floor(a[2]), (int) Math.floor(a[3]))) : (int) Math.floor(r.greide().altura(t, a[5]));
		});
	}

	/** As caixas {x0, z0, x1, z1} dos prédios das rodovias (não das ruas nem da ferrovia) que ficam a até 'folga' do retângulo. */
	public static List<int[]> postosPerto(Povoados povoados, Function<Trecho, List<Predio>> postos, int x0, int z0, int x1, int z1, double folga) {
		List<int[]> c = new ArrayList<>();
		// o posto vai até ~50 blocos do meio da pista: as rodovias a até a folga mais 64 do retângulo
		for (Trecho t : povoados.trechosPerto(x0, z0, x1, z1, folga + 64)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (Predio p : postos.apply(t)) {
				if (p.x0() - folga <= x1 && p.x1() + folga >= x0 && p.z0() - folga <= z1 && p.z1() + folga >= z0) {
					c.add(new int[] {p.x0(), p.z0(), p.x1(), p.z1()});
				}
			}
		}
		return c;
	}

	/**
	 * O trecho da rodovia com a semente a[4], perto da junção (a[2], a[3]), ou null.
	 * ⛑ 17/10/2026 (a atualização de variação, frente 1C; a lição a-semente-no-double-perde-os-bits): a semente do trecho vai no double[] do
	 * acesso, que só guarda 53 bits; o "(long) a[4]" de antes quase nunca dava a semente de 64 bits, o trecho não era achado e a junção
	 * ficava na altura do chão cru (o plano B), não na do asfalto da rodovia (num aterro ou num corte, o degrau na ponta do acesso). Agora
	 * compara como double, só as rodovias (o conserto do presídio, PresidiosDoMundo.trechoDaJuncao); o IndustriasTest confere o trecho
	 * achado em todo acesso e a altura da junção igual ao greide dele.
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

	public Industrias industrias() {
		return this.industrias;
	}

	/** A planta do distrito da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDaIndustria planta(Povoado cidade) {
		Sitio s = this.industrias.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDaIndustria planta(Sitio s) {
		long chave = s.cidade().semente();
		Optional<PlantaDaIndustria> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDaIndustria p = PlantaDaIndustria.de(s, this.povoados, this.lotesAEvitar(s), this.alturaDaJuncao);
		Optional<PlantaDaIndustria> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/**
	 * O que o acesso não atravessa: os lotes dos postos das rodovias perto dos acessos candidatos e o núcleo com a mistura dos OUTROS
	 * distritos (o de uma metrópole vizinha, do outro lado do Voronoi: sem isto, o acesso de um podia cortar a cerca e o pátio do outro;
	 * a revisão do M4A5, 16/10/2026). Os sítios dos outros são conta pura e não leem planta nenhuma: a ordem não muda nada.
	 */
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
		for (Sitio o : this.industrias.sitiosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 16)) {
			if (o.cidade().semente() != s.cidade().semente()) {
				lotes.add(new int[] {o.x0() - Industrias.MISTURA, o.z0() - Industrias.MISTURA, o.x1() + Industrias.MISTURA, o.z1() + Industrias.MISTURA});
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
	public List<PlantaDaIndustria> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDaIndustria> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDaIndustria> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDaIndustria p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.sitio().cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.industrias.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDaIndustria> saida = new ArrayList<>();
		for (PlantaDaIndustria p : candidatas) {
			int[] a = p.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	/** O retângulo encosta no alcance de algum distrito (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		// só os sítios (a conta barata, sem a planta): o alcance do sítio cobre o da planta
		return !this.industrias.sitiosPerto(x0, z0, x1, z1, 0).isEmpty();
	}

	private List<PlantaDaIndustria> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDaIndustria> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDaIndustria> lista = new ArrayList<>();
		for (Sitio s : this.industrias.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDaIndustria> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDaIndustria> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}
}
