package com.devilsden.ruinas.presidio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Predio;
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
import com.devilsden.ruinas.presidio.Presidios.Sitio;

import net.minecraft.server.level.ServerLevel;

/**
 * OS PRESÍDIOS DE UM MUNDO (17/10/2026): o sítio de cada um (Presidios, a conta pura) e a planta (PlantaDoPresidio), feitos uma vez e
 * guardados, e o que o resto pergunta por retângulo (o Rodovias.plantasPerto: a Construcao, o mod Carros e o mod Decoração; as obras do
 * chunk, o terreno reservado, o dev). Um objeto por Rodovias, guardado no próprio Rodovias (Rodovias.presidios, como as bases: um mapa
 * estático fraco por Rodovias o prenderia na memória). No mundo sem o M4A3 (as provas dos hashes de antes), NENHUM.
 * <p>
 * ⚑ A ordem de leitura (o nível 4): o sítio lê os povoados, a ferrovia, os aeroportos, as pistas de terra, as quedas, os distritos
 * industriais, as BASES MILITARES e os BLOQUEIOS MILITARES (o BasesDoMundo do Rodovias), os postos das rodovias, o chão cru e a altura do
 * greide na junção; a planta lê o sítio, os postos perto do acesso e os sítios dos outros presídios (para o acesso desviar deles). Nenhuma
 * outra conta lê os presídios.
 */
public final class PresidiosDoMundo {
	private static final int PLANTAS = 64;
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	/** Nenhum presídio (o mundo sem o M4A3: Rodovias.semM4A3). */
	public static final PresidiosDoMundo NENHUM = new PresidiosDoMundo(null, null, t -> List.of());

	private final Presidios presidios;
	private final Povoados povoados;
	private final Function<Trecho, List<Predio>> postos;
	private final Map<Long, Optional<PlantaDoPresidio>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDoPresidio>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDoPresidio>> mais) {
			return this.size() > 2048;
		}
	};

	/** Os presídios de um mundo de conta: a Presidios pronta e os postos de cada rodovia (o acesso desvia deles). */
	public PresidiosDoMundo(Presidios presidios, Povoados povoados, Function<Trecho, List<Predio>> postos) {
		this.presidios = presidios;
		this.povoados = povoados;
		this.postos = postos;
	}

	/** Os presídios do mundo do Rodovias (guardados no próprio Rodovias: Rodovias.presidios). */
	public static PresidiosDoMundo de(Rodovias r) {
		return r.presidios();
	}

	public static PresidiosDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** Os presídios de um Rodovias novo (só o Rodovias.presidios chama: um por mundo). */
	public static PresidiosDoMundo criar(Rodovias r) {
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
		// os sítios dos distritos industriais pela conta deles (uma Industrias própria, como a das bases: a conta é pura; o mapa fraco do
		// IndustriasDoMundo prenderia o Rodovias de quem só pede as plantas)
		Industrias industrias = new Industrias(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm, dasPistas,
				dasQuedas, dosPostos);
		Industrias.Caixas dosDistritos = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Industrias.Sitio s : industrias.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		// as bases militares (o alcance do sítio: o núcleo, a mistura e os acessos candidatos) e os bloqueios militares (as entradas das
		// metrópoles e os acessos das bases), do BasesDoMundo do Rodovias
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
		Presidios p = new Presidios(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm,
				a -> alturaDaJuncao(r.povoados(), r.greide(), r.desgaste(), a), dasPistas, dasQuedas, dosDistritos, dasBases, dosPostos, dosBloqueios);
		return new PresidiosDoMundo(p, r.povoados(), postos);
	}

	/**
	 * A altura do asfalto da rodovia na junção do acesso candidato ({px, pz, kx, kz, jx, jz, semente do trecho, estação}): o greide da
	 * rodovia na estação (o y do bloco). Presidios.SEM_JUNCAO (o candidato não serve) se o trecho não é achado ou se a rodovia SUMIU ali (o
	 * Desgaste: o pedaço destruído, só o chão com entulho) a até a largura do acesso com o talude, mais 2: o acesso não termina num buraco.
	 */
	static int alturaDaJuncao(Povoados povoados, com.devilsden.ruinas.estrada.Greide greide, com.devilsden.ruinas.estrada.Desgaste desgaste, double[] a) {
		Trecho t = trechoDaJuncao(povoados, a);
		if (t == null) {
			return Presidios.SEM_JUNCAO;
		}
		double meia = PlantaDoPresidio.MEIO_ACESSO + PlantaDoPresidio.TALUDE_DO_ACESSO + 2;
		for (double e = a[7] - meia; e <= a[7] + meia; e += 1) {
			if (desgaste.destruido(t, e)) {
				return Presidios.SEM_JUNCAO;
			}
		}
		return (int) Math.floor(greide.altura(t, a[7]));
	}

	/**
	 * O trecho da rodovia da junção do acesso candidato ({px, pz, kx, kz, jx, jz, semente do trecho, estação}), ou null.
	 * ⛑ 17/10/2026 (a revisão): a semente do trecho vai no double[] do acesso, que só guarda 53 bits; o "(long) a[6]" de antes quase nunca dava
	 * a semente de 64 bits, o trecho não era achado e a junção ficava na altura do chão cru (não na do asfalto da rodovia, que pode estar num
	 * aterro ou num corte), e a conferência "a rodovia no chão na junção" não conferia nada. Agora compara como double, só as rodovias.
	 */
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
	public Presidios presidios() {
		return this.presidios;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A planta do presídio da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDoPresidio planta(Povoado cidade) {
		if (this.presidios == null) {
			return null;
		}
		Sitio s = this.presidios.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDoPresidio planta(Sitio s) {
		long chave = s.cidade().semente();
		Optional<PlantaDoPresidio> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDoPresidio p = PlantaDoPresidio.de(s, this.povoados, this.lotesAEvitar(s));
		Optional<PlantaDoPresidio> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/**
	 * O que o acesso não atravessa: o núcleo com a mistura dos OUTROS presídios (os postos das rodovias o sítio já evita) e, por garantia, os
	 * postos perto dos acessos candidatos.
	 */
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
		for (Sitio o : this.presidios.sitiosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 16)) {
			if (o.cidade().semente() != s.cidade().semente()) {
				lotes.add(new int[] {o.x0() - Presidios.MISTURA, o.z0() - Presidios.MISTURA, o.x1() + Presidios.MISTURA, o.z1() + Presidios.MISTURA});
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
	public List<PlantaDoPresidio> perto(int x0, int z0, int x1, int z1, double folga) {
		if (this.presidios == null) {
			return List.of();
		}
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDoPresidio> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDoPresidio> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDoPresidio p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.presidios.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDoPresidio> saida = new ArrayList<>();
		for (PlantaDoPresidio p : candidatas) {
			int[] a = p.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	/** O retângulo encosta no alcance de algum presídio (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return this.presidios != null && !this.presidios.sitiosPerto(x0, z0, x1, z1, 0).isEmpty();
	}

	private List<PlantaDoPresidio> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDoPresidio> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDoPresidio> lista = new ArrayList<>();
		for (Sitio s : this.presidios.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDoPresidio> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDoPresidio> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}
}
