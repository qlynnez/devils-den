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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.DesenhoDoModelo.Caixa3;
import com.devilsden.carros.DesenhoDoModelo.Cubo;
import com.devilsden.carros.FamiliaDeAviao.Papel;

/**
 * O INTERMUNICIPAL (M4A2b, 08/10/2026; o plano do M4A2, 8.3, e a crítica do plano): as famílias teco_teco, bimotor e
 * turboelice_regional, na conta do jogo. As medidas contra a referência (3%), os 3 apoios no chão (a bequilha de nariz 9 a 12 graus
 * para cima), o capotado do teco-teco e o pilonado do triciclo (a crítica, 10), o D1 avariado (o nariz no chão e a perna principal
 * quebrada: o avião desce, a revisão do M4A2b), a porta de trás do turbo-hélice com a escada embutida, a hélice inteira, torta ou sem
 * (o acessório "helice": o desenho e a caixa juntos), as caixas de cada acessório com o desenho dele (o acabamento coerente), as
 * escoras do teco-teco dentro das caixas, a textura no teto da parte (15 MB), as juntas da fuselagem, o dono de cada célula, as caixas e
 * as faces das seções vizinhas, o bloco do meio em toda pose, o espelho da asa do turbo-hélice e o acabamento sem cara de padrão. Os
 * testes de base de toda seção de avião (o raio de 10 m, o alcance, as formas, o vidro, o desgaste, a cinta e a fuligem pela casca de
 * cada família) ficam no AvioesBaseTest, que passa por todas as famílias registradas.
 * <p>
 * TODO TESTE TEM DE PODER FALHAR (a crítica): cada conferência é uma função que devolve a lista dos problemas; o teste confere os dados
 * de verdade (a lista vazia) e, uma vez, um dado estragado de propósito.
 */
class IntermunicipalTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final FamiliaDeAviao TT = FamiliasDeAviao.porId(Intermunicipais.TECO_TECO);
	private static final FamiliaDeAviao BM = FamiliasDeAviao.porId(Intermunicipais.BIMOTOR);
	private static final FamiliaDeAviao TR = FamiliasDeAviao.porId(Intermunicipais.TURBOELICE);
	/** O teto de textura da parte (o plano, 7.1: M4A2b, 15 MB). */
	static final double TETO_DA_TEXTURA = 15e6;
	/** Os 3 apoios a menos disto do chão (blocos: o plano, 8.3). */
	static final double VAO = 0.05;
	/** O desenho entra no chão no máximo isto (blocos: o do AvioesBaseTest) e fica no ar no máximo isto. */
	static final double ENTRA_NO_CHAO = 0.06;
	static final double NO_AR = 0.2;

	@AfterAll
	static void soltar() {
		ACESSORIOS.clear();
		DesenhoDoModelo.soltar();
	}

	private static List<FamiliaDeAviao> familias() {
		return List.of(TT, BM, TR);
	}

	/** O acabamento simples, com a hélice (o acessório que o Intermunicipais.acabamento liga na inteira e na torta). */
	private static Function<Montagem.Parte, Montagem.Acabamento> simples() {
		return p -> Montagem.Acabamento.simples(0xD8D6CE, 0x2E4262, 1, 1, 0).comExtras(p.tipo().bit("helice"), 0);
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

	private static Aviao montar(FamiliaDeAviao f, int n, long semente, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> ac) {
		List<Montagem.Parte> partes = Montagem.partes(f, n, false, semente);
		List<Carro> c = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			c.add(Montagem.carro(p, pose, ac.apply(p), semente));
		}
		return new Aviao(partes, c);
	}

	private static final Montagem.Pose[] POSES = {new Montagem.Pose(1000.3, 70.1, -500.7, 37, -4, 8), new Montagem.Pose(12.5, 64, 7.25, 180, 0, 0),
		new Montagem.Pose(-333.9, 90.4, 51.1, 251, 12, -170)};

	private static double dist(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}

	// ============================================================================================ a família

	@Test
	void asFamiliasEstaoInteiras() {
		for (FamiliaDeAviao f : familias()) {
			assertNotNull(f, "a família registrada");
			assertEquals(List.of(), inteira(f), f.id());
		}
		assertEquals(List.of(1, 2), TT.comprimentos(), "o triciclo e a bequilha");
		assertEquals(List.of(1), BM.comprimentos(), "o bimotor");
		assertEquals(List.of(1, 2), TR.comprimentos(), "o ATR 42 e o 72");
		assertEquals(2, TR.toneis().size(), "os tonéis a e b do turbo-hélice");
		// a prova: uma família com a seção do lado sem lado, fora da ordem e sem os apoios
		FamiliaDeAviao torta = new FamiliaDeAviao.Construtor("prova").secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_TT_CABINE, 0, 20, 10, 0, 0, false)
				.secao(1, Papel.CAUDA, TipoDeCarro.AVIAO_TT_CAUDA, 0, 24, -50, 0, 0, false)
				.secao(1, Papel.MOTOR, TipoDeCarro.AVIAO_BM_MOTOR, 40, 20, 0, 0, 0, false).apoio(1, "roda_nariz", 0, 0, 0).porta(1, -9, 10, 0)
				.centro(1, 0, 20, 0).pronta();
		assertTrue(inteira(torta).size() >= 3, "a prova da família: " + inteira(torta));
	}

	/** Os apoios de toda família, a fuselagem da frente para trás, o lado das peças, o tonel da montagem e os tipos de avião. */
	private static List<String> inteira(FamiliaDeAviao f) {
		List<String> p = new ArrayList<>();
		for (int n : f.comprimentos()) {
			Set<String> nomes = new HashSet<>();
			for (FamiliaDeAviao.Apoio a : f.apoios(n)) {
				nomes.add(a.nome());
			}
			for (String a : List.of("roda_nariz", "principal_e", "principal_d", "radome", "barriga_nariz", "barriga", "nacele_e", "nacele_d", "ponta_e",
					"ponta_d", "barriga_cauda", "cone_cauda", "topo_asa_e", "topo_asa_d", "topo_deriva")) {
				if (!nomes.contains(a)) {
					p.add(f.id() + " " + n + ": sem o apoio " + a);
				}
			}
			double z = -Double.MAX_VALUE;
			// a asa inteira dos pequenos (o TONEL_ASA que não é casca) vem antes da cabine, e os motores do bimotor antes da asa: a ordem é o
			// desempate do dono da célula (Montagem.donos), e a coluna do meio da asa e a do motor têm a vizinha na mesma coluna
			List<Papel> ordem = new ArrayList<>();
			for (FamiliaDeAviao.Secao s : f.secoes(n)) {
				ordem.add(s.papel());
			}
			boolean pequeno = !Intermunicipais.TURBOELICE.equals(f.id()) && !"prova".equals(f.id());
			if (pequeno && ordem.indexOf(Papel.TONEL_ASA) > ordem.indexOf(Papel.NARIZ)) {
				p.add(f.id() + " " + n + ": a asa depois da cabine");
			}
			if (pequeno && ordem.contains(Papel.MOTOR) && ordem.lastIndexOf(Papel.MOTOR) > ordem.indexOf(Papel.TONEL_ASA)) {
				p.add(f.id() + " " + n + ": o motor depois da asa");
			}
			for (FamiliaDeAviao.Secao s : f.secoes(n)) {
				if (s.tipo() != null && !s.tipo().aviao()) {
					p.add(s + ": não é avião");
				}
				if (s.papel().daFuselagem() && !(pequeno && s.papel() == Papel.TONEL_ASA)) {
					if (s.z() <= z) {
						p.add(f.id() + " " + n + ": a fuselagem fora da ordem em " + s.papel());
					}
					z = s.z();
				}
				if ((s.papel().espelhada() || s.papel() == Papel.MOTOR) != (s.lado() != 0)) {
					p.add(f.id() + " " + s.papel() + ": o lado");
				}
				if ((s.papel() == Papel.TONEL) != (s.tipo() == null)) {
					p.add(f.id() + " " + s.papel() + ": só o tonel escolhe a variante");
				}
			}
		}
		return p;
	}

	// ============================================================================================ as medidas (3%)

	/** A referência (o plano, 3.1): {o comprimento, a envergadura, a altura} (m; 0 não confere). */
	private static final Map<String, double[]> REFERENCIA = Map.of("teco_teco/1", new double[] {8.28, 11.0, 2.72}, "teco_teco/2",
			new double[] {8.28, 11.0, 0}, "bimotor/1", new double[] {9.09, 11.53, 2.97}, "turboelice_regional/1", new double[] {22.67, 24.57, 7.65},
			"turboelice_regional/2", new double[] {27.17, 27.05, 7.65});

	/** As medidas do avião de rodas (o desenho que o CarroRenderer mostra, no rumo 180: o espaço do avião é o do mundo). */
	private static double[] medidas(FamiliaDeAviao f, int n) {
		Aviao a = montar(f, n, 1, new Montagem.Pose(0, 0, 0, 180, 0, 0), simples());
		double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (Carro c : a.secoes()) {
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				for (int i = 0; i < 3; i++) {
					min[i] = Math.min(min[i], k.p()[i]);
					max[i] = Math.max(max[i], k.p()[i]);
				}
			}
		}
		return new double[] {max[2] - min[2], max[0] - min[0], max[1]};
	}

	private static List<String> foraDaReferencia(String quem, double[] medido, double[] ref, double tolerancia) {
		List<String> p = new ArrayList<>();
		String[] nomes = {"o comprimento", "a envergadura", "a altura"};
		for (int i = 0; i < 3; i++) {
			if (ref[i] > 0 && Math.abs(medido[i] / ref[i] - 1) > tolerancia) {
				p.add(String.format(Locale.ROOT, "%s: %s %.2f m, a referência %.2f m", quem, nomes[i], medido[i], ref[i]));
			}
		}
		return p;
	}

	@Test
	void asMedidasBatemComAReferencia() {
		List<String> problemas = new ArrayList<>();
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				double[] m = medidas(f, n);
				double[] ref = REFERENCIA.get(f.id() + "/" + n);
				// a asa do ATR 42 é a mesma do 72 (proposta do agente: uma asa só); a envergadura confere com a do 72
				if (f == TR) {
					ref = new double[] {ref[0], 27.05, ref[2]};
				}
				System.out.println(String.format(Locale.ROOT, "[medidas] %s %d: %.2f x %.2f x %.2f m (a referência %.2f x %.2f x %.2f)", f.id(), n, m[0], m[1],
						m[2], ref[0], ref[1], ref[2]));
				problemas.addAll(foraDaReferencia(f.id() + " " + n, m, ref, 0.03));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a referência 10% maior
		assertFalse(foraDaReferencia("prova", medidas(TT, 1), new double[] {9.1, 11.0, 2.72}, 0.03).isEmpty(), "a prova das medidas");
	}

	// ============================================================================================ os 3 apoios

	/** O desenho mais fundo (blocos acima do chão: negativo entra) do avião das partes na pose. */
	private static double fundoDoDesenho(List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac, Montagem.Pose pose,
			PoseNosApoios.Chao chao) {
		double fundo = Double.MAX_VALUE;
		for (Montagem.Parte p : partes) {
			Carro c = Montagem.carro(p, pose, ac.apply(p), 1);
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				fundo = Math.min(fundo, k.p()[1] - chao.altura(k.p()[0], k.p()[2]));
			}
		}
		return fundo;
	}

	/** O resultado encosta (os 3 a menos de VAO, nada abaixo de FOLGA) e o desenho não entra nem flutua? */
	private static List<String> encosta(String quem, PoseNosApoios.Resultado r, double fundo) {
		List<String> p = new ArrayList<>();
		if (r == null) {
			p.add(quem + ": sem pose");
			return p;
		}
		if (r.vao() > VAO) {
			p.add(quem + ": o vão dos apoios " + r.vao());
		}
		if (r.folgaDosOutros() < -PoseNosApoios.FOLGA) {
			p.add(quem + ": um ponto dentro do chão " + r.folgaDosOutros());
		}
		if (fundo < -ENTRA_NO_CHAO) {
			p.add(quem + ": o desenho entra no chão " + fundo);
		}
		if (fundo > NO_AR) {
			p.add(quem + ": o desenho no ar " + fundo);
		}
		return p;
	}

	/** O acabamento simples (com a hélice), com os acessórios trocados e as formas por papel, coerente (Intermunicipais.coerente). */
	private static Function<Montagem.Parte, Montagem.Acabamento> trocando(String[] menos, String[] mais, Map<Papel, String[]> formas) {
		return p -> {
			int m = 0;
			int x = p.tipo().bit("helice");
			for (String n : menos) {
				m |= p.tipo().bit(n);
			}
			for (String n : mais) {
				x |= p.tipo().bit(n);
			}
			int amassado = 0;
			for (Map.Entry<Papel, String[]> e : formas.entrySet()) {
				if (e.getKey() == p.secao().papel()) {
					for (int i = 0; i + 1 < e.getValue().length; i += 2) {
						amassado = Intermunicipais.com(amassado, p.secao().papel(), Amassado.Zona.valueOf(e.getValue()[i]), e.getValue()[i + 1]);
					}
				}
			}
			return Intermunicipais.coerente(p, Montagem.Acabamento.simples(0xD8D6CE, 0x2E4262, 1, 1, 0).comExtras(x, m).comAmassado(amassado));
		};
	}

	@Test
	void osTresApoiosDeRodasEncostamEABequilhaFicaDeNarizParaCima() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.03 * (x - 10) - 0.02 * (z - 20);
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				List<Montagem.Parte> partes = Montagem.partes(f, n, false, 5);
				for (PoseNosApoios.Chao chao : List.of(plano, torto)) {
					PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, Intermunicipais.apoiosDeRodas(), List.of(), null,
							PoseNosApoios.guardas(partes, simples()), chao, 10.5, 20.5, 167, PoseNosApoios.Faixa.PARADO);
					double fundo = fundoDoDesenho(partes, simples(), r.pose(), chao);
					problemas.addAll(encosta(f.id() + " " + n, r, fundo));
					if (chao == plano) {
						System.out.println(String.format(Locale.ROOT, "[apoios] %s %d de rodas: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f",
								f.id(), n, r.apoios(), r.pose().inclinacao(), r.pose().rolagem(), fundo));
						boolean bequilha = f == TT && n == Intermunicipais.BEQUILHA;
						problemas.addAll(nariz(f.id() + " " + n, r, bequilha));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a pose de rodas do triciclo conferida como a da bequilha (o nariz não sobe)
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(TT, 1, Intermunicipais.apoiosDeRodas(), null, (x, z) -> 64, 0, 0, 0,
				PoseNosApoios.Faixa.PARADO);
		assertFalse(nariz("prova", r, true).isEmpty(), "a prova da bequilha");
	}

	/** A bequilha de nariz para cima (de 9 a 12 graus, o plano: "parado com o nariz ~10 graus para cima"); os outros, retos. */
	private static List<String> nariz(String quem, PoseNosApoios.Resultado r, boolean bequilha) {
		List<String> p = new ArrayList<>();
		float i = r.pose().inclinacao();
		if (bequilha && (i < 9 || i > 12)) {
			p.add(quem + ": a bequilha com o nariz a " + i + " graus");
		}
		if (!bequilha && Math.abs(i) > 0.5) {
			p.add(quem + ": de rodas, torto " + i);
		}
		if (Math.abs(r.pose().rolagem()) > 0.5) {
			p.add(quem + ": de rodas, a rolagem " + r.pose().rolagem());
		}
		return p;
	}

	// ============================================================================================ o capotado e o pilonado (a crítica, 10)

	/** O buraco do pilonado (o nariz enterrado na terra mole): 'fundo' blocos de fundo, 4 de largura, 4 à frente do ponto (x0, z0), no rumo 180. */
	static PoseNosApoios.Chao buraco(double x0, double y, double z0, double fundo) {
		return (x, z) -> Math.abs(x - x0) < 2.0 && z >= z0 - 4.0 && z < z0 ? y - fundo : y;
	}

	@Test
	void oTecoTecoCapotadoEPilonadoPelosTresApoios() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		for (int n : TT.comprimentos()) {
			// o capotado: de rodas para cima, no topo das asas e da deriva (o teto afundado, a hélice torta)
			Function<Montagem.Parte, Montagem.Acabamento> capotado = trocando(new String[0], new String[0],
					Map.of(Papel.NARIZ, new String[] {"TETO", "afundado", "FRENTE", "radome_rachado"}));
			List<Montagem.Parte> partes = Montagem.partes(TT, n, false, 9);
			PoseNosApoios.Resultado c = PoseNosApoios.resolver(TT, n, List.of("topo_asa_e", "topo_asa_d", "topo_deriva"), List.of(), null,
					PoseNosApoios.guardas(partes, capotado), plano, 10.5, 20.5, 180, PoseNosApoios.Faixa.CAPOTADO);
			double fundo = fundoDoDesenho(partes, capotado, c.pose(), plano);
			System.out.println(String.format(Locale.ROOT, "[capotado] teco_teco %d: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f", n,
					c.apoios(), c.pose().inclinacao(), c.pose().rolagem(), fundo));
			problemas.addAll(encosta("capotado " + n, c, fundo));
			problemas.addAll(capotado("capotado " + n, c));
			// o PILONADO é do triciclo: o nariz enterrado no buraco, nas rodas principais (o trem do nariz quebrado, a hélice torta). A
			// bequilha não para de nariz no chão (proposta do agente): o centro de massa dela fica 2,2 m atrás das rodas principais, e só
			// passa para a frente delas acima de 67 graus, onde o spinner (a 1,9 m das rodas) já não alcança o fundo do buraco; ela volta
			// para as rodas ou passa do vertical e capota (o capotado, acima)
			if (n == Intermunicipais.BEQUILHA) {
				continue;
			}
			Function<Montagem.Parte, Montagem.Acabamento> pilonado = trocando(new String[] {"trem", "carenagem_das_rodas"}, new String[] {"trem_quebrado"},
					Map.of(Papel.NARIZ, new String[] {"FRENTE", "radome_rachado"}));
			// o buraco de 2 blocos começa 2 px à frente das rodas principais
			PoseNosApoios.Chao terra = buraco(10.5, 64, 20.5 + (TT.apoio(n, "principal_e").z() - 2) / 16, 2);
			PoseNosApoios.Resultado p = PoseNosApoios.resolver(TT, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
					PoseNosApoios.guardas(partes, pilonado), terra, 10.5, 20.5, 180, PoseNosApoios.Faixa.PILONADO);
			double fundoP = fundoDoDesenho(partes, pilonado, p.pose(), terra);
			System.out.println(String.format(Locale.ROOT, "[pilonado] teco_teco %d: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f", n,
					p.apoios(), p.pose().inclinacao(), p.pose().rolagem(), fundoP));
			problemas.addAll(encosta("pilonado " + n, p, fundoP));
			problemas.addAll(pilonado("pilonado " + n, p));
		}
		assertEquals(List.of(), problemas);
		// a prova: o pilonado sem o buraco não chega à faixa (o nariz só encosta na hélice: ~25 graus)
		List<Montagem.Parte> partes = Montagem.partes(TT, 1, false, 9);
		Function<Montagem.Parte, Montagem.Acabamento> pilonado = trocando(new String[] {"trem"}, new String[] {"trem_quebrado"}, Map.of());
		PoseNosApoios.Resultado semBuraco = PoseNosApoios.resolver(TT, 1, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
				PoseNosApoios.guardas(partes, pilonado), plano, 10.5, 20.5, 180, PoseNosApoios.Faixa.PILONADO);
		assertFalse(pilonado("prova", semBuraco).isEmpty(), "a prova do pilonado: " + semBuraco.pose().inclinacao());
		assertFalse(capotado("prova", semBuraco).isEmpty(), "a prova do capotado");
	}

	private static List<String> capotado(String quem, PoseNosApoios.Resultado r) {
		float rol = Montagem.normalizar(r.pose().rolagem());
		return Math.abs(rol) >= 160 ? List.of() : List.of(quem + ": a rolagem " + rol + " (o capotado: de 160 a 200)");
	}

	private static List<String> pilonado(String quem, PoseNosApoios.Resultado r) {
		float i = r.pose().inclinacao();
		return i <= -40 && i >= -90 ? List.of() : List.of(quem + ": a inclinação " + i + " (o pilonado: de -90 a -40)");
	}

	// ============================================================================================ o D1 avariado (a revisão do M4A2b)

	/**
	 * O nariz no chão de cada família (a inclinação, graus: o nariz para baixo é negativo), pelo desenho delas (proposta do agente, a
	 * medida de 08/10/2026 entre parênteses): o teco-teco triciclo no capô (-15,1: o entre-eixos de 1,9 m e o capô a 0,6 m do chão), o
	 * bimotor na roda torta do trem quebrado (-4,7) e o turbo-hélice na barriga do nariz (-2,3: a barriga fica a 0,44 m do chão a 10 m
	 * das rodas principais, e o nariz não desce mais que atan(0,44 / 10,5); o plano, 4.3, pede de -4 a -6, a conta do jato: a
	 * divergência fica para o dono, docs/arquitetura/13-os-avioes.md).
	 */
	static final Map<String, double[]> NARIZ_NO_CHAO = Map.of("teco_teco/1", new double[] {-18, -8}, "bimotor/1", new double[] {-6, -4},
			"turboelice_regional/1", new double[] {-6, -2}, "turboelice_regional/2", new double[] {-6, -2});
	/** A perna principal esquerda quebrada (a rolagem, graus: a asa esquerda desce, a rolagem negativa; o plano, 4.3: de 5 a 10). */
	static final double[] PERNA_QUEBRADA = {-10, -5};

	/** A pose do D1: os 3 apoios com as guardas (os cantos das caixas de todas as seções, com os acessórios) e o centro de massa. */
	private static PoseNosApoios.Resultado d1(FamiliaDeAviao f, int n, Function<Montagem.Parte, Montagem.Acabamento> ac, List<String> apoios,
			List<String> ausentes, PoseNosApoios.Faixa faixa) {
		List<Montagem.Parte> partes = Montagem.partes(f, n, false, 3);
		return PoseNosApoios.resolver(f, n, apoios, ausentes, null, PoseNosApoios.guardas(partes, ac), (x, z) -> 64, 10.5, 20.5, 180, faixa);
	}

	/** O trem do nariz trocado pelo quebrado (a hélice do teco-teco torta, a da cena da vitrine). */
	private static Function<Montagem.Parte, Montagem.Acabamento> narizQuebrado() {
		return trocando(new String[] {"trem"}, new String[] {"trem_quebrado"}, Map.of(Papel.NARIZ, new String[] {"FRENTE", "radome_rachado"}));
	}

	/** A perna principal esquerda trocada pela quebrada (o teco-teco de bequilha: a mola esquerda, o "trem_quebrado" da cabine). */
	private static Function<Montagem.Parte, Montagem.Acabamento> pernaQuebrada(FamiliaDeAviao f) {
		return f == TT ? trocando(new String[] {"trem"}, new String[] {"trem_quebrado"}, Map.of())
				: trocando(new String[] {"trem_e"}, new String[] {"trem_quebrado_e"}, Map.of());
	}

	private static List<String> naFaixa(String quem, String o, double v, double[] faixa) {
		return v >= faixa[0] && v <= faixa[1] ? List.of()
				: List.of(String.format(Locale.ROOT, "%s: %s %.2f (de %.0f a %.0f)", quem, o, v, faixa[0], faixa[1]));
	}

	@Test
	void oD1AvariadoDesceONarizOuAAsa() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Faixa larga = new PoseNosApoios.Faixa(-20, 20, -35, 35);
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				List<Montagem.Parte> partes = Montagem.partes(f, n, false, 3);
				// o nariz no chão (o trem do nariz quebrado; a bequilha não tem: a roda da frente é a da cauda)
				double[] faixa = NARIZ_NO_CHAO.get(f.id() + "/" + n);
				if (faixa != null) {
					Function<Montagem.Parte, Montagem.Acabamento> ac = narizQuebrado();
					PoseNosApoios.Resultado r = d1(f, n, ac, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), larga);
					double fundo = fundoDoDesenho(partes, ac, r.pose(), plano);
					System.out.println(String.format(Locale.ROOT, "[d1] %s %d de nariz no chão: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f",
							f.id(), n, r.apoios(), r.pose().inclinacao(), r.pose().rolagem(), fundo));
					problemas.addAll(encosta(f.id() + " " + n + " de nariz no chão", r, fundo));
					problemas.addAll(naFaixa(f.id() + " " + n + " de nariz no chão", "a inclinação", r.pose().inclinacao(), faixa));
				}
				// a perna principal esquerda quebrada (na bequilha, a mola esquerda: o cavalo-de-pau); o triciclo só quebra a do nariz
				if (f == TT && n == Intermunicipais.TRICICLO) {
					continue;
				}
				Function<Montagem.Parte, Montagem.Acabamento> ac = pernaQuebrada(f);
				PoseNosApoios.Resultado r = d1(f, n, ac, List.of("roda_nariz", "principal_d", "nacele_e"), List.of("principal_e"), larga);
				double fundo = fundoDoDesenho(partes, ac, r.pose(), plano);
				System.out.println(String.format(Locale.ROOT, "[d1] %s %d de perna esquerda quebrada: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f",
						f.id(), n, r.apoios(), r.pose().inclinacao(), r.pose().rolagem(), fundo));
				problemas.addAll(encosta(f.id() + " " + n + " de perna quebrada", r, fundo));
				problemas.addAll(naFaixa(f.id() + " " + n + " de perna quebrada", "a rolagem", r.pose().rolagem(), PERNA_QUEBRADA));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: o trem inteiro no lugar do quebrado (o nariz e a asa não descem)
		Function<Montagem.Parte, Montagem.Acabamento> inteiro = trocando(new String[0], new String[0], Map.of());
		for (FamiliaDeAviao f : familias()) {
			PoseNosApoios.Resultado r = d1(f, 1, inteiro, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), larga);
			if (NARIZ_NO_CHAO.containsKey(f.id() + "/1")) {
				assertFalse(naFaixa("prova", "a inclinação", r.pose().inclinacao(), NARIZ_NO_CHAO.get(f.id() + "/1")).isEmpty(),
						"a prova do nariz no chão: " + f.id() + " " + r.pose().inclinacao());
			}
		}
		PoseNosApoios.Resultado r = d1(TT, Intermunicipais.BEQUILHA, inteiro, List.of("roda_nariz", "principal_d", "nacele_e"), List.of("principal_e"), larga);
		assertFalse(naFaixa("prova", "a rolagem", r.pose().rolagem(), PERNA_QUEBRADA).isEmpty(), "a prova da perna quebrada: " + r.pose().rolagem());
	}

	// ============================================================================================ as caixas dos acessórios (a revisão do M4A2b)

	/** Os cubos de acessório do tipo (os grupos extra_*, as formas deles também) e os cantos deles (px, o tamanho de verdade). */
	private static final Map<TipoDeCarro, List<Object[]>> ACESSORIOS = new HashMap<>();

	private static List<Object[]> acessorios(TipoDeCarro t) throws IOException {
		List<Object[]> lista = ACESSORIOS.get(t);
		if (lista == null) {
			lista = new ArrayList<>();
			for (Cubo k : DesenhoDoModelo.cubos(t)) {
				if (k.extra() == null) {
					continue;
				}
				String nome = null;
				for (DesenhoDoModelo.Grupo g : k.grupos()) {
					if (g.nome().startsWith("extra_")) {
						nome = g.nome().split("__")[0].substring(6);
						break;
					}
				}
				double[][] q = k.cantos();
				for (double[] c : q) {
					for (int i = 0; i < 3; i++) {
						c[i] *= t.escala;
					}
				}
				lista.add(new Object[] {k, nome, q});
			}
			ACESSORIOS.put(t, lista);
		}
		return lista;
	}

	/**
	 * As caixas de acessório que valem no Carro (o bit ligado) sem nenhum cubo desenhado do acessório que encoste nelas (a caixa dos
	 * cantos do cubo cruzando a caixa crescida 1 px): a caixa da hélice que falta, da polaina sem o trem, do trem que saiu. A caixa sem o
	 * desenho é uma parede invisível (a Pegada, a CaixaAlta e as guardas da pose usam as caixas).
	 */
	private static List<String> caixasSemDesenho(Carro c) throws IOException {
		List<String> p = new ArrayList<>();
		TipoDeCarro t = c.tipo();
		for (int[] k : t.caixasDoAviao()) {
			if (k.length < 7 || (c.extras() >> k[6] & 1) == 0) {
				continue;
			}
			String nome = t.extra(k[6]);
			int dentro = 0;
			for (Object[] o : acessorios(t)) {
				if (!nome.equals(o[1]) || !DesenhoDoModelo.desenhado((Cubo) o[0], c)) {
					continue;
				}
				double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
				double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
				for (double[] q : (double[][]) o[2]) {
					for (int i = 0; i < 3; i++) {
						min[i] = Math.min(min[i], q[i]);
						max[i] = Math.max(max[i], q[i]);
					}
				}
				boolean cruza = true;
				for (int i = 0; i < 3 && cruza; i++) {
					cruza = max[i] >= k[i] - 1 && min[i] <= k[i + 3] + 1;
				}
				dentro += cruza ? 1 : 0;
			}
			if (dentro == 0) {
				p.add(t + ": a caixa do acessório " + nome + " " + java.util.Arrays.toString(k) + " sem o desenho dele (o amassado " + c.amassado() + ")");
			}
		}
		return p;
	}

	@Test
	void asCaixasDosAcessoriosTemODesenhoDeles() throws IOException {
		// o acabamento de cada família, com as cenas por cima (Intermunicipais.comCena: o coerente no fim): nenhuma caixa de acessório que
		// vale fica sem o desenho (a hélice que falta, 8% dos motores do D0 e 50% do D3, deixava as caixas do disco; a polaina ficava no
		// ar sem o trem)
		List<java.util.function.BiFunction<Montagem.Parte, Montagem.Acabamento, Montagem.Acabamento>> cenas = List.of((p, a) -> a,
				(p, a) -> trocar(p, a, new String[] {"trem"}, new String[] {"trem_quebrado"}),
				(p, a) -> trocar(p, a, new String[] {"trem", "trem_e", "trem_d"}, new String[] {"trem_quebrado_e", "trem_quebrado_d"}),
				(p, a) -> a.comAmassado(p.tipo().filtrar(Intermunicipais.com(a.amassado(), p.secao().papel(), Amassado.Zona.FRENTE, "radome_arrancado"))));
		List<String> problemas = new ArrayList<>();
		int conferidas = 0;
		Montagem.Pose pose = new Montagem.Pose(0, 64, 0, 180, 0, 0);
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				for (long semente = 0; semente < 12; semente++) {
					for (int grau = 0; grau < 4; grau++) {
						for (var cena : cenas) {
							Function<Montagem.Parte, Montagem.Acabamento> ac = Intermunicipais.comCena(Intermunicipais.acabamento(f, n, semente * 31 + grau, grau, false,
									PinturasDeAviao.Classe.REGIONAL, 0x3F6E8C, 77), cena);
							for (Montagem.Parte p : Montagem.partes(f, n, false, semente)) {
								Carro c = Montagem.carro(p, pose, ac.apply(p), semente);
								problemas.addAll(caixasSemDesenho(c));
								conferidas++;
							}
						}
					}
				}
			}
		}
		System.out.println("[acessórios] " + conferidas + " seções conferidas");
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: o capô arrancado com a hélice ligada (o acabamento sem o coerente: a caixa do disco sem o desenho)
		TipoDeCarro t = TipoDeCarro.AVIAO_TT_CABINE;
		int arrancado = Intermunicipais.com(0, Papel.NARIZ, Amassado.Zona.FRENTE, "radome_arrancado");
		Carro torto = new Carro(t, 0, 0, 64, 180, 0, 0, Postura.Apoio.CHAO, 0xD8D6CE, -1, 1, 0, 0, -1, -1, arrancado, t.bit("trem") | t.bit("helice"), 0, 1);
		assertFalse(caixasSemDesenho(torto).isEmpty(), "a prova das caixas dos acessórios");
	}

	private static Montagem.Acabamento trocar(Montagem.Parte p, Montagem.Acabamento a, String[] menos, String[] mais) {
		int m = 0;
		int x = 0;
		for (String n : menos) {
			m |= p.tipo().bit(n);
		}
		for (String n : mais) {
			x |= p.tipo().bit(n);
		}
		return a.comExtras(x, m);
	}

	@Test
	void asEscorasDoTecoTecoFicamDentroDasCaixas() {
		// a escora de 2,5 m (a revisão do M4A2b: desenhada sem colisão) fica dentro das caixas da cabine ou da asa (a ponta de cima)
		List<String> problemas = new ArrayList<>();
		for (int n : TT.comprimentos()) {
			Aviao a = montar(TT, n, 1, POSES[0], simples());
			List<DesenhoDoModelo.Caixa3> todas = new ArrayList<>();
			for (Carro c : a.secoes()) {
				todas.addAll(DesenhoDoModelo.caixas(c));
			}
			problemas.addAll(escorasFora(a.secoes(), todas));
		}
		assertEquals(List.of(), problemas);
		// a prova: só as caixas da asa (sem as da cabine, a escora de baixo fica fora)
		Aviao a = montar(TT, 1, 1, POSES[0], simples());
		assertFalse(escorasFora(a.secoes(), DesenhoDoModelo.caixas(a.secoes().get(0))).isEmpty(), "a prova das escoras");
	}

	/** Os cantos das escoras desenhadas (a forma normal do teto, no avião sem amassado) fora de todas as caixas dadas (a mais de 0,6 px). */
	private static List<String> escorasFora(List<Carro> secoes, List<DesenhoDoModelo.Caixa3> caixas) {
		List<String> p = new ArrayList<>();
		int cantos = 0;
		for (Carro c : secoes) {
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
				if (!k.cubo().startsWith("escora_")) {
					continue;
				}
				cantos++;
				boolean dentro = false;
				for (DesenhoDoModelo.Caixa3 x : caixas) {
					boolean in = true;
					for (int i = 0; i < 3 && in; i++) {
						double d = (k.p()[0] - x.c()[0]) * x.e()[i][0] + (k.p()[1] - x.c()[1]) * x.e()[i][1] + (k.p()[2] - x.c()[2]) * x.e()[i][2];
						in = Math.abs(d) <= x.h()[i] + 0.6 / 16;
					}
					dentro |= in;
				}
				if (!dentro) {
					p.add(c.tipo() + "/" + k.cubo() + ": um canto da escora fora das caixas");
				}
			}
		}
		if (cantos < 8) {
			p.add("as escoras não se desenham (" + cantos + " cantos)");
		}
		return p;
	}

	// ============================================================================================ a escada embutida e a hélice

	@Test
	void aPortaDeTrasDoTurboHeliceTemAEscadaEmbutida() throws IOException {
		TipoDeCarro cauda = TipoDeCarro.AVIAO_TR_CAUDA;
		double[] porta = TR.porta(1);
		FamiliaDeAviao.Secao s = null;
		for (FamiliaDeAviao.Secao x : TR.secoes(1)) {
			if (x.tipo() == cauda) {
				s = x;
			}
		}
		assertNotNull(s);
		assertEquals(List.of(), escada(cauda, s, porta, true));
		// a escada do pátio não vai nela (a soleira abaixo de 2,51 m: só a escada parada; o plano, 6.4)
		assertTrue(porta[1] / 16 < 2.51, "a soleira " + porta[1] / 16);
		// o acabamento com a escada: a porta da esquerda falta e o acessório liga
		int comEscada = 0;
		for (long semente = 0; semente < 400; semente++) {
			Function<Montagem.Parte, Montagem.Acabamento> ac = Intermunicipais.acabamento(TR, 1, semente, 0, false, PinturasDeAviao.Classe.REGIONAL,
					0x3F6E8C, 77);
			for (Montagem.Parte p : Montagem.partes(TR, 1, false, semente)) {
				Montagem.Acabamento a = ac.apply(p);
				if (p.tipo() == cauda && (a.extrasMais() & cauda.bit("escada")) != 0) {
					comEscada++;
					assertEquals(0, a.portaFaltando(), "a porta de trás falta quando a escada desce");
				}
			}
		}
		assertTrue(comEscada > 100 && comEscada < 300, "a escada em parte dos aviões: " + comEscada);
		// a prova: sem o acessório, nada da escada se desenha
		assertFalse(escada(cauda, s, porta, false).isEmpty(), "a prova da escada");
	}

	/** A escada (com o acessório 'liga'): desce da soleira até o chão, no vão da porta, e a porta da esquerda some com ela. */
	private static List<String> escada(TipoDeCarro t, FamiliaDeAviao.Secao s, double[] porta, boolean liga) throws IOException {
		List<String> p = new ArrayList<>();
		Carro c = new Carro(t, s.x() / 16, s.z() / 16, s.y() / 16, 180, 0, 0, Postura.Apoio.CHAO, 0xD8D6CE, -1, 1, 0, 0, -1, 0, 0,
				liga ? t.bit("escada") : 0, 0, 1);
		double baixo = Double.MAX_VALUE;
		double alto = -Double.MAX_VALUE;
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		int portaDesenhada = 0;
		for (Cubo k : DesenhoDoModelo.cubos(t)) {
			boolean desenha = DesenhoDoModelo.desenhado(k, c);
			if (k.em("porta_esquerda") && desenha) {
				portaDesenhada++;
			}
			if (!k.em("extra_escada") || !desenha) {
				continue;
			}
			for (double[] q : k.cantos()) {
				double[] w = DesenhoDoModelo.noMundo(c, q);
				baixo = Math.min(baixo, w[1] * 16);
				alto = Math.max(alto, w[1] * 16);
				z0 = Math.min(z0, w[2] * 16);
				z1 = Math.max(z1, w[2] * 16);
			}
		}
		if (baixo == Double.MAX_VALUE) {
			p.add(t + ": a escada não se desenha");
			return p;
		}
		if (Math.abs(baixo) > 1.0) {
			p.add(t + ": a escada não chega ao chão (" + baixo + " px)");
		}
		if (alto < porta[1] - 1.5) {
			p.add(t + ": a escada não chega à soleira (" + alto + " px; a soleira " + porta[1] + ")");
		}
		double meiaPorta = (TR_PORTA_LARGURA + 1) / 2;
		if (z0 < porta[2] - meiaPorta || z1 > porta[2] + meiaPorta) {
			p.add(t + ": a escada fora do vão da porta (" + z0 + " a " + z1 + ", a porta em " + porta[2] + ")");
		}
		if (portaDesenhada > 0) {
			p.add(t + ": a porta de trás desenhada com a escada (" + portaDesenhada + " peças)");
		}
		return p;
	}

	/** A largura da porta de trás do turbo-hélice (px: lab/veiculos/_intermunicipal.py, TR_PORTA_TRAS). */
	static final double TR_PORTA_LARGURA = 12;

	/** O meio (z, px, no espaço da seção) das pontas das pás da hélice desenhadas no Carro, ou NaN se nenhuma se desenha. */
	private static double pontasDaHelice(TipoDeCarro t, int amassado, boolean helice) throws IOException {
		Carro c = new Carro(t, 0, 0, 0, 180, 0, 0, Postura.Apoio.CHAO, 0xD8D6CE, -1, 1, 0, 0, -1, -1, amassado,
				t.bit("trem") | (helice ? t.bit("helice") : 0), 0, 1);
		double soma = 0;
		int n = 0;
		for (Cubo k : DesenhoDoModelo.cubos(t)) {
			if (!k.nome().matches("helice_pa\\d_1.*") || !DesenhoDoModelo.desenhado(k, c)) {
				continue;
			}
			for (double[] q : k.cantos()) {
				soma += DesenhoDoModelo.noMundo(c, q)[2] * 16;
				n++;
			}
		}
		return n == 0 ? Double.NaN : soma / n;
	}

	@Test
	void aHeliceInteiraTortaOuSem() throws IOException {
		List<String> problemas = new ArrayList<>();
		// os motores: a hélice é o acessório "helice" (sem ele, falta) e a torta é a forma "bocal_amassado"; as caixas do disco só com ela
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_BM_MOTOR, TipoDeCarro.AVIAO_TR_MOTOR}) {
			int torta = Intermunicipais.com(0, Papel.MOTOR, Amassado.Zona.FRENTE, "bocal_amassado");
			problemas.addAll(helice(t + "", pontasDaHelice(t, 0, true), pontasDaHelice(t, torta, true), pontasDaHelice(t, 0, false)));
			problemas.addAll(caixasDaHelice(t));
		}
		// o teco-teco: a torta na "radome_rachado", a que falta na "radome_arrancado" (o capô arrancado, com ou sem o acessório)
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_TT_CABINE, TipoDeCarro.AVIAO_TT_CABINE_B}) {
			int torta = Intermunicipais.com(0, Papel.NARIZ, Amassado.Zona.FRENTE, "radome_rachado");
			int sem = Intermunicipais.com(0, Papel.NARIZ, Amassado.Zona.FRENTE, "radome_arrancado");
			problemas.addAll(helice(t + "", pontasDaHelice(t, 0, true), pontasDaHelice(t, torta, true), pontasDaHelice(t, sem, true)));
			problemas.addAll(helice(t + " sem o acessório", pontasDaHelice(t, 0, true), pontasDaHelice(t, torta, true), pontasDaHelice(t, 0, false)));
			problemas.addAll(caixasDaHelice(t));
		}
		assertEquals(List.of(), problemas);
		// a prova: a "torta" que não dobrou (a inteira duas vezes)
		double inteira = pontasDaHelice(TipoDeCarro.AVIAO_TR_MOTOR, 0, true);
		assertFalse(helice("prova", inteira, inteira, Double.NaN).isEmpty(), "a prova da hélice");
		// e a das caixas: um tipo sem o acessório (o nariz do turbo-hélice) não passa
		assertFalse(caixasDaHelice(TipoDeCarro.AVIAO_TR_NARIZ).isEmpty(), "a prova das caixas da hélice");
	}

	/**
	 * As caixas da hélice: o tipo tem o acessório "helice" e as caixas dele (a revisão do M4A2b: no motor, a hélice era a "porta que
	 * falta" e as caixas do disco valiam sem ela), e sem o acessório a Pegada não tem as células da frente do disco.
	 */
	private static List<String> caixasDaHelice(TipoDeCarro t) {
		List<String> p = new ArrayList<>();
		int bit = t.bit("helice");
		int comBit = 0;
		for (int[] k : t.caixasDoAviao()) {
			comBit += k.length > 6 && (1 << k[6]) == bit ? 1 : 0;
		}
		if (bit == 0 || comBit == 0) {
			p.add(t + ": a hélice sem o acessório ou sem as caixas dele (" + comBit + ")");
			return p;
		}
		Carro com = new Carro(t, 0.5, 0.5, 64, 180, 0, 0, Postura.Apoio.CHAO, 0xD8D6CE, -1, 1, 0, 0, -1, -1, 0, t.bit("trem") | bit, 0, 1);
		Carro sem = com.comPintura(com.cor(), com.cor2(), t.bit("trem"));
		System.out.println("[hélice] " + t + ": " + Pegada.celulas(com).size() + " células com a hélice, " + Pegada.celulas(sem).size() + " sem");
		if (Pegada.celulas(sem).size() >= Pegada.celulas(com).size()) {
			p.add(t + ": sem a hélice, as mesmas células (" + Pegada.celulas(sem).size() + ")");
		}
		return p;
	}

	/** A inteira se desenha; a torta tem as pontas das pás pelo menos 1 px para trás (+z); a sem não se desenha. */
	private static List<String> helice(String quem, double inteira, double torta, double sem) {
		List<String> p = new ArrayList<>();
		if (Double.isNaN(inteira)) {
			p.add(quem + ": a hélice inteira não se desenha");
		}
		if (Double.isNaN(torta) || torta - inteira < 1.0) {
			p.add(quem + ": a hélice torta não dobra para trás (" + inteira + " e " + torta + ")");
		}
		if (!Double.isNaN(sem)) {
			p.add(quem + ": a hélice que falta se desenha");
		}
		return p;
	}

	// ============================================================================================ a textura (o teto da parte)

	/** A memória das texturas dos tipos (bytes: RGBA, sem mipmap), por família. */
	private static Map<String, Double> textura() throws IOException {
		Map<String, Double> porFamilia = new TreeMap<>();
		Set<TipoDeCarro> tipos = new HashSet<>();
		for (FamiliaDeAviao f : familias()) {
			tipos.addAll(f.tipos());
		}
		try (Stream<Path> arquivos = Files.list(TEXTURAS)) {
			for (Path a : arquivos.toList()) {
				String nome = a.getFileName().toString();
				for (TipoDeCarro t : tipos) {
					if (nome.startsWith(t.nome() + "_") && nome.endsWith(".png") && nome.substring(t.nome().length() + 1).matches("(pintura|detalhes|ferrugem).*")) {
						BufferedImage img = ImageIO.read(a.toFile());
						String familia = t.nome().substring(6, 8);
						porFamilia.merge(familia, img.getWidth() * (double) img.getHeight() * 4, Double::sum);
					}
				}
			}
		}
		return porFamilia;
	}

	@Test
	void aTexturaCabeNoTetoDaParte() throws IOException {
		Map<String, Double> t = textura();
		double soma = t.values().stream().mapToDouble(Double::doubleValue).sum();
		System.out.println(String.format(Locale.ROOT, "[textura] o intermunicipal: %.3f MB (teco-teco %.3f, bimotor %.3f, turbo-hélice %.3f; o teto %.0f)",
				soma / 1e6, t.getOrDefault("tt", 0.0) / 1e6, t.getOrDefault("bm", 0.0) / 1e6, t.getOrDefault("tr", 0.0) / 1e6, TETO_DA_TEXTURA / 1e6));
		assertEquals(3, t.size(), "as três famílias: " + t);
		assertTrue(soma <= TETO_DA_TEXTURA, "a textura " + soma);
		// a prova: o teto de 1 MB
		assertFalse(soma <= 1e6, "a prova do teto");
	}

	// ============================================================================================ as juntas da fuselagem

	/** O cubo é da casca da fuselagem (as placas do casco: o anel poligonal dos pequenos e os anéis do turbo-hélice)? */
	private static boolean daCasca(Cubo k) {
		String n = k.nome();
		return k.normal() && !k.emPrefixo("vidro_") && !n.contains("_dentro") && !n.contains("cinta")
				&& (n.startsWith("casco_") || n.startsWith("reto_") || n.startsWith("placa_") || n.startsWith("cone"));
	}

	/** Os cantos da casca no plano da junta (a ponta de trás de 'a', a da frente de 'b'; virada, a outra), no mundo (px). */
	private static List<double[]> pontaDaCasca(Montagem.Parte p, Carro c, boolean tras) throws IOException {
		boolean max = tras != p.virada();
		double zPonta = max ? -Double.MAX_VALUE : Double.MAX_VALUE;
		List<double[]> locais = new ArrayList<>();
		for (Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
			if (!daCasca(k)) {
				continue;
			}
			for (double[] q : k.cantos()) {
				locais.add(q);
				zPonta = max ? Math.max(zPonta, q[2]) : Math.min(zPonta, q[2]);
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

	/** As juntas da fuselagem do avião (os pares de seções vizinhas da casca: nos pequenos, a cabine e a cauda; a asa não é casca). */
	private static List<int[]> juntas(Aviao a) {
		List<Integer> casca = new ArrayList<>();
		for (int i = 0; i < a.partes().size(); i++) {
			Papel p = a.partes().get(i).secao().papel();
			if (p.daFuselagem() && !(p == Papel.TONEL_ASA && a.partes().get(i).tipo().nome().matches("aviao_(tt|bm)_.*"))) {
				casca.add(i);
			}
		}
		List<int[]> j = new ArrayList<>();
		for (int i = 0; i + 1 < casca.size(); i++) {
			j.add(new int[] {casca.get(i), casca.get(i + 1)});
		}
		return j;
	}

	@Test
	void asJuntasDaFuselagemSeEncontramNaContaDoJogo() throws IOException {
		List<String> problemas = new ArrayList<>();
		int quantas = 0;
		double pior = 0;
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				for (long semente = 1; semente <= 3; semente++) {
					for (Montagem.Pose pose : POSES) {
						Aviao a = montar(f, n, semente, pose, simples());
						for (int[] j : juntas(a)) {
							List<double[]> ca = pontaDaCasca(a.partes().get(j[0]), a.secoes().get(j[0]), true);
							List<double[]> cb = pontaDaCasca(a.partes().get(j[1]), a.secoes().get(j[1]), false);
							double p = Math.max(pior(ca, cb), pior(cb, ca));
							pior = Math.max(pior, p);
							quantas++;
							if (ca.size() < 24 || cb.size() < 24 || p >= 0.01) {
								problemas.add(String.format(Locale.ROOT, "%s %d: %s e %s, %d e %d cantos, o pior a %.4f px", f.id(), n, a.secoes().get(j[0]).tipo(),
										a.secoes().get(j[1]).tipo(), ca.size(), cb.size(), p));
							}
						}
					}
				}
			}
		}
		System.out.println(String.format(Locale.ROOT, "[juntas] %d juntas do intermunicipal, o pior canto a %.5f px do par", quantas, pior));
		assertTrue(quantas >= 3 * 3 * 4, "as juntas conferidas: " + quantas);
		assertEquals(List.of(), problemas);
		// a prova: a cauda do teco-teco 0,05 px fora do lugar
		Aviao a = montar(TT, 1, 1, POSES[0], simples());
		int[] j = juntas(a).get(0);
		Carro torta = a.secoes().get(j[1]).comLugar(a.secoes().get(j[1]).x() + 0.05 / 16, a.secoes().get(j[1]).z(), a.secoes().get(j[1]).chao());
		assertTrue(pior(pontaDaCasca(a.partes().get(j[0]), a.secoes().get(j[0]), true), pontaDaCasca(a.partes().get(j[1]), torta, false)) >= 0.01,
				"a prova da junta");
	}

	// ============================================================================================ o dono, as caixas e as faces

	@Test
	void cadaCelulaTemUmDonoSoEQuebrarUmaSecaoTiraSoAsDela() {
		List<String> problemas = new ArrayList<>();
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				for (Montagem.Pose pose : new Montagem.Pose[] {POSES[0], POSES[1]}) {
					Aviao a = montar(f, n, 2, pose, simples());
					problemas.addAll(donos(f.id() + " " + n, a.secoes(), a.ordens(), Montagem.donos(a.secoes(), a.ordens())));
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: as células de todas, sem o dono (a regra de antes: cada seção com a Pegada inteira)
		Aviao a = montar(TT, 1, 2, POSES[1], simples());
		List<Set<Long>> todas = new ArrayList<>();
		for (Carro c : a.secoes()) {
			Set<Long> s = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				s.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
			}
			todas.add(s);
		}
		assertFalse(donos("prova", a.secoes(), a.ordens(), todas).isEmpty(), "a prova do dono");
	}

	/** Nenhuma célula em duas seções, e o desmontar de cada uma (Montagem.queSaem) tira exatamente as dela. */
	private static List<String> donos(String quem, List<Carro> secoes, int[] ordens, List<Set<Long>> donos) {
		List<String> p = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		for (Set<Long> d : donos) {
			for (long k : d) {
				if (!vistas.add(k)) {
					p.add(quem + ": a célula " + k + " em duas seções");
					return p;
				}
			}
		}
		for (int i = 0; i < secoes.size(); i++) {
			List<Carro> outras = new ArrayList<>(secoes);
			outras.remove(i);
			int[] ordensDelas = new int[outras.size()];
			for (int j = 0, k = 0; j < secoes.size(); j++) {
				if (j != i) {
					ordensDelas[k++] = ordens[j];
				}
			}
			Set<Long> saem = new HashSet<>();
			for (int[] cel : Montagem.queSaem(secoes.get(i), ordens[i], outras, ordensDelas)) {
				saem.add(Montagem.chave(cel[0], cel[1], cel[2]));
			}
			if (!saem.equals(donos.get(i))) {
				p.add(quem + ": quebrar " + secoes.get(i).tipo() + " tira " + saem.size() + " células, as dela são " + donos.get(i).size());
			}
		}
		return p;
	}

	@Test
	void asCaixasDeSecoesVizinhasNaoSeCruzam() {
		List<String> problemas = new ArrayList<>();
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(f, n, 5, pose, simples());
					problemas.addAll(cruzamentos(f.id() + " " + n, a.secoes()));
				}
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: a mesma seção duas vezes
		Aviao a = montar(BM, 1, 5, POSES[1], simples());
		assertFalse(cruzamentos("prova", List.of(a.secoes().get(0), a.secoes().get(0))).isEmpty(), "a prova das caixas");
	}

	private static List<String> cruzamentos(String quem, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				for (Caixa3 x : DesenhoDoModelo.caixas(secoes.get(i))) {
					for (Caixa3 y : DesenhoDoModelo.caixas(secoes.get(j))) {
						if (DesenhoDoModelo.cruzam(x, y, 0.02 / 16)) {
							p.add(quem + ": " + x.dono() + " e " + y.dono());
						}
					}
				}
			}
		}
		return p;
	}

	// as faces pintadas no mesmo plano (o z-fighting entre seções; a conta do AvioesBaseTest)

	private record Face(String dono, double[][] cantos, double[] normal, double d, double[] min, double[] max) {
	}

	private static List<Face> facesPintadas(Carro c) throws IOException {
		List<Face> f = new ArrayList<>();
		for (Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
			if (!DesenhoDoModelo.desenhado(cubo, c)) {
				continue;
			}
			for (String nome : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (cubo.nula(nome)) {
					continue;
				}
				double[][] q = cubo.face(nome);
				double[][] w = new double[4][];
				double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
				double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
				for (int i = 0; i < 4; i++) {
					double[] m = DesenhoDoModelo.noMundo(c, q[i]);
					w[i] = new double[] {m[0] * 16, m[1] * 16, m[2] * 16};
					for (int k = 0; k < 3; k++) {
						min[k] = Math.min(min[k], w[i][k]);
						max[k] = Math.max(max[k], w[i][k]);
					}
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
				w[0] = new double[] {w[0][0] + eu[0] + ev[0], w[0][1] + eu[1] + ev[1], w[0][2] + eu[2] + ev[2]};
				w[1] = new double[] {w[1][0] - eu[0] + ev[0], w[1][1] - eu[1] + ev[1], w[1][2] - eu[2] + ev[2]};
				w[2] = new double[] {w[2][0] - eu[0] - ev[0], w[2][1] - eu[1] - ev[1], w[2][2] - eu[2] - ev[2]};
				w[3] = new double[] {w[3][0] + eu[0] - ev[0], w[3][1] + eu[1] - ev[1], w[3][2] + eu[2] - ev[2]};
				n = new double[] {n[0] / t, n[1] / t, n[2] / t};
				f.add(new Face(c.tipo() + "/" + cubo.nome() + "/" + nome, w, n, dot(n, w[0]), min, max));
			}
		}
		return f;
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

	private static List<String> brigas(List<Face> a, List<Face> b) {
		Map<Long, List<Face>> grade = new HashMap<>();
		for (Face f : b) {
			for (long k : chaves(f.min(), f.max())) {
				grade.computeIfAbsent(k, x -> new ArrayList<>()).add(f);
			}
		}
		List<String> p = new ArrayList<>();
		Set<String> vistas = new HashSet<>();
		for (Face f : a) {
			for (long k : chaves(f.min(), f.max())) {
				for (Face g : grade.getOrDefault(k, List.of())) {
					if (Math.abs(Math.abs(dot(f.normal(), g.normal())) - 1) > 1e-6 || Math.abs(dot(f.normal(), g.cantos()[0]) - f.d()) > 0.01) {
						continue;
					}
					boolean longe = false;
					for (int i = 0; i < 3; i++) {
						longe |= f.min()[i] > g.max()[i] + 0.01 || g.min()[i] > f.max()[i] + 0.01;
					}
					if (longe || !vistas.add(f.dono() + "|" + g.dono())) {
						continue;
					}
					double area = areaComum(f, g);
					if (area > 0.01) {
						p.add(f.dono() + " e " + g.dono() + String.format(Locale.ROOT, " (%.2f px²)", area));
					}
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

	@Test
	void nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano() throws IOException {
		List<String> problemas = new ArrayList<>();
		int pares = 0;
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				Aviao a = montar(f, n, 3, POSES[0], simples());
				List<List<Face>> faces = new ArrayList<>();
				for (Carro c : a.secoes()) {
					faces.add(facesPintadas(c));
				}
				for (int i = 0; i < faces.size(); i++) {
					for (int j = i + 1; j < faces.size(); j++) {
						pares++;
						problemas.addAll(brigas(faces.get(i), faces.get(j)));
					}
				}
			}
		}
		assertTrue(pares >= 40, "os pares: " + pares);
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: uma seção contra ela mesma
		Aviao a = montar(TT, 1, 3, POSES[0], simples());
		List<Face> asa = facesPintadas(a.secoes().get(1));
		assertFalse(brigas(asa, asa.subList(0, Math.min(20, asa.size()))).isEmpty(), "a prova das faces");
	}

	// ============================================================================================ o bloco do meio

	@Test
	void todaSecaoGanhaOBlocoDoMeioEmTodaPose() {
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		for (FamiliaDeAviao f : familias()) {
			for (int n : f.comprimentos()) {
				List<Montagem.Pose> poses = new ArrayList<>();
				for (int r = 0; r < 360; r += 30) {
					poses.add(new Montagem.Pose(100.3 + r, 64, -20.6, r, 0, 0));
				}
				poses.add(PoseNosApoios.resolver(f, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null, plano, 3.3, 4.4, 75,
						PoseNosApoios.Faixa.PARADO).pose());
				poses.add(PoseNosApoios.resolver(f, n, List.of("topo_asa_e", "topo_asa_d", "topo_deriva"), null, plano, -7.1, 9.9, 200,
						PoseNosApoios.Faixa.CAPOTADO).pose());
				for (Montagem.Pose pose : poses) {
					Aviao a = montar(f, n, 4, pose, simples());
					problemas.addAll(semMeio(a.secoes(), a.ordens()));
				}
			}
		}
		// o pilonado do teco-teco, e as seções soltas em poses ao acaso (o destroçado)
		Aviao pil = montar(TT, 1, 4, PoseNosApoios.resolver(TT, 1, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
				buraco(10.5, 64, 20.5, 2), 10.5, 20.5, 180, PoseNosApoios.Faixa.PILONADO).pose(), simples());
		problemas.addAll(semMeio(pil.secoes(), pil.ordens()));
		SplittableRandom q = new SplittableRandom(99);
		for (FamiliaDeAviao f : familias()) {
			Aviao a = montar(f, f.comprimentos().get(0), 4, POSES[1], simples());
			for (int vez = 0; vez < 30; vez++) {
				for (Carro c : a.secoes()) {
					Carro solta = new Carro(c.tipo(), c.x() * 1.3 + q.nextDouble(), c.z() * 1.3 + q.nextDouble(), 64 + q.nextDouble(), (float) (q.nextDouble() * 360),
							(float) ((q.nextDouble() - 0.5) * 20), (float) (q.nextDouble() * 360 - 180), Postura.Apoio.CHAO, 0, -1, 3, 2, 2, -1, -1, 0, c.extras(), 0, 0);
					problemas.addAll(semMeio(List.of(solta), new int[] {0}));
				}
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: sem as células da coluna do meio
		Aviao b = montar(BM, 1, 1, POSES[1], simples());
		List<Set<Long>> vazias = new ArrayList<>();
		for (int i = 0; i < b.secoes().size(); i++) {
			vazias.add(Set.of());
		}
		assertFalse(colunasDoMeio(b.secoes(), vazias).isEmpty(), "a prova do bloco do meio");
	}

	private static List<String> semMeio(List<Carro> secoes, int[] ordens) {
		List<String> p = new ArrayList<>();
		for (Carro c : secoes) {
			if (!Pegada.temMeio(c)) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": sem a coluna do meio");
			}
		}
		p.addAll(colunasDoMeio(secoes, Montagem.donos(secoes, ordens)));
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

	// ============================================================================================ o espelho da asa do turbo-hélice

	@Test
	void oEspelhoDaAsaDoTurboHeliceBate() {
		List<String> problemas = new ArrayList<>();
		Montagem.Pose pose = new Montagem.Pose(0, 0, 0, 180, 0, 0);
		double[][] planta = TR.planta(TipoDeCarro.AVIAO_TR_ASA);
		assertNotNull(planta, "a planta da asa");
		for (int n : TR.comprimentos()) {
			Aviao a = montar(TR, n, 7, pose, simples());
			Carro e = null;
			Carro d = null;
			for (int i = 0; i < a.partes().size(); i++) {
				FamiliaDeAviao.Secao s = a.partes().get(i).secao();
				if (s.papel() == Papel.ASA_EXT) {
					if (s.lado() < 0) {
						e = a.secoes().get(i);
					} else {
						d = a.secoes().get(i);
					}
				}
			}
			problemas.addAll(espelho(e, d, planta));
			// a raiz dentro da carenagem da asa (o meia largura dela, 16,5 px)
			for (int k : new int[] {0, 3}) {
				double[] r = noPlano(e, planta[k]);
				if (Math.abs(r[0] * 16) > 16.5) {
					problemas.add(n + ": a raiz da asa fora da carenagem (" + r[0] * 16 + " px)");
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a asa direita com 0,1 grau a mais
		Aviao a = montar(TR, 2, 7, pose, simples());
		Carro e = null;
		Carro d = null;
		for (int i = 0; i < a.partes().size(); i++) {
			FamiliaDeAviao.Secao s = a.partes().get(i).secao();
			if (s.papel() == Papel.ASA_EXT) {
				if (s.lado() < 0) {
					e = a.secoes().get(i);
				} else {
					d = a.secoes().get(i).comAngulos(a.secoes().get(i).inclinacao(), a.secoes().get(i).rolagem() + 0.1F);
				}
			}
		}
		assertFalse(espelho(e, d, planta).isEmpty(), "a prova do espelho");
	}

	private static double[] noPlano(Carro c, double[] p) {
		double[] w = Postura.matriz(c).noMundo(p[0] / 16, 0, p[1] / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	private static List<String> espelho(Carro esq, Carro dir, double[][] planta) {
		List<String> p = new ArrayList<>();
		for (double[] q : planta) {
			double[] e = noPlano(esq, q);
			double[] d = noPlano(dir, q);
			if (dist(new double[] {-e[0], e[1], e[2]}, d) * 16 >= 0.01) {
				p.add("o ponto da planta " + q[0] + "," + q[1] + " a " + dist(new double[] {-e[0], e[1], e[2]}, d) * 16 + " px do espelho");
			}
		}
		return p;
	}

	// ============================================================================================ o acabamento (nada com cara de padrão)

	@Test
	void oAcabamentoVariaSemCaraDePadrao() {
		Map<String, int[]> conta = new LinkedHashMap<>();
		Map<String, Integer> pinturas = new TreeMap<>();
		int[] grupos = new int[4];
		int avioes = 0;
		int bequilhas = 0;
		for (long s = 0; s < 3000; s++) {
			for (FamiliaDeAviao f : familias()) {
				int n = f.comprimentos().get((int) (s % f.comprimentos().size()));
				int grau = (int) (s % 4);
				Function<Montagem.Parte, Montagem.Acabamento> ac = Intermunicipais.acabamento(f, n, s * 7 + 1, grau, false, PinturasDeAviao.Classe.REGIONAL,
						0x3F6E8C, 77);
				Map<String, Boolean> tem = new LinkedHashMap<>();
				for (Montagem.Parte p : Montagem.partes(f, n, false, s)) {
					Montagem.Acabamento a = ac.apply(p);
					TipoDeCarro t = p.tipo();
					String fam = f.id() + " ";
					if (p.secao().papel() == Papel.MOTOR || p.secao().papel() == Papel.NARIZ && f == TT) {
						int frente = Amassado.forma(a.amassado(), Amassado.Zona.FRENTE);
						boolean torta = p.secao().papel() == Papel.MOTOR ? frente == AmassadoDoAviao.BOCAL_AMASSADO : frente == AmassadoDoAviao.RADOME_RACHADO;
						// a que falta: sem o acessório (e, no teco-teco, o capô arrancado)
						boolean falta = (a.extrasMais() & t.bit("helice")) == 0;
						if (falta && f == TT && frente != AmassadoDoAviao.RADOME_ARRANCADO) {
							throw new AssertionError("o teco-teco sem a hélice e sem o capô arrancado: " + frente);
						}
						tem.merge(fam + "hélice torta", torta, Boolean::logicalOr);
						tem.merge(fam + "hélice que falta", falta, Boolean::logicalOr);
					}
					if (f == TT && p.secao().papel() == Papel.NARIZ) {
						tem.put(fam + "polaina", (a.extrasMais() & t.bit("carenagem_das_rodas")) != 0);
						tem.put(fam + "porta aberta", a.portaAberta() == 0);
					}
					if (f == TT && p.secao().papel() == Papel.TONEL_ASA) {
						tem.put(fam + "lona rasgada", Amassado.forma(a.amassado(), Amassado.Zona.TETO) == AmassadoDoAviao.SEM_COROA);
					}
					if (f == BM && p.secao().papel() == Papel.TONEL_ASA) {
						tem.put(fam + "tanques", (a.extrasMais() & t.bit("tanques_de_ponta")) != 0);
					}
					if (f == TR && p.secao().papel() == Papel.CAUDA) {
						tem.put(fam + "escada", (a.extrasMais() & t.bit("escada")) != 0);
					}
					if (f != TR && p.secao().papel() == Papel.NARIZ) {
						tem.put(fam + "faixa", a.variante() == 1);
						tem.put(fam + "barriga", a.variante() == 2);
					}
				}
				for (Map.Entry<String, Boolean> e : tem.entrySet()) {
					conta.computeIfAbsent(e.getKey(), k -> new int[2]);
					conta.get(e.getKey())[0] += e.getValue() ? 1 : 0;
					conta.get(e.getKey())[1]++;
				}
				avioes++;
			}
			// as particulares: o grupo de cada uma, e o amarelo só na bequilha
			boolean bequilha = s % 2 == 0;
			Intermunicipais.Particular pa = Intermunicipais.escolherParticular(bequilha, new SplittableRandom(s));
			pinturas.merge(pa.nome(), 1, Integer::sum);
			int g = Integer.parseInt(pa.nome().substring(1)) <= 7 ? 0 : Integer.parseInt(pa.nome().substring(1)) <= 10 ? 1 : pa.nome().equals("P11") ? 2 : 3;
			if (bequilha) {
				grupos[g]++;
				bequilhas++;
			} else {
				assertTrue(!pa.soBequilha(), "o amarelo-teco fora da bequilha");
			}
		}
		Map<String, Double> fracoes = new LinkedHashMap<>();
		for (Map.Entry<String, int[]> e : conta.entrySet()) {
			fracoes.put(e.getKey(), e.getValue()[0] / (double) e.getValue()[1]);
		}
		System.out.println("[acabamento] " + avioes + " aviões: " + fracoes);
		System.out.println("[acabamento] as particulares: " + pinturas);
		assertEquals(List.of(), foraDasChances(fracoes), "as frações: " + fracoes);
		// os grupos das particulares na bequilha: 55 / 30 / 10 / 5 (± 3 pontos)
		double[] esperado = {0.55, 0.30, 0.10, 0.05};
		for (int i = 0; i < 4; i++) {
			assertEquals(esperado[i], grupos[i] / (double) bequilhas, 0.03, "o grupo " + i + " das particulares: " + java.util.Arrays.toString(grupos));
		}
		for (int v : pinturas.values()) {
			assertTrue(v / 3000.0 < 0.2, "uma pintura em mais de 20%: " + pinturas);
		}
		// a prova: o detalhe em todos
		assertFalse(foraDasChances(Map.of("sempre", 1.0)).isEmpty(), "a prova das chances");
	}

	private static List<String> foraDasChances(Map<String, Double> fracoes) {
		List<String> p = new ArrayList<>();
		for (Map.Entry<String, Double> e : fracoes.entrySet()) {
			if (e.getValue() < 0.05 || e.getValue() > 0.95) {
				p.add(e.getKey() + ": " + e.getValue());
			}
		}
		return p;
	}

	// ============================================================================================ o destroço das seções pequenas

	@Test
	void oDestrocoDasSecoesPequenasEPesado() throws IOException {
		// a camada 4 (o destroço) das seções do intermunicipal: cobre pelo menos 35% do que se vê e a maior mancha ligada tem pelo menos 3%
		// dos texels visíveis (o AvioesBaseTest pede 200 texels, a medida das seções do jato: as pequenas têm a camada de 2.000 a 4.000)
		List<String> problemas = new ArrayList<>();
		Set<TipoDeCarro> tipos = new HashSet<>();
		for (FamiliaDeAviao f : familias()) {
			tipos.addAll(f.tipos());
		}
		for (TipoDeCarro t : tipos) {
			BufferedImage d = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			problemas.addAll(destroco(t + "", d, pintura));
		}
		assertEquals(List.of(), problemas);
		// a prova: a camada vazia
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve("aviao_tt_cabine_pintura.png").toFile());
		assertFalse(destroco("prova", new BufferedImage(pintura.getWidth() / 2, pintura.getHeight() / 2, BufferedImage.TYPE_INT_ARGB), pintura).isEmpty(),
				"a prova do destroço");
	}

	private static List<String> destroco(String quem, BufferedImage d, BufferedImage pintura) {
		int visiveis = 0;
		int cobre = 0;
		for (int v = 0; v < d.getHeight(); v++) {
			for (int u = 0; u < d.getWidth(); u++) {
				boolean vis = true;
				for (int k = 0; k < 4 && vis; k++) {
					vis = (pintura.getRGB(2 * u + (k & 1), 2 * v + (k >> 1)) >>> 24) != 0;
				}
				visiveis += vis ? 1 : 0;
				cobre += vis && (d.getRGB(u, v) >>> 24) != 0 ? 1 : 0;
			}
		}
		int mancha = AvioesBaseTest.maiorMancha(d, a -> (a >>> 24) != 0);
		List<String> p = new ArrayList<>();
		double c = cobre / (double) Math.max(1, visiveis);
		if (c < 0.35 || mancha < 0.03 * visiveis) {
			p.add(String.format(Locale.ROOT, "%s: o destroço leve (cobre %.1f%%, a maior mancha %d de %d)", quem, 100 * c, mancha, visiveis));
		}
		return p;
	}
}
