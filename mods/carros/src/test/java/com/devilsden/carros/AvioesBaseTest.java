package com.devilsden.carros;

import static com.devilsden.carros.DesenhoDoModelo.caixas;
import static com.devilsden.carros.DesenhoDoModelo.cruzam;
import static com.devilsden.carros.DesenhoDoModelo.cubos;
import static com.devilsden.carros.DesenhoDoModelo.extras;
import static com.devilsden.carros.DesenhoDoModelo.noMundo;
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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.DesenhoDoModelo.Caixa3;
import com.devilsden.carros.DesenhoDoModelo.Cubo;
import com.devilsden.carros.DesenhoDoModelo.Grupo;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.Direction;

/**
 * A BASE DOS AVIÕES (M4A2a, 08/10/2026; o plano do M4A2, 8.3, e a crítica do plano): as seções de avião (Categoria.AVIAO) e a família
 * jato_medio, na conta do jogo. As medidas e as formas contra os .bbmodel (o equivalente dos testes dos carros que ficaram só para as
 * outras categorias: a crítica, 1), o raio de 10 m e o ALCANCE, as células e o bloco do meio em toda pose, as juntas da fuselagem (a
 * menos de 0,01 px, pela rotação do ModelPart: S·R·S), o espelho das asas, as faces pintadas de seções vizinhas no mesmo plano, as
 * caixas vizinhas, o assento, o mapa das faces contra o Cube do jogo, a escada na porta, o DONO de cada célula (a crítica, 4), a
 * espessura e as colunas debaixo da asa (5), a arte igual nas duas faces da peça plana (11), os tonéis vizinhos iguais (12), a cinta
 * por dentro da casca (13), as chances dos detalhes (18), os nomes (22), as variantes da pintura 2, a pose pelos 3 apoios e a caixa com
 * a altura.
 * <p>
 * TODO TESTE TEM DE PODER FALHAR (a crítica): cada conferência é uma função que devolve a lista dos problemas; o teste confere os dados
 * de verdade (a lista vazia) e, uma vez, um dado estragado de propósito (a lista com o problema).
 */
class AvioesBaseTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final Path AMASSADOS_PY = Path.of("../../lab/amassados.py");
	private static final FamiliaDeAviao JM = FamiliasDeAviao.porId("jato_medio");
	/** O raio de fora da casca da fuselagem (px: lab/veiculos/_aviao.py, R) e a espessura das placas (T). */
	private static final double CASCA = 31.5;
	private static final double ESPESSURA = 2;
	private static final double EIXO = 62;

	// ============================================================================================ a leitura, na conta do jogo

	/** Solta os modelos guardados no fim (a classe fica carregada até o fim dos testes do mod). */
	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	private static List<TipoDeCarro> avioes() {
		List<TipoDeCarro> a = new ArrayList<>();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (t.aviao()) {
				a.add(t);
			}
		}
		return a;
	}

	/** O acessório do cubo está ligado nesses bits? (o cubo sem acessório, sempre) */
	private static boolean ligado(TipoDeCarro t, Cubo c, int extras) {
		String e = c.extra();
		return e == null || (extras & t.bit(e.substring(6))) != 0;
	}

	/** O papel de cada tipo de avião na família dele (⛑ 08/10/2026, M4A2b: em todas as famílias registradas, não só no jato_medio). */
	private static Papel papel(TipoDeCarro t) {
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			if (f.toneis().contains(t)) {
				return Papel.TONEL;
			}
			for (int n : f.comprimentos()) {
				for (FamiliaDeAviao.Secao s : f.secoes(n)) {
					if (s.tipo() == t) {
						return s.papel();
					}
				}
			}
		}
		throw new IllegalArgumentException(t + " sem papel em nenhuma família");
	}

	/**
	 * A CASCA REDONDA da fuselagem de uma família (px, do eixo, que é o y 0 da seção da fuselagem): o raio de fora, a espessura das
	 * placas e o meio das janelas; as conferências da cinta e da fuligem pela altura usam a da família do tipo (⛑ 08/10/2026, a revisão
	 * do M4A2b: eram só do jato médio, e as outras famílias ficavam sem elas). NENHUMA: a família sem a casca redonda e sem a cinta (o
	 * casco poligonal do teco-teco e do bimotor).
	 */
	record Casca(double raio, double espessura, double janela) {
	}

	static final Casca NENHUMA = new Casca(0, 0, 0);
	/**
	 * A casca de cada família registrada (o _aviao.py: R, T e Y_JANELA; o _intermunicipal.py: TR_R, TR_T e TR_Y_JANELA). A família que
	 * não está aqui FALHA as conferências (a família nova declara a dela: a cinta e a fuligem não somem caladas).
	 */
	static final Map<String, Casca> CASCAS = Map.of("jato_medio", new Casca(CASCA, ESPESSURA, 10), "turboelice_regional", new Casca(23, 2, 8),
			"teco_teco", NENHUMA, "bimotor", NENHUMA,
			"jato_regional", new Casca(25.5, 2, 7), "jato_largo", new Casca(45, 2, 10));

	/** A casca da família do tipo; null se a família não declarou a dela no CASCAS (o teste acusa). */
	static Casca casca(TipoDeCarro t) {
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			if (f.tipos().contains(t)) {
				return CASCAS.get(f.id());
			}
		}
		return null;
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

	private static Aviao montar(int n, long semente, Montagem.Pose pose) {
		List<Montagem.Parte> partes = Montagem.partes(JM, n, true, semente);
		List<Carro> c = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			c.add(Montagem.carro(p, pose, acabamento(), semente));
		}
		return new Aviao(partes, c);
	}

	private static double dist(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}

	private static final Montagem.Pose[] POSES = {new Montagem.Pose(1000.3, 70.1, -500.7, 37, -4, 8), new Montagem.Pose(12.5, 64, 7.25, 180, 0, 0),
		new Montagem.Pose(-333.9, 90.4, 51.1, 251, 12, -170)};

	// ============================================================================================ as medidas (a crítica, 1)

	@Test
	void asMedidasEOsGruposBatemComOModelo() throws IOException {
		// o equivalente do CarrosTest.asMedidasBatemComOsModelosDoBlockbench: a largura e o comprimento da geometria normal girada
		// (na conta do jogo, vezes a escala), a altura das caixas, os grupos que o desenho usa
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(medidas(t, cubos(t), t.largura, t.comprimento, t.alturaMaxima()));
		}
		assertEquals(List.of(), problemas);
		// a prova: a ficha 1 px mais larga, a altura de outra caixa, e uma peça no grupo das rodas dos carros
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_TONEL_A;
		assertFalse(medidas(t, cubos(t), t.largura + 1, t.comprimento, t.alturaMaxima()).isEmpty(), "a prova da largura");
		assertFalse(medidas(t, cubos(t), t.largura, t.comprimento, t.alturaMaxima() - 1).isEmpty(), "a prova da altura");
		List<Cubo> comRoda = new ArrayList<>(cubos(t));
		Cubo um = comRoda.get(0);
		comRoda.add(new Cubo("roda_prova", List.of(new Grupo("carro", new float[3], null), new Grupo("rodas", new float[3], null)), um.de(), um.ate(),
				null, new float[3], um.faces(), um.uv()));
		assertFalse(medidas(t, comRoda, t.largura, t.comprimento, t.alturaMaxima()).isEmpty(), "a prova das rodas");
	}

	/** As medidas e os grupos do tipo contra os 'cubos' do modelo: a largura, o comprimento e a altura da ficha dados. */
	private static List<String> medidas(TipoDeCarro t, List<Cubo> cubos, int largura, int comprimento, int altura) throws IOException {
		List<String> p = new ArrayList<>();
		double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (Cubo c : cubos) {
			if (!c.normal() || c.emPrefixo("vidro_") || c.em("rodas") || c.em("aros") || Arrays.equals(c.de(), c.ate())) {
				continue;
			}
			for (double[] q : c.cantos()) {
				for (int i = 0; i < 3; i++) {
					min[i] = Math.min(min[i], q[i] * t.escala);
					max[i] = Math.max(max[i], q[i] * t.escala);
				}
			}
		}
		if (largura != (int) Math.ceil(max[0] - min[0] - 1e-6)) {
			p.add(t + ": a largura " + largura + " e o modelo " + (max[0] - min[0]));
		}
		if (comprimento != (int) Math.ceil(max[2] - min[2] - 1e-6)) {
			p.add(t + ": o comprimento " + comprimento + " e o modelo " + (max[2] - min[2]));
		}
		int alto = Integer.MIN_VALUE;
		for (int[] k : t.caixasDoAviao()) {
			alto = Math.max(alto, k[4]);
		}
		if (alto != altura) {
			p.add(t + ": a altura " + altura + " e a da caixa mais alta " + alto);
		}
		// os grupos de cima que o desenho lê (o CarroRenderer tolera os dos carros faltando; o gerador escreve vazios)
		Set<String> grupos = new HashSet<>();
		for (Cubo c : cubos) {
			for (Grupo g : c.grupos()) {
				grupos.add(g.nome());
			}
		}
		for (String e : extras(t)) {
			if (t.bit(e) == 0) {
				p.add(t + ": o acessório " + e + " do modelo não está na ficha");
			}
		}
		if (!grupos.contains("carro")) {
			p.add(t + ": sem o grupo carro");
		}
		// a seção não tem as rodas dos carros (as do trem são acessórios): o grupo das rodas fica vazio
		for (Cubo c : cubos) {
			if (c.em("rodas") || c.em("aros")) {
				p.add(t + "/" + c.nome() + ": uma peça nas rodas dos carros");
				break;
			}
		}
		return p;
	}

	@Test
	void oAviaoOcupaOsBlocosDasCaixas() {
		// o equivalente do CarrosTest.oCarroOcupaOsBlocosDeleComACabineMaisAlta: parada, a seção tem o bloco do meio e as células
		// vão do fundo ao topo das caixas (a origem é o meio da seção, não o chão)
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			for (float rumo : new float[] {0, 90, 180, 270, 37}) {
				problemas.addAll(ocupa(new Carro(t, 100.5, 200.5, 70.25, rumo, 0, 0, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1),
						t.caixasDoAviao()));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: as caixas 2 blocos mais altas que as da ficha
		int[][] altas = TipoDeCarro.AVIAO_JM_TONEL_A.caixasDoAviao().clone();
		for (int i = 0; i < altas.length; i++) {
			altas[i] = altas[i].clone();
			altas[i][1] += 32;
			altas[i][4] += 32;
		}
		assertFalse(ocupa(new Carro(TipoDeCarro.AVIAO_JM_TONEL_A, 100.5, 200.5, 70.25, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1),
				altas).isEmpty(), "a prova das células");
	}

	/** As células do Carro parado vão do fundo ao topo das 'caixas' (as sem acessório), e a coluna do meio tem célula? */
	private static List<String> ocupa(Carro c, int[][] caixas) {
		List<String> p = new ArrayList<>();
		if (!Pegada.temMeio(c)) {
			p.add(c.tipo() + " " + c.rumo() + ": sem o bloco do meio");
		}
		double topo = -Double.MAX_VALUE;
		double fundo = Double.MAX_VALUE;
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			topo = Math.max(topo, cel.y() + cel.altura() / 8.0);
			fundo = Math.min(fundo, cel.y());
		}
		double alto = Double.NEGATIVE_INFINITY;
		double baixo = Double.POSITIVE_INFINITY;
		for (int[] k : caixas) {
			if (k.length < 7) {
				alto = Math.max(alto, k[4] / 16.0);
				baixo = Math.min(baixo, k[1] / 16.0);
			}
		}
		if (Math.abs(c.chao() + alto - topo) > 0.13) {
			p.add(c.tipo() + " " + c.rumo() + ": o topo das células " + topo + ", o das caixas " + (c.chao() + alto));
		}
		if (fundo > c.chao() + baixo + 0.5 || fundo < c.chao() + baixo - 0.5) {
			p.add(c.tipo() + " " + c.rumo() + ": o fundo das células " + fundo + ", o das caixas " + (c.chao() + baixo));
		}
		return p;
	}

	@Test
	void cadaSecaoCabeNosDezMetrosEOAlcanceFica11() throws IOException {
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance");
		for (TipoDeCarro t : avioes()) {
			List<double[]> pontos = new ArrayList<>();
			for (Cubo c : cubos(t)) {
				for (double[] p : c.cantos()) {
					pontos.add(new double[] {p[0] * t.escala, p[1] * t.escala, p[2] * t.escala});
				}
			}
			for (int[] k : t.caixasDoAviao()) {
				for (int i = 0; i < 8; i++) {
					pontos.add(new double[] {k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]});
				}
			}
			assertEquals(List.of(), foraDoRaio(t + "", pontos, t.raio));
			assertTrue(t.raio <= 160, t + ": o raio passa de 10 m (" + t.raio + ")");
		}
		// a prova: um canto a 1 px além do raio
		assertEquals(1, foraDoRaio("prova", List.of(new double[] {0, 104, 0}), 103).size());
	}

	private static List<String> foraDoRaio(String quem, List<double[]> pontos, int raio) {
		List<String> p = new ArrayList<>();
		for (double[] q : pontos) {
			double r = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2]);
			if (r > raio + 1e-6) {
				p.add(quem + ": o canto " + Arrays.toString(q) + " a " + r + " px");
				break;
			}
		}
		return p;
	}

	@Test
	void asCelulasFicamNoAlcanceETemOBlocoDoMeioEmTodaPose() throws IOException {
		// 24 rumos, a rolagem de 0, ±8, ±90 e 180, a inclinação de -10, 0 e 15, com todos os acessórios (o maior alcance)
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			int extras = 0;
			for (String e : extras(t)) {
				extras |= t.bit(e);
			}
			for (int r = 0; r < 24; r++) {
				for (float rol : new float[] {0, 8, -8, 90, -90, 180}) {
					for (float incl : new float[] {-10, 0, 15}) {
						Carro c = new Carro(t, 100.37, 200.81, 70.2, r * 15, incl, rol, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, extras, 0, 1);
						problemas.addAll(celulas(c, TipoDeCarro.ALCANCE));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: com o alcance de 3, a asa de fora passa dele
		Carro asa = new Carro(TipoDeCarro.AVIAO_JM_ASA_EXT, 100.37, 200.81, 70.2, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		assertFalse(celulas(asa, 3).isEmpty(), "a prova do alcance");
	}

	private static List<String> celulas(Carro c, int alcance) {
		List<String> p = new ArrayList<>();
		if (!Pegada.temMeio(c)) {
			p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": sem o bloco do meio");
		}
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (Math.abs(cel.x() - c.mestreX()) > alcance || Math.abs(cel.z() - c.mestreZ()) > alcance) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": a célula " + cel + " fora do alcance");
				break;
			}
		}
		return p;
	}

	// ============================================================================================ as juntas e o espelho

	@Test
	void asJuntasDaFuselagemSeEncontramNaContaDoJogo() throws IOException {
		// os cantos da casca (a 31 px ou mais do eixo) no plano da junta, das duas seções, na pose do avião (a inclinação de -4 e a
		// rolagem de 8, a de 180 e a torta): cada canto tem o par a menos de 0,01 px (o meio de cada seção no passo de 1/4096)
		List<String> problemas = new ArrayList<>();
		int juntas = 0;
		double pior = 0;
		for (int n : JM.comprimentos()) {
			for (long semente = 1; semente <= 4; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					for (int i = 0; i + 1 < a.partes().size(); i++) {
						Montagem.Parte pa = a.partes().get(i);
						Montagem.Parte pb = a.partes().get(i + 1);
						if (!pa.secao().papel().daFuselagem() || !pb.secao().papel().daFuselagem()) {
							continue;
						}
						problemas.addAll(junta(pa, a.secoes().get(i), pb, a.secoes().get(i + 1)));
						List<double[]> ca = pontaDaCasca(pa, a.secoes().get(i), true);
						List<double[]> cb = pontaDaCasca(pb, a.secoes().get(i + 1), false);
						pior = Math.max(pior, Math.max(pior(ca, cb), pior(cb, ca)));
						juntas++;
					}
				}
			}
		}
		// a medida do M4A2a (sai no relatório do teste)
		System.out.println(String.format(Locale.ROOT, "[juntas] %d juntas da fuselagem, o pior canto a %.5f px do par", juntas, pior));
		assertTrue(juntas >= 3 * 4 * 3 * 4, "as juntas conferidas: " + juntas);
		assertEquals(List.of(), problemas);
		// a prova: a seção de trás 0,05 px fora do lugar
		Aviao a = montar(2, 1, POSES[0]);
		Carro torta = a.secoes().get(2).comLugar(a.secoes().get(2).x() + 0.05 / 16, a.secoes().get(2).z(), a.secoes().get(2).chao());
		assertFalse(junta(a.partes().get(1), a.secoes().get(1), a.partes().get(2), torta).isEmpty(), "a prova da junta");
	}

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

	private static List<String> junta(Montagem.Parte pa, Carro a, Montagem.Parte pb, Carro b) throws IOException {
		List<String> p = new ArrayList<>();
		List<double[]> ca = pontaDaCasca(pa, a, true);
		List<double[]> cb = pontaDaCasca(pb, b, false);
		if (ca.size() < 60 || cb.size() < 60) {
			p.add(a.tipo() + " e " + b.tipo() + ": poucos cantos na junta (" + ca.size() + ", " + cb.size() + ")");
		}
		for (double pior : new double[] {pior(ca, cb), pior(cb, ca)}) {
			if (pior >= 0.01) {
				p.add(a.tipo() + (pa.virada() ? " (virado)" : "") + " e " + b.tipo() + (pb.virada() ? " (virado)" : "") + ": um canto sem o par a "
						+ String.format(Locale.ROOT, "%.4f", pior) + " px");
			}
		}
		return p;
	}

	/** A maior distância de um canto de 'a' ao canto mais perto de 'b'. */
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
	void oEspelhoDaAsaBateEElaEncostaNoTonelDaAsa() {
		// a asa direita é a esquerda girada 180 - diedro: a planta dela é a da esquerda espelhada (a menos de 0,01 px); a ponta da
		// asa de dentro é a raiz da de fora; a raiz da asa de dentro fica dentro da casca do tonel da asa (sem fresta)
		List<String> problemas = new ArrayList<>();
		Montagem.Pose pose = new Montagem.Pose(0, 0, 0, 180, 0, 0);
		for (int n : JM.comprimentos()) {
			Aviao a = montar(n, 7, pose);
			Map<String, Carro> pecas = new HashMap<>();
			for (int i = 0; i < a.partes().size(); i++) {
				FamiliaDeAviao.Secao s = a.partes().get(i).secao();
				if (s.papel().espelhada()) {
					pecas.put(s.papel() + (s.lado() < 0 ? "e" : "d"), a.secoes().get(i));
				}
			}
			for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_ASA_INT, TipoDeCarro.AVIAO_JM_ASA_EXT}) {
				Papel papel = papel(t);
				problemas.addAll(espelho(pecas.get(papel + "e"), pecas.get(papel + "d"), JM.planta(t)));
			}
			double[][] pi = JM.planta(TipoDeCarro.AVIAO_JM_ASA_INT);
			double[][] pe = JM.planta(TipoDeCarro.AVIAO_JM_ASA_EXT);
			for (String lado : new String[] {"e", "d"}) {
				Carro ci = pecas.get(Papel.ASA_INT + lado);
				Carro ce = pecas.get(Papel.ASA_EXT + lado);
				// a ponta da asa de dentro (os pontos 1 e 2: o bordo de ataque e o de fuga) é a raiz da de fora (0 e 3)
				if (dist(planta(ci, pi[1]), planta(ce, pe[0])) * 16 >= 0.01 || dist(planta(ci, pi[2]), planta(ce, pe[3])) * 16 >= 0.01) {
					problemas.add(n + " tonéis, lado " + lado + ": a ponta da asa de dentro longe da raiz da de fora");
				}
				// a raiz da asa de dentro (0 e 3) dentro da casca
				for (int k : new int[] {0, 3}) {
					double[] r = planta(ci, pi[k]);
					double dy = r[1] * 16 - EIXO;
					double meia = Math.sqrt(CASCA * CASCA - dy * dy);
					if (Math.abs(r[0] * 16) >= meia) {
						problemas.add(n + " tonéis, lado " + lado + ": a raiz da asa fora da casca (" + r[0] * 16 + " px, a casca em " + meia + ")");
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a asa direita com a rolagem 0,1 grau a mais
		Aviao a = montar(2, 7, pose);
		Carro esq = null;
		Carro dir = null;
		for (int i = 0; i < a.partes().size(); i++) {
			FamiliaDeAviao.Secao s = a.partes().get(i).secao();
			if (s.papel() == Papel.ASA_EXT) {
				if (s.lado() < 0) {
					esq = a.secoes().get(i);
				} else {
					dir = a.secoes().get(i).comAngulos(a.secoes().get(i).inclinacao(), a.secoes().get(i).rolagem() + 0.1F);
				}
			}
		}
		assertFalse(espelho(esq, dir, JM.planta(TipoDeCarro.AVIAO_JM_ASA_EXT)).isEmpty(), "a prova do espelho");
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
			double[] espelhado = {-e[0], e[1], e[2]};
			if (dist(espelhado, d) * 16 >= 0.01) {
				p.add(esq.tipo() + ": o ponto " + Arrays.toString(q) + " da planta a " + dist(espelhado, d) * 16 + " px do espelho");
			}
		}
		return p;
	}

	// ============================================================================================ faces e caixas das vizinhas

	/** Uma face pintada no mundo (px): os 4 cantos, a normal, o lado de fora e o quanto vai em cada eixo. */
	private record Face(String dono, double[][] cantos, double[] normal, double d, double[] min, double[] max) {
	}

	private static List<Face> facesPintadas(Carro c, int extras) throws IOException {
		List<Face> f = new ArrayList<>();
		for (Cubo cubo : cubos(c.tipo())) {
			boolean acessorio = cubo.extra() != null;
			if (cubo.forma() > 0 || cubo.em("vidro_trincado") || cubo.emPrefixo("perto_") || acessorio && !ligado(c.tipo(), cubo, extras)) {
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
					double[] m = noMundo(c, q[i]);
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
				if (t < 1e-9) {
					continue;
				}
				// a face recuada 0,01 px de cada lado: duas faces que só se encostam na junta (com a sobra do passo de 1/4096 bloco,
				// 0,004 px) não brigam; a briga de verdade tem largura
				double lu = Math.sqrt(dot(u, u));
				double lv = Math.sqrt(dot(v, v));
				if (lu < 0.03 || lv < 0.03) {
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

	/** As faces pintadas de 'a' e de 'b' que dividem o mesmo plano (a menos de 0,01 px) com área em comum (o z-fighting). */
	private static List<String> brigas(List<Face> a, List<Face> b) {
		// a grade de 8 px pelo meio de cada face de 'b'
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
		int x0 = (int) Math.floor(min[0] / 8);
		int x1 = (int) Math.floor(max[0] / 8);
		int z0 = (int) Math.floor(min[2] / 8);
		int z1 = (int) Math.floor(max[2] / 8);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				k.add(((long) x << 32) ^ (z & 0xFFFFFFFFL));
			}
		}
		return k;
	}

	/** A área em comum das duas faces (no plano da primeira): o recorte de um quadrilátero convexo pelo outro. */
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

	/** As seções vizinhas (as caixas dos cantos das faces se tocam). */
	private static boolean vizinhas(List<Face> a, List<Face> b) {
		double[] amin = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] amax = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		double[] bmin = amin.clone();
		double[] bmax = amax.clone();
		for (Face f : a) {
			for (int i = 0; i < 3; i++) {
				amin[i] = Math.min(amin[i], f.min()[i]);
				amax[i] = Math.max(amax[i], f.max()[i]);
			}
		}
		for (Face f : b) {
			for (int i = 0; i < 3; i++) {
				bmin[i] = Math.min(bmin[i], f.min()[i]);
				bmax[i] = Math.max(bmax[i], f.max()[i]);
			}
		}
		for (int i = 0; i < 3; i++) {
			if (amin[i] > bmax[i] + 0.05 || bmin[i] > amax[i] + 0.05) {
				return false;
			}
		}
		return true;
	}

	@Test
	void nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano() throws IOException {
		// duas faces pintadas de seções diferentes, uma por cima da outra, brigam na profundidade do jogo (o TrensTest confere dentro
		// de cada modelo; aqui, entre as seções do avião montado, com os acessórios que a montagem liga)
		List<String> problemas = new ArrayList<>();
		int pares = 0;
		for (int n : JM.comprimentos()) {
			Aviao a = montar(n, 3, POSES[0]);
			List<List<Face>> faces = new ArrayList<>();
			for (int i = 0; i < a.secoes().size(); i++) {
				faces.add(facesPintadas(a.secoes().get(i), a.secoes().get(i).extras()));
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
		assertTrue(pares >= 3 * 10, "os pares de vizinhas: " + pares);
		assertEquals(List.of(), problemas);
		// a prova: uma seção contra ela mesma
		Aviao a = montar(1, 3, POSES[0]);
		List<Face> tonel = facesPintadas(a.secoes().get(1), a.secoes().get(1).extras());
		assertFalse(brigas(tonel, tonel.subList(0, 40)).isEmpty(), "a prova das faces");
	}

	@Test
	void asCaixasDeSecoesVizinhasNaoSeCruzam() {
		// as caixas da colisão (com os acessórios da montagem) de duas seções não entram uma na outra (encostar pode): a célula
		// disputada fica só na junta, e o dono dela é um (a crítica, 4)
		List<String> problemas = new ArrayList<>();
		for (int n : JM.comprimentos()) {
			for (Montagem.Pose pose : POSES) {
				Aviao a = montar(n, 5, pose);
				for (int i = 0; i < a.secoes().size(); i++) {
					for (int j = i + 1; j < a.secoes().size(); j++) {
						for (Caixa3 x : caixas(a.secoes().get(i))) {
							for (Caixa3 y : caixas(a.secoes().get(j))) {
								if (cruzam(x, y, 0.02 / 16)) {
									problemas.add(n + " tonéis: " + x.dono() + " e " + y.dono());
								}
							}
						}
					}
				}
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: duas caixas que se cruzam e duas que só se tocam
		double[][] eixos = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		assertTrue(cruzam(new Caixa3("a", new double[] {0, 0, 0}, eixos, new double[] {1, 1, 1}),
				new Caixa3("b", new double[] {1.5, 0.5, 0}, eixos, new double[] {1, 1, 1}), 0.001), "a prova das caixas");
		assertFalse(cruzam(new Caixa3("a", new double[] {0, 0, 0}, eixos, new double[] {1, 1, 1}),
				new Caixa3("b", new double[] {2, 0.5, 0}, eixos, new double[] {1, 1, 1}), 0.001), "as caixas que só se tocam");
	}

	@Test
	void aSecaoDeAviaoNaoAssenta() {
		// a pose da seção é rígida, em volta do meio dela: o aplicar não move (o assento é dos veículos de rodas)
		for (TipoDeCarro t : avioes()) {
			for (float rol : new float[] {0, 30, 90, 175, -120}) {
				assertEquals(List.of(), movidas(t, rol), t + " " + rol);
			}
		}
		// a prova: o carro deitado assenta
		assertFalse(movidas(TipoDeCarro.SEDA, 90).isEmpty(), "a prova do assento");
	}

	private static List<String> movidas(TipoDeCarro t, float rol) {
		List<String> p = new ArrayList<>();
		Postura.aplicar(t, 37, 4, rol, 0, 0, 0, new Postura.Destino() {
			@Override
			public void mover(double x, double y, double z) {
				if (Math.abs(x) + Math.abs(y) + Math.abs(z) > 1e-12) {
					p.add(t + ": moveu " + x + ", " + y + ", " + z);
				}
			}

			@Override
			public void girarX(double graus) {
			}

			@Override
			public void girarY(double graus) {
			}

			@Override
			public void girarZ(double graus) {
			}
		});
		return p;
	}

	// ============================================================================================ o mapa das faces (o Cube do jogo)

	/**
	 * O plano de cada polígono do Cube do jogo no modelo (net.minecraft.client.model.geom.ModelPart.Cube, 1.20.1; python
	 * lab/fonte_mc.py ModelPart): {o eixo, 0 o menor ou 1 o maior}. O DOWN tem os vértices em minY (vertex, 2, 5 e 6), o UP em maxY,
	 * o WEST em minX, o EAST em maxX, o NORTH em minZ, o SOUTH em maxZ.
	 */
	private static int[] planoDoJogo(Direction d) {
		return switch (d) {
			case DOWN -> new int[] {1, 0};
			case UP -> new int[] {1, 1};
			case WEST -> new int[] {0, 0};
			case EAST -> new int[] {0, 1};
			case NORTH -> new int[] {2, 0};
			case SOUTH -> new int[] {2, 1};
		};
	}

	/**
	 * A região da textura do polígono 'd' do Cube (o mesmo arquivo: i e j o texOffs, o uv_offset; k, l e m a largura, a altura e o
	 * fundo do cubo): {du, dv, largura, altura} a partir do uv_offset.
	 */
	private static double[] regiaoDoJogo(Direction d, double k, double l, double m) {
		return switch (d) {
			// (i + m, j) a (i + m + k, j + m)
			case DOWN -> new double[] {m, 0, k, m};
			// (i + m + k, j) a (i + m + 2k, j + m)
			case UP -> new double[] {m + k, 0, k, m};
			// (i, j + m) a (i + m, j + m + l)
			case WEST -> new double[] {0, m, m, l};
			// (i + m, j + m) a (i + m + k, j + m + l)
			case NORTH -> new double[] {m, m, k, l};
			// (i + m + k, j + m) a (i + 2m + k, j + m + l)
			case EAST -> new double[] {m + k, m, m, l};
			// (i + 2m + k, j + m) a (i + 2m + 2k, j + m + l)
			case SOUTH -> new double[] {2 * m + k, m, k, l};
		};
	}

	@Test
	void oMapaDasFacesEODoCubeDoJogo() throws IOException {
		// o gerador escreve as faces no espaço dele; o modelo do jogo tem o X e o Y trocados de sinal (ModeloDoCarro): a face "east"
		// (o +x do gerador) fica no menor x do modelo, o polígono WEST do Cube; a "up", no menor y, o DOWN. O FacesDoModelo diz isso, e
		// a região da textura de cada face pintada do .bbmodel é a que o Cube lê do uv_offset para aquele polígono
		Map<String, int[]> doGerador = Map.of("east", new int[] {0, 1}, "west", new int[] {0, 0}, "up", new int[] {1, 1}, "down", new int[] {1, 0},
				"north", new int[] {2, 0}, "south", new int[] {2, 1});
		for (Map.Entry<String, int[]> e : doGerador.entrySet()) {
			int[] g = e.getValue();
			// o X e o Y trocam de sinal: o maior vira o menor; o Z fica
			int[] noModelo = {g[0], g[0] == 2 ? g[1] : 1 - g[1]};
			assertTrue(Arrays.equals(noModelo, planoDoJogo(FacesDoModelo.direcao(e.getKey()))), e.getKey() + ": o polígono do Cube");
		}
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(regioes(t, FacesDoModelo::direcao));
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(10, problemas.size())));
		// a prova: o mapa sem trocar o X (a east no EAST)
		assertFalse(regioes(TipoDeCarro.AVIAO_JM_TONEL_A, n -> n.equals("east") ? Direction.EAST : n.equals("west") ? Direction.WEST
				: FacesDoModelo.direcao(n)).isEmpty(), "a prova do mapa");
	}

	private static List<String> regioes(TipoDeCarro t, java.util.function.Function<String, Direction> mapa) throws IOException {
		List<String> p = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			double w = Math.abs(c.ate()[0] - c.de()[0]);
			double h = Math.abs(c.ate()[1] - c.de()[1]);
			double d = Math.abs(c.ate()[2] - c.de()[2]);
			for (String nome : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (c.nula(nome)) {
					continue;
				}
				JsonArray uv = c.faces().getAsJsonObject(nome).getAsJsonArray("uv");
				double u0 = Math.min(uv.get(0).getAsDouble(), uv.get(2).getAsDouble()) - c.uv()[0];
				double v0 = Math.min(uv.get(1).getAsDouble(), uv.get(3).getAsDouble()) - c.uv()[1];
				double lu = Math.abs(uv.get(2).getAsDouble() - uv.get(0).getAsDouble());
				double lv = Math.abs(uv.get(3).getAsDouble() - uv.get(1).getAsDouble());
				double[] r = regiaoDoJogo(mapa.apply(nome), w, h, d);
				if (Math.abs(u0 - r[0]) > 1e-3 || Math.abs(v0 - r[1]) > 1e-3 || Math.abs(lu - r[2]) > 1e-3 || Math.abs(lv - r[3]) > 1e-3) {
					p.add(t + "/" + c.nome() + "/" + nome + ": a região " + u0 + "," + v0 + " " + lu + "x" + lv + " e a do jogo " + Arrays.toString(r));
				}
			}
		}
		return p;
	}

	// ============================================================================================ a escada na porta

	@Test
	void aEscadaDoPatioAlcancaAPortaDoJatoMedio() {
		for (int n : JM.comprimentos()) {
			assertEquals(List.of(), porta(JM.porta(n)), n + " tonéis");
		}
		// a prova: a soleira a 7 m passa da lança do lugar
		assertFalse(porta(new double[] {-30.5, 7 * 16, -158}).isEmpty(), "a prova da porta");
	}

	private static List<String> porta(double[] porta) {
		List<String> p = new ArrayList<>();
		double soleira = porta[1] / 16;
		double lanca = NoAeroporto.lancaPara(soleira);
		if (Math.abs(NoAeroporto.alturaDaPlataforma(lanca) - soleira) > 1e-9) {
			p.add("a plataforma não chega na soleira " + soleira);
		}
		if (lanca < 0 || lanca > NoAeroporto.LANCA_DO_LUGAR) {
			p.add("a lança " + lanca + " fora de 0 a " + NoAeroporto.LANCA_DO_LUGAR);
		}
		if (Math.abs(soleira - NoAeroporto.ALTURA_DA_PLATAFORMA) > 1e-9) {
			p.add("a soleira " + soleira + " não é a do pátio (" + NoAeroporto.ALTURA_DA_PLATAFORMA + ")");
		}
		if (porta[0] >= 0 || Math.abs(porta[0]) / 16 > NoAeroporto.MEIA_FUSELAGEM) {
			p.add("a porta 1E fora do lado esquerdo do casco: " + porta[0]);
		}
		return p;
	}

	// ============================================================================================ as formas e o vidro (a crítica, 1)

	/** A tabela FORMAS_AVIAO do lab/amassados.py: o papel, e os nomes das formas de cada zona. */
	private static Map<String, String[][]> formasDoPython() throws IOException {
		String s = Files.readString(AMASSADOS_PY, StandardCharsets.UTF_8).replace("\r\n", "\n");
		int ini = s.indexOf("FORMAS_AVIAO = {");
		int fim = s.indexOf("\n}\n", ini);
		String bloco = s.substring(ini, fim);
		Map<String, String[][]> t = new TreeMap<>();
		Matcher papel = Pattern.compile("\"(\\w+)\": \\{(.*?)\\}", Pattern.DOTALL).matcher(bloco);
		while (papel.find()) {
			String[][] zonas = new String[5][];
			Matcher zona = Pattern.compile("\"(frente|traseira|teto|lado_e|lado_d)\": \\(([^)]*)\\)").matcher(papel.group(2));
			while (zona.find()) {
				List<String> nomes = new ArrayList<>();
				Matcher nome = Pattern.compile("\"(\\w+)\"").matcher(zona.group(2));
				while (nome.find()) {
					nomes.add(nome.group(1));
				}
				zonas[Amassado.Zona.valueOf(zona.group(1).toUpperCase(Locale.ROOT)).ordinal()] = nomes.toArray(new String[0]);
			}
			t.put(papel.group(1), zonas);
		}
		return t;
	}

	private static List<String> compararFormas(Map<String, String[][]> py) {
		List<String> p = new ArrayList<>();
		if (!py.keySet().equals(new HashSet<>(AmassadoDoAviao.chaves()))) {
			p.add("os papéis: " + py.keySet() + " e " + AmassadoDoAviao.chaves());
		}
		for (String chave : AmassadoDoAviao.chaves()) {
			for (Amassado.Zona z : Amassado.Zona.values()) {
				String[] java = AmassadoDoAviao.nomes(chave, z);
				String[] python = py.containsKey(chave) ? py.get(chave)[z.ordinal()] : null;
				if (!Arrays.equals(java, python)) {
					p.add(chave + " " + z + ": " + Arrays.toString(java) + " e " + Arrays.toString(python));
				}
			}
		}
		return p;
	}

	@Test
	void asFormasDoAviaoBatemComOModeloEComOPython() throws IOException {
		// a tabela dos nomes mora em dois lugares (o AmassadoDoAviao e o FORMAS_AVIAO): iguais; cada tipo tem, em cada zona, as formas
		// do papel dele, e o modelo tem o grupo de cada uma (o marcador garante o da forma que tira tudo)
		Map<String, String[][]> py = formasDoPython();
		assertEquals(List.of(), compararFormas(py));
		for (TipoDeCarro t : avioes()) {
			String chave = AmassadoDoAviao.chave(papel(t));
			Set<String> grupos = new HashSet<>();
			for (Cubo c : cubos(t)) {
				for (Grupo g : c.grupos()) {
					grupos.add(g.nome());
				}
			}
			for (Amassado.Zona z : Amassado.Zona.values()) {
				int quantas = AmassadoDoAviao.nomes(chave, z).length;
				for (int f = 1; f < 8; f++) {
					String sufixo = "__" + z.nome() + "_" + f;
					boolean noModelo = grupos.stream().anyMatch(g -> g.endsWith(sufixo));
					assertEquals(f < quantas, t.temForma(z, f), t + ": a ficha e a forma " + sufixo);
					assertEquals(f < quantas, noModelo, t + ": o modelo e a forma " + sufixo);
				}
			}
		}
		// as formas da destruição: a ruptura nas pontas da fuselagem, a do flap avesso no lado direito
		assertEquals(AmassadoDoAviao.RUPTURA, AmassadoDoAviao.indice(Papel.TONEL, Amassado.Zona.FRENTE, "ruptura"));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO_AVESSO, AmassadoDoAviao.flapPendurado(1));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO, AmassadoDoAviao.flapPendurado(-1));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO_AVESSO, AmassadoDoAviao.indice(Papel.ASA_EXT, Amassado.Zona.TRASEIRA, "flap_pendurado_avesso"));
		// a prova: o Python sem uma forma
		Map<String, String[][]> torta = new TreeMap<>(py);
		String[][] f = torta.get("motor").clone();
		f[0] = new String[] {"normal"};
		torta.put("motor", f);
		assertFalse(compararFormas(torta).isEmpty(), "a prova das formas");
	}

	@Test
	void oVidroDoAviaoFicaNosGruposEOsDetalhesNumPngSo() throws IOException {
		// o equivalente do TrensTest.oQueNaoTemVidroTemUmDetalheSo: a seção de avião tem um PNG de detalhes só (o vidro trincado é
		// pintado no mesmo PNG, num grupo à parte); o vidro inteiro e o trincado têm as mesmas peças
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(vidros(t, cubos(t), nome -> Files.exists(TEXTURAS.resolve(nome))));
		}
		assertEquals(List.of(), problemas);
		int vidros = 0;
		for (Cubo c : cubos(TipoDeCarro.AVIAO_JM_NARIZ)) {
			vidros += c.em("vidro_inteiro") ? 1 : 0;
		}
		assertTrue(vidros > 6, "o nariz tem os vidros da cabine e as janelas");
		// a prova: um vidro inteiro sem o par trincado, e o PNG do trincado à parte
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_TONEL_A;
		List<Cubo> comUmAMais = new ArrayList<>(cubos(t));
		Cubo um = comUmAMais.get(0);
		comUmAMais.add(new Cubo("vidro_prova", List.of(new Grupo("carro", new float[3], null), new Grupo("vidro_inteiro", new float[3], null)), um.de(),
				um.ate(), null, new float[3], um.faces(), um.uv()));
		assertFalse(vidros(t, comUmAMais, nome -> Files.exists(TEXTURAS.resolve(nome))).isEmpty(), "a prova do vidro");
		assertFalse(vidros(t, cubos(t), nome -> true).isEmpty(), "a prova do PNG do trincado");
	}

	/** O vidro nos grupos (as mesmas peças no inteiro e no trincado) e um PNG de detalhes só ('existe': o PNG pelo nome). */
	private static List<String> vidros(TipoDeCarro t, List<Cubo> cubos, java.util.function.Predicate<String> existe) {
		List<String> p = new ArrayList<>();
		if (!existe.test(t.nome() + "_detalhes_inteiro.png")) {
			p.add(t + ": sem os detalhes");
		}
		for (String outro : new String[] {"_detalhes_trincado.png", "_detalhes_sem.png"}) {
			if (existe.test(t.nome() + outro)) {
				p.add(t + ": o " + outro + " à parte");
			}
		}
		int inteiro = 0;
		int trincado = 0;
		for (Cubo c : cubos) {
			inteiro += c.em("vidro_inteiro") ? 1 : 0;
			trincado += c.em("vidro_trincado") ? 1 : 0;
		}
		if (inteiro != trincado) {
			p.add(t + ": " + inteiro + " vidros inteiros e " + trincado + " trincados");
		}
		return p;
	}

	// ============================================================================================ o dono de cada célula (a crítica, 4)

	/** O Carro que o jogo refaz da ficha do bloco (CarroBlockEntity: o meio relativo ao bloco, em float). */
	private static Carro doBloco(Carro c, int mx, int my, int mz) {
		float dx = (float) (c.x() - mx);
		float dy = (float) (c.chao() - my);
		float dz = (float) (c.z() - mz);
		return new Carro(c.tipo(), mx + dx, mz + dz, my + dy, c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), c.cor(), c.cor2(), c.ferrugem(),
				c.vidro(), c.rodas(), c.portaAberta(), c.portaFaltando(), c.amassado(), c.extras(), 0, 0);
	}

	/** A dona da célula pela regra do jogo (ParteDoCarro: entre as que têm a célula, Montagem.ganha), ou -1. */
	private static int dona(List<Carro> secoes, int[] ordens, List<Set<Long>> todas, long k, int x, int z) {
		int melhor = -1;
		int raiosMelhor = -1;
		for (int i = 0; i < secoes.size(); i++) {
			if (!todas.get(i).contains(k)) {
				continue;
			}
			int r = Pegada.raios(secoes.get(i), x, z);
			if (melhor < 0 || Montagem.ganha(r, ordens[i], raiosMelhor, ordens[melhor])) {
				melhor = i;
				raiosMelhor = r;
			}
		}
		return melhor;
	}

	private static List<Set<Long>> todasAsCelulas(List<Carro> secoes) {
		List<Set<Long>> t = new ArrayList<>();
		for (Carro c : secoes) {
			Set<Long> s = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				s.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
			}
			t.add(s);
		}
		return t;
	}

	/**
	 * Quebrar cada célula do avião (a regra do jogo): a seção dona sai, e só as células dela. 'comDono': o desmontar respeita o dono
	 * (o de agora); sem ele, tira todas as células da seção (o de antes do M4A2a).
	 */
	private static List<String> quebrar(List<Carro> secoes, int[] ordens, List<Set<Long>> donos, boolean comDono) {
		List<String> p = new ArrayList<>();
		List<Set<Long>> todas = todasAsCelulas(secoes);
		// a dona de cada célula pela regra do jogo (o acharMestre), uma vez
		Map<Long, Integer> dona = new HashMap<>();
		for (int i = 0; i < secoes.size(); i++) {
			for (long k : todas.get(i)) {
				if (!dona.containsKey(k)) {
					dona.put(k, dona(secoes, ordens, todas, k, net.minecraft.core.BlockPos.getX(k), net.minecraft.core.BlockPos.getZ(k)));
				}
			}
		}
		// quebrar qualquer célula de uma seção acha a seção (a dona) e tira o que o desmontar tira
		for (int quem : new java.util.TreeSet<>(dona.values())) {
			Set<Long> sai = new HashSet<>();
			for (long q : todas.get(quem)) {
				if (!comDono || dona.get(q) == quem) {
					sai.add(q);
				}
			}
			int afetadas = 0;
			for (int j = 0; j < secoes.size(); j++) {
				Set<Long> dela = new HashSet<>(donos.get(j));
				dela.retainAll(sai);
				afetadas += dela.isEmpty() ? 0 : 1;
			}
			if (afetadas != 1 || comDono && !sai.equals(donos.get(quem))) {
				p.add(secoes.get(quem).tipo() + ": quebrar uma célula dela mexe em " + afetadas + " seções");
			}
		}
		return p;
	}

	@Test
	void cadaCelulaDoAviaoTemUmDonoSoEQuebrarUmaTiraUmaSecaoSo() {
		List<String> problemas = new ArrayList<>();
		int celulas = 0;
		for (int n : JM.comprimentos()) {
			for (long semente = 1; semente <= 2; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					int[] ordens = a.ordens();
					List<Set<Long>> donos = Montagem.donos(a.secoes(), ordens);
					List<Set<Long>> todas = todasAsCelulas(a.secoes());
					Set<Long> uniao = new HashSet<>();
					Set<Long> deDono = new HashSet<>();
					for (int i = 0; i < donos.size(); i++) {
						uniao.addAll(todas.get(i));
						for (long k : donos.get(i)) {
							if (!deDono.add(k)) {
								problemas.add(n + " tonéis: a célula " + k + " em duas seções");
							}
						}
					}
					celulas += deDono.size();
					int disputadas = 0;
					Set<Long> vistas = new HashSet<>();
					for (Set<Long> t : todas) {
						for (long k : t) {
							disputadas += vistas.add(k) ? 0 : 1;
						}
					}
					if (semente == 1 && pose == POSES[1]) {
						// a medida do M4A2a (sai no relatório do teste)
						System.out.println(String.format(Locale.ROOT, "[donos] %d tonéis: %d células, %d disputadas por duas seções (cada uma com um dono)", n,
								deDono.size(), disputadas));
					}
					if (!uniao.equals(deDono)) {
						problemas.add(n + " tonéis: célula sem dono");
					}
					// o jogo refaz cada seção da ficha do bloco do meio (o meio em float, relativo ao bloco): o mesmo Carro
					List<Carro> refeitas = new ArrayList<>();
					for (int i = 0; i < a.secoes().size(); i++) {
						Carro c = a.secoes().get(i);
						int my = Integer.MAX_VALUE;
						for (long k : donos.get(i)) {
							if (net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ()) {
								my = Math.min(my, net.minecraft.core.BlockPos.getY(k));
							}
						}
						if (my == Integer.MAX_VALUE) {
							problemas.add(c.tipo() + ": sem o bloco do meio");
							continue;
						}
						Carro r = doBloco(c, c.mestreX(), my, c.mestreZ());
						if (r.x() != c.x() || r.z() != c.z() || r.chao() != c.chao()) {
							problemas.add(c.tipo() + ": a ficha do bloco muda o meio");
						}
						refeitas.add(r);
					}
					if (refeitas.size() == a.secoes().size()) {
						problemas.addAll(quebrar(refeitas, ordens, donos, true));
					}
				}
			}
		}
		assertTrue(celulas > 3000, "as células conferidas: " + celulas);
		assertEquals(List.of(), problemas);
		// a prova: sem o dono (o desmontar de antes), quebrar a célula da junta tira um pedaço da vizinha
		Aviao a = montar(2, 1, POSES[1]);
		List<Set<Long>> donos = Montagem.donos(a.secoes(), a.ordens());
		assertFalse(quebrar(a.secoes(), a.ordens(), donos, false).isEmpty(), "a prova do dono");
	}

	/** As chaves das células que o desmontar tira (Montagem.queSaem). */
	private static Set<Long> chavesQueSaem(List<int[]> saem) {
		Set<Long> s = new HashSet<>();
		for (int[] c : saem) {
			s.add(Montagem.chave(c[0], c[1], c[2]));
		}
		return s;
	}

	/** O desmontar de antes da revisão do M4A2a (a Pegada inteira de cada vizinha para cada célula): só para a medida. */
	private static Set<Long> queSaemDeAntes(Carro c, int ordem, List<Carro> vizinhas, int[] ordens) {
		Set<Long> s = new HashSet<>();
		for (int[] cel : Pegada.celulasComRaios(c)) {
			boolean deOutra = false;
			for (int j = 0; j < vizinhas.size() && !deOutra; j++) {
				Carro o = vizinhas.get(j);
				boolean ocupa = false;
				for (Pegada.Celula k : Pegada.celulas(o)) {
					ocupa |= k.x() == cel[0] && k.y() == cel[1] && k.z() == cel[2];
				}
				deOutra = ocupa && Montagem.ganha(Pegada.raios(o, cel[0], cel[2]), ordens[j], cel[4], ordem);
			}
			if (!deOutra) {
				s.add(Montagem.chave(cel[0], cel[1], cel[2]));
			}
		}
		return s;
	}

	@Test
	void oDesmontarDeUmaSecaoTiraSoAsDelaEERapido() {
		// a revisão do M4A2a: o desmontar (ParteDoCarro) refazia a Pegada de cada vizinha para cada célula (46 a 143 ms por seção,
		// na linha do servidor). A Montagem.queSaem conta cada vizinha uma vez: tira exatamente as células da seção (as do dono, a
		// mesma regra do Montagem.donos), em menos de 5 ms por seção do avião médio, com as 13 vizinhas
		List<String> problemas = new ArrayList<>();
		double pior = 0;
		double piorMinimo = 0;
		String quem = "";
		for (int n : JM.comprimentos()) {
			Aviao a = montar(n, 3, POSES[0]);
			int[] ordens = a.ordens();
			List<Set<Long>> donos = Montagem.donos(a.secoes(), ordens);
			// cada seção 7 vezes: a primeira confere e aquece; a medida é a mediana das outras 6 (o relatório e o teto)
			double[][] tempos = new double[a.secoes().size()][6];
			for (int volta = 0; volta < 7; volta++) {
				for (int i = 0; i < a.secoes().size(); i++) {
					List<Carro> vizinhas = new ArrayList<>(a.secoes());
					vizinhas.remove(i);
					int[] ov = new int[vizinhas.size()];
					for (int j = 0, k = 0; j < ordens.length; j++) {
						if (j != i) {
							ov[k++] = ordens[j];
						}
					}
					long t0 = System.nanoTime();
					Set<Long> saem = chavesQueSaem(Montagem.queSaem(a.secoes().get(i), ordens[i], vizinhas, ov));
					double ms = (System.nanoTime() - t0) / 1e6;
					if (volta == 0 && !saem.equals(donos.get(i))) {
						problemas.add(n + " tonéis, " + a.secoes().get(i).tipo() + ": o desmontar tira outras células que as dela");
					}
					if (volta > 0) {
						tempos[i][volta - 1] = ms;
					}
				}
			}
			for (int i = 0; i < tempos.length; i++) {
				Arrays.sort(tempos[i]);
				double mediana = (tempos[i][2] + tempos[i][3]) / 2;
				if (mediana > pior) {
					pior = mediana;
					quem = n + " tonéis, " + a.secoes().get(i).tipo();
				}
				piorMinimo = Math.max(piorMinimo, tempos[i][0]);
			}
		}
		// a medida de antes (só o médio, uma vez por seção: o relatório do teste)
		Aviao m = montar(2, 3, POSES[0]);
		double antes = 0;
		for (int i = 0; i < m.secoes().size(); i++) {
			List<Carro> vizinhas = new ArrayList<>(m.secoes());
			vizinhas.remove(i);
			int[] ov = new int[vizinhas.size()];
			for (int j = 0, k = 0; j < m.ordens().length; j++) {
				if (j != i) {
					ov[k++] = m.ordens()[j];
				}
			}
			long t0 = System.nanoTime();
			Set<Long> velho = queSaemDeAntes(m.secoes().get(i), m.ordens()[i], vizinhas, ov);
			antes = Math.max(antes, (System.nanoTime() - t0) / 1e6);
			assertEquals(velho, chavesQueSaem(Montagem.queSaem(m.secoes().get(i), m.ordens()[i], vizinhas, ov)), "o de antes e o de agora tiram o mesmo");
		}
		System.out.println(String.format(Locale.ROOT, "[desmontar] a pior mediana por seção: %.2f ms (%s), o pior mínimo %.2f ms; o de antes, no médio:"
				+ " %.1f ms", pior, quem, piorMinimo, antes));
		assertEquals(List.of(), problemas);
		// o tempo: a conta (o mínimo de 6 vezes: a medida da conta, sem a espera do processo, que no build divide a máquina com os
		// testes dos outros mods) abaixo de 5 ms, e a mediana 20 vezes abaixo da de antes, medida aqui mesmo
		assertTrue(piorMinimo < 5, "o desmontar de uma seção: " + piorMinimo + " ms (o mínimo)");
		assertTrue(pior < antes / 20, "o desmontar de uma seção: " + pior + " ms (" + quem + "), o de antes " + antes + " ms");
		// a prova: sem as vizinhas, a seção tira também as células da junta que são da vizinha
		Aviao a = montar(2, 3, POSES[0]);
		List<Set<Long>> donos = Montagem.donos(a.secoes(), a.ordens());
		boolean algumaDiferente = false;
		for (int i = 0; i < a.secoes().size(); i++) {
			algumaDiferente |= !chavesQueSaem(Montagem.queSaem(a.secoes().get(i), a.ordens()[i], List.of(), new int[0])).equals(donos.get(i));
		}
		assertTrue(algumaDiferente, "a prova do desmontar");
	}

	// ============================================================================================ a espessura e a asa (a crítica, 5)

	@Test
	void asCaixasTemAEspessuraMinimaEADebaixoDaAsaTemCelula() {
		// a caixa mais fina (0,55 m, 9 px) sempre dá uma célula na coluna (a regra das células: do meio bloco de baixo ao topo)
		List<String> finas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			finas.addAll(finas(t + "", t.caixasDoAviao()));
		}
		assertEquals(List.of(), finas);
		assertFalse(finas("prova", new int[][] {{0, 0, 0, 8, 20, 20}}).isEmpty(), "a prova da espessura");
		// toda coluna debaixo da planta da asa (o quadrado inteiro dentro dela) tem célula de alguma seção
		List<String> problemas = new ArrayList<>();
		for (int n : JM.comprimentos()) {
			for (Montagem.Pose pose : new Montagem.Pose[] {new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), new Montagem.Pose(10.3, 64, -7.7, 180, 0, 0)}) {
				Aviao a = montar(n, 11, pose);
				Set<Long> colunas = new HashSet<>();
				for (Carro c : a.secoes()) {
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						colunas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
					}
				}
				for (int i = 0; i < a.partes().size(); i++) {
					TipoDeCarro t = a.partes().get(i).tipo();
					if (JM.planta(t) != null) {
						problemas.addAll(debaixoDaAsa(a.secoes().get(i), JM.planta(t), colunas));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as células, a coluna falta
		Aviao a = montar(1, 11, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		int asa = 0;
		while (JM.planta(a.partes().get(asa).tipo()) == null) {
			asa++;
		}
		assertFalse(debaixoDaAsa(a.secoes().get(asa), JM.planta(a.partes().get(asa).tipo()), Set.of()).isEmpty(), "a prova da asa");
	}

	private static List<String> finas(String quem, int[][] caixas) {
		List<String> p = new ArrayList<>();
		for (int[] k : caixas) {
			for (int i = 0; i < 3; i++) {
				if (k[3 + i] - k[i] < 9) {
					p.add(quem + ": a caixa " + Arrays.toString(k) + " fina no eixo " + i);
				}
			}
		}
		return p;
	}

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

	@Test
	void todaSecaoDoAviaoGanhaOBlocoDoMeioEmTodaPoseGerada() {
		// as poses que a montagem gera (de rodas em vários rumos, de nariz no chão, de barriga nas naceles, inclinado no chão torto) e
		// as seções soltas do destroçado: cada seção tem uma célula DELA na coluna do meio (o Estacionar põe a ficha ali)
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.06 * x - 0.04 * z;
		for (int n : JM.comprimentos()) {
			List<Montagem.Pose> poses = new ArrayList<>();
			for (int r = 0; r < 360; r += 30) {
				poses.add(new Montagem.Pose(100.3 + r, 64, -20.6, r, 0, 0));
			}
			poses.add(PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null, plano, 3.3, 4.4, 75,
					PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JM, n, List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
					null, plano, -7.1, 9.9, 200, PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, torto, 20.2, 31.7, 133,
					PoseNosApoios.Faixa.PARADO).pose());
			for (Montagem.Pose pose : poses) {
				for (long semente = 1; semente <= 3; semente++) {
					Aviao a = montar(n, semente, pose);
					problemas.addAll(semMeio(a.secoes(), a.ordens()));
				}
			}
		}
		// as seções soltas, em poses ao acaso (o destroçado)
		SplittableRandom q = new SplittableRandom(99);
		Aviao a = montar(2, 4, POSES[1]);
		for (int vez = 0; vez < 40; vez++) {
			List<Carro> soltas = new ArrayList<>();
			for (Carro c : a.secoes()) {
				soltas.add(new Carro(c.tipo(), c.x() * 1.3 + q.nextDouble(), c.z() * 1.3 + q.nextDouble(), 64 + q.nextDouble(),
						(float) (q.nextDouble() * 360), (float) ((q.nextDouble() - 0.5) * 20), (float) (q.nextDouble() * 360 - 180), Postura.Apoio.CHAO,
						0, -1, 3, 2, 2, -1, -1, 0, c.extras(), 0, 0));
			}
			// cada seção solta é um grupo dela (o destroçado: a e2 não deixa duas se cruzarem)
			for (Carro c : soltas) {
				problemas.addAll(semMeio(List.of(c), new int[] {0}));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as células da coluna do meio
		Aviao b = montar(1, 1, POSES[1]);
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

	// ============================================================================================ a arte das peças planas (a crítica, 11)

	private static List<BufferedImage> camadas(TipoDeCarro t) throws IOException {
		List<BufferedImage> c = new ArrayList<>();
		List<String> nomes = new ArrayList<>(List.of("pintura", "detalhes_inteiro", "ferrugem_1", "ferrugem_2", "ferrugem_3"));
		for (int k = 1; k <= 15; k++) {
			nomes.add("pintura2_" + k);
		}
		for (String n : nomes) {
			Path p = TEXTURAS.resolve(t.nome() + "_" + n + ".png");
			if (Files.exists(p)) {
				c.add(ImageIO.read(p.toFile()));
			}
		}
		return c;
	}

	/** A região da face no PNG (a do Cube do jogo, pelo uv_offset): {u, v, largura, altura}. */
	private static int[] regiao(Cubo c, String face) {
		double[] r = regiaoDoJogo(FacesDoModelo.direcao(face), Math.abs(c.ate()[0] - c.de()[0]), Math.abs(c.ate()[1] - c.de()[1]),
				Math.abs(c.ate()[2] - c.de()[2]));
		return new int[] {(int) Math.round(c.uv()[0] + r[0]), (int) Math.round(c.uv()[1] + r[1]), (int) Math.round(r[2]), (int) Math.round(r[3])};
	}

	private static boolean iguais(List<BufferedImage> camadas, int[] a, int[] b) {
		if (a[2] != b[2] || a[3] != b[3]) {
			return false;
		}
		for (BufferedImage img : camadas) {
			for (int y = 0; y < a[3]; y++) {
				for (int x = 0; x < a[2]; x++) {
					if (img.getRGB(a[0] + x, a[1] + y) != img.getRGB(b[0] + x, b[1] + y)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * A peça plana do lado direito é a esquerda girada 180 graus em volta do eixo do avião: o que fica para cima nela é a face de
	 * BAIXO do modelo. Então a arte de cima e a de baixo são iguais, ponto a ponto (o Cube lê as duas com o u e o v no mesmo
	 * sentido: o u do maior x para o menor, o v do maior z para o menor). Peles separadas (a de cima só com a face de cima, a de
	 * baixo só com a de baixo), o par pelas mesmas medidas em x e z; as peças com as duas faces, a de cima com a de baixo. Ficam de
	 * fora os acessórios "_cima" e "_baixo" (um de cada lado: a montagem escolhe) e as formas amassadas (o estrago não é simétrico;
	 * o flap pendurado, sim: a forma "avesso").
	 */
	private static List<String> artesDasFaces(TipoDeCarro t, List<BufferedImage> camadas) throws IOException {
		List<String> p = new ArrayList<>();
		List<Cubo> soCima = new ArrayList<>();
		List<Cubo> soBaixo = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			if (c.forma() > 0 || c.emSufixo("_cima") || c.emSufixo("_baixo")) {
				continue;
			}
			boolean cima = !c.nula("up");
			boolean baixo = !c.nula("down");
			if (cima && baixo) {
				if (!iguais(camadas, regiao(c, "up"), regiao(c, "down"))) {
					p.add(t + "/" + c.nome() + ": a arte de cima e a de baixo diferentes");
				}
			} else if (cima) {
				soCima.add(c);
			} else if (baixo) {
				soBaixo.add(c);
			}
		}
		for (Cubo c : soCima) {
			Cubo par = null;
			for (Cubo d : soBaixo) {
				if (d.de()[0] == c.de()[0] && d.ate()[0] == c.ate()[0] && d.de()[2] == c.de()[2] && d.ate()[2] == c.ate()[2]
						&& Arrays.equals(d.rot(), c.rot())) {
					par = d;
				}
			}
			if (par == null) {
				p.add(t + "/" + c.nome() + ": a pele de cima sem a de baixo");
			} else if (!iguais(camadas, regiao(c, "up"), regiao(par, "down"))) {
				p.add(t + "/" + c.nome() + " e " + par.nome() + ": a arte da pele de cima e a da de baixo diferentes");
			}
		}
		if (soBaixo.size() != soCima.size()) {
			p.add(t + ": " + soCima.size() + " peles de cima e " + soBaixo.size() + " de baixo");
		}
		return p;
	}

	@Test
	void aArteDaPecaPlanaEAMesmaNasDuasFaces() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			if (papel(t).espelhada()) {
				problemas.addAll(artesDasFaces(t, camadas(t)));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: um pixel da pintura trocado numa pele de cima
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_ASA_INT;
		List<BufferedImage> camadas = camadas(t);
		BufferedImage pintura = camadas.get(0);
		BufferedImage copia = new BufferedImage(pintura.getWidth(), pintura.getHeight(), BufferedImage.TYPE_INT_ARGB);
		copia.getGraphics().drawImage(pintura, 0, 0, null);
		for (Cubo c : cubos(t)) {
			if (c.forma() <= 0 && !c.nula("up") && c.nula("down") && !c.emSufixo("_cima")) {
				int[] r = regiao(c, "up");
				copia.setRGB(r[0] + r[2] / 2, r[1] + r[3] / 2, copia.getRGB(r[0] + r[2] / 2, r[1] + r[3] / 2) ^ 0x00FFFFFF);
				break;
			}
		}
		List<BufferedImage> tortas = new ArrayList<>(camadas);
		tortas.set(0, copia);
		assertFalse(artesDasFaces(t, tortas).isEmpty(), "a prova da arte");
	}

	// ============================================================================================ os tonéis (a crítica, 12)

	/** A fração dos pares de tonéis vizinhos com a mesma cara (a mesma variante e o mesmo giro). */
	private static double iguaisVizinhos(List<String> caras) {
		int pares = 0;
		int iguais = 0;
		for (int i = 0; i + 1 < caras.size(); i++) {
			if (caras.get(i) != null && caras.get(i + 1) != null) {
				pares++;
				iguais += caras.get(i).equals(caras.get(i + 1)) ? 1 : 0;
			}
		}
		return pares == 0 ? 0 : (double) iguais / pares;
	}

	@Test
	void osToneisVizinhosRaramenteSaoIguais() {
		// duas variantes (a e b) e o giro de 180 graus: quatro caras; dois vizinhos iguais em ~1/4 (o acaso), nunca sempre
		List<String> todas = new ArrayList<>();
		Map<String, Integer> porCara = new TreeMap<>();
		int avioes = 0;
		for (long semente = 0; semente < 4000; semente++) {
			List<String> caras = new ArrayList<>();
			for (Montagem.Parte p : Montagem.partes(JM, 3, true, semente)) {
				String cara = p.secao().papel() == Papel.TONEL ? p.tipo() + (p.virada() ? "/virado" : "") : null;
				caras.add(cara);
				if (cara != null) {
					porCara.merge(cara, 1, Integer::sum);
				}
			}
			todas.addAll(caras);
			todas.add(null);
			avioes++;
		}
		double f = iguaisVizinhos(todas);
		assertTrue(f > 0.18 && f < 0.32, "os vizinhos iguais: " + f);
		assertEquals(4, porCara.size(), "as quatro caras: " + porCara);
		for (int n : porCara.values()) {
			assertEquals(0.25, n / (3.0 * avioes), 0.03, "cada cara: " + porCara);
		}
		// a prova: tonéis sempre iguais
		assertTrue(iguaisVizinhos(List.of("a", "a", "a", "a")) > 0.32, "a prova dos vizinhos");
	}

	// ============================================================================================ a cinta (a crítica, 13)

	@Test
	void aCintaFicaDentroDaEspessuraDaCascaEUmaPorJunta() throws IOException {
		// a cinta é uma tira por dentro da espessura das placas (de R - T a R): só aparece pela fresta entre duas placas (a mesma
		// pintura), nunca por fora, e a face de fora dela fica FUNDO_DA_CINTA ou mais abaixo da pele (a precisão da profundidade a 256
		// blocos: a crítica, 13); e a montagem liga uma só por junta, a da ponta de trás da seção da frente
		List<String> problemas = new ArrayList<>();
		int conferidos = 0;
		for (TipoDeCarro t : avioes()) {
			Casca k = casca(t);
			if (k == null) {
				problemas.add(t + ": a família sem a casca no CASCAS (a cinta não se confere)");
				continue;
			}
			if (!papel(t).daFuselagem() || k == NENHUMA) {
				continue;
			}
			problemas.addAll(cintas(t, cubos(t), k));
			conferidos++;
		}
		assertEquals(List.of(), problemas);
		// o jato médio (o nariz, os 2 tonéis, o tonel da asa e a cauda) e o turbo-hélice (os mesmos 5)
		assertTrue(conferidos >= 10, "os tipos com a cinta conferida: " + conferidos);
		// toda família registrada declara a casca dela no CASCAS (ou NENHUMA), e o CASCAS não tem uma família que não existe (⛑ 08/10/2026,
		// a integração do M4A2: as três partes juntaram as linhas delas; a família nova que esquecer a dela reprova aqui, pelo nome)
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			assertTrue(CASCAS.containsKey(f.id()), f.id() + ": a família sem a casca no CASCAS");
		}
		for (String id : CASCAS.keySet()) {
			assertNotNull(FamiliasDeAviao.porId(id), id + ": no CASCAS, mas não registrada");
		}
		// uma cinta por junta da fuselagem, em toda família com a casca redonda (⛑ 08/10/2026, a junção das partes b, c e d)
		for (FamiliaDeAviao f : FamiliasDeAviao.todas()) {
			if (CASCAS.get(f.id()) == null || CASCAS.get(f.id()) == NENHUMA) {
				continue;
			}
			for (int n : f.comprimentos()) {
				for (long semente = 0; semente < 50; semente++) {
					List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
					for (int i = 0; i + 1 < partes.size(); i++) {
						Montagem.Parte a = partes.get(i);
						Montagem.Parte b = partes.get(i + 1);
						if (!a.secao().papel().daFuselagem() || !b.secao().papel().daFuselagem()) {
							continue;
						}
						int naJunta = (a.extras() & a.tipo().bit(a.virada() ? "cinta_frente" : "cinta_tras")) != 0 ? 1 : 0;
						naJunta += (b.extras() & b.tipo().bit(b.virada() ? "cinta_tras" : "cinta_frente")) != 0 ? 1 : 0;
						assertEquals(1, naJunta, f.id() + ", " + n + " tonéis, " + a.tipo() + " e " + b.tipo() + ": as cintas da junta");
					}
				}
			}
		}
		// a prova: uma cinta por fora, e a de antes da revisão do M4A2a (a face de fora 0,5 px abaixo da pele: piscava de ~160 blocos em
		// diante)
		JsonObject soCima = new JsonObject();
		soCima.add("up", new JsonObject());
		soCima.getAsJsonObject("up").addProperty("texture", 0);
		Cubo fora = new Cubo("cinta_prova", List.of(new Grupo("carro", new float[3], null), new Grupo("extra_cinta_tras", new float[3], null)),
				new float[] {-3, 31, 40}, new float[] {3, 32.5F, 44}, null, new float[3], soCima, new float[2]);
		assertFalse(cintas(TipoDeCarro.AVIAO_JM_TONEL_A, List.of(fora), CASCAS.get("jato_medio")).isEmpty(), "a prova da cinta por fora");
		Cubo deAntes = new Cubo("cinta_prova", List.of(new Grupo("carro", new float[3], null), new Grupo("extra_cinta_tras", new float[3], null)),
				new float[] {-3, 30, 40}, new float[] {3, 31, 44}, null, new float[3], soCima, new float[2]);
		assertFalse(cintas(TipoDeCarro.AVIAO_JM_TONEL_A, List.of(deAntes), CASCAS.get("jato_medio")).isEmpty(), "a prova da cinta rasa");
		// e a do turbo-hélice conferida com a casca do jato (31,5 px): a cinta dele, a 21,4 px do eixo, fica funda demais
		assertFalse(cintas(TipoDeCarro.AVIAO_TR_TONEL_A, cubos(TipoDeCarro.AVIAO_TR_TONEL_A), CASCAS.get("jato_medio")).isEmpty(),
				"a prova da casca de cada família");
	}

	/**
	 * O quanto a face de fora da cinta fica abaixo da pele, no mínimo (px): a precisão da profundidade do jogo a 256 blocos, ~z²/(0,05 x
	 * 2^24) = 0,078 m = 1,25 px (a crítica, 13), arredondada para cima.
	 */
	static final double FUNDO_DA_CINTA = 1.3;

	static List<String> cintas(TipoDeCarro t, List<Cubo> cubos, Casca casca) {
		double raio = casca.raio();
		List<String> p = new ArrayList<>();
		int quantas = 0;
		for (Cubo c : cubos) {
			if (c.extra() == null || !c.extra().startsWith("extra_cinta")) {
				continue;
			}
			quantas++;
			// só a face de fora se desenha (a "up" da placa: o y da placa é a normal para fora)
			for (String f : new String[] {"north", "south", "east", "west", "down"}) {
				if (!c.nula(f)) {
					p.add(t + "/" + c.nome() + ": a face " + f + " da cinta se desenha");
				}
			}
			double[][] q = c.face("up");
			double r = Math.hypot((q[0][0] + q[1][0] + q[2][0] + q[3][0]) / 4, (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4);
			if (r < raio - casca.espessura() + 0.2 || r > raio - FUNDO_DA_CINTA + 1e-6) {
				p.add(t + "/" + c.nome() + ": a face de fora da cinta a " + String.format(Locale.ROOT, "%.2f", r) + " px do eixo (de "
						+ (raio - casca.espessura() + 0.2) + " a " + (raio - FUNDO_DA_CINTA) + ")");
			}
			for (double[] k : q) {
				if (Math.hypot(k[0], k[1]) > raio - 0.2) {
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

	// ============================================================================================ a barriga suja (a crítica, 18)

	/** A cor dos pontos da barriga suja (lab/veiculos/_aviao.py: SUJEIRA, com ± 8 de variação). */
	private static boolean sujo(int argb) {
		int r = (argb >> 16) & 255;
		int g = (argb >> 8) & 255;
		int b = argb & 255;
		return (argb >>> 24) == 255 && Math.abs(r - 104) <= 8 && Math.abs(g - 98) <= 8 && Math.abs(b - 90) <= 8;
	}

	/**
	 * A barriga do tipo nos PNG: {o cinza médio da pintura nas placas de baixo (o meio da face a mais de 22 px abaixo do eixo), o das
	 * placas do lado (a menos de 6 px do eixo), os pontos sujos nas placas de baixo na ferrugem 1, na 2 e na 3}. As placas: a face de
	 * fora ("up") a 29,5 px ou mais do eixo.
	 */
	private static double[] barriga(TipoDeCarro t) throws IOException {
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage[] ferr = new BufferedImage[3];
		for (int k = 0; k < 3; k++) {
			ferr[k] = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_" + (k + 1) + ".png").toFile());
		}
		double[] soma = new double[2];
		int[] quantos = new int[2];
		double[] sujos = new double[3];
		for (Cubo c : cubos(t)) {
			if (!c.normal() || c.nula("up") || c.extra() != null || c.emPrefixo("vidro_")) {
				continue;
			}
			double[][] q = c.face("up");
			double x = (q[0][0] + q[1][0] + q[2][0] + q[3][0]) / 4;
			double y = (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4;
			if (Math.hypot(x, y) < CASCA - ESPESSURA) {
				continue;
			}
			int qual = y < -22 ? 0 : Math.abs(y) < 6 ? 1 : -1;
			if (qual < 0) {
				continue;
			}
			int[] r = regiao(c, "up");
			for (int v = r[1]; v < r[1] + r[3]; v++) {
				for (int u = r[0]; u < r[0] + r[2]; u++) {
					int base = pintura.getRGB(u, v);
					if ((base >>> 24) == 0) {
						continue;
					}
					soma[qual] += (base >> 16) & 255;
					quantos[qual]++;
					for (int k = 0; k < 3 && qual == 0; k++) {
						sujos[k] += sujo(ferr[k].getRGB(u, v)) ? 1 : 0;
					}
				}
			}
		}
		return new double[] {soma[0] / Math.max(1, quantos[0]), soma[1] / Math.max(1, quantos[1]), sujos[0], sujos[1], sujos[2]};
	}

	/** A barriga escura na pintura (o cinza de baixo 4 tons abaixo do do lado) ou a sujeira fora das camadas 2 e 3? */
	private static List<String> barrigaSuja(String quem, double[] b) {
		List<String> p = new ArrayList<>();
		if (b[1] - b[0] > 4) {
			p.add(quem + ": a barriga escura na pintura (o cinza de baixo " + b[0] + ", o do lado " + b[1] + "): sai em todo avião");
		}
		if (b[2] > 0) {
			p.add(quem + ": a sujeira na ferrugem 1 (" + b[2] + " pontos)");
		}
		if (b[3] <= 0 || b[4] <= 0) {
			p.add(quem + ": a sujeira da ferrugem 2 (" + b[3] + ") e da 3 (" + b[4] + ")");
		}
		return p;
	}

	@Test
	void aBarrigaSujaSoNasFerrugensDoisETres() throws IOException {
		// a revisão do M4A2a (a crítica, 18): o cinza escurecido na barriga estava na pintura de toda seção (100% dos aviões); agora a
		// pintura é lisa embaixo e a sujeira é de pontos nas camadas 2 e 3 da ferrugem (o avião com a ferrugem 1 não tem)
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_NARIZ, TipoDeCarro.AVIAO_JM_TONEL_A, TipoDeCarro.AVIAO_JM_TONEL_B,
			TipoDeCarro.AVIAO_JM_TONEL_ASA, TipoDeCarro.AVIAO_JM_CAUDA}) {
			double[] b = barriga(t);
			System.out.println(String.format(Locale.ROOT, "[barriga] %s: o cinza de baixo %.1f e o do lado %.1f; os pontos sujos %d, %d e %d", t, b[0], b[1],
					(int) b[2], (int) b[3], (int) b[4]));
			problemas.addAll(barrigaSuja(t + "", b));
		}
		assertEquals(List.of(), problemas);
		// a prova: a barriga de antes (o cinza de baixo 27 tons abaixo, sem os pontos)
		assertFalse(barrigaSuja("prova", new double[] {187, 214, 0, 0, 0}).isEmpty(), "a prova da barriga");
	}

	// ============================================================================================ o desgaste (o dono, 08/10/2026)

	/*
	 * ⛑ 08/10/2026, o desgaste refeito: o dono viu as fotos do M4A2a (a ferrugem em manchas laranja grandes, a "pele de onça" dos carros)
	 * e escolheu "Mais fina e menos". O avião PARADO (as camadas 1 a 3) tem a ferrugem em pontos e escorridos, pouca na pele; a pesada,
	 * em manchas, só na camada 4 (o destroço), e o queimado tem a fuligem na camada 5, com a regra dela, sem laranja (lab/veiculos/_aviao.py,
	 * "o desgaste"; a revisão: era a camada 4 tingida com a fuligem). Medido antes, na camada 3: de 43 a 57% da pele laranja e a maior
	 * mancha ligada até 7.662 texels.
	 */

	/** A parte laranja da pele de cada grau no avião parado (o teto; proposta do agente, com a medida de 08/10/2026 abaixo dele). */
	static final double[] LARANJA_NA_PELE = {0.015, 0.03, 0.06};
	/** A maior mancha laranja ligada (texels, 4 vizinhos) em qualquer camada do parado, em qualquer região do PNG. */
	static final int MAIOR_PINTA = 24;
	/** O destroço é pesado: a camada 4 cobre pelo menos isto da fuselagem (os texels visíveis da meia resolução), em manchas grandes. */
	static final double DESTROCO_COBRE = 0.35;
	static final int DESTROCO_MANCHA = 200;
	/** A maior mancha da seção pequena: a parte dos texels visíveis da camada 4 (a seção do jato passa dos 200 bem antes). */
	static final double DESTROCO_MANCHA_PARTE = 0.03;

	/** O laranja da ferrugem (do FERRUGEM_CLARA ao FERRUGEM_ESCURA do _aviao.py): o vermelho bem acima do verde, e o verde acima do azul. */
	static boolean laranja(int argb) {
		if ((argb >>> 24) == 0) {
			return false;
		}
		int r = (argb >> 16) & 255;
		int g = (argb >> 8) & 255;
		int b = argb & 255;
		return r >= 60 && r * 10 >= 14 * g && g * 10 >= 11 * b;
	}

	/** A maior mancha ligada (4 vizinhos) dos texels que a regra marca, em texels. */
	static int maiorMancha(BufferedImage img, java.util.function.IntPredicate marca) {
		int w = img.getWidth();
		int h = img.getHeight();
		boolean[] visto = new boolean[w * h];
		int[] pilha = new int[w * h];
		int maior = 0;
		for (int i = 0; i < w * h; i++) {
			if (visto[i] || !marca.test(img.getRGB(i % w, i / w))) {
				continue;
			}
			int n = 0;
			int topo = 0;
			pilha[topo++] = i;
			visto[i] = true;
			while (topo > 0) {
				int k = pilha[--topo];
				n++;
				int x = k % w;
				int y = k / w;
				int[] viz = {x > 0 ? k - 1 : -1, x < w - 1 ? k + 1 : -1, y > 0 ? k - w : -1, y < h - 1 ? k + w : -1};
				for (int v : viz) {
					if (v >= 0 && !visto[v] && marca.test(img.getRGB(v % w, v / w))) {
						visto[v] = true;
						pilha[topo++] = v;
					}
				}
			}
			maior = Math.max(maior, n);
		}
		return maior;
	}

	/**
	 * A pele do tipo na camada: {os texels opacos da pintura nas faces das peças normais (sem as formas dos amassados, sem os
	 * acessórios, sem o vidro), os laranja da camada neles, os com alguma marca}.
	 */
	private static int[] pele(TipoDeCarro t, BufferedImage pintura, BufferedImage camada) throws IOException {
		int[] n = new int[3];
		Set<Long> vistos = new HashSet<>();
		for (Cubo c : cubos(t)) {
			if (!c.normal() || c.emPrefixo("vidro_")) {
				continue;
			}
			for (String f : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (c.nula(f)) {
					continue;
				}
				int[] r = regiao(c, f);
				for (int v = r[1]; v < r[1] + r[3]; v++) {
					for (int u = r[0]; u < r[0] + r[2]; u++) {
						if (u < 0 || v < 0 || u >= pintura.getWidth() || v >= pintura.getHeight() || !vistos.add(((long) v << 20) | u)
								|| (pintura.getRGB(u, v) >>> 24) == 0) {
							continue;
						}
						n[0]++;
						int a = camada.getRGB(u, v);
						n[1] += laranja(a) ? 1 : 0;
						n[2] += (a >>> 24) != 0 ? 1 : 0;
					}
				}
			}
		}
		return n;
	}

	/** Os problemas do parado de um tipo: a pele laranja acima do teto do grau, os graus sem crescer e a mancha laranja grande. */
	private static List<String> parado(String quem, double[] laranjaNaPele, double[] marcaNaPele, int[] maiores) {
		List<String> p = new ArrayList<>();
		for (int k = 0; k < 3; k++) {
			if (laranjaNaPele[k] > LARANJA_NA_PELE[k]) {
				p.add(String.format(Locale.ROOT, "%s: a ferrugem %d com %.2f%% da pele laranja (o teto, %.1f%%)", quem, k + 1, 100 * laranjaNaPele[k],
						100 * LARANJA_NA_PELE[k]));
			}
			if (maiores[k] > MAIOR_PINTA) {
				p.add(quem + ": a ferrugem " + (k + 1) + " com uma mancha laranja de " + maiores[k] + " texels (o teto, " + MAIOR_PINTA + ")");
			}
			if (k > 0 && !(marcaNaPele[k] > marcaNaPele[k - 1] && laranjaNaPele[k] >= laranjaNaPele[k - 1])) {
				p.add(quem + ": a ferrugem " + (k + 1) + " não tem mais desgaste que a " + k);
			}
		}
		return p;
	}

	@Test
	void aFerrugemDoAviaoParadoEFinaEMenos() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			double[] lar = new double[3];
			double[] mar = new double[3];
			int[] maiores = new int[3];
			for (int k = 0; k < 3; k++) {
				BufferedImage camada = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_" + (k + 1) + ".png").toFile());
				int[] n = pele(t, pintura, camada);
				lar[k] = n[1] / (double) Math.max(1, n[0]);
				mar[k] = n[2] / (double) Math.max(1, n[0]);
				maiores[k] = maiorMancha(camada, AvioesBaseTest::laranja);
			}
			System.out.println(String.format(Locale.ROOT, "[desgaste] %s: a pele laranja %.2f / %.2f / %.2f%%, com marca %.1f / %.1f / %.1f%%; a maior mancha"
					+ " laranja %d / %d / %d texels", t, 100 * lar[0], 100 * lar[1], 100 * lar[2], 100 * mar[0], 100 * mar[1], 100 * mar[2], maiores[0],
					maiores[1], maiores[2]));
			problemas.addAll(parado(t + "", lar, mar, maiores));
		}
		assertEquals(List.of(), problemas);
		// a prova: a camada 3 do tonel com uma mancha de 12 x 12 no meio de uma placa (a "pele de onça"), e os números de antes (a camada
		// 3 com 51% da pele laranja e a mancha de 3.182 texels; os graus iguais)
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_TONEL_A;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage torta = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_3.png").toFile());
		int u0 = -1;
		int v0 = -1;
		for (int v = 0; v + 12 < pintura.getHeight() && u0 < 0; v++) {
			for (int u = 0; u + 12 < pintura.getWidth() && u0 < 0; u++) {
				boolean cheio = true;
				for (int dv = 0; dv < 12 && cheio; dv++) {
					for (int du = 0; du < 12 && cheio; du++) {
						cheio = (pintura.getRGB(u + du, v + dv) >>> 24) != 0;
					}
				}
				if (cheio) {
					u0 = u;
					v0 = v;
				}
			}
		}
		assertTrue(u0 >= 0, "a prova: um quadrado de 12 x 12 opaco na pintura do tonel");
		for (int dv = 0; dv < 12; dv++) {
			for (int du = 0; du < 12; du++) {
				torta.setRGB(u0 + du, v0 + dv, 0xFF9C5424);
			}
		}
		assertTrue(maiorMancha(torta, AvioesBaseTest::laranja) >= 144, "a prova da mancha");
		assertFalse(parado("prova", new double[] {0.01, 0.02, 0.03}, new double[] {0.02, 0.05, 0.1}, new int[] {3, 5, maiorMancha(torta,
				AvioesBaseTest::laranja)}).isEmpty(), "a prova da mancha grande");
		assertFalse(parado("antes", new double[] {0.07, 0.22, 0.51}, new double[] {0.07, 0.25, 0.53}, new int[] {241, 898, 3182}).isEmpty(),
				"a prova dos números de antes");
		assertFalse(parado("iguais", new double[] {0.01, 0.01, 0.01}, new double[] {0.05, 0.05, 0.05}, new int[] {3, 3, 3}).isEmpty(),
				"a prova dos graus iguais");
	}

	/** A camada em tons de cinza (a 4, o destroço; a 5, o queimado) tingida, como o CarroRenderer desenha: o cinza vezes a tinta. */
	private static int tingido(int argb, int tinta) {
		int l = argb & 255;
		int r = ((tinta >> 16) & 255) * l / 255;
		int g = ((tinta >> 8) & 255) * l / 255;
		int b = (tinta & 255) * l / 255;
		return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
	}

	/**
	 * Os problemas da camada 4 de um tipo: o tamanho (a metade da pintura), o texel que não é cinza (a tinta é que dá a cor), o texel
	 * opaco cujo bloco 2 x 2 da pintura (ou dos detalhes) não é todo visível (apareceria no furo da janela ou fora da planta).
	 */
	private static List<String> camadaDoDestroco(String quem, BufferedImage destroco, BufferedImage pintura, BufferedImage detalhes) {
		return camadaReduzida(quem, "a camada 4", destroco, pintura, detalhes, 2);
	}

	/**
	 * Os problemas de uma camada em tons de cinza reduzida 'fator' vezes (a 4, o destroço, 2; a 5, o queimado, FULIGEM_FATOR): o tamanho,
	 * o texel que não é cinza e o texel opaco cujo bloco fator x fator da pintura (ou dos detalhes) não é todo visível.
	 */
	private static List<String> camadaReduzida(String quem, String qual, BufferedImage camada, BufferedImage pintura, BufferedImage detalhes,
			int fator) {
		List<String> p = new ArrayList<>();
		if (camada.getWidth() != pintura.getWidth() / fator || camada.getHeight() != pintura.getHeight() / fator) {
			p.add(quem + ": " + qual + " com " + camada.getWidth() + " x " + camada.getHeight() + " (a pintura, " + pintura.getWidth() + " x "
					+ pintura.getHeight() + ")");
			return p;
		}
		int cinzas = 0;
		int soltos = 0;
		for (int v = 0; v < camada.getHeight(); v++) {
			for (int u = 0; u < camada.getWidth(); u++) {
				int a = camada.getRGB(u, v);
				if ((a >>> 24) == 0) {
					continue;
				}
				if (((a >> 16) & 255) != (a & 255) || ((a >> 8) & 255) != (a & 255)) {
					cinzas++;
				}
				for (int k = 0; k < fator * fator; k++) {
					int x = fator * u + k % fator;
					int y = fator * v + k / fator;
					if ((pintura.getRGB(x, y) >>> 24) == 0 && (detalhes.getRGB(x, y) >>> 24) == 0) {
						soltos++;
						break;
					}
				}
			}
		}
		if (cinzas > 0) {
			p.add(quem + ": " + cinzas + " texels d" + qual.substring(1) + " que não são cinza");
		}
		if (soltos > 0) {
			p.add(quem + ": " + soltos + " texels d" + qual.substring(1) + " fora do que se vê (o furo, fora da planta)");
		}
		return p;
	}

	@Test
	void oDestrocoEPesadoEOQueimadoNaoTemLaranja() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			Path p4 = TEXTURAS.resolve(t.nome() + "_ferrugem_4.png");
			if (!Files.exists(p4)) {
				problemas.add(t + ": sem a camada 4 (o destroço)");
				continue;
			}
			BufferedImage destroco = ImageIO.read(p4.toFile());
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			BufferedImage detalhes = ImageIO.read(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png").toFile());
			problemas.addAll(camadaDoDestroco(t + "", destroco, pintura, detalhes));
			// a cobertura (os texels da meia resolução com o bloco 2 x 2 todo opaco na pintura), o laranja com cada tinta, a maior mancha
			int visiveis = 0;
			int cobre = 0;
			int laranjaNoQueimado = 0;
			int laranjaNoDestroco = 0;
			for (int v = 0; v < destroco.getHeight(); v++) {
				for (int u = 0; u < destroco.getWidth(); u++) {
					boolean visivel = true;
					for (int k = 0; k < 4 && visivel; k++) {
						visivel = (pintura.getRGB(2 * u + (k & 1), 2 * v + (k >> 1)) >>> 24) != 0;
					}
					int a = destroco.getRGB(u, v);
					boolean marca = (a >>> 24) != 0;
					visiveis += visivel ? 1 : 0;
					cobre += visivel && marca ? 1 : 0;
					laranjaNoQueimado += marca && laranja(tingido(a, PinturasDeAviao.TINTA_DO_QUEIMADO)) ? 1 : 0;
					laranjaNoDestroco += marca && laranja(tingido(a, PinturasDeAviao.TINTA_DO_DESTROCO)) ? 1 : 0;
				}
			}
			int marcados = 0;
			for (int v = 0; v < destroco.getHeight(); v++) {
				for (int u = 0; u < destroco.getWidth(); u++) {
					marcados += (destroco.getRGB(u, v) >>> 24) != 0 ? 1 : 0;
				}
			}
			int mancha = maiorMancha(destroco, a -> (a >>> 24) != 0);
			double cobertura = cobre / (double) Math.max(1, visiveis);
			System.out.println(String.format(Locale.ROOT, "[desgaste] %s: a camada 4 %d x %d cobre %.1f%%, a maior mancha %d texels; laranja com a"
					+ " tinta do destroço %d de %d, com a do queimado %d", t, destroco.getWidth(), destroco.getHeight(), 100 * cobertura, mancha,
					laranjaNoDestroco, marcados, laranjaNoQueimado));
			if (laranjaNoQueimado > 0) {
				problemas.add(t + ": o queimado com " + laranjaNoQueimado + " texels laranja");
			}
			if (laranjaNoDestroco < 0.9 * marcados) {
				problemas.add(t + ": o destroço com só " + laranjaNoDestroco + " de " + marcados + " texels laranja (a tinta)");
			}
			// a maior mancha: DESTROCO_MANCHA texels, ou 3% dos visíveis na seção pequena (as do intermunicipal, M4A2b, têm a camada 4 de
			// 2.000 a 4.000 texels; ⛑ 08/10/2026, a revisão do M4A2b: a regra vale para toda família, não só para o jato)
			if (papel(t).daFuselagem() && (cobertura < DESTROCO_COBRE || mancha < Math.min(DESTROCO_MANCHA, DESTROCO_MANCHA_PARTE * visiveis))) {
				problemas.add(String.format(Locale.ROOT, "%s: o destroço leve (cobre %.1f%%, a maior mancha %d)", t, 100 * cobertura, mancha));
			}
		}
		// o queimado: a cor desbotada pelo calor de toda cor de esquema não sai laranja (nem a cor 2 viva)
		List<Integer> cores = new ArrayList<>(List.of(PinturasDeAviao.ALUMINIO, 0xD8D6CE, 0xCEC6B0, 0xB8B8B3));
		for (PinturasDeAviao.Esquema[] lista : new PinturasDeAviao.Esquema[][] {PinturasDeAviao.LOCAIS, PinturasDeAviao.NACIONAIS,
			PinturasDeAviao.INTERNACIONAIS}) {
			for (PinturasDeAviao.Esquema e : lista) {
				cores.add(e.corpo());
				if (e.cor2() >= 0) {
					cores.add(e.cor2());
				}
			}
		}
		for (int c : Pinturas.CIDADE) {
			cores.add(c);
		}
		for (int c : cores) {
			if (laranja(0xFF000000 | PinturasDeAviao.queimada(c))) {
				problemas.add(String.format(Locale.ROOT, "a cor %06X queimada sai laranja (%06X)", c, PinturasDeAviao.queimada(c)));
			}
		}
		assertEquals(List.of(), problemas);
		// as tintas e o desbote do calor moram em dois lugares (o _aviao.py, para a prévia, e o PinturasDeAviao): os mesmos números
		String py = Files.readString(Path.of("../../lab/veiculos/_aviao.py"), StandardCharsets.UTF_8).replace("\r\n", "\n");
		assertEquals(PinturasDeAviao.TINTA_DO_DESTROCO, rgbDoPython(py, "TINTA_DO_DESTROCO"), "a tinta do destroço no _aviao.py");
		assertEquals(PinturasDeAviao.TINTA_DO_QUEIMADO, rgbDoPython(py, "TINTA_DO_QUEIMADO"), "a tinta do queimado no _aviao.py");
		assertEquals(PinturasDeAviao.CALOR, rgbDoPython(py, "CALOR"), "o calor no _aviao.py");
		Matcher queima = Pattern.compile("(?m)^QUEIMA = ([0-9.]+)").matcher(py);
		assertTrue(queima.find(), "o QUEIMA no _aviao.py");
		assertEquals(PinturasDeAviao.QUEIMA, Double.parseDouble(queima.group(1)), 1e-9, "o QUEIMA no _aviao.py");
		// a prova: a camada 4 com um texel colorido e um fora do que se vê; a tinta do queimado laranja; uma cor que o calor não apaga
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_TONEL_A;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage detalhes = ImageIO.read(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png").toFile());
		BufferedImage torta = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
		int solto = -1;
		for (int i = 0; i < torta.getWidth() * torta.getHeight() && solto < 0; i++) {
			int u = i % torta.getWidth();
			int v = i / torta.getWidth();
			if ((pintura.getRGB(2 * u, 2 * v) >>> 24) == 0 && (detalhes.getRGB(2 * u, 2 * v) >>> 24) == 0) {
				solto = i;
			}
		}
		assertTrue(solto >= 0, "a prova: um texel transparente na pintura do tonel");
		torta.setRGB(solto % torta.getWidth(), solto / torta.getWidth(), 0xFF808080);
		assertFalse(camadaDoDestroco("prova", torta, pintura, detalhes).isEmpty(), "a prova do texel fora do que se vê");
		BufferedImage colorida = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
		for (int i = 0; i < colorida.getWidth() * colorida.getHeight(); i++) {
			int a = colorida.getRGB(i % colorida.getWidth(), i / colorida.getWidth());
			if ((a >>> 24) != 0) {
				colorida.setRGB(i % colorida.getWidth(), i / colorida.getWidth(), 0xFF9C5424);
				break;
			}
		}
		assertFalse(camadaDoDestroco("prova", colorida, pintura, detalhes).isEmpty(), "a prova do texel colorido");
		assertTrue(laranja(tingido(0xFFFFFFFF, PinturasDeAviao.TINTA_DO_DESTROCO)), "a prova: a tinta do destroço é laranja");
		assertTrue(laranja(0xFF000000 | 0xB0652F), "a prova: a cor 2 laranja do NA2 sem o calor é laranja");
	}

	// ============================================================================================ a fuligem do queimado (a revisão, 08/10/2026)

	/*
	 * ⛑ 08/10/2026, a revisão do desgaste: o queimado era a camada 4 (a máscara do destroço: as manchas iguais pela seção inteira, mais
	 * densas embaixo, com os escorridos que DESCEM das janelas) tingida de preto, uma camuflagem cinza na prévia. Agora a fuligem tem a
	 * regra dela, na camada 5 (o <tipo>_ferrugem_5.png, em um quarto da resolução: lab/veiculos/_aviao.py, fuligem e
	 * camada_do_queimado): o fogo SOBE (a coroa, as plumas das janelas e das portas, a borda rasgada), nada embaixo.
	 */

	/** A redução da camada 5 (a mesma do FULIGEM_FATOR do _aviao.py: o teste lê). */
	static final int FULIGEM_FATOR = 4;
	/**
	 * As placas de baixo do casco (o meio da face abaixo de y = -15) quase sem fuligem: no máximo isto delas (medido de 0,9 a 1,6%,
	 * 08/10/2026: a volta da porta do porão e 1 px do bloco de 4 x 4 que divide duas placas no PNG; a máscara do destroço, 74,9%).
	 */
	static final double FULIGEM_EMBAIXO = 0.05;
	/**
	 * Acima das janelas (y de 14 a 26) a fuligem cobre pelo menos o dobro de abaixo delas (y de -6 a 6) mais isto (medido: acima de 31
	 * a 85%, abaixo de 0 a 2,4%; a máscara do destroço, 49,6 e 45,3%).
	 */
	static final double FULIGEM_SOBE = 0.10;
	/**
	 * A fuligem não é a mancha do destroço: a parte comum das duas (a interseção sobre a união, nos texels da pintura) até isto (medido
	 * de 0 a 0,43).
	 */
	static final double FULIGEM_COMUM = 0.5;
	/**
	 * A maior mancha ligada da fuligem grossa (o L até 0,5; texels da camada 5, 4 vizinhos; medido de 0 a 221: a coroa do tonel b). A
	 * prova: a seção toda preta (o queimado de antes da revisão do desgaste, a pintura na cor da fuligem) passa.
	 */
	static final int FULIGEM_MANCHA = 400;

	/**
	 * O teto da mancha da fuligem grossa do tipo: o FULIGEM_MANCHA na casca do jato_medio; na casca maior, na proporção do RAIO (a coroa,
	 * o alto da seção, alarga com ele, e a densidade de texel é a mesma: o jato_largo, 571). Nunca abaixo do do jato_medio. Proposta do
	 * agente (⛑ 08/10/2026, a revisão do M4A2d: o teto ia pela área da casca, 816, duas vezes mais frouxo sem medida que o justificasse).
	 */
	static int tetoDaMancha(TipoDeCarro t) throws IOException {
		Casca k = casca(t);
		return (int) Math.round(FULIGEM_MANCHA * Math.max(1, (k == null ? CASCA : k.raio()) / CASCA));
	}

	/** A camada reduzida 'fator' vezes no texel (u, v) da pintura: opaca? */
	private static boolean marcada(BufferedImage camada, int fator, int u, int v) {
		int x = u / fator;
		int y = v / fator;
		return x < camada.getWidth() && y < camada.getHeight() && (camada.getRGB(x, y) >>> 24) != 0;
	}

	/**
	 * A fuligem pela altura nas placas do casco (o meio da face de fora de raio - espessura a raio + 0,5 px do eixo: as carenagens e os
	 * sponsons ficam de fora), com a casca da família (CASCAS; e: o raio / 31,5): {acima das janelas (y de 4 px acima do meio delas a
	 * 12·e px mais; no jato, de 14 a 26), abaixo delas (o mesmo para baixo; no jato, de -6 a 6), embaixo (y abaixo de -15·e), toda a
	 * casca}, a parte dos texels opacos da pintura com a camada.
	 */
	static double[] fuligemPelaAltura(TipoDeCarro t, BufferedImage camada, int fator, BufferedImage pintura, Casca casca) throws IOException {
		double e = casca.raio() / CASCA;
		double[] com = new double[4];
		double[] todos = new double[4];
		for (Cubo c : cubos(t)) {
			if (!c.normal() || c.nula("up") || c.extra() != null || c.emPrefixo("vidro_")) {
				continue;
			}
			double[][] q = c.face("up");
			double x = (q[0][0] + q[1][0] + q[2][0] + q[3][0]) / 4;
			double y = (q[0][1] + q[1][1] + q[2][1] + q[3][1]) / 4;
			if (Math.hypot(x, y) < casca.raio() - casca.espessura() || Math.hypot(x, y) > casca.raio() + 0.5) {
				continue;
			}
			double j = casca.janela();
			int faixa = y >= j + 4 && y <= j + 4 + 12 * e ? 0 : y >= j - 4 - 12 * e && y <= j - 4 ? 1 : y < -15 * e ? 2 : -1;
			int[] r = regiao(c, "up");
			for (int v = r[1]; v < r[1] + r[3]; v++) {
				for (int u = r[0]; u < r[0] + r[2]; u++) {
					if ((pintura.getRGB(u, v) >>> 24) == 0) {
						continue;
					}
					boolean m = marcada(camada, fator, u, v);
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

	/** O fogo sobe: a fuligem acima das janelas bem mais que abaixo, e quase nada embaixo (sem o "baixo" da máscara do destroço). */
	static List<String> fuligemSobe(String quem, double[] f) {
		List<String> p = new ArrayList<>();
		if (f[2] > FULIGEM_EMBAIXO) {
			p.add(String.format(Locale.ROOT, "%s: a fuligem embaixo em %.1f%% (o teto, %.0f%%)", quem, 100 * f[2], 100 * FULIGEM_EMBAIXO));
		}
		if (f[0] < 2 * f[1] + FULIGEM_SOBE) {
			p.add(String.format(Locale.ROOT, "%s: a fuligem não sobe (acima das janelas %.1f%%, abaixo %.1f%%)", quem, 100 * f[0], 100 * f[1]));
		}
		return p;
	}

	/** A parte comum de duas camadas reduzidas (a interseção sobre a união), nos texels opacos da pintura. */
	private static double comum(BufferedImage a, int fa, BufferedImage b, int fb, BufferedImage pintura) {
		int e = 0;
		int ou = 0;
		for (int v = 0; v < pintura.getHeight(); v++) {
			for (int u = 0; u < pintura.getWidth(); u++) {
				if ((pintura.getRGB(u, v) >>> 24) == 0) {
					continue;
				}
				boolean ma = marcada(a, fa, u, v);
				boolean mb = marcada(b, fb, u, v);
				e += ma && mb ? 1 : 0;
				ou += ma || mb ? 1 : 0;
			}
		}
		return e / (double) Math.max(1, ou);
	}

	/** A fuligem grossa (o L até 0,5) da camada 5. */
	private static boolean grossa(int argb) {
		return (argb >>> 24) != 0 && (argb & 255) <= 128;
	}

	@Test
	void aFuligemDoQueimadoSobeENaoEAManchaDoDestroco() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			Path p5 = TEXTURAS.resolve(t.nome() + "_ferrugem_5.png");
			if (!Files.exists(p5)) {
				problemas.add(t + ": sem a camada 5 (o queimado)");
				continue;
			}
			BufferedImage fuligem = ImageIO.read(p5.toFile());
			BufferedImage destroco = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
			BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
			BufferedImage detalhes = ImageIO.read(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png").toFile());
			List<String> camada = camadaReduzida(t + "", "a camada 5", fuligem, pintura, detalhes, FULIGEM_FATOR);
			problemas.addAll(camada);
			if (!camada.isEmpty()) {
				continue;
			}
			int marcados = 0;
			int laranjas = 0;
			for (int v = 0; v < fuligem.getHeight(); v++) {
				for (int u = 0; u < fuligem.getWidth(); u++) {
					int a = fuligem.getRGB(u, v);
					if ((a >>> 24) != 0) {
						marcados++;
						laranjas += laranja(tingido(a, PinturasDeAviao.TINTA_DO_QUEIMADO)) ? 1 : 0;
					}
				}
			}
			double parte = comum(fuligem, FULIGEM_FATOR, destroco, 2, pintura);
			int mancha = maiorMancha(fuligem, AvioesBaseTest::grossa);
			String alturas = "";
			Casca k = casca(t);
			if (k == null) {
				problemas.add(t + ": a família sem a casca no CASCAS (a fuligem pela altura não se confere)");
			} else if (papel(t).daFuselagem() && k != NENHUMA) {
				double[] f = fuligemPelaAltura(t, fuligem, FULIGEM_FATOR, pintura, k);
				alturas = String.format(Locale.ROOT, "; nas placas, acima das janelas %.1f%%, abaixo %.1f%%, embaixo %.1f%%, toda a casca %.1f%%",
						100 * f[0], 100 * f[1], 100 * f[2], 100 * f[3]);
				problemas.addAll(fuligemSobe(t + "", f));
				if (marcados == 0) {
					problemas.add(t + ": a fuselagem queimada sem fuligem");
				}
			}
			System.out.println(String.format(Locale.ROOT, "[fuligem] %s: a camada 5 %d x %d, %d texels com fuligem (%d laranja com a tinta), em"
					+ " comum com o destroço %.2f, a maior mancha grossa %d texels%s", t, fuligem.getWidth(), fuligem.getHeight(), marcados, laranjas,
					parte, mancha, alturas));
			if (laranjas > 0) {
				problemas.add(t + ": o queimado com " + laranjas + " texels laranja");
			}
			if (parte > FULIGEM_COMUM) {
				problemas.add(String.format(Locale.ROOT, "%s: a fuligem é a mancha do destroço (em comum %.2f; o teto, %.2f)", t, parte, FULIGEM_COMUM));
			}
			if (mancha > tetoDaMancha(t)) {
				problemas.add(t + ": a fuligem grossa numa mancha de " + mancha + " texels (o teto, " + tetoDaMancha(t) + ")");
			}
		}
		assertEquals(List.of(), problemas);
		// a redução é a mesma do _aviao.py
		String py = Files.readString(Path.of("../../lab/veiculos/_aviao.py"), StandardCharsets.UTF_8).replace("\r\n", "\n");
		Matcher fator = Pattern.compile("(?m)^FULIGEM_FATOR = (\\d+)").matcher(py);
		assertTrue(fator.find(), "o FULIGEM_FATOR no _aviao.py");
		assertEquals(FULIGEM_FATOR, Integer.parseInt(fator.group(1)), "o FULIGEM_FATOR no _aviao.py");
		// a prova: o queimado de antes (a máscara do destroço, a camada 4) no lugar da fuligem: não sobe (mais embaixo que acima das
		// janelas), é toda em comum com o destroço; e uma camada 5 com um texel fora do que se vê, ou colorido
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_TONEL_A;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		BufferedImage detalhes = ImageIO.read(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png").toFile());
		BufferedImage antes = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png").toFile());
		double[] f = fuligemPelaAltura(t, antes, 2, pintura, CASCAS.get("jato_medio"));
		System.out.println(String.format(Locale.ROOT, "[fuligem] a prova (a máscara do destroço): acima das janelas %.1f%%, abaixo %.1f%%,"
				+ " embaixo %.1f%%", 100 * f[0], 100 * f[1], 100 * f[2]));
		assertFalse(fuligemSobe("prova", f).isEmpty(), "a prova: a máscara do destroço não sobe");
		assertTrue(comum(antes, 2, antes, 2, pintura) > FULIGEM_COMUM, "a prova: a máscara do destroço é toda em comum com ela mesma");
		BufferedImage preta = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png").toFile());
		for (int v = 0; v < preta.getHeight(); v++) {
			for (int u = 0; u < preta.getWidth(); u++) {
				boolean visivel = true;
				for (int k = 0; k < FULIGEM_FATOR * FULIGEM_FATOR && visivel; k++) {
					visivel = (pintura.getRGB(FULIGEM_FATOR * u + k % FULIGEM_FATOR, FULIGEM_FATOR * v + k / FULIGEM_FATOR) >>> 24) != 0;
				}
				if (visivel) {
					preta.setRGB(u, v, 0xFF282828);
				}
			}
		}
		assertTrue(maiorMancha(preta, AvioesBaseTest::grossa) > FULIGEM_MANCHA, "a prova: a seção toda preta passa do teto da mancha");
		BufferedImage torta = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png").toFile());
		int solto = -1;
		for (int i = 0; i < torta.getWidth() * torta.getHeight() && solto < 0; i++) {
			int u = i % torta.getWidth();
			int v = i / torta.getWidth();
			if ((pintura.getRGB(FULIGEM_FATOR * u, FULIGEM_FATOR * v) >>> 24) == 0 && (detalhes.getRGB(FULIGEM_FATOR * u, FULIGEM_FATOR * v) >>> 24) == 0) {
				solto = i;
			}
		}
		assertTrue(solto >= 0, "a prova: um texel transparente na pintura do tonel");
		torta.setRGB(solto % torta.getWidth(), solto / torta.getWidth(), 0xFF808080);
		assertFalse(camadaReduzida("prova", "a camada 5", torta, pintura, detalhes, FULIGEM_FATOR).isEmpty(), "a prova do texel fora do que se vê");
		BufferedImage colorida = ImageIO.read(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png").toFile());
		for (int i = 0; i < colorida.getWidth() * colorida.getHeight(); i++) {
			if ((colorida.getRGB(i % colorida.getWidth(), i / colorida.getWidth()) >>> 24) != 0) {
				colorida.setRGB(i % colorida.getWidth(), i / colorida.getWidth(), 0xFF9C5424);
				break;
			}
		}
		assertFalse(camadaReduzida("prova", "a camada 5", colorida, pintura, detalhes, FULIGEM_FATOR).isEmpty(), "a prova do texel colorido");
	}

	@Test
	void aCamadaQueOJogoDesenhaPelaFerrugem() {
		// o CarroRenderer pela PinturasDeAviao.camada: a 5 com a camada do queimado; sem ela, a 4 (tingida com a fuligem pela ficha); sem
		// a camada 4, a 3 (a muita do parado); os outros veículos (sem a 4 e a 5) nunca passam da 3
		assertEquals(0, PinturasDeAviao.camada(0, true, true));
		for (int k = 1; k <= 3; k++) {
			assertEquals(k, PinturasDeAviao.camada(k, true, true));
			assertEquals(k, PinturasDeAviao.camada(k, false, false));
		}
		assertEquals(PinturasDeAviao.DESTROCO, PinturasDeAviao.camada(PinturasDeAviao.DESTROCO, true, true));
		assertEquals(PinturasDeAviao.QUEIMADO, PinturasDeAviao.camada(PinturasDeAviao.QUEIMADO, true, true));
		assertEquals(PinturasDeAviao.DESTROCO, PinturasDeAviao.camada(PinturasDeAviao.QUEIMADO, true, false));
		assertEquals(3, PinturasDeAviao.camada(PinturasDeAviao.DESTROCO, false, false));
		assertEquals(3, PinturasDeAviao.camada(PinturasDeAviao.QUEIMADO, false, false));
		assertEquals(PinturasDeAviao.TINTA_DO_QUEIMADO, PinturasDeAviao.tinta(PinturasDeAviao.QUEIMADO));
		// todo avião tem as duas camadas (a ficha de 4 ou 5 nunca cai na 3 num avião)
		for (TipoDeCarro t : avioes()) {
			assertEquals(PinturasDeAviao.QUEIMADO, PinturasDeAviao.camada(PinturasDeAviao.QUEIMADO, Files.exists(TEXTURAS.resolve(t.nome() + "_ferrugem_4.png")),
					Files.exists(TEXTURAS.resolve(t.nome() + "_ferrugem_5.png"))), t + ": a camada do queimado");
		}
		// a prova: a regra de antes da revisão (o destroço e o queimado na mesma camada 4) desenharia o queimado com a máscara do destroço
		java.util.function.IntUnaryOperator antes = f -> f >= PinturasDeAviao.DESTROCO ? PinturasDeAviao.DESTROCO : Math.min(3, f);
		assertFalse(antes.applyAsInt(PinturasDeAviao.QUEIMADO) == PinturasDeAviao.QUEIMADO, "a prova: a regra de antes cai na camada 4");
	}

	/** A cor (R, G, B) de uma constante do _aviao.py ("NOME = (r, g, b)"), em 0xRRGGBB. */
	private static int rgbDoPython(String py, String nome) {
		Matcher m = Pattern.compile("(?m)^" + nome + " = \\((\\d+), (\\d+), (\\d+)\\)").matcher(py);
		assertTrue(m.find(), nome + " no _aviao.py");
		return (Integer.parseInt(m.group(1)) << 16) | (Integer.parseInt(m.group(2)) << 8) | Integer.parseInt(m.group(3));
	}

	/** Os problemas da regra da ferrugem pelo grau de destruição (o sorteio 'f'), em 'n' aviões de cada grau. */
	private static List<String> regraDaFerrugem(java.util.function.ToIntBiFunction<Integer, Boolean> f) {
		List<String> p = new ArrayList<>();
		int n = 20000;
		Map<String, int[]> conta = new TreeMap<>();
		for (int grau = 0; grau <= 3; grau++) {
			for (boolean fogo : new boolean[] {false, true}) {
				int[] c = new int[6];
				for (int i = 0; i < n; i++) {
					int v = f.applyAsInt(grau, fogo);
					c[Math.max(0, Math.min(5, v))]++;
				}
				conta.put("D" + grau + (fogo ? " com fogo" : ""), c);
				if (fogo && c[PinturasDeAviao.QUEIMADO] != n) {
					p.add("D" + grau + " com fogo sem o queimado em todos: " + Arrays.toString(c));
				}
				if (!fogo && grau <= 1) {
					if (c[0] + c[4] + c[5] > 0) {
						p.add("o parado (D" + grau + ") com a ferrugem pesada ou sem nenhuma: " + Arrays.toString(c));
					}
					if (Math.abs(c[1] / (double) n - 0.20) > 0.02 || Math.abs(c[2] / (double) n - 0.40) > 0.02 || Math.abs(c[3] / (double) n - 0.40) > 0.02) {
						p.add("o parado (D" + grau + ") fora de 20/40/40: " + Arrays.toString(c));
					}
				}
				if (!fogo && grau == 2 && (c[3] + c[4] != n || Math.abs(c[4] / (double) n - 0.70) > 0.02)) {
					p.add("o partido (D2) fora de muita 30 e destroço 70: " + Arrays.toString(c));
				}
				if (!fogo && grau == 3 && c[PinturasDeAviao.DESTROCO] != n) {
					p.add("o destroçado (D3) sem o destroço em todos: " + Arrays.toString(c));
				}
			}
		}
		System.out.println("[desgaste] a ferrugem pelo grau (nada, 1, 2, 3, destroço, queimado): " + conta.entrySet().stream()
				.map(e -> e.getKey() + " " + Arrays.toString(e.getValue())).toList());
		return p;
	}

	@Test
	void aFerrugemPeloGrauDeDestruicao() {
		SplittableRandom q = new SplittableRandom(81);
		assertEquals(List.of(), regraDaFerrugem((grau, fogo) -> PinturasDeAviao.ferrugem(grau, fogo, q)));
		assertEquals(PinturasDeAviao.TINTA_DO_DESTROCO, PinturasDeAviao.tinta(PinturasDeAviao.DESTROCO));
		assertEquals(PinturasDeAviao.TINTA_DO_QUEIMADO, PinturasDeAviao.tinta(PinturasDeAviao.QUEIMADO));
		// a prova: a regra de antes (o fogo e o D3 sempre a 3, o D2 10/40/50)
		SplittableRandom r = new SplittableRandom(82);
		assertFalse(regraDaFerrugem((grau, fogo) -> {
			if (fogo || grau >= 3) {
				return 3;
			}
			double v = r.nextDouble();
			return grau == 2 ? (v < 0.10 ? 1 : v < 0.50 ? 2 : 3) : (v < 0.20 ? 1 : v < 0.60 ? 2 : 3);
		}).isEmpty(), "a prova da regra de antes");
	}

	// ============================================================================================ as chances (a crítica, 18) e os nomes (22)

	/** As frações fora de 5% a 95% (o detalhe que aparece em todos, ou em nenhum). */
	private static List<String> foraDasChances(Map<String, Double> fracoes) {
		List<String> p = new ArrayList<>();
		for (Map.Entry<String, Double> e : fracoes.entrySet()) {
			if (e.getValue() < 0.05 || e.getValue() > 0.95) {
				p.add(e.getKey() + ": " + e.getValue());
			}
		}
		return p;
	}

	@Test
	void nenhumDetalheAparecEmTodosOsAvioes() {
		// nada com cara de padrão (a crítica, 18): a asa cinza, cada variante do casco e da deriva, a nacele da cor 2, o tonel b, o
		// tonel virado, o arrendado, a barriga suja e a fuligem (as camadas 2 e 3 da ferrugem): cada um entre 5% e 95% dos aviões
		Map<String, int[]> conta = new LinkedHashMap<>();
		int total = 0;
		for (PinturasDeAviao.Classe classe : PinturasDeAviao.Classe.values()) {
			for (long s = 0; s < 3000; s++) {
				SplittableRandom q = new SplittableRandom(s * 31 + classe.ordinal());
				PinturasDeAviao.Esquema e = PinturasDeAviao.escolher(classe, 777, 0x3F6E8C, q);
				int[] cores = PinturasDeAviao.cores(e, q);
				Map<String, Boolean> tem = new LinkedHashMap<>();
				tem.put("asa cinza", cores[2] != cores[0]);
				tem.put("arrendado", e.nome().equals("arrendado"));
				PinturasDeAviao.Pintura casco = PinturasDeAviao.daSecao(e, cores, Papel.TONEL);
				PinturasDeAviao.Pintura deriva = PinturasDeAviao.daSecao(e, cores, Papel.DERIVA);
				PinturasDeAviao.Pintura motor = PinturasDeAviao.daSecao(e, cores, Papel.MOTOR);
				tem.put("casco sem a cor 2", casco.variante() == PinturasDeAviao.SEM);
				tem.put("casco com a faixa", casco.variante() == PinturasDeAviao.FAIXA_DAS_JANELAS);
				tem.put("casco com a barriga", casco.variante() == PinturasDeAviao.BARRIGA);
				tem.put("deriva inteira", deriva.variante() == PinturasDeAviao.CAUDA_INTEIRA);
				tem.put("deriva diagonal", deriva.variante() == PinturasDeAviao.CAUDA_DIAGONAL);
				tem.put("deriva na ponta", deriva.variante() == PinturasDeAviao.CAUDA_PONTA);
				tem.put("deriva dividida", deriva.variante() == PinturasDeAviao.CAUDA_DIVIDIDA);
				tem.put("nacele da cor 2", motor.variante() == PinturasDeAviao.NACELE_COR2);
				boolean b = false;
				boolean virado = false;
				for (Montagem.Parte p : Montagem.partes(JM, 2, true, s)) {
					b |= p.tipo() == TipoDeCarro.AVIAO_JM_TONEL_B;
					virado |= p.virada();
				}
				tem.put("algum tonel b", b);
				tem.put("algum tonel virado", virado);
				// a barriga suja e a fuligem: as camadas 2 e 3 da ferrugem (o D0: a ferrugem 1, 2 ou 3)
				int ferrugem = PinturasDeAviao.ferrugem(0, false, q);
				tem.put("barriga suja (a ferrugem 2 ou 3)", ferrugem >= 2);
				tem.put("fuligem (a ferrugem 3)", ferrugem >= 3);
				for (Map.Entry<String, Boolean> x : tem.entrySet()) {
					conta.computeIfAbsent(x.getKey(), k -> new int[1])[0] += x.getValue() ? 1 : 0;
				}
				total++;
			}
		}
		Map<String, Double> fracoes = new LinkedHashMap<>();
		for (Map.Entry<String, int[]> e : conta.entrySet()) {
			fracoes.put(e.getKey(), e.getValue()[0] / (double) total);
		}
		assertEquals(List.of(), foraDasChances(fracoes), "as frações: " + fracoes);
		// a prova: o detalhe em todos
		assertFalse(foraDasChances(Map.of("sempre", 1.0)).isEmpty(), "a prova das chances");
	}

	@Test
	void osNomesNaoSaoDeMarca() throws IOException {
		// a crítica, 22: a ponta curva da asa não usa o nome de marca; os esquemas são L, NA, IN e o arrendado
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(marcas(t + "", nomes(t)));
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.LOCAIS) {
			assertTrue(e.nome().matches("L\\d+"), e.nome());
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.NACIONAIS) {
			assertTrue(e.nome().matches("NA\\d+"), e.nome());
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.INTERNACIONAIS) {
			assertTrue(e.nome().matches("IN\\d+"), e.nome());
		}
		assertEquals(List.of(), problemas);
		assertTrue(extras(TipoDeCarro.AVIAO_JM_ASA_EXT).contains("ponta_curva_cima"), "a ponta curva");
		// a prova: o nome de marca
		assertFalse(marcas("prova", List.of("extra_sharklet")).isEmpty(), "a prova dos nomes");
	}

	private static List<String> nomes(TipoDeCarro t) throws IOException {
		List<String> n = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			n.add(c.nome());
			for (Grupo g : c.grupos()) {
				n.add(g.nome());
			}
		}
		return n;
	}

	private static List<String> marcas(String quem, List<String> nomes) {
		List<String> p = new ArrayList<>();
		for (String n : nomes) {
			String m = n.toLowerCase(Locale.ROOT);
			if (m.contains("sharklet") || m.contains("winglet") || m.contains("airbus") || m.contains("boeing") || m.contains("embraer")) {
				p.add(quem + ": " + n);
			}
		}
		return p;
	}

	// ============================================================================================ a pintura 2 em variantes

	@Test
	void asVariantesDaPintura2FicamNosBitsAltosEOsPngsExistem() throws IOException {
		SplittableRandom q = new SplittableRandom(5);
		for (int i = 0; i < 1000; i++) {
			int extras = q.nextInt(1 << 20);
			int k = q.nextInt(16);
			int com = TipoDeCarro.comVariantePintura2(extras, k);
			assertEquals(k, TipoDeCarro.variantePintura2(com));
			assertEquals(extras, com & ((1 << TipoDeCarro.BIT_DA_PINTURA2) - 1), "os acessórios ficam");
		}
		// nenhum tipo tem acessório nos bits da variante
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (String e : extras(t)) {
				assertTrue(t.bit(e) < 1 << TipoDeCarro.BIT_DA_PINTURA2, t + ": o acessório " + e + " nos bits da variante");
			}
		}
		// a montagem põe a variante do acabamento na ficha
		Montagem.Parte p = Montagem.partes(JM, 2, true, 1).get(0);
		Carro c = Montagem.carro(p, POSES[1], Montagem.Acabamento.simples(0, 0, 2, 1, 0), 1);
		assertEquals(2, TipoDeCarro.variantePintura2(c.extras()));
		assertEquals(p.extras(), c.extras() & ((1 << TipoDeCarro.BIT_DA_PINTURA2) - 1));
		// os PNG das variantes: de 1 em diante, sem buraco, até a maior variante que a pintura dá ao papel
		Map<Papel, Integer> maior = new EnumMap<>(Papel.class);
		for (Papel papel : Papel.values()) {
			maior.put(papel, 0);
		}
		for (PinturasDeAviao.Esquema[] lista : new PinturasDeAviao.Esquema[][] {PinturasDeAviao.LOCAIS, PinturasDeAviao.NACIONAIS,
			PinturasDeAviao.INTERNACIONAIS}) {
			for (PinturasDeAviao.Esquema e : lista) {
				for (Papel papel : Papel.values()) {
					int v = PinturasDeAviao.daSecao(e, new int[] {0xD8D6CE, 0x2E4262, 0xA9ABAD}, papel).variante();
					maior.merge(papel, v, Math::max);
				}
			}
		}
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(pngsDaPintura2(t, nome -> Files.exists(TEXTURAS.resolve(nome)), maior.get(papel(t))));
		}
		assertEquals(List.of(), problemas);
		// a prova: a deriva sem o PNG da variante 2 (o buraco), e a nacele pedindo uma variante que não tem
		TipoDeCarro deriva = TipoDeCarro.AVIAO_JM_DERIVA;
		assertFalse(pngsDaPintura2(deriva, nome -> !nome.endsWith("_pintura2_2.png") && Files.exists(TEXTURAS.resolve(nome)), maior.get(Papel.DERIVA))
				.isEmpty(), "a prova do buraco");
		assertFalse(pngsDaPintura2(TipoDeCarro.AVIAO_JM_MOTOR, nome -> Files.exists(TEXTURAS.resolve(nome)), 5).isEmpty(), "a prova da variante que falta");
		// a prova dos bits: a variante 16 não cabe
		assertTrue(TipoDeCarro.variantePintura2(TipoDeCarro.comVariantePintura2(0, 16)) != 16, "a prova dos bits");
	}

	/** Os PNG das variantes da pintura 2 do tipo: de 1 em diante, sem buraco, até 'pede' ou mais, e sem o PNG sem variante. */
	private static List<String> pngsDaPintura2(TipoDeCarro t, java.util.function.Predicate<String> existe, int pede) {
		List<String> p = new ArrayList<>();
		int k = 0;
		while (existe.test(t.nome() + "_pintura2_" + (k + 1) + ".png")) {
			k++;
		}
		for (int depois = k + 2; depois <= 15; depois++) {
			if (existe.test(t.nome() + "_pintura2_" + depois + ".png")) {
				p.add(t + ": um buraco nas variantes (falta a " + (k + 1) + ")");
				break;
			}
		}
		if (k < pede) {
			p.add(t + ": " + k + " variantes da pintura 2, a pintura pede " + pede);
		}
		if (existe.test(t.nome() + "_pintura2.png")) {
			p.add(t + ": a pintura 2 sem variante");
		}
		return p;
	}

	// ============================================================================================ a pose pelos 3 apoios

	/** Os apoios do resultado encostam no chão (a menos de 0,01 bloco) e os outros não entram nele (0,05)? */
	private static List<String> encosta(FamiliaDeAviao f, int n, PoseNosApoios.Resultado r, PoseNosApoios.Chao chao) {
		return encosta(f, n, r, chao, List.of());
	}

	private static List<String> encosta(FamiliaDeAviao f, int n, PoseNosApoios.Resultado r, PoseNosApoios.Chao chao, List<String> ausentes) {
		List<String> p = new ArrayList<>();
		Montagem.Pose pose = r.pose();
		for (FamiliaDeAviao.Apoio a : f.apoios(n)) {
			if (ausentes.contains(a.nome())) {
				continue;
			}
			double[] w = pose.noMundo(a.x(), a.y(), a.z());
			double folga = w[1] - chao.altura(w[0], w[2]);
			if (r.apoios().contains(a.nome()) && Math.abs(folga) > 0.01) {
				p.add(a.nome() + " longe do chão: " + folga);
			}
			if (!r.apoios().contains(a.nome()) && folga < -0.05) {
				p.add(a.nome() + " dentro do chão: " + folga);
			}
		}
		return p;
	}

	@Test
	void aPosePelosTresApoios() {
		PoseNosApoios.Chao plano = (x, z) -> 64;
		for (int n : JM.comprimentos()) {
			// de rodas, no chão plano: reto, na altura do chão
			PoseNosApoios.Resultado r = PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, plano, 100.3, 200.7, 37,
					PoseNosApoios.Faixa.PARADO);
			assertEquals(0, r.pose().inclinacao(), 1e-3, n + ": a inclinação de rodas");
			assertEquals(0, r.pose().rolagem(), 1e-3, n + ": a rolagem de rodas");
			assertEquals(64, r.pose().y(), 1e-6, n + ": a altura de rodas");
			assertTrue(r.naFaixa());
			assertEquals(List.of(), encosta(JM, n, r, plano));
			// de nariz no chão (o trem do nariz quebrado), só com os pontos da família: o radome entraria no chão depois de outros
			// pontos, e a conta troca o apoio pelo mais fundo até nenhum entrar (a nacele no curto e no médio, a barriga do nariz no
			// longo); o nariz desce (a inclinação negativa: + levanta a frente). Com as guardas (o desenho): aPoseComAsGuardasNaoEnterraODesenho
			PoseNosApoios.Resultado nariz = PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
					plano, 10.5, 20.5, 180, PoseNosApoios.Faixa.PARADO);
			assertFalse(nariz.apoios().contains("radome"), n + ": o radome sai dos apoios: " + nariz.apoios());
			assertTrue(nariz.vao() < 0.01 && nariz.folgaDosOutros() >= -PoseNosApoios.FOLGA, n + ": os três encostam e o resto fica fora do chão");
			assertTrue(nariz.pose().inclinacao() < -4 && nariz.naFaixa(), n + ": o nariz desce");
			assertEquals(List.of(), encosta(JM, n, nariz, plano, List.of("roda_nariz")));
			// sem dizer que a roda do nariz falta, a conta volta para a pose de rodas (a roda entraria no chão)
			PoseNosApoios.Resultado semAusentes = PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), null, plano, 10.5, 20.5,
					180, PoseNosApoios.Faixa.PARADO);
			assertTrue(semAusentes.apoios().contains("roda_nariz") && Math.abs(semAusentes.pose().inclinacao()) < 1e-3, n + ": sem os ausentes, de rodas");
			// no chão torto, os três encostam
			PoseNosApoios.Chao torto = (x, z) -> 64 + 0.05 * (x - 100) - 0.08 * (z - 200);
			PoseNosApoios.Resultado t = PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, torto, 100, 200, 121,
					PoseNosApoios.Faixa.PARADO);
			assertTrue(t.vao() < 0.01, n + ": o vão no chão torto " + t.vao());
			assertEquals(List.of(), encosta(JM, n, t, torto));
		}
		// os pontos dados (a metade partida): o corpo fica em cima
		PoseNosApoios.Resultado g = PoseNosApoios.resolverPontos(List.of("a", "b", "c"),
				new double[][] {{-14, 33, 50}, {10, 31, 50}, {0, 30.5, 182}}, new double[] {0, 62, 120}, List.of(), plano, 5, 5, 171,
				PoseNosApoios.Faixa.PARADO);
		assertTrue(g.vao() < 0.01, "o vão dos pontos dados");
		assertTrue(g.pose().noMundo(0, 62, 120)[1] > 64, "o corpo em cima do chão");
		// as faixas: o capotado em volta de 180, o pilonado de nariz para baixo
		assertTrue(PoseNosApoios.Faixa.CAPOTADO.aceita(0, 178) && PoseNosApoios.Faixa.CAPOTADO.aceita(0, -179));
		assertFalse(PoseNosApoios.Faixa.CAPOTADO.aceita(0, 0));
		assertTrue(PoseNosApoios.Faixa.PILONADO.aceita(-60, 5));
		assertFalse(PoseNosApoios.Faixa.PILONADO.aceita(-20, 0));
		// a prova: a pose de rodas com 2 graus de rolagem a mais não encosta
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(JM, 2, List.of("roda_nariz", "principal_e", "principal_d"), null, plano, 0, 0, 0,
				PoseNosApoios.Faixa.PARADO);
		Montagem.Pose p = r.pose();
		PoseNosApoios.Resultado torta = new PoseNosApoios.Resultado(new Montagem.Pose(p.x(), p.y(), p.z(), p.rumo(), p.inclinacao(), p.rolagem() + 2),
				r.apoios(), r.vao(), r.folgaDosOutros(), r.naFaixa());
		assertFalse(encosta(JM, 2, torta, plano).isEmpty(), "a prova dos apoios");
	}

	/** O quanto o desenho pode entrar no chão na pose pelos 3 apoios com as guardas (blocos: as caixas seguem o desenho a ~0,5 px). */
	static final double ENTRA_NO_CHAO = 0.06;

	/**
	 * Uma pose de teste: os 3 apoios, os ausentes, o acabamento (o trem que falta, o quebrado) e o que a pose tem de fazer ('sentido':
	 * o nariz desce, o lado esquerdo desce, o avião desce para a barriga, ou fica de rodas).
	 */
	private record Caso(String nome, List<String> apoios, List<String> ausentes, java.util.function.Function<Montagem.Parte, Montagem.Acabamento> mexer,
			java.util.function.Predicate<Montagem.Pose> sentido) {
	}

	private static java.util.function.Function<Montagem.Parte, Montagem.Acabamento> semTrem(String[] menos, String[] mais) {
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

	/** O avião das partes na pose, e o ponto mais fundo do desenho dele (blocos acima do chão: negativo entra) com o cubo. */
	private static Object[] fundoDoDesenho(List<Montagem.Parte> partes, java.util.function.Function<Montagem.Parte, Montagem.Acabamento> mexer,
			Montagem.Pose pose, PoseNosApoios.Chao chao) {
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
		// a revisão do M4A2a: a pose só conferia os pontos da família, e o desenho entrava no chão (no de nariz no chão, a boca das
		// naceles 0,31 m e as rodas do trem quebrado 0,42 m). Com as guardas (os cantos das caixas de todas as seções, o trem
		// quebrado com caixa), nenhum canto de cubo desenhado (os .bbmodel, o que o CarroRenderer mostra) entra mais que
		// ENTRA_NO_CHAO: de nariz no chão, de barriga (o trem do nariz arrancado, os tocos do principal) e com a perna esquerda
		// quebrada, no chão plano e no torto, nos 3 comprimentos
		List<Caso> casos = List.of(
				new Caso("nariz no chão", List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"),
						semTrem(new String[] {"trem"}, new String[] {"trem_quebrado"}), p -> p.inclinacao() < -2),
				new Caso("de barriga", List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
						semTrem(new String[] {"trem", "trem_e", "trem_d"}, new String[] {"trem_quebrado_e", "trem_quebrado_d"}), p -> p.y() < 64 - 0.3),
				new Caso("a perna esquerda quebrada", List.of("roda_nariz", "principal_d", "nacele_e"), List.of("principal_e"),
						semTrem(new String[] {"trem_e"}, new String[] {"trem_quebrado_e"}), p -> p.rolagem() < -2),
				new Caso("de rodas", List.of("roda_nariz", "principal_e", "principal_d"), List.of(), semTrem(new String[0], new String[0]),
						p -> Math.abs(p.inclinacao()) < 2 && Math.abs(p.rolagem()) < 2));
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.03 * (x - 10) - 0.02 * (z - 20);
		List<String> problemas = new ArrayList<>();
		for (int n : JM.comprimentos()) {
			List<Montagem.Parte> partes = Montagem.partes(JM, n, true, 5);
			for (Caso k : casos) {
				for (PoseNosApoios.Chao chao : List.of(plano, torto)) {
					List<double[]> guardas = PoseNosApoios.guardas(partes, k.mexer());
					PoseNosApoios.Resultado r = PoseNosApoios.resolver(JM, n, k.apoios(), k.ausentes(), null, guardas, chao, 10.5, 20.5, 167,
							PoseNosApoios.Faixa.PARADO);
					Object[] f = fundoDoDesenho(partes, k.mexer(), r.pose(), chao);
					if (chao == plano) {
						System.out.println(String.format(Locale.ROOT, "[apoios] %d tonéis, %s: apoios %s, inclinação %.2f, rolagem %.2f, o desenho a %.3f"
								+ " do chão (%s)", n, k.nome(), r.apoios(), r.pose().inclinacao(), r.pose().rolagem(), (double) f[0], f[1]));
					}
					if ((double) f[0] < -ENTRA_NO_CHAO) {
						problemas.add(n + " tonéis, " + k.nome() + ": " + f[1] + " a " + f[0] + " do chão");
					}
					if (r.vao() > 0.01 || r.folgaDosOutros() < -PoseNosApoios.FOLGA) {
						problemas.add(n + " tonéis, " + k.nome() + ": o vão " + r.vao() + ", a folga dos outros " + r.folgaDosOutros());
					}
					if ((double) f[0] > 0.2) {
						problemas.add(n + " tonéis, " + k.nome() + ": o avião no ar (" + f[0] + ")");
					}
					if (!k.sentido().test(r.pose())) {
						problemas.add(n + " tonéis, " + k.nome() + ": a pose não faz o que o caso pede (apoios " + r.apoios() + ", inclinação "
								+ r.pose().inclinacao() + ", rolagem " + r.pose().rolagem() + ", altura " + r.pose().y() + ")");
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a troca dos pontos dados: o quarto ponto, mais baixo, entra no lugar de um dos três
		PoseNosApoios.Resultado g = PoseNosApoios.resolverPontos(List.of("a", "b", "c"), new double[][] {{-14, 33, 50}, {10, 31, 50}, {0, 30.5, 182}},
				new double[] {0, 62, 120}, List.of(new double[] {0, 20, 120}), plano, 5, 5, 171, PoseNosApoios.Faixa.PARADO);
		assertTrue(g.apoios().contains("caixa 0") && g.folgaDosOutros() >= -PoseNosApoios.FOLGA, "a troca dos pontos dados: " + g.apoios());
		// a prova: sem as guardas (o de antes), a boca das naceles entra no chão no de nariz no chão
		List<Montagem.Parte> partes = Montagem.partes(JM, 2, true, 5);
		Caso nariz = casos.get(0);
		PoseNosApoios.Resultado sem = PoseNosApoios.resolver(JM, 2, nariz.apoios(), nariz.ausentes(), null, List.of(), plano, 10.5, 20.5, 167,
				PoseNosApoios.Faixa.PARADO);
		Object[] f = fundoDoDesenho(partes, nariz.mexer(), sem.pose(), plano);
		System.out.println(String.format(Locale.ROOT, "[apoios] a prova, sem as guardas: o desenho a %.3f do chão (%s)", (double) f[0], f[1]));
		assertTrue((double) f[0] < -ENTRA_NO_CHAO, "a prova das guardas: " + f[0]);
	}

	// ============================================================================================ a caixa com a altura

	@Test
	void aCaixaComAAlturaDeixaACarretaPassarDebaixoDaAsa() {
		Aviao a = montar(2, 1, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		List<CaixaAlta> caixas = CaixaAlta.doAviao(a.secoes());
		assertEquals(a.secoes().size(), caixas.size());
		// a carreta de bagagem (1,6 m de alto) debaixo da asa de fora: passa; debaixo da fuselagem: não
		CaixaAlta carreta = new CaixaAlta(new Trens.Caixa(0.5 - 11, 0.5 + 4, 0, 1, 1.6, 0.8), 64, 65.6);
		CaixaAlta naFuselagem = new CaixaAlta(new Trens.Caixa(0.5, 0.5 - 6, 0, 1, 1.6, 0.8), 64, 65.95);
		assertFalse(CaixaAlta.cruzam(List.of(carreta), caixas, 0.3), "a carreta debaixo da asa");
		assertTrue(CaixaAlta.cruzam(List.of(naFuselagem), caixas, 0.3), "a carreta debaixo da fuselagem");
		// a mesma carreta, no chão, sem a altura (o retângulo só): cruzaria a asa
		boolean noChao = false;
		for (CaixaAlta c : caixas) {
			noChao |= carreta.caixa().cruza(c.caixa(), 0.3);
		}
		assertTrue(noChao, "o retângulo da carreta debaixo da asa cruza o da asa");
		// a prova: a mesma carreta 2,5 blocos mais alta (na altura da asa) encosta nela
		CaixaAlta noAlto = new CaixaAlta(carreta.caixa(), 66.5, 68.1);
		assertTrue(CaixaAlta.cruzam(List.of(noAlto), caixas, 0.3), "a prova da altura");
	}

	// ============================================================================================ a família

	@Test
	void aFamiliaJatoMedioEstaInteira() {
		assertNotNull(JM, "a família jato_medio registrada");
		assertEquals(List.of(1, 2, 3), JM.comprimentos(), "o curto, o médio e o longo");
		assertEquals(List.of(), inteira(JM));
		// a prova: uma família só com o nariz, sem os apoios e com o tonel da ficha no lugar do da montagem
		FamiliaDeAviao torta = new FamiliaDeAviao.Construtor("prova").toneis(TipoDeCarro.AVIAO_JM_TONEL_A)
				.secao(1, Papel.NARIZ, TipoDeCarro.AVIAO_JM_NARIZ, 0, 62, -50, 0, 0, false)
				.secao(1, Papel.TONEL, TipoDeCarro.AVIAO_JM_TONEL_A, 0, 62, -80, 0, 0, true)
				.apoio(1, "roda_nariz", 0, 0, -50).porta(1, -30, 54.4, -50).centro(1, 0, 62, 0).pronta();
		List<String> p = inteira(torta);
		assertTrue(p.size() >= 3, "a prova da família: " + p);
	}

	/** A família tem os apoios, a fuselagem da frente para trás, o lado de cada peça, o tonel da montagem e as plantas das asas? */
	private static List<String> inteira(FamiliaDeAviao f) {
		List<String> p = new ArrayList<>();
		for (int n : f.comprimentos()) {
			Set<String> nomes = new HashSet<>();
			for (FamiliaDeAviao.Apoio ap : f.apoios(n)) {
				nomes.add(ap.nome());
			}
			if (!nomes.containsAll(List.of("roda_nariz", "principal_e", "principal_d", "radome", "barriga_nariz", "nacele_e", "nacele_d", "barriga_cauda",
					"cone_cauda"))) {
				p.add(n + ": os apoios " + nomes);
			}
			double z = -Double.MAX_VALUE;
			for (FamiliaDeAviao.Secao s : f.secoes(n)) {
				if (s.tipo() != null && !s.tipo().aviao()) {
					p.add(s + ": não é um tipo de avião");
				}
				if (s.papel().daFuselagem()) {
					if (s.z() <= z) {
						p.add(n + ": a fuselagem fora da ordem da frente para trás em " + s);
					}
					z = s.z();
				}
				if ((s.papel().espelhada() || s.papel() == Papel.MOTOR) != (s.lado() != 0)) {
					p.add(s + ": o lado");
				}
				if ((s.papel() == Papel.TONEL) != (s.tipo() == null)) {
					p.add(s + ": só o tonel escolhe a variante");
				}
			}
		}
		for (TipoDeCarro t : f.tipos()) {
			if (!t.aviao()) {
				p.add(t + ": não é avião");
			}
		}
		if (f.planta(TipoDeCarro.AVIAO_JM_ASA_INT) == null || f.planta(TipoDeCarro.AVIAO_JM_ASA_EXT) == null) {
			p.add(f.id() + ": sem a planta das asas");
		}
		return p;
	}
}
