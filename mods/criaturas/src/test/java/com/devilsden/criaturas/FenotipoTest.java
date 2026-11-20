package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Fenotipo.Ajuste;
import com.devilsden.criaturas.genoma.Fenotipo.Parte;
import com.devilsden.criaturas.genoma.Fenotipo.Segmento;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

import org.junit.jupiter.api.Test;

/**
 * O FENÓTIPO (a V2, pacote 1, 20/11/2026; a lista da V2, V2.49 a V2.51): o genoma → os ajustes dos ossos do trailer, os braços e as partes das
 * famílias. Os nomes únicos (o {@code addOrReplaceChild} troca em silêncio o filho de mesmo nome), nenhum número infinito, a escala dos cubos
 * nunca 0, os ossos do trailer que existem, e nenhuma família de partes em 0% nem em 100% das criaturas.
 */
class FenotipoTest {
	static final int AMOSTRA = 10_000;

	@Test
	void osNomesSaoUnicosEOsNumerosFinitos() {
		Random r = new Random(20261120L);
		Set<String> ossosDoTrailer = new HashSet<>(Ossos.ossos());
		for (int k = 0; k < AMOSTRA; k++) {
			Genoma g = Genomas.sortear(r.nextLong());
			Fenotipo f = Fenotipo.de(g);
			assertEquals(f, Fenotipo.de(Genomas.sortear(g.semente())), "o mesmo genoma, o mesmo fenótipo");
			Set<String> nomes = new HashSet<>();
			for (Map.Entry<String, Ajuste> e : f.ossos().entrySet()) {
				assertTrue(ossosDoTrailer.contains(e.getKey()), "o ajuste num osso que o trailer não tem: " + e.getKey());
				assertFalse(e.getKey().startsWith("braco_") || e.getKey().startsWith("mao_"), "os braços vêm nos braços, não nos ossos: " + e.getKey());
				Ajuste a = e.getValue();
				for (float x : new float[] {a.rx(), a.ry(), a.rz(), a.cx(), a.cy(), a.cz(), a.dx(), a.dy(), a.dz()}) {
					assertTrue(Float.isFinite(x), "um número infinito em " + e);
				}
				assertTrue(a.cx() > 0 && a.cy() > 0 && a.cz() > 0, "a escala 0 nos cubos (o não existe é o visível falso): " + e);
			}
			nomes.addAll(f.ossos().keySet());
			assertEquals(g.bracos().size(), f.bracos().size());
			for (Fenotipo.Braco b : f.bracos()) {
				assertEquals(Genoma.ancora(b.encaixe()), b.ancora());
				Genoma.Braco gb = g.braco(b.encaixe());
				assertEquals(gb.segmentos(), b.segmentos().size());
				float soma = 0;
				for (int i = 0; i < b.segmentos().size(); i++) {
					Segmento s = b.segmentos().get(i);
					assertEquals(Ossos.braco(b.encaixe(), i + 1), s.nome());
					assertTrue(s.comprimento() > 0 && s.grossura() > 0 && Float.isFinite(s.rx()) && Float.isFinite(s.rz()), "o segmento " + s);
					soma += s.comprimento();
					assertTrue(nomes.add(s.nome()), "o nome repetido " + s.nome());
				}
				assertEquals(gb.comprimentoPx(), soma, 1e-3F, "os segmentos somam o comprimento do braço");
				assertTrue(nomes.add(b.mao().nome()), "o nome repetido " + b.mao().nome());
				assertTrue(b.mao().dedos() >= 2 && b.mao().dedos() <= 8);
				assertEquals(b.doTrailer(), b.segmentos().size() == Genoma.segmentosDoTrailer(b.encaixe()), "o do trailer: " + b);
			}
			for (Parte p : f.partes()) {
				assertTrue(nomes.add(p.nome()), "o nome repetido " + p.nome());
				assertTrue(Fenotipo.FAMILIAS.contains(p.familia()), "a família " + p.familia());
				assertTrue(p.tamanho() > 0 && Float.isFinite(p.tamanho()) && Float.isFinite(p.giro()), "a parte " + p);
				assertTrue(p.aoLongo() >= 0 && p.aoLongo() <= 1 && p.emVolta() >= 0 && p.emVolta() <= 1, "o lugar da parte " + p);
				assertTrue(ossosDoTrailer.contains(p.ancora()) || p.ancora().startsWith("braco_"), "a âncora " + p.ancora());
			}
			// os encaixes do trailer sem braço se escondem; os outros, não
			for (String e : f.semBraco()) {
				assertFalse(g.temBraco(e));
			}
		}
	}

	/** Nenhuma família de partes, nenhum osso escondido, em 0% ou 100% das criaturas (a lição o-detalhe-de-todos-vira-padrao). */
	@Test
	void nenhumaPecaEmTodasNemEmNenhuma() {
		Random r = new Random(11L);
		Map<String, Integer> presenca = new LinkedHashMap<>();
		List<String> chaves = new ArrayList<>();
		for (String f : List.of(Fenotipo.TUMORES, Fenotipo.ESPINHA, Fenotipo.CABECAS, Fenotipo.BOCAS, Fenotipo.BROTOS, Fenotipo.VESTIGIOS,
				Fenotipo.MASSAS)) {
			chaves.add("a família " + f);
		}
		chaves.add("as pernas escondidas");
		chaves.add("o pescoço escondido (sem cabeça)");
		chaves.add("a mandíbula escondida");
		chaves.add("um braço que a família monta");
		chaves.add("o tronco reto");
		for (String c : chaves) {
			presenca.put(c, 0);
		}
		for (int k = 0; k < AMOSTRA; k++) {
			Genoma g = Genomas.sortear(r.nextLong());
			Fenotipo f = Fenotipo.de(g);
			Set<String> tem = new HashSet<>();
			for (Parte p : f.partes()) {
				tem.add("a família " + p.familia());
			}
			if (f.ossos().containsKey("coxa_e") && !f.ossos().get("coxa_e").visivel()) {
				tem.add("as pernas escondidas");
			}
			if (f.ossos().containsKey(Ossos.PESCOCO_A) && !f.ossos().get(Ossos.PESCOCO_A).visivel()) {
				tem.add("o pescoço escondido (sem cabeça)");
			}
			if (f.ossos().containsKey(Ossos.MANDIBULA) && !f.ossos().get(Ossos.MANDIBULA).visivel()) {
				tem.add("a mandíbula escondida");
			}
			if (f.bracos().stream().anyMatch(b -> !b.doTrailer())) {
				tem.add("um braço que a família monta");
			}
			Ajuste a = f.ossos().get(Ossos.TRONCO_A);
			Ajuste b = f.ossos().get(Ossos.TRONCO_B);
			if (a.rx() == 0 && a.rz() == 0 && b.rx() == 0 && b.rz() == 0) {
				tem.add("o tronco reto");
			}
			for (String c : tem) {
				presenca.merge(c, 1, Integer::sum);
			}
		}
		StringBuilder rel = new StringBuilder("[variedade] o fenótipo (as peças em " + AMOSTRA + " criaturas):");
		List<String> fora = new ArrayList<>();
		for (Map.Entry<String, Integer> e : presenca.entrySet()) {
			double p = 100.0 * e.getValue() / AMOSTRA;
			rel.append(String.format(Locale.ROOT, " %s %.1f%%;", e.getKey(), p));
			if (e.getValue() == 0 || e.getValue() == AMOSTRA) {
				fora.add(e.getKey() + ": " + p + "%");
			}
		}
		System.out.println(rel);
		assertTrue(fora.isEmpty(), "em 0% ou 100%: " + fora);
	}

	@Test
	void aCabecaEOPescoco() {
		Random r = new Random(5L);
		int semCabeca = 0;
		int duas = 0;
		for (int k = 0; k < AMOSTRA && (semCabeca < 3 || duas < 3); k++) {
			Genoma g = Genomas.sortear(r.nextLong());
			Fenotipo f = Fenotipo.de(g);
			if (g.cabeca().numero() == 0) {
				semCabeca++;
				assertFalse(f.ossos().get(Ossos.PESCOCO_A).visivel(), "sem cabeça, o pescoço some (e a cabeça com ele)");
				assertEquals(1, f.partes().stream().filter(p -> p.nome().equals("boca_vertical")).count(), "sem cabeça, a boca no peito");
			} else {
				assertTrue(f.ossos().get(Ossos.PESCOCO_A).visivel());
				assertEquals(g.cabeca().giro(), f.ossos().get(Ossos.CABECA).rz(), 1e-4F, "o giro da cabeça no zRot");
				if (g.cabeca().pescoco() == 0) {
					assertTrue(f.ossos().get(Ossos.PESCOCO_A).semCubos() && f.ossos().get(Ossos.PESCOCO_B).semCubos(), "o pescoço de 0 segmentos");
				}
			}
			if (g.cabeca().numero() == 2) {
				duas++;
				assertEquals(1, f.partes(Fenotipo.CABECAS).size());
			}
		}
		assertTrue(semCabeca >= 3 && duas >= 3, "as raras apareceram: " + semCabeca + ", " + duas);
	}
}
