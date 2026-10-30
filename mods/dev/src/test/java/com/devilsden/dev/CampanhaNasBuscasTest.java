package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.QuedasDeHelicoptero;

/**
 * AS BUSCAS DO /dd campanha (a frente 2B da decoração parte 3, 30/10/2026) no mundo da SEMENTE 20261003 (o sal que o jogo tira dela e o
 * Rodovias inteiro no chão de relevo dos testes, o do VariedadeTest e do ConsertoDaOnda1Test): a partir da metrópole das rodadas
 * (-2720, -4573), cada cena acha a mais perto dentro das buscas (4.000, 16.000, 32.000 e 64.000; o lugar e a distância vão para a saída e
 * para o doc 05), e o ROTEIRO d3-2b, passo a passo: cada "/dd campanha ir" acha uma coisa da cena a partir de onde a câmera está (a
 * metrópole, pelo tp, ou o ponto que o jogo achou na 1ª rodada, pelo dd ir: as bases do jogo não são as da conta, que mede o chão de relevo),
 * as fotos não se repetem e as esperas cabem na rodada. O que lê o chão (o sítio da queda mede o chão cru; o acampamento do bloqueio) pode
 * sair diferente no jogo: a busca anda até achar.
 */
class CampanhaNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	@BeforeAll
	static void montar() throws IOException {
		mundo = VariedadeTest.mundo(SementeDoJogo.salDosVulcoes(ConsertoDaOnda1Test.SEMENTE));
	}

	@AfterAll
	static void soltar() {
		mundo = null;
	}

	static List<String> cenas() {
		List<String> cenas = new ArrayList<>(IrNaCampanha.DAS_BASES);
		cenas.addAll(IrNaCampanha.DOS_BLOQUEIOS);
		cenas.addAll(IrNaCampanha.DAS_QUEDAS);
		return cenas;
	}

	@Test
	void cadaCenaSeAchaOuSeConta() {
		StringBuilder t = new StringBuilder();
		int alcance = IrNaCampanha.ALCANCES[IrNaCampanha.ALCANCES.length - 1];
		for (String cena : cenas()) {
			long t0 = System.nanoTime();
			List<IrNaCampanha.Achado> achados = IrNaCampanha.nasBuscas(mundo, cena, PX, PZ, 0);
			double s = (System.nanoTime() - t0) / 1e9;
			if (achados.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d (%.1f s)", cena, alcance, s));
				continue;
			}
			IrNaCampanha.Achado a = achados.get(0);
			assertTrue(a.distancia() <= alcance, cena + " além da busca");
			t.append(String.format(Locale.ROOT, "%n  %s: (%.0f, %.0f, %.0f) a %.0f (%s; %.1f s)", cena, a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia(),
					a.texto(), s));
		}
		System.out.println("[medida] as buscas do /dd campanha a partir de (" + PX + ", " + PZ + ") na semente 20261003:" + t);
		// a contagem no mundo (o /dd campanha contar 64000): quantas de cada cena no círculo, contra as bases e os bloqueios dele
		Map<String, Integer> n = new TreeMap<>();
		for (String cena : cenas()) {
			n.put(cena, IrNaCampanha.achar(mundo, cena, PX, PZ, alcance).size());
		}
		BasesDoMundo m = BasesDoMundo.de(mundo);
		long bases = m.perto(PX - alcance, PZ - alcance, PX + alcance, PZ + alcance, 0).stream()
				.filter(p -> Math.hypot((p.sitio().x0() + p.sitio().x1()) / 2.0 - PX, (p.sitio().z0() + p.sitio().z1()) / 2.0 - PZ) <= alcance).count();
		long bloqueios = m.bloqueiosPerto(PX - alcance, PZ - alcance, PX + alcance, PZ + alcance, 0).stream()
				.filter(b -> Math.hypot(b.x() - PX, b.z() - PZ) <= alcance).count();
		System.out.println(String.format(Locale.ROOT, "[medida] a até %d: %d bases e %d bloqueios militares; as cenas %s; os candidatos das quedas %s",
				alcance, bases, bloqueios, n, new TreeMap<>(QuedasDeHelicoptero.MOTIVOS)));
		assertTrue(bases > 10 && bloqueios > 10, "o círculo sem bases nem bloqueios");
	}

	@Test
	void oRoteiroAchaCadaAlvo() throws IOException {
		seguir("d3-2b.txt", 20);
	}

	/** O roteiro curto do conserto da 2B (a revisão do integrador, 30/10/2026): a rocha, a parabólica, os ouriços e a rede. */
	@Test
	void oRoteiroDoConsertoAchaCadaAlvo() throws IOException {
		seguir("d3-2b-conserto.txt", 10);
	}

	private static void seguir(String nome, int minimo) throws IOException {
		List<Passo> passos = Roteiro.ler(Files.readAllLines(Path.of("roteiros", nome), StandardCharsets.UTF_8));
		double px = 0;
		double pz = 0;
		int esperas = 0;
		int buscas = 0;
		Set<String> fotos = new HashSet<>();
		StringBuilder t = new StringBuilder();
		for (Passo p : passos) {
			switch (p.acao()) {
				case "esperar" -> esperas += p.inteiro(0);
				case "foto" -> assertTrue(fotos.add(p.texto(0)), "a foto repetida: " + p.texto(0));
				case "comando" -> {
					String c = p.resto(0);
					String[] a = c.split(" ");
					if (c.startsWith("dd ir ")) {
						px = Integer.parseInt(a[2]) + 0.5;
						pz = Integer.parseInt(a[3]) + 0.5;
					} else if (c.startsWith("tp @s ") && !a[2].startsWith("~")) {
						px = Double.parseDouble(a[2]);
						pz = Double.parseDouble(a[4]);
					} else if (c.startsWith("tp @s ")) {
						// o tp relativo (as vitrines): a câmera sai da conta, e uma busca logo depois falha
						px = Double.NaN;
						pz = Double.NaN;
					} else if (c.startsWith("dd campanha ir ")) {
						// de onde a câmera está: a metrópole das rodadas (o tp) ou o ponto que o jogo achou na 1ª rodada (o dd ir)
						assertFalse(Double.isNaN(px), "linha " + p.linha() + ": a busca depois de um tp relativo");
						String cena = a[3];
						int indice = Integer.parseInt(a[4]);
						assertTrue(cenas().contains(cena), "linha " + p.linha() + ": a cena não existe: " + cena);
						List<IrNaCampanha.Achado> achados = IrNaCampanha.nasBuscas(mundo, cena, (int) Math.floor(px), (int) Math.floor(pz), indice);
						assertTrue(achados.size() > indice, "linha " + p.linha() + ": a busca não acha " + cena + " " + indice);
						IrNaCampanha.Achado alvo = achados.get(indice);
						t.append(String.format(Locale.ROOT, "%n  linha %d: %s → (%.0f, %.0f, %.0f) a %.0f", p.linha(), cena, alvo.ponto()[0], alvo.ponto()[1],
								alvo.ponto()[2], alvo.distancia()));
						buscas++;
						// a câmera fica perto do alvo (a até DIST): a próxima busca do mesmo lugar sai de lá
						px = alvo.ponto()[0];
						pz = alvo.ponto()[2];
					}
				}
				default -> {
				}
			}
		}
		System.out.println(String.format(Locale.ROOT, "[medida] o roteiro %s: %d buscas, %d fotos, %.1f min de esperas:%s", nome, buscas, fotos.size(),
				esperas / 20.0 / 60, t));
		assertTrue(buscas >= minimo, "poucas buscas: " + buscas);
		assertFalse(fotos.isEmpty(), "nenhuma foto");
		// as esperas cabem com folga na rodada (o executor fecha o jogo aos 20 min; o mundo novo e as buscas levam o resto)
		assertTrue(esperas / 20.0 * 1000 < Roteiro.TEMPO_MAXIMO_MS * 0.6, "as esperas não cabem na rodada: " + esperas / 20.0 / 60 + " min");
	}
}
