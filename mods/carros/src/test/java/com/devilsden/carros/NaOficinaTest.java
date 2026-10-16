package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * OS CARROS DA OFICINA MECÂNICA (a ressalva 5 do dono, 16/10/2026; NaOficina): em 400 oficinas sorteadas (os tamanhos da vila e da
 * metrópole, as quatro frentes), o carro em cima do fosso (ao comprido dele), o carro entre as colunas do elevador (sem encostar nelas) e o
 * do pátio da frente, todos dentro do lote e cabendo no desenho, desmontados; as peças: as RODAS sempre DEITADAS (a ressalva 4 do dono), o
 * capô, as pilhas de pneus. No chunk (o noChunk, com o chão do desenho), as peças postas ficam no chão, sem encostar nos carros. E o carro
 * do meio-fio da oficina (NaFrente) sai desmontado; os carros da oficina saem da lista das peças da ficha (foraDasOficinas).
 */
class NaOficinaTest {
	static Predio oficina(SplittableRandom r, Predio.Frente frente) {
		int w = 10 + r.nextInt(13);
		int d = 9 + r.nextInt(12);
		boolean troca = frente == Predio.Frente.LESTE || frente == Predio.Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(Predio.Tipo.OFICINA, 3200, 4800, 3200 + lx - 1, 4800 + lz - 1, 1, 70, Predio.Estilo.CONCRETO, frente, 0.3 + 0.6 * r.nextDouble(),
				r.nextLong());
	}

	private static long chave(int x, int y, int z) {
		return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | (y & 0xFFFL);
	}

	@Test
	void osCarrosEAsPecasDaOficina() {
		SplittableRandom r = new SplittableRandom(51730);
		int oficinas = 0;
		int comFosso = 0;
		int carroNoFosso = 0;
		int comElevador = 0;
		int carroNoElevador = 0;
		int noPatio = 0;
		int semRodas = 0;
		int carros = 0;
		int rodas = 0;
		int pilhas = 0;
		int capos = 0;
		int postas = 0;
		int candidatas = 0;
		for (int i = 0; i < 400; i++) {
			Predio p = oficina(r, Predio.Frente.values()[i % 4]);
			Volume v = Arquiteto.projetar(p, List.of());
			oficinas++;
			List<Carro> lista = NaOficina.sortear(p, v);
			assertEquals(lista, NaOficina.sortear(p, v), "a mesma oficina, os mesmos carros");
			boolean fosso = v.contar(Peca.FOSSO) > 0;
			boolean elevador = v.contar(Peca.ELEVADOR) > 0;
			comFosso += fosso ? 1 : 0;
			comElevador += elevador ? 1 : 0;
			Set<Long> ocupadas = new HashSet<>();
			for (Carro c : lista) {
				carros++;
				semRodas += c.rodas() == 2 ? 1 : 0;
				assertTrue(Vagas.cabe(c, p, v, List.of()), "o carro não cabe no desenho: " + c);
				assertTrue(p.contem((int) Math.floor(c.x()), (int) Math.floor(c.z())), "o carro fora do lote");
				int lx = (int) Math.floor(c.x()) - p.x0();
				int lz = (int) Math.floor(c.z()) - p.z0();
				Peca embaixo = v.em(lx, 0, lz);
				carroNoFosso += embaixo == Peca.FOSSO || embaixo == Peca.FOSSO_DEGRAU ? 1 : 0;
				boolean entreColunas = false;
				for (int dx = -3; dx <= 3; dx++) {
					for (int dz = -3; dz <= 3; dz++) {
						entreColunas |= v.em(lx + dx, 1, lz + dz) == Peca.ELEVADOR;
					}
				}
				boolean coberto = v.em(lx, 6, lz).solida();
				carroNoElevador += entreColunas && coberto && !(embaixo == Peca.FOSSO) ? 1 : 0;
				noPatio += !coberto ? 1 : 0;
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					assertTrue(ocupadas.add(chave(cel.x(), cel.y(), cel.z())), "dois carros da oficina na mesma célula");
				}
			}
			// as peças: a roda sempre deitada
			List<JuntoDosCarros.Solta> pecas = NaOficina.pecas(p, v, lista);
			candidatas += pecas.size();
			for (JuntoDosCarros.Solta s : pecas) {
				for (Carro l : s.lugares()) {
					if (l.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO) {
						assertEquals(90, Math.abs(l.rolagem()), 1e-6, "a roda da oficina de pé");
					}
				}
				Carro primeiro = s.primeiro();
				rodas += primeiro.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO ? 1 : 0;
				pilhas += primeiro.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS ? 1 : 0;
				capos += primeiro.tipo() == TipoDeCarro.PECA_CAPO ? 1 : 0;
			}
			// o chunk: o chão do desenho (o topo do piso do lote; o fosso e as paredes recusam), as células do desenho e dos carros ocupadas
			JuntoDosCarros.Chao chao = new JuntoDosCarros.Chao() {
				@Override
				public double topo(int bx, int bz, double perto) {
					int x = bx - p.x0();
					int z = bz - p.z0();
					if (x < 0 || z < 0 || x >= v.largura || z >= v.profundidade || !v.em(x, 0, z).solida() || v.em(x, 0, z) == Peca.FOSSO
							|| v.em(x, 0, z) == Peca.FOSSO_DEGRAU || v.em(x, 1, z).solida()) {
						return Double.NaN;
					}
					return p.piso() + 1;
				}

				@Override
				public boolean livre(int x, int y, int z) {
					int lx = x - p.x0();
					int lz = z - p.z0();
					return !ocupadas.contains(chave(x, y, z)) && !v.em(lx, y - p.piso(), lz).solida();
				}
			};
			for (int cx = p.x0() >> 4; cx <= p.x1() >> 4; cx++) {
				for (int cz = p.z0() >> 4; cz <= p.z1() >> 4; cz++) {
					for (Carro posta : JuntoDosCarros.noChunk(pecas, lista, cx << 4, cz << 4, chao)) {
						postas++;
						if (posta.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO) {
							assertEquals(90, Math.abs(posta.rolagem()), 1e-6, "a roda posta de pé");
						}
						assertEquals(p.piso() + 1, posta.chao(), 1e-9, "a peça fora do chão da oficina");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d oficinas: %d carros (%d sem rodas); no fosso %d de %d com fosso, no elevador %d de %d com elevador, no "
				+ "pátio %d; peças candidatas %d (rodas deitadas %d, pilhas de pneus %d, capôs %d), postas no chunk %d%n", oficinas, carros, semRodas,
				carroNoFosso, comFosso, carroNoElevador, comElevador, noPatio, candidatas, rodas, pilhas, capos, postas);
		assertTrue(carroNoFosso >= 0.5 * comFosso, "poucos carros no fosso: " + carroNoFosso + " de " + comFosso);
		assertTrue(carroNoElevador >= 0.5 * comElevador, "poucos carros no elevador: " + carroNoElevador + " de " + comElevador);
		assertTrue(noPatio > 20, "nenhum carro no pátio");
		assertTrue(rodas > 0 && pilhas > 0 && capos > 0, "faltou peça");
		assertTrue(postas >= candidatas / 3, "poucas peças postas: " + postas + " de " + candidatas);
	}

	/**
	 * No mundo 11 (o dos hashes de antes): o carro do meio-fio das oficinas sai desmontado (sem as rodas ou nos aros, o hatch, o sedã, a picape
	 * ou a van); os carros de dentro da oficina saem da lista das peças da ficha (foraDasOficinas) e os da rua ficam; e A FROTA DAS RUAS com
	 * o comércio: só mudam as ruas perto de um lote trocado (o banco e a oficina mudam o mobiliário de perto: o desabamento do edifício que
	 * virou banco some, e os carros que desviavam dele voltam).
	 */
	@Test
	void noMundoOMeioFioAsPecasDaFichaEAFrotaDasRuas() {
		com.devilsden.ruinas.estrada.Rodovias com = ComposicoesTest.mundo(11);
		com.devilsden.ruinas.estrada.Rodovias sem = ComposicoesTest.mundo(11).semComercio();
		com.devilsden.ruinas.povoado.Povoados.Povoado cidade = null;
		for (int cx = 0; cx < 16 && cidade == null; cx++) {
			for (int cz = 0; cz < 16 && cidade == null; cz++) {
				com.devilsden.ruinas.povoado.Povoados.Povoado m = com.povoados().metropoleDaCelula(cx, cz);
				if (m != null && com.plantaDaMetropole(m).queda() == null) {
					cidade = m;
				}
			}
		}
		assertTrue(cidade != null);
		Frota.esquecer();
		NaFrente.esquecer();
		NaOficina.esquecer();
		NaCalcada.esquecer();
		NoBloqueio.esquecer();
		com.devilsden.ruinas.cidade.PlantaDaMetropole pl = com.plantaDaMetropole(cidade);
		com.devilsden.ruinas.cidade.PlantaDaMetropole antes = sem.plantaDaMetropole(cidade);
		int naFrente = 0;
		int oficinas = 0;
		List<Predio> trocados = new ArrayList<>();
		for (int k = 0; k < pl.predios().size(); k++) {
			Predio p = pl.predios().get(k);
			if (!p.equals(antes.predios().get(k))) {
				trocados.add(p);
			}
			if (p.tipo() != Predio.Tipo.OFICINA) {
				continue;
			}
			oficinas++;
			for (Carro c : NaFrente.doPredio(com, p)) {
				naFrente++;
				assertTrue(c.rodas() >= 1, "o carro da frente da oficina com as rodas");
				assertTrue(List.of(TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN).contains(c.tipo()), "o carro da oficina: " + c.tipo());
			}
			Volume v = com.volume(p, pl.explosoes());
			List<Carro> dentro = NaOficina.doPredio(p, () -> v);
			int x0 = p.x0() & ~15;
			int z0 = p.z0() & ~15;
			List<Carro> rua = Frota.perto(com, x0, z0, x0 + 15, z0 + 15);
			List<Carro> juntos = new ArrayList<>(rua);
			juntos.addAll(dentro);
			List<Carro> fora = NaOficina.foraDasOficinas(com, x0, z0, juntos);
			assertTrue(fora.containsAll(rua), "um carro da rua saiu da lista das peças da ficha");
			for (Carro c : dentro) {
				assertTrue(!fora.contains(c), "o carro da oficina ficou na lista das peças da ficha");
			}
		}
		// a Frota das ruas, com e sem o comércio
		int mudaram = 0;
		for (int k = 0; k < pl.ruas().size(); k++) {
			com.devilsden.ruinas.povoado.Povoados.Trecho rua = pl.ruas().get(k);
			Frota.esquecer();
			NaCalcada.esquecer();
			NoBloqueio.esquecer();
			List<Carro> agora = Frota.daEstrada(com, rua);
			// a Frota guarda pela semente do trecho: esquecer antes do outro mundo
			Frota.esquecer();
			NaCalcada.esquecer();
			NoBloqueio.esquecer();
			// o trecho do outro mundo (a planta de lá tem os dela: o bairro acha a rua pela lista da planta)
			List<Carro> deAntes = Frota.daEstrada(sem, antes.ruas().get(k));
			if (agora.equals(deAntes)) {
				continue;
			}
			mudaram++;
			int ax = Math.min(rua.a().x(), rua.b().x());
			int az = Math.min(rua.a().z(), rua.b().z());
			int bx = Math.max(rua.a().x(), rua.b().x());
			int bz = Math.max(rua.a().z(), rua.b().z());
			boolean perto = trocados.stream().anyMatch(p -> p.encosta(ax, az, bx, bz, 40));
			assertTrue(perto, "a rua " + k + " mudou sem um lote trocado perto");
		}
		System.out.printf(Locale.ROOT, "[medida] a metrópole %s: %d oficinas, %d com o carro no meio-fio; %d lotes trocados; a Frota de %d de %d ruas mudou, "
				+ "todas perto de um lote trocado%n", cidade, oficinas, naFrente, trocados.size(), mudaram, pl.ruas().size());
		assertTrue(oficinas > 0, "a metrópole sem oficina: o teste não prova nada");
	}
}
