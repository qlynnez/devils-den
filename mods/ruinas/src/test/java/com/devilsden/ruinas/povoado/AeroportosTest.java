package com.devilsden.ruinas.povoado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Onde ficam os aeroportos (M4A1d) confere com o pedido do dono de 06/10/2026 ("só nas maiores megalópoles, uma taxa
 * baixa, cerca de 20%") e com o contrato do plano: a mesma semente dá os mesmos sítios, a ordem dos pedidos não importa, as
 * folgas do estudo nunca são violadas (vulcão, metrópole, vila, Voronoi, rodovia, trilho), o acesso não cruza rodovia nem
 * trilho e sai da cidade longe das outras rodovias, dois aeroportos nunca se encostam, os canais não se repetem. Os mundos
 * de teste são os do FerroviasTest (com os vulcões e a malha ferroviária). Os números medidos ficam em
 * docs/arquitetura/12-os-aeroportos.md.
 */
class AeroportosTest {
	/** Os mundos medidos (os sais dos vulcões) e o lado da área de cada um, a partir de (0, 0). */
	private static final long[] SAIS = {11, 22, 33};
	private static final int LADO = 98304;
	private static final List<Mundo> MUNDOS = new ArrayList<>();

	private record Mundo(long sal, Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, List<Povoado> metropoles, List<Sitio> sitios) {
	}

	static Aeroportos aeroportos(long sal) {
		Ferrovias f = FerroviasTest.ferrovias(sal);
		return new Aeroportos(f.povoados(), f, FerroviasTest.vulcoes(sal));
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long inicio = System.nanoTime();
			Ferrovias f = FerroviasTest.ferrovias(sal);
			Aeroportos a = new Aeroportos(f.povoados(), f, FerroviasTest.vulcoes(sal));
			List<Povoado> metropoles = new ArrayList<>();
			List<Sitio> sitios = new ArrayList<>();
			for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = f.povoados().metropoleDaCelula(cx, cz);
					if (m != null) {
						metropoles.add(m);
						Sitio s = a.sitio(m);
						if (s != null) {
							sitios.add(s);
						}
					}
				}
			}
			MUNDOS.add(new Mundo(sal, f.povoados(), f, a, metropoles, sitios));
			System.out.printf(Locale.ROOT, "[medida] mundo %d: %d metrópoles, %d aeroportos, %.1f s%n", sal, metropoles.size(), sitios.size(),
					(System.nanoTime() - inicio) / 1e9);
		}
	}

	@Test
	void soAsMaioresTemAeroportoPertoDe20PorCento() {
		// só a regra (o raio), em mais mundos: ela não depende da ferrovia
		int metropoles = 0;
		int comAeroporto = 0;
		int internacionais = 0;
		for (long sal = 1; sal <= 8; sal++) {
			Povoados p = FerroviasTest.povoados(sal);
			for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m == null) {
						continue;
					}
					metropoles++;
					if (Aeroportos.tem(m)) {
						comAeroporto++;
						internacionais += Aeroportos.classe(m) == Classe.INTERNACIONAL ? 1 : 0;
						assertTrue(m.raio() >= Aeroportos.RAIO_MINIMO);
					}
				}
			}
		}
		double fracao = (double) comAeroporto / metropoles;
		System.out.printf(Locale.ROOT, "[medida] %d metrópoles, %d com aeroporto (%.1f%%; a conta: 20,4%%), %d internacionais (%.0f%% deles)%n", metropoles,
				comAeroporto, 100 * fracao, internacionais, 100.0 * internacionais / comAeroporto);
		assertTrue(metropoles > 800, "metrópoles: " + metropoles);
		assertTrue(fracao > 0.17 && fracao < 0.24, "fração com aeroporto: " + fracao);
		assertTrue(internacionais > 0.35 * comAeroporto && internacionais < 0.65 * comAeroporto, "internacionais: " + internacionais);
	}

	@Test
	void quaseTodaGrandeAchaLugar() {
		int candidatas = 0;
		int achadas = 0;
		int recusados = 0;
		int[] folgas = new int[Aeroportos.FOLGAS.length];
		int regionaisPorFalta = 0;
		List<Double> acessos = new ArrayList<>();
		for (Mundo w : MUNDOS) {
			for (Povoado m : w.metropoles()) {
				if (!Aeroportos.tem(m)) {
					continue;
				}
				candidatas++;
				Sitio s = w.aeroportos().sitio(m);
				if (s == null) {
					continue;
				}
				achadas++;
				recusados += s.recusados();
				for (int i = 0; i < Aeroportos.FOLGAS.length; i++) {
					folgas[i] += Aeroportos.FOLGAS[i] == s.folga() ? 1 : 0;
				}
				regionaisPorFalta += s.classe() != Aeroportos.classe(m) ? 1 : 0;
				Trecho a = s.acesso();
				double fora = 0;
				for (int i = 0; i + 1 < a.xs().length; i++) {
					if (m.distancia(a.xs()[i], a.zs()[i]) > m.raio()) {
						fora += a.s()[i + 1] - a.s()[i];
					}
				}
				acessos.add(fora);
			}
		}
		Collections.sort(acessos);
		System.out.printf(Locale.ROOT,
				"[medida] %d candidatas, %d com aeroporto (%.0f%%), %.1f candidatos recusados por aeroporto, folgas %s, %d internacionais que viraram regionais;"
						+ " o acesso fora da cidade: p10 %.0f, mediana %.0f, p90 %.0f, o maior %.0f; %s%n",
				candidatas, achadas, 100.0 * achadas / candidatas, (double) recusados / Math.max(1, achadas), java.util.Arrays.toString(folgas),
				regionaisPorFalta, acessos.get(acessos.size() / 10), acessos.get(acessos.size() / 2), acessos.get(acessos.size() * 9 / 10),
				acessos.get(acessos.size() - 1), Aeroportos.motivos());
		assertTrue(achadas >= 0.9 * candidatas, "achadas: " + achadas + " de " + candidatas);
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		for (Mundo w : MUNDOS) {
			for (Sitio s : w.sitios()) {
				Povoado m = s.metropole();
				int[] cerca = s.cerca();
				int r = Aeroportos.ALCANCE + 200;
				// os vulcões
				for (double[] v : FerroviasTest.vulcoes(w.sal()).centros(m.x() - r - 700, m.z() - r - 700, m.x() + r + 700, m.z() + r + 700)) {
					assertTrue(Aeroportos.distancia(cerca, v[0], v[1]) >= Aeroportos.LONGE_DO_VULCAO, "vulcão perto de " + s);
				}
				// as outras metrópoles e as vilas
				for (Povoado o : w.povoados().nosPerto(m.x(), m.z(), 3)) {
					if (o.equals(m)) {
						continue;
					}
					assertTrue(Aeroportos.distancia(cerca, o.x(), o.z()) >= o.raio() + Aeroportos.LONGE_DO_POVOADO, "povoado perto de " + s);
				}
				// o Voronoi: nenhum ponto do alcance do chão (a cerca + a mistura) mais perto de outra metrópole
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						Povoado o = w.povoados().metropoleDaCelula(Math.floorDiv(m.x(), Povoados.CELULA_METROPOLE) + dx,
								Math.floorDiv(m.z(), Povoados.CELULA_METROPOLE) + dz);
						if (o == null || o.equals(m)) {
							continue;
						}
						for (int[] c : new int[][] {{cerca[0] - 48, cerca[1] - 48}, {cerca[2] + 49, cerca[3] + 49}, {cerca[0] - 48, cerca[3] + 49},
								{cerca[2] + 49, cerca[1] - 48}}) {
							assertTrue(m.distancia(c[0], c[1]) + Aeroportos.VORONOI <= o.distancia(c[0], c[1]) + 1e-9, "Voronoi de " + s);
						}
					}
				}
				// as rodovias da rede: nenhum ponto a menos de 112 da cerca (Euclidiano: a regra é uma caixa, mais severa)
				for (Trecho t : w.povoados().trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0)) {
					for (int i = 0; i < t.xs().length; i++) {
						assertTrue(Aeroportos.distancia(cerca, t.xs()[i], t.zs()[i]) >= Aeroportos.LONGE_DA_RODOVIA, "rodovia perto de " + s);
					}
				}
				// os trilhos
				for (Trilho t : w.ferrovias().trilhosPerto(cerca[0] - 200, cerca[1] - 200, cerca[2] + 200, cerca[3] + 200, 0)) {
					for (int i = 0; i < t.trecho().xs().length; i++) {
						assertTrue(Aeroportos.distancia(cerca, t.trecho().xs()[i], t.trecho().zs()[i]) >= Aeroportos.LONGE_DO_TRILHO
								+ Math.max(t.meiaEsquerda(), t.meiaDireita()), "trilho perto de " + s);
					}
				}
				// as reservas do terminal de carga e das estações (M4A1b): longe da cerca e da mistura do chão
				for (Terminais.Reserva q : w.ferrovias().reservasPerto(cerca[0] - 600, cerca[1] - 600, cerca[2] + 600, cerca[3] + 600, 0)) {
					assertFalse(q.encosta(cerca[0], cerca[1], cerca[2], cerca[3], Aeroportos.LONGE_DA_RESERVA), "reserva do terminal perto de " + s);
					RESERVAS_PERTO[0]++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[aeroportos] reservas do M4A1b a até 600 da cerca: %d (nenhuma a menos de %.0f)%n", RESERVAS_PERTO[0],
				Aeroportos.LONGE_DA_RESERVA);
	}

	private static final int[] RESERVAS_PERTO = new int[1];

	@Test
	void oAcessoSaiLimpoDaCidade() {
		int conferidos = 0;
		double menorAngulo = 180;
		for (Mundo w : MUNDOS) {
			for (Sitio s : w.sitios()) {
				Povoado m = s.metropole();
				Trecho a = s.acesso();
				assertEquals(s.portao(), a.a(), "o acesso começa na porta");
				assertEquals(m, a.b(), "o acesso termina no centro da metrópole");
				int r = Aeroportos.ALCANCE + 200;
				double limite = m.raio() + 8;
				int fora = a.xs().length - 1;
				while (fora > 0 && m.distancia(a.xs()[fora], a.zs()[fora]) <= limite) {
					fora--;
				}
				for (Trecho t : w.povoados().trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0)) {
					// fora da cidade, não cruza nem passa a menos de 64
					for (int j = 0; j < t.xs().length; j++) {
						if (m.distancia(t.xs()[j], t.zs()[j]) <= limite) {
							continue;
						}
						for (int i = 0; i <= fora; i++) {
							assertTrue(Math.hypot(t.xs()[j] - a.xs()[i], t.zs()[j] - a.zs()[i]) >= Aeroportos.ACESSO_LONGE_DA_RODOVIA - 1e-9,
									"acesso perto de rodovia em " + s);
						}
					}
					if (t.a().equals(m) || t.b().equals(m)) {
						double dif = Math.abs(Math.IEEEremainder(Aeroportos.anguloNaBorda(a, m, limite) - Aeroportos.anguloNaBorda(t, m, limite),
								2 * Math.PI));
						menorAngulo = Math.min(menorAngulo, Math.toDegrees(dif));
					}
				}
				for (Trilho t : w.ferrovias().trilhosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0)) {
					assertFalse(Aeroportos.cruza(a, 0, a.xs().length - 1, t.trecho(), 0, t.trecho().xs().length - 1), "acesso cruza trilho em " + s);
				}
				// o acesso também passa longe das reservas do terminal de carga e das estações (M4A1b)
				for (Terminais.Reserva q : w.ferrovias().reservasPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0)) {
					for (int i = 0; i < a.xs().length; i++) {
						assertTrue(q.distancia(a.xs()[i], a.zs()[i]) >= Aeroportos.ACESSO_LONGE_DO_TRILHO, "acesso numa reserva do terminal em " + s);
					}
				}
				for (Povoado v : w.povoados().nosPerto(m.x(), m.z(), 2)) {
					if (v.tipo() != Tipo.VILA) {
						continue;
					}
					for (int i = 0; i < a.xs().length; i++) {
						assertTrue(v.distancia(a.xs()[i], a.zs()[i]) >= v.raio() + Aeroportos.ACESSO_LONGE_DA_VILA, "acesso perto de vila em " + s);
					}
				}
				for (int i = 0; i < a.xs().length; i++) {
					if (a.s()[i] > Aeroportos.ACESSO_SAIDA) {
						assertTrue(s.distanciaACerca(a.xs()[i], a.zs()[i]) >= Aeroportos.ACESSO_LONGE_DA_CERCA, "acesso rente à cerca em " + s);
					}
				}
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acessos conferidos; o menor ângulo até uma rodovia na borda da cidade: %.1f°%n", conferidos, menorAngulo);
		assertTrue(menorAngulo >= Aeroportos.ACESSO_ANGULO - 1e-6);
	}

	@Test
	void doisAeroportosNuncaSeEncostam() {
		int pares = 0;
		double menor = Double.MAX_VALUE;
		for (Mundo w : MUNDOS) {
			List<Sitio> s = w.sitios();
			for (int i = 0; i < s.size(); i++) {
				for (int j = i + 1; j < s.size(); j++) {
					int[] a = s.get(i).alcance();
					int[] b = s.get(j).alcance();
					boolean encosta = a[0] <= b[2] && b[0] <= a[2] && a[1] <= b[3] && b[1] <= a[3];
					assertFalse(encosta, s.get(i) + " e " + s.get(j));
					menor = Math.min(menor, Math.hypot(s.get(i).cx() - s.get(j).cx(), s.get(i).cz() - s.get(j).cz()));
					pares++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pares de aeroportos; os dois mais perto, a %.0f blocos%n", pares, menor);
	}

	@Test
	void aMesmaSementeEAOrdemDosPedidosDaoOMesmo() {
		Mundo w = MUNDOS.get(0);
		List<Povoado> grandes = new ArrayList<>();
		for (Povoado m : w.metropoles()) {
			if (Aeroportos.tem(m)) {
				grandes.add(m);
			}
		}
		Collections.shuffle(grandes, new Random(5));
		Aeroportos nova = aeroportos(w.sal());
		for (Povoado m : grandes) {
			assertEquals(w.aeroportos().sitio(m), nova.sitio(m), "o sítio de " + m);
		}
	}

	@Test
	void aBuscaPorRetanguloBateComATodas() {
		Mundo w = MUNDOS.get(1);
		Random r = new Random(9);
		for (int k = 0; k < 120; k++) {
			int x0 = r.nextInt(LADO - 4000);
			int z0 = r.nextInt(LADO - 4000);
			int x1 = x0 + 16 + r.nextInt(3000);
			int z1 = z0 + 16 + r.nextInt(3000);
			Set<Long> esperado = new HashSet<>();
			for (Sitio s : w.sitios()) {
				int[] a = s.alcance();
				if (a[0] <= x1 && a[2] >= x0 && a[1] <= z1 && a[3] >= z0) {
					esperado.add(s.semente());
				}
			}
			Set<Long> achado = new HashSet<>();
			for (Sitio s : w.aeroportos().sitiosPerto(x0, z0, x1, z1, 0, false)) {
				int[] a = s.alcance();
				assertTrue(a[0] <= x1 && a[2] >= x0 && a[1] <= z1 && a[3] >= z0, "o retângulo achou um aeroporto longe dele");
				achado.add(s.semente());
			}
			for (long sem : esperado) {
				assertTrue(achado.contains(sem), "o retângulo " + x0 + "," + z0 + " perdeu um aeroporto");
			}
		}
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> pares = new HashSet<>();
		Map<Long, Long> canais = new LinkedHashMap<>();
		for (long[] p : Aeroportos.CANAIS) {
			assertTrue(p[1] >= 1300 && p[1] <= 1399, "canal fora da faixa do aeroporto: " + p[1]);
			assertTrue(pares.add(p[0] + "/" + p[1]), "par repetido: " + p[1]);
			assertTrue(canais.put(p[1], p[0]) == null, "canal repetido: " + p[1]);
		}
		for (long[] p : Ferrovias.CANAIS) {
			assertFalse(canais.containsKey(p[1]), "canal da ferrovia no aeroporto: " + p[1]);
		}
		// os aviões, a planta (M4A2e1): os canais 1358 a 1365 na tabela, os ruídos de coluna com o sal 0
		long[] doAcidente = {Aeroportos.C_ACIDENTE, Aeroportos.C_TOQUE, Aeroportos.C_CAMINHO, Aeroportos.C_FOGO, Aeroportos.C_LUZES_DO_ACIDENTE,
				Aeroportos.C_AVIACAO_GERAL, Aeroportos.R_SULCO, Aeroportos.R_FULIGEM};
		for (int i = 0; i < doAcidente.length; i++) {
			assertEquals(1358 + i, doAcidente[i]);
			assertEquals(Long.valueOf(i >= 6 ? 0L : Aeroportos.SAL_AEROPORTO), canais.get(doAcidente[i]), "o canal " + doAcidente[i] + " na tabela");
		}
	}
}
