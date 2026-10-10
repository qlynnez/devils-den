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
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Pistas.Sitio;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * ONDE FICAM AS PISTAS DE TERRA (M4A2g, 09/10/2026): a chance da cidade sem aeroporto (a vila e a metrópole; desde a decisão do dono do
 * mesmo dia, a metade: ~1 pista em cada 20 cidades sem aeroporto, umaEmCadaVinteCidadesSemAeroporto), a busca do sítio (quase
 * toda cidade sorteada acha lugar; os motivos de cada recusa), as folgas nunca violadas (medidas aqui pelas COLUNAS do núcleo, contra
 * os pontos de verdade das rodovias, dos trilhos, das reservas, das cidades, das ruínas, dos vulcões e dos aeroportos: não pela conta
 * analítica do código), a trilha (o comprimento, longe dos trilhos e das outras rodovias, sem entrar em cidade nem cruzar a rodovia da
 * junção), o chão plano (o DESNIVEL nas medidas, e o desvio de verdade no chão de relevo), o lote do hangarzinho no núcleo e fora da
 * faixa, a ordem dos pedidos não muda nada e os canais não se repetem. Os mundos são os do FerroviasTest (os vulcões, a malha
 * ferroviária) com os aeroportos, e o chão cru é o RelevoDeMentira (o chão calibrado pelo jogo). Cada conferência tem a prova (o dado
 * estragado de propósito reprova). Os números medidos vão para docs/arquitetura/12-os-aeroportos.md ("As pistas de terra").
 */
class PistasTest {
	private static final long[] SAIS = {11, 22};
	private static final int LADO = 98304;
	static final List<Mundo> MUNDOS = new ArrayList<>();

	/** Um mundo de teste: a ferrovia (com os povoados), os aeroportos, as pistas, as cidades da área e os sítios achados. */
	record Mundo(long sal, Ferrovias ferrovias, Aeroportos aeroportos, Pistas pistas, List<Povoado> cidades, List<Sitio> sitios, double segundos) {
	}

	/** As pistas de um mundo de teste (a ferrovia e os aeroportos do FerroviasTest, o chão cru de relevo). */
	static Mundo mundo(long sal, int lado) {
		long inicio = System.nanoTime();
		Ferrovias f = FerroviasTest.ferrovias(sal);
		Aeroportos a = new Aeroportos(f.povoados(), f, FerroviasTest.vulcoes(sal));
		Pistas p = new Pistas(f.povoados(), f, a, FerroviasTest.vulcoes(sal), RelevoDeMentira::chao);
		List<Povoado> cidades = new ArrayList<>();
		List<Sitio> sitios = new ArrayList<>();
		for (int cx = 0; cx < lado / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < lado / Povoados.CELULA_VILA; cz++) {
				Povoado c = f.povoados().noDaCelula(cx, cz);
				if (c == null) {
					continue;
				}
				cidades.add(c);
				Sitio s = p.sitio(c);
				if (s != null) {
					sitios.add(s);
				}
			}
		}
		return new Mundo(sal, f, a, p, cidades, sitios, (System.nanoTime() - inicio) / 1e9);
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			Mundo w = mundo(sal, LADO);
			MUNDOS.add(w);
			System.out.printf(Locale.ROOT, "[medida] mundo %d: %d cidades, %d pistas de terra, %.1f s%n", sal, w.cidades().size(), w.sitios().size(),
					w.segundos());
		}
		System.out.println("[medida] os motivos (os dois mundos): " + Pistas.motivos());
	}

	@AfterAll
	static void soltar() {
		MUNDOS.clear();
	}

	/** A contagem 'contados' de 'n' fica a até 3 desvios padrão da chance p? */
	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	// ============================================================================================ quem tem
	@Test
	void quemTemPertoDaChance() {
		int vilas = 0;
		int vilasSorteadas = 0;
		int metropoles = 0;
		int metropolesSorteadas = 0;
		int comAeroporto = 0;
		for (long sal = 1; sal <= 6; sal++) {
			Povoados povo = FerroviasTest.povoados(sal);
			Pistas p = new Pistas(povo, null, null, FerroviasTest.vulcoes(sal), (x, z) -> 64);
			for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
					Povoado c = povo.noDaCelula(cx, cz);
					if (c == null) {
						continue;
					}
					if (c.tipo() == Tipo.VILA) {
						vilas++;
						vilasSorteadas += p.sorteada(c) ? 1 : 0;
					} else if (Aeroportos.tem(c)) {
						comAeroporto++;
					} else {
						metropoles++;
						metropolesSorteadas += p.sorteada(c) ? 1 : 0;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] quem tem (6 mundos, só a chance): %d de %d vilas (%.1f%%; a chance %.0f%%), %d de %d metrópoles sem o raio do"
				+ " aeroporto (%.1f%%; %.0f%%); %d metrópoles com o raio do aeroporto ficam de fora%n", vilasSorteadas, vilas, 100.0 * vilasSorteadas / vilas,
				100 * Pistas.CHANCE_NA_VILA, metropolesSorteadas, metropoles, 100.0 * metropolesSorteadas / metropoles, 100 * Pistas.CHANCE_NA_METROPOLE,
				comAeroporto);
		assertTrue(vilas > 5000, "vilas: " + vilas);
		assertTrue(dentroDe3Sigma(vilasSorteadas, vilas, Pistas.CHANCE_NA_VILA), "vilas sorteadas: " + vilasSorteadas + " de " + vilas);
		assertTrue(dentroDe3Sigma(metropolesSorteadas, metropoles, Pistas.CHANCE_NA_METROPOLE), "metrópoles: " + metropolesSorteadas + " de " + metropoles);
		// a prova: contra a chance 5 pontos acima, a mesma contagem reprova; e contra as chances de antes da decisão do dono (09/10/2026,
		// "Menos pistas": a metade; antes, 16% e 30%)
		assertFalse(dentroDe3Sigma(vilasSorteadas, vilas, Pistas.CHANCE_NA_VILA + 0.05));
		assertFalse(dentroDe3Sigma(vilasSorteadas, vilas, 2 * Pistas.CHANCE_NA_VILA), "as vilas na chance de antes");
		assertFalse(dentroDe3Sigma(metropolesSorteadas, metropoles, 2 * Pistas.CHANCE_NA_METROPOLE), "as metrópoles na chance de antes");
	}

	@Test
	void quaseTodaCidadeSorteadaAchaLugar() {
		int sorteadas = 0;
		int achadas = 0;
		int metropolesComAeroporto = 0;
		Map<Integer, Integer> folgas = new TreeMap<>();
		Map<Integer, Integer> comprimentos = new TreeMap<>();
		List<Integer> medidas = new ArrayList<>();
		List<Integer> recusados = new ArrayList<>();
		List<Double> trilhas = new ArrayList<>();
		int vilas = 0;
		for (Mundo w : MUNDOS) {
			for (Povoado c : w.cidades()) {
				if (!w.pistas().sorteada(c)) {
					continue;
				}
				if (!w.pistas().elegivel(c)) {
					metropolesComAeroporto++;
					assertTrue(c.tipo() == Tipo.METROPOLE && w.aeroportos().sitio(c) != null, "só a metrópole com aeroporto não é elegível: " + c);
					continue;
				}
				sorteadas++;
				Sitio s = w.pistas().sitio(c);
				if (s == null) {
					continue;
				}
				achadas++;
				vilas += c.tipo() == Tipo.VILA ? 1 : 0;
				folgas.merge(s.folga(), 1, Integer::sum);
				comprimentos.merge(s.comprimento(), 1, Integer::sum);
				medidas.add(s.medidas());
				recusados.add(s.recusados());
				double[] t = s.trilhas().get(0);
				trilhas.add(Math.hypot(t[2] - t[0], t[3] - t[1]));
			}
		}
		Collections.sort(medidas);
		Collections.sort(recusados);
		Collections.sort(trilhas);
		System.out.printf(Locale.ROOT, "[medida] o sítio: %d de %d cidades sorteadas e elegíveis acharam lugar (%.0f%%; %d vilas), %d metrópoles com aeroporto"
				+ " sorteadas ficam de fora; as folgas %s; os comprimentos %s%n", achadas, sorteadas, 100.0 * achadas / sorteadas, vilas,
				metropolesComAeroporto, folgas, comprimentos);
		System.out.printf(Locale.ROOT, "[medida] o custo: as medidas do chão cru por pista p50 %d, p90 %d, a maior %d; os candidatos recusados p50 %d, p90 %d;"
				+ " a primeira trilha p10 %.0f, p50 %.0f, p90 %.0f blocos%n", medidas.get(medidas.size() / 2), medidas.get(medidas.size() * 9 / 10),
				medidas.get(medidas.size() - 1), recusados.get(recusados.size() / 2), recusados.get(recusados.size() * 9 / 10),
				trilhas.get(trilhas.size() / 10), trilhas.get(trilhas.size() / 2), trilhas.get(trilhas.size() * 9 / 10));
		// desde a decisão do dono (09/10/2026, a metade das chances), ~250 nos dois mundos (eram 513)
		assertTrue(sorteadas > 150, "cidades sorteadas: " + sorteadas);
		assertTrue(achadas >= 0.6 * sorteadas, "acharam lugar: " + achadas + " de " + sorteadas);
	}

	/**
	 * UMA EM CADA VINTE (a decisão do dono, 09/10/2026: "Menos pistas", docs/design/01-capitulo-1-ambientacao.md, "As pistas de terra e as
	 * quedas vistas pelo dono"): nos dois mundos, as pistas de terra ficam de 3,5% a 7,5% das cidades sem aeroporto (as vilas e as
	 * metrópoles sem o sítio do aeroporto; ~1 em cada 20; eram ~1 em cada 10). A prova, pelo sorteio do código (o dado, a chance e a
	 * elegibilidade do Pistas; o dado daqui é o do sorteada, conferido cidade a cidade): as cidades elegíveis com o dado abaixo das chances
	 * de antes (o dobro: 16% e 30%) são as sorteadas de antes; o sítio de uma cidade não lê os das outras, e elas acham lugar na fração
	 * medida aqui (as sorteadas de agora são uma amostra delas): as pistas de antes, estimadas assim, saem da faixa. A prova exata, com as
	 * chances de antes no Pistas (o sítio de cada uma buscado), foi à mão: doc 12, "Medido com as chances do dono".
	 */
	@Test
	void umaEmCadaVinteCidadesSemAeroporto() {
		int cidades = 0;
		int semAeroporto = 0;
		int pistas = 0;
		int sorteadasElegiveis = 0;
		int deAntesElegiveis = 0;
		StringBuilder porMundo = new StringBuilder();
		for (Mundo w : MUNDOS) {
			int doMundo = 0;
			for (Povoado c : w.cidades()) {
				cidades++;
				boolean comAeroporto = c.tipo() == Tipo.METROPOLE && w.aeroportos().sitio(c) != null;
				semAeroporto += comAeroporto ? 0 : 1;
				double dado = w.pistas().dado(Pistas.semente(c), 0, Pistas.C_TEM);
				assertEquals(dado < Pistas.chance(c), w.pistas().sorteada(c), "o dado daqui e o sorteio do código: " + c);
				boolean elegivel = w.pistas().elegivel(c);
				sorteadasElegiveis += elegivel && dado < Pistas.chance(c) ? 1 : 0;
				deAntesElegiveis += elegivel && dado < 2 * Pistas.chance(c) ? 1 : 0;
				Sitio s = w.pistas().sitio(c);
				if (s != null) {
					assertFalse(comAeroporto, "a pista de terra numa cidade com aeroporto: " + c);
					assertTrue(dado < Pistas.chance(c), "a pista sem o dado abaixo da chance: " + c);
					doMundo++;
				}
			}
			pistas += doMundo;
			porMundo.append(String.format(Locale.ROOT, "mundo %d: %d pistas de %d cidades; ", w.sal(), doMundo, w.cidades().size()));
		}
		double fracao = (double) pistas / semAeroporto;
		double achaLugar = (double) pistas / Math.max(1, sorteadasElegiveis);
		double deAntes = deAntesElegiveis * achaLugar / semAeroporto;
		System.out.printf(Locale.ROOT, "[medida] uma em cada vinte: %d pistas de terra em %d cidades sem aeroporto (%.1f%%: 1 em cada %.1f; de todas as %d cidades,"
				+ " %.1f%%), ~%.0f por mundo de 98 × 98 km; %s; as de antes (a prova): %d elegíveis com o dado abaixo das chances de antes, vezes os %.1f%% das"
				+ " sorteadas de agora que acham lugar (%d de %d), ~%.0f pistas, %.1f%% das cidades sem aeroporto%n", pistas, semAeroporto, 100 * fracao, 1 / fracao,
				cidades, 100.0 * pistas / cidades, (double) pistas / MUNDOS.size(), porMundo, deAntesElegiveis, 100 * achaLugar, pistas, sorteadasElegiveis,
				deAntesElegiveis * achaLugar, 100 * deAntes);
		assertTrue(fracao >= 0.035 && fracao <= 0.075, "as pistas em " + String.format(Locale.ROOT, "%.1f%%", 100 * fracao) + " das cidades sem aeroporto");
		// a prova, pelo sorteio do código: as pistas de antes (as chances de antes) saem da faixa
		assertFalse(deAntes >= 0.035 && deAntes <= 0.075, "as pistas de antes passariam: " + String.format(Locale.ROOT, "%.1f%%", 100 * deAntes));
	}

	// ============================================================================================ as folgas
	/**
	 * As FOLGAS de um sítio, medidas pelas colunas do núcleo (a cada 2 blocos e a borda inteira) contra os pontos de verdade: as rodovias,
	 * os trilhos e as reservas, as cidades (a própria a raio + 40, as outras a raio + 100), as ruínas, os vulcões (o centro e o proibido)
	 * e os aeroportos (o alcance e o acesso); o lote do hangar no núcleo e fora da faixa. E as trilhas: no máximo 260 (Pistas.TRILHA_MAXIMA),
	 * longe dos trilhos (30 + meia), das outras rodovias (16), fora das cidades (raio + 24), sem cruzar a rodovia da junção, a ponta a 4,5 do
	 * eixo dela.
	 */
	static List<String> folgas(Mundo w, Sitio s) {
		List<String> p = new ArrayList<>();
		Povoados povo = w.ferrovias().povoados();
		Povoado c = s.cidade();
		int[] cx = s.caixa();
		List<int[]> colunas = new ArrayList<>();
		for (int x = cx[0]; x <= cx[2]; x++) {
			for (int z = cx[1]; z <= cx[3]; z++) {
				if (s.noNucleo(x, z) && ((x & 1) == 0 && (z & 1) == 0 || !s.noNucleo(x + 1, z) || !s.noNucleo(x - 1, z) || !s.noNucleo(x, z + 1)
						|| !s.noNucleo(x, z - 1))) {
					colunas.add(new int[] {x, z});
				}
			}
		}
		int r = Pistas.ALCANCE + 200;
		List<Trecho> rodovias = povo.trechosPerto(c.x() - r, c.z() - r, c.x() + r, c.z() + r, 0);
		List<Trilho> trilhos = w.ferrovias().trilhosPerto(c.x() - r, c.z() - r, c.x() + r, c.z() + r, 0);
		List<Terminais.Reserva> reservas = w.ferrovias().reservasPerto(c.x() - r, c.z() - r, c.x() + r, c.z() + r, 0);
		List<Povoado> cidades = povo.nosPerto(c.x(), c.z(), 2);
		List<Aeroportos.Sitio> aeroportos = w.aeroportos().sitiosPerto(c.x() - r, c.z() - r, c.x() + r, c.z() + r, 200, true);
		List<double[]> vulcoes = FerroviasTest.vulcoes(w.sal()).centros(c.x() - r - 700, c.z() - r - 700, c.x() + r + 700, c.z() + r + 700);
		double[] menor = new double[8];
		java.util.Arrays.fill(menor, Double.MAX_VALUE);
		for (int[] k : colunas) {
			double px = k[0] + 0.5;
			double pz = k[1] + 0.5;
			for (Trecho t : rodovias) {
				if (Math.abs(t.xs()[0] - px) > 5000 && Math.abs(t.xs()[t.xs().length - 1] - px) > 5000) {
					continue;
				}
				for (int i = 0; i < t.xs().length; i++) {
					menor[0] = Math.min(menor[0], Math.hypot(t.xs()[i] - px, t.zs()[i] - pz));
				}
			}
			for (Trilho t : trilhos) {
				for (int i = 0; i < t.trecho().xs().length; i++) {
					menor[1] = Math.min(menor[1], Math.hypot(t.trecho().xs()[i] - px, t.trecho().zs()[i] - pz) - Math.max(t.meiaEsquerda(), t.meiaDireita()));
				}
			}
			for (Terminais.Reserva q : reservas) {
				menor[2] = Math.min(menor[2], q.distancia(px, pz));
			}
			for (Povoado o : cidades) {
				double d = o.distancia(px, pz) - o.raio();
				if (o.equals(c)) {
					menor[3] = Math.min(menor[3], d);
				} else {
					menor[4] = Math.min(menor[4], d);
				}
			}
			for (double[] v : vulcoes) {
				menor[5] = Math.min(menor[5], Math.hypot(v[0] - px, v[1] - pz));
			}
			if (povo.proibido(k[0], k[1])) {
				p.add(s + ": a coluna (" + k[0] + ", " + k[1] + ") no proibido");
			}
			for (Aeroportos.Sitio a : aeroportos) {
				menor[6] = Math.min(menor[6], Aeroportos.distancia(a.alcance(), px, pz));
				Trecho t = a.acesso();
				for (int i = 0; i < t.xs().length; i++) {
					menor[7] = Math.min(menor[7], Math.hypot(t.xs()[i] - px, t.zs()[i] - pz));
				}
			}
		}
		String[] nomes = {"rodovia", "trilho", "reserva", "a própria cidade", "outra cidade", "vulcão", "aeroporto", "acesso do aeroporto"};
		double[] limites = {Pistas.LONGE_DA_RODOVIA, Pistas.LONGE_DO_TRILHO, Pistas.LONGE_DA_RESERVA, Pistas.FOLGAS[0], Pistas.LONGE_DO_POVOADO,
				Pistas.LONGE_DO_VULCAO, Pistas.LONGE_DO_AEROPORTO - 2, Pistas.LONGE_DO_ACESSO};
		for (int i = 0; i < nomes.length; i++) {
			if (menor[i] < limites[i] - 1) {
				p.add(String.format(Locale.ROOT, "%s: o núcleo a %.1f de %s (o limite: %.0f)", s, menor[i], nomes[i], limites[i]));
			}
		}
		int cel = Povoados.CELULA_RUINA;
		for (int rx = Math.floorDiv(cx[0], cel) - 1; rx <= Math.floorDiv(cx[2], cel) + 1; rx++) {
			for (int rz = Math.floorDiv(cx[1], cel) - 1; rz <= Math.floorDiv(cx[3], cel) + 1; rz++) {
				Povoado ruina = povo.ruinaDaCelula(rx, rz);
				if (ruina == null) {
					continue;
				}
				for (int[] k : colunas) {
					if (ruina.distancia(k[0] + 0.5, k[1] + 0.5) < ruina.raio() + Pistas.LONGE_DA_RUINA - 1) {
						p.add(s + ": o núcleo encosta numa ruína em (" + ruina.x() + ", " + ruina.z() + ")");
						break;
					}
				}
			}
		}
		// o lote: no núcleo, fora da faixa
		int[] l = s.lote();
		for (int x = l[0]; x <= l[2]; x++) {
			for (int z = l[1]; z <= l[3]; z++) {
				if (!s.noNucleo(x, z) || s.naFaixa(x, z)) {
					p.add(s + ": o lote na coluna (" + x + ", " + z + ") fora do núcleo ou na faixa");
				}
			}
		}
		// as trilhas
		for (double[] t : s.trilhas()) {
			double comprimento = Math.hypot(t[2] - t[0], t[3] - t[1]);
			if (comprimento > Pistas.TRILHA_MAXIMA + 1e-6) {
				p.add(String.format(Locale.ROOT, "%s: a trilha de %.0f", s, comprimento));
			}
			Trecho daJuncao = null;
			double perto = Double.MAX_VALUE;
			for (Trecho q : rodovias) {
				for (int i = 0; i < q.xs().length; i++) {
					double d = Math.hypot(q.xs()[i] - t[2], q.zs()[i] - t[3]);
					if (d < perto) {
						perto = d;
						daJuncao = q;
					}
				}
			}
			if (daJuncao == null || Math.abs(Math.abs(Povoados.posicao(daJuncao, t[2], t[3]).lado()) - Povoados.Via.RODOVIA.borda) > 0.05) {
				p.add(s + ": a junção da trilha fora da beira da rodovia");
			}
			int n = (int) Math.ceil(comprimento);
			for (int i = 0; i <= n; i++) {
				double x = t[0] + (t[2] - t[0]) * i / n;
				double z = t[1] + (t[3] - t[1]) * i / n;
				for (Trilho q : trilhos) {
					for (int j = 0; j < q.trecho().xs().length; j++) {
						if (Math.hypot(q.trecho().xs()[j] - x, q.trecho().zs()[j] - z) < Pistas.TRILHA_LONGE_DO_TRILHO + Math.max(q.meiaEsquerda(), q.meiaDireita()) - 1) {
							p.add(s + ": a trilha encosta num trilho");
							i = n + 1;
							break;
						}
					}
				}
				for (Povoado o : cidades) {
					if (o.distancia(x, z) < o.raio() + Pistas.TRILHA_LONGE_DO_POVOADO - 1) {
						p.add(s + ": a trilha entra na cidade " + o);
						i = n + 1;
						break;
					}
				}
				for (Trecho q : rodovias) {
					if (q == daJuncao) {
						continue;
					}
					for (int j = 0; j < q.xs().length; j++) {
						if (Math.hypot(q.xs()[j] - x, q.zs()[j] - z) < Pistas.TRILHA_LONGE_DA_RODOVIA - 2) {
							p.add(s + ": a trilha encosta numa outra rodovia");
							i = n + 1;
							break;
						}
					}
				}
			}
			for (int j = 0; daJuncao != null && j + 1 < daJuncao.xs().length; j++) {
				if (Ferrovias.corte(t[0], t[1], t[2], t[3], daJuncao.xs()[j], daJuncao.zs()[j], daJuncao.xs()[j + 1], daJuncao.zs()[j + 1]) != null) {
					p.add(s + ": a trilha cruza a rodovia da junção");
				}
			}
		}
		if (s.trilhas().isEmpty()) {
			p.add(s + ": sem trilha");
		}
		return p;
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		List<String> p = new ArrayList<>();
		int n = 0;
		for (Mundo w : MUNDOS) {
			for (Sitio s : w.sitios()) {
				p.addAll(folgas(w, s));
				n++;
			}
		}
		assertTrue(p.isEmpty(), p.size() + " problemas em " + n + " pistas; os primeiros: " + p.subList(0, Math.min(10, p.size())));
		System.out.printf(Locale.ROOT, "[medida] as folgas: %d pistas, medidas pelas colunas do núcleo e pelos pontos das trilhas, nenhuma violada%n", n);
		// a prova: a mesma pista empurrada 150 blocos para o centro da cidade dela (a folga da própria cidade e a trilha reprovam)
		Mundo w = MUNDOS.get(0);
		Sitio s = w.sitios().get(0);
		double dx = s.cidade().x() - s.cx();
		double dz = s.cidade().z() - s.cz();
		double d = Math.hypot(dx, dz);
		Sitio torto = Pistas.montar(s.cidade(), s.cx() + dx / d * 150, s.cz() + dz / d * 150, s.angulo(), s.lado(), s.comprimento(), s.meia(), s.uPatio(),
				s.larguraDoPatio(), s.fundoDoPatio(), new int[] {14, 12}, s.ladoDoHangar(), s.arranjo(), s.trilhas(), s.altura(), s.folga(), 0, 0,
				s.semente());
		assertFalse(folgas(w, torto).isEmpty(), "a prova: a pista dentro da folga da cidade passaria");
	}

	// =============================================================================================== o chão
	/**
	 * O CHÃO de um sítio nas medidas da busca: a maior e a menor medida diferem até o DESNIVEL, e H fica entre elas. Devolve os problemas;
	 * 'maior' recebe a maior diferença.
	 */
	static List<String> chaoNasMedidas(Sitio s, int[] maior) {
		List<String> p = new ArrayList<>();
		int[] faixa = medidas(s);
		maior[0] = Math.max(maior[0], faixa[1] - faixa[0]);
		if (faixa[1] - faixa[0] > Pistas.DESNIVEL || s.altura() < faixa[0] || s.altura() > faixa[1]) {
			p.add(s + ": as medidas de " + faixa[0] + " a " + faixa[1] + " (H " + s.altura() + ")");
		}
		return p;
	}

	@Test
	void oChaoEPlanoNasMedidasEPerto() {
		List<Integer> desvios = new ArrayList<>();
		List<String> p = new ArrayList<>();
		int[] maiorNasMedidas = {0};
		for (Mundo w : MUNDOS) {
			for (Sitio s : w.sitios()) {
				p.addAll(chaoNasMedidas(s, maiorNasMedidas));
				int[] c = s.caixa();
				for (int x = c[0]; x <= c[2]; x += 4) {
					for (int z = c[1]; z <= c[3]; z += 4) {
						if (s.noNucleo(x, z)) {
							desvios.add(Math.abs(RelevoDeMentira.chao(x, z) - s.altura()));
						}
					}
				}
			}
		}
		Collections.sort(desvios);
		double media = desvios.stream().mapToInt(Integer::intValue).average().orElse(0);
		System.out.printf(Locale.ROOT, "[medida] o chão: nas medidas da busca, a maior diferença %d (o DESNIVEL %d); no núcleo inteiro (a cada 4), o chão cru"
				+ " a |%.1f| de H em média, p90 %d, o maior %d (o corte ou o aterro)%n", maiorNasMedidas[0], Pistas.DESNIVEL, media,
				desvios.get(desvios.size() * 9 / 10), desvios.get(desvios.size() - 1));
		assertTrue(p.isEmpty(), p.size() + " problemas; os primeiros: " + p.subList(0, Math.min(10, p.size())));
		// a prova: a mesma conferência, no mesmo sítio montado com H 20 acima, reprova
		Sitio s = MUNDOS.get(0).sitios().get(0);
		Sitio alto = Pistas.montar(s.cidade(), s.cx(), s.cz(), s.angulo(), s.lado(), s.comprimento(), s.meia(), s.uPatio(), s.larguraDoPatio(),
				s.fundoDoPatio(), new int[] {14, 12}, s.ladoDoHangar(), s.arranjo(), s.trilhas(), s.altura() + 20, s.folga(), s.recusados(), s.medidas(),
				s.semente());
		assertFalse(chaoNasMedidas(alto, new int[1]).isEmpty(), "a prova do chão: H 20 acima das medidas passaria");
	}

	/** {a menor, a maior} das medidas do chão cru nos mesmos pontos da busca (a faixa a cada GRADE_DO_CHAO, o pátio, o lote). */
	static int[] medidas(Sitio s) {
		List<double[]> pontos = new ArrayList<>();
		double mf = s.meioDaFaixa();
		double hf = s.meiaDaFaixa();
		double[] pa = s.patio();
		int n = (int) Math.ceil(2 * mf / Pistas.GRADE_DO_CHAO);
		for (int i = 0; i <= n; i++) {
			for (double v : new double[] {-hf, 0, hf}) {
				pontos.add(s.noMundo(-mf + 2 * mf * i / n, v));
			}
		}
		pontos.add(s.noMundo(s.uPatio(), (pa[2] + pa[3]) / 2));
		pontos.add(s.noMundo(pa[0], pa[3]));
		pontos.add(s.noMundo(pa[1], pa[3]));
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (double[] q : pontos) {
			int y = RelevoDeMentira.chao((int) Math.floor(q[0]), (int) Math.floor(q[1]));
			menor = Math.min(menor, y);
			maior = Math.max(maior, y);
		}
		return new int[] {menor, maior};
	}

	// ======================================================================================== a ordem e os canais
	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		Mundo w = MUNDOS.get(0);
		List<Povoado> cidades = new ArrayList<>(w.cidades());
		Collections.shuffle(cidades, new Random(5));
		Ferrovias f = FerroviasTest.ferrovias(w.sal());
		Pistas outra = new Pistas(f.povoados(), f, new Aeroportos(f.povoados(), f, FerroviasTest.vulcoes(w.sal())), FerroviasTest.vulcoes(w.sal()),
				RelevoDeMentira::chao);
		Map<Long, String> antes = new LinkedHashMap<>();
		for (Sitio s : w.sitios()) {
			antes.put(s.cidade().semente(), s.assinatura());
		}
		int iguais = 0;
		for (Povoado c : cidades) {
			Sitio s = outra.sitio(c);
			assertEquals(antes.get(c.semente()), s == null ? null : s.assinatura(), "a cidade " + c);
			iguais += s == null ? 0 : 1;
		}
		assertEquals(w.sitios().size(), iguais);
		System.out.printf(Locale.ROOT, "[medida] a ordem: %d pistas iguais com as cidades pedidas em outra ordem, numa instância nova%n", iguais);
		// a prova: a assinatura vê o lado do pátio trocado
		Sitio s = w.sitios().get(0);
		Sitio trocado = Pistas.montar(s.cidade(), s.cx(), s.cz(), s.angulo(), -s.lado(), s.comprimento(), s.meia(), s.uPatio(), s.larguraDoPatio(),
				s.fundoDoPatio(), new int[] {14, 12}, s.ladoDoHangar(), s.arranjo(), s.trilhas(), s.altura(), s.folga(), s.recusados(), s.medidas(),
				s.semente());
		assertFalse(trocado.assinatura().equals(s.assinatura()));
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> pares = new HashSet<>();
		Set<Long> canais = new HashSet<>();
		for (long[] p : Pistas.CANAIS) {
			assertTrue(p[1] >= 1400 && p[1] <= 1449, "canal fora da faixa das pistas: " + p[1]);
			assertTrue(pares.add(p[0] + "/" + p[1]), "par repetido: " + p[1]);
			assertTrue(canais.add(p[1]), "canal repetido: " + p[1]);
		}
		for (long[] p : Aeroportos.CANAIS) {
			assertFalse(canais.contains(p[1]), "canal do aeroporto nas pistas: " + p[1]);
		}
		for (long[] p : Ferrovias.CANAIS) {
			assertFalse(canais.contains(p[1]), "canal da ferrovia nas pistas: " + p[1]);
		}
		assertEquals(23, Pistas.CANAIS.length);
		assertTrue(Pistas.SAL_PISTA != Aeroportos.SAL_AEROPORTO);
	}
}
