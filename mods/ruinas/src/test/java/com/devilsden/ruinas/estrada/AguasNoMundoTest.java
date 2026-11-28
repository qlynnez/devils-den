package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.agua.AguasDoMundo.Aguas;
import com.devilsden.terra.agua.Lagoas;
import com.devilsden.terra.agua.Mar;
import com.devilsden.terra.agua.Rios;
import com.devilsden.terra.vulcao.Vulcoes;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * AS ÁGUAS SECAS NO MUNDO DA SEMENTE DAS RODADAS (a B4 da rota nova, 28/11/2026; o pedido em docs/design/estudos/rota-nova/pedidos/B4.md):
 * as contas do Mar, das Lagoas e dos Rios com os ruídos do jogo refeitos (o AguasDoJogo), na semente 20261003. Diz:
 * <ul>
 * <li>que a conta é a do jogo: os pontos do CSV do /dd biomas da rodada do ANTES da B4 (o mundo teste_rn_b4, 32 × 32 km a cada 64 blocos)
 * batem com a conta refeita até a quantização do Climate (10⁻⁴);</li>
 * <li>a fração da área em cada faixa da continentalidade, a largura da costa, da plataforma e do talude (o gradiente) e a dos vales;</li>
 * <li>quantos povoados e quantas rodovias caem no mar em cada limite das fotos da P21, no miolo das lagoas e no corredor dos rios, pela
 * mesma entrada do jogo (o AguasDoJogo.povoadosDoJogo: o mundo da J2 entra sozinho), e se as origens fixas dos roteiros caem neles.</li>
 * </ul>
 * Nada daqui muda o mundo de hoje: ninguém lê as contas novas (a 8.1b põe o mar e o miolo das lagoas no 'proibido' do mundo novo). As
 * contas impressas vão para o doc 06 (as águas secas).
 */
class AguasNoMundoTest {
	static final long SEMENTE = 20261003L;
	/** A área do censo: a do /dd povoados 16384 da rodada (32 × 32 km em volta da origem). */
	static final int RAIO_DO_CENSO = 16384;
	/** A origem principal das rodadas: a metrópole de (−2720, −4573) (doc 05). */
	static final int[] ORIGEM_PRINCIPAL = {-2720, -4573};

	static AguasDoJogo.Ruidos ruidos;
	static Povoados povoados;

	@BeforeAll
	static void oMundo() throws IOException {
		ruidos = AguasDoJogo.daSemente(SEMENTE);
		povoados = AguasDoJogo.povoadosDoJogo(ruidos.salDosVulcoes());
	}

	// ============================================================================================== a conta é a do jogo

	@Test
	void aContaEADoJogo() throws IOException {
		int n = 0;
		double maiorC = 0;
		double maiorW = 0;
		try (BufferedReader r = new BufferedReader(new InputStreamReader(
				Objects.requireNonNull(AguasNoMundoTest.class.getResourceAsStream("/agua/clima-do-jogo-20261003.csv")), StandardCharsets.UTF_8))) {
			String linha = r.readLine();
			assertEquals("x,z,c,w", linha, "o cabeçalho do recorte do CSV do jogo");
			while ((linha = r.readLine()) != null) {
				String[] p = linha.split(",");
				int x = Integer.parseInt(p[0]);
				int z = Integer.parseInt(p[1]);
				double c = ruidos.continentalidade().em(x, z);
				double w = ruidos.estranheza().em(x, z);
				maiorC = Math.max(maiorC, Math.abs(c - Double.parseDouble(p[2])));
				maiorW = Math.max(maiorW, Math.abs(w - Double.parseDouble(p[3])));
				n++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a conta refeita contra o jogo (o /dd biomas do teste_rn_b4): %d pontos, a maior diferença da "
				+ "continentalidade %.2e e da estranheza %.2e (a quantização do Climate é 10⁻⁴)%n", n, maiorC, maiorW);
		assertTrue(n >= 300, "o recorte tem " + n + " pontos");
		assertTrue(maiorC <= 1.2e-4, "a continentalidade refeita difere do jogo em " + maiorC);
		assertTrue(maiorW <= 1.2e-4, "a estranheza refeita difere do jogo em " + maiorW);
	}

	/** O CORTE e a RAMPA da máscara na rodada do DEPOIS (o perfis.csv saiu do commit 2453e5cb, antes da calibração de hoje). */
	static final double CORTE_DO_DEPOIS = 0.0;
	static final double RAMPA_DO_DEPOIS = 0.25;

	/**
	 * A MÁSCARA DOS RIOS E AS LAGOAS SÃO AS DO JOGO (a revisão da B4, 28/11/2026). (1) Os 458 pontos do /dd aguas perfis do DEPOIS com a força
	 * entre 0 e 1 (perfis-do-jogo-20261003.csv): a máscara crua do jogo é CORTE + força × RAMPA daquela rodada, e a força veio com 3 casas
	 * (o arredondamento: 0,0005 × 0,25 = 1,25·10⁻⁴); a continentalidade e os picos e vales, com 4 casas. (2) O censo do /dd aguas mapa do
	 * CONTROLE (aguas-do-jogo-20261003.json: 32 × 32 km em volta de (0, 0), a cada 32): as lagoas e o mar de cada limite e os povoados
	 * com o centro no mar (os discos, só no mapa de hoje: a J2 os aumenta).
	 */
	@Test
	void aMascaraEAsLagoasSaoAsDoJogo() throws IOException {
		Rios rios = ruidos.aguas(Mar.LIMITE).rios();
		int n = 0;
		double maiorC = 0;
		double maiorPv = 0;
		double maiorMascara = 0;
		try (BufferedReader r = new BufferedReader(new InputStreamReader(
				Objects.requireNonNull(AguasNoMundoTest.class.getResourceAsStream("/agua/perfis-do-jogo-20261003.csv")), StandardCharsets.UTF_8))) {
			assertEquals("x,z,c,pv,forca", r.readLine(), "o cabeçalho do recorte dos perfis do jogo");
			String linha;
			while ((linha = r.readLine()) != null) {
				String[] p = linha.split(",");
				int x = Integer.parseInt(p[0]);
				int z = Integer.parseInt(p[1]);
				maiorC = Math.max(maiorC, Math.abs(rios.mar().continentalidade(x, z) - Double.parseDouble(p[2])));
				maiorPv = Math.max(maiorPv, Math.abs(rios.picosEVales(x, z) - Double.parseDouble(p[3])));
				maiorMascara = Math.max(maiorMascara, Math.abs(rios.mascara(x, z) - (CORTE_DO_DEPOIS + Double.parseDouble(p[4]) * RAMPA_DO_DEPOIS)));
				n++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os perfis do jogo (o DEPOIS, %d pontos com a força entre 0 e 1): a maior diferença da continentalidade "
				+ "%.2e, dos picos e vales %.2e e da máscara crua %.2e%n", n, maiorC, maiorPv, maiorMascara);
		assertTrue(n >= 400, "o recorte dos perfis tem " + n + " pontos");
		assertTrue(maiorC <= 1e-4, "a continentalidade refeita difere do jogo em " + maiorC);
		assertTrue(maiorPv <= 1e-4, "os picos e vales refeitos diferem do jogo em " + maiorPv);
		assertTrue(maiorMascara <= 1.3e-4, "a máscara dos rios refeita difere do jogo em " + maiorMascara);

		JsonObject jogo;
		try (InputStream in = Objects.requireNonNull(AguasNoMundoTest.class.getResourceAsStream("/agua/aguas-do-jogo-20261003.json"))) {
			jogo = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
		}
		int raio = jogo.get("raio_blocos").getAsInt();
		int passo = jogo.get("passo_blocos").getAsInt();
		int lado = 2 * raio / passo;
		// o MapaAguas guarda a continentalidade em float (a mesma conta aqui, para o mesmo mar na beira do limite)
		float[] c = new float[lado * lado];
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				c[j * lado + i] = (float) ruidos.continentalidade().em((-raio + i * passo) & ~3, (-raio + j * passo) & ~3);
			}
		}
		boolean deHoje = AguasDoJogo.qualMapa().startsWith("o de hoje");
		List<Povoado> todos = censo(raio);
		for (JsonElement e : jogo.getAsJsonArray("por_limite")) {
			JsonObject l = e.getAsJsonObject();
			double limite = l.get("limite").getAsDouble();
			Aguas a = ruidos.aguas(limite);
			int lagoas = a.lagoas().perto(-raio, -raio, raio, raio).size();
			long mar = 0;
			for (float v : c) {
				mar += v < limite ? 1 : 0;
			}
			double marPct = Math.round(1000.0 * mar / c.length) / 10.0;
			System.out.printf(Locale.ROOT, "[medida] o censo do jogo (o CONTROLE) com o mar abaixo de %.2f: as lagoas %d (o jogo %d), o mar %.1f%% (o jogo %.1f%%)%n",
					limite, lagoas, l.get("lagoas").getAsInt(), marPct, l.get("mar_pct").getAsDouble());
			assertEquals(l.get("lagoas").getAsInt(), lagoas, "as lagoas do censo com o mar abaixo de " + limite);
			assertEquals(l.get("mar_pct").getAsDouble(), marPct, 1e-9, "o mar do censo abaixo de " + limite);
			for (Map.Entry<String, JsonElement> t : l.getAsJsonObject("povoados_no_mar").entrySet()) {
				Tipo tipo = Tipo.valueOf(t.getKey());
				long centro = 0;
				long disco = 0;
				for (Povoado p : todos) {
					if (p.tipo() == tipo) {
						centro += a.mar().noMar(p.x(), p.z()) ? 1 : 0;
						disco += noDisco(p, a.mar()::noMar) ? 1 : 0;
					}
				}
				assertEquals(t.getValue().getAsJsonObject().get("centro_no_mar").getAsLong(), centro, tipo + " com o centro no mar abaixo de " + limite);
				if (deHoje) {
					assertEquals(t.getValue().getAsJsonObject().get("disco_no_mar").getAsLong(), disco, tipo + " com o disco no mar abaixo de " + limite);
				}
			}
		}
	}

	/** Os povoados com o centro no quadrado [−r, r]² (as vilas, as metrópoles e as ruínas), como o /dd aguas mapa. */
	static List<Povoado> censo(int r) {
		List<Povoado> todos = new ArrayList<>();
		for (int cx = Math.floorDiv(-r, Povoados.CELULA_VILA); cx <= Math.floorDiv(r, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(-r, Povoados.CELULA_VILA); cz <= Math.floorDiv(r, Povoados.CELULA_VILA); cz++) {
				Povoado p = povoados.noDaCelula(cx, cz);
				if (p != null && dentro(p.x(), p.z(), r)) {
					todos.add(p);
				}
			}
		}
		for (int cx = Math.floorDiv(-r, Povoados.CELULA_RUINA); cx <= Math.floorDiv(r, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(-r, Povoados.CELULA_RUINA); cz <= Math.floorDiv(r, Povoados.CELULA_RUINA); cz++) {
				Povoado p = povoados.ruinaDaCelula(cx, cz);
				if (p != null && dentro(p.x(), p.z(), r)) {
					todos.add(p);
				}
			}
		}
		return todos;
	}

	// ============================================================================================== as faixas e os gradientes

	/** As faixas da continentalidade do jogo (a Minecraft Wiki) e o LIMITE_LEITO de hoje (o lab/gera_terra.py). */
	static final double[] FAIXAS = {-0.455, -0.36, -0.30, -0.19, -0.11, -0.046};

	@Test
	void asFaixasEOGradienteDaCosta() {
		int passo = 64;
		int lado = 2 * RAIO_DO_CENSO / passo;
		long[] abaixo = new long[FAIXAS.length];
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				double c = ruidos.continentalidade().em(-RAIO_DO_CENSO + i * passo, -RAIO_DO_CENSO + j * passo);
				for (int k = 0; k < FAIXAS.length; k++) {
					if (c < FAIXAS[k]) {
						abaixo[k]++;
					}
				}
			}
		}
		StringBuilder sb = new StringBuilder();
		for (int k = 0; k < FAIXAS.length; k++) {
			sb.append(String.format(Locale.ROOT, " abaixo de %.3f: %.1f%%;", FAIXAS[k], 100.0 * abaixo[k] / ((long) lado * lado)));
		}
		System.out.println("[medida] a continentalidade em 32 × 32 km (a cada 64):" + sb);
		// o gradiente: a largura em blocos de cada faixa da costa, Δc / |∇c|, nos pontos do mapa dentro dela (∇ por diferenças de ±16)
		double[][] faixas = {{-0.19, -0.11}, {-0.30, -0.19}, {-0.36, -0.30}};
		String[] nomes = {"a costa (−0,19 a −0,11)", "a plataforma (−0,30 a −0,19)", "o talude (−0,36 a −0,30)"};
		for (int f = 0; f < faixas.length; f++) {
			List<Double> larguras = new ArrayList<>();
			for (int j = 0; j < lado && larguras.size() < 4000; j += 3) {
				for (int i = 0; i < lado && larguras.size() < 4000; i += 3) {
					int x = -RAIO_DO_CENSO + i * passo;
					int z = -RAIO_DO_CENSO + j * passo;
					double c = ruidos.continentalidade().em(x, z);
					if (c >= faixas[f][0] && c < faixas[f][1]) {
						double gx = (ruidos.continentalidade().em(x + 16, z) - ruidos.continentalidade().em(x - 16, z)) / 32;
						double gz = (ruidos.continentalidade().em(x, z + 16) - ruidos.continentalidade().em(x, z - 16)) / 32;
						larguras.add((faixas[f][1] - faixas[f][0]) / Math.max(1e-9, Math.hypot(gx, gz)));
					}
				}
			}
			double[] l = larguras.stream().mapToDouble(Double::doubleValue).sorted().toArray();
			System.out.printf(Locale.ROOT, "[medida] a largura de %s: a mediana %.0f blocos (o 10º percentil %.0f, o 90º %.0f; %d pontos)%n",
					nomes[f], quantil(l, 0.5), quantil(l, 0.1), quantil(l, 0.9), l.length);
			assertTrue(l.length > 100, "poucos pontos em " + nomes[f]);
		}
	}

	// ============================================================================================== os vales e os rios

	@Test
	void osValesEOsRios() {
		int passo = 4;
		int lado = 1536;    // 6 × 6 km em volta da origem
		int x0 = -lado * passo / 2;
		int z0 = -lado * passo / 2;
		Rios rios = ruidos.aguas(Mar.LIMITE).rios();
		double[] pv = new double[lado * lado];
		double[] forca = new double[lado * lado];
		long varzea = 0;
		long corredor = 0;
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				int x = x0 + i * passo;
				int z = z0 + j * passo;
				pv[j * lado + i] = rios.picosEVales(x, z);
				if (pv[j * lado + i] < Rios.VARZEA) {
					varzea++;
					forca[j * lado + i] = rios.forca(x, z);
					if (forca[j * lado + i] > 0) {
						corredor++;
					}
				}
			}
		}
		double area = (double) lado * lado;
		// a máscara crua nos vales (para calibrar o CORTE: a fração do vale que vira rio)
		double[] crua = new double[(int) varzea];
		int q = 0;
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				if (pv[j * lado + i] < Rios.VARZEA) {
					crua[q++] = rios.mascara(x0 + i * passo, z0 + j * passo);
				}
			}
		}
		Arrays.sort(crua);
		System.out.printf(Locale.ROOT, "[medida] a máscara crua nos vales: o 30º percentil %.3f, o 50º %.3f, o 60º %.3f, o 70º %.3f, o 80º %.3f (o CORTE "
				+ "%.2f)%n", quantil(crua, 0.3), quantil(crua, 0.5), quantil(crua, 0.6), quantil(crua, 0.7), quantil(crua, 0.8), Rios.CORTE);
		System.out.printf(Locale.ROOT, "[medida] os vales em 6 × 6 km (a cada 4): o PV abaixo de −0,75 (a várzea, o vale do jogo) em %.1f%% da área; com "
				+ "a máscara dos rios (o corredor), %.1f%% da área e %.0f%% do vale%n", 100 * varzea / area, 100 * corredor / area,
				varzea == 0 ? 0 : 100.0 * corredor / varzea);
		for (double limite : new double[] {Rios.VARZEA, Rios.MARGEM, Rios.CANAL}) {
			double[] w = larguras(pv, lado, limite);
			System.out.printf(Locale.ROOT, "[medida] a largura do vale com o PV abaixo de %.2f: a mediana %.0f blocos, o 90º percentil %.0f (o menor dos "
					+ "dois cortes, a linha e a coluna, em %d pontos)%n", limite, quantil(w, 0.5) * passo, quantil(w, 0.9) * passo, w.length);
		}
		// os cruzamentos de uma reta: quantas vezes uma linha reta entra num vale e num corredor, por km
		long entradasNoVale = 0;
		long entradasNoRio = 0;
		for (int j = 0; j < lado; j += 16) {
			boolean noVale = false;
			boolean noRio = false;
			for (int i = 0; i < lado; i++) {
				boolean v = pv[j * lado + i] < Rios.VARZEA;
				boolean r = v && forca[j * lado + i] > 0;
				entradasNoVale += v && !noVale ? 1 : 0;
				entradasNoRio += r && !noRio ? 1 : 0;
				noVale = v;
				noRio = r;
			}
		}
		double km = (lado / 16.0) * lado * passo / 1000.0;
		System.out.printf(Locale.ROOT, "[medida] numa reta: um vale a cada %.0f blocos e um rio (o corredor) a cada %.0f blocos (%.0f km de retas)%n",
				km * 1000 / Math.max(1, entradasNoVale), km * 1000 / Math.max(1, entradasNoRio), km);
		assertTrue(varzea > 0, "nenhum vale na área");
		assertTrue(corredor > 0 && corredor < varzea, "a máscara não corta nada ou corta tudo: " + corredor + " de " + varzea);
	}

	/** Em cada ponto abaixo do limite, o menor dos dois cortes (o trecho da linha e o da coluna), em passos. */
	static double[] larguras(double[] v, int lado, double limite) {
		int[] linha = new int[v.length];
		int[] coluna = new int[v.length];
		for (int j = 0; j < lado; j++) {
			int i = 0;
			while (i < lado) {
				if (v[j * lado + i] >= limite) {
					i++;
					continue;
				}
				int f = i;
				while (f < lado && v[j * lado + f] < limite) {
					f++;
				}
				for (int k = i; k < f; k++) {
					linha[j * lado + k] = f - i;
				}
				i = f;
			}
		}
		for (int i = 0; i < lado; i++) {
			int j = 0;
			while (j < lado) {
				if (v[j * lado + i] >= limite) {
					j++;
					continue;
				}
				int f = j;
				while (f < lado && v[f * lado + i] < limite) {
					f++;
				}
				for (int k = j; k < f; k++) {
					coluna[k * lado + i] = f - j;
				}
				j = f;
			}
		}
		List<Double> w = new ArrayList<>();
		for (int k = 0; k < v.length; k++) {
			if (v[k] < limite) {
				w.add((double) Math.min(linha[k], coluna[k]));
			}
		}
		return w.stream().mapToDouble(Double::doubleValue).sorted().toArray();
	}

	// ============================================================================================== os povoados e as rodovias

	@Test
	void osPovoadosNoMar() {
		int r = RAIO_DO_CENSO;
		List<Povoado> todos = new ArrayList<>();
		for (int cx = Math.floorDiv(-r, Povoados.CELULA_VILA); cx <= Math.floorDiv(r, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(-r, Povoados.CELULA_VILA); cz <= Math.floorDiv(r, Povoados.CELULA_VILA); cz++) {
				Povoado p = povoados.noDaCelula(cx, cz);
				if (p != null && dentro(p.x(), p.z(), r)) {
					todos.add(p);
				}
			}
		}
		for (int cx = Math.floorDiv(-r, Povoados.CELULA_RUINA); cx <= Math.floorDiv(r, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(-r, Povoados.CELULA_RUINA); cz <= Math.floorDiv(r, Povoados.CELULA_RUINA); cz++) {
				Povoado p = povoados.ruinaDaCelula(cx, cz);
				if (p != null && dentro(p.x(), p.z(), r)) {
					todos.add(p);
				}
			}
		}
		List<Trecho> trechos = povoados.trechosPerto(-r, -r, r, r, 0);
		Map<Tipo, Long> porTipo = new TreeMap<>();
		todos.forEach(p -> porTipo.merge(p.tipo(), 1L, Long::sum));
		System.out.printf(Locale.ROOT, "[medida] o censo de 32 × 32 km na semente 20261003, pelo mapa %s: %s e %d rodovias%n",
				AguasDoJogo.qualMapa(), porTipo, trechos.size());
		for (double limite : Mar.LIMITES_DAS_FOTOS) {
			Aguas a = ruidos.aguas(limite);
			Map<Tipo, long[]> conta = new TreeMap<>();
			for (Povoado p : todos) {
				long[] c = conta.computeIfAbsent(p.tipo(), t -> new long[4]);
				c[0] += a.mar().noMar(p.x(), p.z()) ? 1 : 0;
				c[1] += noDisco(p, a.mar()::noMar) ? 1 : 0;
				c[2] += noDisco(p, a.lagoas()::noMiolo) ? 1 : 0;
				c[3] += noDisco(p, a.rios()::noCorredor) ? 1 : 0;
			}
			int rodoviasNoMar = 0;
			int rodoviasNoMiolo = 0;
			double metrosNoMar = 0;
			double metros = 0;
			long cruzamentosDeRio = 0;
			for (Trecho t : trechos) {
				boolean mar = false;
				boolean miolo = false;
				boolean noRio = false;
				for (int i = 0; i < t.xs().length; i++) {
					int x = (int) Math.floor(t.xs()[i]);
					int z = (int) Math.floor(t.zs()[i]);
					boolean m = a.mar().noMar(x, z);
					mar |= m;
					miolo |= a.lagoas().noMiolo(x, z);
					boolean rio = a.rios().noCorredor(x, z);
					cruzamentosDeRio += rio && !noRio ? 1 : 0;
					noRio = rio;
					if (i > 0) {
						double ds = t.s()[i] - t.s()[i - 1];
						metros += ds;
						metrosNoMar += m ? ds : 0;
					}
				}
				rodoviasNoMar += mar ? 1 : 0;
				rodoviasNoMiolo += miolo ? 1 : 0;
			}
			StringBuilder sb = new StringBuilder();
			conta.forEach((tipo, c) -> sb.append(String.format(Locale.ROOT, " %s: %d de %d com o centro no mar, %d com o disco no mar, %d no miolo de "
					+ "uma lagoa, %d no corredor de um rio;", tipo, c[0], porTipo.get(tipo), c[1], c[2], c[3])));
			Povoado daOrigem = povoados.metropolePerto(ORIGEM_PRINCIPAL[0], ORIGEM_PRINCIPAL[1]);
			System.out.printf(Locale.ROOT, "[medida] a metrópole das rodadas (%d, %d), de raio %d: o centro %s, o disco %s no mar abaixo de %.2f%n",
					daOrigem.x(), daOrigem.z(), daOrigem.raio(), a.mar().noMar(daOrigem.x(), daOrigem.z()) ? "NO MAR" : "em terra",
					noDisco(daOrigem, a.mar()::noMar) ? "encosta" : "não encosta", limite);
			System.out.printf(Locale.ROOT, "[medida] o mar abaixo de %.2f:%s as rodovias: %d de %d cruzam o mar (%.1f de %.1f km no mar), %d cruzam o "
					+ "miolo de uma lagoa, um rio a cada %.1f km de rodovia%n", limite, sb, rodoviasNoMar, trechos.size(), metrosNoMar / 1000,
					metros / 1000, rodoviasNoMiolo, metros / 1000 / Math.max(1, cruzamentosDeRio));
		}
		assertFalse(todos.isEmpty(), "nenhum povoado no censo");
	}

	/** O disco do povoado (o centro, o anel do meio e a borda, a cada 1/16 de volta) encosta no lugar? */
	static boolean noDisco(Povoado p, java.util.function.BiPredicate<Integer, Integer> lugar) {
		if (lugar.test(p.x(), p.z())) {
			return true;
		}
		for (double f : new double[] {0.5, 1.0}) {
			for (int k = 0; k < 16; k++) {
				double ang = 2 * Math.PI * k / 16;
				if (lugar.test((int) Math.floor(p.x() + f * p.raio() * Math.cos(ang)), (int) Math.floor(p.z() + f * p.raio() * Math.sin(ang)))) {
					return true;
				}
			}
		}
		return false;
	}

	static boolean dentro(int x, int z, int r) {
		return x >= -r && x <= r && z >= -r && z <= r;
	}

	// ============================================================================================== as origens dos roteiros

	static final Pattern MUNDO = Pattern.compile("^mundo\\s+\\S+\\s+(-?\\d+)");
	static final Pattern IR = Pattern.compile("^comando\\s+dd\\s+ir\\s+(-?\\d+)\\s+(-?\\d+)\\b");
	static final Pattern TP = Pattern.compile("^comando\\s+tp\\s+@s\\s+(-?\\d+)\\s+-?\\d+\\s+(-?\\d+)\\b");

	@Test
	void asOrigensDosRoteiros() throws IOException {
		// as origens fixas (o "dd ir x z" e o "tp @s x y z") dos roteiros da semente 20261003, com os roteiros de cada uma
		Map<String, List<String>> origens = new TreeMap<>();
		try (Stream<Path> arquivos = Files.list(Path.of("../dev/roteiros"))) {
			for (Path arq : arquivos.filter(f -> f.toString().endsWith(".txt")).sorted().toList()) {
				List<String> linhas = Files.readAllLines(arq, StandardCharsets.UTF_8);
				boolean daSemente = linhas.stream().map(MUNDO::matcher).anyMatch(m -> m.find() && Long.parseLong(m.group(1)) == SEMENTE);
				if (!daSemente) {
					continue;
				}
				for (String l : linhas) {
					for (Pattern p : new Pattern[] {IR, TP}) {
						Matcher m = p.matcher(l.trim());
						if (m.find()) {
							String nome = arq.getFileName().toString().replace(".txt", "");
							List<String> de = origens.computeIfAbsent(m.group(1) + "," + m.group(2), k -> new ArrayList<>());
							if (!de.contains(nome)) {
								de.add(nome);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d origens fixas nos roteiros da semente 20261003%n", origens.size());
		for (double limite : Mar.LIMITES_DAS_FOTOS) {
			Aguas a = ruidos.aguas(limite);
			List<String> noMar = new ArrayList<>();
			List<String> naLagoa = new ArrayList<>();
			for (Map.Entry<String, List<String>> o : origens.entrySet()) {
				String[] xz = o.getKey().split(",");
				int x = Integer.parseInt(xz[0]);
				int z = Integer.parseInt(xz[1]);
				String rotulo = String.format(Locale.ROOT, "(%d, %d) c=%.3f [%d roteiros: %s]", x, z, a.mar().continentalidade(x, z), o.getValue().size(),
						String.join(" ", o.getValue().subList(0, Math.min(3, o.getValue().size()))));
				if (a.mar().noMar(x, z)) {
					noMar.add(rotulo);
				}
				if (a.lagoas().noMiolo(x, z)) {
					naLagoa.add(rotulo);
				}
			}
			System.out.printf(Locale.ROOT, "[medida] o mar abaixo de %.2f: %d origens no mar%s; %d no miolo de uma lagoa%s%n", limite, noMar.size(),
					noMar.isEmpty() ? "" : " " + noMar, naLagoa.size(), naLagoa.isEmpty() ? "" : " " + naLagoa);
			System.out.printf(Locale.ROOT, "[medida] a origem principal (%d, %d): a continentalidade %.4f, %s no mar abaixo de %.2f%n", ORIGEM_PRINCIPAL[0],
					ORIGEM_PRINCIPAL[1], a.mar().continentalidade(ORIGEM_PRINCIPAL[0], ORIGEM_PRINCIPAL[1]),
					a.mar().noMar(ORIGEM_PRINCIPAL[0], ORIGEM_PRINCIPAL[1]) ? "CAI" : "não cai", limite);
		}
		assertTrue(origens.containsKey(ORIGEM_PRINCIPAL[0] + "," + ORIGEM_PRINCIPAL[1]), "a origem principal sumiu dos roteiros");
	}

	// ============================================================================================== as lagoas

	@Test
	void asLagoasNoMundo() {
		int r = 32768;  // 64 × 64 km
		Aguas a = ruidos.aguas(Mar.LIMITE);
		List<Lagoas.Lagoa> lagoas = a.lagoas().perto(-r, -r, r, r);
		lagoas.removeIf(l -> !dentro(l.x(), l.z(), r));
		int celulas = 0;
		int sorteadas = 0;
		for (int cx = Math.floorDiv(-r, Lagoas.CELULA); cx < Math.floorDiv(r, Lagoas.CELULA); cx++) {
			for (int cz = Math.floorDiv(-r, Lagoas.CELULA); cz < Math.floorDiv(r, Lagoas.CELULA); cz++) {
				celulas++;
			}
		}
		for (Lagoas.Lagoa l : lagoas) {
			sorteadas++;
			assertFalse(a.mar().noMar(l.x(), l.z()), "a lagoa de " + l + " no mar");
			assertFalse(Vulcoes.naRegiao(ruidos.salDosVulcoes(), l.x(), l.z()), "a lagoa de " + l + " no vulcão");
			for (int k = 0; k < 32; k++) {
				double ang = 2 * Math.PI * k / 32;
				int x = (int) Math.floor(l.x() + l.raioNaDirecao(ang) * Math.cos(ang));
				int z = (int) Math.floor(l.z() + l.raioNaDirecao(ang) * Math.sin(ang));
				assertFalse(a.mar().noMar(x, z), "a borda da lagoa de " + l + " no mar");
				assertFalse(Vulcoes.naRegiao(ruidos.salDosVulcoes(), x, z), "a borda da lagoa de " + l + " no vulcão");
			}
		}
		double[] raios = lagoas.stream().mapToDouble(Lagoas.Lagoa::raio).sorted().toArray();
		double km2 = (2.0 * r) * (2.0 * r) / 1e6;
		System.out.printf(Locale.ROOT, "[medida] as lagoas em 64 × 64 km (o mar abaixo de %.2f): %d em %d quadrados (%.0f%%), uma a cada %.1f km²; o "
				+ "raio de %.0f a %.0f (a mediana %.0f)%n", Mar.LIMITE, sorteadas, celulas, 100.0 * sorteadas / celulas, km2 / Math.max(1, sorteadas),
				raios.length == 0 ? 0 : raios[0], raios.length == 0 ? 0 : raios[raios.length - 1], quantil(raios, 0.5));
		assertTrue(sorteadas > 0, "nenhuma lagoa em 64 × 64 km");
	}

	static double quantil(double[] ordenado, double q) {
		if (ordenado.length == 0) {
			return Double.NaN;
		}
		return ordenado[Math.min(ordenado.length - 1, (int) Math.floor(q * ordenado.length))];
	}
}
