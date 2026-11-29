package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * A RUA VELHA DO BLOQUEIO (a revisão da B1 da rota nova, 28/11/2026; o molde é a sonda SondaChunkB1 dos revisores): a planta de uma cidade
 * sai do guardado por bytes e volta refeita, com ruas NOVAS, enquanto os bloqueios dela seguem guardados com as ruas VELHAS (o Bloqueio.t).
 * O Frota.cidade e o NaCalcada.bairro achavam a rua na planta pela identidade (o Trecho é um registro com double[]): a rua velha não se
 * achava, a cidade errada ficava guardada pela semente, e as viaturas do bloqueio saíam com a pintura de outra cidade (e a moto da polícia
 * sumia). Desde a revisão, a rua se acha pela semente. A prova, no mapa do jogo (o sal 11): os chunks dos bloqueios, depois do 1º chunk da
 * chegada (na borda, longe das ruas dos bloqueios), num mundo em que nada saiu e num em que a planta, a sinalização e os volumes saíram, os
 * bloqueios ficaram e o Carros esqueceu os guardados dele, saem iguais carro a carro. Numa metrópole e numa vila.
 */
class RuaVelhaDoBloqueioTest {
	private static final long SAL = 11;

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void aMetropoleComBloqueioSaiIgualDepoisDeAPlantaSair() {
		conferir(true);
	}

	@Test
	void aVilaComBloqueioSaiIgualDepoisDeAPlantaSair() {
		conferir(false);
	}

	private static void conferir(boolean metropole) {
		Rodovias base = ArticuladosNoMapaDoJogoTest.mundoDoJogo(SAL);
		Povoado cidade = comBloqueio(base, metropole);
		assertNotNull(cidade, "nenhuma cidade com bloqueio nas primeiras células");
		List<int[]> chunks = new ArrayList<>();
		for (Bloqueios.Bloqueio b : base.bloqueios(cidade).lista()) {
			chunks.add(new int[] {Math.floorDiv(b.x(), 16) * 16, Math.floorDiv(b.z(), 16) * 16});
		}
		assertFalse(chunks.isEmpty());
		int bx = Math.floorDiv(cidade.x() + cidade.raio() + 40, 16) * 16;
		int bz = Math.floorDiv(cidade.z(), 16) * 16;
		// (a) o mundo de sempre: nada saiu do guardado
		DevilsDenCarros.esquecerOMundo();
		List<List<Carro>> semSaida = chegar(ArticuladosNoMapaDoJogoTest.mundoDoJogo(SAL), bx, bz, chunks);
		// (b) a sessão longa: os bloqueios guardados com a planta velha; a planta, a sinalização e os volumes refeitos; o Carros sem a rua
		DevilsDenCarros.esquecerOMundo();
		Rodovias b = ArticuladosNoMapaDoJogoTest.mundoDoJogo(SAL);
		b.bloqueios(cidade);
		Set<String> saem = Set.of(metropole ? "as plantas das metrópoles" : "as plantas das vilas", "as sinalizações das cidades", "os volumes");
		int esquecidos = 0;
		for (GuardadoPorBytes<Long, ?> g : b.guardadosPorBytes()) {
			if (saem.contains(g.nome())) {
				g.esquecer();
				esquecidos++;
			}
		}
		assertEquals(3, esquecidos, "os nomes dos guardados (o Rodovias.guardadosPorBytes)");
		DevilsDenCarros.esquecerOMundo();
		List<List<Carro>> comSaida = chegar(b, bx, bz, chunks);
		for (int i = 0; i < chunks.size(); i++) {
			assertEquals(semSaida.get(i), comSaida.get(i), (metropole ? "a metrópole " : "a vila ") + cidade.semente() + ", o chunk ("
					+ chunks.get(i)[0] + ", " + chunks.get(i)[1] + ") do bloqueio: os veículos depois de a planta sair do guardado");
		}
	}

	/** O 1º chunk da chegada (na borda) e depois os chunks dos bloqueios: os veículos de cada um. */
	private static List<List<Carro>> chegar(Rodovias r, int bx, int bz, List<int[]> chunks) {
		Estacionar.veiculosDoChunk(r, bx, bz, QuedasNaMetropole.perto(r, bx, bz, bx + 15, bz + 15));
		List<List<Carro>> l = new ArrayList<>();
		for (int[] c : chunks) {
			l.add(Estacionar.veiculosDoChunk(r, c[0], c[1], QuedasNaMetropole.perto(r, c[0], c[1], c[0] + 15, c[1] + 15)).carros());
		}
		return l;
	}

	private static Povoado comBloqueio(Rodovias r, boolean metropole) {
		Povoados p = r.povoados();
		for (int cx = 0; cx < (metropole ? 8 : 40); cx++) {
			for (int cz = 0; cz < (metropole ? 8 : 40); cz++) {
				Povoado c = metropole ? p.metropoleDaCelula(cx, cz) : p.noDaCelula(cx, cz);
				if (c != null && (metropole || c.tipo() == Povoados.Tipo.VILA) && !r.bloqueios(c).lista().isEmpty()) {
					return c;
				}
			}
		}
		return null;
	}
}
