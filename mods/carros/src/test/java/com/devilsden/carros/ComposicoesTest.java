package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.NaFerrovia.Cena;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.FerroviaNoChao;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.terra.vulcao.Vulcoes;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS TRENS E O MAQUINÁRIO NO MUNDO (M4A1b, parte 2: Composicoes, Sanfona, Maquinas, Trens): em mundos de teste (os povoados com
 * os vulcões, a malha, o perfil e a planta do terminal de verdade, num chão ondulado de mentira), confere o contrato da tarefa e
 * imprime as medidas ([medida], em docs/arquitetura/09-os-carros.md e 10-a-ferrovia.md):
 * - as contagens de cada lugar são as da planta do terminal (os trens e os maquinários soltos), exatas;
 * - as rodas dos trens nos trilhos ficam no topo do trilho que a construção põe (o PlanoDaFerrovia, o dono da coluna), a até
 *   1 px, em cima de um trilho inteiro;
 * - nenhum veículo encosta noutro, nem nos lotes (menos as máquinas, que são deles), nem nos caminhões das docas; a sanfona fica
 *   na faixa dela; nada na ponte, no túnel, na zona de uma passagem nem numa rodovia (ou rua do terminal);
 * - a ordem dos chunks não muda nada; os contêineres ficam no piso da plataforma; o giro dos truques na curva (o canto); a
 *   garra do reach stacker é a do modelo.
 */
class ComposicoesTest {
	private static final long[] SAIS = {11, 22, 33, 44, 55};
	/** A área de cada mundo: CELULAS × CELULAS quadrados de metrópole (98 × 98 km, os mundos do PlantaDoTerminalTest). */
	private static final int CELULAS = 16;
	private static final List<Rodovias> MUNDOS = new ArrayList<>();
	private static final List<List<Visto>> VISTOS = new ArrayList<>();
	private static double segundos;

	/** Um lugar de um mundo: a planta do terminal e os veículos dele. */
	private record Visto(PlantaDoTerminal planta, List<NaFerrovia> veiculos, int trocas, int encurtadas, int[] falhas) {
	}

	/** O chão de mentira (o do MundoDaFerrovia das Ruínas): as ondas largas e a de ~60 blocos, de ±3. */
	static int chao(int x, int z) {
		return 64 + (int) Math.round(4 * Math.sin(x / 700.0) + 3 * Math.cos(z / 900.0) + 3 * Math.sin(x / 61.0 + 0.7) * Math.cos(z / 83.0));
	}

	/**
	 * O chão com as valas: a cada 640 blocos em x e em z, uma vala de 40 de largura e 5 de fundo (mais estreita que a média do
	 * perfil: a linha passa por cima num aterro, e o vagão que sai dali rola até o pé dele).
	 */
	static int comValas(int x, int z) {
		boolean vala = Math.floorMod(x, 640) < 40 || Math.floorMod(z, 640) < 40;
		return chao(x, z) - (vala ? 5 : 0);
	}

	/**
	 * Um mundo de teste como o do jogo (Rodovias.de): os povoados com os vulcões (o sal dos povoados sai do dos vulcões), a malha
	 * que desvia deles e o Rodovias de verdade; o último mundo com as valas. O piso do bioma é o comum (o Piso é das Ruínas, do
	 * pacote delas: um Proxy da interface pública devolve a constante).
	 */
	static Rodovias mundo(long sal) {
		Povoados pv = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		return new Rodovias(pv, sal == SAIS[SAIS.length - 1] ? ComposicoesTest::comValas : ComposicoesTest::chao, vulcoes, (x, z) -> PESOS);
	}

	/**
	 * Os pesos dos estilos de prédio (os Piso.estilos do bioma, direto: o Piso é do pacote das Ruínas e carregá-lo pede o registro
	 * do Minecraft). Desde a terraplenagem do terminal (07/10/2026, a revisão), a planta do terminal lê o nó E da planta da
	 * metrópole (a rua da cidade decide a frente), e a planta da metrópole lê os estilos.
	 */
	private static final double[] PESOS = {0.35, 0.3, 0.2, 0.15};

	/**
	 * Solta os mundos e os vistos no fim (a classe fica carregada até o fim dos testes do mod: ⛑ 08/10/2026, a integração do M4A2, os 5
	 * mundos e as plantas dos terminais seguravam ~350 MB até o fim, e os testes dos aviões que vêm depois caíam sem memória).
	 */
	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		VISTOS.clear();
		Composicoes.esquecer();
	}

	@BeforeAll
	static void medir() {
		long inicio = System.nanoTime();
		for (long sal : SAIS) {
			Rodovias r = mundo(sal);
			List<Visto> vistos = new ArrayList<>();
			for (int cx = 0; cx < CELULAS; cx++) {
				for (int cz = 0; cz < CELULAS; cz++) {
					Povoado m = r.povoados().metropoleDaCelula(cx, cz);
					PlantaDoTerminal p = m == null ? null : r.plantaDoTerminal(m);
					if (p != null) {
						Composicoes.Lugar l = Composicoes.conta(r, p);
						vistos.add(new Visto(p, List.copyOf(l.veiculos), l.trocas, l.encurtadas, l.falhas.clone()));
					}
				}
			}
			MUNDOS.add(r);
			VISTOS.add(vistos);
		}
		segundos = (System.nanoTime() - inicio) / 1e9;
	}

	private static List<Visto> todos() {
		List<Visto> saida = new ArrayList<>();
		VISTOS.forEach(saida::addAll);
		return saida;
	}

	/** Os veículos de cada grupo (a composição ou a máquina), na ordem. */
	private static Map<Integer, List<NaFerrovia>> grupos(List<NaFerrovia> vs) {
		Map<Integer, List<NaFerrovia>> g = new TreeMap<>();
		for (NaFerrovia v : vs) {
			g.computeIfAbsent(v.grupo(), k -> new ArrayList<>()).add(v);
		}
		return g;
	}

	/** O contêiner em cima da plataforma (o carregado, que fica em cima de outro de propósito). */
	private static boolean carregado(NaFerrovia v) {
		return v.emCima();
	}

	// ======================================================================================== as contagens
	@Test
	void asContagensDeCadaLugarSaoAsDoTerminal() {
		int lugares = 0;
		int galpoes = 0;
		int trens = 0;
		int maquinas = 0;
		int veiculos = 0;
		int descarrilados = 0;
		Map<Cena, Integer> porCena = new TreeMap<>();
		Map<TipoDeCarro, Integer> porTipo = new TreeMap<>();
		int[] porTamanho = new int[20];
		int trocas = 0;
		int encurtadas = 0;
		int[] falhas = new int[4];
		for (Visto v : todos()) {
			lugares++;
			trocas += v.trocas();
			encurtadas += v.encurtadas();
			for (int i = 0; i < 4; i++) {
				falhas[i] += v.falhas()[i];
			}
			galpoes += v.planta().galpoes();
			Map<Integer, List<NaFerrovia>> g = grupos(v.veiculos());
			int t = 0;
			int m = 0;
			for (List<NaFerrovia> grupo : g.values()) {
				Cena c = grupo.get(0).cena();
				for (NaFerrovia x : grupo) {
					assertEquals(c, x.cena(), "um grupo, uma cena");
				}
				porCena.merge(c, 1, Integer::sum);
				if (c.trem()) {
					t++;
					descarrilados += c.descarrilado() ? 1 : 0;
					int n = 0;
					for (NaFerrovia x : grupo) {
						n += x.carro().tipo().categoria == TipoDeCarro.Categoria.TREM ? 1 : 0;
					}
					porTamanho[Math.min(19, n)]++;
				} else {
					m++;
				}
			}
			assertEquals(v.planta().trens(), t, "os trens do lugar são os da planta do terminal");
			assertEquals(v.planta().maquinasSoltas(), m, "os maquinários soltos do lugar são os da planta (o pórtico já é blocos)");
			trens += t;
			maquinas += m;
			veiculos += v.veiculos().size();
			v.veiculos().forEach(x -> porTipo.merge(x.carro().tipo(), 1, Integer::sum));
		}
		double km = CELULAS * Povoados.CELULA_METROPOLE / 1000.0;
		System.out.printf(Locale.ROOT, "[medida] %d mundos de %.0f x %.0f km: %d lugares, %d galpões, %d trens (%.3f por galpão), %d máquinas soltas, %d veículos; %.1f s%n",
				SAIS.length, km, km, lugares, galpoes, trens, (double) trens / Math.max(1, galpoes), maquinas, veiculos, segundos);
		System.out.printf(Locale.ROOT, "[medida] cenas %s; descarrilados %d de %d trens (%.0f%%)%n", porCena, descarrilados, trens,
				100.0 * descarrilados / Math.max(1, trens));
		System.out.printf(Locale.ROOT, "[medida] tipos %s%n", porTipo);
		StringBuilder tamanhos = new StringBuilder();
		for (int i = 0; i < porTamanho.length; i++) {
			if (porTamanho[i] > 0) {
				tamanhos.append(i).append(": ").append(porTamanho[i]).append("  ");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] veículos de trilho por trem: %s; %d trocas de cena (o sorteado não coube: a sanfona sem lugar %d, a cabeça dela %d, o da linha sem lugar %d, a garganta %d), %d composições encurtadas%n",
				tamanhos, trocas, falhas[0], falhas[1], falhas[2], falhas[3], encurtadas);
		assertTrue(trens > 20 && maquinas > 20, "o teste precisa de trens e máquinas: " + trens + ", " + maquinas);
		assertTrue(descarrilados > 0.3 * trens && descarrilados < 0.7 * trens, "muitas vezes descarrilados: " + descarrilados + " de " + trens);
		assertTrue(porCena.getOrDefault(Cena.SANFONA, 0) > 0 && porCena.getOrDefault(Cena.DESCARRILADO, 0) > 0 && porCena.getOrDefault(Cena.PARADO, 0) > 0,
				"as cenas: " + porCena);
	}

	// ======================================================================================= as rodas
	/** O plano do chunk (a construção, pela conta), guardado pelo chunk. */
	private static PlanoDaFerrovia.Plano plano(Rodovias r, Map<Long, PlanoDaFerrovia.Plano> planos, int x, int z) {
		int x0 = Math.floorDiv(x, 16) * 16;
		int z0 = Math.floorDiv(z, 16) * 16;
		return planos.computeIfAbsent(Desenho.chave(x0, z0), k -> PlanoDaFerrovia.doChunk(r.ferroviaNoChao(), x0, z0,
				PlanoDaFerrovia.rodovias(r.povoados(), r.greide(), x0, z0)));
	}

	/**
	 * As duas colunas donas (do trilho da via) de estação mais perto de s, no plano da construção (o pivô no meio de duas: o
	 * trilho de uma acaba onde começa o da outra, na mesma altura: a via contínua).
	 */
	private static List<PlanoDaFerrovia.Coluna> donasPerto(Rodovias r, Map<Long, PlanoDaFerrovia.Plano> planos, Trilho via, double s) {
		double[] p = Povoados.pontoNaEstacao(via.trecho(), s);
		int bx = (int) Math.floor(p[0]);
		int bz = (int) Math.floor(p[1]);
		List<PlanoDaFerrovia.Coluna> donas = new ArrayList<>();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (PlanoDaFerrovia.Coluna c : plano(r, planos, bx + dx, bz + dz).colunas()) {
					if (c.x() == bx + dx && c.z() == bz + dz && c.dono() && c.trilho() == via.semente()) {
						donas.add(c);
					}
				}
			}
		}
		donas.sort((a, b) -> Double.compare(Math.abs(a.estacao() - s), Math.abs(b.estacao() - s)));
		return donas.subList(0, Math.min(2, donas.size()));
	}

	@Test
	void asRodasFicamNoTopoDoTrilhoDaConstrucao() {
		int pivos = 0;
		int rodas = 0;
		double maior = 0;
		double maiorRoda = 0;
		double foraDoEixo = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Map<Long, PlanoDaFerrovia.Plano> planos = new HashMap<>();
			for (Visto v : VISTOS.get(w)) {
				for (NaFerrovia x : v.veiculos()) {
					if (!x.noTrilho()) {
						continue;
					}
					TipoDeCarro t = x.carro().tipo();
					double b = t.truque / 16.0;
					for (int k = 0; k < 2; k++) {
						// o pivô do truque k (o da frente em −z) e a estação dele na via
						double[] pivo = Trens.noMundo(x.carro(), 0, 0, k == 0 ? -b : b);
						double s = x.estacao() + (k == 0 ? 1 : -1) * x.sentido() * b;
						List<PlanoDaFerrovia.Coluna> donas = donasPerto(r, planos, x.via(), s);
						assertFalse(donas.isEmpty(), t + ": a coluna dona debaixo do truque");
						double dif = Double.MAX_VALUE;
						assertEquals(PlanoDaFerrovia.Estado.INTEIRA, donas.get(0).estado(), t + ": o trilho inteiro debaixo do pivô (" + donas.get(0) + ")");
						for (PlanoDaFerrovia.Coluna dona : donas) {
							if (dona.estado() != PlanoDaFerrovia.Estado.INTEIRA) {
								continue;
							}
							double topo = topoDoTrilhoNoModelo(dona, pivo[0], pivo[2]);
							if (!Double.isNaN(topo)) {
								dif = Math.min(dif, Math.abs(topo - pivo[1]));
							}
						}
						assertTrue(dif <= 1 / 16.0 + 1e-6, t + " " + x.cena() + ": a roda no topo do trilho (" + dif * 16 + " px)");
						maior = Math.max(maior, dif * 16);
						// as rodas do truque (os eixos dele, Trens.eixosDoTruque, nos dois trilhos), com o giro e a inclinação do truque
						// (o Mecanismo: ele segue o trilho debaixo dos eixos): a via contínua não tem degrau, e a roda fica a menos de 1
						// px do trilho do modelo debaixo dela
						for (double eixo : Trens.eixosDoTruque(t)) {
							for (double lado : new double[] {-GeometriaDoTrilho.MEIA_BITOLA, GeometriaDoTrilho.MEIA_BITOLA}) {
								double[] roda = Trens.noTruque(x.carro(), x.mecanismo(), k, lado, -t.raioDaRoda, eixo);
								Posicao qr = Trens.posicao(x.via().trecho(), roda[0], roda[2]);
								double difRoda = Double.MAX_VALUE;
								for (PlanoDaFerrovia.Coluna dona : donasPerto(r, planos, x.via(), qr.estacao())) {
									if (dona.estado() != PlanoDaFerrovia.Estado.INTEIRA) {
										continue;
									}
									double topo = topoDoTrilhoNoModelo(dona, roda[0], roda[2]);
									if (!Double.isNaN(topo)) {
										difRoda = Math.min(difRoda, Math.abs(topo - roda[1]));
									}
								}
								if (difRoda < Double.MAX_VALUE) {
									assertTrue(difRoda <= 1 / 16.0 + 1e-6, t + " " + x.cena() + ": a roda fora do trilho (" + difRoda * 16 + " px)");
									maiorRoda = Math.max(maiorRoda, difRoda * 16);
									rodas++;
								}
							}
						}
						Posicao q = Trens.posicao(x.via().trecho(), pivo[0], pivo[2]);
						foraDoEixo = Math.max(foraDoEixo, Math.abs(q.lado()));
						assertTrue(Math.abs(q.lado()) < 0.2, t + ": o pivô no eixo da via (" + q.lado() + ")");
						pivos++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pivôs de truque nos trilhos: a maior diferença até o topo do trilho do modelo (a via contínua), %.2f px; "
				+ "%d rodas, a maior diferença %.2f px; o maior afastamento do eixo, %.3f%n", pivos, maior, rodas, maiorRoda, foraDoEixo);
		assertTrue(pivos > 200 && rodas > 3 * pivos, pivos + " pivôs, " + rodas + " rodas");
		assertTrue(maiorRoda <= 1 + 1e-6, "a roda fora do trilho: " + maiorRoda);
	}

	/**
	 * O topo do trilho (blocos) que o modelo do dono desenha acima do ponto (x, z) do mundo: o plano da via ali (a laje que
	 * cobre o ponto, com a subida: GeometriaDoTrilho, o que o cliente desenha; na curva, mais os 0,2 px que a laje desce) mais o
	 * TOPO_DO_TRILHO; NaN se o ponto fica fora do passo dele.
	 */
	static double topoDoTrilhoNoModelo(PlanoDaFerrovia.Coluna dona, double x, double z) {
		double lx = 16 * (x - dona.x()), lz = 16 * (z - dona.z());
		boolean curva = !com.devilsden.ruinas.estrada.FormasDoTrilho.eReta(dona.forma());
		for (GeometriaDoTrilho.Caixa c : GeometriaDoTrilho.doDono(dona.forma(), dona.nivel(), dona.rampa(), true, GeometriaDoTrilho.Variante.NORMAL)) {
			if (c.peca() != GeometriaDoTrilho.Peca.LAJE) {
				continue;
			}
			double ao = (lx - c.cx()) * c.ux() + (lz - c.cz()) * c.uz(), lado = -(lx - c.cx()) * c.uz() + (lz - c.cz()) * c.ux();
			if (Math.abs(ao) <= c.comprimento() / 2 + 1e-3 && Math.abs(lado) <= c.largura() / 2 + 1e-3) {
				return (16 * dona.y() + c.topoEm(lx, lz) + GeometriaDoTrilho.TOPO_DO_TRILHO + (curva ? GeometriaDoTrilho.ABAIXO_DA_LAJE_NA_CURVA : 0)) / 16.0;
			}
		}
		return Double.NaN;
	}

	// ==================================================================================== nada encosta
	@Test
	void nadaEncostaNemNosLotesNemNosCaminhoes() {
		int pares = 0;
		int vagas = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			for (Visto v : VISTOS.get(w)) {
				List<NaFerrovia> vs = v.veiculos();
				List<Caixa> caixas = new ArrayList<>();
				for (NaFerrovia x : vs) {
					caixas.add(Trens.caixa(x.carro()));
				}
				for (int i = 0; i < vs.size(); i++) {
					if (carregado(vs.get(i))) {
						continue;
					}
					for (int j = i + 1; j < vs.size(); j++) {
						if (carregado(vs.get(j))) {
							continue;
						}
						pares++;
						assertFalse(caixas.get(i).cruza(caixas.get(j), 0), vs.get(i).cena() + " " + vs.get(i).carro().tipo() + " encosta em "
								+ vs.get(j).cena() + " " + vs.get(j).carro().tipo());
					}
					// fora dos lotes do terminal (as máquinas são deles)
					Cena c = vs.get(i).cena();
					if (c != Cena.EMPILHADEIRA && c != Cena.REACH_STACKER) {
						for (Predio p : v.planta().predios()) {
							Caixa lote = new Caixa((p.x0() + p.x1() + 1) / 2.0, (p.z0() + p.z1() + 1) / 2.0, 1, 0, (p.x1() - p.x0() + 1) / 2.0,
									(p.z1() - p.z0() + 1) / 2.0);
							assertFalse(caixas.get(i).cruza(lote, 0), c + " " + vs.get(i).carro().tipo() + " num lote " + p.tipo());
						}
					}
				}
				// os caminhões das docas (Vagas) não encostam em nada da ferrovia
				for (Predio p : v.planta().predios()) {
					if (!Vagas.temCarros(p.tipo())) {
						continue;
					}
					for (Carro cm : Vagas.doPredio(p, () -> r.volume(p, v.planta().explosoes()))) {
						vagas++;
						Caixa cc = Trens.caixa(cm);
						for (int i = 0; i < vs.size(); i++) {
							assertFalse(cc.cruza(caixas.get(i), 0), "o caminhão da doca encosta em " + vs.get(i).cena() + " " + vs.get(i).carro().tipo());
						}
						// nem nas pilhas de contêineres da planta (blocos da Construcao, fora do Volume do lote)
						assertFalse(naPilha(cm, v.planta().pilhas()), "o carro da doca dentro de uma pilha: " + cm.tipo() + " em " + p.tipo());
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pares de veículos da ferrovia conferidos, nenhum encosta; %d carros das docas, nenhum neles nem "
				+ "nas pilhas%n", pares, vagas);
	}

	/** Algum bloco do veículo fica dentro de uma pilha de contêineres? */
	private static boolean naPilha(Carro c, List<PlantaDoTerminal.Pilha> pilhas) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			for (PlantaDoTerminal.Pilha ph : pilhas) {
				if (cel.x() >= ph.x0() && cel.x() <= ph.x1() && cel.z() >= ph.z0() && cel.z() <= ph.z1() && cel.y() >= ph.base()
						&& cel.y() < ph.base() + ph.altura()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Os carros das docas (Vagas, a Mistura.DOCA: caminhões ~70%) nos lotes do terminal, em muitos lotes sorteados (o armazém e o
	 * pátio de carga, os da fila e os da testa, nas quatro frentes): a maioria é caminhão nos dois tipos de lote, e nenhum entra
	 * numa pilha de contêineres. ⛑ 07/10/2026, a revisão: com as vagas do pátio de carga de 5 de fundo e as pilhas logo atrás, 5
	 * caminhões em 355 veículos (1,4%) e 4,9% dos veículos dentro de uma pilha.
	 */
	@Test
	void osCarrosDasDocasSaoCaminhoesEFicamForaDasPilhas() {
		SplittableRandom r = new SplittableRandom(17);
		Map<Predio.Tipo, int[]> contas = new TreeMap<>();
		int comVagasEPilhas = 0;
		for (int i = 0; i < 2000; i++) {
			Predio.Tipo tipo = i % 2 == 0 ? Predio.Tipo.ARMAZEM : Predio.Tipo.PATIO_DE_CARGA;
			int largura = tipo == Predio.Tipo.ARMAZEM ? 28 + r.nextInt(33) : r.nextBoolean() ? 8 + r.nextInt(13) : 24 + r.nextInt(13);
			// o pátio de carga da testa tem 17 de fundo (de s = −18 a −2); os da fila, de 24 a 32
			int fundo = tipo == Predio.Tipo.PATIO_DE_CARGA && r.nextInt(5) == 0 ? 17 : 24 + 2 * r.nextInt(5);
			Predio.Frente frente = Predio.Frente.values()[r.nextInt(4)];
			boolean troca = frente == Predio.Frente.LESTE || frente == Predio.Frente.OESTE;
			Predio p = new Predio(tipo, 100, 200, 100 + (troca ? fundo : largura) - 1, 200 + (troca ? largura : fundo) - 1,
					tipo == Predio.Tipo.ARMAZEM ? 1 : 0, 70, Predio.Estilo.CONCRETO, frente, 0.3 + 0.6 * r.nextDouble(), r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<PlantaDoTerminal.Pilha> pilhas = PlantaDoTerminal.pilhasDoLote(p, null);
			comVagasEPilhas += !pilhas.isEmpty() && v.contar(Peca.VAGA) > 0 ? 1 : 0;
			int[] c = contas.computeIfAbsent(tipo, k -> new int[2]);
			for (Carro cm : Vagas.sortear(p, v)) {
				c[0]++;
				c[1] += cm.tipo().categoria == TipoDeCarro.Categoria.CAMINHAO ? 1 : 0;
				assertFalse(naPilha(cm, pilhas), "o carro da doca dentro de uma pilha: " + cm.tipo() + " em " + p);
			}
		}
		StringBuilder linha = new StringBuilder();
		for (Map.Entry<Predio.Tipo, int[]> e : contas.entrySet()) {
			int[] c = e.getValue();
			linha.append(String.format(Locale.ROOT, "%s %d veículos, %.0f%% caminhões; ", e.getKey(), c[0], 100.0 * c[1] / Math.max(1, c[0])));
		}
		System.out.printf(Locale.ROOT, "[medida] os carros das docas em 2.000 lotes: %s%d pátios de carga com vagas e pilhas, nenhum carro nelas%n", linha,
				comVagasEPilhas);
		assertTrue(comVagasEPilhas > 20, "poucos pátios com vagas e pilhas: " + comVagasEPilhas);
		for (Map.Entry<Predio.Tipo, int[]> e : contas.entrySet()) {
			int[] c = e.getValue();
			assertTrue(c[0] > 200, "poucos carros no " + e.getKey() + ": " + c[0]);
			assertTrue(c[1] >= 0.5 * c[0], "no " + e.getKey() + ", só " + c[1] + " caminhões em " + c[0] + " veículos (a DOCA tem ~70%)");
		}
	}

	/** O trilho de linha mais perto de (x, z), ou null. */
	private static Trilho linhaPerto(Rodovias r, double x, double z) {
		Trilho melhor = null;
		double menor = Double.MAX_VALUE;
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		for (Trilho t : r.ferrovias().trilhosPerto(bx, bz, bx, bz, 24)) {
			if (t.papel() != Papel.LINHA) {
				continue;
			}
			Posicao q = Trens.posicao(t.trecho(), x, z);
			if (q != null && Math.abs(q.lado()) < menor) {
				menor = Math.abs(q.lado());
				melhor = t;
			}
		}
		return melhor;
	}

	@Test
	void aSanfonaFicaNaFaixaENadaFicaNaObraNaPassagemNemNaRodovia() {
		int naLinha = 0;
		int celulas = 0;
		double maiorAfastamento = 0;
		int sanfonas = 0;
		int fora = 0;
		int deLado = 0;
		int rolaram = 0;
		int truques = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			for (Visto v : VISTOS.get(w)) {
				Map<Integer, List<NaFerrovia>> g = grupos(v.veiculos());
				for (List<NaFerrovia> grupo : g.values()) {
					Cena c = grupo.get(0).cena();
					boolean daLinha = c == Cena.SANFONA || c == Cena.NA_LINHA;
					sanfonas += c == Cena.SANFONA ? 1 : 0;
					for (NaFerrovia x : grupo) {
						Carro carro = x.carro();
						Trilho linha = linhaPerto(r, carro.x(), carro.z());
						if (c == Cena.AUTO_DE_LINHA && linha != null) {
							daLinha = Math.abs(Trens.posicao(linha.trecho(), carro.x(), carro.z()).lado()) < 6;
						}
						if (daLinha) {
							assertNotNull(linha, c + ": a linha perto");
							naLinha++;
							ObrasDoTrilho o = r.ferroviaNoChao().obras(linha);
							for (double[] k : Trens.caixa(carro).cantos()) {
								Posicao q = Trens.posicao(linha.trecho(), k[0], k[1]);
								double s = q.estacao();
								maiorAfastamento = Math.max(maiorAfastamento, Math.abs(q.lado()));
								assertTrue(Math.abs(q.lado()) <= Composicoes.ROLOU + 1e-6, c + ": o canto a " + q.lado() + " do eixo");
								assertEquals(PerfilDoTrilho.Obra.LEITO, o.perfil().obra(s), c + ": só no leito");
								assertTrue(o.ponte(s) == null && o.tunel(s) == null, c + ": nem ponte nem túnel");
								for (ObrasDoTrilho.Zona z : o.zonas()) {
									assertTrue(Math.abs(s - z.sTrilho()) > z.zona() + 20, c + ": na zona da passagem " + z.tipo());
								}
							}
						}
						if (c == Cena.SANFONA && !x.noTrilho() && carro.tipo().categoria == TipoDeCarro.Categoria.TREM) {
							fora++;
							deLado += carro.postura() == Postura.Jeito.DE_LADO ? 1 : 0;
							rolaram += carro.postura() == Postura.Jeito.TOMBADO || carro.postura() == Postura.Jeito.CAPOTADO ? 1 : 0;
						}
						truques += carro.tipo() == TipoDeCarro.TRUQUE ? 1 : 0;
						// nada numa rodovia nem numa rua do terminal (as colunas do veículo fora da borda delas)
						List<Trecho> vias = new ArrayList<>(v.planta().ruas());
						int bx = (int) Math.floor(carro.x());
						int bz = (int) Math.floor(carro.z());
						vias.addAll(r.povoados().trechosPerto(bx - 16, bz - 16, bx + 16, bz + 16, 12));
						for (Pegada.Celula cel : Pegada.celulas(carro)) {
							celulas++;
							for (Trecho t : vias) {
								if (Povoados.indicesPerto(t, cel.x(), cel.z(), cel.x(), cel.z(), 12) == null) {
									continue;
								}
								Posicao q = Povoados.posicao(t, cel.x() + 0.5, cel.z() + 0.5);
								assertTrue(Math.abs(q.lado()) > t.via().borda, c + " " + carro.tipo() + ": na " + t.via() + " (a " + q.lado() + ")");
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d sanfonas: %d veículos fora do trilho (%d de lado, %d tombados ou capotados no pé do aterro), %d truques soltos; o canto mais longe a %.1f do eixo; %d veículos na linha conferidos; %d colunas fora das ruas%n",
				sanfonas, fora, deLado, rolaram, truques, maiorAfastamento, naLinha, celulas);
		assertTrue(sanfonas > 3 && fora > sanfonas, "as sanfonas: " + sanfonas + ", " + fora);
	}

	// ===================================================================================== o bloco do meio
	@Test
	void oBlocoDoMeioTemLugarAcimaDoQueOApoia() {
		// o Estacionar põe o bloco do meio do veículo da ferrovia na célula mais baixa livre da coluna do meio (ou na camada do
		// lastro): ela nunca apaga o trilho nem o cais. Aqui: a coluna do meio tem uma célula acima do bloco que não pode sair, o
		// do trilho (debaixo de quem está nos trilhos, e na coroa de qualquer trilho perto) e a laje do deque (a empilhadeira)
		int conferidos = 0;
		int naCoroa = 0;
		for (int w = 0; w < MUNDOS.size(); w++) {
			Rodovias r = MUNDOS.get(w);
			Map<Long, PlanoDaFerrovia.Plano> planosDoMeio = new HashMap<>();
			for (Visto v : VISTOS.get(w)) {
				for (NaFerrovia x : v.veiculos()) {
					Carro c = x.carro();
					int protegido = Integer.MIN_VALUE;
					if (x.noTrilho()) {
						protegido = (int) Math.floor(c.chao() - GeometriaDoTrilho.TOPO_DO_TRILHO / 16.0 + 1e-9);
					} else if (x.cena() == Cena.EMPILHADEIRA) {
						protegido = (int) Math.floor(c.chao() - 1e-9);
					}
					// a coluna do meio na coroa de um trilho: o bloco do trilho (ou o lastro cheio dele) no topo do lastro
					double mx = c.mestreX() + 0.5;
					double mz = c.mestreZ() + 0.5;
					for (Trilho t : r.ferrovias().trilhosPerto(c.mestreX(), c.mestreZ(), c.mestreX(), c.mestreZ(), 2)) {
						Posicao q = Trens.posicao(t.trecho(), mx, mz);
						if (q != null && Math.abs(q.lado()) <= PlanoDaFerrovia.COROA) {
							// o bloco do topo da coluna no plano da construção (o dono, na linha da borda mais baixa do passo; a
							// vizinha, nas camadas): Coluna.y()
							for (PlanoDaFerrovia.Coluna col : plano(r, planosDoMeio, c.mestreX(), c.mestreZ()).colunas()) {
								if (col.x() == c.mestreX() && col.z() == c.mestreZ() && col.faixa() == PlanoDaFerrovia.Faixa.COROA) {
									protegido = Math.max(protegido, col.y());
								}
							}
							naCoroa++;
						}
					}
					boolean tem = false;
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						tem |= cel.x() == c.mestreX() && cel.z() == c.mestreZ() && cel.y() > protegido;
					}
					assertTrue(tem, x.cena() + " " + c.tipo() + ": nenhuma célula da coluna do meio acima do trilho ou do cais (o chão " + c.chao() + ")");
					conferidos++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d veículos com a coluna do meio acima do trilho e do cais (%d em cima da coroa de um trilho)%n", conferidos,
				naCoroa);
	}

	/** As medidas do chão cru até agora (Rodovias.custo: "N medidas do chão em..."). */
	private static long medidas(Rodovias r) {
		return Long.parseLong(r.custo().split(" ")[0]);
	}

	@Test
	void oCustoDaPrimeiraVisita() {
		// o que os trens e as máquinas custam a mais, depois do que o chunk já pagou (a planta do terminal, o perfil das linhas):
		// as medidas do chão cru (no jogo, ~2 ms cada) e a conta
		Rodovias r = mundo(SAIS[1]);
		int lugares = 0;
		long medidas = 0;
		long nanos = 0;
		long maiorMedidas = 0;
		for (int cx = 0; cx < CELULAS && lugares < 10; cx++) {
			for (int cz = 0; cz < CELULAS && lugares < 10; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				PlantaDoTerminal p = m == null ? null : r.plantaDoTerminal(m);
				if (p == null) {
					continue;
				}
				for (Trilho t : p.terminal().patio().trilhos()) {
					r.ferroviaNoChao().obras(t);
				}
				for (Povoado o : r.ferrovias().ligadas(m)) {
					var l = r.ferrovias().linha(m, o);
					if (l != null) {
						r.ferroviaNoChao().obras(l.trilho());
					}
				}
				long antes = medidas(r);
				long inicio = System.nanoTime();
				Composicoes.calcular(r, p);
				nanos += System.nanoTime() - inicio;
				long agora = medidas(r) - antes;
				medidas += agora;
				maiorMedidas = Math.max(maiorMedidas, agora);
				lugares++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o custo de um lugar (depois da planta e do perfil): %.0f medidas do chão (a maior, %d; no jogo ~%.2f s) e %.1f ms de conta%n",
				(double) medidas / Math.max(1, lugares), maiorMedidas, 0.002 * medidas / Math.max(1, lugares), nanos / 1e6 / Math.max(1, lugares));
		assertTrue(lugares > 3);
	}

	// ================================================================================ a ordem dos chunks
	@Test
	void aOrdemDosChunksNaoMudaNada() {
		Rodovias outro = mundo(SAIS[0]);
		Composicoes.esquecer();
		Set<Long> chunks = new HashSet<>();
		List<long[]> lista = new ArrayList<>();
		for (Visto v : VISTOS.get(0)) {
			for (NaFerrovia x : v.veiculos()) {
				long cx = Math.floorDiv((long) Math.floor(x.carro().x()), 16);
				long cz = Math.floorDiv((long) Math.floor(x.carro().z()), 16);
				if (chunks.add(cx * 1_000_003L + cz)) {
					lista.add(new long[] {cx, cz});
				}
			}
		}
		Composicoes.embaralhar(lista, new SplittableRandom(5));
		List<NaFerrovia> achados = new ArrayList<>();
		for (long[] c : lista) {
			achados.addAll(Composicoes.perto(outro, (int) c[0] * 16, (int) c[1] * 16, (int) c[0] * 16 + 15, (int) c[1] * 16 + 15));
		}
		int conferidos = 0;
		for (Visto v : VISTOS.get(0)) {
			for (NaFerrovia x : v.veiculos()) {
				boolean achou = false;
				for (NaFerrovia y : achados) {
					if (y.carro().equals(x.carro()) && y.mecanismo().equals(x.mecanismo()) && y.cena() == x.cena() && y.grupo() == x.grupo()) {
						achou = true;
						break;
					}
				}
				assertTrue(achou, "o veículo " + x.carro().tipo() + " " + x.cena() + " mudou com a ordem dos chunks");
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks embaralhados num mundo novo, os mesmos %d veículos%n", lista.size(), conferidos);
		Composicoes.esquecer();
	}

	// ============================================================================== os contêineres
	@Test
	void osConteineresFicamNoPisoDaPlataforma() {
		int conteineres = 0;
		for (Visto v : todos()) {
			for (NaFerrovia c : v.veiculos()) {
				if (!carregado(c)) {
					continue;
				}
				conteineres++;
				NaFerrovia dela = null;
				double menor = Double.MAX_VALUE;
				for (NaFerrovia p : v.veiculos()) {
					if (p.grupo() == c.grupo() && p.carro().tipo() == TipoDeCarro.PLATAFORMA) {
						double d = Math.hypot(p.carro().x() - c.carro().x(), p.carro().z() - c.carro().z());
						if (d < menor) {
							menor = d;
							dela = p;
						}
					}
				}
				assertNotNull(dela, "a plataforma do contêiner");
				// o meio do fundo do contêiner num dos lugares das travas, no piso (a até 1 px)
				double perto = Double.MAX_VALUE;
				for (double mz : new double[] {-Composicoes.PONTA_DO_20, 0, Composicoes.PONTA_DO_20}) {
					double[] w = Trens.noMundo(dela.carro(), 0, Composicoes.PISO_DA_PLATAFORMA / 16.0, mz / 16.0);
					perto = Math.min(perto, Math.sqrt(Math.pow(w[0] - c.carro().x(), 2) + Math.pow(w[1] - c.carro().chao(), 2) + Math.pow(w[2] - c.carro().z(), 2)));
				}
				assertTrue(perto < 1 / 16.0, "o contêiner fora do piso da plataforma (" + perto + ")");
				// e dentro do comprido e da largura dela
				Caixa cp = Trens.caixa(dela.carro());
				for (double[] k : Trens.caixa(c.carro()).cantos()) {
					double ao = (k[0] - cp.x()) * cp.fx() + (k[1] - cp.z()) * cp.fz();
					double lado = -(k[0] - cp.x()) * cp.fz() + (k[1] - cp.z()) * cp.fx();
					assertTrue(Math.abs(ao) <= cp.meio() + 0.05 && Math.abs(lado) <= cp.meia() + 0.05, "o contêiner passa da plataforma");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d contêineres em cima das plataformas, no piso delas%n", conteineres);
		assertTrue(conteineres > 10);
	}

	// ============================================================================== o giro dos truques
	@Test
	void oGiroDosTruquesSegueOTrilhoNaCurva() {
		// uma linha para o leste que vira para a direita (o sul): a reta, as cordas de 1/4, 1/2 e 3/4 e a diagonal
		Povoados pv = new Povoados(4242, (x, z) -> false);
		int[][] pernas = {{0, 80}, {1, 3}, {2, 4}, {3, 3}, {4, 60}};
		List<Perna> lista = new ArrayList<>();
		int x = 0;
		int z = 0;
		double s0 = 0;
		for (int[] p : pernas) {
			Perna pe = new Perna(x, z, p[0], p[1], s0);
			lista.add(pe);
			x = pe.x1();
			z = pe.z1();
			s0 += pe.comprimento();
		}
		Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, 0, 0, 0, 77);
		Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, x, z, 0, 78);
		Trilho t = new Trilho(Roteador.trecho(a, b, 76, lista), Papel.LINHA, 0, List.copyOf(lista), 3.5, 3.5, null, 0, 0, 65, 65);
		Greide g = new Greide((xx, zz) -> 64);
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, (x0, z0, x1, z1, f) -> List.of(), (x0, z0, x1, z1, f) -> List.of(t));
		FerroviaNoChao f = new FerroviaNoChao(pv, g, new Desgaste(pv), (x0, z0, x1, z1, fo) -> List.of(t), perfil);
		// a curva é feita de cordas (o trilho é uma polilinha): o truque só gira onde os dois ficam em pernas diferentes; o meio do
		// veículo no vértice entre a reta e a corda de 1/4
		double meioDaCurva = lista.get(1).s0();
		TipoDeCarro tipo = TipoDeCarro.LOCOMOTIVA;
		Trens.NaVia nv = Trens.naVia(f, t, tipo, meioDaCurva, 1);
		// a curva para a direita: o truque da frente gira para a direita (positivo), o de trás para a esquerda (negativo)
		assertTrue(nv.giroDaFrente() > 2, "o truque da frente na curva para a direita: " + nv.giroDaFrente());
		assertTrue(nv.giroDeTras() < -2, "o truque de trás: " + nv.giroDeTras());
		// andando ao contrário (para o oeste, a mesma curva vira para a esquerda), os sinais trocam
		Trens.NaVia volta = Trens.naVia(f, t, tipo, meioDaCurva, -1);
		assertTrue(volta.giroDaFrente() < -2 && volta.giroDeTras() > 2, "na volta: " + volta.giroDaFrente() + ", " + volta.giroDeTras());
		// a roda do eixo da frente do truque da frente (30 px à frente do pivô) fica no eixo da via com o giro, e fora sem ele
		Carro c = new Carro(tipo, nv.x(), nv.z(), nv.chao(), nv.rumo(), nv.inclinacao(), 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		double bp = tipo.truque;
		double eixo = 30;
		double gr = Math.toRadians(nv.giroDaFrente());
		// no espaço do gerador: o giro positivo leva a ponta da frente (−z) para +x (o Mecanismo)
		double[] com = Trens.noMundo(c, eixo * Math.sin(gr) / 16, 0, (-bp - eixo * Math.cos(gr)) / 16);
		double[] sem = Trens.noMundo(c, 0, 0, (-bp - eixo) / 16);
		double ladoCom = Math.abs(Trens.posicao(t.trecho(), com[0], com[2]).lado());
		double ladoSem = Math.abs(Trens.posicao(t.trecho(), sem[0], sem[2]).lado());
		assertTrue(ladoCom < ladoSem && ladoCom < 0.12, "a roda do truque girado no eixo: " + ladoCom + " (sem o giro, " + ladoSem + ")");
		System.out.printf(Locale.ROOT, "[medida] na curva para a direita: o truque da frente %.1f graus, o de trás %.1f; a roda da frente a %.3f do eixo (sem o giro, %.3f)%n",
				nv.giroDaFrente(), nv.giroDeTras(), ladoCom, ladoSem);
		// na reta, os dois retos
		Trens.NaVia reta = Trens.naVia(f, t, tipo, 30, 1);
		assertEquals(0, reta.giroDaFrente(), 1e-4);
		assertEquals(0, reta.giroDeTras(), 1e-4);
		assertEquals(270, reta.rumo(), 1e-3, "para o leste, o rumo 270");
	}

	// ================================================================================ a garra do reach stacker
	/** A conta do jogo (o ModelPart com o X e o Y trocados: S·R·S), como o TrensTest: o ponto p com a parte de pivô e o xRot. */
	private static float[] noJogo(float[] p, float[] pivo, float xRot) {
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX(0, 0, xRot).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	@Test
	void aGarraDoReachStackerEADoModelo() throws Exception {
		JsonObject json = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/devilsden_carros/models/carro/reach_stacker.bbmodel"),
				StandardCharsets.UTF_8)).getAsJsonObject();
		Map<String, float[]> origem = new HashMap<>();
		Map<String, float[]> giro = new HashMap<>();
		List<JsonObject> grupos = new ArrayList<>();
		for (JsonElement e : json.getAsJsonArray("outliner")) {
			if (e.isJsonObject()) {
				grupos.add(e.getAsJsonObject());
			}
		}
		while (!grupos.isEmpty()) {
			JsonObject g = grupos.remove(0);
			origem.put(g.get("name").getAsString(), numeros(g, "origin"));
			giro.put(g.get("name").getAsString(), g.has("rotation") ? numeros(g, "rotation") : new float[3]);
			for (JsonElement f : g.getAsJsonArray("children")) {
				if (f.isJsonObject()) {
					grupos.add(f.getAsJsonObject());
				}
			}
		}
		float[] pl = origem.get("lanca");
		float[] pg = origem.get("spreader");
		assertEquals(Maquinas.PIVO_DA_LANCA[0], pl[1], 1e-4);
		assertEquals(Maquinas.PIVO_DA_LANCA[1], pl[2], 1e-4);
		assertEquals(Maquinas.PIVO_DA_GARRA[0], pg[1], 1e-4);
		assertEquals(Maquinas.PIVO_DA_GARRA[1], pg[2], 1e-4);
		assertEquals(Maquinas.LANCA_DO_ARQUIVO, giro.get("lanca")[0], 1e-4, "a lança abaixada do arquivo");
		// as pontas da garra (as travas) e a viga
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			String nome = el.get("name").getAsString();
			if (nome.startsWith("spreader_ponta")) {
				assertEquals(Maquinas.PIVO_DA_GARRA[0] - Maquinas.TRAVAS, numeros(el, "from")[1], 1e-4, "o fundo das travas");
				assertEquals(Maquinas.MEIA_GARRA, Math.max(Math.abs(numeros(el, "from")[0]), Math.abs(numeros(el, "to")[0])), 1e-4, "a meia garra");
			}
		}
		// o pivô da garra pela conta do jogo (o CarroRenderer: a lança com o xRot do arquivo trocado menos a lança, a garra mais)
		for (double lanca : new double[] {0, 15, 30, 45}) {
			float sobe = (float) Math.toRadians(lanca);
			float xl = (float) Math.toRadians(-giro.get("lanca")[0]) - sobe;
			float xg = (float) Math.toRadians(-giro.get("spreader")[0]) + sobe;
			float[] p = noJogo(noJogo(pg, pg, xg), pl, xl);
			double[] conta = Maquinas.garra(lanca);
			assertEquals(p[1], conta[0], 1e-3, "a altura da garra com a lança a " + lanca);
			assertEquals(p[2], conta[1], 1e-3, "o z da garra com a lança a " + lanca);
		}
	}

	private static float[] numeros(JsonObject o, String chave) {
		float[] n = new float[3];
		for (int i = 0; i < 3; i++) {
			n[i] = o.getAsJsonArray(chave).get(i).getAsFloat();
		}
		return n;
	}
}
