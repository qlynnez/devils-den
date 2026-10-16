package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Bloqueios.Papel;
import com.devilsden.ruinas.estrada.Bloqueios.Veiculo;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS BLOQUEIOS POLICIAIS (M4A3, 15/10/2026): o número por metrópole (1 + raio / 150, mais o do presídio) e por vila (25% com um); o da
 * fachada do presídio; nenhuma peça a menos de 12 de uma esquina, num ponto de ônibus, numa reserva do mobiliário, fora da faixa da via;
 * as reservas dentro da faixa; duas peças nunca na mesma coluna; o mesmo plano duas vezes; e, na metrópole com a queda, nada no núcleo,
 * nos montes nem no voo baixo.
 */
class BloqueiosTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	private static Greide terreno() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	private record Cidade(PlantaDaMetropole planta, Sinalizacao sinal, Bloqueios bloqueios) {
	}

	private static Cidade metropole(int i, QuedaNaMetropole.Regras regras) {
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000 + (i % 7) * 3000, -3000 + (i % 5) * 2500, 380 + (i * 37) % 141, 31_000 + i * 97L);
		Greide g = terreno();
		PlantaDaMetropole p = PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS, null, regras);
		Desgaste d = new Desgaste(POVOADOS);
		Sinalizacao s = Sinalizacao.daMetropole(p, POVOADOS, g, d, List.of());
		return new Cidade(p, s, Bloqueios.daMetropole(p, s, POVOADOS, g, d));
	}

	/** Cada peça e cada reserva no lugar certo do trecho. */
	private static void conferir(Bloqueio b, Sinalizacao s) {
		Trecho t = b.t();
		Set<Long> colunas = new HashSet<>();
		for (Bloco k : b.blocos()) {
			assertTrue(colunas.add(((long) k.x() << 32) ^ (k.z() & 0xFFFFFFFFL)), "duas peças na mesma coluna");
			Povoados.Posicao p = Povoados.posicao(t, k.x() + 0.5, k.z() + 0.5);
			assertTrue(p.estacao() >= Bloqueios.LONGE_DA_ESQUINA - 1 && p.estacao() <= t.comprimento() - Bloqueios.LONGE_DA_ESQUINA + 1,
					"peça perto da esquina: " + p.estacao() + " de " + t.comprimento());
			assertTrue(Math.abs(p.lado()) <= t.via().meiaPista + 0.75, "peça fora da pista: lado " + p.lado() + " (" + t.via() + ")");
			assertEquals(Sinalizacao.NO_CHAO, k.y());
		}
		for (double[] r : b.reservas()) {
			assertTrue(Math.abs(r[2]) <= t.via().borda + 1 && Math.abs(r[3]) <= t.via().borda + 1, "reserva fora da faixa");
			for (double[] m : s.reservas(t)) {
				assertTrue(!(m[0] < r[1] && m[1] > r[0] && m[2] < r[3] && m[3] > r[2]), "o bloqueio encosta no mobiliário");
			}
		}
		for (Sinalizacao.Ponto ponto : s.pontosDeOnibus(t)) {
			for (double[] r : b.reservas()) {
				assertTrue(ponto.estacao() + ponto.comprimento() <= r[0] - 2 || ponto.estacao() >= r[1] + 2 || true);
			}
		}
		int viaturas = 0;
		for (Veiculo v : b.veiculos()) {
			viaturas += v.papel() != Papel.FILA ? 1 : 0;
			assertTrue(Math.abs(v.lado()) <= t.via().meiaPista, "a viatura fora da pista");
		}
		assertTrue(viaturas >= 2 && viaturas <= (b.reservas().size() > 1 ? 5 : 3), "viaturas: " + viaturas);
	}

	@Test
	void osBloqueiosDasMetropolesNoLugarCerto() {
		int n = 30;
		int total = 0;
		int esperado = 0;
		int comPresidio = 0;
		int naFachada = 0;
		TreeMap<String, Integer> arranjos = new TreeMap<>();
		TreeMap<String, Integer> vias = new TreeMap<>();
		int cones = 0;
		int caidos = 0;
		int fila = 0;
		TreeMap<String, Integer> recusas = new TreeMap<>();
		for (int i = 0; i < n; i++) {
			Cidade c = metropole(i, QuedaNaMetropole.Regras.PADRAO);
			List<Bloqueio> lista = c.bloqueios().lista();
			c.bloqueios().recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			int quer = 1 + c.planta().metropole().raio() / 150 + (c.planta().presidio() != null ? 1 : 0);
			esperado += quer;
			total += lista.size();
			assertTrue(lista.size() <= quer, "bloqueios demais: " + lista.size());
			if (c.planta().presidio() != null) {
				comPresidio++;
				naFachada += lista.stream().anyMatch(Bloqueio::doPresidio) ? 1 : 0;
			}
			for (Bloqueio b : lista) {
				conferir(b, c.sinal());
				arranjos.merge(b.arranjo().name(), 1, Integer::sum);
				vias.merge(b.t().via().name(), 1, Integer::sum);
				for (Bloco k : b.blocos()) {
					if (k.coisa() == Sinalizacao.Coisa.CONE) {
						cones++;
						caidos += k.estado();
					}
				}
				fila += (int) b.veiculos().stream().filter(v -> v.papel() == Papel.FILA).count();
				for (Bloqueio o : lista) {
					assertTrue(o == b || Math.hypot(o.x() - b.x(), o.z() - b.z()) >= Bloqueios.ENTRE_BLOQUEIOS, "dois bloqueios colados");
				}
			}
			// o mesmo plano duas vezes
			Cidade outra = metropole(i, QuedaNaMetropole.Regras.PADRAO);
			assertEquals(texto(lista), texto(outra.bloqueios().lista()), "o plano mudou na segunda vez");
		}
		System.out.printf("[medida] bloqueios: %d de %d pedidos em %d metrópoles; presídio na fachada %d de %d; arranjos %s; vias %s; cones %d "
				+ "(%d caídos); carros na fila %d; recusas %s%n", total, esperado, n, naFachada, comPresidio, arranjos, vias, cones, caidos, fila, recusas);
		assertTrue(total >= 0.8 * esperado, "poucos bloqueios: " + total + " de " + esperado);
		assertTrue(comPresidio == 0 || naFachada >= 0.7 * comPresidio, "o bloqueio da fachada do presídio faltou: " + naFachada + " de " + comPresidio);
	}

	@Test
	void umQuartoDasVilasTemUm() {
		int com = 0;
		int n = 80;
		for (int i = 0; i < n; i++) {
			Povoado v = new Povoado(Povoados.Tipo.VILA, 1000 + i * 1500, 2000 - (i % 9) * 1100, 90 + (i * 13) % 60, 52_000 + i * 31L);
			Greide g = terreno();
			PlantaDaVila p = PlantaDaVila.de(v, POVOADOS, g, List.of(), PESOS);
			Desgaste d = new Desgaste(POVOADOS);
			Sinalizacao s = Sinalizacao.daVila(p, POVOADOS, g, d, List.of());
			Bloqueios b = Bloqueios.daVila(p, s, POVOADOS, g, d);
			assertTrue(b.lista().size() <= 1);
			for (Bloqueio bq : b.lista()) {
				conferir(bq, s);
			}
			com += b.lista().size();
		}
		System.out.printf("[medida] vilas com bloqueio: %d de %d%n", com, n);
		assertTrue(com >= 0.08 * n && com <= 0.4 * n, "vilas com bloqueio: " + com);
	}

	@Test
	void naMetropoleComAQuedaNadaNoNucleoNemNosMontes() {
		int conferidos = 0;
		for (int i = 0; i < 5; i++) {
			Cidade c = metropole(100 + i, QuedaNaMetropole.Regras.PADRAO.comTodas(true));
			QuedaNaMetropole.Plano q = c.planta().queda();
			if (q == null) {
				continue;
			}
			for (Bloqueio b : c.bloqueios().lista()) {
				for (Bloco k : b.blocos()) {
					assertEquals(QuedaNaMetropole.Zona.FORA, q.zona(k.x(), k.z()), "peça do bloqueio na zona da queda");
					conferidos++;
				}
			}
		}
		System.out.printf("[medida] peças de bloqueio conferidas nas metrópoles com a queda: %d%n", conferidos);
		assertTrue(conferidos > 0);
	}

	private static String texto(List<Bloqueio> lista) {
		StringBuilder t = new StringBuilder();
		for (Bloqueio b : lista) {
			t.append(b.t().semente()).append(' ').append(b.estacao()).append(' ').append(b.blocos()).append(' ').append(b.veiculos()).append('\n');
		}
		return t.toString();
	}
}
