package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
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
import com.devilsden.carros.DesenhoDoModelo.Grupo;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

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
 * <li>a TEXTURA da família em até 16 MB (o plano, 7.1; a crítica, 3) e a PINTURA 2 EM MEIA RESOLUÇÃO igual à cheia fora da borda da
 * faixa, sem bloco 2 x 2 com duas caixas de UV (⛑ 08/10/2026, a revisão);</li>
 * <li>o INTERIOR dentro da casca (a antepara, o piso: a revisão) e a envergadura do PROFUNDOR (18,9 m ±3%);</li>
 * <li>as juntas, o espelho e as junções dos 3 painéis da asa, as caixas e as faces das seções vizinhas, o dono de cada célula e o bloco
 * do meio, as colunas debaixo da asa e a pose pelos 3 apoios com as guardas, na geometria da família. A cinta e a fuligem do queimado,
 * o AvioesBaseTest confere em toda família, na casca dela; aqui ficam as provas na casca de 45 px.</li>
 * </ul>
 * TODO TESTE TEM DE PODER FALHAR (a crítica): cada conferência devolve a lista dos problemas; o teste confere os dados de verdade (a
 * lista vazia) e, uma vez, um dado estragado de propósito.
 */
class InternacionalTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final FamiliaDeAviao JL = FamiliasDeAviao.porId(FamiliasInternacionais.JATO_LARGO);
	/** A casca da fuselagem (px: lab/veiculos/_jato_largo.py, R) e a altura do eixo (Y_EIXO). */
	static final double CASCA = 45;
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

	// ============================================================================================ a cinta e a fuligem, na base

	@Test
	void aBaseConfereACintaEAFuligemNaCascaDoJatoLargo() throws IOException {
		// o AvioesBaseTest confere a cinta (uma por junta) e as faixas de altura e a mancha da fuligem de TODA família, na casca dela
		// (medida no tonel: AvioesBaseTest.casca). ⛑ 08/10/2026, a revisão: a parte as tinha restringido ao jato_medio lá e copiado aqui
		assertEquals(CASCA, AvioesBaseTest.casca(TipoDeCarro.AVIAO_JL_TONEL_A).raio(), "a casca do jato largo, no CASCAS da base");
		// a prova da cinta: o tonel com a cinta do jato médio (a face de fora a 30 px do eixo, dentro da cabine do jato largo)
		List<Cubo> doJm = new ArrayList<>();
		for (Cubo c : DesenhoDoModelo.cubos(TipoDeCarro.AVIAO_JM_TONEL_A)) {
			if (c.extra() != null && c.extra().startsWith("extra_cinta")) {
				doJm.add(c);
			}
		}
		assertEquals(List.of(), AvioesBaseTest.cintas(TipoDeCarro.AVIAO_JL_TONEL_A, DesenhoDoModelo.cubos(TipoDeCarro.AVIAO_JL_TONEL_A), AvioesBaseTest.casca(TipoDeCarro.AVIAO_JL_TONEL_A)));
		assertFalse(AvioesBaseTest.cintas(TipoDeCarro.AVIAO_JL_TONEL_A, doJm, AvioesBaseTest.casca(TipoDeCarro.AVIAO_JL_TONEL_A)).isEmpty(), "a prova da cinta");
		// a prova da fuligem: a máscara do destroço (a camada 4) no lugar da fuligem não sobe, nas faixas da casca de 45 px
		TipoDeCarro t = TipoDeCarro.AVIAO_JL_TONEL_A;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage fuligem = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png").toFile());
		BufferedImage destroco = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
		assertEquals(List.of(), AvioesBaseTest.fuligemSobe(t + "", AvioesBaseTest.fuligemPelaAltura(t, fuligem, AvioesBaseTest.FULIGEM_FATOR, pintura, AvioesBaseTest.casca(t))));
		assertFalse(AvioesBaseTest.fuligemSobe("prova", AvioesBaseTest.fuligemPelaAltura(t, destroco, 2, pintura, AvioesBaseTest.casca(t))).isEmpty(),
				"a prova: a máscara do destroço não sobe");
		// o teto da mancha grossa na casca de 45 px: o do jato médio na proporção do raio (a coroa alarga com ele), não da área (era
		// 816); e a prova: o tonel da asa (o de maior mancha, 486) todo preto passa dele
		TipoDeCarro asa = TipoDeCarro.AVIAO_JL_TONEL_ASA;
		assertEquals(571, AvioesBaseTest.tetoDaMancha(asa), "o teto da mancha no jato largo");
		BufferedImage pinturaDaAsa = ImageIO.read(TEXTURAS.resolve(asa.nome() + "_pintura.png").toFile());
		BufferedImage preta = ImageIO.read(TEXTURAS.resolve(asa.nome() + "_ferrugem_5.png").toFile());
		int f = AvioesBaseTest.FULIGEM_FATOR;
		for (int v = 0; v < preta.getHeight(); v++) {
			for (int u = 0; u < preta.getWidth(); u++) {
				boolean visivel = true;
				for (int k = 0; k < f * f && visivel; k++) {
					visivel = (pinturaDaAsa.getRGB(f * u + k % f, f * v + k / f) >>> 24) != 0;
				}
				if (visivel) {
					preta.setRGB(u, v, 0xFF282828);
				}
			}
		}
		assertTrue(AvioesBaseTest.maiorMancha(preta, a -> (a >>> 24) != 0 && (a & 255) <= 128) > AvioesBaseTest.tetoDaMancha(asa),
				"a prova: o tonel da asa todo preto passa do teto");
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

	// ============================================================================================ a pintura 2 em meia resolução

	/**
	 * A REFERÊNCIA da pintura 2: a variante cheia de cada seção com a pintura 2 em meia (1 bit, branco onde tem a variante), escrita pelo
	 * gerador junto com as texturas (lab/veiculos/_jato_largo.py, escrever_referencia). Fica nos recursos do teste: não entra no jar.
	 */
	private static final Path REFERENCIA = Path.of("src/test/resources/pintura2_cheia");
	private static final String[] FACES = {"north", "south", "east", "west", "up", "down"};

	@Test
	void aPintura2EmMeiaNaoJuntaCaixasEErraSoNaBorda() throws IOException {
		// ⛑ 08/10/2026, a revisão do M4A2d: o texel da meia cobre 2 x 2 da pintura, e o jogo lê pelo texel mais perto. Com as caixas de UV
		// em qualquer coordenada, o bloco juntava duas caixas: a cor 2 de uma placa vazava na vizinha (riscos nos cones do nariz e da
		// cauda) e a beira da caixa ímpar ficava sem a cor (a emenda na deriva). Agora: nenhum bloco com duas caixas, a meia igual à
		// cheia fora do bloco em que a cheia muda (a borda da faixa) ou com um buraco (o furo, o rasgo, o recorte), e a cor 2 nunca num
		// bloco com buraco na seção com janela (o furo da janela; a moldura dos detalhes cobre a beira dele)
		List<String> problemas = new ArrayList<>();
		int secoes = 0;
		for (TipoDeCarro t : JL.tipos()) {
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			Path p1 = TEXTURAS.resolve(t.nome() + "_pintura2_1.png");
			if (!Files.exists(p1) || ImageIO.read(p1.toFile()).getWidth() == pintura.getWidth()) {
				// sem a pintura 2, ou com ela cheia (o motor: 1 variante, a nacele)
				continue;
			}
			secoes++;
			List<Cubo> cubos = DesenhoDoModelo.cubos(t);
			int[][] dono = donos(cubos, pintura.getWidth(), pintura.getHeight());
			problemas.addAll(blocosDeDuasCaixas(t + "", dono));
			boolean janela = cubos.stream().anyMatch(c -> c.emPrefixo("vidro_"));
			for (int k = 1; Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + k + ".png")); k++) {
				BufferedImage meia = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura2_" + k + ".png").toFile());
				Path pr = REFERENCIA.resolve(t.nome() + "_pintura2_" + k + ".png");
				if (!Files.exists(pr)) {
					problemas.add(t + ", a variante " + k + ": sem a referência cheia (gere de novo: python lab/gera_carros.py " + t.nome() + ")");
					continue;
				}
				BufferedImage cheia = ImageIO.read(pr.toFile());
				if (2 * meia.getWidth() != pintura.getWidth() || 2 * meia.getHeight() != pintura.getHeight() || cheia.getWidth() != pintura.getWidth()
						|| cheia.getHeight() != pintura.getHeight()) {
					problemas.add(t + ", a variante " + k + ": a meia " + meia.getWidth() + " x " + meia.getHeight() + " e a referência " + cheia.getWidth()
							+ " x " + cheia.getHeight() + " para a pintura " + pintura.getWidth() + " x " + pintura.getHeight());
					continue;
				}
				int[] r = comparar(meia, cheia, pintura, dono);
				System.out.println(String.format(Locale.ROOT, "[jato_largo, pintura 2] %s, a variante %d: %d texels com ela na cheia; a meia erra %d na"
						+ " borda (a faixa, o buraco) e %d fora dela; a cor 2 em %d blocos com buraco", t, k, r[3], r[1], r[0], r[2]));
				if (r[0] > 0) {
					problemas.add(t + ", a variante " + k + ": " + r[0] + " texels da meia diferentes da cheia fora da borda");
				}
				if (janela && r[2] > 0) {
					problemas.add(t + ", a variante " + k + ": a cor 2 em " + r[2] + " blocos com buraco (o furo da janela)");
				}
			}
		}
		assertEquals(6, secoes, "as seções com a pintura 2 em meia: o nariz, os dois tonéis, o tonel da asa, a cauda e a deriva");
		assertEquals(List.of(), problemas);
		// as provas, na cauda: o mapa das caixas 1 texel para o lado (as caixas em coordenada ímpar), a redução de antes da revisão (os 4
		// texels da pintura opacos e 2 com a variante, sem olhar as caixas) e a cor 2 num bloco com o furo de uma janela
		TipoDeCarro t = TipoDeCarro.AVIAO_JL_CAUDA;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		int[][] dono = donos(DesenhoDoModelo.cubos(t), pintura.getWidth(), pintura.getHeight());
		int[][] torto = new int[dono.length][dono[0].length];
		for (int v = 0; v < dono.length; v++) {
			torto[v][0] = -1;
			System.arraycopy(dono[v], 0, torto[v], 1, dono[v].length - 1);
		}
		assertFalse(blocosDeDuasCaixas("prova", torto).isEmpty(), "a prova: as caixas em coordenada ímpar");
		BufferedImage cheia = ImageIO.read(REFERENCIA.resolve(t.nome() + "_pintura2_1.png").toFile());
		int[] antes = comparar(reducaoDeAntes(cheia, pintura), cheia, pintura, dono);
		System.out.println(String.format(Locale.ROOT, "[jato_largo, pintura 2] a prova, a redução de antes na faixa da cauda: erra %d fora da borda", antes[0]));
		assertTrue(antes[0] > 0, "a prova: a redução de antes erra fora da borda");
		BufferedImage meia = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura2_1.png").toFile());
		int[] furo = blocoComBuraco(dono, pintura);
		assertNotNull(furo, "um bloco com o furo de uma janela na cauda");
		meia.setRGB(furo[0] / 2, furo[1] / 2, 0xFF808080);
		assertTrue(comparar(meia, cheia, pintura, dono)[2] > 0, "a prova: a cor 2 num bloco com buraco");
	}

	/**
	 * O mapa das faces na textura: em cada texel, a caixa de UV dona (o índice do primeiro cubo dela; -1 fora das faces que se desenham).
	 * A peça que usa a caixa de outra (a forma amassada do mesmo tamanho) tem os mesmos retângulos: a mesma dona.
	 */
	private static int[][] donos(List<Cubo> cubos, int largura, int altura) {
		int[][] dono = new int[altura][largura];
		for (int[] linha : dono) {
			Arrays.fill(linha, -1);
		}
		Map<String, Integer> retangulos = new HashMap<>();
		for (int i = 0; i < cubos.size(); i++) {
			Cubo c = cubos.get(i);
			List<int[]> rs = new ArrayList<>();
			Integer d = null;
			for (String f : FACES) {
				if (c.nula(f)) {
					continue;
				}
				JsonArray uv = c.faces().getAsJsonObject(f).getAsJsonArray("uv");
				int[] r = {uv.get(0).getAsInt(), uv.get(1).getAsInt(), uv.get(2).getAsInt(), uv.get(3).getAsInt()};
				if (r[2] <= r[0] || r[3] <= r[1]) {
					continue;
				}
				rs.add(r);
				Integer ja = retangulos.get(Arrays.toString(r));
				d = d == null ? ja : d;
			}
			int qual = d == null ? i : d;
			for (int[] r : rs) {
				retangulos.put(Arrays.toString(r), qual);
				for (int v = Math.max(0, r[1]); v < Math.min(altura, r[3]); v++) {
					for (int u = Math.max(0, r[0]); u < Math.min(largura, r[2]); u++) {
						if (dono[v][u] < 0) {
							dono[v][u] = qual;
						}
					}
				}
			}
		}
		return dono;
	}

	/** Os blocos 2 x 2 da textura com texels de face de duas caixas de UV. */
	private static List<String> blocosDeDuasCaixas(String quem, int[][] dono) {
		int n = 0;
		String primeiro = null;
		for (int v = 0; v + 1 < dono.length; v += 2) {
			for (int u = 0; u + 1 < dono[0].length; u += 2) {
				int a = -1;
				boolean duas = false;
				for (int k = 0; k < 4; k++) {
					int d = dono[v + k / 2][u + k % 2];
					if (d >= 0) {
						duas |= a >= 0 && d != a;
						a = d;
					}
				}
				if (duas) {
					n++;
					primeiro = primeiro == null ? u + "," + v : primeiro;
				}
			}
		}
		return n == 0 ? List.of() : List.of(quem + ": " + n + " blocos 2 x 2 com duas caixas de UV (o primeiro em " + primeiro + ")");
	}

	private static boolean temAVariante(BufferedImage cheia, int x, int y) {
		return (cheia.getRGB(x, y) & 0xFFFFFF) != 0;
	}

	/**
	 * A meia contra a cheia, nos texels de face opacos na pintura: {os erros fora da borda (o bloco da cheia todo igual e sem buraco: o
	 * defeito), os erros na borda (o bloco em que a cheia muda ou com um buraco), os blocos com buraco e a cor 2 na meia, os texels com a
	 * variante na cheia}.
	 */
	private static int[] comparar(BufferedImage meia, BufferedImage cheia, BufferedImage pintura, int[][] dono) {
		int[] r = new int[4];
		for (int v = 0; v + 1 < dono.length; v += 2) {
			for (int u = 0; u + 1 < dono[0].length; u += 2) {
				int com = 0;
				int sem = 0;
				boolean buraco = false;
				for (int k = 0; k < 4; k++) {
					int x = u + k % 2;
					int y = v + k / 2;
					if (dono[y][x] < 0) {
						continue;
					}
					if ((pintura.getRGB(x, y) >>> 24) == 0) {
						buraco = true;
					} else if (temAVariante(cheia, x, y)) {
						com++;
					} else {
						sem++;
					}
				}
				boolean naMeia = (meia.getRGB(u / 2, v / 2) >>> 24) != 0;
				r[2] += buraco && naMeia ? 1 : 0;
				r[3] += com;
				int erros = naMeia ? sem : com;
				if (buraco || com > 0 && sem > 0) {
					r[1] += erros;
				} else {
					r[0] += erros;
				}
			}
		}
		return r;
	}

	/** A redução de antes da revisão, feita aqui da cheia (a prova): o texel opaco onde os 4 da pintura são opacos e 2 ou mais têm a variante. */
	private static BufferedImage reducaoDeAntes(BufferedImage cheia, BufferedImage pintura) {
		BufferedImage r = new BufferedImage(cheia.getWidth() / 2, cheia.getHeight() / 2, BufferedImage.TYPE_INT_ARGB);
		for (int v = 0; v < r.getHeight(); v++) {
			for (int u = 0; u < r.getWidth(); u++) {
				boolean todos = true;
				int n = 0;
				for (int k = 0; k < 4; k++) {
					todos &= (pintura.getRGB(2 * u + k % 2, 2 * v + k / 2) >>> 24) != 0;
					n += temAVariante(cheia, 2 * u + k % 2, 2 * v + k / 2) ? 1 : 0;
				}
				r.setRGB(u, v, todos && n >= 2 ? 0xFF808080 : 0);
			}
		}
		return r;
	}

	/** O primeiro bloco 2 x 2 com um texel de face transparente na pintura (o furo de uma janela), ou null. */
	private static int[] blocoComBuraco(int[][] dono, BufferedImage pintura) {
		for (int v = 0; v + 1 < dono.length; v += 2) {
			for (int u = 0; u + 1 < dono[0].length; u += 2) {
				for (int k = 0; k < 4; k++) {
					if (dono[v + k / 2][u + k % 2] >= 0 && (pintura.getRGB(u + k % 2, v + k / 2) >>> 24) == 0) {
						return new int[] {u, v};
					}
				}
			}
		}
		return null;
	}

	// ============================================================================================ o interior dentro da casca

	/**
	 * As peças da casca (as placas, os pedaços das portas, os vidros e os planos de dentro delas) e as de fora de propósito (a antena, a
	 * carenagem da barriga, a ponta do radome e a saída da unidade auxiliar), pelo nome.
	 */
	private static final Pattern DA_CASCA = Pattern.compile("^(cone\\d+_|reto_|placa_|antena|carenagem_|radome_ponta|apu)");

	@Test
	void oInteriorFicaDentroDaCasca() throws IOException {
		// ⛑ 08/10/2026, a revisão do M4A2d: a antepara da cauda (um quadrado de 80 x 80) saía até 14 px (0,8 m) para fora do cone nas 4
		// diagonais, e o piso do nariz (80 px de largo) até 2,8 px de d = 56 a d = 71: nenhum canto de peça do interior (fora da casca, dos
		// acessórios e das formas amassadas) passa do raio de fora do perfil no z dele
		String py = Files.readString(Path.of("../../lab/veiculos/_jato_largo.py"), StandardCharsets.UTF_8).replace("\r\n", "\n");
		double[][] nariz = perfil(py, "PERFIL_NARIZ");
		double[][] cauda = perfil(py, "PERFIL_CAUDA");
		Matcher l = Pattern.compile("(?m)^L_NARIZ, L_TONEL, L_TONEL_ASA, L_CAUDA = (\\d+), (\\d+), (\\d+), (\\d+)").matcher(py);
		assertTrue(l.find(), "os comprimentos das seções no _jato_largo.py");
		double zNariz = -Integer.parseInt(l.group(1)) / 2.0;
		double zCauda = -Integer.parseInt(l.group(4)) / 2.0;
		List<String> problemas = new ArrayList<>();
		problemas.addAll(dentroDaCasca(TipoDeCarro.AVIAO_JL_NARIZ, DesenhoDoModelo.cubos(TipoDeCarro.AVIAO_JL_NARIZ), nariz, zNariz));
		for (TipoDeCarro t : List.of(TipoDeCarro.AVIAO_JL_TONEL_A, TipoDeCarro.AVIAO_JL_TONEL_B, TipoDeCarro.AVIAO_JL_TONEL_ASA)) {
			problemas.addAll(dentroDaCasca(t, DesenhoDoModelo.cubos(t), null, 0));
		}
		problemas.addAll(dentroDaCasca(TipoDeCarro.AVIAO_JL_CAUDA, DesenhoDoModelo.cubos(TipoDeCarro.AVIAO_JL_CAUDA), cauda, zCauda));
		assertEquals(List.of(), problemas);
		// as provas: um dos 4 pedaços da antepara de antes (de -40 a 0 em x e em y, no d = 92 da cauda) e a faixa da frente do piso de
		// antes no nariz (80 px de largo no d = 56)
		Cubo antepara = cubo("antepara_0", new float[] {-40, -40, (float) zCauda + 92}, new float[] {0, 0, (float) zCauda + 92}, "north");
		assertFalse(dentroDaCasca(TipoDeCarro.AVIAO_JL_CAUDA, List.of(antepara), cauda, zCauda).isEmpty(), "a prova da antepara de antes");
		Cubo piso = cubo("piso_0", new float[] {-40, -10, (float) zNariz + 56}, new float[] {40, -10, (float) zNariz + 64}, "up");
		assertFalse(dentroDaCasca(TipoDeCarro.AVIAO_JL_NARIZ, List.of(piso), nariz, zNariz).isEmpty(), "a prova do piso de antes");
	}

	/** Um cubo da prova, no grupo "carro", com uma face só. */
	private static Cubo cubo(String nome, float[] de, float[] ate, String face) {
		JsonObject faces = new JsonObject();
		faces.add(face, new JsonObject());
		faces.getAsJsonObject(face).addProperty("texture", 0);
		return new Cubo(nome, List.of(new Grupo("carro", new float[3], null)), de, ate, null, new float[3], faces, new float[2]);
	}

	/** O perfil do _jato_largo.py (a distância, o raio de fora, o centro do eixo; px): as tuplas de 'nome', com o R de lá. */
	private static double[][] perfil(String py, String nome) {
		Matcher r = Pattern.compile("(?m)^R = ([\\d.]+)").matcher(py);
		assertTrue(r.find(), "o R no _jato_largo.py");
		double raio = Double.parseDouble(r.group(1));
		int i = py.indexOf("\n" + nome + " = ((");
		assertTrue(i >= 0, nome + " no _jato_largo.py");
		String corpo = py.substring(i, py.indexOf("))\n", i) + 2);
		Matcher t = Pattern.compile("\\(([-\\d.]+), ([-\\d.]+|R), ([-\\d.]+)\\)").matcher(corpo);
		List<double[]> pontos = new ArrayList<>();
		while (t.find()) {
			pontos.add(new double[] {Double.parseDouble(t.group(1)), t.group(2).equals("R") ? raio : Double.parseDouble(t.group(2)),
				Double.parseDouble(t.group(3))});
		}
		assertTrue(pontos.size() >= 5, nome + ": " + pontos.size() + " pontos");
		return pontos.toArray(new double[0][]);
	}

	/** O raio de fora e o centro do perfil na distância d (o np.interp do _jato_largo.py: fora das pontas, a ponta). */
	private static double[] noPerfil(double[][] perfil, double d) {
		if (d <= perfil[0][0]) {
			return new double[] {perfil[0][1], perfil[0][2]};
		}
		for (int i = 1; i < perfil.length; i++) {
			if (d <= perfil[i][0]) {
				double f = (d - perfil[i - 1][0]) / (perfil[i][0] - perfil[i - 1][0]);
				return new double[] {perfil[i - 1][1] + f * (perfil[i][1] - perfil[i - 1][1]), perfil[i - 1][2] + f * (perfil[i][2] - perfil[i - 1][2])};
			}
		}
		double[] u = perfil[perfil.length - 1];
		return new double[] {u[1], u[2]};
	}

	/**
	 * Os cantos das peças do interior (nem da casca, nem dos acessórios, nem das formas amassadas) fora do raio de fora do perfil no z
	 * deles ('perfil' null: o tonel, a CASCA em volta do eixo).
	 */
	private static List<String> dentroDaCasca(TipoDeCarro t, List<Cubo> cubos, double[][] perfil, double zRef) {
		List<String> p = new ArrayList<>();
		int conferidas = 0;
		for (Cubo c : cubos) {
			if (c.forma() > 0 || c.extra() != null || DA_CASCA.matcher(c.nome()).find()) {
				continue;
			}
			conferidas++;
			double pior = 0;
			for (double[] q : c.cantos()) {
				double[] rc = perfil == null ? new double[] {CASCA, 0} : noPerfil(perfil, q[2] - zRef);
				pior = Math.max(pior, Math.hypot(q[0], q[1] - rc[1]) - rc[0]);
			}
			if (pior > 0.01) {
				p.add(String.format(Locale.ROOT, "%s/%s: um canto %.2f px fora da casca", t, c.nome(), pior));
			}
		}
		if (conferidas == 0) {
			p.add(t + ": nenhuma peça do interior");
		}
		return p;
	}

	// ============================================================================================ o profundor

	/** A envergadura do profundor (m): a ponta em s = 152 com o diedro de 6 graus, 151,2 px do eixo (o 767 tem 18,6 e o A330, 19,4). */
	static final double PROFUNDOR = 18.9;

	@Test
	void oProfundorTemAEnvergaduraDoDesenho() {
		// ⛑ 08/10/2026, a revisão do M4A2d: a doc dizia 19,4 m, e o desenho dá 18,9 (nenhum teste media o profundor). A ±3%, como o
		// plano pede das medidas contra a referência
		for (int n : JL.comprimentos()) {
			double e = largura(montar(n, 3, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0)), Papel.PROFUNDOR, false);
			System.out.println(String.format(Locale.ROOT, "[jato_largo] %d tonéis: o profundor de %.3f m (o desenho, %.1f; %+.2f%%)", n, e, PROFUNDOR,
					100 * (e / PROFUNDOR - 1)));
			assertEquals(PROFUNDOR, e, PROFUNDOR * 0.03, n + " tonéis: a envergadura do profundor");
		}
		// a prova: o profundor de um lado só
		double meio = largura(montar(4, 3, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0)), Papel.PROFUNDOR, true);
		assertTrue(Math.abs(meio / PROFUNDOR - 1) > 0.03, "a prova do profundor: " + meio);
	}

	/** A largura de ponta a ponta (blocos, m) do desenho das seções do papel ('esquerda': só as do lado esquerdo). */
	private static double largura(Aviao a, Papel papel, boolean esquerda) {
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		for (int i = 0; i < a.secoes().size(); i++) {
			FamiliaDeAviao.Secao s = a.partes().get(i).secao();
			if (s.papel() != papel || esquerda && s.lado() >= 0) {
				continue;
			}
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(a.secoes().get(i))) {
				x0 = Math.min(x0, k.p()[0]);
				x1 = Math.max(x1, k.p()[0]);
			}
		}
		return x1 - x0;
	}
}
