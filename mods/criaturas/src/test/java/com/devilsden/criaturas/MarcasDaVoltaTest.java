package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Random;

import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.genoma.Marcas.Causa;

import net.minecraft.nbt.CompoundTag;

import org.junit.jupiter.api.Test;

/**
 * A VOLTA MUDADA (a V2, pacote 1, 20/11/2026; a lista da V2, V2.36 a V2.39 e V2.51): o formato 2 do {@code COMPOUND_TAG}, a marca do atordoar
 * (o fogo, a crosta; o dano grande, o toco), a do levantar (o toco vira broto, o broto cresce, o braço volta, nasce um broto), o determinismo e
 * "ao voltar do atordoamento ela não é a mesma" (≥ 99% das voltas mudam o que se vê).
 */
class MarcasDaVoltaTest {
	static Genoma genomaCom(int bracosMin) {
		Random r = new Random(77L);
		while (true) {
			Genoma g = Genomas.sortear(r.nextLong());
			if (g.bracos().size() >= bracosMin && g.brotos().isEmpty()) {
				return g;
			}
		}
	}

	@Test
	void aVoltaVaziaEADaV0SeLeem() {
		CompoundTag vazia = Marcas.voltaVazia();
		assertEquals(Marcas.FORMATO, vazia.getInt(Marcas.VOLTA_FORMATO));
		assertEquals(0, Marcas.voltas(vazia));
		assertTrue(Marcas.legivel(vazia));
		// a da V0: o formato 1, só as voltas
		CompoundTag v0 = new CompoundTag();
		v0.putInt(Marcas.VOLTA_FORMATO, Marcas.FORMATO_DA_V0);
		v0.putInt(Marcas.VOLTA_VOLTAS, 3);
		assertTrue(Marcas.legivel(v0));
		for (int i = 0; i < Genoma.ENCAIXES.size(); i++) {
			assertEquals(Marcas.COMO_O_GENOMA, Marcas.membro(v0, i));
			assertEquals(0, Marcas.cresce(v0, i));
		}
		Genoma g = genomaCom(2);
		CompoundTag depois = Marcas.aoLevantar(v0, g);
		assertEquals(Marcas.FORMATO, depois.getInt(Marcas.VOLTA_FORMATO), "a da V0 vira o formato 2");
		assertEquals(4, Marcas.voltas(depois));
		assertEquals(3, Marcas.voltas(v0), "a de entrada não muda (a cópia nova)");
		// o contrato da V0 continua
		assertEquals(4, Marcas.voltas(Marcas.maisUmaVolta(v0)));
		// o vetor de tamanho errado não é legível
		CompoundTag torta = Marcas.voltaVazia();
		torta.putByteArray(Marcas.VOLTA_MEMBROS, new byte[3]);
		assertTrue(!Marcas.legivel(torta));
	}

	@Test
	void oFogoFazACrosta() {
		Genoma g = genomaCom(2);
		CompoundTag v = Marcas.voltaVazia();
		int antes = 0;
		for (int k = 1; k <= 6; k++) {
			v = Marcas.aoAtordoar(v, g, Causa.FOGO);
			int c = Marcas.crosta(v);
			assertTrue(c == 100 || (c - antes >= Marcas.CROSTA_MIN && c - antes <= Marcas.CROSTA_MAX), "a crosta de " + antes + " para " + c);
			assertEquals(k, Marcas.queimas(v));
			antes = c;
			v = Marcas.aoLevantar(v, g);
		}
		assertEquals(100, Marcas.crosta(v), "o teto da crosta");
		Fenotipo f = Fenotipo.de(g, v);
		assertEquals(Fenotipo.PLACAS_DA_CROSTA, f.partes(Fenotipo.CROSTA).size(), "a crosta de 100 dá 10 placas");
		assertTrue(f.umidade() <= g.pele().umidade() * 0.2F + 1e-6F, "a crosta seca a pele");
		// a placa k fica no mesmo lugar quando a crosta cresce
		CompoundTag meia = Marcas.voltaVazia();
		meia.putInt(Marcas.VOLTA_CROSTA, 50);
		Fenotipo f50 = Fenotipo.de(g, meia);
		for (int k = 0; k < f50.partes(Fenotipo.CROSTA).size(); k++) {
			assertEquals(f50.partes(Fenotipo.CROSTA).get(k), f.partes(Fenotipo.CROSTA).get(k), "a placa " + (k + 1) + " mudou de lugar");
		}
	}

	/** O dano grande: um braço vira toco novo; no levantar, toco; no seguinte, broto; depois cresce até voltar inteiro. Nunca o último inteiro. */
	@Test
	void oDanoGrandeFazOTocoQueViraBroto() {
		Genoma g = genomaCom(3);
		CompoundTag v = Marcas.aoAtordoar(Marcas.voltaVazia(), g, Causa.GRANDE);
		int perdido = -1;
		for (int i = 0; i < Genoma.ENCAIXES.size(); i++) {
			if (Marcas.membro(v, i) == Marcas.TOCO_NOVO) {
				perdido = i;
			}
		}
		assertTrue(perdido >= 0 && g.temBraco(Genoma.ENCAIXES.get(perdido)), "o dano grande não tirou um braço");
		String encaixe = Genoma.ENCAIXES.get(perdido);
		assertEquals(Fenotipo.Estado.TOCO, braco(Fenotipo.de(g, v), encaixe).estado(), "o toco aparece já no atordoado");
		assertTrue(Fenotipo.de(g, v).partes().stream().anyMatch(p -> p.nome().equals("toco_" + encaixe)));
		v = Marcas.aoLevantar(v, g);
		assertEquals(Marcas.TOCO, Marcas.membro(v, perdido), "no levantar, o toco novo vira toco");
		v = Marcas.aoLevantar(v, g);
		assertEquals(Marcas.BROTO, Marcas.membro(v, perdido), "na volta seguinte, o toco vira broto");
		int c = Marcas.cresce(v, perdido);
		assertTrue(c >= Marcas.BROTO_NASCE_MIN && c <= Marcas.BROTO_NASCE_MAX, "o broto nasce com " + c);
		assertEquals(Fenotipo.Estado.BROTO, braco(Fenotipo.de(g, v), encaixe).estado());
		int voltas = 0;
		while (Marcas.membro(v, perdido) == Marcas.BROTO && voltas < 20) {
			v = Marcas.aoLevantar(v, g);
			voltas++;
		}
		assertEquals(Marcas.COMO_O_GENOMA, Marcas.membro(v, perdido), "o braço voltou inteiro");
		// cada volta faz UM broto crescer: o do braço divide as voltas com o que nasceu num encaixe livre
		assertTrue(voltas >= 2 && voltas <= 12, "o broto cresce em " + voltas + " voltas");
		assertEquals(Fenotipo.Estado.INTEIRO, braco(Fenotipo.de(g, v), encaixe).estado());
		// nunca o último inteiro
		CompoundTag w = Marcas.voltaVazia();
		for (int k = 0; k < 20; k++) {
			w = Marcas.aoAtordoar(w, g, Causa.GRANDE);
		}
		int inteiros = 0;
		for (Genoma.Braco b : g.bracos()) {
			if (Marcas.membro(w, Genoma.indiceDoEncaixe(b.encaixe())) == Marcas.COMO_O_GENOMA) {
				inteiros++;
			}
		}
		assertEquals(1, inteiros, "o dano grande deixa sempre um braço inteiro");
		assertEquals(20, Marcas.grandes(w));
	}

	static Fenotipo.Braco braco(Fenotipo f, String encaixe) {
		return f.bracos().stream().filter(b -> b.encaixe().equals(encaixe)).findFirst().orElseThrow();
	}

	/** Sem toco: cada volta faz um broto crescer, ou nascer num encaixe livre. */
	@Test
	void cadaVoltaUmBrotoCresce() {
		Genoma g = genomaCom(2);
		CompoundTag v = Marcas.voltaVazia();
		v = Marcas.aoLevantar(v, g);
		int brotos = 0;
		for (int i = 0; i < Genoma.ENCAIXES.size(); i++) {
			if (Marcas.membro(v, i) == Marcas.BROTO) {
				brotos++;
				assertTrue(!g.temBraco(Genoma.ENCAIXES.get(i)), "o broto nasceu num encaixe com braço");
			}
		}
		assertEquals(1, brotos, "a 1ª volta sem broto nenhum faz nascer um");
		assertEquals(1, Fenotipo.de(g, v).partes(Fenotipo.BROTOS).size());
	}

	/**
	 * "Ao voltar do atordoamento ela não é a mesma": 5.000 criaturas, 8 atordoamentos cada, as causas ao acaso (o acumulado 50%, o grande 25%,
	 * o fogo 25%); o fenótipo antes e depois de cada um. ≥ 99% mudam o que se vê; a mesma sequência dá a mesma volta.
	 */
	@Test
	void cadaVoltaMudaOQueSeVe() {
		Random r = new Random(20261120L);
		int voltas = 0;
		int mudaram = 0;
		for (int k = 0; k < 5_000; k++) {
			long s = r.nextLong();
			Genoma g = Genomas.sortear(s);
			CompoundTag v = Marcas.voltaVazia();
			CompoundTag w = Marcas.voltaVazia();
			Random causas = new Random(s);
			for (int j = 0; j < 8; j++) {
				int x = causas.nextInt(4);
				Causa c = x < 2 ? Causa.ACUMULADO : x == 2 ? Causa.GRANDE : Causa.FOGO;
				Fenotipo antes = Fenotipo.de(g, v);
				CompoundTag entrada = v.copy();
				v = Marcas.aoLevantar(Marcas.aoAtordoar(v, g, c), g);
				assertEquals(entrada, entrada.copy());
				w = Marcas.aoLevantar(Marcas.aoAtordoar(w, g, c), g);
				assertEquals(v, w, "a mesma sequência, a mesma volta");
				voltas++;
				if (!antes.equals(Fenotipo.de(g, v))) {
					mudaram++;
				}
			}
			assertTrue(Marcas.legivel(v));
		}
		double p = 100.0 * mudaram / voltas;
		System.out.printf(Locale.ROOT, "[variedade] a volta mudada: %d de %d voltas mudaram o que se vê (%.2f%%)%n", mudaram, voltas, p);
		assertTrue(p >= 99.0, "as voltas que mudam: " + p);
	}

	@Test
	void aCopiaNova() {
		Genoma g = genomaCom(3);
		CompoundTag v = Marcas.voltaVazia();
		CompoundTag copia = v.copy();
		CompoundTag a = Marcas.aoAtordoar(v, g, Causa.GRANDE);
		CompoundTag b = Marcas.aoLevantar(v, g);
		assertEquals(copia, v, "a entrada não muda");
		assertNotEquals(v, a);
		assertNotEquals(v, b);
		// o vetor lido é uma cópia (o getByteArray devolve o da própria tag)
		byte antes = Marcas.membro(a, 0);
		a.getByteArray(Marcas.VOLTA_MEMBROS);
		assertEquals(antes, Marcas.membro(a, 0));
	}
}
