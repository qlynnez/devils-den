package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS AEROPORTOS DE UM MUNDO (M4A1d), do lado do Rodovias: o sítio de cada um (Aeroportos, a conta pura que lê os povoados
 * e a ferrovia) e a planta (PlantaDoAeroporto, com a altura H e o acesso), feitas uma vez e guardadas, e as perguntas que o
 * resto faz por retângulo: os aeroportos perto (o chão, a mobília, a Construcao, as ruas de dentro) e os acessos perto (a
 * lista de trechos de cada região do Rodovias). Um objeto por mundo, dentro do Rodovias.
 *
 * ⚑ A ordem de leitura (plano §3.4): o sítio lê só os povoados e a ferrovia; a planta lê o sítio, o chão e o greide (e prende
 * nele a altura dos nós dela); ninguém aqui pede uma planta de metrópole (crítica 3.3: a planta da metrópole pede o
 * acesso daqui, dentro do computeIfAbsent dela). Os mapas seguem "get, calcular fora, putIfAbsent".
 */
public final class AeroportosDoMundo {
	/** As plantas guardadas passam disto e a lista recomeça (cada uma tem poucas centenas de KB). */
	private static final int PLANTAS = 256;
	/** Os aeroportos perto de cada região de REGIAO blocos (com a folga) ficam guardados. */
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	private final Aeroportos aeroportos;
	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Greide greide;
	private final Desgaste desgaste;
	private final Rodovias.EstilosEm estilosEm;
	private final Map<Long, Optional<PlantaDoAeroporto>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDoAeroporto>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDoAeroporto>> mais) {
			return this.size() > 2048;
		}
	};

	AeroportosDoMundo(Povoados povoados, Ferrovias ferrovias, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste,
			Rodovias.EstilosEm estilosEm) {
		this.aeroportos = new Aeroportos(povoados, ferrovias, vulcoes);
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.greide = greide;
		this.desgaste = desgaste;
		this.estilosEm = estilosEm;
	}

	/** O sítio (a conta pura) de cada aeroporto deste mundo. */
	public Aeroportos aeroportos() {
		return this.aeroportos;
	}

	/** A planta do aeroporto da metrópole (null se ela não tem aeroporto), feita uma vez e guardada. */
	public PlantaDoAeroporto planta(Povoado metro) {
		Sitio s = this.aeroportos.sitio(metro);
		return s == null ? null : this.planta(s);
	}

	private PlantaDoAeroporto planta(Sitio s) {
		long chave = s.metropole().semente();
		Optional<PlantaDoAeroporto> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDoAeroporto p = PlantaDoAeroporto.de(s, this.povoados, this.ferrovias, this.greide, this.desgaste, this.estilosEm.em(s.cx(), s.cz()));
		Optional<PlantaDoAeroporto> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** O acesso do aeroporto da metrópole (com a altura da porta já presa em H), ou null. */
	public Trecho acesso(Povoado metro) {
		PlantaDoAeroporto p = this.planta(metro);
		return p == null ? null : p.acesso();
	}

	/**
	 * As plantas cujo alcance (a cerca, a mistura do chão e as luzes de aproximação), alargado de 'folga', encosta no
	 * retângulo. Até FOLGA_DA_REGIAO, pelas regiões guardadas; mais, direto.
	 */
	public List<PlantaDoAeroporto> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDoAeroporto> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDoAeroporto> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDoAeroporto p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.sitio().metropole().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, folga, false)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDoAeroporto> saida = new ArrayList<>();
		for (PlantaDoAeroporto p : candidatas) {
			int[] a = p.sitio().alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	private List<PlantaDoAeroporto> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDoAeroporto> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDoAeroporto> lista = new ArrayList<>();
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO, false)) {
			lista.add(this.planta(s));
		}
		List<PlantaDoAeroporto> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDoAeroporto> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}

	/** Os acessos que passam a até 'folga' do retângulo (a curva de cada um, pela caixa dela). */
	public List<Trecho> acessosPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Trecho> perto = new ArrayList<>();
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, folga, true)) {
			PlantaDoAeroporto p = this.planta(s);
			if (p != null && Povoados.indicesPerto(p.acesso(), x0, z0, x1, z1, folga) != null) {
				perto.add(p.acesso());
			}
		}
		return perto;
	}

	/** O círculo (x, z, raio) encosta na cerca de um aeroporto alargada de 'folga'? (a ruína que cairia nele não nasce) */
	public boolean cobre(int x, int z, int raio, double folga) {
		for (PlantaDoAeroporto p : this.perto(x - raio, z - raio, x + raio, z + raio, 0)) {
			if (p.sitio().distanciaACerca(x, z) < raio + folga) {
				return true;
			}
		}
		return false;
	}
}
