package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

import org.junit.jupiter.api.Test;

/**
 * O genoma (a lista da V0, V0-02, V0-06, V0-10 a V0-12; o genoma da Alpha é da V2, a lista da V2: a caixa, as faixas e a assinatura) e a ficha
 * do tipo (V0-01). O medidor da variedade é o {@code VariedadeDaCriaturaTest}.
 */
class GenomasTest {
	static final int AMOSTRA = 10_000;

	@Test
	void aMesmaSementeDaOMesmoGenoma() {
		Random r = new Random(20261120L);
		for (int i = 0; i < AMOSTRA; i++) {
			long s = r.nextLong();
			assertEquals(Genomas.sortear(s), Genomas.sortear(s));
			assertEquals(Genomas.assinatura(s), Genomas.assinatura(s));
			assertEquals(s, Genomas.sortear(s).semente());
		}
	}

	@Test
	void asFaixasDoGenoma() {
		Random r = new Random(7L);
		int[] formas = new int[Genoma.FORMAS];
		for (int i = 0; i < AMOSTRA; i++) {
			Genoma g = Genomas.sortear(r.nextLong());
			formas[g.forma()]++;
			assertTrue(g.escala() >= Genomas.ESCALA_MIN && g.escala() < Genomas.ESCALA_MAX, "a escala " + g.escala());
			assertTrue(g.velocidade() >= Genomas.VELOCIDADE_MIN && g.velocidade() < Genomas.VELOCIDADE_MAX, "a velocidade " + g.velocidade());
			// a caixa (a V2): a largura abaixo de 1 bloco em qualquer escala (passa na porta), a altura rastejando de 0,875 a 1,75
			assertTrue(g.largura() >= 0.63F - 1e-6F && g.largura() <= Genoma.LARGURA_MAXIMA, "a largura " + g.largura());
			assertTrue(g.altura(false) >= 0.875F - 1e-6F && g.altura(false) <= Genoma.ALTURA_MAXIMA_RASTEJANDO, "a altura rastejando " + g.altura(false));
			assertTrue(g.altura(true) > g.altura(false), "de pé é mais alta");
			// o alcance do desenho (a caixa de recorte): ao menos 0,7 bloco, no máximo ~3
			assertTrue(g.alcance() >= 0.7F - 1e-6F && g.alcance() <= 3.0F, "o alcance " + g.alcance());
			assertTrue(g.bracos().size() >= Genomas.BRACOS_MIN && g.bracos().size() <= Genomas.BRACOS_MAX, "os braços " + g.bracos().size());
		}
		// a forma sai do lado (a V2): a A 26,7%, a B e a C 36,7%
		for (int f = 0; f < Genoma.FORMAS; f++) {
			double parte = formas[f] / (double) AMOSTRA;
			assertTrue(parte >= 0.22 && parte <= 0.42, "a forma " + f + " em " + parte);
		}
	}

	/** A assinatura grossa da V2 (a provisória da V0 tinha 60 classes): a versão no byte de cima, os 9 eixos, quase nenhuma repetida em 10.000. */
	@Test
	void aAssinaturaGrossa() {
		Random r = new Random(11L);
		Set<Long> classes = new HashSet<>();
		for (int i = 0; i < AMOSTRA; i++) {
			long a = Genomas.assinatura(r.nextLong());
			classes.add(a);
			assertEquals(Assinaturas.VERSAO, a >>> 56, "a versão da assinatura");
			for (int e = 0; e < Assinaturas.EIXOS; e++) {
				assertTrue(Assinaturas.eixo(a, e) < Assinaturas.VALORES[e], "o eixo " + Assinaturas.NOMES[e] + " fora: " + Assinaturas.eixo(a, e));
			}
		}
		assertTrue(classes.size() > 9_800, "as assinaturas distintas em 10.000: " + classes.size());
	}

	@Test
	void aSementeDoUuidEhEstavel() {
		UUID u = UUID.fromString("0f6a1c2e-3b4d-4e5f-8a9b-0c1d2e3f4a5b");
		assertEquals(Genomas.sementeDoUuid(u), Genomas.sementeDoUuid(UUID.fromString(u.toString())));
		Set<Long> sementes = new HashSet<>();
		Random r = new Random(3L);
		for (int i = 0; i < 1_000; i++) {
			sementes.add(Genomas.sementeDoUuid(new UUID(r.nextLong(), r.nextLong())));
		}
		assertEquals(1_000, sementes.size(), "UUIDs diferentes, sementes diferentes");
	}

	/** A ficha do tipo sem o jogo (o GameTest confere o tipo de verdade: o canSerialize falso e o rastreio). */
	@Test
	void aFichaDoTipo() {
		assertTrue(!CriaturaDoVirus.SALVA_NO_DISCO, "a criatura nunca vai para o disco");
		assertEquals(6, CriaturaDoVirus.RASTREIO_CHUNKS);
		assertTrue(CriaturaDoVirus.RECUO >= 0.8 && CriaturaDoVirus.RECUO <= 1.0, "a resistência ao recuo de 0,8 a 1,0");
		assertEquals(40.0, CriaturaDoVirus.VIDA);
		assertEquals(1.0F, CriaturaDoVirus.DEGRAU);
	}
}
