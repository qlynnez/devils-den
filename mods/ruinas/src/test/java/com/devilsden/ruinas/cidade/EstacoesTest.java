package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Estacoes.Estacao;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais.Reserva;

/**
 * AS ESTAÇÕES DE PASSAGEIROS (M4A1b: Estacoes, nível 1, e PlantaDaEstacao, nível 2) conferem com o pedido do dono
 * ("estações de passageiros na superfície, raras, só nas cidades menores"; sem armazém, D4) e com o contrato técnico: só nas
 * vilas e raras, nenhum lote num trilho, a parada numa perna reta e cardeal com o trilho plano na plataforma, a rua de
 * acesso ligada à cruz da vila e subindo no máximo 1 em 3, as reservas longe dos outros trilhos e a ordem dos chunks.
 */
class EstacoesTest {
	private static final long[] SAIS = {11, 22, 33, 44, 55};
	/** A área de cada mundo: CELULAS × CELULAS quadrados de vila (98 × 98 km). */
	private static final int CELULAS = 48;
	private static final List<MundoDaFerrovia> MUNDOS = new ArrayList<>();
	private static final List<List<PlantaDaEstacao>> PLANTAS = new ArrayList<>();
	private static final int[] VILAS = new int[SAIS.length];
	private static final int[] CANDIDATAS = new int[SAIS.length];
	/** O mundo com MORROS (MundoDaFerrovia.morros, ±40): a ponta do ramal que o perfil alcança foge da altura desejada. */
	private static MundoDaFerrovia morros;
	private static final List<Estacao> TESTAS_DOS_MORROS = new ArrayList<>();
	private static final List<PlantaDaEstacao> PLANTAS_DOS_MORROS = new ArrayList<>();

	@BeforeAll
	static void medir() {
		for (int i = 0; i < SAIS.length; i++) {
			MundoDaFerrovia w = new MundoDaFerrovia(SAIS[i]);
			List<PlantaDaEstacao> plantas = new ArrayList<>();
			for (Povoado v : w.vilas(CELULAS)) {
				VILAS[i]++;
				CANDIDATAS[i] += w.ferrovias.estacoes().candidata(v) != null ? 1 : 0;
				PlantaDaEstacao p = w.estacao(v);
				if (p != null) {
					plantas.add(p);
				}
			}
			MUNDOS.add(w);
			PLANTAS.add(plantas);
		}
		morros = new MundoDaFerrovia(66, MundoDaFerrovia::morros);
		for (Povoado v : morros.vilas(CELULAS)) {
			Estacao e = morros.ferrovias.estacoes().candidata(v);
			if (e != null && e.tipo() == Estacoes.Tipo.TESTA) {
				TESTAS_DOS_MORROS.add(e);
			}
			PlantaDaEstacao p = morros.estacao(v);
			if (p != null) {
				PLANTAS_DOS_MORROS.add(p);
			}
		}
	}

	@Test
	void soNasVilasERaras() {
		int vilas = 0;
		int candidatas = 0;
		int testas = 0;
		int apeadeiros = 0;
		int paradas = 0;
		int comRua = 0;
		int plataformas = 0;
		int duas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			vilas += VILAS[i];
			candidatas += CANDIDATAS[i];
			for (PlantaDaEstacao p : PLANTAS.get(i)) {
				Estacao e = p.estacao();
				assertEquals(Povoados.Tipo.VILA, e.vila().tipo(), "estação fora de vila");
				if (e.tipo() == Estacoes.Tipo.TESTA) {
					testas++;
					assertEquals(Papel.RAMAL, e.trilho().papel());
					assertEquals(e.trilho().semente(), MUNDOS.get(i).ferrovias.ramal(e.vila()).semente(), "a estação de testa não é do ramal da vila");
				} else {
					paradas++;
					assertEquals(Papel.LINHA, e.trilho().papel());
				}
				int n = 0;
				for (Predio pr : p.predios()) {
					apeadeiros += pr.tipo() == Tipo.PRACA ? 1 : 0;
					n += pr.tipo() == Tipo.PLATAFORMA ? 1 : 0;
					assertTrue(pr.tipo() != Tipo.ARMAZEM, "armazém na estação (D4: os galpões só no pátio da metrópole)");
				}
				plataformas += n;
				duas += n == 2 ? 1 : 0;
				comRua += p.ruas().isEmpty() ? 0 : 1;
			}
		}
		int estacoes = testas + paradas;
		double area = SAIS.length * Math.pow(CELULAS * Povoados.CELULA_VILA / 1000.0, 2);
		System.out.printf(Locale.ROOT, "[medida] %d vilas; %d estações candidatas; %d estações (%.2f%% das vilas, %.2f por 100 km²): %d de testa (%d "
				+ "apeadeiros), %d paradas; %d com rua de acesso; %d plataformas (%d estações com duas)%n", vilas, candidatas, estacoes,
				100.0 * estacoes / vilas, 100 * estacoes / area, testas, apeadeiros, paradas, comRua, plataformas, duas);
		assertTrue(estacoes > 30, "só " + estacoes + " estações");
		assertTrue(100.0 * estacoes / vilas < 5, "estações demais: " + estacoes + " em " + vilas + " vilas (o dono pediu raras)");
		assertTrue(paradas > 0 && testas > paradas, "testas " + testas + ", paradas " + paradas);
	}

	@Test
	void nenhumLoteNumTrilho() {
		int colunas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDaEstacao p : PLANTAS.get(i)) {
				Estacao e = p.estacao();
				for (Predio pr : p.predios()) {
					int[] r = {pr.x0(), pr.z0(), pr.x1(), pr.z1()};
					for (Trilho t : w.ferrovias.trilhosPerto(r[0], r[1], r[2], r[3], 8)) {
						int[] ind = Povoados.indicesPerto(t.trecho(), r[0], r[1], r[2] + 1, r[3] + 1, 8);
						if (ind == null) {
							continue;
						}
						boolean proprio = t.semente() == e.trilho().semente();
						for (int x = r[0]; x <= r[2]; x++) {
							for (int z = r[1]; z <= r[3]; z++) {
								colunas++;
								double d = Math.abs(Povoados.posicao(t.trecho(), x + 0.5, z + 0.5, ind[0], ind[1]).lado());
								assertTrue(d >= (proprio ? 1.5 : Ferrovias.MEIA_LARGURA + 4) - 1e-9,
										"lote da estação a " + d + " do trilho " + t.papel() + " em " + x + "," + z + ": " + pr);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d colunas de lote de estação conferidas%n", colunas);
	}

	@Test
	void aParadaFicaNumaRetaCardinalComOTrilhoPlano() {
		int paradas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDaEstacao p : PLANTAS.get(i)) {
				Estacao e = p.estacao();
				if (e.tipo() != Estacoes.Tipo.PARADA) {
					continue;
				}
				paradas++;
				Perna perna = null;
				for (Perna pe : e.trilho().pernas()) {
					if (e.estacao() >= pe.s0() && e.estacao() <= pe.s0() + pe.comprimento()) {
						perna = pe;
					}
				}
				assertNotNull(perna);
				assertTrue(perna.octilinear() && (perna.rumo() / 4 & 1) == 0, "a parada fora de uma perna reta e cardeal");
				PerfilDoTrilho.Perfil perfil = w.perfil.perfil(e.trilho());
				double h = perfil.parada(e.estacao());
				assertFalse(Double.isNaN(h), "a parada sem o trecho plano no perfil");
				assertEquals(h, p.altura(), 1e-9);
				for (double s = e.estacao() - e.comprimento() / 2.0; s <= e.estacao() + e.comprimento() / 2.0; s += 2) {
					assertEquals(h, perfil.altura(s), 1e-6, "o trilho não fica plano na plataforma");
					assertEquals(PerfilDoTrilho.Obra.LEITO, perfil.obra(s));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d paradas com o trilho plano na plataforma%n", paradas);
	}

	/**
	 * A estação de testa fica no topo do lastro de verdade: o piso é a altura do PERFIL no fim do ramal, e o trilho é plano nela
	 * ao longo da plataforma. Nos morros, o perfil não alcança a altura desejada do ramal (alturaB) em parte das pontas: ali
	 * a estação usa a do perfil ou não existe (⛑ 07/10/2026, a revisão: o piso no alturaB deixava a plataforma até 14 blocos
	 * fora do trilho).
	 */
	@Test
	void aEstacaoDeTestaFicaNoTopoDoTrilho() {
		List<MundoDaFerrovia> mundos = new ArrayList<>(MUNDOS);
		List<List<PlantaDaEstacao>> plantas = new ArrayList<>(PLANTAS);
		mundos.add(morros);
		plantas.add(PLANTAS_DOS_MORROS);
		int testas = 0;
		for (int i = 0; i < mundos.size(); i++) {
			MundoDaFerrovia w = mundos.get(i);
			for (PlantaDaEstacao p : plantas.get(i)) {
				Estacao e = p.estacao();
				if (e.tipo() != Estacoes.Tipo.TESTA) {
					continue;
				}
				testas++;
				PerfilDoTrilho.Perfil perfil = w.perfil.perfil(e.trilho());
				double fim = e.trilho().trecho().comprimento();
				assertEquals(perfil.altura(fim), p.altura(), 1e-9, "a estação de testa fora do trilho: alturaB " + e.trilho().alturaB());
				for (double s = fim - e.comprimento() - 2; s <= fim; s += 2) {
					assertEquals(p.altura(), perfil.altura(s), 1e-6, "o trilho não fica plano na plataforma da testa");
				}
				for (Predio pr : p.predios()) {
					assertEquals(p.altura(), pr.piso(), 1e-9, "o lote da testa fora do piso: " + pr);
				}
			}
		}
		// nos morros, o caso que quebrava existe: a ponta do ramal longe da altura desejada
		int longe = 0;
		int longeComEstacao = 0;
		for (Estacao e : TESTAS_DOS_MORROS) {
			double hp = morros.perfil.perfil(e.trilho()).altura(e.trilho().trecho().comprimento());
			if (Math.abs(hp - e.trilho().alturaB()) > 0.5) {
				longe++;
				for (PlantaDaEstacao p : PLANTAS_DOS_MORROS) {
					longeComEstacao += p.estacao().vila().semente() == e.vila().semente() ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d estações de testa no topo do trilho; nos morros, %d candidatas de testa, %d com a ponta do "
				+ "ramal longe da altura desejada (%d delas com estação, na altura do perfil)%n", testas, TESTAS_DOS_MORROS.size(), longe, longeComEstacao);
		assertTrue(longe > 0, "os morros não pegam o caso da ponta longe da altura desejada");
	}

	@Test
	void aRuaDeAcessoLigaACruzDaVilaESobeNoMaximoUmEmTres() {
		int ruas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDaEstacao p : PLANTAS.get(i)) {
				Estacao e = p.estacao();
				if (p.ruas().isEmpty()) {
					continue;
				}
				Povoado v = e.vila();
				Trecho primeira = p.ruas().get(0);
				// começa na ponta da cruz da vila (a planta dela tem esse nó)
				assertEquals(v.raio(), (int) Math.round(v.distancia(primeira.a().x(), primeira.a().z())), "a rua não sai da ponta da cruz");
				assertNotNull(w.vila(v).esquina(primeira.a().x(), primeira.a().z()));
				Povoado antes = primeira.a();
				for (Trecho r : p.ruas()) {
					ruas++;
					assertTrue(r.rua());
					assertEquals(antes, r.a(), "a rua de acesso tem um buraco");
					antes = r.b();
					double ha = w.greide.altura(r, 0);
					double hb = w.greide.altura(r, r.comprimento());
					assertTrue(Math.abs(hb - ha) <= r.comprimento() * Greide.INCLINACAO_MAXIMA + 1e-6, "a rua de acesso sobe demais");
				}
				// e chega na frente da estação na altura do lote (o asfalto um abaixo do piso)
				assertEquals(p.altura() - 1, w.greide.alturaDoNo(antes), 1e-9);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d ruas de acesso de estação%n", ruas);
		assertTrue(ruas > 20);
	}

	@Test
	void asReservasFicamLongeDosOutrosTrilhos() {
		double menor = Double.MAX_VALUE;
		int reservas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDaEstacao p : PLANTAS.get(i)) {
				Estacao e = p.estacao();
				for (Reserva r : e.reservas()) {
					reservas++;
					assertTrue(w.ferrovias.reservasPerto(r.x0(), r.z0(), r.x0(), r.z0(), 0).contains(r), "a reserva da estação não é achada");
					for (Trilho t : w.ferrovias.trilhosPerto(r.x0(), r.z0(), r.x1(), r.z1(), 64)) {
						if (t.semente() == e.trilho().semente()) {
							continue;
						}
						for (int k = 0; k < t.trecho().xs().length; k++) {
							double d = r.distancia(t.trecho().xs()[k], t.trecho().zs()[k]);
							menor = Math.min(menor, d);
							assertTrue(d >= Ferrovias.MEIA_LARGURA + 4 - 1e-9, t.papel() + " a " + d + " de uma reserva de estação");
						}
					}
				}
				for (Predio pr : p.predios()) {
					boolean dentro = false;
					for (Reserva r : e.reservas()) {
						dentro |= r.x0() <= pr.x0() && pr.x1() <= r.x1() && r.z0() <= pr.z0() && pr.z1() <= r.z1();
					}
					assertTrue(dentro, "lote da estação fora das reservas: " + pr);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d reservas de estação; o outro trilho mais perto: %s%n", reservas,
				menor == Double.MAX_VALUE ? "nenhum a menos de 64 blocos" : String.format(Locale.ROOT, "a %.0f blocos", menor));
	}

	@Test
	void aOrdemNaoImporta() {
		List<Povoado> vilas = new ArrayList<>();
		for (PlantaDaEstacao p : PLANTAS.get(2)) {
			vilas.add(p.estacao().vila());
		}
		Collections.shuffle(vilas, new Random(9));
		MundoDaFerrovia w = new MundoDaFerrovia(SAIS[2]);
		Random r = new Random(4);
		for (int k = 0; k < 40; k++) {
			int x = r.nextInt(CELULAS * Povoados.CELULA_VILA);
			int z = r.nextInt(CELULAS * Povoados.CELULA_VILA);
			w.ferrovias.reservasPerto(x, z, x + 15, z + 15, 8);
		}
		Map<Long, PlantaDaEstacao> novas = new TreeMap<>();
		for (Povoado v : vilas) {
			novas.put(v.semente(), w.estacao(v));
		}
		for (PlantaDaEstacao a : PLANTAS.get(2)) {
			PlantaDaEstacao b = novas.get(a.estacao().vila().semente());
			assertNotNull(b, "a estação sumiu com a ordem");
			assertEquals(a.predios(), b.predios(), "os lotes da estação mudaram com a ordem");
			assertEquals(a.ruas().size(), b.ruas().size());
			assertEquals(a.estacao().reservas(), b.estacao().reservas());
		}
	}
}
