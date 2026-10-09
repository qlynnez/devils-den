package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Pistas.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PISTAS DE TERRA DE UM MUNDO (M4A2g, 09/10/2026), do lado do Rodovias: o sítio de cada uma (Pistas, a conta pura que lê os povoados,
 * a ferrovia, os sítios dos aeroportos e o chão cru) e a planta (PlantaDaPista), feitas uma vez e guardadas, e o que o resto pergunta por
 * retângulo: as pistas perto (o ChaoDaPista, a Construcao pelo Rodovias.plantasPerto, o mod Carros). Um objeto por mundo, dentro do
 * Rodovias.
 *
 * ⚑ A ordem de leitura: o sítio lê só os povoados, a ferrovia, os sítios dos aeroportos e o chão cru; a planta lê o sítio e os POSTOS
 * das rodovias perto da trilha (a planta da rodovia, que nunca lê as pistas: 'postos'), para a trilha desviar deles. Os mapas seguem
 * "get, calcular fora, putIfAbsent": nenhuma planta é pedida dentro do computeIfAbsent de outra.
 */
public final class PistasDoMundo {
	/** As plantas guardadas passam disto e a lista recomeça. */
	private static final int PLANTAS = 512;
	/** As pistas perto de cada região de REGIAO blocos (com a folga) ficam guardadas. */
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	private final Pistas pistas;
	private final Povoados povoados;
	private final Desgaste desgaste;
	private final Function<Trecho, List<Predio>> postos;
	private final Map<Long, Optional<PlantaDaPista>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDaPista>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDaPista>> mais) {
			return this.size() > 2048;
		}
	};

	/**
	 * 'postos': os prédios da planta de cada rodovia (os postos da beira dela: a planta da rodovia do Rodovias), lidos só para a trilha da
	 * pista desviar deles.
	 */
	PistasDoMundo(Povoados povoados, Ferrovias ferrovias, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste, Aeroportos aeroportos,
			Function<Trecho, List<Predio>> postos) {
		this.pistas = new Pistas(povoados, ferrovias, aeroportos, vulcoes, greide::chaoEm);
		this.povoados = povoados;
		this.desgaste = desgaste;
		this.postos = postos;
	}

	/** O sítio (a conta pura) de cada pista deste mundo. */
	public Pistas pistas() {
		return this.pistas;
	}

	/** A planta da pista de terra da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDaPista planta(Povoado cidade) {
		Sitio s = this.pistas.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDaPista planta(Sitio s) {
		long chave = s.cidade().semente();
		Optional<PlantaDaPista> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDaPista p = PlantaDaPista.de(s, this.povoados, this.desgaste, this.lotesAEvitar(s));
		Optional<PlantaDaPista> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** Os lotes dos postos das rodovias da rede perto das trilhas candidatas do sítio (a trilha não passa por eles). */
	private List<int[]> lotesAEvitar(Sitio s) {
		List<int[]> lotes = new ArrayList<>();
		if (s.trilhas().isEmpty()) {
			return lotes;
		}
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] t : s.trilhas()) {
			c[0] = Math.min(c[0], Math.min(t[0], t[2]));
			c[1] = Math.min(c[1], Math.min(t[1], t[3]));
			c[2] = Math.max(c[2], Math.max(t[0], t[2]));
			c[3] = Math.max(c[3], Math.max(t[1], t[3]));
		}
		for (Trecho t : this.povoados.trechosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 64)) {
			for (Predio p : this.postos.apply(t)) {
				lotes.add(new int[] {p.x0(), p.z0(), p.x1(), p.z1()});
			}
		}
		return lotes;
	}

	/**
	 * As plantas cujo alcance (o núcleo, a mistura e as trilhas), alargado de 'folga', encosta no retângulo. Até FOLGA_DA_REGIAO, pelas
	 * regiões guardadas; mais, direto.
	 */
	public List<PlantaDaPista> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDaPista> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDaPista> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDaPista p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.sitio().cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.pistas.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDaPista> saida = new ArrayList<>();
		for (PlantaDaPista p : candidatas) {
			int[] a = p.sitio().alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	private List<PlantaDaPista> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDaPista> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDaPista> lista = new ArrayList<>();
		for (Sitio s : this.pistas.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDaPista> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDaPista> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}
}
