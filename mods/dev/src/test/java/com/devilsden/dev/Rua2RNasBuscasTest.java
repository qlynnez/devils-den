package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd rua2r (a frente 2R da decoração parte 3, 30/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * dos testes, o do VariedadeTest, do ConsertoDaOnda1Test e do CampanhaNasBuscasTest): a partir da metrópole das rodadas (-2720, -4573),
 * cada cena acha a mais perto dentro das buscas (2.000, 6.000, 16.000 e 32.000; o lugar e a distância vão para a saída e para o doc 05), e
 * o ROTEIRO d3-2r, passo a passo: cada "/dd rua2r ir" acha uma coisa da cena a partir de onde a câmera está, as fotos não se repetem e as
 * esperas cabem na rodada. O que lê o chão (o abrigo que não cabe na encosta, a altura do greide) pode sair diferente no jogo: a busca anda
 * até achar. Nenhuma checagem é de tempo.
 */
class Rua2RNasBuscasTest {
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

	@Test
	void cadaCenaSeAchaOuSeConta() {
		StringBuilder t = new StringBuilder();
		int alcance = IrNaRua2R.ALCANCES[IrNaRua2R.ALCANCES.length - 1];
		int achadas = 0;
		for (String cena : IrNaRua2R.cenas()) {
			List<IrNaRua2R.Achado> achados = IrNaRua2R.nasBuscas(mundo, cena, PX, PZ, 0);
			if (achados.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", cena, alcance));
				continue;
			}
			IrNaRua2R.Achado a = achados.get(0);
			assertTrue(a.distancia() <= alcance, cena + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: (%.0f, %.0f, %.0f) a %.0f (%s)", cena, a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia(),
					a.texto()));
		}
		System.out.println("[medida] as buscas do /dd rua2r a partir de (" + PX + ", " + PZ + ") na semente 20261003:" + t);
		// as cenas de cada coisa (a de qualquer estado) se acham todas
		for (String cena : List.of("banca", "sirene", "abrigo", "abrigo_rodovia", "estacao", "tampa", "tampa_poco", "grelha", "caixa", "calcada",
				"praca_pedra", "catraca", "portao_de_servico", "maquina", "guiche", "sanfonado", "poste_de_descida", "delegacia_de_cima")) {
			assertFalse(IrNaRua2R.nasBuscas(mundo, cena, PX, PZ, 0).isEmpty(), "a busca não acha " + cena);
		}
		assertTrue(achadas > IrNaRua2R.cenas().size() / 2, "poucas cenas achadas: " + achadas);
	}

	@Test
	void oRoteiroAchaCadaAlvo() throws IOException {
		seguir("d3-2r.txt", 15);
	}

	/** A 2ª rodada (30/10/2026): só o que a 1ª não provou. */
	@Test
	void oRoteiroDaSegundaRodadaAchaCadaAlvo() throws IOException {
		seguir("d3-2r-b.txt", 10);
	}

	/** A 3ª rodada (30/10/2026, depois da pausa): a tampa de ferro no asfalto e a máquina sem a frente. */
	@Test
	void oRoteiroDaTerceiraRodadaAchaCadaAlvo() throws IOException {
		seguir("d3-2r-c.txt", 5);
	}

	/** A 4ª rodada (30/10/2026, a revisão do integrador): a sirene inteira de perto, a máquina inteira com a espera longa e o poço da regra nova. */
	@Test
	void oRoteiroDaQuartaRodadaAchaCadaAlvo() throws IOException {
		seguir("d3-2r-d.txt", 8);
	}

	/** A 5ª rodada (30/10/2026, a revisão do integrador, 2ª tentativa): a cabeça e o pé da sirene de perto e a máquina inteira por vários lados. */
	@Test
	void oRoteiroDaQuintaRodadaAchaCadaAlvo() throws IOException {
		seguir("d3-2r-e.txt", 12);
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
						px = Double.NaN;
						pz = Double.NaN;
					} else if (c.startsWith("dd rua2r ir ")) {
						assertFalse(Double.isNaN(px), "linha " + p.linha() + ": a busca depois de um tp relativo");
						String cena = a[3];
						int indice = Integer.parseInt(a[4]);
						assertTrue(IrNaRua2R.cenas().contains(cena), "linha " + p.linha() + ": a cena não existe: " + cena);
						List<IrNaRua2R.Achado> achados = IrNaRua2R.nasBuscas(mundo, cena, (int) Math.floor(px), (int) Math.floor(pz), indice);
						assertTrue(achados.size() > indice, "linha " + p.linha() + ": a busca não acha " + cena + " " + indice);
						IrNaRua2R.Achado alvo = achados.get(indice);
						t.append(String.format(Locale.ROOT, "%n  linha %d: %s %d → (%.0f, %.0f, %.0f) a %.0f", p.linha(), cena, indice, alvo.ponto()[0],
								alvo.ponto()[1], alvo.ponto()[2], alvo.distancia()));
						buscas++;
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
		assertTrue(esperas / 20.0 * 1000 < Roteiro.TEMPO_MAXIMO_MS * 0.6, "as esperas não cabem na rodada: " + esperas / 20.0 / 60 + " min");
	}
}
