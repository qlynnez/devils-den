package com.devilsden.ruinas.residuos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios.Sitio;

import net.minecraft.server.level.ServerLevel;

/**
 * OS ATERROS SANITÁRIOS DE UM MUNDO (a atualização de variação, a frente 1L, 17/10/2026): o sítio de cada aterro (AterrosSanitarios, a
 * conta pura) e a planta (PlantaDoAterroSanitario), feitos uma vez e guardados, e o que o resto pergunta por retângulo (o contrato do plano
 * da variação, §8.2): a 1E (o ocupa: as torres e as subestações desviam), a 1V (os lugaresDoCaminhao), a decoração (as frentesDeTrabalho),
 * o terreno reservado (o reservado, inscrito no DevilsDenRuinas) e o dev (IrNoAterroSanitario). Um objeto por Rodovias, guardado no próprio
 * Rodovias (o Rodovias.sitioDaVariacao, o complemento do commit de reserva: um mapa estático fraco por Rodovias o prenderia na memória).
 * <p>
 * ⚑ A ordem de leitura (o nível 5): o sítio lê os povoados, a ferrovia, os aeroportos, as pistas de terra, as quedas, os distritos
 * industriais, as BASES e os BLOQUEIOS MILITARES, os PRESÍDIOS, os postos das rodovias, o chão cru e a altura do greide na junção; a
 * planta lê o sítio, os postos perto do acesso e os sítios dos outros aterros (para o acesso desviar deles). Nenhuma conta de antes lê os
 * aterros. A dona pode acrescentar à API; trocar, só com o integrador.
 */
public final class AterrosSanitariosDoMundo {
	private static final int PLANTAS = 48;
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;
	/** A folga do ocupa em volta do alcance (as torres da 1E e as subestações ficam fora dela). */
	public static final int FOLGA_DO_OCUPA = 8;

	/** Nenhum aterro (o mundo sem a conta). */
	public static final AterrosSanitariosDoMundo NENHUM = new AterrosSanitariosDoMundo(null, null, t -> List.of());

	/** A cena do caminhão de lixo no aterro (o NoAterroSanitario do mod Carros). */
	public enum Cena {
		RAMPA, PLATAFORMA, TOMBADO
	}

	/** O lugar de um caminhão de lixo no aterro: o meio (x, z), o chão y (o primeiro bloco de ar), o rumo (o yaw do jogo: 0 sul, 90 oeste) e a cena. */
	public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena) {
	}

	private final AterrosSanitarios aterros;
	private final Povoados povoados;
	private final Function<Trecho, List<Predio>> postos;
	private final Map<Long, Optional<PlantaDoAterroSanitario>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDoAterroSanitario>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDoAterroSanitario>> mais) {
			return this.size() > 2048;
		}
	};

	/** Os aterros de um mundo de conta: a AterrosSanitarios pronta e os postos de cada rodovia (o acesso desvia deles). */
	public AterrosSanitariosDoMundo(AterrosSanitarios aterros, Povoados povoados, Function<Trecho, List<Predio>> postos) {
		this.aterros = aterros;
		this.povoados = povoados;
		this.postos = postos;
	}

	/** Os aterros do mundo do Rodovias (guardados no próprio Rodovias: Rodovias.sitioDaVariacao). */
	public static AterrosSanitariosDoMundo de(Rodovias rodovias) {
		return rodovias.sitioDaVariacao(AterrosSanitariosDoMundo.class, AterrosSanitariosDoMundo::criar);
	}

	/** Os aterros do mundo do jogo (os do Rodovias dele). */
	public static AterrosSanitariosDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** Os aterros de um Rodovias novo (só o de(Rodovias) chama, pelo sitioDaVariacao: um por mundo). */
	static AterrosSanitariosDoMundo criar(Rodovias r) {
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
		// os distritos pela conta deles (uma Industrias própria, como a dos presídios: a conta é pura)
		Industrias industrias = new Industrias(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm, dasPistas,
				dasQuedas, dosPostos);
		Industrias.Caixas dosDistritos = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Industrias.Sitio s : industrias.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		BasesDoMundo militares = r.bases();
		Industrias.Caixas dasBases = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Bases.Sitio s : militares.bases().sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		Industrias.Caixas dosBloqueios = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (BloqueiosMilitares.Bloqueio b : militares.bloqueiosPerto(x0, z0, x1, z1, folga)) {
				c.add(b.caixa());
			}
			return c;
		};
		// os presídios (o nível 4): o alcance do sítio (o núcleo, a mistura e os acessos candidatos)
		Presidios presidios = r.presidios().presidios();
		Industrias.Caixas dosPresidios = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			if (presidios != null) {
				for (Presidios.Sitio s : presidios.sitiosPerto(x0, z0, x1, z1, folga)) {
					c.add(s.alcance());
				}
			}
			return c;
		};
		AterrosSanitarios a = new AterrosSanitarios(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm,
				j -> alturaDaJuncao(r.povoados(), r.greide(), r.desgaste(), j), dasPistas, dasQuedas, dosDistritos, dasBases, dosPresidios, dosPostos,
				dosBloqueios);
		return new AterrosSanitariosDoMundo(a, r.povoados(), postos);
	}

	/**
	 * A altura do asfalto da rodovia na junção do acesso candidato: o greide na estação; SEM_JUNCAO se o trecho não é achado ou se a rodovia
	 * SUMIU ali (o pedaço destruído) a até a largura do acesso com o talude, mais 2 (o jeito do presídio).
	 */
	static int alturaDaJuncao(Povoados povoados, Greide greide, Desgaste desgaste, double[] a) {
		Trecho t = trechoDaJuncao(povoados, a);
		if (t == null) {
			return AterrosSanitarios.SEM_JUNCAO;
		}
		double meia = PlantaDoAterroSanitario.MEIO_ACESSO + PlantaDoAterroSanitario.TALUDE_DO_ACESSO + 2;
		for (double e = a[7] - meia; e <= a[7] + meia; e += 1) {
			if (desgaste.destruido(t, e)) {
				return AterrosSanitarios.SEM_JUNCAO;
			}
		}
		return (int) Math.floor(greide.altura(t, a[7]));
	}

	/** O trecho da rodovia da junção do acesso candidato, ou null (a semente comparada como double: o acesso guarda só 53 bits). */
	static Trecho trechoDaJuncao(Povoados povoados, double[] a) {
		int x = (int) Math.floor(a[4]);
		int z = (int) Math.floor(a[5]);
		for (Trecho t : povoados.trechosPerto(x - 16, z - 16, x + 16, z + 16, 16)) {
			if (!t.rua() && !t.ferrovia() && (double) t.semente() == a[6]) {
				return t;
			}
		}
		return null;
	}

	/** A conta dos sítios (null no NENHUM). */
	public AterrosSanitarios aterros() {
		return this.aterros;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A planta do aterro da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDoAterroSanitario planta(Povoado cidade) {
		if (this.aterros == null) {
			return null;
		}
		Sitio s = this.aterros.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDoAterroSanitario planta(Sitio s) {
		long chave = s.cidade().semente();
		Optional<PlantaDoAterroSanitario> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDoAterroSanitario p = PlantaDoAterroSanitario.de(s, this.povoados, this.lotesAEvitar(s));
		Optional<PlantaDoAterroSanitario> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** O que o acesso não atravessa: o núcleo com a mistura dos OUTROS aterros e, por garantia, os postos perto dos acessos candidatos. */
	private List<int[]> lotesAEvitar(Sitio s) {
		List<int[]> lotes = new ArrayList<>();
		if (s.acessos().isEmpty()) {
			return lotes;
		}
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] t : s.acessos()) {
			for (int k = 0; k <= 4; k += 2) {
				c[0] = Math.min(c[0], t[k]);
				c[1] = Math.min(c[1], t[k + 1]);
				c[2] = Math.max(c[2], t[k]);
				c[3] = Math.max(c[3], t[k + 1]);
			}
		}
		int m = AterrosSanitarios.MISTURA;
		for (Sitio o : this.aterros.sitiosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 16)) {
			if (o.cidade().semente() != s.cidade().semente()) {
				lotes.add(new int[] {o.x0() - m, o.z0() - m, o.x1() + m, o.z1() + m});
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
	public List<PlantaDoAterroSanitario> perto(int x0, int z0, int x1, int z1, double folga) {
		if (this.aterros == null) {
			return List.of();
		}
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDoAterroSanitario> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDoAterroSanitario> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDoAterroSanitario p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.aterros.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDoAterroSanitario> saida = new ArrayList<>();
		for (PlantaDoAterroSanitario p : candidatas) {
			int[] a = p.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	/** O retângulo encosta num aterro, no acesso dele ou na folga em volta (FOLGA_DO_OCUPA)? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return !this.perto(x0, z0, x1, z1, FOLGA_DO_OCUPA).isEmpty();
	}

	/** O retângulo encosta no terreno de algum aterro (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return this.aterros != null && !this.aterros.sitiosPerto(x0, z0, x1, z1, 0).isEmpty();
	}

	/** Os lugares dos caminhões de lixo no aterro cujo meio cai no retângulo. */
	public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1) {
		List<LugarDoCaminhao> saida = new ArrayList<>();
		for (PlantaDoAterroSanitario p : this.perto(x0, z0, x1, z1, 0)) {
			for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				if (l.x() >= x0 && l.x() < x1 + 1 && l.z() >= z0 && l.z() < z1 + 1) {
					saida.add(l);
				}
			}
		}
		return saida;
	}

	/** As frentes de trabalho (o lixo à mostra) que encostam no retângulo, cada uma {x0, z0, x1, z1, y} (y: o primeiro bloco de ar). */
	public List<int[]> frentesDeTrabalho(int x0, int z0, int x1, int z1) {
		List<int[]> saida = new ArrayList<>();
		for (PlantaDoAterroSanitario p : this.perto(x0, z0, x1, z1, 0)) {
			int[] f = p.frenteDeTrabalho();
			if (f[0] <= x1 && f[2] >= x0 && f[1] <= z1 && f[3] >= z0) {
				saida.add(f);
			}
		}
		return saida;
	}

	private List<PlantaDoAterroSanitario> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDoAterroSanitario> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDoAterroSanitario> lista = new ArrayList<>();
		for (Sitio s : this.aterros.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDoAterroSanitario> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDoAterroSanitario> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}
}
