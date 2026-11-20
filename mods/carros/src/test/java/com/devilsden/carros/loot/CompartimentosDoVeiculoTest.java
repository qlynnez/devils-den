package com.devilsden.carros.loot;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.loot.Compartimento.Zona;

/**
 * O LADO DO CLIQUE (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a lista-l2.md, seções 1 e 2): conta pura. Para cada tipo do pacote 1, em
 * 5 rumos (os 4 e um torto, 37°) e de rodas para cima, o clique logo atrás da traseira abre o compartimento de trás (ou o de qualquer lado,
 * ou nada: a traseira do tanque), e o clique no lado da frente abre o da frente (ou o de qualquer lado, ou nada: a frente do blindado). Os
 * acessórios mudam o compartimento (a capota, o xadrez, os caixotes, o baú da moto, o shelter); os fora não abrem nada.
 */
class CompartimentosDoVeiculoTest {
	/** Os 23 tipos do pacote 1 (o CARRO, o SERVICO, o ONIBUS, o CAMINHAO, a MOTO, a BICICLETA e o MILITAR). */
	static final Set<TipoDeCarro.Categoria> DO_PACOTE_1 = EnumSet.of(TipoDeCarro.Categoria.CARRO, TipoDeCarro.Categoria.SERVICO,
			TipoDeCarro.Categoria.ONIBUS, TipoDeCarro.Categoria.CAMINHAO, TipoDeCarro.Categoria.MOTO, TipoDeCarro.Categoria.BICICLETA,
			TipoDeCarro.Categoria.MILITAR);
	static final float[] RUMOS = {0, 90, 180, 270, 37};

	static Carro carro(TipoDeCarro t, float rumo, float rolagem, int extras) {
		return new Carro(t, 100.5, -40.5, 64, rumo, 0, rolagem, Postura.Apoio.CHAO, 0xA8AAAC, -1, 0, 0, 0, -1, -1, 0, extras, 0, 0L);
	}

	/** O ponto do mundo do clique: 'z' em blocos do meio, ao longo do comprimento (+ atrás), 'x' para o lado, na meia altura. */
	static double[] ponto(Carro c, double x, double z) {
		return CompartimentosDoVeiculo.noMundo(c, x, 0.6, z);
	}

	@Nullable
	static Compartimento esperado(List<Compartimento> ks, Zona lado) {
		for (Compartimento k : ks) {
			if (k.zona() == lado || k.zona() == Zona.TODAS) {
				return k;
			}
		}
		return null;
	}

	@Test
	void porTrasEPelaFrenteEmTodoRumo() {
		int casos = 0;
		List<String> sem = new ArrayList<>();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!DO_PACOTE_1.contains(t.categoria)) {
				continue;
			}
			List<Compartimento> ks = CompartimentosDoVeiculo.de(t, 0);
			if (ks.isEmpty()) {
				sem.add(t.nome());
			}
			double meio = t.comprimento / 32.0;
			double lado = t.largura / 32.0 + 0.3;
			for (float rolagem : new float[] {0, 180}) {
				for (float rumo : RUMOS) {
					Carro c = carro(t, rumo, rolagem, 0);
					double[] tras = ponto(c, 0, meio + 0.3);
					double[] frente = ponto(c, lado, -meio + 0.4);
					assertEquals(esperado(ks, Zona.TRAS), CompartimentosDoVeiculo.doClique(c, tras[0], tras[1], tras[2]),
							t.nome() + " por trás, rumo " + rumo + ", rolagem " + rolagem);
					assertEquals(esperado(ks, Zona.FRENTE), CompartimentosDoVeiculo.doClique(c, frente[0], frente[1], frente[2]),
							t.nome() + " pela frente, rumo " + rumo + ", rolagem " + rolagem);
					casos += 2;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d cliques conferidos; sem um dentro no pacote 1: %s%n", casos, sem);
		assertEquals(List.of("bicicleta", "caca", "reboque_militar"), sem, "os fora do pacote 1 (a lista-l2.md, seção 2)");
	}

	@Test
	void oRumoGiraOLado() {
		// rumo 0: a frente aponta para o sul (+z do mundo), a traseira para o norte; rumo 90: a frente para o oeste (o yaw do jogo)
		Carro sul = carro(TipoDeCarro.SEDA, 0, 0, 0);
		assertEquals("portamalas", CompartimentosDoVeiculo.doClique(sul, sul.x(), 64.6, sul.z() - 2.4).nome(), "rumo 0: o norte é a traseira");
		assertEquals("portaluvas", CompartimentosDoVeiculo.doClique(sul, sul.x() + 1.2, 64.6, sul.z() + 1.0).nome(), "rumo 0: o sul é a frente");
		Carro oeste = carro(TipoDeCarro.SEDA, 90, 0, 0);
		assertEquals("portamalas", CompartimentosDoVeiculo.doClique(oeste, oeste.x() + 2.4, 64.6, oeste.z()).nome(), "rumo 90: o leste é a traseira");
		assertEquals("portaluvas", CompartimentosDoVeiculo.doClique(oeste, oeste.x() - 1.0, 64.6, oeste.z() + 1.2).nome(),
				"rumo 90: o oeste é a frente");
	}

	@Test
	void osAcessoriosMudamOCompartimento() {
		TipoDeCarro dupla = TipoDeCarro.PICAPE_DUPLA;
		assertEquals("cacamba", tras(dupla, 0).nome());
		assertEquals("portamalas", tras(dupla, dupla.bit("capota")).nome(), "a capota fecha a caçamba: o porta-malas");
		assertEquals("xadrez", tras(dupla, dupla.bit("xadrez") | dupla.bit("capota")).nome(), "o camburão: o xadrez");
		TipoDeCarro aberto = TipoDeCarro.CAMINHAO_ABERTO;
		assertEquals("cacamba", tras(aberto, 0).nome());
		assertEquals("carga", tras(aberto, aberto.bit("caixotes")).nome());
		assertEquals("carga", tras(aberto, aberto.bit("lona")).nome());
		TipoDeCarro moto = TipoDeCarro.MOTO;
		assertEquals("banco", tras(moto, 0).nome(), "a moto sem baú: o banco de qualquer lado");
		assertEquals("bauleto", tras(moto, moto.bit("bau")).nome());
		assertEquals("entrega", tras(moto, moto.bit("entrega")).nome());
		assertEquals("banco", frente(moto, moto.bit("bau")).nome());
		TipoDeCarro shelter = TipoDeCarro.CAMINHAO_COM_SHELTER;
		assertNull(tras(shelter, 0), "sem o shelter, a carroceria não guarda");
		assertEquals("shelter", tras(shelter, shelter.bit("shelter")).nome());
		assertEquals("cabine", frente(shelter, 0).nome());
		assertNull(tras(TipoDeCarro.CAMINHAO_TANQUE, 0), "o tanque é líquido");
		assertEquals("cabine", frente(TipoDeCarro.CAMINHAO_TANQUE, 0).nome());
		assertNull(frente(TipoDeCarro.BLINDADO, 0), "o blindado só abre a rampa");
		assertEquals("rampa", tras(TipoDeCarro.BLINDADO, 0).nome());
		assertEquals("salao", frente(TipoDeCarro.ONIBUS, 0).nome());
		assertEquals("salao", tras(TipoDeCarro.ONIBUS, 0).nome());
	}

	@Test
	void osDoPacote2EOsForaNaoAbrem() {
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!DO_PACOTE_1.contains(t.categoria)) {
				assertTrue(CompartimentosDoVeiculo.de(t, -1).isEmpty(), t.nome() + " é do pacote 2");
			}
		}
		Carro bici = carro(TipoDeCarro.BICICLETA, 0, 0, 0);
		assertNull(CompartimentosDoVeiculo.doClique(bici, bici.x(), 64.5, bici.z()));
	}

	@Test
	void asTelasEOsLugares() {
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (Compartimento k : CompartimentosDoVeiculo.de(t, -1)) {
				assertEquals(k.lugares(), CompartimentosDoVeiculo.tela(k.lugares()), t.nome() + " " + k.nome() + ": uma das 4 telas");
				assertNotNull(k.titulo());
			}
		}
		assertEquals(5, CompartimentosDoVeiculo.tela(0));
		assertEquals(9, CompartimentosDoVeiculo.tela(6));
		assertEquals(27, CompartimentosDoVeiculo.tela(54));
	}

	@Test
	void oModeloEOMundoSaoInversos() {
		Carro c = carro(TipoDeCarro.CAMINHAO_BAU, 37, 12, 0);
		double[] m = {0.7, 1.1, -2.3};
		double[] w = CompartimentosDoVeiculo.noMundo(c, m[0], m[1], m[2]);
		assertArrayEquals(m, CompartimentosDoVeiculo.noModelo(c, w[0], w[1], w[2]), 1e-9);
	}

	static Compartimento tras(TipoDeCarro t, int extras) {
		Carro c = carro(t, 0, 0, extras);
		double[] p = ponto(c, 0, t.comprimento / 32.0 + 0.3);
		return CompartimentosDoVeiculo.doClique(c, p[0], p[1], p[2]);
	}

	static Compartimento frente(TipoDeCarro t, int extras) {
		Carro c = carro(t, 0, 0, extras);
		double[] p = ponto(c, t.largura / 32.0 + 0.3, -t.comprimento / 32.0 + 0.4);
		return CompartimentosDoVeiculo.doClique(c, p[0], p[1], p[2]);
	}
}
