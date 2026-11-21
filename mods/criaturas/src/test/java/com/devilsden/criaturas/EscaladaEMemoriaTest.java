package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;
import com.devilsden.criaturas.noite.Escalada;
import com.devilsden.criaturas.noite.EstadoDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.SelecaoPeloContexto;
import com.devilsden.criaturas.noite.SelecaoPeloContexto.Contexto;
import com.devilsden.criaturas.noite.Sorte;

import org.junit.jupiter.api.Test;

/**
 * A ESCALADA, A MEMÓRIA E A SELEÇÃO PELO CONTEXTO (a V5, pacote 1, 20/11/2026; a lista da V5, V5-02, V5-03, V5-10, V5-20 a V5-23): as contas
 * puras do degrau, da contagem, da noite pesada (1.000 noites seguidas), do grupo, da atração e da escolha da semente (a da V2, pelo filtro
 * do contexto do diretor). Os consertos da revisão independente (21/11/2026): a silenciosa pela noite do calendário, não pelo degrau; o
 * relógio que volta esquece as contas e as sementes.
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
		Predicate<Genoma> alto = SelecaoPeloContexto.filtro(new Contexto(false, 99, true, false, 5, 5));
		Predicate<Genoma> buraco = SelecaoPeloContexto.filtro(new Contexto(true, 3, false, true, 5, 5));
		Predicate<Genoma> corredor = SelecaoPeloContexto.filtro(new Contexto(true, 0.8, false, false, 5, 5));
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
			Contexto ctx = new Contexto(true, 1.0, k % 2 == 0, k % 3 == 0, 3 + k % 8, 3 + k % 8);
			SelecaoPeloContexto.Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(9000L + k), ctx, m);
			Genoma g = Genomas.sortear(e.semente());
			assertTrue(e.porque().contains("folga contexto") || SelecaoPeloContexto.filtro(ctx).test(g),
					"a escolha não serve ao contexto sem dizer a folga: " + e.porque());
		}
	}

	/**
	 * A silenciosa nunca nas 2 primeiras noites DE VERDADE (a revisão independente, 21/11/2026: o achado 0 de "criatura-nucleo"). Na 2ª noite,
	 * o jogador que fica na base (a atração +1) chega ao degrau 3 no Normal e ao 4 no Difícil, e também depois de morrer na 1ª (o piso 2,
	 * mais a atração): o filtro da silenciosa é pela noite do calendário (as noites abertas), e o degrau segue só no peso. Na 3ª, ela volta a
	 * ser possível.
	 */
	@Test
	void aSilenciosaNuncaNasDuasPrimeirasNoitesDeVerdade() {
		int[][] casos = { { ParametrosDaNoite.NORMAL, 0 }, { ParametrosDaNoite.DIFICIL, 0 }, { ParametrosDaNoite.NORMAL, 1 } };
		for (int[] caso : casos) {
			int dificuldade = caso[0];
			boolean morreuNaPrimeira = caso[1] == 1;
			EstadoDaNoite.Jogador ej = new EstadoDaNoite.Jogador();
			// a 1ª noite: longe de qualquer âncora; contada (presente) e, num dos casos, pego
			ej.abrirNoite(false, dificuldade);
			assertEquals(1, ej.noiteDoCalendario(), "a 1ª noite do calendário");
			ej.degrau = Escalada.proximoDegrau(ej.degrau, true, morreuNaPrimeira);
			// a 2ª: parado na base (a ≤ 64 da âncora da 1ª)
			ej.abrirNoite(true, dificuldade);
			assertEquals(2, ej.noiteDoCalendario(), "a 2ª noite do calendário");
			assertTrue(ej.degrauDaNoite >= 3, "o caso não infla o degrau: " + ej.degrauDaNoite);
			int silenciosas = contarSilenciosas(ej, 4000, 0x51_1E_0000L);
			assertEquals(0, silenciosas, "a silenciosa na 2ª noite de verdade (o degrau " + ej.degrauDaNoite + ", dificuldade " + dificuldade
					+ (morreuNaPrimeira ? ", morto na 1ª" : "") + ")");
			// a 3ª: já pode
			ej.degrau = Escalada.proximoDegrau(ej.degrau, true, false);
			ej.abrirNoite(true, dificuldade);
			assertEquals(3, ej.noiteDoCalendario());
			assertTrue(contarSilenciosas(ej, 4000, 0x51_1E_8000L) > 0, "a silenciosa nunca na 3ª noite: o filtro barra demais");
		}
	}

	/** Quantas das {@code n} escolhas do diretor para a noite aberta do jogador saem silenciosas (a memória vazia a cada uma). */
	static int contarSilenciosas(EstadoDaNoite.Jogador ej, int n, long sal) {
		int silenciosas = 0;
		for (int k = 0; k < n; k++) {
			Contexto ctx = Contexto.livre(ej.degrauDaNoite, ej.noiteDoCalendario());
			SelecaoPeloContexto.Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(sal + k), ctx, new Assinaturas.Memoria());
			if (Genomas.sortear(e.semente()).temperamento() == Temperamento.SILENCIOSA) {
				silenciosas++;
			}
		}
		return silenciosas;
	}

	/**
	 * O relógio que volta (o /time set do 1.20.1 é absoluto: o day vai a 1.000, o dia 0; a revisão independente, 21/11/2026: o achado 0 de
	 * "diretor-da-noite"): a conta já fechada da noite 0 se esquece (a noite que vem, do mesmo número, abre de novo) e a semente de cada vaga
	 * dessa noite em diante também (a criatura passa de novo pela escolha da V2, com a memória). A conta de uma noite de antes fica.
	 */
	@Test
	void oRelogioQueVoltaEsqueceAsContasEAsSementes() {
		EstadoDaNoite estado = new EstadoDaNoite();
		UUID a = new UUID(1L, 2L);
		UUID b = new UUID(3L, 4L);
		EstadoDaNoite.Jogador ja = estado.jogador(a);
		ja.diaDaConta = 0L;
		ja.fechada = true;
		assertEquals(111L, estado.registroDaVaga(a, Vaga.PRINCIPAL, 0L, () -> 111L).semente);
		assertEquals(112L, estado.registroDaVaga(a, Vaga.SEGUNDA, 0L, () -> 112L).semente);
		EstadoDaNoite.Jogador jb = estado.jogador(b);
		jb.diaDaConta = 5L;
		jb.fechada = true;
		assertEquals(555L, estado.registroDaVaga(b, Vaga.PRINCIPAL, 5L, () -> 555L).semente);
		// o /time set day no dia 1: o relógio volta ao dia 0
		estado.voltouORelogio(0L);
		assertEquals(Long.MIN_VALUE, ja.diaDaConta, "a conta fechada da noite 0 não se esqueceu: a noite que vem não abre");
		assertEquals(Long.MIN_VALUE, jb.diaDaConta, "a conta da noite 5 (à frente do relógio) não se esqueceu");
		assertEquals(222L, estado.registroDaVaga(a, Vaga.PRINCIPAL, 0L, () -> 222L).semente, "a PRINCIPAL repetiu a semente da noite 0");
		assertEquals(223L, estado.registroDaVaga(a, Vaga.SEGUNDA, 0L, () -> 223L).semente, "a SEGUNDA repetiu a semente da noite 0");
		assertEquals(556L, estado.registroDaVaga(b, Vaga.PRINCIPAL, 5L, () -> 556L).semente, "a vaga da noite 5 repetiu a semente");
		// o relógio que volta só até o dia 3: a conta da noite 2 fica
		EstadoDaNoite.Jogador jc = estado.jogador(new UUID(5L, 6L));
		jc.diaDaConta = 2L;
		jc.fechada = true;
		estado.voltouORelogio(3L);
		assertEquals(2L, jc.diaDaConta, "a conta de antes do dia do relógio mudou");
	}
}
