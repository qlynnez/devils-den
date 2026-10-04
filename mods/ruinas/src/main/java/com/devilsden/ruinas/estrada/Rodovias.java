package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.SalDosPovoados;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * As rodovias de um mundo: os povoados (onde elas começam e terminam), o greide (a altura do asfalto)
 * e o desgaste. Um objeto por mundo, guardado: a feature Estrada roda em vários chunks ao mesmo
 * tempo (em várias threads), e todos usam o mesmo.
 *
 * O chão do greide é o terreno "cru" dado pelo gerador de chunks (getBaseHeight): sai da semente e
 * da posição, sem gerar o chunk. Por isso o greide de um ponto é o mesmo, gere-se primeiro o chunk
 * da esquerda ou o da direita.
 */
public final class Rodovias {
	/** Até quantos blocos do meio da pista a estrada mexe no mundo (pista, acostamento e taludes). */
	public static final double ALCANCE = Estrada.BORDA + Estrada.TALUDE + 1;
	/** As rodovias perto de cada quadrado deste tamanho ficam guardadas. */
	static final int REGIAO = 256;

	private static final Map<ServerLevel, Rodovias> POR_MUNDO = new WeakHashMap<>();

	private final Povoados povoados;
	private final Greide greide;
	/** Quantas vezes o chão cru foi medido, e quanto tempo levou: o custo das estradas na geração. */
	private final AtomicLong medidas = new AtomicLong();
	private final AtomicLong nanos = new AtomicLong();
	private final Desgaste desgaste;
	private final Map<Long, List<Trecho>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Trecho>> mais) {
			return this.size() > 4096;
		}
	};

	public Rodovias(Povoados povoados, Greide.Chao chao) {
		this.povoados = povoados;
		this.greide = new Greide((x, z) -> {
			long inicio = System.nanoTime();
			int y = chao.em(x, z);
			this.nanos.addAndGet(System.nanoTime() - inicio);
			this.medidas.incrementAndGet();
			return y;
		});
		this.desgaste = new Desgaste(povoados);
	}

	/** "N medidas do chão em T ms": o custo das estradas até agora, neste mundo. */
	public String custo() {
		long n = this.medidas.get();
		return String.format(java.util.Locale.ROOT, "%d medidas do chão em %.0f ms (%.3f ms cada)", n, this.nanos.get() / 1e6,
				n == 0 ? 0 : this.nanos.get() / 1e6 / n);
	}

	public static synchronized Rodovias de(ServerLevel level) {
		return POR_MUNDO.computeIfAbsent(level, mundo -> {
			ChunkGenerator gerador = mundo.getChunkSource().getGenerator();
			RandomState estado = mundo.getChunkSource().randomState();
			// getBaseHeight devolve o primeiro ar acima do chão; o topo do chão é um abaixo
			return new Rodovias(SalDosPovoados.de(mundo),
					(x, z) -> gerador.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, mundo, estado) - 1);
		});
	}

	public Povoados povoados() {
		return this.povoados;
	}

	public Greide greide() {
		return this.greide;
	}

	public Desgaste desgaste() {
		return this.desgaste;
	}

	/** As rodovias que passam a até ALCANCE blocos do retângulo [x0, x1] × [z0, z1]. */
	public List<Trecho> trechosPerto(int x0, int z0, int x1, int z1) {
		Set<Trecho> vistos = Collections.newSetFromMap(new IdentityHashMap<>());
		List<Trecho> perto = new ArrayList<>();
		for (int rx = Math.floorDiv(x0, REGIAO); rx <= Math.floorDiv(x1, REGIAO); rx++) {
			for (int rz = Math.floorDiv(z0, REGIAO); rz <= Math.floorDiv(z1, REGIAO); rz++) {
				for (Trecho t : this.daRegiao(rx, rz)) {
					if (vistos.add(t) && Povoados.indicesPerto(t, x0, z0, x1, z1, ALCANCE) != null) {
						perto.add(t);
					}
				}
			}
		}
		return perto;
	}

	private List<Trecho> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<Trecho> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<Trecho> lista = List.copyOf(this.povoados.trechosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, ALCANCE + Povoados.PASSO));
		synchronized (this.porRegiao) {
			this.porRegiao.put(chave, lista);
		}
		return lista;
	}
}
