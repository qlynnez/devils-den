package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.militar.Campanha;

/**
 * OS INTERIORES DAS BASES E A FRENTE 2B DA DECORAÇÃO PARTE 3 (30/10/2026): a decoração lê o desenho da base (as partes pelo nome), e a
 * frente 2B põe a CASINHA da sala de rádio ao pé do mastro (a parte "sala_de_radio", mobiliada como a SALA_DE_RADIO de hoje). A digital dos
 * interiores das 120 bases do InterioresDaBaseTest foi tirada no main antes da frente (15810e67). A PROVA: na regra de antes das Ruínas
 * (Campanha.naRegraDeAntes), a digital de antes exata; com a frente, os cômodos das partes de antes saem iguais, um a um (as partes novas
 * vêm no fim da lista: o índice e o sorteio das de antes não mudam), e o que é novo é só a sala de rádio da casinha.
 */
class DigitalDosInterioresDaBaseTest {

	/**
	 * As provas desta classe são as da frente dela, na regra de antes da 4A (06/11/2026: a 4A muda o terminal, as bases e a indústria; a prova
	 * dela é o Frente4ATest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	static final long DE_ANTES = 0x455A4F7BADE81B8BL;

	static long fnv(String s) {
		long h = 0xcbf29ce484222325L;
		for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
			h ^= b & 0xFF;
			h *= 0x100000001b3L;
		}
		return h;
	}

	static String texto(InterioresDaBase.Mobiliada m) {
		return m.moveis() + "|" + m.ambientes() + "|" + m.comodos() + "|" + new java.util.TreeSet<>(m.abertos()) + "\n";
	}

	@Test
	void naRegraDeAntesOsInterioresSaoOsDeAntes() {
		StringBuilder s = new StringBuilder();
		// a onda 2 (a 2S, 30/10/2026): a regra de antes da 2B é também sem a 2S (a 2S vem depois dela)
		int n = RegraDa2S.naRegraDeAntes(() -> Campanha.naRegraDeAntes(() -> {
			int moveis = 0;
			for (Porte p : Porte.values()) {
				for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
					InterioresDaBase.Mobiliada m = InterioresDaBaseTest.base(p, k);
					s.append(texto(m));
					moveis += m.moveis().size();
				}
			}
			return moveis;
		}));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes: os interiores das bases 0x%016XL (%d móveis)%n", fnv(s.toString()), n);
		assertEquals(DE_ANTES, fnv(s.toString()), "os interiores das bases na regra de antes");
	}

	@Test
	void soASalaDeRadioDaCasinhaENova() {
		int salas = 0;
		int moveisNovos = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				final int kk = k;
				InterioresDaBase.Mobiliada antes = RegraDa2S.naRegraDeAntes(() -> Campanha.naRegraDeAntes(() -> InterioresDaBaseTest.base(p, kk)));
				// a onda 2 (a 2S, 30/10/2026): a prova da 2B é sem a 2S (a dela, no alojamento e no paiol, é o DigitaisDa2STest)
				InterioresDaBase.Mobiliada agora = RegraDa2S.naRegraDeAntes(() -> InterioresDaBaseTest.base(p, kk));
				// os cômodos de antes, na mesma ordem e com os mesmos móveis (o resto é da casinha)
				List<InterioresDaBase.ComodoDaBase> novos = new ArrayList<>(agora.comodos());
				assertEquals(antes.comodos(), novos.subList(0, antes.comodos().size()), p + " " + k + ": um cômodo de antes mudou");
				for (InterioresDaBase.ComodoDaBase c : novos.subList(antes.comodos().size(), novos.size())) {
					assertEquals("sala_de_radio", c.parte(), p + " " + k + ": um cômodo novo que não é a sala de rádio");
					assertEquals(Ambiente.SALA_DE_RADIO, c.ambiente());
					salas++;
				}
				assertEquals(antes.moveis(), agora.moveis().subList(0, antes.moveis().size()), p + " " + k + ": um móvel de antes mudou");
				moveisNovos += agora.moveis().size() - antes.moveis().size();
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d salas de rádio nas casinhas das antenas, com %d móveis; os cômodos e os móveis de antes iguais%n", salas,
				moveisNovos);
		assertTrue(salas > 0 && moveisNovos > 0, "nenhuma sala de rádio mobiliada");
	}
}
