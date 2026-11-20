package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.Escalada;
import com.devilsden.criaturas.noite.MemoriaDoJogador;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.SelecaoPeloContexto;
import com.devilsden.criaturas.noite.SelecaoPeloContexto.Contexto;
import com.devilsden.criaturas.noite.SelecaoPeloContexto.Escolha;
import com.devilsden.criaturas.noite.Sorte;

import org.junit.jupiter.api.Test;

/**
 * A ESCALADA, A MEMÓRIA E A SELEÇÃO PELO CONTEXTO (a V5, pacote 1, 20/11/2026; a lista da V5, V5-02, V5-03, V5-10, V5-20 a V5-23): as contas
 * puras do degrau, da contagem, da noite pesada (1.000 noites seguidas), do grupo, da atração e da escolha da semente.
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
		// a assinatura larga (a da V2 terá ≥ 10^6 classes): mil noites, nenhuma repetida
		SelecaoPeloContexto.Filtros largos = filtros(c -> false, c -> false, c -> 0.9, c -> false, c -> false, c -> c);
		MemoriaDoJogador m = new MemoriaDoJogador();
		Set<Long> vistas = new HashSet<>();
		for (int noite = 0; noite < 1000; noite++) {
			Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(noite), Contexto.livre(3), m, largos);
			assertTrue(vistas.add(largos.assinatura(e.semente())), "repetiu na noite " + noite);
			m.lembrar(largos.assinatura(e.semente()));
		}
		// a provisória da V0 (60 classes): nenhuma repetida antes de esgotar
		MemoriaDoJogador p = new MemoriaDoJogador();
		Set<Long> provisorias = new HashSet<>();
		for (int noite = 0; noite < 40; noite++) {
			Escolha e = SelecaoPeloContexto.escolher(Genomas.mistura(77L + noite), Contexto.livre(3), p, SelecaoPeloContexto.PROVISORIOS);
			long a = Genomas.assinatura(e.semente());
			if (e.afrouxou() < 3) {
				assertTrue(provisorias.add(a), "a provisória repetiu antes de esgotar, na noite " + noite);
			}
			p.lembrar(a);
		}
	}

	@Test
	void oContextoEscolheAQuePede() {
		// metade escala, um quarto cava, um oitavo é gigante, um oitavo é silenciosa, a pegada vai de 0,8 a 1,6
		SelecaoPeloContexto.Filtros f = filtros(c -> (c & 1) == 0, c -> (c & 3) == 1, c -> 0.8 + ((c >>> 8) & 7) * 0.1, c -> (c & 7) == 3,
				c -> ((c >>> 4) & 7) == 5, c -> c);
		MemoriaDoJogador m = new MemoriaDoJogador();
		for (int k = 0; k < 500; k++) {
			long base = Genomas.mistura(1000L + k);
			Escolha alto = SelecaoPeloContexto.escolher(base, new Contexto(false, 99, true, false, 5), m, f);
			assertTrue(alto.afrouxou() > 0 || f.escala(alto.semente()), "no alto, a que não escala");
			Escolha buraco = SelecaoPeloContexto.escolher(base, new Contexto(true, 3, false, true, 5), m, f);
			assertTrue(buraco.afrouxou() > 0 || f.cava(buraco.semente()), "no buraco, a que não cava");
			Escolha dentro = SelecaoPeloContexto.escolher(base, new Contexto(true, 0.8, false, false, 5), m, f);
			double teto = ParametrosDaNoite.PEGADA_POR_CORREDOR * 0.8 + 1.0E-9;
			assertTrue(dentro.afrouxou() > 1 || (f.pegada(dentro.semente()) <= teto && !f.gigante(dentro.semente())), "no corredor, a larga: "
					+ f.pegada(dentro.semente()) + ", afrouxou " + dentro.afrouxou());
			Escolha n1 = SelecaoPeloContexto.escolher(base, Contexto.livre(1), m, f);
			assertFalse(f.silenciosa(n1.semente()), "a silenciosa na N1");
			Escolha n2 = SelecaoPeloContexto.escolher(base, Contexto.livre(2), m, f);
			assertFalse(f.silenciosa(n2.semente()), "a silenciosa na N2");
		}
	}

	interface Teste {
		boolean e(long c);
	}

	interface Numero {
		double de(long c);
	}

	interface Assinatura {
		long de(long c);
	}

	static SelecaoPeloContexto.Filtros filtros(Teste escala, Teste cava, Numero pegada, Teste gigante, Teste silenciosa, Assinatura assinatura) {
		return new SelecaoPeloContexto.Filtros() {
			@Override
			public boolean escala(long semente) {
				return escala.e(semente);
			}

			@Override
			public boolean cava(long semente) {
				return cava.e(semente);
			}

			@Override
			public double pegada(long semente) {
				return pegada.de(semente);
			}

			@Override
			public boolean gigante(long semente) {
				return gigante.e(semente);
			}

			@Override
			public boolean silenciosa(long semente) {
				return silenciosa.e(semente);
			}

			@Override
			public long assinatura(long semente) {
				return assinatura.de(semente);
			}
		};
	}
}
