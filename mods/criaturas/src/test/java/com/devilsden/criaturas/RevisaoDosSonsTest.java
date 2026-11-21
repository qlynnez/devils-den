package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;
import com.devilsden.criaturas.som.VozDaCriatura;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/**
 * OS CONSERTOS DA REVISÃO INDEPENDENTE DA ALPHA nos sons da criatura (o integrador, 21/11/2026: o pacote {@code aa-consertos/V6.md}; os 4
 * achados que os céticos confirmaram). Cada teste falha no código de antes e passa no conserto:
 * <ol>
 * <li>a silenciosa não soa no abrigo (o roer, o arranhar, a porta, a terra) a 8 blocos ou mais;</li>
 * <li>com o Sound Physics Remastered (a referência em M/2: o ganho 2·(1 − d/M)), o nível que sai segue a curva da V6;</li>
 * <li>o doc 23 diz o estado do portão da licença que a lista dá;</li>
 * <li>a lista-v6 diz as camadas e os pedaços do código.</li>
 * </ol>
 */
class RevisaoDosSonsTest {
	static final Path LISTA_DO_LAB = Paths.get("..", "..", "lab", "criaturas", "sons_da_criatura.json");
	static final Path DOC_23 = Paths.get("..", "..", "docs", "arquitetura", "23-o-som.md");
	static final Path LISTA_V6 = Paths.get("..", "..", "docs", "design", "estudos", "alpha-jogavel", "lista-v6.md");

	// ---------------------------------------------------------------- 1. a silenciosa no abrigo

	@Test
	void aSilenciosaNaoSoaNoAbrigoA8BlocosOuMais() {
		// a silenciosa: só quem está a menos de 8 blocos (a regra do dono: "a rara que não faz som até chegar perto")
		assertTrue(VozDaCriatura.ouveNoMundo(true, 7.99), "a silenciosa a 7,99 blocos");
		assertFalse(VozDaCriatura.ouveNoMundo(true, 8.0), "a silenciosa a 8 blocos: nada");
		assertFalse(VozDaCriatura.ouveNoMundo(true, 12.0), "a silenciosa roendo, o jogador a 12 blocos: nada");
		assertFalse(VozDaCriatura.ouveNoMundo(true, 15.9), "a silenciosa a 15,9 blocos: nada");
		// as outras: o alcance de sempre (o do evento do jogo com o volume ≤ 1, 16 blocos)
		assertTrue(VozDaCriatura.ouveNoMundo(false, 12.0));
		assertTrue(VozDaCriatura.ouveNoMundo(false, 15.99));
		assertFalse(VozDaCriatura.ouveNoMundo(false, 16.0));
	}

	/**
	 * O som do abrigo sabe QUEM o faz (a 2ª onda, o N6: a mais perto decidia pelas outras; a 3ª onda, o D5 e o D6, 21/11/2026: a geometria
	 * que veio no lugar, a esfera de 3 blocos e a regra de todas a até 64 do destino, deixava a silenciosa de fora na borda da brecha de cima
	 * e com uma comum se enterrando perto). O contrato passa a criatura em todo som que é dela, e o tocador decide por ela, sem olhar em volta.
	 * Os GameTests provam o caminho no jogo: a borda e a terra na {@code GameTestsV4Abrigo}, a mesma porta na {@code GameTestsV6}.
	 */
	@Test
	void oSomDoAbrigoSabeQuemOFaz() {
		for (String nome : java.util.List.of("roer", "arranhar", "bater", "rangido", "terra", "cavar")) {
			java.lang.reflect.Method m = java.util.Arrays.stream(com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo.Tocador.class.getMethods())
					.filter(x -> x.getName().equals(nome)).findFirst().orElseThrow();
			assertTrue(java.util.Arrays.asList(m.getParameterTypes()).contains(com.devilsden.criaturas.entidade.CriaturaDoVirus.class),
					"o " + nome + " do abrigo não recebe a criatura que o faz: " + m);
		}
		for (String nome : java.util.List.of("apagar", "lenha")) {
			java.lang.reflect.Method m = java.util.Arrays.stream(com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo.Tocador.class.getMethods())
					.filter(x -> x.getName().equals(nome)).findFirst().orElseThrow();
			assertFalse(java.util.Arrays.asList(m.getParameterTypes()).contains(com.devilsden.criaturas.entidade.CriaturaDoVirus.class),
					"a fogueira (o " + nome + ") não é dela: " + m);
		}
	}

	// ---------------------------------------------------------------- 2. o Sound Physics Remastered

	/**
	 * O nível que sai com o Sound Physics 1.5.1: o fator da distância com a referência em M'/2 (o SourceMixin), M' = M / o fator, 2·(1 − d/M')
	 * (acima de 1 antes de M'/2), vezes o volume; o AL_MAX_GAIN (1) corta o produto (o modelo linear do jogo é o sem trava). Medido no WAV do
	 * jogo em 21/11/2026: com a trava no fator sozinho, o nível saía +2,5 dB a 8, 16 e 32 blocos.
	 */
	static double saiComOSoundPhysics(double volume, double d, int atenuacao, double fator) {
		double m = atenuacao / fator;
		return Math.max(0.0, Math.min(1.0, volume * 2.0 * (1.0 - d / m)));
	}

	@Test
	void comOSoundPhysicsONivelSegueACurva() {
		try {
			for (double fator : new double[] {1.0, 2.0}) {
				VozDaCriatura.usarSoundPhysics(true, fator);
				int casos = 0;
				for (int m : new int[] {16, 24, 48, 96}) {
					for (double d = 1.0; d <= 0.9 * m / fator; d += 0.25) {
						double sai = saiComOSoundPhysics(VozDaCriatura.volume(d, m), d, m, fator);
						double dB = 20 * Math.log10(sai / VozDaCriatura.alvo(d));
						// nunca acima da curva; abaixo só onde o volume já é 1 (o fim do alcance)
						assertTrue(dB <= 0.5, String.format(Locale.ROOT, "o fator %.1f, M %d, a %.2f blocos: %+.1f dB acima da curva", fator, m, d, dB));
						if (VozDaCriatura.volume(d, m) < 0.999F) {
							assertTrue(Math.abs(dB) <= 0.5, String.format(Locale.ROOT, "M %d, a %.2f blocos: %+.1f dB da curva", m, d, dB));
							casos++;
						}
					}
				}
				// com o alcance curto (o fator 2 no passo: M' = 8) o volume já é 1 e o nível fica abaixo da curva; nos outros, a curva
				assertTrue(casos > 100, "poucos casos conferidos com o fator " + fator + ": " + casos);
			}
			// sem o mod, a lei do jogo puro (1 − d/M) continua valendo
			VozDaCriatura.usarSoundPhysics(false, 1.0);
			for (double d = 5.0; d <= 20.0; d += 0.5) {
				if (VozDaCriatura.volume(d, 24) < 0.999F) {
					double sai = VozDaCriatura.volume(d, 24) * (1.0 - d / 24.0);
					assertEquals(VozDaCriatura.alvo(d), sai, 0.02, "sem o Sound Physics, a " + d + " blocos");
				}
			}
		} finally {
			VozDaCriatura.usarSoundPhysics(false, 1.0);
		}
	}

	// ---------------------------------------------------------------- 3. o doc 23 e o portão

	@Test
	void oDoc23DizOEstadoDoPortaoQueAListaDa() throws IOException {
		boolean publica = JsonParser.parseString(Files.readString(LISTA_DO_LAB, StandardCharsets.UTF_8)).getAsJsonObject()
				.getAsJsonObject("origens").getAsJsonObject("elevenlabs").get("publica").getAsBoolean();
		String doc = Files.readString(DOC_23, StandardCharsets.UTF_8).replace("\r\n", "\n");
		int i = doc.indexOf("### V6.9 ");
		assertTrue(i >= 0, "o doc 23 sem a V6.9");
		int j = doc.indexOf("\n### ", i + 1);
		String secao = doc.substring(i, j < 0 ? doc.length() : j);
		if (publica) {
			assertTrue(secao.contains("o portão está ABERTO"), "a lista abre o portão (\"publica\": true) e a V6.9 não diz que ele está aberto");
			assertFalse(secao.contains("hoje: os 159"), "a V6.9 ainda diz que o --portao sai com 1 hoje");
		} else {
			assertTrue(secao.contains("o portão está FECHADO"), "a lista fecha o portão e a V6.9 não diz que ele está fechado");
		}
	}

	// ---------------------------------------------------------------- 4. a lista-v6 e o código

	/** A linha da lista de cada som (a coluna das camadas tem de ser a do catálogo). */
	static final Map<String, Som> LINHAS = new HashMap<>();

	static {
		LINHAS.put("V6-01", Som.VOZ_ESTALOS);
		LINHAS.put("V6-02", Som.ALARME_FAMILIA);
		LINHAS.put("V6-03", Som.ALARME_PROPRIO);
		LINHAS.put("V6-04", Som.BOTE);
		LINHAS.put("V6-05", Som.GRITO);
		LINHAS.put("V6-06", Som.LEVANTAR);
		LINHAS.put("V6-07", Som.RECUO);
		LINHAS.put("V6-08", Som.SEM_EFEITO);
		LINHAS.put("V6-09", Som.FERIDA);
		LINHAS.put("V6-10", Som.ATORDOADO);
		LINHAS.put("V6-11", Som.QUEIMAR);
		LINHAS.put("V6-12", Som.TERRA);
		LINHAS.put("V6-13", Som.ENTERRAR);
		LINHAS.put("V6-14", Som.PASSO_MOLHADO);
		LINHAS.put("V6-15", Som.ROER);
		LINHAS.put("V6-16", Som.ARRANHAR);
		LINHAS.put("V6-17", Som.DIRETOR_CHAMADO);
		LINHAS.put("V6-18", Som.DIRETOR_LONGE);
	}

	static Set<Camada> camadasDaCelula(String celula) {
		String c = celula.toLowerCase(Locale.ROOT).trim();
		if (c.equals("3")) {
			return EnumSet.allOf(Camada.class);
		}
		Set<Camada> s = EnumSet.noneOf(Camada.class);
		String antesDoParenteses = c.contains("(") ? c.substring(0, c.indexOf('(')) : c;
		if (antesDoParenteses.contains("perto")) {
			s.add(Camada.PERTO);
		}
		if (antesDoParenteses.contains("médio") || antesDoParenteses.contains("medio")) {
			s.add(Camada.MEDIO);
		}
		if (antesDoParenteses.contains("longe")) {
			s.add(Camada.LONGE);
		}
		return s;
	}

	@Test
	void aListaV6DizAsCamadasEOsPedacosDoCodigo() throws IOException {
		Map<String, String[]> linhas = new HashMap<>();
		for (String l : Files.readAllLines(LISTA_V6, StandardCharsets.UTF_8)) {
			if (l.startsWith("| V6-")) {
				String[] c = l.split("\\|");
				linhas.put(c[1].trim(), c);
			}
		}
		for (Map.Entry<String, Som> e : LINHAS.entrySet()) {
			String[] c = linhas.get(e.getKey());
			assertNotNull(c, "a lista sem a linha " + e.getKey());
			// as colunas: | o id | o som | quando | as camadas | os pedaços | a chance | o teste |
			assertEquals(e.getValue().camadas(), camadasDaCelula(c[4]), e.getKey() + ": as camadas da lista e as do código");
		}
		// a V6-02: o alarme da família é o x01 (o começo do grito), não "o rosnado que sobe"
		String[] v602 = linhas.get("V6-02");
		assertTrue(v602[5].contains("x01"), "a V6-02 não diz o corte do alarme da família (o x01)");
		// a V6-11: o queimar só na ferida pelo fogo (o TocadorDaCriatura.mudou não tem a FUGINDO: a fuga começa com o grito, o evento 101)
		assertFalse(linhas.get("V6-11")[3].contains("FUGINDO"), "a V6-11 promete o queimar na fase FUGINDO, que o cliente não toca");
	}
}
