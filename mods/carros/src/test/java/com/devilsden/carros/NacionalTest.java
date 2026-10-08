package com.devilsden.carros;

import static com.devilsden.carros.DesenhoDoModelo.caixas;
import static com.devilsden.carros.DesenhoDoModelo.cruzam;
import static com.devilsden.carros.DesenhoDoModelo.cubos;
import static com.devilsden.carros.DesenhoDoModelo.noMundo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.DesenhoDoModelo.Caixa3;
import com.devilsden.carros.DesenhoDoModelo.Cubo;
import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * O NACIONAL (M4A2c, 08/10/2026; o plano do M4A2, 8.3: "as medidas; os comprimentos; a escada embutida; a textura em até 9 MB"): a
 * família jato_regional (a classe E175/E190, sem marca nem nome: FamiliaJatoRegional, de lab/veiculos/_jato_regional.py) na conta do
 * jogo. As medidas contra a referência (3%), os 2 comprimentos, a escada embutida da porta 1E (da soleira ao chão, em 50% das portas
 * abertas, só no avião de rodas), a textura da família, as juntas da fuselagem, as caixas e o dono de cada célula, a pose pelos 3 apoios
 * sem o desenho no chão, o espelho da asa e as colunas debaixo dela, e os esquemas nacionais (NA1 a NA8) com as variantes da pintura 2
 * que eles pedem. Os testes de cada tipo de avião do enum (o raio de 10 m, as faces, as formas, o desgaste, o destroço, a fuligem, a
 * cinta) são os do AvioesBaseTest, que cobre toda seção de avião.
 * <p>
 * TODO TESTE TEM DE PODER FALHAR (a crítica do M4A2): cada conferência é uma função que devolve a lista dos problemas; o teste confere os
 * dados de verdade (a lista vazia) e, uma vez, um dado estragado de propósito (a lista com o problema).
 */
class NacionalTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final FamiliaDeAviao JR = FamiliasNacionais.jatoRegional();
	/** A casca da fuselagem (px: lab/veiculos/_jato_regional.py, R) e a altura do eixo (Y_EIXO). */
	private static final double CASCA = 25.5;
	private static final double EIXO = 50;
	/** A tolerância das medidas contra a referência (o plano, 8.3). */
	static final double TOLERANCIA = 0.03;
	/** As referências (m; lab/veiculos/_jato_regional.py, REFERENCIA: o plano, 3.1, e o APM do E190): C x E x A do E175 e o C do E190. */
	static final double[] E175 = {31.68, 26.00, 9.73};
	static final double E190 = 36.24;
	/** O teto de textura da parte (o plano, 7.1: M4A2c, 9 MB; o P1 do dono ainda em aberto), em MB (10^6 bytes, como o doc 13 mede). */
	static final double TETO_DA_TEXTURA = 9.0;

	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	private static Montagem.Acabamento acabamento() {
		return Montagem.Acabamento.simples(0xD8D6CE, 0x2E4262, 1, 1, 0);
	}

	/** O avião montado: as partes e os Carros, na mesma ordem. */
	private record Aviao(List<Montagem.Parte> partes, List<Carro> secoes) {
		int[] ordens() {
			int[] o = new int[this.partes.size()];
			for (int i = 0; i < o.length; i++) {
				o[i] = this.partes.get(i).ordem();
			}
			return o;
		}
	}

	private static Aviao montar(int n, long semente, Montagem.Pose pose, boolean ponta, Function<Montagem.Parte, Montagem.Acabamento> ac) {
		List<Montagem.Parte> partes = Montagem.partes(JR, n, ponta, semente);
		List<Carro> c = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			c.add(Montagem.carro(p, pose, ac.apply(p), semente));
		}
		return new Aviao(partes, c);
	}

	private static Aviao montar(int n, long semente, Montagem.Pose pose) {
		return montar(n, semente, pose, true, p -> acabamento());
	}

	private static final Montagem.Pose[] POSES = {new Montagem.Pose(1000.3, 70.1, -500.7, 37, -4, 8), new Montagem.Pose(12.5, 64, 7.25, 180, 0, 0),
		new Montagem.Pose(-333.9, 90.4, 51.1, 251, 12, -170)};

	private static double dist(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}

	// ============================================================================================ os comprimentos

	/** A família: os 2 comprimentos (2 e 4 tonéis), a fuselagem em ordem e contígua, o longo 72 px (2 tonéis de 36) mais comprido. */
	private static List<String> familia(FamiliaDeAviao f) {
		List<String> p = new ArrayList<>();
		if (!f.comprimentos().equals(List.of(FamiliasNacionais.CURTO, FamiliasNacionais.LONGO))) {
			p.add("os comprimentos " + f.comprimentos());
			return p;
		}
		for (int n : f.comprimentos()) {
			List<FamiliaDeAviao.Secao> s = f.secoes(n);
			int toneis = 0;
			// a fuselagem: o nariz, os tonéis da frente, o tonel da asa, os de trás e a cauda, da frente para trás (o z crescendo)
			List<FamiliaDeAviao.Secao> fus = s.stream().filter(x -> x.papel().daFuselagem()).toList();
			if (fus.isEmpty() || fus.get(0).papel() != Papel.NARIZ || fus.get(fus.size() - 1).papel() != Papel.CAUDA
					|| fus.stream().filter(x -> x.papel() == Papel.TONEL_ASA).count() != 1) {
				p.add(n + " tonéis: a fuselagem sem o nariz na frente, a cauda atrás e um tonel da asa");
			}
			for (int i = 0; i + 1 < fus.size(); i++) {
				if (fus.get(i + 1).z() <= fus.get(i).z()) {
					p.add(n + " tonéis: a fuselagem fora de ordem em " + fus.get(i + 1).papel());
				}
			}
			for (FamiliaDeAviao.Secao x : s) {
				toneis += x.papel() == Papel.TONEL ? 1 : 0;
				if ((x.papel() == Papel.TONEL) != (x.tipo() == null)) {
					p.add(n + " tonéis: o tonel sem a variante pela montagem");
				}
				if (x.tipo() != null && (x.tipo().categoria != TipoDeCarro.Categoria.AVIAO || x.tipo().raio > 160 || x.tipo().massa <= 0)) {
					p.add(n + " tonéis: " + x.tipo() + " fora da regra da seção de avião");
				}
			}
			if (toneis != n) {
				p.add(n + " tonéis: " + toneis + " tonéis na lista");
			}
			if (f.apoios(n).size() != 12 || f.porta(n) == null || f.centro(n) == null) {
				p.add(n + " tonéis: os apoios, a porta ou o meio");
			}
		}
		double dz = f.secoes(FamiliasNacionais.LONGO).get(0).z() - f.secoes(FamiliasNacionais.CURTO).get(0).z();
		if (Math.abs(dz + 36) > 1e-9) {
			p.add("o nariz do longo a " + dz + " px do do curto (o tonel da frente a mais: -36)");
		}
		return p;
	}

	@Test
	void aFamiliaTemOsDoisComprimentos() {
		assertNotNull(JR, "a família jato_regional registrada");
		assertEquals(List.of(), familia(JR));
		assertEquals(List.of(TipoDeCarro.AVIAO_JR_TONEL_A, TipoDeCarro.AVIAO_JR_TONEL_B), JR.toneis(), "as duas variantes do tonel");
		// a prova: o curto com um tonel só
		FamiliaDeAviao.Construtor c = new FamiliaDeAviao.Construtor("prova").toneis(TipoDeCarro.AVIAO_JR_TONEL_A);
		for (int n : JR.comprimentos()) {
			int pula = n == FamiliasNacionais.CURTO ? 1 : -1;
			int i = 0;
			for (FamiliaDeAviao.Secao s : JR.secoes(n)) {
				if (i++ != pula) {
					c.secao(n, s.papel(), s.tipo(), s.x(), s.y(), s.z(), s.rolagem(), s.lado(), s.viravel());
				}
			}
			for (FamiliaDeAviao.Apoio a : JR.apoios(n)) {
				c.apoio(n, a.nome(), a.x(), a.y(), a.z());
			}
			double[] po = JR.porta(n);
			double[] ce = JR.centro(n);
			c.porta(n, po[0], po[1], po[2]).centro(n, ce[0], ce[1], ce[2]);
		}
		assertFalse(familia(c.pronta()).isEmpty(), "a prova dos tonéis");
	}

	// ============================================================================================ as medidas (3%)

	/** {o comprimento, a envergadura, a altura, o ponto mais baixo} do desenho do avião (blocos; o chão em y = 0 da pose). */
	private static double[] medidas(List<Carro> secoes) {
		double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (Carro c : secoes) {
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				for (int i = 0; i < 3; i++) {
					min[i] = Math.min(min[i], k.p()[i]);
					max[i] = Math.max(max[i], k.p()[i]);
				}
			}
		}
		return new double[] {max[2] - min[2], max[0] - min[0], max[1], min[1]};
	}

	/** As medidas fora da referência ('ref': C, E, A; NaN, sem conferir) mais que a TOLERANCIA, ou o avião fora do chão. */
	private static List<String> contra(String quem, double[] m, double[] ref) {
		List<String> p = new ArrayList<>();
		String[] nomes = {"o comprimento", "a envergadura", "a altura"};
		for (int i = 0; i < 3; i++) {
			if (!Double.isNaN(ref[i]) && Math.abs(m[i] / ref[i] - 1) > TOLERANCIA) {
				p.add(String.format(Locale.ROOT, "%s: %s %.2f m, a referência %.2f (%.1f%%)", quem, nomes[i], m[i], ref[i], 100 * (m[i] / ref[i] - 1)));
			}
		}
		if (Math.abs(m[3]) > 0.02) {
			p.add(String.format(Locale.ROOT, "%s: o ponto mais baixo a %.3f do chão", quem, m[3]));
		}
		return p;
	}

	@Test
	void asMedidasBatemComAReferencia() {
		Montagem.Pose d0 = new Montagem.Pose(0, 0, 0, 180, 0, 0);
		List<String> problemas = new ArrayList<>();
		double[] curto = medidas(montar(FamiliasNacionais.CURTO, 1, d0).secoes());
		double[] curtoSemPonta = medidas(montar(FamiliasNacionais.CURTO, 1, d0, false, p -> acabamento()).secoes());
		double[] longo = medidas(montar(FamiliasNacionais.LONGO, 1, d0).secoes());
		problemas.addAll(contra("o curto (E175)", curto, E175));
		problemas.addAll(contra("o curto sem a ponta curva", curtoSemPonta, new double[] {Double.NaN, E175[1], Double.NaN}));
		problemas.addAll(contra("o longo (E190)", longo, new double[] {E190, Double.NaN, Double.NaN}));
		System.out.println(String.format(Locale.ROOT, "[medidas] o curto %.2f x %.2f x %.2f m (sem a ponta curva, %.2f de envergadura); o longo %.2f m"
				+ " de comprimento", curto[0], curto[1], curto[2], curtoSemPonta[1], longo[0]));
		assertEquals(List.of(), problemas);
		// a prova: o longo contra a referência do curto, e o avião meio bloco acima do chão
		assertFalse(contra("prova", longo, E175).isEmpty(), "a prova da referência");
		assertFalse(contra("prova", new double[] {curto[0], curto[1], curto[2], 0.5}, E175).isEmpty(), "a prova do chão");
	}

	// ============================================================================================ a escada embutida

	/** O acabamento do nariz com a porta 1E aberta e a escada embutida ligada (o avião de rodas). */
	private static Function<Montagem.Parte, Montagem.Acabamento> comEscada() {
		return p -> p.secao().papel() == Papel.NARIZ ? acabamento().comPorta(0, -1).comExtras(p.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA), 0)
				: acabamento();
	}

	/** O pé da escada da ficha (FamiliasNacionais.peDaEscada) no mundo (blocos), na pose: {x0, z0, x1, z1}. */
	private static double[] peNoMundo(int n, Montagem.Pose pose) {
		double[] pe = FamiliasNacionais.peDaEscada(n);
		double[] a = pose.noMundo(pe[0], 0, pe[1]);
		double[] b = pose.noMundo(pe[2], 0, pe[3]);
		return new double[] {Math.min(a[0], b[0]), Math.min(a[2], b[2]), Math.max(a[0], b[0]), Math.max(a[2], b[2])};
	}

	/**
	 * A escada embutida do nariz no avião de rodas de nariz para o norte (o chão em 'chao'): o pé no chão (até 0,06 bloco dentro ou 0,02
	 * acima), o topo das longarinas na soleira (a menos de 1 px), toda ela do lado de fora do casco à esquerda (o oeste), no z do vão da
	 * porta, e o pé onde a ficha da família diz ('pe': peNoMundo).
	 */
	private static List<String> escada(Carro nariz, int n, double chao, double[] pe) {
		List<String> p = new ArrayList<>();
		double baixo = Double.MAX_VALUE;
		double topo = -Double.MAX_VALUE;
		double xMin = Double.MAX_VALUE;
		double xMax = -Double.MAX_VALUE;
		double zMin = Double.MAX_VALUE;
		double zMax = -Double.MAX_VALUE;
		int pontos = 0;
		for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(nariz)) {
			if (!k.cubo().startsWith("escada_")) {
				continue;
			}
			pontos++;
			double[] q = k.p();
			baixo = Math.min(baixo, q[1]);
			if (k.cubo().startsWith("escada_longarina")) {
				topo = Math.max(topo, q[1]);
			}
			xMin = Math.min(xMin, q[0]);
			xMax = Math.max(xMax, q[0]);
			zMin = Math.min(zMin, q[2]);
			zMax = Math.max(zMax, q[2]);
		}
		if (pontos == 0) {
			p.add(n + " tonéis: a escada não se desenha");
			return p;
		}
		double[] porta = JR.porta(n);
		if (baixo < chao - 0.06 || baixo > chao + 0.02) {
			p.add(String.format(Locale.ROOT, "%d tonéis: o pé da escada a %.3f do chão", n, baixo - chao));
		}
		if (Math.abs(topo - (chao + porta[1] / 16)) > 1.0 / 16) {
			p.add(String.format(Locale.ROOT, "%d tonéis: o topo da escada a %.3f, a soleira a %.3f", n, topo - chao, porta[1] / 16));
		}
		// o lado de fora à esquerda (o nariz para o norte: a esquerda do avião é o oeste, -x), no vão da porta (z)
		if (xMax > nariz.x() - (CASCA - 3) / 16) {
			p.add(String.format(Locale.ROOT, "%d tonéis: a escada entra no casco (x até %.3f do eixo)", n, xMax - nariz.x()));
		}
		if (Math.abs(xMin - pe[0]) > 2.0 / 16 || zMin < pe[1] - 0.01 || zMax > pe[3] + 0.01) {
			p.add(String.format(Locale.ROOT, "%d tonéis: a escada de x %.3f, z %.3f a %.3f; o pé da ficha em x %.3f, z %.3f a %.3f", n, xMin, zMin, zMax,
					pe[0], pe[1], pe[3]));
		}
		return p;
	}

	/** A fração das portas abertas com a escada (a regra 'r'), e os problemas dela: fora de 50% (±2), ou ligada onde não pode. */
	private static List<String> regraDaEscada(java.util.function.BiFunction<Montagem.Parte, Montagem.Acabamento, Montagem.Acabamento> r) {
		List<String> p = new ArrayList<>();
		Montagem.Parte nariz = Montagem.partes(JR, FamiliasNacionais.CURTO, true, 1).get(0);
		Montagem.Parte tonel = Montagem.partes(JR, FamiliasNacionais.CURTO, true, 1).get(1);
		int bit = nariz.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA);
		int com = 0;
		int vezes = 20000;
		for (int i = 0; i < vezes; i++) {
			com += (r.apply(nariz, acabamento().comPorta(0, -1)).extrasMais() & bit) != 0 ? 1 : 0;
			if ((r.apply(nariz, acabamento()).extrasMais() & bit) != 0) {
				p.add("a escada com a porta fechada");
				break;
			}
			if ((r.apply(nariz, acabamento().comPorta(0, -1).comExtras(0, nariz.tipo().bit("trem"))).extrasMais() & bit) != 0) {
				p.add("a escada no nariz sem o trem (de nariz no chão)");
				break;
			}
			if ((r.apply(nariz, acabamento().comPorta(0, 0)).extrasMais() & bit) != 0) {
				p.add("a escada na porta que falta");
				break;
			}
			if (r.apply(tonel, acabamento().comPorta(0, -1)).extrasMais() != 0) {
				p.add("a escada fora do nariz");
				break;
			}
		}
		double f = com / (double) vezes;
		System.out.println(String.format(Locale.ROOT, "[escada] a escada embutida em %.1f%% das portas 1E abertas", 100 * f));
		if (Math.abs(f - FamiliasNacionais.ESCADA_EMBUTIDA) > 0.02) {
			p.add(String.format(Locale.ROOT, "a escada em %.1f%% das portas abertas (o plano, 50%%)", 100 * f));
		}
		return p;
	}

	@Test
	void aEscadaEmbutidaVaiDaSoleiraAoChaoEmMetadeDasPortasAbertas() {
		List<String> problemas = new ArrayList<>();
		for (int n : JR.comprimentos()) {
			for (Montagem.Pose pose : new Montagem.Pose[] {new Montagem.Pose(10.25, 64, -3.5, 180, 0, 0), new Montagem.Pose(-77.1, 70, 12.6, 180, 0, 0)}) {
				// o nariz para o norte (o rumo 180: o espaço do avião é o do mundo, x para leste)
				Carro nariz = montar(n, 2, pose, true, comEscada()).secoes().get(0);
				problemas.addAll(escada(nariz, n, pose.y(), peNoMundo(n, pose)));
			}
			assertEquals(FamiliasNacionais.topoDaEscada(n), JR.porta(n)[1], 1e-9, "o topo da escada é a soleira da porta 1E");
		}
		assertEquals(List.of(), problemas);
		SplittableRandom q = new SplittableRandom(13);
		assertEquals(List.of(), regraDaEscada((p, a) -> FamiliasNacionais.comEscada(p, a, q)));
		// a prova: a escada meio bloco abaixo (no chão) e a regra que liga sempre
		Montagem.Pose pose = new Montagem.Pose(10.25, 64, -3.5, 180, 0, 0);
		Carro nariz = montar(FamiliasNacionais.CURTO, 2, pose, true, comEscada()).secoes().get(0);
		double[] pe = peNoMundo(FamiliasNacionais.CURTO, pose);
		assertFalse(escada(nariz.comLugar(nariz.x(), nariz.z(), nariz.chao() - 0.5), FamiliasNacionais.CURTO, pose.y(), pe).isEmpty(), "a prova do chão");
		assertFalse(regraDaEscada((p, a) -> a.comExtras(p.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA), 0)).isEmpty(), "a prova da regra");
	}

	// ============================================================================================ a textura

	/** A memória dos PNG de cada tipo (MB: largura x altura x 4, sem mipmap, como o doc 13 mede o jato_medio). */
	private static Map<TipoDeCarro, Double> textura(List<TipoDeCarro> tipos) throws IOException {
		Map<TipoDeCarro, Double> mb = new LinkedHashMap<>();
		List<Path> pngs;
		try (Stream<Path> s = Files.list(TEXTURAS)) {
			pngs = s.filter(x -> x.toString().endsWith(".png")).toList();
		}
		for (TipoDeCarro t : tipos) {
			double soma = 0;
			for (Path png : pngs) {
				if (png.getFileName().toString().startsWith(t.nome() + "_")) {
					BufferedImage img = ImageIO.read(png.toFile());
					soma += img.getWidth() * (double) img.getHeight() * 4;
				}
			}
			mb.put(t, soma / 1e6);
		}
		return mb;
	}

	private static List<String> teto(String quem, Map<TipoDeCarro, Double> mb, double teto) {
		double soma = mb.values().stream().mapToDouble(Double::doubleValue).sum();
		return soma > teto ? List.of(String.format(Locale.ROOT, "%s: %.2f MB (o teto, %.1f)", quem, soma, teto)) : List.of();
	}

	@Test
	void aTexturaDaFamiliaCabeNoTetoDaParte() throws IOException {
		Map<TipoDeCarro, Double> mb = textura(JR.tipos());
		double soma = mb.values().stream().mapToDouble(Double::doubleValue).sum();
		System.out.println(String.format(Locale.ROOT, "[textura] o jato_regional: %.2f MB (%s)", soma, mb.entrySet().stream()
				.map(e -> String.format(Locale.ROOT, "%s %.2f", e.getKey().nome(), e.getValue())).toList()));
		for (Map.Entry<TipoDeCarro, Double> e : mb.entrySet()) {
			assertTrue(e.getValue() > 0, e.getKey() + ": sem os PNG");
		}
		assertEquals(List.of(), teto("o jato_regional", mb, TETO_DA_TEXTURA));
		// a prova: o jato_medio (11,87 MB) no mesmo teto
		assertFalse(teto("o jato_medio", textura(FamiliasDeAviao.porId("jato_medio").tipos()), TETO_DA_TEXTURA).isEmpty(), "a prova do teto");
	}

	// ============================================================================================ as juntas da fuselagem

	/** Os cantos da casca no plano da junta (a ponta de trás de 'a', a da frente de 'b'; virada, a outra), no mundo (px). */
	private static List<double[]> pontaDaCasca(Montagem.Parte p, Carro c, boolean tras) throws IOException {
		boolean max = tras != p.virada();
		double zPonta = max ? -Double.MAX_VALUE : Double.MAX_VALUE;
		List<double[]> locais = new ArrayList<>();
		for (Cubo cubo : cubos(c.tipo())) {
			if (!cubo.normal() || cubo.emPrefixo("vidro_")) {
				continue;
			}
			for (double[] q : cubo.cantos()) {
				if (Math.hypot(q[0], q[1]) >= CASCA - 0.6) {
					locais.add(q);
					zPonta = max ? Math.max(zPonta, q[2]) : Math.min(zPonta, q[2]);
				}
			}
		}
		List<double[]> saida = new ArrayList<>();
		for (double[] q : locais) {
			if (Math.abs(q[2] - zPonta) < 0.01) {
				double[] w = noMundo(c, q);
				saida.add(new double[] {w[0] * 16, w[1] * 16, w[2] * 16});
			}
		}
		return saida;
	}

	private static double pior(List<double[]> a, List<double[]> b) {
		double pior = 0;
		for (double[] q : a) {
			double perto = Double.MAX_VALUE;
			for (double[] r : b) {
				perto = Math.min(perto, dist(q, r));
			}
			pior = Math.max(pior, perto);
		}
		return pior;
	}

	private static List<String> junta(Montagem.Parte pa, Carro a, Montagem.Parte pb, Carro b) throws IOException {
		List<String> p = new ArrayList<>();
		List<double[]> ca = pontaDaCasca(pa, a, true);
		List<double[]> cb = pontaDaCasca(pb, b, false);
		if (ca.size() < 60 || cb.size() < 60) {
			p.add(a.tipo() + " e " + b.tipo() + ": poucos cantos na junta (" + ca.size() + ", " + cb.size() + ")");
		}
		double pior = Math.max(pior(ca, cb), pior(cb, ca));
		if (pior >= 0.01) {
			p.add(a.tipo() + " e " + b.tipo() + ": um canto sem o par a " + String.format(Locale.ROOT, "%.4f", pior) + " px");
		}
		return p;
	}

	@Test
	void asJuntasDaFuselagemSeEncontramNaContaDoJogo() throws IOException {
		List<String> problemas = new ArrayList<>();
		int juntas = 0;
		for (int n : JR.comprimentos()) {
			for (long semente = 1; semente <= 4; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					for (int i = 0; i + 1 < a.partes().size(); i++) {
						Montagem.Parte pa = a.partes().get(i);
						Montagem.Parte pb = a.partes().get(i + 1);
						if (pa.secao().papel().daFuselagem() && pb.secao().papel().daFuselagem()) {
							problemas.addAll(junta(pa, a.secoes().get(i), pb, a.secoes().get(i + 1)));
							juntas++;
						}
					}
				}
			}
		}
		System.out.println("[juntas] o jato_regional: " + juntas + " juntas da fuselagem conferidas");
		assertTrue(juntas >= (3 + 5) * 4 * 3, "as juntas conferidas: " + juntas);
		assertEquals(List.of(), problemas);
		// a prova: a seção de trás 0,05 px fora do lugar
		Aviao a = montar(FamiliasNacionais.CURTO, 1, POSES[0]);
		Carro torta = a.secoes().get(2).comLugar(a.secoes().get(2).x() + 0.05 / 16, a.secoes().get(2).z(), a.secoes().get(2).chao());
		assertFalse(junta(a.partes().get(1), a.secoes().get(1), a.partes().get(2), torta).isEmpty(), "a prova da junta");
	}

	// ============================================================================================ as caixas, o dono e o bloco do meio

	/** As caixas de duas seções que se cruzam (mais que 0,02 px). */
	private static List<String> cruzadas(String quem, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		List<List<Caixa3>> cx = new ArrayList<>();
		for (Carro c : secoes) {
			cx.add(caixas(c));
		}
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				for (Caixa3 x : cx.get(i)) {
					for (Caixa3 y : cx.get(j)) {
						if (cruzam(x, y, 0.02 / 16)) {
							p.add(quem + ": " + x.dono() + " e " + y.dono());
						}
					}
				}
			}
		}
		return p;
	}

	/** Cada célula de uma seção só (o dono), e cada seção com uma célula dela na coluna do meio (o bloco do meio). */
	private static List<String> donos(String quem, List<Carro> secoes, int[] ordens, List<Set<Long>> donos) {
		List<String> p = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		for (int i = 0; i < secoes.size(); i++) {
			Carro c = secoes.get(i);
			boolean meio = false;
			for (long k : donos.get(i)) {
				if (!vistas.add(k)) {
					p.add(quem + ": a célula " + k + " em duas seções");
				}
				meio |= net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ();
			}
			if (!meio || !Pegada.temMeio(c)) {
				p.add(quem + ": " + c.tipo() + " sem o bloco do meio");
			}
		}
		return p;
	}

	/** As poses que a montagem gera (de rodas em 12 rumos, de nariz no chão, de barriga, no chão torto), com o acabamento de cada uma. */
	private record Cena(String nome, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> ac) {
	}

	private static Function<Montagem.Parte, Montagem.Acabamento> narizNoChao() {
		return p -> p.secao().papel() == Papel.NARIZ ? acabamento().comExtras(p.tipo().bit("trem_quebrado"), p.tipo().bit("trem")) : acabamento();
	}

	private static Function<Montagem.Parte, Montagem.Acabamento> deBarriga() {
		return p -> acabamento().comExtras(p.tipo().bit("trem_quebrado_e") | p.tipo().bit("trem_quebrado_d"),
				p.tipo().bit("trem") | p.tipo().bit("trem_e") | p.tipo().bit("trem_d")).comRodas(2);
	}

	private static Function<Montagem.Parte, Montagem.Acabamento> pernaQuebrada() {
		return p -> acabamento().comExtras(p.tipo().bit("trem_quebrado_e"), p.tipo().bit("trem_e"));
	}

	private static List<Cena> cenas(int n, PoseNosApoios.Chao chao) {
		List<Cena> c = new ArrayList<>();
		List<Montagem.Parte> partes = Montagem.partes(JR, n, true, 3);
		c.add(new Cena("de rodas", PoseNosApoios.resolver(JR, n, List.of("roda_nariz", "principal_e", "principal_d"), List.of(), null,
				PoseNosApoios.guardas(partes, p -> acabamento()), chao, 20.2, 31.7, 133, PoseNosApoios.Faixa.PARADO).pose(), p -> acabamento()));
		c.add(new Cena("de nariz no chão", PoseNosApoios.resolver(JR, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
				PoseNosApoios.guardas(partes, narizNoChao()), chao, 3.3, 4.4, 75, PoseNosApoios.Faixa.PARADO).pose(), narizNoChao()));
		c.add(new Cena("de barriga", PoseNosApoios.resolver(JR, n, List.of("nacele_e", "nacele_d", "barriga_nariz"),
				List.of("roda_nariz", "principal_e", "principal_d"), null, PoseNosApoios.guardas(partes, deBarriga()), chao, -7.1, 9.9, 200,
				PoseNosApoios.Faixa.PARADO).pose(), deBarriga()));
		c.add(new Cena("com a perna esquerda quebrada", PoseNosApoios.resolver(JR, n, List.of("roda_nariz", "principal_d", "nacele_e"),
				List.of("principal_e"), null, PoseNosApoios.guardas(partes, pernaQuebrada()), chao, 41.3, -12.8, 300, PoseNosApoios.Faixa.PARADO).pose(),
				pernaQuebrada()));
		return c;
	}

	@Test
	void asCaixasNaoSeCruzamECadaCelulaTemUmDonoEOBlocoDoMeio() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		int avioes = 0;
		for (int n : JR.comprimentos()) {
			List<Cena> cs = new ArrayList<>();
			for (int r = 0; r < 360; r += 30) {
				cs.add(new Cena("rumo " + r, new Montagem.Pose(100.3 + r, 64, -20.6, r, 0, 0), p -> acabamento()));
			}
			cs.addAll(cenas(n, plano));
			for (Montagem.Pose pose : POSES) {
				cs.add(new Cena("torta", pose, p -> acabamento()));
			}
			for (Cena c : cs) {
				for (long semente = 1; semente <= 2; semente++) {
					Aviao a = montar(n, semente, c.pose(), true, c.ac());
					String quem = n + " tonéis, " + c.nome();
					problemas.addAll(cruzadas(quem, a.secoes()));
					problemas.addAll(donos(quem, a.secoes(), a.ordens(), Montagem.donos(a.secoes(), a.ordens())));
					avioes++;
				}
			}
		}
		assertTrue(avioes >= 2 * 19 * 2, "os aviões conferidos: " + avioes);
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: uma seção repetida (as caixas se cruzam) e sem os donos (sem o bloco do meio)
		Aviao a = montar(FamiliasNacionais.CURTO, 1, POSES[1]);
		List<Carro> repetida = new ArrayList<>(a.secoes());
		repetida.add(a.secoes().get(2).comLugar(a.secoes().get(2).x() + 0.3, a.secoes().get(2).z(), a.secoes().get(2).chao()));
		assertFalse(cruzadas("prova", repetida).isEmpty(), "a prova das caixas");
		List<Set<Long>> vazios = new ArrayList<>();
		for (int i = 0; i < a.secoes().size(); i++) {
			vazios.add(Set.of());
		}
		assertFalse(donos("prova", a.secoes(), a.ordens(), vazios).isEmpty(), "a prova do bloco do meio");
	}

	// ============================================================================================ a pose pelos 3 apoios

	/** Os pontos do desenho que entram no chão mais que 0,06 bloco (as guardas seguem o desenho a ~0,5 px). */
	private static List<String> noChao(String quem, List<Carro> secoes, PoseNosApoios.Chao chao) {
		List<String> p = new ArrayList<>();
		for (Carro s : secoes) {
			for (DesenhoDoModelo.Canto c : DesenhoDoModelo.cantosDesenhados(s)) {
				double f = c.p()[1] - chao.altura(c.p()[0], c.p()[2]);
				if (f < -0.06) {
					p.add(String.format(Locale.ROOT, "%s: %s/%s a %.3f do chão", quem, s.tipo(), c.cubo(), f));
					break;
				}
			}
		}
		return p;
	}

	@Test
	void aPoseNosTresApoiosNaoEnterraODesenho() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.06 * x - 0.04 * z;
		Map<String, double[]> angulos = new LinkedHashMap<>();
		for (int n : JR.comprimentos()) {
			for (PoseNosApoios.Chao chao : List.of(plano, torto)) {
				for (Cena c : cenas(n, chao)) {
					Aviao a = montar(n, 3, c.pose(), true, c.ac());
					problemas.addAll(noChao(n + " tonéis, " + c.nome(), a.secoes(), chao));
					if (chao == plano) {
						angulos.put(n + " tonéis, " + c.nome(), new double[] {c.pose().inclinacao(), c.pose().rolagem()});
					}
				}
			}
		}
		System.out.println("[apoios] " + angulos.entrySet().stream().map(e -> String.format(Locale.ROOT, "%s: inclinação %.1f, rolagem %.1f",
				e.getKey(), e.getValue()[0], e.getValue()[1])).toList());
		assertEquals(List.of(), problemas);
		// o de nariz no chão desce o nariz (a inclinação negativa: o nariz para baixo, a convenção da pose)
		double[] nariz = angulos.get(FamiliasNacionais.CURTO + " tonéis, de nariz no chão");
		assertTrue(nariz[0] < -1, "o nariz no chão desce: " + nariz[0]);
		// a prova: o avião de nariz no chão 0,3 bloco mais baixo
		Cena c = cenas(FamiliasNacionais.CURTO, plano).get(1);
		List<Carro> baixas = new ArrayList<>();
		for (Carro s : montar(FamiliasNacionais.CURTO, 3, c.pose(), true, c.ac()).secoes()) {
			baixas.add(s.comLugar(s.x(), s.z(), s.chao() - 0.3));
		}
		assertFalse(noChao("prova", baixas, plano).isEmpty(), "a prova do chão");
	}

	// ============================================================================================ a asa: o espelho e as colunas

	/** O ponto da planta (px, a peça em escala cheia, y 0) no mundo (blocos). */
	private static double[] planta(Carro c, double[] p) {
		double[] w = Postura.matriz(c).noMundo(p[0] / 16, 0, p[1] / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/**
	 * A asa direita é a esquerda espelhada no plano do eixo do avião (x = 'eixoX', na pose de nariz para o norte; a menos de 0,01 px) e
	 * a raiz das duas fica dentro da casca (sem fresta).
	 */
	private static List<String> espelho(Carro esq, Carro dir, double[][] pl, double eixoX, double eixoY) {
		List<String> p = new ArrayList<>();
		for (double[] q : pl) {
			double[] e = planta(esq, q);
			double[] d = planta(dir, q);
			double[] espelhado = {2 * eixoX - e[0], e[1], e[2]};
			if (dist(espelhado, d) * 16 >= 0.01) {
				p.add(esq.tipo() + ": o ponto " + java.util.Arrays.toString(q) + " a " + dist(espelhado, d) * 16 + " px do espelho");
			}
		}
		for (Carro c : new Carro[] {esq, dir}) {
			for (int k : new int[] {0, 3}) {
				double[] r = planta(c, pl[k]);
				double dy = (r[1] - eixoY) * 16;
				double meia = Math.sqrt(Math.max(0, CASCA * CASCA - dy * dy));
				if (Math.abs((r[0] - eixoX) * 16) >= meia) {
					p.add(String.format(Locale.ROOT, "a raiz da asa fora da casca (%.2f px, a casca em %.2f)", (r[0] - eixoX) * 16, meia));
				}
			}
		}
		return p;
	}

	/** As colunas inteiras debaixo da planta da asa sem célula de nenhuma seção. */
	private static List<String> debaixoDaAsa(Carro c, double[][] pl, Set<Long> colunas) {
		List<double[]> poligono = new ArrayList<>();
		for (double[] q : pl) {
			double[] w = planta(c, q);
			poligono.add(new double[] {w[0], w[2]});
		}
		double area = 0;
		for (int i = 0; i < poligono.size(); i++) {
			double[] a = poligono.get(i);
			double[] b = poligono.get((i + 1) % poligono.size());
			area += a[0] * b[1] - b[0] * a[1];
		}
		if (area < 0) {
			java.util.Collections.reverse(poligono);
		}
		double[] min = {Double.MAX_VALUE, Double.MAX_VALUE};
		double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] q : poligono) {
			for (int i = 0; i < 2; i++) {
				min[i] = Math.min(min[i], q[i]);
				max[i] = Math.max(max[i], q[i]);
			}
		}
		List<String> p = new ArrayList<>();
		int dentro = 0;
		for (int x = (int) Math.floor(min[0]); x <= max[0]; x++) {
			for (int z = (int) Math.floor(min[1]); z <= max[1]; z++) {
				boolean todo = true;
				for (double[] q : new double[][] {{x, z}, {x + 1, z}, {x + 1, z + 1}, {x, z + 1}}) {
					for (int i = 0; i < poligono.size() && todo; i++) {
						double[] a = poligono.get(i);
						double[] b = poligono.get((i + 1) % poligono.size());
						todo = (b[0] - a[0]) * (q[1] - a[1]) - (b[1] - a[1]) * (q[0] - a[0]) >= 0;
					}
				}
				if (!todo) {
					continue;
				}
				dentro++;
				if (!colunas.contains(((long) x << 32) ^ (z & 0xFFFFFFFFL))) {
					p.add(c.tipo() + ": a coluna " + x + "," + z + " debaixo da asa sem célula");
				}
			}
		}
		if (dentro == 0) {
			p.add(c.tipo() + ": nenhuma coluna inteira debaixo da planta");
		}
		return p;
	}

	@Test
	void aAsaDireitaEOEspelhoDaEsquerdaEDebaixoDelaTemCelula() {
		List<String> problemas = new ArrayList<>();
		double[][] pl = JR.planta(TipoDeCarro.AVIAO_JR_ASA);
		assertNotNull(pl, "a planta da asa na família");
		Carro esq = null;
		Carro dir = null;
		for (int n : JR.comprimentos()) {
			for (Montagem.Pose pose : new Montagem.Pose[] {new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), new Montagem.Pose(10.3, 64, -7.7, 180, 0, 0)}) {
				Aviao a = montar(n, 11, pose);
				Set<Long> colunas = new HashSet<>();
				for (Carro c : a.secoes()) {
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						colunas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
					}
				}
				for (int i = 0; i < a.partes().size(); i++) {
					FamiliaDeAviao.Secao s = a.partes().get(i).secao();
					if (s.papel() == Papel.ASA_EXT) {
						problemas.addAll(debaixoDaAsa(a.secoes().get(i), pl, colunas));
						if (s.lado() < 0) {
							esq = a.secoes().get(i);
						} else {
							dir = a.secoes().get(i);
						}
					}
				}
				problemas.addAll(espelho(esq, dir, pl, pose.x(), pose.y() + EIXO / 16));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a asa direita com a rolagem 0,1 grau a mais, e sem as células debaixo dela
		assertFalse(espelho(esq, dir.comAngulos(dir.inclinacao(), dir.rolagem() + 0.1F), pl, 10.3, 64 + EIXO / 16).isEmpty(), "a prova do espelho");
		assertFalse(debaixoDaAsa(esq, pl, Set.of()).isEmpty(), "a prova das colunas");
	}

	// ============================================================================================ os esquemas nacionais

	/** O número de variantes da pintura 2 (os PNG <tipo>_pintura2_<k>.png de 1 em diante). */
	private static int variantes(TipoDeCarro t) {
		int k = 0;
		while (Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + (k + 1) + ".png"))) {
			k++;
		}
		return k;
	}

	/** Os esquemas pedindo uma variante que o tipo da seção não tem (o rosa e preto do jogo), ou repetidos, ou com nome fora de NA. */
	private static List<String> esquemas(List<PinturasDeAviao.Esquema> lista, Map<TipoDeCarro, Integer> tem) {
		List<String> p = new ArrayList<>();
		Set<String> vistos = new HashSet<>();
		for (PinturasDeAviao.Esquema e : lista) {
			if (!e.nome().matches("NA\\d+")) {
				p.add("o nome " + e.nome());
			}
			if (!vistos.add(e.corpo() + "/" + e.cor2() + "/" + e.cauda() + "/" + e.casco() + "/" + e.nacele())) {
				p.add(e.nome() + ": igual a outro esquema");
			}
			int[] cores = PinturasDeAviao.cores(e, new SplittableRandom(e.nome().hashCode()));
			for (int n : JR.comprimentos()) {
				for (FamiliaDeAviao.Secao s : JR.secoes(n)) {
					TipoDeCarro t = s.tipo() != null ? s.tipo() : JR.toneis().get(1);
					int v = PinturasDeAviao.daSecao(e, cores, s.papel()).variante();
					if (v > tem.getOrDefault(t, 0)) {
						p.add(e.nome() + ": " + t + " sem a variante " + v + " (tem " + tem.getOrDefault(t, 0) + ")");
					}
				}
			}
		}
		return p;
	}

	@Test
	void osEsquemasNacionaisTemAsVariantesNoJatoRegional() {
		Map<TipoDeCarro, Integer> tem = new LinkedHashMap<>();
		for (TipoDeCarro t : JR.tipos()) {
			tem.put(t, variantes(t));
		}
		List<PinturasDeAviao.Esquema> lista = FamiliasNacionais.esquemas();
		assertEquals(8, lista.size(), "os 8 esquemas nacionais");
		assertEquals(List.of(), esquemas(lista, tem));
		System.out.println("[esquemas] as variantes da pintura 2 do jato_regional: " + tem);
		// a prova: a deriva sem a variante 4 (a dividida) e um esquema repetido
		Map<TipoDeCarro, Integer> menos = new LinkedHashMap<>(tem);
		menos.put(TipoDeCarro.AVIAO_JR_DERIVA, 3);
		assertFalse(esquemas(lista, menos).isEmpty(), "a prova da variante");
		List<PinturasDeAviao.Esquema> repetida = new ArrayList<>(lista);
		repetida.add(lista.get(0));
		assertFalse(esquemas(repetida, tem).isEmpty(), "a prova do repetido");
	}
}
