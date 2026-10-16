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
		}
		return s.toString();
	}
}
