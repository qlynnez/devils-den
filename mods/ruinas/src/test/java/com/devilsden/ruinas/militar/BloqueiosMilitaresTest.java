package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS BLOQUEIOS MILITARES (16/10/2026): "bem menos frequentes que as da polícia" (a meta do plano: ~1 para cada 8; a contagem da polícia
 * pela regra dela, 1 + raio / 150 por metrópole mais o do presídio, e 25% das vilas, com o aproveitamento medido no BloqueiosTest: 94% nas
 * metrópoles, 17,5% das vilas); só nas rodovias, de DE a ATE da borda da metrópole, nunca dentro de uma cidade nem perto de um posto; a fila
 * civil antes, na mão de quem chegava; as reservas da Frota cobrindo os veículos; um em cada acesso de base, na estrada dela; o mesmo
 * plano em qualquer ordem.
 */
class BloqueiosMilitaresTest {
	static final long[] SAIS = BasesTest.SAIS;

	/** A polícia esperada no mundo (a regra do Bloqueios com o aproveitamento medido): as metrópoles e as vilas da área. */
	static double policia(MundoDaBase w) {
		double n = 0;
		for (Povoado m : w.metropoles) {
			n += (1 + m.raio() / 150 + 0.425) * 0.94;
		}
		int vilas = 0;
		for (int cx = 0; cx < MundoDaBase.LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < MundoDaBase.LADO / Povoados.CELULA_VILA; cz++) {
				Povoado p = w.rodovias.povoados().noDaCelula(cx, cz);
				if (p != null && p.tipo() == Povoados.Tipo.VILA) {
					vilas++;
				}
			}
		}
		return n + vilas * Bloqueios.CHANCE_NA_VILA * 0.7;
	}

	@Test
	void bemMenosQueOsDaPolicia() {
		int entradas = 0;
		int dasBases = 0;
		int pedidos = 0;
		double policia = 0;
		Map<String, Integer> recusas = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			policia += policia(w);
			for (Povoado m : w.metropoles) {
				BloqueiosMilitares b = w.mundo.bloqueios(m);
				entradas += b.lista().size();
				pedidos += BloqueiosMilitares.pedidos(m, w.rodovias.povoados(), w.mundo.leitura());
				b.recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			}
			for (PlantaDaBase p : w.plantas()) {
				dasBases += p.bloqueio() != null ? 1 : 0;
			}
		}
		int militares = entradas + dasBases;
		double razao = militares / policia;
		System.out.printf(Locale.ROOT, "[medida] os bloqueios militares: %d nas entradas (de %d pedidos) e %d nos acessos das bases = %d; a polícia esperada"
				+ " %.0f; a razão 1 para %.1f; as recusas %s%n", entradas, pedidos, dasBases, militares, policia, 1 / razao, recusas);
		assertTrue(razao >= 1.0 / 12 && razao <= 1.0 / 5, "a razão fora de ~1/8: 1 para " + 1 / razao);
		assertTrue(entradas > dasBases / 2, "poucos nas entradas");
	}

	@Test
	void naRodoviaForaDasCidadesLongeDosPostos() {
		int conferidos = 0;
		int fila = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					conferir(w, m, b);
					conferidos++;
					fila += (int) b.veiculos().stream().filter(BloqueiosMilitares.Veiculo::civil).count();
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios das entradas conferidos, %d carros na fila%n", conferidos, fila);
		assertTrue(conferidos > 5);
	}

	static void conferir(MundoDaBase w, Povoado c, BloqueiosMilitares.Bloqueio b) {
		Trecho t = b.t();
		assertNotNull(t);
		assertFalse(t.rua() || t.ferrovia(), "fora da rodovia");
		assertTrue(t.a().equals(c) || t.b().equals(c), "a rodovia não chega na metrópole");
		double[] meio = BloqueiosMilitares.ponto(t, b.estacao(), 0);
		double d = c.distancia(meio[0], meio[1]) - c.raio();
		assertTrue(d >= BloqueiosMilitares.DE - 1 && d <= BloqueiosMilitares.ATE + 3, "a distância da borda: " + d);
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			Povoados.Posicao pos = Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5);
			assertTrue(Math.abs(pos.lado()) <= BloqueiosMilitares.BORDA + 3.5, "a peça longe da pista: " + pos.lado());
			for (Povoado o : w.rodovias.povoados().nosPerto(p.x(), p.z(), 1)) {
				assertTrue(o.distancia(p.x(), p.z()) > o.raio() + 40, "a peça dentro de uma cidade");
			}
			for (int[] q : w.mundo.leitura().postos(t)) {
				assertTrue(Industrias.distancia(q[0], q[1], q[2], q[3], p.x(), p.z()) >= 20, "a peça perto de um posto");
			}
			assertTrue(p.m() == Material.CONCERTINA || p.m() == Material.BARREIRA || p.m() == Material.SACOS_DE_AREIA || p.m() == Material.HOLOFOTE);
		}
		int sentido = t.b().equals(c) ? 1 : -1;
		boolean caminhao = false;
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			assertEquals(sentido, v.sentido());
			caminhao |= v.tipo().equals("CAMINHAO_MILITAR");
			for (double[] r : b.reservas()) {
				assertTrue(v.s() - 3 >= r[0] && v.s() + 3 <= r[1], "o veículo fora da reserva");
			}
			if (v.civil()) {
				assertTrue((v.s() - b.estacao()) * sentido < -10, "a fila depois do bloqueio");
				assertTrue(v.lado() * sentido > 0, "a fila na contramão");
			}
		}
		assertTrue(caminhao, "sem o caminhão atravessado");
		assertFalse(w.mundo.reservas(t).isEmpty(), "a Frota não recebe a reserva");
	}

	@Test
	void umEmCadaAcessoDeBaseNaEstradaDela() {
		int n = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (PlantaDaBase p : w.plantas()) {
				if (p.acesso() == null) {
					continue;
				}
				BloqueiosMilitares.Bloqueio b = p.bloqueio();
				assertNotNull(b, "a base com acesso sem o bloqueio");
				assertEquals("base", b.onde());
				for (BloqueiosMilitares.Peca q : b.pecas()) {
					double dist = p.distanciaAoAcesso(q.x() + 0.5, q.z() + 0.5);
					assertTrue(dist <= PlantaDaBase.MEIO_ACESSO + PlantaDaBase.TALUDE_DO_ACESSO, "a peça fora da estrada da base: " + dist);
					assertFalse(p.sitio().noNucleo(q.x(), q.z()), "a peça dentro do núcleo");
				}
				for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
					assertTrue(p.distanciaAoAcesso(v.x(), v.z()) <= PlantaDaBase.MEIO_ACESSO, "o veículo fora do asfalto do acesso");
					assertFalse(p.sitio().distanciaAoNucleo(v.x(), v.z()) < 5, "o veículo na portaria");
				}
				n++;
			}
		}
		System.out.println("[medida] " + n + " bloqueios nos acessos das bases conferidos");
		assertTrue(n > 5);
	}

	/**
	 * ⛑ 16/10/2026 (a ressalva do dono: "senti a falta da adição de algumas tendas improvisadas dos soldados"): O ACAMPAMENTO ao lado da
	 * via, atrás dos sacos de areia. Toda coluna da obra dele longe da pista (a 8 do eixo ou mais: os sacos vão até MEIA + 3), fora das
	 * cidades, longe dos postos e das outras rodovias; no acesso da base, fora do núcleo; o chão da conta a até 3 do nível dele (4 nas
	 * colunas fora da grade de 2 em 2 da busca); a obra sem
	 * nada voando, só com os materiais do acampamento (sem água, sem fogo), com ao menos uma barraca (a lona) e o ninho (os sacos).
	 */
	@Test
	void oAcampamentoFicaAtrasDosSacosForaDaPista() {
		int entradas = 0;
		int comAcampamento = 0;
		int dasBases = 0;
		int dasBasesCom = 0;
		int duas = 0;
		Map<String, Integer> recusas = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				BloqueiosMilitares bm = w.mundo.bloqueios(m);
				bm.recusas().forEach((k, v) -> {
					if (k.startsWith("acampamento")) {
						recusas.merge(k, v, Integer::sum);
					}
				});
				for (BloqueiosMilitares.Bloqueio b : bm.lista()) {
					entradas++;
					for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
						comAcampamento++;
						duas += a.obra().lu() == Acampamento.COM_DUAS || a.obra().lv() == Acampamento.COM_DUAS ? 1 : 0;
						conferirAcampamento(w, a, b.y(), (x, z) -> w.mundo.leitura().chao(x, z));
						int[] r = a.retangulo();
						for (int x = r[0]; x <= r[2]; x++) {
							for (int z = r[1]; z <= r[3]; z++) {
								Povoados.Posicao pos = Povoados.posicao(b.t(), x + 0.5, z + 0.5);
								assertTrue(pos == null || Math.abs(pos.lado()) >= BloqueiosMilitares.BEIRA_DO_ACAMPAMENTO - 0.5 - 1e-9,
										() -> "o acampamento em cima da pista: " + pos.lado());
								for (Povoado o : w.rodovias.povoados().nosPerto(x, z, 1)) {
									assertTrue(o.distancia(x, z) > o.raio() + 25, "o acampamento dentro de uma cidade");
								}
								for (int[] q : w.mundo.leitura().postos(b.t())) {
									assertTrue(Industrias.distancia(q[0], q[1], q[2], q[3], x + 0.5, z + 0.5) >= 3, "o acampamento num posto");
								}
							}
						}
					}
				}
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() == null) {
					continue;
				}
				dasBases++;
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : p.bloqueio().acampamentos()) {
					dasBasesCom++;
					conferirAcampamento(w, a, p.bloqueio().y(), (x, z) -> p.alvo(x, z, w.mundo.leitura().chao(x, z)));
					int[] r = a.retangulo();
					for (int x = r[0]; x <= r[2]; x++) {
						for (int z = r[1]; z <= r[3]; z++) {
							assertFalse(p.sitio().noNucleo(x, z), "o acampamento do acesso dentro do núcleo");
							assertTrue(p.distanciaAoAcesso(x + 0.5, z + 0.5) >= BloqueiosMilitares.BEIRA_DO_ACAMPAMENTO - 1, "o acampamento no acesso");
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o acampamento: %d de %d bloqueios das entradas (%d com duas barracas), %d de %d nos acessos das bases;"
				+ " as recusas %s%n", comAcampamento, entradas, duas, dasBasesCom, dasBases, recusas);
		assertTrue(comAcampamento > entradas / 2, "poucos acampamentos nas entradas");
		assertTrue(dasBasesCom > dasBases / 3, "poucos acampamentos nos acessos");
	}

	private static void conferirAcampamento(MundoDaBase w, com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a, int nivel,
			java.util.function.IntBinaryOperator chao) {
		assertEquals(nivel, a.y0(), "o nível do acampamento");
		assertEquals(0, PlantaDaBaseTest.soltas(a.obra()), "o acampamento com blocos voando");
		java.util.Set<Material> vistos = java.util.EnumSet.noneOf(Material.class);
		for (int u = 0; u < a.obra().lu(); u++) {
			for (int v = 0; v < a.obra().lv(); v++) {
				short[] c = a.obra().coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					vistos.add(com.devilsden.ruinas.industria.Obra.material(c[i + 1]));
				}
			}
		}
		java.util.Set<Material> doAcampamento = java.util.EnumSet.of(Material.LONA, Material.VARA, Material.CATRE, Material.MESA_DOBRAVEL,
				Material.GALOES, Material.CAIXA_MILITAR, Material.VARAL, Material.LIXO_DE_ACAMPAMENTO, Material.SACOS_DE_AREIA);
		assertTrue(doAcampamento.containsAll(vistos), "o acampamento com outro material: " + vistos);
		assertTrue(vistos.contains(Material.LONA) && vistos.contains(Material.SACOS_DE_AREIA), "sem a barraca ou sem o ninho: " + vistos);
		int[] r = a.retangulo();
		for (int x = r[0]; x <= r[2]; x += 3) {
			for (int z = r[1]; z <= r[3]; z += 3) {
				assertTrue(Math.abs(chao.applyAsInt(x, z) - nivel) <= BloqueiosMilitares.DESNIVEL_DO_ACAMPAMENTO + 1, "o chão do acampamento torto");
			}
		}
	}

	@Test
	void oMesmoPlanoEmQualquerOrdem() {
		MundoDaBase w = MundoDaBase.novo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			deTras.put(m.semente(), retrato(w.mundo.bloqueios(m)));
		}
		MundoDaBase u = MundoDaBase.de(SAIS[0]);
		Map<Long, String> daFrente = new TreeMap<>();
		for (Povoado m : u.metropoles) {
			daFrente.put(m.semente(), retrato(u.mundo.bloqueios(m)));
		}
		assertEquals(daFrente, deTras);
	}

	private static String retrato(BloqueiosMilitares b) {
		StringBuilder s = new StringBuilder();
		for (BloqueiosMilitares.Bloqueio x : b.lista()) {
			s.append(x.x()).append(',').append(x.z()).append(' ').append(x.pecas()).append(' ');
			for (BloqueiosMilitares.Veiculo v : x.veiculos()) {
				s.append(v.tipo()).append(v.s()).append(v.lado()).append(v.semente()).append(' ');
			}
			// o acampamento (a revisão, 16/10/2026): o lugar, o nível, a frente e as células
			for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : x.acampamentos()) {
				s.append(java.util.Arrays.toString(a.retangulo())).append(a.y0()).append(a.frente()).append(java.util.Arrays.deepHashCode(a.obra().colunas()))
						.append(' ');
			}
		}
		return s.toString();
	}

	/**
	 * ⛑ 16/10/2026 (a revisão do acampamento): nenhum acampamento dos bloqueios (das entradas e dos acessos das bases) encosta num prédio
	 * do mundo (as ruínas soltas, as vilas, os postos e os prédios da beira das rodovias: o Rodovias.plantasPerto), com 1 de folga: o
	 * acampamento aplaina o chão e limpa o que está em cima (a ruína ficava cortada ao meio, com a barraca dentro).
	 */
	@Test
	void oAcampamentoNaoEncostaEmPredio() {
		int acampamentos = 0;
		int encostados = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				todos.addAll(w.mundo.bloqueios(m).lista());
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
			}
			for (BloqueiosMilitares.Bloqueio b : todos) {
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
					acampamentos++;
					int[] r = a.retangulo();
					for (com.devilsden.ruinas.cidade.Planta pl : w.rodovias.plantasPerto(r[0], r[1], r[2], r[3])) {
						for (com.devilsden.ruinas.cidade.Predio pr : pl.predios()) {
							if (pr.encosta(r[0], r[1], r[2], r[3], 1)) {
								encostados++;
								System.out.printf(Locale.ROOT, "[achado] o acampamento %s do bloqueio (%s) %d,%d encosta no prédio %s %d,%d-%d,%d%n",
										java.util.Arrays.toString(r), b.onde(), b.x(), b.z(), pr.tipo(), pr.x0(), pr.z0(), pr.x1(), pr.z1());
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos, %d encostando num prédio%n", acampamentos, encostados);
		assertTrue(acampamentos > 20);
		assertEquals(0, encostados, "acampamento encostando num prédio");
	}

	/**
	 * ⛑ 16/10/2026 (a revisão do acampamento): TODO CHUNK que tem uma coluna do acampamento acha o bloqueio dele (o
	 * BasesDoMundo.bloqueiosPerto que o ObrasDaBase.pecas pergunta), o das entradas e o dos acessos das bases. O acampamento do acesso vai
	 * a até ~26 do eixo da estrada da base, e o alcance da planta só a 11: o chunk de fora do alcance não achava a planta, e a parte de
	 * lá do acampamento não nascia (a barraca cortada na divisa do chunk).
	 */
	@Test
	void todoChunkDoAcampamentoAchaOBloqueio() {
		int acampamentos = 0;
		int chunks = 0;
		int perdidos = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				todos.addAll(w.mundo.bloqueios(m).lista());
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
			}
			for (BloqueiosMilitares.Bloqueio b : todos) {
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
					acampamentos++;
					int[] r = a.retangulo();
					for (int cx = Math.floorDiv(r[0], 16); cx <= Math.floorDiv(r[2], 16); cx++) {
						for (int cz = Math.floorDiv(r[1], 16); cz <= Math.floorDiv(r[3], 16); cz++) {
							chunks++;
							boolean achou = false;
							for (BloqueiosMilitares.Bloqueio q : w.mundo.bloqueiosPerto(cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15, 0)) {
								for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a2 : q.acampamentos()) {
									achou |= java.util.Arrays.equals(a2.retangulo(), r) && a2.y0() == a.y0();
								}
							}
							if (!achou) {
								perdidos++;
								System.out.printf(Locale.ROOT, "[achado] o chunk %d,%d não acha o bloqueio (%s) %d,%d do acampamento %s%n", cx, cz, b.onde(), b.x(),
										b.z(), java.util.Arrays.toString(r));
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos em %d chunks: %d chunks sem o bloqueio%n", acampamentos, chunks, perdidos);
		assertTrue(acampamentos > 20);
		assertEquals(0, perdidos, "chunk do acampamento sem o bloqueio");
	}
}
