package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.mineradora.Mineradoras;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.presidio.PresidiosDoMundo;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * OS SÍTIOS DE FORA NO MUNDO ESCALADO (a J2, 26/11/2026; o pedido, 5: "as proporções dos sítios medidos de novo no mundo escalado"; o risco 3
 * do escopo: o aeroporto, a indústria, a base, o presídio, o aterro e a mina disputam a franja com os discos maiores). No mundo 11 do
 * HashDeAntes (98 × 98 km, o relevo de mentira), no mapa de antes e no do jogo: de cada metrópole, se o sítio foi sorteado e se achou
 * lugar. Os sítios ficam como estão (o pedido, 3.6): o sorteio é o mesmo nos dois mundos; o lugar, medido (a fração que o disco maior
 * tira vai ao integrador).
 */
class SitiosNoMundoEscaladoTest {
	static final long MUNDO = HashDeAntes.MUNDO;
	static final int LADO = 98304;

	static Rodovias mundo(boolean doJogo) {
		Povoados p = doJogo ? Povoados.doJogo(Povoados.mistura(MUNDO ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(MUNDO, x, z))
				: HashDeAntes.povoados(MUNDO);
		return new Rodovias(p, RelevoDeMentira::chao, HashDeAntes.vulcoes(MUNDO), (x, z) -> HashDeAntes.PESOS);
	}

	/** Os sorteios e os achados de um sítio, de 'metropoles' metrópoles. */
	record Conta(String nome, int sorteados, int achados) {
	}

	private static Conta contar(String nome, Rodovias r, Predicate<Povoado> sorteado, Function<Povoado, Object> sitio) {
		int s = 0;
		int a = 0;
		Povoados p = r.povoados();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m == null || !sorteado.test(m)) {
					continue;
				}
				s++;
				a += sitio.apply(m) != null ? 1 : 0;
			}
		}
		return new Conta(nome, s, a);
	}

	/** O mesmo, em todos os nós (as vilas e as metrópoles: a pista de terra). */
	private static Conta contarNosNos(String nome, Rodovias r, Predicate<Povoado> sorteado, Function<Povoado, Object> sitio) {
		int s = 0;
		int a = 0;
		Povoados p = r.povoados();
		for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
				Povoado c = p.noDaCelula(cx, cz);
				if (c == null || !sorteado.test(c)) {
					continue;
				}
				s++;
				a += sitio.apply(c) != null ? 1 : 0;
			}
		}
		return new Conta(nome, s, a);
	}

	private static Conta[] contas(Rodovias r) {
		Aeroportos aero = r.aeroportos().aeroportos();
		Industrias ind = IndustriasDoMundo.de(r, HashDeAntes.vulcoes(MUNDO)).industrias();
		Bases bases = BasesDoMundo.de(r).bases();
		Presidios pres = PresidiosDoMundo.de(r).presidios();
		AterrosSanitarios ater = AterrosSanitariosDoMundo.de(r).aterros();
		Mineradoras minas = MineradorasDoMundo.de(r).minas();
		com.devilsden.ruinas.povoado.Pistas pistas = r.pistas().pistas();
		com.devilsden.ruinas.povoado.Ferrovias ferrovias = r.ferrovias();
		return new Conta[] {
			contar("o aeroporto", r, Aeroportos::tem, aero::sitio),
			contar("a indústria", r, ind::sorteada, ind::sitio),
			contar("a base", r, bases::sorteada, bases::sitio),
			contar("o presídio", r, pres::sorteada, pres::sitio),
			contar("o aterro", r, ater::sorteada, ater::sitio),
			contar("a mina", r, minas::sorteada, minas::sitio),
			contarNosNos("a pista de terra", r, pistas::sorteada, pistas::sitio),
			contar("o pátio da ferrovia", r, m -> true, ferrovias::patio),
			new Conta("as quedas do ermo", 0, r.quedas().perto(0, 0, LADO, LADO, 0).size())};
	}

	@Test
	void osSitiosDeForaNoDiscoMaior() {
		long t0 = System.nanoTime();
		Conta[] antes = contas(mundo(false));
		Conta[] jogo = contas(mundo(true));
		int metropoles = 0;
		Povoados p = mundo(false).povoados();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				metropoles += p.metropoleDaCelula(cx, cz) != null ? 1 : 0;
			}
		}
		StringBuilder t = new StringBuilder();
		for (int k = 0; k < antes.length; k++) {
			t.append(String.format(Locale.ROOT, "; %s sorteado em %d (%.1f%%), achou lugar em %d antes e %d no jogo (%.1f%% → %.1f%% das metrópoles)",
					antes[k].nome(), antes[k].sorteados(), 100.0 * antes[k].sorteados() / metropoles, antes[k].achados(), jogo[k].achados(),
					100.0 * antes[k].achados() / metropoles, 100.0 * jogo[k].achados() / metropoles));
		}
		System.out.printf(Locale.ROOT, "[medida] J2, os sítios de fora no mundo 11 (%d metrópoles)%s; %.1f s%n", metropoles, t, (System.nanoTime() - t0) / 1e9);
		for (int k = 0; k < antes.length; k++) {
			// o sorteio não lê o raio: o mesmo nos dois mundos
			assertEquals(antes[k].sorteados(), jogo[k].sorteados(), antes[k].nome() + ": o sorteio mudou com a escala");
		}
		// a metrópole sem aeroporto (o risco 3): no máximo uma a mais que antes
		assertTrue(jogo[0].achados() >= antes[0].achados() - 1, "o aeroporto perdeu lugar no disco maior: " + antes[0].achados() + " → " + jogo[0].achados());
	}
}
