package com.devilsden.dev.variedade.fontes;

import java.util.LinkedHashMap;
import java.util.Map;

import com.devilsden.carros.Estacionar;
import com.devilsden.carros.QuedasNaMetropole;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * Os VEÍCULOS DE UM CHUNK como o mundo os põe (Estacionar.veiculosDoChunk, com o filtro da queda na metrópole), guardados para as duas fontes
 * que os leem na mesma caminhada (os veículos raros e a integração: o medidor chama uma fonte por vez, chunk a chunk). Um LRU pequeno, pelo
 * mundo e pelo chunk (a 2A, 17/10/2026): conta pura, só poupa a segunda conta.
 */
final class VeiculosDoChunk {
	private static final int GUARDA = 16_384;
	private static Rodovias doMundo;
	private static final Map<Long, Estacionar.DeAntes> GUARDADOS = new LinkedHashMap<>(1 << 15, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, Estacionar.DeAntes> e) {
			return this.size() > GUARDA;
		}
	};

	private VeiculosDoChunk() {
	}

	static synchronized Estacionar.DeAntes de(Rodovias r, int cx, int cz) {
		if (doMundo != r) {
			GUARDADOS.clear();
			doMundo = r;
		}
		long k = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		Estacionar.DeAntes d = GUARDADOS.get(k);
		if (d == null) {
			int bx = cx << 4;
			int bz = cz << 4;
			d = Estacionar.veiculosDoChunk(r, bx, bz, QuedasNaMetropole.perto(r, bx, bz, bx + 15, bz + 15));
			GUARDADOS.put(k, d);
		}
		return d;
	}
}
