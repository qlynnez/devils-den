package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * OS SAIS DOS SORTEIOS (a autoauditoria 2A da atualização de variação, 17/10/2026; o plano da variação §6.4, passo 5, e §9.4; o estudo dos
 * veículos, EV §3: "os sais já têm donos repetidos", o erro da Lona com números). Lê o código de todos os mods (o src/main/java e, desde
 * 20/11/2026, o src/client/java de cada um, sem os comentários) e junta, por valor, os donos de cada sal: toda constante "static final long
 * SAL... = 0x...L" e todo sal da série do Carros usado direto no sorteio ("^ 0xCA77_....L"). Um sal com dois donos (duas classes) faz dois
 * sorteios andarem juntos: nenhum sal novo pode repetir. Os repetidos de antes (os quatro do estudo e três que o estudo não contou) ficam
 * na lista de EXCECOES, com o porquê: trocá-los mudaria os mundos (as quedas, os bloqueios, os presídios, as pistas, a frente dos prédios,
 * as oficinas, a rotatória, as poses, o pátio do aeroporto e os trens do metrô sairiam outros), e as digitais deles estão aprovadas.
 * <p>
 * AS FAIXAS DA ALPHA JOGÁVEL (a R-A1, 19/11/2026; o plano da Alpha, 3.0 item 7): as frentes rodam em paralelo, então cada uma tira os sais
 * novos da sua faixa, {@code 0xA1FA_XXNNL} (XX a frente, NN de 00 a FF, um por sal), e o grep e este teste conferem. As faixas: V0 00, V1
 * 01, V2 02, V3 03, V4 04, V5 05, V6 06; L0 10, L1 11, L2 12, L3 13; S0 20, S1 21, S2 22; G0 30, G1 31, G2 32, G3 33; E1 40; AA 50; o
 * integrador F0. Nenhum sal do código usava o A1FA (o grep de 19/11/2026). Depois vieram os ajustes da Alpha (26/11/2026: J1 60, J2 61,
 * J3 62, J4 63) e a rota nova (27/11/2026: F1 71, F3 73, F6 76, B4 84; as frentes F da rota ficam na faixa 7X, e as B na 8X, com X o número da frente).
 */
class SaisTest {
	/** Os mods com código de mundo (as criaturas e os gráficos desde a R-A1, 19/11/2026). */
	static final List<String> MODS = List.of("nucleo", "terra", "atmosfera", "ruinas", "carros", "decoracao", "criaturas", "graficos", "dev");

	/**
	 * Os sais repetidos de antes da atualização de variação, com os donos de hoje e o porquê de ficarem: os quatro do estudo (EV §3) e os três
	 * que só este teste achou.
	 */
	static final Map<Long, String> EXCECOES = Map.of(
			0xCA77_0020L, "Quedas.SAL_CENA e o NoBloqueio (a fila do bloqueio policial): trocar muda as cenas das quedas ou os bloqueios",
			0xCA77_0021L, "Quedas.SAL_MONTES e o NoPresidio (as viaturas do pátio): trocar muda os montes das quedas ou o presídio",
			0xCA77_0022L, "NasPistasDeTerra.SAL_PISTAS, o NaFrente (o ônibus de presos) e o NoPresidio (o ônibus do pátio): trocar muda as pistas, a delegacia ou o presídio",
			0xCA77_0030L, "NaOficina.SAL e NaRotatoria.SAL: trocar muda as oficinas ou a rotatória do centro da metrópole",
			// os três que o estudo não contou e este teste achou (a 2A, 17/10/2026): também de antes da atualização, com sementes de populações
			// diferentes (o sorteio de cada carro, a semente do aeroporto e a do metrô), e trocar mudaria os mundos do mesmo jeito
			0xCA77_0004L, "Frota.pose e Vagas (a pose do virado, o mesmo sorteio à parte nos dois, pela semente do sorteio de cada carro): trocar muda as poses",
			0xCA77_0010L, "NoAeroporto.SAL_PATIO e VagoesDoMetro.SAL_TRENS (a semente do aeroporto e a do metrô): trocar muda o pátio ou os trens",
			0xCA77_0011L, "NoAeroporto.SAL_VEICULO e VagoesDoMetro.SAL_VAGAO (as mesmas sementes): trocar muda os veículos do pátio ou os vagões");

	static final Pattern CONSTANTE = Pattern.compile("static\\s+final\\s+long\\s+(SAL\\w*)\\s*=\\s*(0[xX][0-9A-Fa-f_]+)[lL]");
	static final Pattern DIRETO = Pattern.compile("\\^\\s*(0[xX][cC][aA]77_[0-9A-Fa-f]{4})[lL]");

	/** O texto sem os comentários (os de bloco e os de linha), com as linhas no lugar. */
	static String semComentarios(String s) {
		StringBuilder out = new StringBuilder(s.length());
		int i = 0;
		boolean texto = false;
		while (i < s.length()) {
			char c = s.charAt(i);
			if (texto) {
				out.append(c);
				if (c == '\\' && i + 1 < s.length()) {
					out.append(s.charAt(++i));
				} else if (c == '"') {
					texto = false;
				}
				i++;
			} else if (c == '"') {
				texto = true;
				out.append(c);
				i++;
			} else if (s.startsWith("//", i)) {
				while (i < s.length() && s.charAt(i) != '\n') {
					i++;
				}
			} else if (s.startsWith("/*", i)) {
				int fim = s.indexOf("*/", i + 2);
				fim = fim < 0 ? s.length() : fim + 2;
				for (int k = i; k < fim; k++) {
					if (s.charAt(k) == '\n') {
						out.append('\n');
					}
				}
				i = fim;
			} else {
				out.append(c);
				i++;
			}
		}
		return out.toString();
	}

	static long valor(String hex) {
		return Long.parseUnsignedLong(hex.substring(2).replace("_", ""), 16);
	}

	/**
	 * Os conjuntos de código lidos de cada mod: o main e, desde o conserto da R-A1 (20/11/2026), o client (o mod dos gráficos é todo cliente,
	 * e o desenho das criaturas também sorteia).
	 */
	static final List<String> CONJUNTOS = List.of("main", "client");

	/** Por valor, os donos (o mod, o conjunto se não for o main, e a classe) de cada sal no código. */
	static Map<Long, Set<String>> donos() throws IOException {
		Map<Long, Set<String>> donos = new TreeMap<>();
		Path raiz = Paths.get("..").toAbsolutePath().normalize();
		for (String mod : MODS) {
			for (String conjunto : CONJUNTOS) {
				Path src = raiz.resolve(mod).resolve("src").resolve(conjunto).resolve("java");
				if (!Files.isDirectory(src)) {
					continue;
				}
				List<Path> arquivos;
				try (Stream<Path> s = Files.walk(src)) {
					arquivos = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
				}
				String prefixo = mod + ":" + ("main".equals(conjunto) ? "" : conjunto + "/");
				for (Path p : arquivos) {
					String classe = p.getFileName().toString().replace(".java", "");
					String codigo = semComentarios(Files.readString(p, StandardCharsets.UTF_8));
					Matcher m = CONSTANTE.matcher(codigo);
					while (m.find()) {
						donos.computeIfAbsent(valor(m.group(2)), k -> new TreeSet<>()).add(prefixo + classe);
					}
					Matcher d = DIRETO.matcher(codigo);
					while (d.find()) {
						donos.computeIfAbsent(valor(d.group(1)), k -> new TreeSet<>()).add(prefixo + classe);
					}
				}
			}
		}
		return donos;
	}

	@Test
	void nenhumSalNovoRepetido() throws IOException {
		Map<Long, Set<String>> donos = donos();
		List<String> repetidos = new ArrayList<>();
		List<String> excecoes = new ArrayList<>();
		for (Map.Entry<Long, Set<String>> e : donos.entrySet()) {
			if (e.getValue().size() < 2) {
				continue;
			}
			String linha = String.format(Locale.ROOT, "0x%X %s", e.getKey(), e.getValue());
			(EXCECOES.containsKey(e.getKey()) ? excecoes : repetidos).add(linha);
		}
		System.out.printf(Locale.ROOT, "[sais] %d sais no código; os repetidos de antes (a lista de exceções): %s%n", donos.size(), excecoes);
		assertTrue(donos.size() > 40, "poucos sais achados (o caminho do código mudou?): " + donos.size());
		assertTrue(repetidos.isEmpty(), "sais com dois donos (fora da lista de exceções):\n" + String.join("\n", repetidos));
		// a lista de exceções não guarda sal que já não repete (quem consertar um, tira a linha)
		for (long sal : EXCECOES.keySet()) {
			assertTrue(donos.getOrDefault(sal, Set.of()).size() >= 2, String.format(Locale.ROOT, "0x%X já não repete: tire da lista de exceções", sal));
		}
		assertEquals(EXCECOES.size(), excecoes.size(), "os repetidos de antes: " + excecoes);
	}
}
