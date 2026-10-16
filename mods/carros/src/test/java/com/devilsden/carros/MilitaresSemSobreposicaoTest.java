package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A REVISÃO DAS BASES MILITARES (16/10/2026): nos mundos do ComposicoesTest, nenhum veículo (da base ou do bloqueio) com a lataria dentro de
 * um bloco sólido da obra ou de uma peça do bloqueio (o Estacionar não apaga sacos de areia nem concertina: o carro ficava atravessado
 * neles); nenhum bloqueio militar encostando em outro; nenhum bloqueio militar perto de um aeroporto (o alcance e o acesso dele, que entra
 * na metrópole ao lado das rodovias).
 */
class MilitaresSemSobreposicaoTest {
	private static final long[] SAIS = {11, 22};

	private static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	@Test
	void nenhumVeiculoDentroDeUmBloco() {
		int bases = 0;
		int bloqueios = 0;
		int carros = 0;
		int naObra = 0;
		int naPeca = 0;
		int acampamentos = 0;
		for (long sal : SAIS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : metropoles(r)) {
				todos.addAll(mundo.bloqueios(m).lista());
				PlantaDaBase p = mundo.planta(m);
				if (p == null) {
					continue;
				}
				bases++;
				if (p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
				Colocada o = p.obra();
				int[] ret = o.retangulo();
				for (Carro c : NaBase.montarDaBase(p)) {
					carros++;
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						if (cel.x() < ret[0] || cel.x() > ret[2] || cel.z() < ret[1] || cel.z() > ret[3]) {
							continue;
						}
						int[] uv = o.local(cel.x(), cel.z());
						Material mat = o.obra().em(uv[0], cel.y() - o.y0(), uv[1]);
						if (mat != Material.NADA && mat.solido()) {
							naObra++;
							System.out.printf(Locale.ROOT, "[achado] %s em %s (%d %d %d) da base %s%n", c.tipo(), mat, cel.x(), cel.y(), cel.z(), p.sitio());
							break;
						}
					}
				}
			}
			for (BloqueiosMilitares.Bloqueio b : todos) {
				bloqueios++;
				Map<Long, Material> pecas = new HashMap<>();
				for (BloqueiosMilitares.Peca q : b.pecas()) {
					pecas.put(chave(q.x(), q.z()), q.m());
				}
				acampamentos += b.acampamentos().size();
				for (Carro c : NaBase.sortear(b, r.greide(), r.desgaste())) {
					carros++;
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						Material mat = pecas.get(chave(cel.x(), cel.z()));
						if (mat != null && mat != Material.BARREIRA) {
							naPeca++;
							System.out.printf(Locale.ROOT, "[achado] %s em %s (%d %d) do bloqueio %s %d,%d%n", c.tipo(), mat, cel.x(), cel.z(), b.onde(), b.x(), b.z());
							break;
						}
						// o acampamento ao lado da via (17/10/2026): nenhuma célula do veículo na coluna de uma barraca, do ninho ou do varal
						boolean noAcampamento = false;
						for (Colocada a : b.acampamentos()) {
							int[] ret = a.retangulo();
							if (cel.x() >= ret[0] && cel.x() <= ret[2] && cel.z() >= ret[1] && cel.z() <= ret[3]) {
								int[] uv = a.local(cel.x(), cel.z());
								noAcampamento |= a.obra().coluna(uv[0], uv[1]) != null;
							}
						}
						if (noAcampamento) {
							naPeca++;
							System.out.printf(Locale.ROOT, "[achado] %s no acampamento (%d %d) do bloqueio %s %d,%d%n", c.tipo(), cel.x(), cel.z(), b.onde(), b.x(),
									b.z());
							break;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bases, %d bloqueios (%d acampamentos), %d veículos: %d dentro da obra, %d dentro de uma peça ou do"
				+ " acampamento%n", bases, bloqueios, acampamentos, carros, naObra, naPeca);
		assertTrue(bases > 3 && bloqueios > 5 && acampamentos > 5);
		assertEquals(0, naObra, "veículo dentro da obra");
		assertEquals(0, naPeca, "veículo dentro de uma peça do bloqueio ou do acampamento");
	}

	@Test
	void osBloqueiosNaoEncostamUmNoOutroNemNosAeroportos() {
		int bloqueios = 0;
		int encostados = 0;
		int noAeroporto = 0;
		for (long sal : SAIS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : metropoles(r)) {
				todos.addAll(mundo.bloqueios(m).lista());
				PlantaDaBase p = mundo.planta(m);
				if (p != null && p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
			}
			for (int i = 0; i < todos.size(); i++) {
				bloqueios++;
				int[] a = todos.get(i).caixa();
				for (int j = i + 1; j < todos.size(); j++) {
					int[] b = todos.get(j).caixa();
					if (a[0] <= b[2] && a[2] >= b[0] && a[1] <= b[3] && a[3] >= b[1]) {
						encostados++;
						System.out.printf(Locale.ROOT, "[achado] dois bloqueios encostados: %s %d,%d e %s %d,%d%n", todos.get(i).onde(), todos.get(i).x(),
								todos.get(i).z(), todos.get(j).onde(), todos.get(j).x(), todos.get(j).z());
					}
				}
				for (Aeroportos.Sitio s : r.aeroportos().aeroportos().sitiosPerto(a[0], a[1], a[2], a[3], 64, true)) {
					// as peças (o que fica no chão) fora do alcance do aeroporto (o núcleo e a mistura)
					boolean perto = false;
					for (BloqueiosMilitares.Peca q : todos.get(i).pecas()) {
						int[] al = s.alcance();
						perto |= Industrias.distancia(al[0], al[1], al[2], al[3], q.x() + 0.5, q.z() + 0.5) < 4;
					}
					Trecho t = s.acesso();
					for (int k = 0; k + 1 < t.xs().length && !perto; k++) {
						for (BloqueiosMilitares.Peca q : todos.get(i).pecas()) {
							if (Roteador.distanciaAoSegmento(q.x() + 0.5, q.z() + 0.5, t.xs()[k], t.zs()[k], t.xs()[k + 1], t.zs()[k + 1]) < 12) {
								perto = true;
								break;
							}
						}
					}
					if (perto) {
						noAeroporto++;
						System.out.printf(Locale.ROOT, "[achado] bloqueio %s %d,%d perto do aeroporto %s%n", todos.get(i).onde(), todos.get(i).x(), todos.get(i).z(), s);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios: %d pares encostados, %d perto de aeroporto%n", bloqueios, encostados, noAeroporto);
		assertTrue(bloqueios > 5);
		assertEquals(0, encostados, "bloqueios encostados");
		assertEquals(0, noAeroporto, "bloqueio perto de aeroporto");
	}

	/**
	 * O avião de transporte da base aérea (o NaBaseTest não teve nenhuma no mundo dele): procurado mais longe, nas metrópoles grandes; as
	 * seções dele não entram num bloco sólido da obra nem na pegada de outro veículo da base.
	 */
	@Test
	void oTransporteDaBaseAereaCabeNoPatio() {
		int aereas = 0;
		int secoes = 0;
		int ruins = 0;
		Rodovias r = ComposicoesTest.mundo(11);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		for (int cx = 0; cx < 64 && aereas < 4; cx++) {
			for (int cz = 0; cz < 64 && aereas < 4; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				PlantaDaBase p = mundo.planta(m);
				if (p == null || p.sitio().porte() != com.devilsden.ruinas.militar.Bases.Porte.BASE_AEREA) {
					continue;
				}
				aereas++;
				java.util.Set<Long> ocupadas = new java.util.HashSet<>();
				for (Carro c : NaBase.montarDaBase(p)) {
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						ocupadas.add(chave(cel.x(), cel.z()));
					}
				}
				Colocada o = p.obra();
				int[] ret = o.retangulo();
				for (Militares.Transporte t : NaBase.transportes(p)) {
					for (Carro c : t.secoes()) {
						secoes++;
						for (Pegada.Celula cel : Pegada.celulas(c)) {
							boolean ruim = ocupadas.contains(chave(cel.x(), cel.z()));
							if (!ruim && cel.x() >= ret[0] && cel.x() <= ret[2] && cel.z() >= ret[1] && cel.z() <= ret[3]) {
								int[] uv = o.local(cel.x(), cel.z());
								ruim = o.obra().em(uv[0], cel.y() - o.y0(), uv[1]).solido();
							}
							if (ruim || !p.sitio().noNucleo(cel.x(), cel.z())) {
								ruins++;
								System.out.printf(Locale.ROOT, "[achado] a seção do transporte em (%d %d %d) da base %s%n", cel.x(), cel.y(), cel.z(), p.sitio());
								break;
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bases aéreas, %d seções do transporte, %d em cima de algo%n", aereas, secoes, ruins);
		assertTrue(aereas > 0 && secoes > 0);
		assertEquals(0, ruins, "a seção do transporte em cima de algo");
	}
}
