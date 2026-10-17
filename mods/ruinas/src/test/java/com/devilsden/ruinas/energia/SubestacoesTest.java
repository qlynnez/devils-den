package com.devilsden.ruinas.energia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS SUBESTAÇÕES DAS CIDADES (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 C, as frequências e as provas): no
 * mundo 11 (o do HashDeAntes, com tudo), as metrópoles das 16 × 16 células e as vilas de uma região de 24 × 24 km: quantas sortearam (85% e
 * 60%), quantas acharam lugar, as formas da vila (6 ou mais, nenhuma acima de 25%: a crítica, ponto 11) e as da metrópole; cada sítio na
 * franja, fora da cidade, longe das outras vias, de frente para a rodovia (nenhum canto a menos de 14 do eixo), o chão na altura da pista,
 * sem encostar em prédio nenhum nem no alcance dos sítios de antes, e reservado; os canais; o custo (só impresso).
 */
class SubestacoesTest {
	@Test
	void osCanaisNaoSeRepetem() {
		Set<Long> vistos = new HashSet<>();
		for (long c : SubestacoesDasCidades.CANAIS) {
			assertTrue(vistos.add(c), "repetido: " + c);
			assertTrue(c >= 1960 && c <= 1979, "fora da faixa das subestações: " + c);
		}
		for (long c : LinhasDeTransmissao.CANAIS) {
			assertTrue(vistos.add(c), "repetido: " + c);
			assertTrue(c >= 1980 && c <= 1999, "fora da faixa das linhas: " + c);
		}
		assertTrue(SubestacoesDasCidades.SAL_SUBESTACAO != LinhasDeTransmissao.SAL_LINHA);
	}

	@Test
	void asSubestacoesDoMundo11() {
		long t0 = System.nanoTime();
		Rodovias r = HashDeAntes.comTudo();
		SubestacoesDoMundo mundo = SubestacoesDoMundo.de(r);
		SubestacoesDasCidades conta = mundo.conta();
		Map<String, Integer> formasDaVila = new TreeMap<>();
		Map<String, Integer> formasDaMetropole = new TreeMap<>();
		int[] cidades = new int[2];
		int[] sorteadas = new int[2];
		int[] comLugar = new int[2];
		Set<Long> vistas = new HashSet<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null && vistas.add(m.semente())) {
					contar(r, mundo, conta, m, 0, cidades, sorteadas, comLugar, formasDaMetropole);
				}
			}
		}
		for (int cx = 0; cx < 12; cx++) {
			for (int cz = 0; cz < 12; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA && vistas.add(v.semente())) {
					contar(r, mundo, conta, v, 1, cidades, sorteadas, comLugar, formasDaVila);
				}
			}
		}
		int maisComum = formasDaVila.values().stream().max(Integer::compare).orElse(0);
		System.out.printf(Locale.ROOT, "[medida] as subestações no mundo 11: %d metrópoles, %d sorteadas (%.0f%%), %d com lugar; %d vilas, %d sorteadas (%.0f%%), %d "
				+ "com lugar; as formas da vila %s (a mais comum %.0f%%); as da metrópole %s; %.1f s%n", cidades[0], sorteadas[0], 100.0 * sorteadas[0] / cidades[0],
				comLugar[0], cidades[1], sorteadas[1], 100.0 * sorteadas[1] / cidades[1], comLugar[1], formasDaVila, 100.0 * maisComum / Math.max(1, comLugar[1]),
				formasDaMetropole, (System.nanoTime() - t0) / 1e9);
		System.out.println("[medida] os motivos dos candidatos: " + SubestacoesDasCidades.motivos());
		assertTrue(sorteadas[0] > 0.7 * cidades[0] && sorteadas[0] < 0.97 * cidades[0], "as metrópoles sorteadas: " + sorteadas[0] + " de " + cidades[0]);
		assertTrue(sorteadas[1] > 0.45 * cidades[1] && sorteadas[1] < 0.75 * cidades[1], "as vilas sorteadas: " + sorteadas[1] + " de " + cidades[1]);
		assertTrue(comLugar[0] < cidades[0] && comLugar[1] < cidades[1], "nunca 100%");
		assertTrue(comLugar[0] >= 0.6 * sorteadas[0] && comLugar[1] >= 0.6 * sorteadas[1], "poucas acharam lugar: " + comLugar[0] + ", " + comLugar[1]);
		assertTrue(formasDaVila.size() >= 6, "as formas da vila: " + formasDaVila);
		assertTrue(maisComum <= 0.25 * comLugar[1] + 2, "a forma da vila mais comum passou de 25%: " + formasDaVila);
	}

	private static void contar(Rodovias r, SubestacoesDoMundo mundo, SubestacoesDasCidades conta, Povoado c, int i, int[] cidades, int[] sorteadas, int[] comLugar,
			Map<String, Integer> formas) {
		cidades[i]++;
		if (!conta.tem(c)) {
			return;
		}
		sorteadas[i]++;
		SubestacoesDasCidades.Sitio s = conta.sitio(c);
		if (s == null) {
			return;
		}
		comLugar[i]++;
		formas.merge(s.forma(), 1, Integer::sum);
		int[] q = s.retangulo();
		// na franja: fora da cidade (o círculo + 24) e a até raio + 400 do centro
		for (int[] k : new int[][] {{q[0], q[1]}, {q[2], q[1]}, {q[0], q[3]}, {q[2], q[3]}}) {
			assertTrue(c.distancia(k[0], k[1]) > c.raio() + 20, "a subestação dentro da cidade: " + s.cidade());
			assertTrue(Math.abs(Povoados.posicao(s.trecho(), k[0] + 0.5, k[1] + 0.5).lado()) >= SubestacoesDasCidades.PERTO_DO_EIXO, "um canto perto da pista");
		}
		assertTrue(c.distancia((q[0] + q[2]) / 2.0, (q[1] + q[3]) / 2.0) < c.raio() + 400, "longe da franja");
		assertEquals((int) Math.floor(r.greide().altura(s.trecho(), s.estacao())), s.colocada().y0(), "o chão na altura da pista");
		for (Planta p : r.plantasPerto(q[0], q[1], q[2], q[3])) {
			for (Predio d : p.predios()) {
				assertTrue(d.x1() < q[0] || d.x0() > q[2] || d.z1() < q[1] || d.z0() > q[3], "a subestação em cima de um prédio: " + d.tipo());
			}
		}
		assertTrue(!com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(q[0], q[1], q[2], q[3]) && !r.presidios().reservado(q[0], q[1], q[2], q[3])
				&& !com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(q[0], q[1], q[2], q[3]), "no alcance de um sítio de antes");
		assertTrue(mundo.reservado(q[0], q[1], q[2], q[3]), "o terreno não reservado");
		List<SubestacoesDasCidades.Sitio> achadas = mundo.perto(q[0], q[1], q[2], q[3], 0);
		assertTrue(achadas.stream().anyMatch(o -> o.cidade().semente() == c.semente()), "o perto não acha a própria");
		assertTrue(!s.chegada().isEmpty(), "sem a chegada da linha");
	}

	/**
	 * A CHEGADA DA LINHA PRENDE NA OBRA (a revisão da 1E, 17/10/2026): em 120 subestações de metrópole e 120 de vila (os estados alto e baixo),
	 * cada ponta onde o cabo chega (o mastro e as correntes da torre de chegada, o alto do pórtico, dos postes do H ou do mastro da cabine) é
	 * uma célula sólida da obra (nenhum cabo chega no ar: o suporte tirava o mastro da torre de chegada), e a coluna dela não atravessa o
	 * tanque de um transformador (a chapa: o mastro da cabine pequena passava por dentro dele).
	 */
	@Test
	void aChegadaDaLinhaPrendeNaObra() {
		int pontas = 0;
		for (int k = 0; k < 240; k++) {
			double estado = k % 2 == 0 ? 0.35 : 0.95;
			DesenhosDaEnergia.Desenho d = k < 120 ? DesenhosDaEnergia.grande(7700 + k, estado) : DesenhosDaEnergia.daVila(5100 + k, estado);
			assertTrue(!d.chegada().isEmpty(), d.descricao() + ": sem a chegada");
			for (int[] q : d.chegada()) {
				if (q == null) {
					continue;
				}
				Material m = LinhasTest.em(d.obra(), q[0], q[1], q[2]);
				assertTrue(m.solido(), d.descricao() + ": a chegada (" + q[0] + ", " + q[1] + ", " + q[2] + ") no ar");
				short[] coluna = d.obra().coluna(q[0], q[2]);
				for (int i = 0; i < coluna.length; i += 2) {
					assertTrue(Obra.material(coluna[i + 1] & 0xFFFF) != Material.CHAPA, d.descricao() + ": a chegada atravessa o tanque do transformador");
				}
				pontas++;
			}
		}
		assertTrue(pontas > 400, "pontas conferidas: " + pontas);
	}
}
