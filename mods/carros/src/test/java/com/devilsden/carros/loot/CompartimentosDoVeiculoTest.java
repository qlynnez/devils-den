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

import com.devilsden.carros.Articulados;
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

	/**
	 * OS FORA (o pacote 2, 20/11/2026; a lista-l2.md, a seção 3): com todos os acessórios ligados, só não guardam os sem um dentro: a
	 * bicicleta, o caça e o reboque; o vagão-tanque, a gôndola e a plataforma; as asas, a deriva, o profundor e o motor dos aviões e a cauda
	 * do teco-teco e do bimotor (25 seções); a empilhadeira, o patinete, o gerador, a carroça e a bicicleta infantil; e 27 das 31 peças.
	 */
	@Test
	void soOsSemUmDentroFicamFora() {
		List<String> fora = new ArrayList<>();
		int[] porCategoria = new int[TipoDeCarro.Categoria.values().length];
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (CompartimentosDoVeiculo.de(t, -1).isEmpty()) {
				fora.add(t.nome());
				porCategoria[t.categoria.ordinal()]++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d tipos fora de %d: %s%n", fora.size(), TipoDeCarro.values().length, fora);
		assertEquals(1, porCategoria[TipoDeCarro.Categoria.BICICLETA.ordinal()]);
		assertEquals(2, porCategoria[TipoDeCarro.Categoria.MILITAR.ordinal()], "o caça e o reboque");
		assertEquals(3, porCategoria[TipoDeCarro.Categoria.TREM.ordinal()], "o tanque, a gôndola e a plataforma");
		assertEquals(0, porCategoria[TipoDeCarro.Categoria.CARGA.ordinal()], "os contêineres guardam");
		assertEquals(25, porCategoria[TipoDeCarro.Categoria.AVIAO.ordinal()], "as 25 seções sem um dentro");
		assertEquals(5, porCategoria[TipoDeCarro.Categoria.MAQUINA.ordinal()], "as 5 máquinas sem um dentro");
		assertEquals(27, porCategoria[TipoDeCarro.Categoria.PECA.ordinal()], "as 27 peças soltas");
		for (String n : List.of("vagao_tanque", "gondola", "plataforma", "empilhadeira", "patinete", "gerador_de_solo", "carroca_de_catador",
				"bicicleta_infantil", "aviao_tt_cauda", "aviao_tt_cauda_b", "aviao_bm_cauda", "aviao_jm_motor", "aviao_jl_asa_ext_longa", "truque")) {
			assertTrue(fora.contains(n), n + " fica fora");
		}
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (t.aviao() && fora.contains(t.nome())) {
				String n = t.nome();
				assertTrue(n.contains("_asa") && !n.contains("tonel") || n.contains("deriva") || n.contains("profundor") || n.contains("motor")
						|| n.startsWith("aviao_tt_cauda") || n.equals("aviao_bm_cauda"), n + ": só as asas, a deriva, o profundor, o motor e as caudas pequenas");
			}
		}
		Carro bici = carro(TipoDeCarro.BICICLETA, 0, 0, 0);
		assertNull(CompartimentosDoVeiculo.doClique(bici, bici.x(), 64.5, bici.z()));
	}

	/**
	 * O AVIÃO PELA ALTURA (o pacote 2): nas seções dos jatos, o clique abaixo do piso abre o porão e o de cima, a cabine, o bagageiro de mão
	 * ou a cozinha de bordo; no tonel da asa, embaixo não abre nada. Em 5 rumos e com a seção virada (o tonel da montagem: o rumo + 180, a
	 * inclinação ao contrário). O turbo-hélice e as cabines pequenas abrem o mesmo de qualquer altura.
	 */
	@Test
	void oAviaoPelaAltura() {
		int casos = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.aviao()) {
				continue;
			}
			List<Compartimento> ks = CompartimentosDoVeiculo.de(t, 0);
			if (ks.isEmpty()) {
				continue;
			}
			Integer piso = CompartimentosDoVeiculo.piso(t);
			for (float rumo : RUMOS) {
				for (float inclinacao : new float[] {0, 6, -6}) {
					Carro c = new Carro(t, 100.5, -40.5, 64, rumo, inclinacao, 0, Postura.Apoio.CHAO, 0xA8AAAC, -1, 0, 0, 0, -1, -1, 0, 0, 0, 0L);
					for (double z : new double[] {-1.0, 0, 1.0}) {
						double[] baixo = CompartimentosDoVeiculo.noMundo(c, 0.4, -1.0, z);
						double[] cima = CompartimentosDoVeiculo.noMundo(c, 0.4, 0.5, z);
						Compartimento kb = CompartimentosDoVeiculo.doClique(c, baixo[0], baixo[1], baixo[2]);
						Compartimento kc = CompartimentosDoVeiculo.doClique(c, cima[0], cima[1], cima[2]);
						if (piso == null) {
							assertEquals(ks.get(0), kb, t.nome() + ": sem porão, o mesmo de qualquer altura");
							assertEquals(ks.get(0), kc, t.nome());
							assertEquals(Zona.TODAS, ks.get(0).zona(), t.nome());
						} else {
							assertEquals(esperado(ks, Zona.BAIXO), kb, t.nome() + " embaixo, rumo " + rumo + ", inclinação " + inclinacao);
							assertEquals(esperado(ks, Zona.CIMA), kc, t.nome() + " em cima, rumo " + rumo + ", inclinação " + inclinacao);
							assertNotNull(kc, t.nome() + ": em cima sempre há o que abrir");
						}
						casos += 2;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d cliques nas seções de avião conferidos%n", casos);
		assertEquals("porao", baixo(TipoDeCarro.AVIAO_JM_TONEL_A).nome());
		assertEquals("bagageiro", cima(TipoDeCarro.AVIAO_JM_TONEL_A).nome());
		assertEquals("porao", baixo(TipoDeCarro.AVIAO_JL_NARIZ).nome());
		assertEquals("cabine", cima(TipoDeCarro.AVIAO_JL_NARIZ).nome());
		assertEquals("cozinha", cima(TipoDeCarro.AVIAO_JR_CAUDA).nome());
		assertEquals("porao", baixo(TipoDeCarro.AVIAO_JR_CAUDA).nome());
		assertNull(baixo(TipoDeCarro.AVIAO_JM_TONEL_ASA), "o tonel da asa: embaixo, a caixa da asa");
		assertEquals("bagageiro", cima(TipoDeCarro.AVIAO_JM_TONEL_ASA).nome());
		assertEquals("bagageiro", baixo(TipoDeCarro.AVIAO_TR_TONEL_A).nome(), "o turbo-hélice não tem porão embaixo");
		assertEquals("cabine", baixo(TipoDeCarro.AVIAO_TT_CABINE).nome());
		// o porão do tonel é maior que o bagageiro de mão; o do nariz, menor
		assertEquals(27, baixo(TipoDeCarro.AVIAO_JM_TONEL_B).lugares());
		assertEquals(18, cima(TipoDeCarro.AVIAO_JM_TONEL_B).lugares());
		assertEquals(18, baixo(TipoDeCarro.AVIAO_JM_NARIZ).lugares());
		// a seção de cabeça para baixo (a rolagem 180): o porão fica em cima, e o clique de cima o abre
		Carro virado = new Carro(TipoDeCarro.AVIAO_JM_TONEL_A, 0.5, 0.5, 64, 0, 0, 180, Postura.Apoio.CHAO, 0, -1, 0, 0, 0, -1, -1, 0, 0, 0, 0L);
		assertEquals("porao", CompartimentosDoVeiculo.doClique(virado, 0.9, 64.0 + 1.0, 0.5).nome());
	}

	/** OS TRENS, OS CONTÊINERES, AS MÁQUINAS E AS PEÇAS (o pacote 2): por trás e pela frente, com e sem o acessório que põe o compartimento. */
	@Test
	void osTrensOsConteineresEAsMaquinas() {
		assertEquals("cabine", frente(TipoDeCarro.LOCOMOTIVA, 0).nome());
		assertNull(tras(TipoDeCarro.LOCOMOTIVA, 0), "atrás da cabine, a casa de máquinas");
		assertEquals("carga", tras(TipoDeCarro.VAGAO_FECHADO, 0).nome());
		assertEquals("carga", frente(TipoDeCarro.VAGAO_FECHADO, 0).nome());
		assertEquals("salao", frente(TipoDeCarro.VAGAO_DO_METRO, 0).nome());
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.CONTEINER_20, TipoDeCarro.CONTEINER_40}) {
			assertEquals("carga", tras(t, 0).nome(), t.nome() + ": a porta de trás");
			assertNull(frente(t, 0), t.nome() + ": a frente é a parede");
			assertTrue(tras(t, 0).tampa(), t.nome() + ": a porta é a tampa (o sinal)");
		}
		assertEquals("cofre", tras(TipoDeCarro.CARRO_FORTE, 0).nome());
		assertEquals("cabine", frente(TipoDeCarro.CARRO_FORTE, 0).nome());
		assertEquals("compactador", tras(TipoDeCarro.CAMINHAO_DE_LIXO, 0).nome());
		assertEquals("armario", tras(TipoDeCarro.AMBULANCIA_DE_CAIXA, 0).nome());
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AUTO_ESCADA, TipoDeCarro.AUTO_RESGATE, TipoDeCarro.CCI_DO_AEROPORTO}) {
			assertEquals("armarios", tras(t, 0).nome(), t.nome());
			assertEquals("cabine", frente(t, 0).nome(), t.nome());
		}
		assertEquals("cacamba", tras(TipoDeCarro.PICAPE_DE_COMANDO, 0).nome());
		assertEquals("caixa", tras(TipoDeCarro.PICAPE_DE_COMANDO, TipoDeCarro.PICAPE_DE_COMANDO.bit("caixa")).nome());
		assertEquals("portamalas", tras(TipoDeCarro.HATCH_SEM_TETO, 0).nome());
		assertEquals("portaluvas", frente(TipoDeCarro.SEDA_SEM_TETO, 0).nome());
		assertEquals("salao", tras(TipoDeCarro.ONIBUS_ARTICULADO_TRAS, 0).nome());
		// a caixa do meio do de 3 partes (a frente F6 da rota nova, 28/11/2026): o salão, por trás e pela frente
		assertEquals("salao", tras(TipoDeCarro.ONIBUS_ARTICULADO_MEIO, 0).nome());
		assertEquals("salao", frente(TipoDeCarro.ONIBUS_ARTICULADO_MEIO, 0).nome());
		assertNull(tras(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, 0), "sem as caixas, a plataforma é aberta");
		assertEquals("caixas", tras(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, TipoDeCarro.AUTO_DE_LINHA_DO_METRO.bit("caixas")).nome());
		assertEquals("cabine", frente(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, 0).nome());
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.ESCADA_DE_EMBARQUE, TipoDeCarro.REBOCADOR_DE_AVIOES, TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA,
				TipoDeCarro.PERFURATRIZ}) {
			assertEquals("cabine", frente(t, 0).nome(), t.nome());
			assertNull(tras(t, 0), t.nome() + ": atrás da cabine não guarda");
		}
		assertEquals("cabine", tras(TipoDeCarro.PA_CARREGADEIRA, 0).nome());
		assertNull(frente(TipoDeCarro.PA_CARREGADEIRA, 0), "a frente da pá é a caçamba");
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.REACH_STACKER, TipoDeCarro.ESCAVADEIRA_HIDRAULICA, TipoDeCarro.AUTO_DE_LINHA}) {
			assertEquals("cabine", tras(t, 0).nome(), t.nome());
			assertEquals("cabine", frente(t, 0).nome(), t.nome());
		}
		// as que só guardam com o acessório
		assertNull(tras(TipoDeCarro.TRATOR_DE_BAGAGEM, 0), "o trator sem a cabine: o banco aberto");
		assertEquals("cabine", tras(TipoDeCarro.TRATOR_DE_BAGAGEM, TipoDeCarro.TRATOR_DE_BAGAGEM.bit("cabine")).nome());
		assertNull(tras(TipoDeCarro.CARRETA_DE_BAGAGEM, TipoDeCarro.CARRETA_DE_BAGAGEM.bit("lona")), "a lona sem as malas: vazia");
		assertEquals("malas", tras(TipoDeCarro.CARRETA_DE_BAGAGEM, TipoDeCarro.CARRETA_DE_BAGAGEM.bit("malas_meio")).nome());
		assertEquals("malas", frente(TipoDeCarro.ESTEIRA_DE_PORAO, TipoDeCarro.ESTEIRA_DE_PORAO.bit("malas_2")).nome());
		TipoDeCarro carreta = TipoDeCarro.CARRETA_DE_CONTEINER;
		assertNull(tras(carreta, 0));
		assertEquals("conteiner", tras(carreta, carreta.bit("conteiner")).nome());
		assertEquals("conteiner", frente(carreta, carreta.bit("conteiner_aberto")).nome());
		assertEquals("pallet", tras(carreta, carreta.bit("pallet")).nome());
		assertNull(tras(TipoDeCarro.PALETEIRA, TipoDeCarro.PALETEIRA.bit("pallet")), "o pallet vazio");
		assertEquals("carga", tras(TipoDeCarro.PALETEIRA, TipoDeCarro.PALETEIRA.bit("caixas")).nome());
		TipoDeCarro mp = TipoDeCarro.MOTO_DA_POLICIA;
		assertNull(tras(mp, 0), "a moto da polícia sem baú nem alforje");
		assertEquals("bauleto", tras(mp, mp.bit("bauleto") | mp.bit("alforje_d")).nome());
		assertEquals("alforjes", frente(mp, mp.bit("alforje_e")).nome());
		assertNull(tras(TipoDeCarro.BICICLETA_DEPENADA, TipoDeCarro.BICICLETA_DEPENADA.bit("cesta")));
		assertEquals("entrega", tras(TipoDeCarro.BICICLETA_DEPENADA, TipoDeCarro.BICICLETA_DEPENADA.bit("caixa")).nome());
		// as peças que guardam
		assertEquals("conteiner", tras(TipoDeCarro.PECA_CONTEINER, 0).nome());
		assertEquals("portamalas", frente(TipoDeCarro.PECA_METADE_TRASEIRA, 0).nome());
		assertEquals("portaluvas", tras(TipoDeCarro.PECA_METADE_DIANTEIRA, 0).nome());
		assertEquals("shelter", tras(TipoDeCarro.PECA_SHELTER, 0).nome());
	}

	/** Os cliques dos tipos do pacote 2 nos 5 rumos e de rodas para cima: o lado de trás e o da frente dão o compartimento da zona. */
	@Test
	void oPacote2EmTodoRumo() {
		int casos = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (DO_PACOTE_1.contains(t.categoria) || t.aviao()) {
				continue;
			}
			// todos os acessórios (os bits 0 a 23; os de cima são a variante da pintura 2)
			List<Compartimento> ks = CompartimentosDoVeiculo.de(t, 0xFFFFFF);
			double meio = t.comprimento / 32.0;
			double lado = t.largura / 32.0 + 0.3;
			for (float rolagem : new float[] {0, 180}) {
				for (float rumo : RUMOS) {
					Carro c = carro(t, rumo, rolagem, 0xFFFFFF);
					double[] tras = ponto(c, 0, meio + 0.3);
					double[] frente = ponto(c, lado, -meio + 0.4);
					assertEquals(esperado(ks, Zona.TRAS), CompartimentosDoVeiculo.doClique(c, tras[0], tras[1], tras[2]), t.nome() + " por trás, rumo " + rumo);
					assertEquals(esperado(ks, Zona.FRENTE), CompartimentosDoVeiculo.doClique(c, frente[0], frente[1], frente[2]),
							t.nome() + " pela frente, rumo " + rumo);
					casos += 2;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d cliques do pacote 2 (os trens, os contêineres, as máquinas, as peças) conferidos%n", casos);
		assertTrue(casos > 1000);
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

	/**
	 * O COMPARTIMENTO COERENTE COM A POSE (a frente F6 da rota nova, 28/11/2026; a F0, cortes-final.md, seção 6: "a tombada e a desengatada
	 * mantêm o compartimento coerente com a pose"): a caixa de trás do articulado deitada de lado (os dois lados, Articulados.deLado) e de nariz
	 * no chão (Articulados.narizNoChao), em 4 rumos, abre o salão clicada por fora em cada ponta e no meio, a meia altura do que ficou de pé; a
	 * de lado com a sanfona rasgada (o acessório) também. O clique volta ao modelo pela pose inteira (noModelo), e o modelo e o mundo são inversos.
	 */
	@Test
	void aDeTrasTombadaEADesengatadaAbremOSalao() {
		TipoDeCarro tt = TipoDeCarro.ONIBUS_ARTICULADO_TRAS;
		for (float rumo : new float[] {0, 90, 180, 270}) {
			for (int extras : new int[] {0, tt.bit("sanfona_rasgada")}) {
				Carro base = carro(tt, rumo, 0, extras);
				List<Carro> poses = List.of(Articulados.deLado(base, 1, 1.2), Articulados.deLado(base, -1, 1.2), Articulados.narizNoChao(base));
				for (Carro c : poses) {
					for (double z : new double[] {-3.5, 0, 3.5}) {
						// por cima do que ficou de pé: o lado de cima da de lado e o teto da de nariz no chão
						double[] p = CompartimentosDoVeiculo.noMundo(c, 0, 1.4, z);
						Compartimento k = CompartimentosDoVeiculo.doClique(c, p[0], p[1], p[2]);
						assertNotNull(k, tt.nome() + " no rumo " + rumo + ", a rolagem " + c.rolagem() + ", z " + z + ": sem compartimento");
						assertEquals("salao", k.nome());
						double[] m = CompartimentosDoVeiculo.noModelo(c, p[0], p[1], p[2]);
						assertEquals(z, m[2], 1e-6, "o modelo e o mundo não são inversos na pose");
					}
				}
			}
		}
	}

	/** O clique na seção de avião 1 bloco abaixo do eixo da fuselagem (abaixo do piso), no meio do comprimento. */
	static Compartimento baixo(TipoDeCarro t) {
		Carro c = carro(t, 0, 0, 0);
		double[] p = CompartimentosDoVeiculo.noMundo(c, 0.4, -1.0, 0);
		return CompartimentosDoVeiculo.doClique(c, p[0], p[1], p[2]);
	}

	/** O clique meio bloco acima do eixo (acima do piso). */
	static Compartimento cima(TipoDeCarro t) {
		Carro c = carro(t, 0, 0, 0);
		double[] p = CompartimentosDoVeiculo.noMundo(c, 0.4, 0.5, 0);
		return CompartimentosDoVeiculo.doClique(c, p[0], p[1], p[2]);
	}
}
