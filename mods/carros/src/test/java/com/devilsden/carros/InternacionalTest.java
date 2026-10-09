package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.DesenhoDoModelo.Caixa3;
import com.devilsden.carros.DesenhoDoModelo.Cubo;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.povoado.Aeroportos;

/**
 * O INTERNACIONAL (M4A2d, 08/10/2026; o plano do M4A2, 8.3, e a crítica do plano): a família jato_largo, o widebody bimotor (o 767 e
 * o A330 de referência, sem marca nem nome), na conta do jogo. Os testes da base (o AvioesBaseTest) já cobrem toda seção de avião do
 * enum (o raio de 10 m, as células e o bloco do meio em 432 poses, as formas, o desgaste); este cobre o que é da família e da
 * geometria dela (a casca de 45 px, não a de 31,5 do jato médio):
 * <ul>
 * <li>a família inteira, os 3 comprimentos (55, 61,5 e 68 m) e a ASA AMARRADA AO COMPRIMENTO (a crítica, 20: a curta no curto, a
 * longa no médio e no longo);</li>
 * <li>os TRUQUES DE 4 RODAS no chão (e as duas rodas do nariz);</li>
 * <li>as DUAS ENVERGADURAS, 47,6 m ±1% e 60,3 m ±1% (com a aleta e sem ela), medidas no desenho, e as do FamiliasInternacionais (o
 * dado da regra da vizinha que a parte e2 lê);</li>
 * <li>a REGRA DA VIZINHA nas posições de 48 m do pátio internacional (o dono, P2: "Vizinha fica vazia"): dois curtos lado a lado
 * cabem; o médio e o longo, só com a vizinha vazia;</li>
 * <li>a TEXTURA da família em até 16 MB (o plano, 7.1; a crítica, 3);</li>
 * <li>as juntas, a cinta, o espelho e as junções dos 3 painéis da asa, as caixas e as faces das seções vizinhas, o dono de cada célula
 * e o bloco do meio, as colunas debaixo da asa, a pose pelos 3 apoios com as guardas e a fuligem do queimado, na geometria da família.</li>
 * </ul>
 * TODO TESTE TEM DE PODER FALHAR (a crítica): cada conferência devolve a lista dos problemas; o teste confere os dados de verdade (a
 * lista vazia) e, uma vez, um dado estragado de propósito.
 */
class InternacionalTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final FamiliaDeAviao JL = FamiliasDeAviao.porId(FamiliasInternacionais.JATO_LARGO);
	/** A casca da fuselagem (px: lab/veiculos/_jato_largo.py, R e T) e a altura do eixo (Y_EIXO). */
	static final double CASCA = 45;
	static final double ESPESSURA = 2;
	static final double EIXO = 88;
	/** As envergaduras da referência (m): o 767-300 e o A330. */
	static final double CURTA = 47.6;
	static final double LONGA = 60.3;
	/** Os comprimentos da referência (m) de 3, 4 e 5 tonéis. */
	static final Map<Integer, Double> COMPRIMENTOS = Map.of(3, 55.0, 4, 61.5, 5, 68.0);
	/** O teto da textura da família (MB; o plano, 7.1). */
	static final double TETO_DA_TEXTURA = 16.0;
	private static final Montagem.Pose[] POSES = {new Montagem.Pose(1000.3, 70.1, -500.7, 37, -4, 8), new Montagem.Pose(12.5, 64, 7.25, 180, 0, 0),
		new Montagem.Pose(-333.9, 90.4, 51.1, 251, 12, -170)};

	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	private static Montagem.Acabamento acabamento() {
		return Montagem.Acabamento.simples(0xD8D6CE, 0x3F5C80, 1, 1, 0);
	}

	private record Aviao(List<Montagem.Parte> partes, List<Carro> secoes) {
		int[] ordens() {
			int[] o = new int[this.partes.size()];
			for (int i = 0; i < o.length; i++) {
				o[i] = this.partes.get(i).ordem();
			}
			return o;
		}
	}

	private static Aviao montar(FamiliaDeAviao f, int n, long semente, Montagem.Pose pose, boolean ponta,
			Function<Montagem.Parte, Montagem.Acabamento> ac) {
		List<Montagem.Parte> partes = Montagem.partes(f, n, ponta, semente);
		List<Carro> c = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			c.add(Montagem.carro(p, pose, ac.apply(p), semente));
		}
		return new Aviao(partes, c);
	}

	private static Aviao montar(int n, long semente, Montagem.Pose pose) {
		return montar(JL, n, semente, pose, true, p -> acabamento());
	}

	private static double dist(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}

	// ============================================================================================ a família e os comprimentos

	@Test
	void aFamiliaEstaInteiraEAAsaVaiComOComprimento() {
		assertNotNull(JL, "a família jato_largo registrada");
		assertEquals(List.of(3, 4, 5), JL.comprimentos(), "o curto, o médio e o longo");
		assertEquals(List.of(), inteira(JL));
		for (int n : JL.comprimentos()) {
			double c = comprimento(n);
			System.out.println(String.format(Locale.ROOT, "[jato_largo] %d tonéis: %d seções, %.2f m de comprimento (a referência %.1f)", n,
					JL.secoes(n).size(), c, COMPRIMENTOS.get(n)));
			assertEquals(COMPRIMENTOS.get(n), c, COMPRIMENTOS.get(n) * 0.01, n + " tonéis: o comprimento");
		}
		// a prova: a família com a asa curta no avião de 4 tonéis (a de 47,6 m na fuselagem de 61,5: a crítica, 20) e sem as plantas
		FamiliaDeAviao.Construtor torta = new FamiliaDeAviao.Construtor("prova").toneis(TipoDeCarro.AVIAO_JL_TONEL_A, TipoDeCarro.AVIAO_JL_TONEL_B);
		for (FamiliaDeAviao.Secao s : JL.secoes(4)) {
			TipoDeCarro t = s.tipo() == TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA ? TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA : s.tipo();
			torta.secao(4, s.papel(), t, s.x(), s.y(), s.z(), s.rolagem(), s.lado(), s.viravel());
		}
		for (FamiliaDeAviao.Apoio a : JL.apoios(4)) {
			torta.apoio(4, a.nome(), a.x(), a.y(), a.z());
		}
		double[] p = JL.porta(4);
		double[] c = JL.centro(4);
		List<String> problemas = inteira(torta.porta(4, p[0], p[1], p[2]).centro(4, c[0], c[1], c[2]).pronta());
		assertTrue(problemas.size() >= 2, "a prova da família: " + problemas);
	}

	/** A família tem os apoios, a fuselagem da frente para trás, o lado de cada peça, as plantas e a asa do comprimento? */
	private static List<String> inteira(FamiliaDeAviao f) {
		List<String> p = new ArrayList<>();
		for (int n : f.comprimentos()) {
			Set<String> nomes = new HashSet<>();
			for (FamiliaDeAviao.Apoio a : f.apoios(n)) {
				nomes.add(a.nome());
			}
			if (!nomes.containsAll(List.of("roda_nariz", "principal_e", "principal_d", "radome", "barriga_nariz", "barriga", "nacele_e", "nacele_d",
					"ponta_e", "ponta_d", "barriga_cauda", "cone_cauda"))) {
				p.add(n + ": os apoios " + nomes);
			}
			if (f.secoes(n).size() != 14 + n) {
				p.add(n + ": " + f.secoes(n).size() + " seções (o plano: 17 a 19)");
			}
			double z = -Double.MAX_VALUE;
			TipoDeCarro externa = n <= 3 ? TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA : TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA;
			int externas = 0;
			for (FamiliaDeAviao.Secao s : f.secoes(n)) {
				if (s.papel().daFuselagem()) {
					if (s.z() <= z) {
						p.add(n + ": a fuselagem fora da ordem em " + s);
					}
					z = s.z();
				}
				if ((s.papel().espelhada() || s.papel() == Papel.MOTOR) != (s.lado() != 0)) {
					p.add(s + ": o lado");
				}
				if ((s.papel() == Papel.TONEL) != (s.tipo() == null)) {
					p.add(s + ": só o tonel escolhe a variante");
				}
				if (s.papel() == Papel.ASA_EXT) {
					externas++;
					if (s.tipo() != externa) {
						p.add(n + " tonéis: a asa de fora " + s.tipo() + " (a do comprimento é " + externa + ")");
					}
				}
			}
			if (externas != 2) {
				p.add(n + ": " + externas + " asas de fora");
			}
		}
		for (TipoDeCarro t : List.of(TipoDeCarro.AVIAO_JL_ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA,
				TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA)) {
			if (f.planta(t) == null) {
				p.add(f.id() + ": sem a planta de " + t);
			}
		}
		return p;
	}

	/** O comprimento do avião de n tonéis (m), no desenho: da ponta do nariz ao fim da cauda (o nariz para o norte). */
	private static double comprimento(int n) {
		Aviao a = montar(n, 1, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		for (int i = 0; i < a.secoes().size(); i++) {
			if (!a.partes().get(i).secao().papel().daFuselagem()) {
				continue;
			}
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(a.secoes().get(i))) {
				if (!k.acessorio()) {
					z0 = Math.min(z0, k.p()[2]);
					z1 = Math.max(z1, k.p()[2]);
				}
			}
		}
		return z1 - z0;
	}

	// ============================================================================================ os truques de 4 rodas

	private static final Pattern RODA = Pattern.compile("roda_([ed])(\\d)(\\d)_pneu");
	private static final Pattern RODA_DO_NARIZ = Pattern.compile("roda_n[ed]_pneu");

	@Test
	void osTruquesDeQuatroRodasFicamNoChao() {
		List<String> problemas = new ArrayList<>();
		for (int n : JL.comprimentos()) {
			problemas.addAll(rodas(montar(n, 2, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0)), 64));
		}
		assertEquals(List.of(), problemas);
		// as provas: o avião 0,2 bloco acima do chão, e os pneus murchos (o aro, 1,5 px menor: as rodas do truque não encostam)
		assertFalse(rodas(montar(3, 2, new Montagem.Pose(0.5, 64.2, 0.5, 180, 0, 0)), 64).isEmpty(), "a prova da altura");
		assertFalse(rodas(montar(JL, 3, 2, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), true, p -> acabamento().comRodas(1)), 64).isEmpty(),
				"a prova dos pneus");
	}

	/**
	 * As rodas do avião montado de rodas: 4 de cada lado no truque (2 eixos de 2 rodas: 2 z e 2 x diferentes), 2 no nariz, e o fundo de
	 * cada uma (o desenho do pneu) a menos de 0,05 bloco do chão.
	 */
	private static List<String> rodas(Aviao a, double chao) {
		List<String> p = new ArrayList<>();
		Map<String, double[]> fundo = new TreeMap<>();
		int doNariz = 0;
		for (Carro c : a.secoes()) {
			Map<String, Double> porCubo = new HashMap<>();
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				if (RODA.matcher(k.cubo()).matches() || RODA_DO_NARIZ.matcher(k.cubo()).matches()) {
					porCubo.merge(k.cubo(), k.p()[1], Math::min);
				}
			}
			for (Map.Entry<String, Double> e : porCubo.entrySet()) {
				if (Math.abs(e.getValue() - chao) > 0.05) {
					p.add(c.tipo() + "/" + e.getKey() + ": o pneu a " + String.format(Locale.ROOT, "%.3f", e.getValue() - chao) + " do chão");
				}
				Matcher m = RODA.matcher(e.getKey());
				if (m.matches()) {
					fundo.put(e.getKey(), new double[] {e.getValue()});
				} else {
					doNariz++;
				}
			}
		}
		for (String lado : new String[] {"e", "d"}) {
			Set<String> eixos = new HashSet<>();
			Set<String> doEixo = new HashSet<>();
			int n = 0;
			for (String r : fundo.keySet()) {
				Matcher m = RODA.matcher(r);
				if (m.matches() && m.group(1).equals(lado)) {
					n++;
					eixos.add(m.group(2));
					doEixo.add(m.group(3));
				}
			}
			if (n != 4 || eixos.size() != 2 || doEixo.size() != 2) {
				p.add("o truque " + lado + ": " + n + " rodas, " + eixos.size() + " eixos (o truque de 4 rodas: 2 eixos de 2)");
			}
		}
		if (doNariz != 2) {
			p.add("o nariz com " + doNariz + " rodas");
		}
		return p;
	}

	// ============================================================================================ as duas envergaduras

	@Test
	void asDuasEnvergadurasBatemComAReferenciaEComOFamiliasInternacionais() {
		List<String> problemas = new ArrayList<>();
		for (int n : JL.comprimentos()) {
			for (boolean aleta : new boolean[] {true, false}) {
				double e = envergadura(montar(JL, n, 3, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), aleta, p -> acabamento()));
				double alvo = n <= 3 ? CURTA : LONGA;
				System.out.println(String.format(Locale.ROOT, "[jato_largo] %d tonéis, %s a aleta: a envergadura %.3f m (a referência %.1f, %+.2f%%; o"
						+ " FamiliasInternacionais, %.3f)", n, aleta ? "com" : "sem", e, alvo, 100 * (e / alvo - 1), FamiliasInternacionais.envergadura(n, aleta)));
				problemas.addAll(envergadura(n + " tonéis" + (aleta ? "" : " sem a aleta"), e, alvo, FamiliasInternacionais.envergadura(n, aleta)));
			}
		}
		assertEquals(List.of(), problemas);
		// as provas: a asa curta conferida com a longa (a crítica, 20), e o dado do FamiliasInternacionais 0,1 m fora do desenho
		double curta = envergadura(montar(3, 3, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0)));
		assertFalse(envergadura("prova", curta, LONGA, curta).isEmpty(), "a prova da referência");
		assertFalse(envergadura("prova", curta, CURTA, curta + 0.1).isEmpty(), "a prova do dado");
	}

	/** A envergadura do avião montado (m): de ponta a ponta do desenho das asas (as peles, as barras, a tampa e a aleta). */
	private static double envergadura(Aviao a) {
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		for (int i = 0; i < a.secoes().size(); i++) {
			Papel papel = a.partes().get(i).secao().papel();
			if (papel != Papel.ASA_INT && papel != Papel.ASA_EXT) {
				continue;
			}
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(a.secoes().get(i))) {
				x0 = Math.min(x0, k.p()[0]);
				x1 = Math.max(x1, k.p()[0]);
			}
		}
		return x1 - x0;
	}

	/** A envergadura medida a ±1% da referência e a menos de 0,05 m do dado do FamiliasInternacionais. */
	private static List<String> envergadura(String quem, double medida, double alvo, double dado) {
		List<String> p = new ArrayList<>();
		if (Math.abs(medida / alvo - 1) > 0.01) {
			p.add(String.format(Locale.ROOT, "%s: a envergadura %.3f m, fora de %.1f ±1%%", quem, medida, alvo));
		}
		if (Math.abs(medida - dado) > 0.05) {
			p.add(String.format(Locale.ROOT, "%s: a envergadura %.3f m e a do FamiliasInternacionais %.3f", quem, medida, dado));
		}
		return p;
	}

	// ============================================================================================ a regra da vizinha

	@Test
	void aRegraDaVizinhaNasPosicoesDoPatioInternacional() {
		int largura = Aeroportos.Medidas.de(Aeroportos.Classe.INTERNACIONAL, 0.5, 0.5).larguraPosicao();
		assertEquals(48, largura, "a posição do pátio internacional");
		// dois curtos (a asa de 47,6 m) lado a lado, nas posições de 48: não se encostam (a CaixaAlta com a FOLGA do pátio)
		assertFalse(lado(3, 3, largura), "dois curtos lado a lado");
		// o médio e o longo (a asa de 60,3 m) com um vizinho na posição do lado: se encostam; com a vizinha vazia (a 2 posições), não
		for (int n : new int[] {4, 5}) {
			assertTrue(lado(n, 3, largura), n + " tonéis e um curto na vizinha");
			assertTrue(lado(n, n, largura), n + " tonéis e outro igual na vizinha");
			assertFalse(lado(n, n, 2 * largura), n + " tonéis com a vizinha vazia");
		}
		// o dado que a parte e2 lê dá a mesma resposta
		assertTrue(FamiliasInternacionais.cabeComAVizinha(3, largura, NoAeroporto.FOLGA), "o curto cabe com a vizinha");
		assertFalse(FamiliasInternacionais.cabeComAVizinha(4, largura, NoAeroporto.FOLGA), "o médio não cabe com a vizinha");
		assertFalse(FamiliasInternacionais.cabeComAVizinha(5, largura, NoAeroporto.FOLGA), "o longo não cabe com a vizinha");
		// a ponta da caixa da colisão fica na ponta do desenho (a regra da vizinha da e2 conta as caixas): a meia envergadura das caixas
		// a menos de 0,25 m da do desenho (as caixas arredondam para fora; as da aleta, em degrau, passam até ~0,15 m da ponta dela)
		for (int n : JL.comprimentos()) {
			double meia = 0;
			for (CaixaAlta c : CaixaAlta.doAviao(montar(n, 4, new Montagem.Pose(0, 64, 0, 180, 0, 0)).secoes())) {
				for (double[] k : c.caixa().cantos()) {
					meia = Math.max(meia, Math.abs(k[0]));
				}
			}
			System.out.println(String.format(Locale.ROOT, "[jato_largo] %d tonéis: as caixas vão a %.3f m do eixo (a meia envergadura do desenho, %.3f)", n,
					meia, FamiliasInternacionais.envergadura(n) / 2));
			assertTrue(Math.abs(meia - FamiliasInternacionais.envergadura(n) / 2) < 0.25, n + ": as caixas na ponta da asa: " + meia);
		}
		// a prova: dois curtos a 47,5 blocos se encostam
		assertTrue(lado(3, 3, largura - 0.5), "a prova da vizinha");
	}

	/** Dois aviões lado a lado, os meios a 'distancia' blocos, no mesmo rumo e na mesma linha: as caixas se encostam? */
	private static boolean lado(int n1, int n2, double distancia) {
		List<CaixaAlta> a = CaixaAlta.doAviao(montar(n1, 5, new Montagem.Pose(100.5, 64, 200.5, 180, 0, 0)).secoes());
		List<CaixaAlta> b = CaixaAlta.doAviao(montar(n2, 6, new Montagem.Pose(100.5 + distancia, 64, 200.5, 180, 0, 0)).secoes());
		return CaixaAlta.cruzam(a, b, NoAeroporto.FOLGA);
	}

	// ============================================================================================ a textura

	@Test
	void aTexturaDaFamiliaCabeNoTeto() throws IOException {
		double[] mb = textura(false);
		System.out.println(String.format(Locale.ROOT, "[jato_largo] a textura: %.3f MB em %d PNG (o teto, %.0f MB)", mb[0], (int) mb[1], TETO_DA_TEXTURA));
		assertTrue(mb[1] >= 12 * 7, "os PNG da família: " + mb[1]);
		assertTrue(mb[0] <= TETO_DA_TEXTURA, "a textura do jato_largo: " + mb[0] + " MB");
		// a prova: sem a pintura 2 em meia resolução (as variantes do tamanho da pintura), passaria do teto
		double[] cheia = textura(true);
		System.out.println(String.format(Locale.ROOT, "[jato_largo] a prova: com a pintura 2 cheia, %.3f MB", cheia[0]));
		assertTrue(cheia[0] > TETO_DA_TEXTURA, "a prova da textura: " + cheia[0]);
	}

	/** A soma dos PNG do jato_largo (MB: RGBA sem mipmap) e quantos; 'cheia': as variantes da pintura 2 contadas do tamanho da pintura. */
	private static double[] textura(boolean cheia) throws IOException {
		long bytes = 0;
		int quantos = 0;
		Map<String, int[]> pintura = new HashMap<>();
		List<Path> pngs;
		try (Stream<Path> s = Files.list(TEXTURAS)) {
			pngs = s.filter(p -> p.getFileName().toString().startsWith("aviao_jl_")).sorted().toList();
		}
		for (Path p : pngs) {
			String nome = p.getFileName().toString();
			if (nome.endsWith("_pintura.png")) {
				BufferedImage img = ImageIO.read(p.toFile());
				pintura.put(nome.substring(0, nome.length() - "_pintura.png".length()), new int[] {img.getWidth(), img.getHeight()});
			}
		}
		for (Path p : pngs) {
			String nome = p.getFileName().toString();
			BufferedImage img = ImageIO.read(p.toFile());
			long b = 4L * img.getWidth() * img.getHeight();
			int i = nome.indexOf("_pintura2_");
			if (cheia && i > 0) {
				int[] wh = pintura.get(nome.substring(0, i));
				b = 4L * wh[0] * wh[1];
			}
			bytes += b;
			quantos++;
		}
		return new double[] {bytes / 1e6, quantos};
	}

	// ============================================================================================ as juntas e a cinta

	@Test
	void asJuntasDaFuselagemSeEncontramNaContaDoJogo() throws IOException {
		List<String> problemas = new ArrayList<>();
		int juntas = 0;
		double pior = 0;
		for (int n : JL.comprimentos()) {
			for (long semente = 1; semente <= 3; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					for (int i = 0; i + 1 < a.partes().size(); i++) {
						Montagem.Parte pa = a.partes().get(i);
						Montagem.Parte pb = a.partes().get(i + 1);
						if (!pa.secao().papel().daFuselagem() || !pb.secao().papel().daFuselagem()) {
							continue;
						}
						List<double[]> ca = pontaDaCasca(pa, a.secoes().get(i), true);
						List<double[]> cb = pontaDaCasca(pb, a.secoes().get(i + 1), false);
						problemas.addAll(junta(a.secoes().get(i).tipo() + " e " + a.secoes().get(i + 1).tipo(), ca, cb));
						pior = Math.max(pior, Math.max(pior(ca, cb), pior(cb, ca)));
						juntas++;
					}
				}
			}
		}
		System.out.println(String.format(Locale.ROOT, "[jato_largo] %d juntas da fuselagem, o pior canto a %.5f px do par", juntas, pior));
		assertTrue(juntas >= 3 * 3 * 3 * 5, "as juntas conferidas: " + juntas);
		assertEquals(List.of(), problemas);
		// a prova: a seção de trás 0,05 px fora do lugar
		Aviao a = montar(3, 1, POSES[0]);
		Carro torta = a.secoes().get(2).comLugar(a.secoes().get(2).x() + 0.05 / 16, a.secoes().get(2).z(), a.secoes().get(2).chao());
		assertFalse(junta("prova", pontaDaCasca(a.partes().get(1), a.secoes().get(1), true), pontaDaCasca(a.partes().get(2), torta, false)).isEmpty(),
				"a prova da junta");
	}

	/** Os cantos da casca no plano da junta (a ponta de trás de 'c', ou a da frente; virada, a outra), no mundo (px). */
	private static List<double[]> pontaDaCasca(Montagem.Parte p, Carro c, boolean tras) throws IOException {
		boolean max = tras != p.virada();
		double zPonta = max ? -Double.MAX_VALUE : Double.MAX_VALUE;
		List<double[]> locais = new ArrayList<>();
		for (Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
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
				double[] w = DesenhoDoModelo.noMundo(c, q);
				saida.add(new double[] {w[0] * 16, w[1] * 16, w[2] * 16});
			}
		}
		return saida;
	}

	private static List<String> junta(String quem, List<double[]> ca, List<double[]> cb) {
		List<String> p = new ArrayList<>();
		if (ca.size() < 60 || cb.size() < 60) {
			p.add(quem + ": poucos cantos na junta (" + ca.size() + ", " + cb.size() + ")");
		}
		for (double pior : new double[] {pior(ca, cb), pior(cb, ca)}) {
			if (pior >= 0.01) {
				p.add(quem + ": um canto sem o par a " + String.format(Locale.ROOT, "%.4f", pior) + " px");
			}
		}
		return p;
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

	@Test
	void aCintaFicaDentroDaEspessuraDaCascaEUmaPorJunta() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : JL.tipos()) {
			if (papel(t).daFuselagem()) {
				problemas.addAll(cintas(t, DesenhoDoModelo.cubos(t)));
			}
		}
		assertEquals(List.of(), problemas);
		for (int n : JL.comprimentos()) {
			for (long semente = 0; semente < 50; semente++) {
				List<Montagem.Parte> partes = Montagem.partes(JL, n, true, semente);
				for (int i = 0; i + 1 < partes.size(); i++) {
					Montagem.Parte a = partes.get(i);
					Montagem.Parte b = partes.get(i + 1);
					if (!a.secao().papel().daFuselagem() || !b.secao().papel().daFuselagem()) {
						continue;
					}
					int naJunta = (a.extras() & a.tipo().bit(a.virada() ? "cinta_frente" : "cinta_tras")) != 0 ? 1 : 0;
					naJunta += (b.extras() & b.tipo().bit(b.virada() ? "cinta_tras" : "cinta_frente")) != 0 ? 1 : 0;
					assertEquals(1, naJunta, n + " tonéis, " + a.tipo() + " e " + b.tipo() + ": as cintas da junta");
				}
			}
		}
		// a prova: o tonel com a cinta do jato médio (a face de fora a 30 px do eixo, dentro da cabine do jato largo)
		List<Cubo> doJm = new ArrayList<>();
		for (Cubo c : DesenhoDoModelo.cubos(TipoDeCarro.AVIAO_JM_TONEL_A)) {
			if (c.extra() != null && c.extra().startsWith("extra_cinta")) {
				doJm.add(c);
			}
		}
		assertFalse(cintas(TipoDeCarro.AVIAO_JL_TONEL_A, doJm).isEmpty(), "a prova da cinta");
	}

	/** O papel do tipo na família jato_largo. */
	private static Papel papel(TipoDeCarro t) {
		if (JL.toneis().contains(t)) {
			return Papel.TONEL;
		}
		for (int n : JL.comprimentos()) {
			for (FamiliaDeAviao.Secao s : JL.secoes(n)) {
				if (s.tipo() == t) {
					return s.papel();
				}
			}
		}
		throw new IllegalArgumentException(t + " sem papel no jato_largo");
	}

	/** A cinta (a do AvioesBaseTest, na casca de 45 px): só a face de fora, entre R - T + 0,2 e R - FUNDO_DA_CINTA, os cantos dentro. */
	private static List<String> cintas(TipoDeCarro t, List<Cubo> cubos) {
		List<String> p = new ArrayList<>();
		int quantas = 0;
		for (Cubo c : cubos) {
			if (c.extra() == null || !c.extra().startsWith("extra_cinta")) {
				continue;
			}
			quantas++;
			for (String f : new String[] {"north", "south", "east", "west", "down"}) {
				if (!c.nula(f)) {
					p.add(t + "/" + c.nome() + ": a face " + f + " da cinta se desenha");
				}
			}
			double[][] q = c.face("up");
			double r = Math.hypot((q[0][0] + q[1][0] + q[2][0] + q[3][0]) / 4, (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4);
			if (r < CASCA - ESPESSURA + 0.2 || r > CASCA - AvioesBaseTest.FUNDO_DA_CINTA + 1e-6) {
				p.add(t + "/" + c.nome() + ": a face de fora da cinta a " + String.format(Locale.ROOT, "%.2f", r) + " px do eixo");
				break;
			}
			for (double[] k : q) {
				if (Math.hypot(k[0], k[1]) > CASCA - 0.2) {
					p.add(t + "/" + c.nome() + ": um canto da cinta fora da casca");
					break;
				}
			}
		}
		if (quantas == 0) {
			p.add(t + ": sem a cinta");
		}
		return p;
	}

	// ============================================================================================ o espelho e os 3 painéis da asa

	@Test
	void oEspelhoEAsJuncoesDosTresPaineisDaAsa() {
		List<String> problemas = new ArrayList<>();
		Montagem.Pose pose = new Montagem.Pose(0, 0, 0, 180, 0, 0);
		for (int n : JL.comprimentos()) {
			Map<String, Carro> pecas = pecas(montar(n, 7, pose));
			TipoDeCarro externa = n <= 3 ? TipoDeCarro.AVIAO_JL_ASA_EXT_CURTA : TipoDeCarro.AVIAO_JL_ASA_EXT_LONGA;
			List<TipoDeCarro> asa = List.of(TipoDeCarro.AVIAO_JL_ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, externa);
			for (TipoDeCarro t : List.of(TipoDeCarro.AVIAO_JL_ASA_INT, TipoDeCarro.AVIAO_JL_ASA_MEIO, externa, TipoDeCarro.AVIAO_JL_PROFUNDOR)) {
				double[][] pl = t == TipoDeCarro.AVIAO_JL_PROFUNDOR ? null : JL.planta(t);
				if (pl != null) {
					problemas.addAll(espelho(pecas.get(t + "e"), pecas.get(t + "d"), pl));
				}
			}
			for (String lado : new String[] {"e", "d"}) {
				// a ponta de cada painel (os pontos 1 e 2 da planta: o bordo de ataque e o de fuga) na raiz do de fora (0 e 3)
				for (int i = 0; i + 1 < asa.size(); i++) {
					double[][] pa = JL.planta(asa.get(i));
					double[][] pb = JL.planta(asa.get(i + 1));
					Carro ca = pecas.get(asa.get(i) + lado);
					Carro cb = pecas.get(asa.get(i + 1) + lado);
					if (dist(planta(ca, pa[1]), planta(cb, pb[0])) * 16 >= 0.01 || dist(planta(ca, pa[2]), planta(cb, pb[3])) * 16 >= 0.01) {
						problemas.add(n + " tonéis, lado " + lado + ": a ponta de " + asa.get(i) + " longe da raiz de " + asa.get(i + 1));
					}
				}
				// a raiz da asa de dentro dentro da casca
				double[][] pi = JL.planta(TipoDeCarro.AVIAO_JL_ASA_INT);
				for (int k : new int[] {0, 3}) {
					double[] r = planta(pecas.get(TipoDeCarro.AVIAO_JL_ASA_INT + lado), pi[k]);
					double dy = r[1] * 16 - EIXO;
					if (Math.abs(r[0] * 16) >= Math.sqrt(CASCA * CASCA - dy * dy)) {
						problemas.add(n + " tonéis, lado " + lado + ": a raiz da asa fora da casca (" + r[0] * 16 + " px)");
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a asa do meio direita com a rolagem 0,1 grau a mais
		Map<String, Carro> pecas = pecas(montar(4, 7, pose));
		Carro dir = pecas.get(TipoDeCarro.AVIAO_JL_ASA_MEIO + "d");
		Carro torta = dir.comAngulos(dir.inclinacao(), dir.rolagem() + 0.1F);
		assertFalse(espelho(pecas.get(TipoDeCarro.AVIAO_JL_ASA_MEIO + "e"), torta, JL.planta(TipoDeCarro.AVIAO_JL_ASA_MEIO)).isEmpty(), "a prova do espelho");
	}

	/** As peças planas do avião, pelo tipo e o lado ("e" ou "d"). */
	private static Map<String, Carro> pecas(Aviao a) {
		Map<String, Carro> m = new HashMap<>();
		for (int i = 0; i < a.partes().size(); i++) {
			FamiliaDeAviao.Secao s = a.partes().get(i).secao();
			if (s.lado() != 0) {
				m.put(a.partes().get(i).tipo() + (s.lado() < 0 ? "e" : "d"), a.secoes().get(i));
			}
		}
		return m;
	}

	/** O ponto da planta (px, a peça em escala cheia, y 0) no mundo (blocos). */
	private static double[] planta(Carro c, double[] p) {
		double[] w = Postura.matriz(c).noMundo(p[0] / 16, 0, p[1] / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	private static List<String> espelho(Carro esq, Carro dir, double[][] planta) {
		List<String> p = new ArrayList<>();
		for (double[] q : planta) {
			double[] e = planta(esq, q);
			double[] d = planta(dir, q);
			if (dist(new double[] {-e[0], e[1], e[2]}, d) * 16 >= 0.01) {
				p.add(esq.tipo() + ": o ponto da planta a " + dist(new double[] {-e[0], e[1], e[2]}, d) * 16 + " px do espelho");
			}
		}
		return p;
	}

	// ============================================================================================ as caixas e as faces das vizinhas

	@Test
	void asCaixasDeSecoesVizinhasNaoSeCruzam() {
		List<String> problemas = new ArrayList<>();
		for (int n : JL.comprimentos()) {
			for (Montagem.Pose pose : POSES) {
				problemas.addAll(cruzadas(n + " tonéis", montar(n, 5, pose).secoes()));
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: uma seção contra ela mesma deslocada meio bloco
		Carro c = montar(3, 5, POSES[1]).secoes().get(0);
		assertFalse(cruzadas("prova", List.of(c, c.comLugar(c.x() + 0.5, c.z(), c.chao()))).isEmpty(), "a prova das caixas");
	}

	private static List<String> cruzadas(String quem, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		List<List<Caixa3>> caixas = new ArrayList<>();
		for (Carro c : secoes) {
			caixas.add(DesenhoDoModelo.caixas(c));
		}
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				for (Caixa3 x : caixas.get(i)) {
					for (Caixa3 y : caixas.get(j)) {
						if (DesenhoDoModelo.cruzam(x, y, 0.02 / 16)) {
							p.add(quem + ": " + x.dono() + " e " + y.dono());
						}
					}
				}
			}
		}
		return p;
	}

	/** Uma face pintada no mundo (px): os 4 cantos (recuados 0,01 px), a normal, o plano e o quanto vai em cada eixo. */
	private record Face(String dono, double[][] cantos, double[] normal, double d, double[] min, double[] max) {
	}

	private static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	private static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	private static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}

	/** As faces pintadas do Carro (a forma normal, com os acessórios dele, sem o vidro trincado e o de perto), no mundo. */
	private static List<Face> facesPintadas(Carro c) throws IOException {
		List<Face> f = new ArrayList<>();
		for (Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
			String e = cubo.extra();
			if (cubo.forma() > 0 || cubo.em("vidro_trincado") || cubo.emPrefixo("perto_") || e != null && (c.extras() & c.tipo().bit(e.substring(6))) == 0) {
				continue;
			}
			for (String nome : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (cubo.nula(nome)) {
					continue;
				}
				double[][] q = cubo.face(nome);
				double[][] w = new double[4][];
				for (int i = 0; i < 4; i++) {
					double[] m = DesenhoDoModelo.noMundo(c, q[i]);
					w[i] = new double[] {m[0] * 16, m[1] * 16, m[2] * 16};
				}
				double[] u = sub(w[1], w[0]);
				double[] v = sub(w[3], w[0]);
				double[] n = cruz(u, v);
				double t = Math.sqrt(dot(n, n));
				double lu = Math.sqrt(dot(u, u));
				double lv = Math.sqrt(dot(v, v));
				if (t < 1e-9 || lu < 0.03 || lv < 0.03) {
					continue;
				}
				double[] eu = {u[0] / lu * 0.01, u[1] / lu * 0.01, u[2] / lu * 0.01};
				double[] ev = {v[0] / lv * 0.01, v[1] / lv * 0.01, v[2] / lv * 0.01};
				double[][] r = {{w[0][0] + eu[0] + ev[0], w[0][1] + eu[1] + ev[1], w[0][2] + eu[2] + ev[2]},
					{w[1][0] - eu[0] + ev[0], w[1][1] - eu[1] + ev[1], w[1][2] - eu[2] + ev[2]},
					{w[2][0] - eu[0] - ev[0], w[2][1] - eu[1] - ev[1], w[2][2] - eu[2] - ev[2]},
					{w[3][0] + eu[0] - ev[0], w[3][1] + eu[1] - ev[1], w[3][2] + eu[2] - ev[2]}};
				double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
				double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
				for (double[] k : r) {
					for (int i = 0; i < 3; i++) {
						min[i] = Math.min(min[i], k[i]);
						max[i] = Math.max(max[i], k[i]);
					}
				}
				n = new double[] {n[0] / t, n[1] / t, n[2] / t};
				f.add(new Face(c.tipo() + "/" + cubo.nome() + "/" + nome, r, n, dot(n, r[0]), min, max));
			}
		}
		return f;
	}

	/** As faces pintadas de 'a' e de 'b' no mesmo plano (a menos de 0,01 px) com área em comum (o z-fighting). */
	private static List<String> brigas(List<Face> a, List<Face> b) {
		// a grade de 8 px (x e z) pelas faces de 'b' (a do AvioesBaseTest)
		Map<Long, List<Face>> grade = new HashMap<>();
		for (Face g : b) {
			for (long k : chaves(g.min(), g.max())) {
				grade.computeIfAbsent(k, x -> new ArrayList<>()).add(g);
			}
		}
		List<String> p = new ArrayList<>();
		Set<String> vistas = new HashSet<>();
		for (Face f : a) {
			Set<Face> perto = new HashSet<>();
			for (long k : chaves(f.min(), f.max())) {
				perto.addAll(grade.getOrDefault(k, List.of()));
			}
			for (Face g : perto) {
				if (!vistas.add(f.dono() + "|" + g.dono())) {
					continue;
				}
				boolean longe = false;
				for (int i = 0; i < 3; i++) {
					longe |= f.min()[i] > g.max()[i] + 0.01 || g.min()[i] > f.max()[i] + 0.01;
				}
				if (longe || Math.abs(Math.abs(dot(f.normal(), g.normal())) - 1) > 1e-6 || Math.abs(dot(f.normal(), g.cantos()[0]) - f.d()) > 0.01) {
					continue;
				}
				double area = areaComum(f, g);
				if (area > 0.01) {
					p.add(f.dono() + " e " + g.dono() + String.format(Locale.ROOT, " (%.2f px²)", area));
				}
			}
		}
		return p;
	}

	private static List<Long> chaves(double[] min, double[] max) {
		List<Long> k = new ArrayList<>();
		for (int x = (int) Math.floor(min[0] / 8); x <= (int) Math.floor(max[0] / 8); x++) {
			for (int z = (int) Math.floor(min[2] / 8); z <= (int) Math.floor(max[2] / 8); z++) {
				k.add(((long) x << 32) ^ (z & 0xFFFFFFFFL));
			}
		}
		return k;
	}

	private static double areaComum(Face f, Face g) {
		double[] n = f.normal();
		double[] u = Math.abs(n[0]) < 0.9 ? cruz(n, new double[] {1, 0, 0}) : cruz(n, new double[] {0, 1, 0});
		double tu = Math.sqrt(dot(u, u));
		u = new double[] {u[0] / tu, u[1] / tu, u[2] / tu};
		double[] v = cruz(n, u);
		List<double[]> pa = new ArrayList<>();
		List<double[]> pb = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			pa.add(new double[] {dot(f.cantos()[i], u), dot(f.cantos()[i], v)});
			pb.add(new double[] {dot(g.cantos()[i], u), dot(g.cantos()[i], v)});
		}
		anti(pa);
		anti(pb);
		List<double[]> r = pa;
		for (int i = 0; i < pb.size() && !r.isEmpty(); i++) {
			double[] e0 = pb.get(i);
			double[] e1 = pb.get((i + 1) % pb.size());
			List<double[]> saida = new ArrayList<>();
			for (int j = 0; j < r.size(); j++) {
				double[] p = r.get(j);
				double[] q = r.get((j + 1) % r.size());
				double sp = lado(e0, e1, p);
				double sq = lado(e0, e1, q);
				if (sp >= 0) {
					saida.add(p);
				}
				if (sp >= 0 != sq >= 0) {
					double t = sp / (sp - sq);
					saida.add(new double[] {p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1])});
				}
			}
			r = saida;
		}
		return Math.abs(area(r));
	}

	private static double lado(double[] a, double[] b, double[] p) {
		return (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]);
	}

	private static double area(List<double[]> p) {
		double s = 0;
		for (int i = 0; i < p.size(); i++) {
			double[] a = p.get(i);
			double[] b = p.get((i + 1) % p.size());
			s += a[0] * b[1] - b[0] * a[1];
		}
		return s / 2;
	}

	private static void anti(List<double[]> p) {
		if (area(p) < 0) {
			java.util.Collections.reverse(p);
		}
	}

	/** As seções vizinhas (as caixas das faces se tocam). */
	private static boolean vizinhas(List<Face> a, List<Face> b) {
		double[][] ea = envelope(a);
		double[][] eb = envelope(b);
		for (int i = 0; i < 3; i++) {
			if (ea[0][i] > eb[1][i] + 0.05 || eb[0][i] > ea[1][i] + 0.05) {
				return false;
			}
		}
		return true;
	}

	private static double[][] envelope(List<Face> fs) {
		double[][] e = {{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE}, {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE}};
		for (Face f : fs) {
			for (int i = 0; i < 3; i++) {
				e[0][i] = Math.min(e[0][i], f.min()[i]);
				e[1][i] = Math.max(e[1][i], f.max()[i]);
			}
		}
		return e;
	}

	@Test
	void nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano() throws IOException {
		List<String> problemas = new ArrayList<>();
		int pares = 0;
		for (int n : JL.comprimentos()) {
			Aviao a = montar(n, 3, POSES[0]);
			List<List<Face>> faces = new ArrayList<>();
			for (Carro c : a.secoes()) {
				faces.add(facesPintadas(c));
			}
			for (int i = 0; i < faces.size(); i++) {
				for (int j = i + 1; j < faces.size(); j++) {
					if (vizinhas(faces.get(i), faces.get(j))) {
						pares++;
						problemas.addAll(brigas(faces.get(i), faces.get(j)));
					}
				}
			}
		}
		assertTrue(pares >= 3 * 12, "os pares de vizinhas: " + pares);
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: uma seção contra ela mesma
		List<Face> tonel = facesPintadas(montar(3, 3, POSES[0]).secoes().get(1));
		assertFalse(brigas(tonel, tonel.subList(0, 40)).isEmpty(), "a prova das faces");
	}

	// ============================================================================================ o dono, o bloco do meio, a asa

	@Test
	void cadaCelulaTemUmDonoSoEToDaSecaoGanhaOBlocoDoMeio() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.06 * x - 0.04 * z;
		int avioes = 0;
		for (int n : JL.comprimentos()) {
			List<Montagem.Pose> poses = new ArrayList<>(List.of(POSES));
			for (int r = 0; r < 360; r += 45) {
				poses.add(new Montagem.Pose(100.3 + r, 64, -20.6, r, 0, 0));
			}
			poses.add(PoseNosApoios.resolver(JL, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null, plano, 3.3, 4.4, 75,
					PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JL, n, List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
					null, plano, -7.1, 9.9, 200, PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JL, n, List.of("roda_nariz", "principal_e", "principal_d"), null, torto, 20.2, 31.7, 133,
					PoseNosApoios.Faixa.PARADO).pose());
			for (Montagem.Pose pose : poses) {
				Aviao a = montar(n, 1 + avioes % 3, pose);
				problemas.addAll(donosEMeio(a.secoes(), a.ordens(), avioes % 4 == 0));
				avioes++;
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: sem as células da coluna do meio (os donos vazios)
		Aviao a = montar(3, 1, POSES[1]);
		List<Set<Long>> vazias = new ArrayList<>();
		for (int i = 0; i < a.secoes().size(); i++) {
			vazias.add(Set.of());
		}
		assertFalse(colunasDoMeio(a.secoes(), vazias).isEmpty(), "a prova do bloco do meio");
	}

	/**
	 * Cada célula com um dono só (as partes da Montagem.donos não se cruzam e cobrem todas), toda seção com uma célula dela na coluna do
	 * meio, e (se 'quebrar') o desmontar de cada seção tira exatamente as células dela (Montagem.queSaem).
	 */
	private static List<String> donosEMeio(List<Carro> secoes, int[] ordens, boolean quebrar) {
		List<String> p = new ArrayList<>();
		List<Set<Long>> donos = Montagem.donos(secoes, ordens);
		Set<Long> todas = new HashSet<>();
		int soma = 0;
		for (int i = 0; i < secoes.size(); i++) {
			soma += donos.get(i).size();
			for (Pegada.Celula cel : Pegada.celulas(secoes.get(i))) {
				todas.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
			}
			if (!Pegada.temMeio(secoes.get(i))) {
				p.add(secoes.get(i).tipo() + ": sem a coluna do meio");
			}
		}
		if (soma != todas.size()) {
			p.add("as células com dono " + soma + " e as do avião " + todas.size());
		}
		p.addAll(colunasDoMeio(secoes, donos));
		if (quebrar) {
			for (int i = 0; i < secoes.size(); i++) {
				List<Carro> outras = new ArrayList<>(secoes);
				outras.remove(i);
				int[] ord = new int[outras.size()];
				for (int j = 0, k = 0; j < secoes.size(); j++) {
					if (j != i) {
						ord[k++] = ordens[j];
					}
				}
				Set<Long> saem = new HashSet<>();
				for (int[] cel : Montagem.queSaem(secoes.get(i), ordens[i], outras, ord)) {
					saem.add(Montagem.chave(cel[0], cel[1], cel[2]));
				}
				if (!saem.equals(donos.get(i))) {
					p.add(secoes.get(i).tipo() + ": o desmontar tira " + saem.size() + " células, a seção tem " + donos.get(i).size());
				}
			}
		}
		return p;
	}

	private static List<String> colunasDoMeio(List<Carro> secoes, List<Set<Long>> donos) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			Carro c = secoes.get(i);
			boolean tem = false;
			for (long k : donos.get(i)) {
				tem |= net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ();
			}
			if (!tem) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": a coluna do meio é de outra seção");
			}
		}
		return p;
	}

	@Test
	void todaColunaDebaixoDaAsaTemCelula() {
		List<String> problemas = new ArrayList<>();
		for (int n : JL.comprimentos()) {
			for (Montagem.Pose pose : new Montagem.Pose[] {new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), new Montagem.Pose(10.3, 64, -7.7, 180, 0, 0)}) {
				Aviao a = montar(n, 11, pose);
				Set<Long> colunas = colunas(a.secoes());
				for (int i = 0; i < a.partes().size(); i++) {
					double[][] pl = JL.planta(a.partes().get(i).tipo());
					if (pl != null) {
						problemas.addAll(debaixoDaAsa(a.secoes().get(i), pl, colunas));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as células, a coluna falta
		Aviao a = montar(4, 11, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		int asa = 0;
		while (JL.planta(a.partes().get(asa).tipo()) == null) {
			asa++;
		}
		assertFalse(debaixoDaAsa(a.secoes().get(asa), JL.planta(a.partes().get(asa).tipo()), Set.of()).isEmpty(), "a prova da asa");
	}

	private static Set<Long> colunas(List<Carro> secoes) {
		Set<Long> s = new HashSet<>();
		for (Carro c : secoes) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				s.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
		}
		return s;
	}

	/** Toda coluna inteira debaixo da planta (o quadrado de 1 bloco dentro dela) tem célula de alguma seção? */
	private static List<String> debaixoDaAsa(Carro c, double[][] planta, Set<Long> colunas) {
		List<double[]> poligono = new ArrayList<>();
		for (double[] q : planta) {
			double[] w = planta(c, q);
			poligono.add(new double[] {w[0], w[2]});
		}
		anti(poligono);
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
						todo = lado(poligono.get(i), poligono.get((i + 1) % poligono.size()), q) >= 0;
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

	// ============================================================================================ a pose pelos 3 apoios

	private record Caso(String nome, List<String> apoios, List<String> ausentes, Function<Montagem.Parte, Montagem.Acabamento> mexer,
			java.util.function.Predicate<Montagem.Pose> sentido) {
	}

	private static Function<Montagem.Parte, Montagem.Acabamento> trem(String[] menos, String[] mais) {
		return p -> {
			int m = 0;
			for (String n : menos) {
				m |= p.tipo().bit(n);
			}
			int x = 0;
			for (String n : mais) {
				x |= p.tipo().bit(n);
			}
			return acabamento().comExtras(x, m);
		};
	}

	/** O ponto mais fundo do desenho do avião (blocos acima do chão: negativo entra) e o cubo dele. */
	private static Object[] fundoDoDesenho(List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> mexer, Montagem.Pose pose,
			PoseNosApoios.Chao chao) {
		double fundo = Double.MAX_VALUE;
		String quem = null;
		for (Montagem.Parte p : partes) {
			Carro c = Montagem.carro(p, pose, mexer.apply(p), 1);
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				double f = k.p()[1] - chao.altura(k.p()[0], k.p()[2]);
				if (f < fundo) {
					fundo = f;
					quem = c.tipo() + "/" + k.cubo();
				}
			}
		}
		return new Object[] {fundo, quem};
	}

	@Test
	void aPoseComAsGuardasNaoEnterraODesenho() {
		List<Caso> casos = List.of(
				new Caso("nariz no chão", List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"),
						trem(new String[] {"trem"}, new String[] {"trem_quebrado"}), p -> p.inclinacao() < -2),
				new Caso("de barriga", List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
						trem(new String[] {"trem", "trem_e", "trem_d"}, new String[] {"trem_quebrado_e", "trem_quebrado_d"}), p -> p.y() < 64 - 0.3),
				new Caso("a perna esquerda quebrada", List.of("roda_nariz", "principal_d", "nacele_e"), List.of("principal_e"),
						trem(new String[] {"trem_e"}, new String[] {"trem_quebrado_e"}), p -> p.rolagem() < -2),
				new Caso("de rodas", List.of("roda_nariz", "principal_e", "principal_d"), List.of(), trem(new String[0], new String[0]),
						p -> Math.abs(p.inclinacao()) < 2 && Math.abs(p.rolagem()) < 2));
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.03 * (x - 10) - 0.02 * (z - 20);
		List<String> problemas = new ArrayList<>();
		for (int n : JL.comprimentos()) {
			List<Montagem.Parte> partes = Montagem.partes(JL, n, true, 5);
			for (Caso k : casos) {
				for (PoseNosApoios.Chao chao : List.of(plano, torto)) {
					PoseNosApoios.Resultado r = PoseNosApoios.resolver(JL, n, k.apoios(), k.ausentes(), null, PoseNosApoios.guardas(partes, k.mexer()), chao,
							10.5, 20.5, 167, PoseNosApoios.Faixa.PARADO);
					Object[] f = fundoDoDesenho(partes, k.mexer(), r.pose(), chao);
					if (chao == plano) {
						System.out.println(String.format(Locale.ROOT, "[jato_largo, apoios] %d tonéis, %s: apoios %s, inclinação %.2f, rolagem %.2f, o"
								+ " desenho a %.3f do chão (%s)", n, k.nome(), r.apoios(), r.pose().inclinacao(), r.pose().rolagem(), (double) f[0], f[1]));
					}
					if ((double) f[0] < -AvioesBaseTest.ENTRA_NO_CHAO) {
						problemas.add(n + " tonéis, " + k.nome() + ": " + f[1] + " a " + f[0] + " do chão");
					}
					if ((double) f[0] > 0.2) {
						problemas.add(n + " tonéis, " + k.nome() + ": o avião no ar (" + f[0] + ")");
					}
					if (r.vao() > 0.01 || r.folgaDosOutros() < -PoseNosApoios.FOLGA) {
						problemas.add(n + " tonéis, " + k.nome() + ": o vão " + r.vao() + ", a folga dos outros " + r.folgaDosOutros());
					}
					if (!k.sentido().test(r.pose())) {
						problemas.add(n + " tonéis, " + k.nome() + ": a pose não faz o que o caso pede (apoios " + r.apoios() + ", inclinação "
								+ r.pose().inclinacao() + ", rolagem " + r.pose().rolagem() + ")");
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as guardas, o desenho de nariz no chão entra no chão
		List<Montagem.Parte> partes = Montagem.partes(JL, 4, true, 5);
		Caso nariz = casos.get(0);
		PoseNosApoios.Resultado sem = PoseNosApoios.resolver(JL, 4, nariz.apoios(), nariz.ausentes(), null, List.of(), plano, 10.5, 20.5, 167,
				PoseNosApoios.Faixa.PARADO);
		Object[] f = fundoDoDesenho(partes, nariz.mexer(), sem.pose(), plano);
		System.out.println(String.format(Locale.ROOT, "[jato_largo, apoios] a prova, sem as guardas: o desenho a %.3f do chão (%s)", (double) f[0], f[1]));
		assertTrue((double) f[0] < -AvioesBaseTest.ENTRA_NO_CHAO, "a prova das guardas: " + f[0]);
	}

	// ============================================================================================ a fuligem do queimado

	/**
	 * As faixas da fuligem pela altura na casca do jato largo (o AvioesBaseTest usa as do jato médio: acima das janelas, y de 14 a 26,
	 * até 0,83 da casca de 31,5 px): as janelas na mesma altura (y 10), acima delas até 0,83 da casca de 45 px, abaixo de -6 a 6 e
	 * embaixo, abaixo de -15 vezes 45/31,5.
	 */
	static final double ACIMA_ATE = 0.83 * CASCA;
	static final double EMBAIXO = -15 * CASCA / 31.5;

	@Test
	void aFuligemDoQueimadoSobeNaCascaDoJatoLargo() throws IOException {
		List<String> problemas = new ArrayList<>();
		// o teto da mancha grossa do jato médio (400 texels na casca de 31,5 px), pela área da casca
		int teto = (int) Math.round(AvioesBaseTest.FULIGEM_MANCHA * (CASCA / 31.5) * (CASCA / 31.5));
		for (TipoDeCarro t : JL.tipos()) {
			BufferedImage fuligem = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png").toFile());
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			int mancha = AvioesBaseTest.maiorMancha(fuligem, a -> (a >>> 24) != 0 && (a & 255) <= 128);
			String alturas = "";
			if (papel(t).daFuselagem()) {
				double[] f = fuligemPelaAltura(t, fuligem, AvioesBaseTest.FULIGEM_FATOR, pintura);
				alturas = String.format(Locale.ROOT, "; acima das janelas %.1f%%, abaixo %.1f%%, embaixo %.1f%%, toda a casca %.1f%%", 100 * f[0],
						100 * f[1], 100 * f[2], 100 * f[3]);
				problemas.addAll(sobe(t + "", f));
			}
			System.out.println(String.format(Locale.ROOT, "[jato_largo, fuligem] %s: a maior mancha grossa %d texels (o teto, %d)%s", t, mancha, teto, alturas));
			if (mancha > teto) {
				problemas.add(t + ": a fuligem grossa numa mancha de " + mancha + " texels (o teto, " + teto + ")");
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a máscara do destroço (a camada 4) no lugar da fuligem não sobe
		TipoDeCarro t = TipoDeCarro.AVIAO_JL_TONEL_A;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage destroco = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
		assertFalse(sobe("prova", fuligemPelaAltura(t, destroco, 2, pintura)).isEmpty(), "a prova: a máscara do destroço não sobe");
	}

	private static List<String> sobe(String quem, double[] f) {
		List<String> p = new ArrayList<>();
		if (f[2] > AvioesBaseTest.FULIGEM_EMBAIXO) {
			p.add(String.format(Locale.ROOT, "%s: a fuligem embaixo em %.1f%%", quem, 100 * f[2]));
		}
		if (f[0] < 2 * f[1] + AvioesBaseTest.FULIGEM_SOBE) {
			p.add(String.format(Locale.ROOT, "%s: a fuligem não sobe (acima das janelas %.1f%%, abaixo %.1f%%)", quem, 100 * f[0], 100 * f[1]));
		}
		return p;
	}

	/** A fuligem pela altura nas placas do casco (o meio da face de fora): {acima das janelas, abaixo, embaixo, toda a casca}. */
	private static double[] fuligemPelaAltura(TipoDeCarro t, BufferedImage camada, int fator, BufferedImage pintura) throws IOException {
		double[] com = new double[4];
		double[] todos = new double[4];
		for (Cubo c : DesenhoDoModelo.cubos(t)) {
			if (!c.normal() || c.nula("up") || c.extra() != null || c.emPrefixo("vidro_")) {
				continue;
			}
			double[][] q = c.face("up");
			double x = (q[0][0] + q[1][0] + q[2][0] + q[3][0]) / 4;
			double y = (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4;
			if (Math.hypot(x, y) < CASCA - ESPESSURA) {
				continue;
			}
			int faixa = y >= 14 && y <= ACIMA_ATE ? 0 : Math.abs(y) <= 6 ? 1 : y < EMBAIXO ? 2 : -1;
			double w = Math.abs(c.ate()[0] - c.de()[0]);
			double d = Math.abs(c.ate()[2] - c.de()[2]);
			int u0 = Math.round(c.uv()[0] + (float) d);
			int v0 = Math.round(c.uv()[1]);
			for (int v = v0; v < v0 + (int) Math.round(d); v++) {
				for (int u = u0; u < u0 + (int) Math.round(w); u++) {
					if ((pintura.getRGB(u, v) >>> 24) == 0) {
						continue;
					}
					int cx = u / fator;
					int cy = v / fator;
					boolean m = cx < camada.getWidth() && cy < camada.getHeight() && (camada.getRGB(cx, cy) >>> 24) != 0;
					todos[3]++;
					com[3] += m ? 1 : 0;
					if (faixa >= 0) {
						todos[faixa]++;
						com[faixa] += m ? 1 : 0;
					}
				}
			}
		}
		return new double[] {com[0] / Math.max(1, todos[0]), com[1] / Math.max(1, todos[1]), com[2] / Math.max(1, todos[2]),
			com[3] / Math.max(1, todos[3])};
	}
}
