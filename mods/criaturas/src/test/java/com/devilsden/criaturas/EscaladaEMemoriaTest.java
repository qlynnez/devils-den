package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.Escalada;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.SelecaoPeloContexto;
import com.devilsden.criaturas.noite.SelecaoPeloContexto.Contexto;
import com.devilsden.criaturas.noite.Sorte;

import org.junit.jupiter.api.Test;

/**
 * A ESCALADA, A MEMÓRIA E A SELEÇÃO PELO CONTEXTO (a V5, pacote 1, 20/11/2026; a lista da V5, V5-02, V5-03, V5-10, V5-20 a V5-23): as contas
 * puras do degrau, da contagem, da noite pesada (1.000 noites seguidas), do grupo, da atração e da escolha da semente (a da V2, pelo filtro
 * do contexto do diretor).
 */
class EscaladaEMemoriaTest {
	@Test
	void oDegrauSobeContaEDesceDepoisDaMorte() {
		assertEquals(2, Escalada.proximoDegrau(1, true, false));
		assertEquals(1, Escalada.proximoDegrau(1, false, false), "a noite que não contou não sobe");
		assertEquals(4, Escalada.proximoDegrau(5, true, true), "pego: a seguinte um abaixo");
		assertEquals(2, Escalada.proximoDegrau(2, true, true), "nunca abaixo de 2 depois da 1ª");
		assertEquals(2, Escalada.proximoDegrau(1, false, true));
		assertEquals(3, Escalada.degrauDaNoite(3, ParametrosDaNoite.NORMAL, 0));
		assertEquals(4, Escalada.degrauDaNoite(3, ParametrosDaNoite.DIFICIL, 0), "o Difícil um à frente");
		assertEquals(5, Escalada.degrauDaNoite(3, ParametrosDaNoite.NORMAL, 2), "a atração +2");
		assertEquals(5, Escalada.degrauDaNoite(3, ParametrosDaNoite.NORMAL, 7), "a atração com o teto 2");
	}

	@Test
	void aNoiteSoContaComNoventaPorCento() {
		int noite = ParametrosDaNoite.TIQUES_DA_NOITE;
		assertFalse(Escalada.contou((int) (noite * 0.89), false, false), "89% contou");
		assertTrue(Escalada.contou((int) Math.ceil(noite * 0.90), false, false), "90% não contou");
		assertFalse(Escalada.contou(noite, true, false), "o Pacífico contou");
		assertFalse(Escalada.contou(noite, false, true), "o comando de tempo contou");
	}

	@Test
	void aNoitePesadaUmaEmCincoANoveNuncaSeguidas() {
		for (int jogador = 0; jogador < 20; jogador++) {
			Sorte s = new Sorte(Genomas.mistura(0xBEEFL + jogador));
			int degrau = 1;
			int contadas = 0;
			int proxima = -1;
			int ultima = -1000;
			int pesadas = 0;
			int desdeN4 = 0;
			boolean anterior = false;
			for (int noite = 0; noite < 1000; noite++) {
				int dn = Escalada.degrauDaNoite(degrau, ParametrosDaNoite.NORMAL, 0);
				if (dn >= ParametrosDaNoite.PESADA_DESDE && proxima < 0) {
					proxima = Escalada.primeiraPesada(contadas, s);
				}
				boolean pesada = Escalada.pesada(dn, contadas, proxima, ultima);
				if (pesada) {
					assertTrue(dn >= ParametrosDaNoite.PESADA_DESDE, "pesada antes da N4");
					assertFalse(anterior, "duas pesadas seguidas na noite " + noite);
					pesadas++;
					ultima = contadas;
					proxima = Escalada.proximaPesada(contadas, s);
				}
				if (dn >= ParametrosDaNoite.PESADA_DESDE) {
					desdeN4++;
				}
				anterior = pesada;
				contadas++;
				degrau = Escalada.proximoDegrau(degrau, true, false);
			}
			double fracao = pesadas / (double) desdeN4;
			assertTrue(fracao >= 1.0 / 9 && fracao <= 1.0 / 5, "a fração das pesadas: " + fracao);
		}
	}

	@Test
	void oTetoDoGrupoEAAtracao() {
		assertEquals(1, Escalada.tetoDoGrupo(1, 1));
		assertEquals(2, Escalada.tetoDoGrupo(1, 2));
		assertEquals(2, Escalada.tetoDoGrupo(1, 3));
		assertEquals(3, Escalada.tetoDoGrupo(1, 4));
		assertEquals(3, Escalada.tetoDoGrupo(1, 9), "o teto 3");
		assertEquals(2, Escalada.tetoDoGrupo(2, 1), "a pesada sozinho: as 2 dela");
		assertEquals(1, Escalada.ficou(0, true));
		assertEquals(2, Escalada.ficou(2, true), "o teto +2");
		assertEquals(0, Escalada.ficou(2, false), "mudou de lugar: zera");
	}

	@Test
	void aMemoriaNuncaRepeteAAssinatura() {
		// a escolha da V2 pela seleção do diretor: mil noites, nenhuma assinatura repetida para o mesmo jogador
		Assinaturas.Memoria m = new Assinaturas.Memoria();
		Set<Long> vistas = new HashSet<>();
		for (int noite = 0; noite < 1000; noite++) {
			SelecaoPeloContexto.Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(noite), Contexto.livre(1 + noite % 12), m);
			assertTrue(vistas.add(e.assinatura()), "repetiu na noite " + noite);
			assertEquals(Assinaturas.de(Genomas.sortear(e.semente())), e.assinatura(), "a assinatura não é a da semente");
			m.viu(e.assinatura());
		}
	}

	@Test
	void oContextoPedeAQueServe() {
		assertNull(SelecaoPeloContexto.filtro(Contexto.livre(3)), "ao ar livre e no chão, nada a pedir");
		Predicate<Genoma> alto = SelecaoPeloContexto.filtro(new Contexto(false, 99, true, false, 5));
		Predicate<Genoma> buraco = SelecaoPeloContexto.filtro(new Contexto(true, 3, false, true, 5));
		Predicate<Genoma> corredor = SelecaoPeloContexto.filtro(new Contexto(true, 0.8, false, false, 5));
		double teto = ParametrosDaNoite.PEGADA_POR_CORREDOR * 0.8;
		for (int k = 0; k < 2000; k++) {
			Genoma g = Genomas.sortear(Genomas.mistura(7000L + k));
			assertEquals(g.escalador(), alto.test(g), "no alto, o filtro não é a que escala");
			if (buraco.test(g)) {
				assertTrue(g.cavadora() && !g.gigante() && g.pegada() <= ParametrosDaNoite.PEGADA_POR_CORREDOR * 3, "no buraco, a que não cava");
			}
			if (corredor.test(g)) {
				assertTrue(!g.gigante() && g.pegada() <= teto, "no corredor, a larga ou a gigante");
			}
		}
		Assinaturas.Memoria m = new Assinaturas.Memoria();
		for (int k = 0; k < 300; k++) {
			Contexto ctx = new Contexto(true, 1.0, k % 2 == 0, k % 3 == 0, 3 + k % 8);
			SelecaoPeloContexto.Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(9000L + k), ctx, m);
			Genoma g = Genomas.sortear(e.semente());
			assertTrue(e.porque().contains("folga contexto") || SelecaoPeloContexto.filtro(ctx).test(g),
					"a escolha não serve ao contexto sem dizer a folga: " + e.porque());
		}
	}
}
