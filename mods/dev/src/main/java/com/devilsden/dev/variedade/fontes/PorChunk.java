package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * As coisas de uma conta GRANDE (a cidade inteira, a rodovia inteira, a mina, o distrito) INDEXADAS POR CHUNK, guardadas enquanto o mundo é o
 * mesmo (a autoauditoria final da decoração parte 3, 13/11/2026). O medidor chama a fonte chunk a chunk; a conta da cidade sai uma vez e cada
 * chunk lê só a parte dele. Um LRU pequeno pela chave da conta (a semente da cidade, do trecho...): conta pura, só poupa a repetição.
 */
final class PorChunk {
	private final int guarda;
	private Rodovias doMundo;
	private final Map<Long, Map<Long, List<Fonte.Coisa>>> guardados;

	PorChunk(int guarda) {
		this.guarda = guarda;
		this.guardados = new LinkedHashMap<>(64, 0.75f, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Map<Long, List<Fonte.Coisa>>> e) {
				return this.size() > PorChunk.this.guarda;
			}
		};
	}

	static long chunk(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
	}

	/** As coisas da conta 'chave' cujo lugar cai no retângulo (a conta roda uma vez por chave e por mundo). */
	synchronized List<Fonte.Coisa> no(Rodovias r, long chave, int x0, int z0, int x1, int z1, Supplier<List<Fonte.Coisa>> conta) {
		if (this.doMundo != r) {
			this.guardados.clear();
			this.doMundo = r;
		}
		Map<Long, List<Fonte.Coisa>> porChunk = this.guardados.get(chave);
		if (porChunk == null) {
			porChunk = new HashMap<>();
			for (Fonte.Coisa c : conta.get()) {
				porChunk.computeIfAbsent(chunk((int) Math.floor(c.x()) >> 4, (int) Math.floor(c.z()) >> 4), k -> new ArrayList<>()).add(c);
			}
			this.guardados.put(chave, porChunk);
		}
		List<Fonte.Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				for (Fonte.Coisa c : porChunk.getOrDefault(chunk(cx, cz), List.of())) {
					if (c.x() >= x0 && c.x() < x1 + 1 && c.z() >= z0 && c.z() < z1 + 1) {
						l.add(c);
					}
				}
			}
		}
		return l;
	}
}
