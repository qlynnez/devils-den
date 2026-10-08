package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;
import com.devilsden.ruinas.estrada.PoseDaCancela.Desenho;
import com.devilsden.ruinas.estrada.PoseDaCancela.Matriz;
import com.devilsden.ruinas.estrada.PoseDaCancela.Peca;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Aviso;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Bloco;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Cena;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Coisa;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Mao;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Plano;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * A sinalização da passagem de nível (o M4A1a): em cruzamentos sintéticos (uma rodovia reta e um trilho reto, de 25 a
 * 90 graus, em todos os rumos, num chão ondulado), a cena e os estados seguem as chances e variam (nada com cara de
 * padrão, [[o-detalhe-de-todos-vira-padrao]]), o mastro fica no acostamento da direita de quem chega, antes do
 * trilho e longe dele, a lança abaixada fecha a faixa de quem chega, as reservas cobrem tudo o que o desenho põe na
 * pista, a placa de aviso fica de 40 a 70 blocos antes, e o mesmo cruzamento dá sempre o mesmo plano (mesmo com o
 * Trecho recriado, como o cache dos trechos faz). Imprime [medida].
 */
class SinalizacaoDaPassagemTest {
	/** Sem rede de povoados (tudo proibido): só os trechos de teste existem. O sal muda o dado. */
	private static final Povoados SAL = new Povoados(20261007, (x, z) -> true);
	private static final int CRUZAMENTOS = 3000;
	private static final double BORDA = Via.RODOVIA.borda;
	private static final double MEIA_PISTA = Via.RODOVIA.meiaPista;

	private static Greide ondulado() {
		return new Greide((x, z) -> 64 + (int) Math.floor(5 * Math.sin(x / 47.0) + 4 * Math.cos(z / 61.0)));
	}

	/** Um trecho reto de (x, z) na direção do ângulo (graus, no plano x-z), com pontos a cada 4 blocos. */
	static Trecho reta(double x, double z, double angulo, double comprimento, long semente) {
		double dx = Math.cos(Math.toRadians(angulo));
		double dz = Math.sin(Math.toRadians(angulo));
		int n = (int) Math.ceil(comprimento / Povoados.PASSO) + 1;
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int k = 0; k < n; k++) {
			double t = comprimento * k / (n - 1);
			xs[k] = x + dx * t;
			zs[k] = z + dz * t;
			s[k] = t;
		}
		Povoado a = new Povoado(Povoados.Tipo.VILA, (int) Math.floor(x), (int) Math.floor(z), 100, semente);
		Povoado b = new Povoado(Povoados.Tipo.VILA, (int) Math.floor(xs[n - 1]), (int) Math.floor(zs[n - 1]), 100, semente ^ 0x55L);
		return new Trecho(a, b, semente, xs, zs, s, Via.RODOVIA);
	}

	/** O cruzamento i: a rodovia de 1.200 blocos e o trilho de 1.200 blocos cruzando no meio dos dois, a 25-90 graus. */
	static CruzamentoDeNivel cruzamento(int i) {
		double u1 = Povoados.mistura(i * 31L + 7) >>> 11 & 0xFFFFF;
		double u2 = Povoados.mistura(i * 31L + 8) >>> 11 & 0xFFFFF;
		double rumo = u1 / 0xFFFFF * 360;
		double teta = 25 + u2 / 0xFFFFF * 65;
		double lado = (i & 1) == 0 ? 1 : -1;
		double cx = 5000 + (i % 50) * 3001.5;
		double cz = -7000 + (i / 50) * 2999.25;
		double ar = Math.toRadians(rumo);
		Trecho rodovia = reta(cx - 600 * Math.cos(ar), cz - 600 * Math.sin(ar), rumo, 1200, Povoados.mistura(i * 2L + 1));
		double at = rumo + lado * teta;
		double r = Math.toRadians(at);
		Trecho trilho = reta(cx - 600 * Math.cos(r), cz - 600 * Math.sin(r), at, 1200, Povoados.mistura(i * 2L + 2));
		return new CruzamentoDeNivel(rodovia, 600, trilho, 600, teta);
	}

	private record Caso(CruzamentoDeNivel c, Plano p, Greide g) {
	}

	private static List<Caso> casos() {
		List<Caso> casos = new ArrayList<>();
		Greide g = ondulado();
		Desgaste d = new Desgaste(SAL);
		for (int i = 0; i < CRUZAMENTOS; i++) {
			CruzamentoDeNivel c = cruzamento(i);
			casos.add(new Caso(c, SinalizacaoDaPassagem.planejar(c, SAL, g, d), g));
		}
		return casos;
	}

	private static double ladoNoTrilho(Trecho trilho, double x, double z) {
		return Povoados.posicao(trilho, x, z).lado();
	}

	// ------------------------------------------------------------------------------------- as chances
	@Test
	void aCenaEOsEstadosVariam() {
		Map<Cena, Integer> cenas = new EnumMap<>(Cena.class);
		Map<Lanca, Integer> lancas = new EnumMap<>(Lanca.class);
		Map<Mastro, Integer> mastros = new EnumMap<>(Mastro.class);
		Map<Sinal, Integer> sinais = new EnumMap<>(Sinal.class);
		Map<Cruz, Integer> cruzes = new EnumMap<>(Cruz.class);
		Map<String, Integer> avisos = new TreeMap<>();
		int maos = 0;
		int comCancela = 0;
		int semMao = 0;
		int desbotadas = 0;
		int dePe = 0;
		int doisPostes = 0;
		int tortas = 0;
		for (Caso k : casos()) {
			cenas.merge(k.p().cena(), 1, Integer::sum);
			semMao += 2 - k.p().maos().size();
			for (Mao m : k.p().maos()) {
				maos++;
				Lanca l = m.ficha() == null ? Lanca.SEM_LANCA : m.ficha().lanca();
				lancas.merge(l, 1, Integer::sum);
				Mastro mastro = m.ficha() == null ? Mastro.INTEIRO : m.ficha().mastro();
				mastros.merge(mastro, 1, Integer::sum);
				if (m.ficha() != null) {
					comCancela++;
					desbotadas += m.ficha().desbotada() ? 1 : 0;
				}
				int postes = 0;
				Bloco sinal = null;
				Bloco cruz = null;
				for (Bloco b : m.blocos()) {
					postes += b.coisa() == Coisa.POSTE && b.y() > m.y() ? 1 : 0;
					sinal = b.coisa() == Coisa.SINAL ? b : sinal;
					cruz = b.coisa() == Coisa.CRUZ ? b : cruz;
				}
				if (sinal != null) {
					dePe++;
					sinais.merge(Sinal.values()[sinal.estado()], 1, Integer::sum);
					cruzes.merge(Cruz.values()[cruz.estado()], 1, Integer::sum);
					doisPostes += postes == 2 ? 1 : 0;
					tortas += cruz.giro() != sinal.giro() ? 1 : 0;
				}
			}
			for (Aviso a : k.p().avisos()) {
				avisos.merge(a.estado().split(",")[0], 1, Integer::sum);
			}
		}
		int nAvisos = avisos.values().stream().mapToInt(Integer::intValue).sum();
		System.out.printf(Locale.ROOT, "[medida] %d passagens, %d mãos (%d sem lugar), %d com cancela; cenas %s%n", CRUZAMENTOS, maos, semMao, comCancela,
				cenas);
		System.out.printf(Locale.ROOT, "[medida] lanças %s; mastros %s; desbotadas %.1f%%%n", lancas, mastros, 100.0 * desbotadas / comCancela);
		System.out.printf(Locale.ROOT, "[medida] de pé %d: sinais %s; cruzes %s; 2 postes %.1f%%; cruz torta %.1f%%%n", dePe, sinais, cruzes,
				100.0 * doisPostes / dePe, 100.0 * tortas / dePe);
		System.out.printf(Locale.ROOT, "[medida] placas de aviso %d (%.1f%% das mãos possíveis): %s%n", nAvisos, 100.0 * nAvisos / (2 * CRUZAMENTOS),
				avisos);
		// a cena segue as chances (30 / 20 / 33 / 10 / 7), com 3 pontos de folga
		double[] pesos = SinalizacaoDaPassagem.PESOS_DA_CENA;
		for (Cena c : Cena.values()) {
			double medida = 100.0 * cenas.getOrDefault(c, 0) / CRUZAMENTOS;
			assertEquals(pesos[c.ordinal()], medida, 3.0, "cena " + c);
		}
		// toda mão acha lugar (o estudo mediu: com o cruzamento a 25 graus ou mais, todas acham)
		assertTrue(semMao <= CRUZAMENTOS * 2 / 100, "mãos sem lugar: " + semMao);
		// nenhum estado vira padrão, e nenhum some
		for (Lanca l : Lanca.values()) {
			double f = 100.0 * lancas.getOrDefault(l, 0) / maos;
			assertTrue(f >= 3 && f <= 40, "lança " + l + ": " + f + "%");
		}
		for (Mastro m : Mastro.values()) {
			double f = 100.0 * mastros.getOrDefault(m, 0) / maos;
			assertTrue(f >= 2 && f <= 85, "mastro " + m + ": " + f + "%");
		}
		for (Sinal s : Sinal.values()) {
			double f = 100.0 * sinais.getOrDefault(s, 0) / dePe;
			assertTrue(f >= 10 && f <= 60, "sinal " + s + ": " + f + "%");
		}
		for (Cruz c : Cruz.values()) {
			double f = 100.0 * cruzes.getOrDefault(c, 0) / dePe;
			assertTrue(f >= 10 && f <= 60, "cruz " + c + ": " + f + "%");
		}
		double placas = 100.0 * nAvisos / (2 * CRUZAMENTOS);
		assertTrue(placas >= 30 && placas <= 47, "placas de aviso: " + placas + "%");
	}

	// ------------------------------------------------------------------------------------- o lugar
	/** O mastro: no acostamento da direita de quem chega, antes do cruzamento, longe do trilho, fora do trecho destruído. */
	@Test
	void oMastroFicaNoAcostamentoDaDireitaAntesDoTrilho() {
		Desgaste d = new Desgaste(SAL);
		int n = 0;
		double maiorRecuo = 0;
		for (Caso k : casos()) {
			Trecho r = k.c().rodovia();
			double[] cp = Povoados.pontoNaEstacao(r, k.c().sRodovia());
			for (Mao m : k.p().maos()) {
				Posicao p = Povoados.posicao(r, m.x() + 0.5, m.z() + 0.5);
				assertEquals(m.sigma(), (int) Math.signum(p.lado()), "a mão da direita");
				assertTrue(Math.abs(p.lado()) >= MEIA_PISTA && Math.abs(p.lado()) < BORDA, "no acostamento, e não na pista: " + p.lado());
				double[] dir = Povoados.direcaoNaEstacao(r, p.estacao());
				double antes = (m.x() + 0.5 - cp[0]) * dir[0] + (m.z() + 0.5 - cp[1]) * dir[1];
				assertTrue(Math.signum(antes) == -m.sigma(), "antes do cruzamento, para quem chega");
				maiorRecuo = Math.max(maiorRecuo, Math.abs(antes));
				double lt = ladoNoTrilho(k.c().trilho(), m.x() + 0.5, m.z() + 0.5);
				assertTrue(Math.abs(lt) >= SinalizacaoDaPassagem.LONGE_DO_TRILHO, "longe do trilho: " + lt);
				for (double ds = -2; ds <= 2; ds++) {
					assertFalse(d.destruido(r, p.estacao() + ds), "no trecho destruído");
				}
				// o pé fica em cima do acostamento
				assertEquals((int) Math.floor(k.g().altura(r, p.estacao())) + 1, m.y());
				n++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d mastros; o maior recuo antes do cruzamento: %.1f blocos%n", n, maiorRecuo);
	}

	/**
	 * As juntas em toda parte (07/10/2026): o mastro sem o topo (o sinal e a cruz caíram, ou sumiram) acaba no TOCO partido,
	 * com as lascas para o lado em que o topo caiu (o rumo da peça deitada; sem ela, para longe do trilho); o mastro inteiro
	 * tem o cano inteiro até o sinal. Antes, o cano cortado reto. Pela conferência das juntas: nenhum cano em pé sem nada em
	 * cima (o sinal e a cruz trazem o pedaço deles do mastro: o TOPO).
	 */
	@Test
	void oMastroSemOTopoAcabaNoTocoComAsLascas() {
		Map<String, Integer> medida = new TreeMap<>();
		for (Caso k : casos()) {
			for (Mao m : k.p().maos()) {
				ConferenciaDasJuntas g = new ConferenciaDasJuntas();
				Bloco ultimo = null;
				boolean temSinal = false;
				for (Bloco b : m.blocos()) {
					switch (b.coisa()) {
						case POSTE -> {
							if (b.y() > m.y()) {
								g.por(b.x(), b.y(), b.z(), b.estado() == 1 ? ConferenciaDasJuntas.Tipo.PECA : ConferenciaDasJuntas.Tipo.POSTE,
										b.estado() == 1 ? JuntasDoPoste.Forma.TOCO : JuntasDoPoste.Forma.RETO, b.giro(), 0);
								ultimo = b;
							} else {
								// o pé da passagem sem cancela: o cano que segura o resto
								g.por(b.x(), b.y(), b.z(), ConferenciaDasJuntas.Tipo.TOPO);
							}
						}
						case SINAL, CRUZ -> {
							g.por(b.x(), b.y(), b.z(), ConferenciaDasJuntas.Tipo.TOPO);
							temSinal = true;
						}
						default -> g.por(b.x(), b.y(), b.z(), ConferenciaDasJuntas.Tipo.TOPO);
					}
				}
				assertEquals(List.of(), g.defeitos(), "o mastro de " + m);
				if (ultimo == null) {
					continue;
				}
				Mastro mastro = m.ficha() == null ? Mastro.INTEIRO : m.ficha().mastro();
				if (temSinal) {
					assertEquals(0, ultimo.estado(), "o mastro inteiro com o toco: " + m);
					medida.merge("inteiros", 1, Integer::sum);
				} else {
					assertEquals(1, ultimo.estado(), "o mastro sem o topo cortado reto: " + m);
					assertTrue(ultimo.giro() >= 0 && ultimo.giro() <= 3);
					if (mastro == Mastro.SEM_TOPO) {
						// as lascas olham para o lado em que o topo deitou
						double[] v = PoseDaCancela.vetorDoRumo(m.ficha().mastroRumo());
						assertEquals(Sinalizacao.rumo(v[0], v[1]), ultimo.giro(), "as lascas não olham para o topo caído: " + m);
					}
					medida.merge("sem o topo (" + mastro.name().toLowerCase(Locale.ROOT) + ")", 1, Integer::sum);
				}
			}
		}
		System.out.println("[medida] os mastros da passagem de nível pelas juntas: " + medida);
		assertTrue(medida.keySet().stream().anyMatch(s -> s.startsWith("sem o topo")), medida.toString());
	}

	/** Os blocos do mastro, de baixo para cima: o pé, os postes, o sinal e a cruz virados para quem chega. */
	@Test
	void oMastroEmpilhaEOlhaParaQuemChega() {
		for (Caso k : casos()) {
			for (Mao m : k.p().maos()) {
				List<Bloco> b = m.blocos();
				assertEquals(m.ficha() == null ? Coisa.POSTE : Coisa.CANCELA, b.get(0).coisa());
				if (k.p().cena() == Cena.SEM_CANCELA) {
					assertNull(m.ficha());
				}
				for (int i = 0; i < b.size(); i++) {
					assertEquals(m.y() + i, b.get(i).y(), "empilhados sem vão");
					assertEquals(m.x(), b.get(i).x());
					assertEquals(m.z(), b.get(i).z());
				}
				for (Bloco x : b) {
					if (x.coisa() == Coisa.SINAL) {
						double[] dir = Povoados.direcaoNaEstacao(k.c().rodovia(), m.estacao());
						double rumo = PoseDaCancela.rumoDoVetor(-m.sigma() * dir[0], -m.sigma() * dir[1]);
						double frente = PoseDaCancela.rumoDaRotacao16(x.giro());
						double diferenca = Math.abs(((frente - rumo) % 360 + 540) % 360 - 180);
						assertTrue(diferenca <= 11.25 + 1e-9, "o sinal olha para quem chega: " + diferenca);
					}
				}
				if (m.ficha() != null && m.ficha().mastro() == Mastro.DERRUBADO) {
					assertEquals(1, b.size());
					assertEquals(1, b.get(0).estado(), "o pé do derrubado é o toco");
				}
			}
		}
	}

	// ------------------------------------------------------------------------------------- a lança
	/** A lança abaixada fecha a faixa de quem chega: do acostamento até perto do meio, longe do trilho, pela normal ±4°. */
	@Test
	void aLancaAbaixadaFechaAFaixaDeQuemChega() {
		int n = 0;
		double menor = 99;
		double maior = 0;
		for (Caso k : casos()) {
			Trecho r = k.c().rodovia();
			for (Mao m : k.p().maos()) {
				FichaDaCancela f = m.ficha();
				if (f == null || f.lanca() != Lanca.ABAIXADA) {
					continue;
				}
				double[] pv = PoseDaCancela.pivo(f);
				double[] pt = PoseDaCancela.pontaDaLanca(f);
				Posicao naRaiz = Povoados.posicao(r, m.x() + pv[0], m.z() + pv[2]);
				Posicao naPonta = Povoados.posicao(r, m.x() + pt[0], m.z() + pt[2]);
				assertEquals(m.sigma(), (int) Math.signum(naRaiz.lado()));
				assertTrue(Math.abs(naRaiz.lado()) >= MEIA_PISTA - 0.2, "a raiz fora da pista: " + naRaiz.lado());
				assertTrue(naPonta.lado() * m.sigma() >= -0.05 && naPonta.lado() * m.sigma() <= 0.6, "a ponta perto do meio: " + naPonta.lado());
				assertTrue(Math.abs(ladoNoTrilho(k.c().trilho(), m.x() + pt[0], m.z() + pt[2])) >= SinalizacaoDaPassagem.PONTA_LONGE_DO_TRILHO - 0.5,
						"a ponta longe do trilho");
				double[] dir = Povoados.direcaoNaEstacao(r, naRaiz.estacao());
				double normal = PoseDaCancela.rumoDoVetor(m.sigma() * dir[1], -m.sigma() * dir[0]);
				double desvio = Math.abs(((f.rumo() - normal) % 360 + 540) % 360 - 180);
				assertTrue(desvio <= 4 + 1e-6, "a lança pela normal da rodovia: " + desvio);
				// acima do asfalto (a laje no meio bloco) em todo o comprimento
				assertTrue(pt[1] > 0.5 && pv[1] > 0.5, "a lança acima da laje");
				menor = Math.min(menor, f.comprimento());
				maior = Math.max(maior, f.comprimento());
				n++;
			}
		}
		assertTrue(n > 500);
		System.out.printf(Locale.ROOT, "[medida] %d lanças abaixadas, de %.2f a %.2f blocos%n", n, menor, maior);
	}

	/**
	 * As caixas do sinal das duas luzes (a travessa, os fundos, as caixas de luz e as viseiras) e a chapa da cruz, em
	 * pixels, no modelo virado para o norte ({x0, y0, z0, x1, y1, z1}, os do lab/gera_cancela.py): ficam todas na frente
	 * do mastro (z menor que 6).
	 */
	private static final double[][] CAIXAS_DO_SINAL = {{-2, 8.5, 5, 18, 10, 6}, {-3, 2, 4.5, 4, 9, 5}, {12, 2, 4.5, 19, 9, 5}, {-2, 3, 2, 3, 8, 4.5},
			{13, 3, 2, 18, 8, 4.5}, {-2.5, 8, 1, 3.5, 8.5, 4.5}, {12.5, 8, 1, 18.5, 8.5, 4.5}};
	private static final double[][] CAIXAS_DA_CRUZ = {{-2, 0, 5.25, 18, 20, 5.75}};
	private static final Set<Peca> GOMOS = Set.of(Peca.LANCA, Peca.LANCA_DESBOTADA, Peca.PONTA, Peca.PONTA_DESBOTADA, Peca.PARTIDA,
			Peca.PARTIDA_DESBOTADA);

	/** A ficha só com a lança presa (sem o pedaço no chão e sem o mastro deitado). */
	private static FichaDaCancela soAPresa(FichaDaCancela f) {
		return new FichaDaCancela(f.lanca(), f.rumo(), f.erguida(), f.comprimento(), f.desbotada(), 0, 0, 0, 0, 0, 0, Mastro.INTEIRO, 0, 0, 0, 0, 0, 0,
				f.sinal(), f.cruz());
	}

	/**
	 * Os pontos da casca da lança presa (os gomos, com a folga do refletor da ponta: de 6,5 a 9,5 px de altura e de
	 * 6,75 a 9,25 px de largura), relativos ao canto do pé, a cada 1/32 do gomo. 'deBaixo': só a face de baixo (a do
	 * gomo em 7 px; a do refletor, no fim da ponta, em 6,5).
	 */
	private static List<double[]> pontosDaLanca(FichaDaCancela f, boolean deBaixo) {
		Matriz m = new Matriz();
		PoseDaCancela.desenhar(soAPresa(f), true, m);
		List<double[]> pontos = new ArrayList<>();
		for (Desenho d : m.desenhos()) {
			if (!GOMOS.contains(d.peca())) {
				continue;
			}
			boolean ponta = d.peca() == Peca.PONTA || d.peca() == Peca.PONTA_DESBOTADA;
			for (double x = 0; x <= 1.0001; x += 1.0 / 32) {
				double[] alturas = !deBaixo ? new double[] {6.5 / 16, 0.5, 9.5 / 16} : new double[] {ponta && x >= 14.5 / 16 ? 6.5 / 16 : 7.0 / 16};
				for (double y : alturas) {
					for (double z : new double[] {6.75 / 16, 0.5, 9.25 / 16}) {
						pontos.add(d.ponto(x, y, z));
					}
				}
			}
		}
		return pontos;
	}

	/**
	 * O ponto p (relativo ao canto do pé) cai dentro de uma das caixas do bloco que fica 'acima' blocos acima do pé,
	 * com a frente no ROTATION_16 'giro'? O modelo virado para o norte gira para o rumo r × 22,5 pelo girarY(180 - r × 22,5)
	 * (o giro do Axis do jogo; a conferência do lab/gera_cancela.py garante a frente de cada giro).
	 */
	private static boolean dentro(double[] p, int acima, int giro, double[][] caixas) {
		double g = Math.toRadians(PoseDaCancela.rumoDaRotacao16(giro) - 180);
		double wx = (p[0] - 0.5) * 16;
		double wz = (p[2] - 0.5) * 16;
		double mx = 8 + wx * Math.cos(g) + wz * Math.sin(g);
		double mz = 8 - wx * Math.sin(g) + wz * Math.cos(g);
		double my = (p[1] - acima) * 16;
		for (double[] c : caixas) {
			if (mx > c[0] + 0.01 && mx < c[3] - 0.01 && my > c[1] + 0.01 && my < c[4] - 0.01 && mz > c[2] + 0.01 && mz < c[5] - 0.01) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A lança presa (a abaixada, a levantada e o toco) não atravessa o sinal, a cruz nem o cano do mastro inteiro, no
	 * giro que o plano deu a eles (⛑ 07/10/2026, a revisão: com o pivô na frente do mastro, do lado das luzes, a
	 * levantada atravessava a caixa de luz do lado da pista; a vitrine, com os sinais olhando todos para o norte, escondia).
	 */
	@Test
	void aLancaNaoAtravessaOSinalNemACruz() {
		int maos = 0;
		int levantadas = 0;
		int batidas = 0;
		Map<Lanca, Integer> porLanca = new EnumMap<>(Lanca.class);
		for (Caso k : casos()) {
			for (Mao m : k.p().maos()) {
				FichaDaCancela f = m.ficha();
				if (f == null || !f.lancaNaCaixa() || f.mastro() != Mastro.INTEIRO) {
					continue;
				}
				Bloco sinal = null;
				Bloco cruz = null;
				for (Bloco b : m.blocos()) {
					sinal = b.coisa() == Coisa.SINAL ? b : sinal;
					cruz = b.coisa() == Coisa.CRUZ ? b : cruz;
				}
				assertNotNull(sinal);
				boolean bateu = false;
				for (double[] p : pontosDaLanca(f, false)) {
					boolean noCano = p[1] > 0 && Math.abs(p[0] - 0.5) < 0.125 && Math.abs(p[2] - 0.5) < 0.125;
					bateu |= noCano || dentro(p, sinal.y() - m.y(), sinal.giro(), CAIXAS_DO_SINAL) || dentro(p, cruz.y() - m.y(), cruz.giro(), CAIXAS_DA_CRUZ);
				}
				maos++;
				levantadas += f.lanca() == Lanca.LEVANTADA ? 1 : 0;
				if (bateu) {
					batidas++;
					porLanca.merge(f.lanca(), 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d lanças presas em mastros inteiros (%d levantadas): %d atravessam o sinal, a cruz ou o cano %s%n", maos,
				levantadas, batidas, porLanca);
		assertTrue(levantadas > 500);
		assertEquals(0, batidas, "lanças que atravessam o mastro: " + porLanca);
	}

	/**
	 * O chão mais alto que a Estrada pode pôr na coluna (x, z) (a regra da Estrada.pista, sem ler a conta da
	 * sinalização): o acostamento no bloco inteiro; a pista na laje, se o greide pedir, ou no monte de areia; o
	 * entulho do trecho destruído. NaN fora da faixa.
	 */
	private static double chaoMaisAlto(Caso k, Desgaste d, int x, int z) {
		Trecho r = k.c().rodovia();
		Posicao p = Povoados.posicao(r, x + 0.5, z + 0.5);
		double a = Math.abs(p.lado());
		if (a >= BORDA) {
			return Double.NaN;
		}
		double h = k.g().altura(r, p.estacao());
		int y = (int) Math.floor(h);
		if (d.destruido(r, p.estacao())) {
			return y + 2;
		}
		if (a >= MEIA_PISTA) {
			return y + 1;
		}
		double cobre = d.cobertura(r, p.estacao());
		if (cobre > 0.5 && d.ruido(x, z, 2.0, 7) < cobre && d.ruido(x, z, 3.0, 8) < cobre - 0.35) {
			return y + 2;
		}
		return h - y >= 0.5 ? y + 1.5 : y + 1;
	}

	/**
	 * A lança abaixada e o toco da quebrada ficam acima do asfalto em todo o comprimento: a face de baixo, ponto a
	 * ponto, acima do chão mais alto da coluna debaixo dela (⛑ 07/10/2026, a revisão: o toco de 1,8 bloco pendendo 25°
	 * entrava na laje da pista).
	 */
	@Test
	void aLancaPresaFicaAcimaDoAsfalto() {
		Desgaste d = new Desgaste(SAL);
		int pontos = 0;
		int tocos = 0;
		double menorFolga = 99;
		Map<Lanca, Integer> enterradas = new EnumMap<>(Lanca.class);
		for (Caso k : casos()) {
			for (Mao m : k.p().maos()) {
				FichaDaCancela f = m.ficha();
				if (f == null || f.lanca() != Lanca.ABAIXADA && f.lanca() != Lanca.QUEBRADA) {
					continue;
				}
				tocos += f.lanca() == Lanca.QUEBRADA ? 1 : 0;
				boolean enterrada = false;
				for (double[] p : pontosDaLanca(f, true)) {
					double chao = chaoMaisAlto(k, d, (int) Math.floor(m.x() + p[0]), (int) Math.floor(m.z() + p[2]));
					assertFalse(Double.isNaN(chao), "a lança fora da faixa");
					double folga = m.y() + p[1] - chao;
					menorFolga = Math.min(menorFolga, folga);
					enterrada |= folga < -1e-6;
					pontos++;
				}
				if (enterrada) {
					enterradas.merge(f.lanca(), 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pontos de baixo das lanças abaixadas e dos tocos (%d tocos); a menor folga ao chão: %.3f; enterradas %s%n",
				pontos, tocos, menorFolga, enterradas);
		assertTrue(tocos > 300);
		assertTrue(enterradas.isEmpty(), "lanças enterradas no asfalto: " + enterradas);
	}

	/** As reservas: o pé, a caixa, a raiz e a ponta da lança, o pedaço no chão e o mastro deitado ficam dentro de uma. */
	@Test
	void asReservasCobremTudo() {
		int pontos = 0;
		for (Caso k : casos()) {
			Trecho r = k.c().rodovia();
			for (Mao m : k.p().maos()) {
				List<double[]> ps = new ArrayList<>();
				ps.add(new double[] {m.x(), m.z()});
				ps.add(new double[] {m.x() + 1, m.z() + 1});
				FichaDaCancela f = m.ficha();
				if (f != null) {
					double[] pv = PoseDaCancela.pivo(f);
					ps.add(new double[] {m.x() + pv[0], m.z() + pv[2]});
					if (f.lancaNaCaixa()) {
						double[] pt = PoseDaCancela.pontaDaLanca(f);
						ps.add(new double[] {m.x() + pt[0], m.z() + pt[2]});
					}
					if (f.temPedaco()) {
						double[] e = PoseDaCancela.eixoDoPedaco(f);
						for (double u = 0; u <= 1; u += 0.25) {
							ps.add(new double[] {m.x() + e[0] + (e[3] - e[0]) * u, m.z() + e[2] + (e[5] - e[2]) * u});
						}
					}
					if (f.mastroDeitado()) {
						double[] e = PoseDaCancela.eixoDoMastro(f);
						for (double u = 0; u <= 1; u += 0.25) {
							ps.add(new double[] {m.x() + e[0] + (e[3] - e[0]) * u, m.z() + e[2] + (e[5] - e[2]) * u});
						}
					}
				}
				for (double[] p : ps) {
					Posicao q = Povoados.posicao(r, p[0], p[1]);
					boolean dentro = false;
					for (double[] res : k.p().reservas()) {
						dentro |= q.estacao() >= res[0] && q.estacao() <= res[1] && q.lado() >= res[2] && q.lado() <= res[3];
					}
					assertTrue(dentro, "fora das reservas: estação " + q.estacao() + ", lado " + q.lado());
					pontos++;
				}
			}
			for (Aviso a : k.p().avisos()) {
				for (Bloco b : a.blocos()) {
					Posicao q = Povoados.posicao(r, b.x() + 0.5, b.z() + 0.5);
					boolean dentro = false;
					for (double[] res : k.p().reservas()) {
						dentro |= q.estacao() >= res[0] && q.estacao() <= res[1] && q.lado() >= res[2] && q.lado() <= res[3];
					}
					assertTrue(dentro, "a placa de aviso fora das reservas");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pontos das peças, todos nas reservas%n", pontos);
	}

	/** O topo da conta (o que a Estrada põe) na coluna (x, z) da rodovia do caso. */
	private static double topo(Caso k, Desgaste d, int x, int z) {
		Trecho r = k.c().rodovia();
		return SinalizacaoDaPassagem.topo(r, Povoados.posicao(r, x + 0.5, z + 0.5), k.g(), d, x, z);
	}

	/**
	 * As peças deitadas ficam na faixa da rodovia, longe do trilho, deitadas no chão dela: o corpo (o gomo da lança, o
	 * cano do mastro) inteiro no chão plano do topo da conta; as abas do mastro deitado (o sinal e a cruz, até 11 px
	 * do eixo, de frente para cima) nunca sobre chão mais alto nem fora da faixa (⛑ 07/10/2026, a revisão: o teste só
	 * conferia o eixo, e a aba de dentro entrava na laje da pista e a de fora no talude do corte).
	 */
	@Test
	void asPecasDeitadasFicamNoChaoDaRodovia() {
		Desgaste d = new Desgaste(SAL);
		int pedacos = 0;
		int deitados = 0;
		int abas = 0;
		for (Caso k : casos()) {
			Trecho r = k.c().rodovia();
			for (Mao m : k.p().maos()) {
				FichaDaCancela f = m.ficha();
				if (f == null) {
					continue;
				}
				// {o eixo, o chão (y absoluto), a meia largura do corpo, de onde começam as abas (fração do eixo), a meia largura delas}
				List<double[][]> pecas = new ArrayList<>();
				if (f.temPedaco()) {
					assertTrue(f.pedacoY() * 2 == Math.rint(f.pedacoY() * 2) && Math.abs(f.pedacoY()) <= 1.5, "o chão do pedaço: " + f.pedacoY());
					pecas.add(new double[][] {PoseDaCancela.eixoDoPedaco(f), {m.y() + f.pedacoY(), 0.75 / 16, 1, 0}});
					pedacos++;
				}
				if (f.mastroDeitado()) {
					double comp = f.comprimentoDoMastroDeitado();
					pecas.add(new double[][] {PoseDaCancela.eixoDoMastro(f), {m.y() + f.mastroY(), 2.0 / 16, f.postesDeitados() / comp, 11.0 / 16}});
					deitados++;
				}
				for (double[][] p : pecas) {
					double[] e = p[0];
					double chao = p[1][0];
					double len = Math.hypot(e[3] - e[0], e[5] - e[2]);
					double nx = -(e[5] - e[2]) / len;
					double nz = (e[3] - e[0]) / len;
					for (double u = 0; u <= 1.0001; u += 0.025) {
						double x = m.x() + e[0] + (e[3] - e[0]) * u;
						double z = m.z() + e[2] + (e[5] - e[2]) * u;
						assertTrue(Math.abs(Povoados.posicao(r, x, z).lado()) < BORDA + 0.75, "na faixa da rodovia");
						assertTrue(Math.abs(ladoNoTrilho(k.c().trilho(), x, z)) >= SinalizacaoDaPassagem.DEITADO_LONGE_DO_TRILHO - 0.75,
								"longe do trilho");
						for (double w : new double[] {-p[1][1], 0, p[1][1]}) {
							double t = topo(k, d, (int) Math.floor(x + nx * w), (int) Math.floor(z + nz * w));
							assertEquals(chao, t, 1e-6, "o corpo deitado no chão plano");
						}
						if (u >= p[1][2] - 1e-9 && p[1][3] > 0) {
							for (double w : new double[] {-p[1][3], p[1][3]}) {
								double t = topo(k, d, (int) Math.floor(x + nx * w), (int) Math.floor(z + nz * w));
								assertFalse(Double.isNaN(t), "a aba fora da faixa (no talude) ou num chão que a conta não conhece");
								assertTrue(t <= chao + 1e-6, "a aba enterrada num chão mais alto: " + (t - chao));
								abas++;
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pedaços de lança no chão, %d mastros deitados (%d pontos das abas)%n", pedacos, deitados, abas);
		assertTrue(pedacos > 100 && deitados > 100);
	}

	// ------------------------------------------------------------------------------------- a placa de aviso
	@Test
	void aPlacaDeAvisoFicaAntesNoAcostamento() {
		for (Caso k : casos()) {
			Trecho r = k.c().rodovia();
			double[] cp = Povoados.pontoNaEstacao(r, k.c().sRodovia());
			for (Aviso a : k.p().avisos()) {
				Posicao p = Povoados.posicao(r, a.x() + 0.5, a.z() + 0.5);
				assertEquals(a.sigma(), (int) Math.signum(p.lado()));
				assertTrue(Math.abs(p.lado()) >= MEIA_PISTA && Math.abs(p.lado()) < BORDA);
				double[] dir = Povoados.direcaoNaEstacao(r, p.estacao());
				double antes = -a.sigma() * ((a.x() + 0.5 - cp[0]) * dir[0] + (a.z() + 0.5 - cp[1]) * dir[1]);
				assertTrue(antes >= SinalizacaoDaPassagem.LONGE - 1 && antes <= SinalizacaoDaPassagem.LONGE + SinalizacaoDaPassagem.MAIS_LONGE + SinalizacaoDaPassagem.PROCURA_DO_AVISO + 1,
						"a placa antes do cruzamento: " + antes);
				Bloco placa = null;
				for (Bloco b : a.blocos()) {
					if (b.coisa() == Coisa.PLACA_PASSAGEM) {
						placa = b;
						break;
					}
				}
				assertNotNull(placa);
				assertEquals(SinalizacaoDaPassagem.rumo4(-a.sigma() * dir[0], -a.sigma() * dir[1]), placa.giro(), "virada para quem chega");
			}
		}
	}

	// ------------------------------------------------------------------------------------- a ordem dos chunks
	/** O mesmo cruzamento dá o mesmo plano: com o Trecho recriado (arrays novos), o greide e o povoados novos. */
	@Test
	void oPlanoNaoDependeDeNada() {
		for (int i = 0; i < 300; i++) {
			CruzamentoDeNivel c = cruzamento(i);
			Plano a = SinalizacaoDaPassagem.planejar(c, SAL, ondulado(), new Desgaste(SAL));
			Trecho r = c.rodovia();
			Trecho t = c.trilho();
			Trecho r2 = new Trecho(r.a(), r.b(), r.semente(), r.xs().clone(), r.zs().clone(), r.s().clone(), r.via());
			Trecho t2 = new Trecho(t.a(), t.b(), t.semente(), t.xs().clone(), t.zs().clone(), t.s().clone(), t.via());
			Povoados outro = new Povoados(20261007, (x, z) -> true);
			Plano b = SinalizacaoDaPassagem.planejar(new CruzamentoDeNivel(r2, c.sRodovia(), t2, c.sTrilho(), c.teta()), outro, ondulado(),
					new Desgaste(outro));
			assertEquals(a.semente(), b.semente());
			assertEquals(a.cena(), b.cena());
			assertEquals(a.blocos(), b.blocos());
			assertEquals(a.maos().size(), b.maos().size());
			for (int k = 0; k < a.maos().size(); k++) {
				assertEquals(a.maos().get(k).ficha(), b.maos().get(k).ficha());
			}
			assertEquals(a.reservas().size(), b.reservas().size());
			for (int k = 0; k < a.reservas().size(); k++) {
				for (int j = 0; j < 4; j++) {
					assertEquals(a.reservas().get(k)[j], b.reservas().get(k)[j], 0);
				}
			}
		}
		// outro sal, outro mundo: outras cenas
		Povoados outroMundo = new Povoados(77, (x, z) -> true);
		int iguais = 0;
		for (int i = 0; i < 200; i++) {
			CruzamentoDeNivel c = cruzamento(i);
			iguais += SinalizacaoDaPassagem.planejar(c, SAL, ondulado(), new Desgaste(SAL)).cena()
					== SinalizacaoDaPassagem.planejar(c, outroMundo, ondulado(), new Desgaste(outroMundo)).cena() ? 1 : 0;
		}
		assertTrue(iguais < 120, "o sal do mundo muda a cena: " + iguais + " de 200 iguais");
	}

	/** A cena forçada (a vitrine) e as placas nas duas mãos. */
	@Test
	void aCenaForcadaVale() {
		int comAviso = 0;
		for (int i = 0; i < 100; i++) {
			Plano p = SinalizacaoDaPassagem.planejar(cruzamento(i), SAL, ondulado(), new Desgaste(SAL), Cena.FECHADA, true);
			assertEquals(Cena.FECHADA, p.cena());
			for (Mao m : p.maos()) {
				assertTrue(m.ficha().lanca() == Lanca.ABAIXADA || m.ficha().lanca() == Lanca.QUEBRADA);
			}
			comAviso += p.avisos().size();
		}
		// a placa sumida (6%) e o lugar que não cabe (o trecho destruído, a ponte, o poste de luz) ficam sem
		System.out.printf(Locale.ROOT, "[medida] com as placas forçadas: %d de 200 mãos com a placa de aviso%n", comAviso);
		assertTrue(comAviso >= 160, "placas forçadas: " + comAviso);
	}

	// ------------------------------------------------------------------------------------- os canais e os nomes
	/** Os canais do dado ficam na faixa da passagem (1100-1149, plano do M4A1a 3.1), sem repetir, sobre a semente com sal. */
	@Test
	void osCanaisFicamNaFaixaDaPassagem() throws IllegalAccessException {
		Set<Long> vistos = new HashSet<>();
		int n = 0;
		for (Field f : SinalizacaoDaPassagem.class.getDeclaredFields()) {
			if (Modifier.isStatic(f.getModifiers()) && f.getName().startsWith("C_") && f.getType() == long.class) {
				f.setAccessible(true);
				long canal = f.getLong(null);
				assertTrue(canal >= 1100 && canal <= 1149, f.getName() + " = " + canal);
				assertTrue(vistos.add(canal), "canal repetido: " + canal);
				n++;
			}
		}
		assertTrue(n >= 15);
		CruzamentoDeNivel c = cruzamento(1);
		long s = SinalizacaoDaPassagem.semente(c);
		assertTrue(s != c.rodovia().semente() && s != c.trilho().semente());
		System.out.printf(Locale.ROOT, "[medida] %d canais da passagem, de %d a %d, sobre o sal %016X%n", n, vistos.stream().min(Long::compare).get(),
				vistos.stream().max(Long::compare).get(), SinalizacaoDaPassagem.SAL_PASSAGEM);
	}

	/** Os estados da ficha têm os mesmos nomes dos estados dos blocos (o escritor e o renderizador traduzem pelo nome). */
	@Test
	void osNomesDosEstadosBatemComOsBlocos() {
		assertEquals(nomes(Sinal.values()), nomes(com.devilsden.ruinas.bloco.SinalDaFerrovia.Estado.values()));
		assertEquals(nomes(Cruz.values()), nomes(com.devilsden.ruinas.bloco.CruzDaFerrovia.Estado.values()));
		List<String> pecas = new ArrayList<>();
		for (PoseDaCancela.Peca p : PoseDaCancela.Peca.values()) {
			if (p.daCancela()) {
				pecas.add(p.name());
			}
		}
		assertEquals(pecas, nomes(com.devilsden.ruinas.bloco.PecaDaCancela.Parte.values()));
	}

	private static List<String> nomes(Enum<?>[] valores) {
		List<String> n = new ArrayList<>();
		for (Enum<?> v : valores) {
			n.add(v.name());
		}
		return n;
	}

	/**
	 * A passagem vista de cima, em letras (para conferir o desenho sem o jogo): '#' a pista, ':' o acostamento, '='
	 * o trilho (a coroa), 'M' o pé do mastro, 'l' a lança presa (a projeção no chão), 'p' o pedaço ou a lança no chão,
	 * 'm' o mastro deitado, 'A' a placa de aviso.
	 */
	@Test
	void umaPassagemVistaDeCima() {
		for (Cena cena : new Cena[] {Cena.FECHADA, Cena.ABANDONADA, Cena.ARRASADA}) {
			CruzamentoDeNivel c = cruzamento(cena.ordinal() * 7 + 3);
			Plano p = SinalizacaoDaPassagem.planejar(c, SAL, ondulado(), new Desgaste(SAL), cena, false);
			double[] cp = Povoados.pontoNaEstacao(c.rodovia(), c.sRodovia());
			int cx = (int) Math.floor(cp[0]);
			int cz = (int) Math.floor(cp[1]);
			int raio = 16;
			char[][] m = new char[2 * raio + 1][2 * raio + 1];
			for (int dz = -raio; dz <= raio; dz++) {
				for (int dx = -raio; dx <= raio; dx++) {
					double x = cx + dx + 0.5;
					double z = cz + dz + 0.5;
					double l = Math.abs(Povoados.posicao(c.rodovia(), x, z).lado());
					double t = Math.abs(ladoNoTrilho(c.trilho(), x, z));
					m[dz + raio][dx + raio] = t <= 1.5 ? '=' : l < MEIA_PISTA ? '#' : l < BORDA ? ':' : '.';
				}
			}
			for (Mao mao : p.maos()) {
				FichaDaCancela f = mao.ficha();
				if (f != null && f.lancaNaCaixa()) {
					marcar(m, cx, cz, raio, mao, PoseDaCancela.pivo(f), PoseDaCancela.pontaDaLanca(f), 'l');
				}
				if (f != null && f.temPedaco()) {
					double[] e = PoseDaCancela.eixoDoPedaco(f);
					marcar(m, cx, cz, raio, mao, new double[] {e[0], e[1], e[2]}, new double[] {e[3], e[4], e[5]}, 'p');
				}
				if (f != null && f.mastroDeitado()) {
					double[] e = PoseDaCancela.eixoDoMastro(f);
					marcar(m, cx, cz, raio, mao, new double[] {e[0], e[1], e[2]}, new double[] {e[3], e[4], e[5]}, 'm');
				}
				int i = mao.z() - cz + raio;
				int j = mao.x() - cx + raio;
				if (i >= 0 && i < m.length && j >= 0 && j < m.length) {
					m[i][j] = 'M';
				}
			}
			StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "[desenho] %s, o trilho a %.0f°:%n", cena, c.teta()));
			for (char[] linha : m) {
				sb.append("[desenho] ").append(linha).append(System.lineSeparator());
			}
			for (Mao mao : p.maos()) {
				sb.append(String.format(Locale.ROOT, "[desenho] mão %+d: %s%n", mao.sigma(), mao.ficha()));
			}
			System.out.print(sb);
			assertEquals(cena, p.cena());
		}
	}

	private static void marcar(char[][] m, int cx, int cz, int raio, Mao mao, double[] a, double[] b, char letra) {
		for (double u = 0; u <= 1.0001; u += 0.05) {
			double x = mao.x() + a[0] + (b[0] - a[0]) * u;
			double z = mao.z() + a[2] + (b[2] - a[2]) * u;
			int i = (int) Math.floor(z) - cz + raio;
			int j = (int) Math.floor(x) - cx + raio;
			if (i >= 0 && i < m.length && j >= 0 && j < m.length) {
				m[i][j] = letra;
			}
		}
	}

	@Test
	void aDistanciaEntreSegmentos() {
		assertEquals(0, SinalizacaoDaPassagem.distancia(0, 0, 2, 2, 0, 2, 2, 0), 1e-12);
		assertEquals(1, SinalizacaoDaPassagem.distancia(0, 0, 2, 0, 0, 1, 2, 1), 1e-12);
		assertEquals(Math.sqrt(2), SinalizacaoDaPassagem.distancia(0, 0, 1, 0, 2, 1, 3, 1), 1e-12);
		assertEquals(2, SinalizacaoDaPassagem.escolher(0.5, new double[] {20, 20, 25, 20, 15}));
		assertEquals(1, SinalizacaoDaPassagem.escolher(0.0, new double[] {0, 50, 50}), "o peso zero nunca sai");
	}
}
