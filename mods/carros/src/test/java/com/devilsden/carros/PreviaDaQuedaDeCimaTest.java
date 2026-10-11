package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PRÉVIA DE CIMA DA QUEDA NA METRÓPOLE (11/10/2026; o que a primeira rodada no jogo pediu: de cima, a queda lia como uma estrada de
 * terra estreita e reta, e não como a catástrofe do dono), sem jogo: o MAPA DE CIMA (MapaDeCima) do mundo juntado (os prédios cortados, o
 * chão da queda e a cena do avião) de 3 quedas de cada jeito do mundo 11 com a chave, uma de cada família grande quando o jeito a tem (o
 * jato largo, o médio e o turbo-hélice), pelo jeito e pela família SORTEADOS (os dois saem antes do caminho: as mesmas quedas antes e
 * depois de mexer no plano). A queda inteira e de perto (o toque e o deslize com 40 em volta), e as medidas de cada uma (as mesmas antes e
 * depois: o MapaDeCima.medir). É para o agente olhar e comparar com as fotos do jogo; quem aprova é a foto no jogo. Os PNG e as medidas
 * (medidas.tsv) vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-de-cima.
 */
class PreviaDaQuedaDeCimaTest {
	static final String[] FAMILIAS = {"jato_largo", "jato_medio", "turboelice_regional"};
	static final int POR_JEITO = 3;

	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-de-cima");
		Files.createDirectories(p);
		return p;
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
		Avioes.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
	}

	/** As quedas da prévia: por jeito sorteado, uma de cada família grande (na ordem de FAMILIAS) e depois as outras, até POR_JEITO. */
	static List<PlantaDaMetropole> escolhidas(Rodovias mundo) {
		Map<Jeito, List<PlantaDaMetropole>> porJeito = new EnumMap<>(Jeito.class);
		Map<String, PlantaDaMetropole> primeira = new LinkedHashMap<>();
		List<PlantaDaMetropole> todas = new ArrayList<>();
		for (Povoado m : QuedasNaMetropoleTest.metropoles(mundo)) {
			PlantaDaMetropole pl = mundo.plantaDaMetropole(m);
			QuedaNaMetropole.Plano q = pl.queda();
			if (q == null) {
				continue;
			}
			todas.add(pl);
			primeira.putIfAbsent(q.jeitoSorteado() + "/" + q.familia(), pl);
		}
		for (Jeito j : Jeito.values()) {
			List<PlantaDaMetropole> l = new ArrayList<>();
			for (String f : FAMILIAS) {
				PlantaDaMetropole pl = primeira.get(j + "/" + f);
				if (pl != null) {
					l.add(pl);
				}
			}
			for (PlantaDaMetropole pl : todas) {
				if (l.size() >= POR_JEITO) {
					break;
				}
				if (pl.queda().jeitoSorteado() == j && !l.contains(pl)) {
					l.add(pl);
				}
			}
			porJeito.put(j, l);
		}
		List<PlantaDaMetropole> saida = new ArrayList<>();
		porJeito.values().forEach(saida::addAll);
		return saida;
	}

	@Test
	void prevista() throws IOException {
		Path pasta = pasta();
		DevilsDenCarros.esquecerOMundo();
		Rodovias mundo = QuedasNaMetropoleTest.mundo(HashDeAntes.MUNDO, true);
		long cores = Avioes.mundo(mundo);
		List<PlantaDaMetropole> escolhidas = escolhidas(mundo);
		StringBuilder tsv = new StringBuilder("queda\tjeito\tfamilia");
		boolean cabecalho = false;
		Map<Jeito, Integer> conta = new EnumMap<>(Jeito.class);
		for (PlantaDaMetropole pl : escolhidas) {
			QuedaNaMetropole.Plano q = pl.queda();
			QuedasNaMetropole.Plano cena = QuedasNaMetropole.calcular(pl, mundo, cores);
			MapaDeCima mapa = new MapaDeCima(q, pl, mundo, cena, MapaDeCima.extensao(q, 24));
			mapa.medir();
			conta.merge(q.jeitoSorteado(), 1, Integer::sum);
			String nome = String.format(Locale.ROOT, "cima_%s_%s_%d_%d", q.jeitoSorteado().name().toLowerCase(Locale.ROOT), q.familia(), q.metropole().x(),
					q.metropole().z());
			String titulo = String.format(Locale.ROOT, "%s (sorteado %s), %s, a metrópole em (%d, %d)", q.jeito(), q.jeitoSorteado(), q.familia(),
					q.metropole().x(), q.metropole().z());
			int[] e = MapaDeCima.extensao(q, 24);
			int lado = Math.max(e[2] - e[0], e[3] - e[1]) + 1;
			mapa.desenhar(pasta.resolve(nome + "_inteira.png"), e, Math.max(1, Math.min(3, 1600 / lado)), titulo);
			// de perto: de T a S (no mergulho, a cratera e o campo) com 40 em volta
			double[] t = q.toque();
			double[] s = q.parada();
			int m = 40 + (int) Math.ceil(q.variante().meiaEnvergadura());
			int[] perto = {(int) Math.floor(Math.min(t[0], s[0])) - m, (int) Math.floor(Math.min(t[2], s[2])) - m, (int) Math.ceil(Math.max(t[0], s[0])) + m,
					(int) Math.ceil(Math.max(t[2], s[2])) + m};
			if (q.jeito() == Jeito.MERGULHO) {
				double r = q.cratera() + q.arrasadoDoMergulho() + q.campoDoMergulho() + 20;
				double[] d = q.planejado();
				perto = new int[] {(int) Math.floor(d[0] - r), (int) Math.floor(d[1] - r), (int) Math.ceil(d[0] + r), (int) Math.ceil(d[1] + r)};
			}
			int ladoPerto = Math.max(perto[2] - perto[0], perto[3] - perto[1]) + 1;
			mapa.desenhar(pasta.resolve(nome + "_perto.png"), perto, Math.max(2, Math.min(6, 1400 / ladoPerto)), titulo + " (de perto)");
			if (!cabecalho) {
				for (String k : mapa.medidas.keySet()) {
					tsv.append('\t').append(k);
				}
				tsv.append('\n');
				cabecalho = true;
			}
			tsv.append(nome).append('\t').append(q.jeito()).append('\t').append(q.familia());
			for (String v : mapa.medidas.values()) {
				tsv.append('\t').append(v);
			}
			tsv.append('\n');
			System.out.printf(Locale.ROOT, "[medida] o mapa de cima %s: %s%n", nome, mapa.medidas);
		}
		Files.writeString(pasta.resolve("medidas.tsv"), tsv.toString());
		System.out.printf(Locale.ROOT, "[medida] a prévia de cima: %d quedas (%s) em %s%n", escolhidas.size(), conta, pasta);
		for (Jeito j : Jeito.values()) {
			assertTrue(conta.getOrDefault(j, 0) >= POR_JEITO, "poucas quedas " + j + " na prévia: " + conta);
		}
	}
}
