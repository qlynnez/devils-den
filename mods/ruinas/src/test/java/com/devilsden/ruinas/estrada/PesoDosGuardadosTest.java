package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaRodovia;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

import org.junit.jupiter.api.Test;

/**
 * O PESO DOS GUARDADOS DO RODOVIAS (a frente B1 da rota nova, 28/11/2026; a revisão, no mapa do jogo): o peso estimado de cada um dos 8
 * guardados por bytes (o PesoDosGuardados) contra o MEDIDO, o heap depois de um GC completo com o guardado cheio menos o heap com ele
 * esvaziado. O mundo é o do jogo (o Povoados.doJogo, a J2, o sal 11): as metrópoles das células até 10, as vilas até 40, as ruínas até 120,
 * os volumes de até 60 prédios por cidade, as sinalizações, os bloqueios e as rodovias perto das cidades. Os guardados se esvaziam na ordem
 * do Rodovias.guardadosPorBytes (os volumes e as sinalizações antes das plantas que eles leem).
 * <p>
 * Cada guardado com mais de 1 MB medido tem a razão estimado ÷ medido entre 0,5 e 2 (a conta barata erra para os dois lados; o orçamento é
 * escrito em cima dela); os volumes, as sinalizações das cidades e as plantas das metrópoles, das vilas e das ruínas passam de 1 MB nesta
 * amostra. Os bloqueios, as sinalizações das rodovias e as plantas das rodovias (os postos), pequenos demais para o ruído, são medidos em
 * CÓPIAS feitas de novo pelas mesmas contas do Rodovias (20 ou 100 de cada), com a mesma faixa e o mesmo limiar. ⛑ O 36º expresso
 * (29/11/2026): uma prova perto do piso depende do que rodou antes; por isso cada amostra fica a mais de 2 vezes o limiar (as ruínas até a
 * célula 120, os postos em 100 cópias). As capacidades (o orçamento ÷ o peso médio que o LRU pesa) saem no [medida]:
 * as do doc 05. Nenhuma checagem é de tempo nem de digital: só a memória.
 */
class PesoDosGuardadosTest {
	static final long LIMIAR = 1L << 20;

	@Test
	void oPesoEstimadoDeCadaGuardadoBateComOMedido() {
		Rodovias r = mundoDoJogo(11);
		Povoados p = r.povoados();
		List<Povoado> cidades = new ArrayList<>();
		for (int cx = 0; cx < 10; cx++) {
			for (int cz = 0; cz < 10 && cidades.size() < 15; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null && !cidades.contains(m)) {
					cidades.add(m);
				}
			}
		}
		int metropoles = cidades.size();
		for (int cx = 0; cx < 40 && cidades.size() < metropoles + 150; cx++) {
			for (int cz = 0; cz < 40 && cidades.size() < metropoles + 150; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
					cidades.add(v);
				}
			}
		}
		List<Trecho> rodovias = encher(r, p, cidades);
		List<String> linhas = new ArrayList<>();
		List<String> grandes = List.of("os volumes", "as sinalizações das cidades", "as plantas das metrópoles", "as plantas das vilas",
				"as plantas das ruínas");
		long antes = usado();
		for (GuardadoPorBytes<Long, ?> g : r.guardadosPorBytes()) {
			long n = g.tamanho();
			long estimado = g.bytes();
			g.esquecer();
			long depois = usado();
			long medido = antes - depois;
			antes = depois;
			linhas.add(conferir(g.nome(), n, estimado, medido, g.orcamento(), grandes.contains(g.nome())));
		}
		// os pequenos, em cópias feitas pelas mesmas contas do Rodovias (20 de cada)
		Map<String, Supplier<Object>> copias = new LinkedHashMap<>();
		for (Povoado c : cidades) {
			copias.put("bloqueios " + c.semente(), () -> c.tipo() == Povoados.Tipo.METROPOLE
					? Bloqueios.daMetropole(r.plantaDaMetropole(c), r.sinalizacao(c), p, r.greide(), r.desgaste())
					: Bloqueios.daVila(r.planta(c), r.sinalizacao(c), p, r.greide(), r.desgaste()));
		}
		linhas.add(copias("os bloqueios das cidades", 20, copias.values(), v -> PesoDosGuardados.bloqueios((Bloqueios) v),
				Rodovias.ORCAMENTO_BLOQUEIOS));
		List<Supplier<Object>> sinais = new ArrayList<>();
		List<Supplier<Object>> postos = new ArrayList<>();
		for (Trecho t : rodovias) {
			sinais.add(() -> {
				PassagensDaRodovia pp = r.ferroviaNoChao().passagens(t);
				return Sinalizacao.daRodovia(t, p, r.greide(), r.desgaste(), r.plantaDaRodovia(t).predios(), pp.evitar(), pp.reservas());
			});
			postos.add(() -> PlantaDaRodovia.de(t, p, r.greide(), r.desgaste(), r.ferroviaNoChao().fonteDeTrilhos()));
		}
		linhas.add(copias("as sinalizações das rodovias", 20, sinais, v -> PesoDosGuardados.sinalizacao((Sinalizacao) v),
				Rodovias.ORCAMENTO_SINAIS_DAS_RODOVIAS));
		linhas.add(copias("as plantas das rodovias", 100, postos, v -> PesoDosGuardados.planta((Planta) v), Rodovias.ORCAMENTO_RUINAS));
		System.out.println("[medida] o peso dos guardados do Rodovias no mapa do jogo (sal 11): " + metropoles + " metrópoles, "
				+ (cidades.size() - metropoles) + " vilas, " + rodovias.size() + " rodovias");
		assertTrue(linhas.size() == 11, String.join("\n", linhas));
	}

	/** A razão de um guardado: conferida acima do limiar; os grandes têm de passar do limiar nesta amostra. */
	private static String conferir(String nome, long n, long estimado, long medido, long orcamento, boolean grande) {
		double razao = medido > 0 ? (double) estimado / medido : Double.NaN;
		double porValor = n > 0 ? (double) estimado / n : 0;
		String linha = String.format(Locale.ROOT, "%s: %d valores, estimado %.2f MB, medido %.2f MB (razão %.2f); %.1f KB estimados por valor, o"
				+ " orçamento %d MB guarda ~%.0f", nome, n, estimado / 1048576.0, medido / 1048576.0, razao, porValor / 1024, orcamento >> 20,
				porValor > 0 ? orcamento / porValor : 0);
		System.out.println("[medida] o peso dos guardados do Rodovias, " + linha);
		if (grande) {
			assertTrue(medido >= LIMIAR, "a amostra não passou do limiar de 1 MB: " + linha);
		}
		if (medido >= LIMIAR) {
			assertTrue(razao >= 0.5 && razao <= 2, linha);
		}
		return linha;
	}

	/** O peso de k cópias de cada conta (o que um guardado cheio delas seguraria), medido e estimado. */
	private static String copias(String nome, int k, java.util.Collection<Supplier<Object>> contas, ToLongFunction<Object> peso, long orcamento) {
		// a 1ª conta de cada um enche o que ela lê (as plantas e as sinalizações, esvaziadas acima) antes da medida
		for (Supplier<Object> conta : contas) {
			conta.get();
		}
		long vazio = usado();
		List<Object> guardadas = new ArrayList<>();
		long estimado = 0;
		for (int i = 0; i < k; i++) {
			for (Supplier<Object> conta : contas) {
				Object v = conta.get();
				guardadas.add(v);
				estimado += Math.max(1, peso.applyAsLong(v));
			}
		}
		long medido = usado() - vazio - 4L * guardadas.size() - 16;
		String linha = conferir(nome + " (" + k + " cópias de cada)", guardadas.size(), estimado, medido, orcamento, true);
		guardadas.clear();
		return linha;
	}

	/** Enche os guardados: as plantas, os volumes, as sinalizações e os bloqueios das cidades, as ruínas e as rodovias perto das cidades. */
	private static List<Trecho> encher(Rodovias r, Povoados p, List<Povoado> cidades) {
		List<Trecho> rodovias = new ArrayList<>();
		java.util.Set<Long> vistas = new java.util.HashSet<>();
		for (Povoado c : cidades) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			int n = 0;
			for (Predio predio : planta.predios()) {
				if (n++ >= 60) {
					break;
				}
				r.volume(predio, planta.explosoes());
			}
			r.sinalizacao(c);
			r.bloqueios(c);
			int raio = c.raio() + 600;
			for (Trecho t : r.trechosPerto(c.x() - raio, c.z() - raio, c.x() + raio, c.z() + raio)) {
				if (!t.rua() && !t.ferrovia() && vistas.add(t.semente())) {
					r.sinalizacaoDaRodovia(t);
					rodovias.add(t);
				}
			}
		}
		for (int cx = 0; cx < 120; cx++) {
			for (int cz = 0; cz < 120; cz++) {
				Povoado ruina = p.ruinaDaCelula(cx, cz);
				if (ruina != null) {
					r.plantaDaRuina(ruina);
				}
			}
		}
		return rodovias;
	}

	/** O mundo do jogo (o Povoados.doJogo, a escala da J2), no relevo de mentira, como o ArticuladosNoMapaDoJogoTest do Carros. */
	static Rodovias mundoDoJogo(long sal) {
		Povoados pv = Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		return new Rodovias(pv, RelevoDeMentira::chao, vulcoes, (x, z) -> new double[] {0.35, 0.3, 0.2, 0.15});
	}

	/** O heap usado depois de um GC completo (o System.gc() do G1 é completo; três para o que sobrou da finalização). */
	static long usado() {
		for (int i = 0; i < 3; i++) {
			System.gc();
		}
		return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
	}
}
