package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A SEÇÃO I DA 2ª PARTE DA FRENTE 4C (13/11/2026; o Carros sobre os contratos da 4R): o HELICÓPTERO DE RESGATE no heliponto do hospital
 * (Helipontos4C2) e o CARRO e a BICICLETA na garagem da casa (Garagens4C2), medidos nos mundos de teste (ComposicoesTest.mundo 11 e 22): o mínimo
 * do que define cada um (um zero na medida é defeito), o raro que fica raro, as conferências feitas por fora da conta (as células da Pegada na
 * laje e no ar, os esquis no H, as pontas das pás sobre a laje; o carro e a bicicleta dentro do cômodo, de frente ou de ré, encostada), a prova
 * no chunk (na RegraDa4C2 de antes, nada; com ela, o veículo novo na lista), a regra de antes da 4R (o contrato vazio, nada nasce) e a busca do
 * /dd (o que ela acha é o que o mundo põe). Os números vão no [medida] (o -i do gradle).
 */
class HelipontoEGaragem4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	static Planta planta(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
	}

	/** As cidades da amostra (as do Frente4C2Test: as metrópoles e as 60 primeiras vilas), com só as 'metropoles' primeiras metrópoles. */
	static List<Povoado> cidades(Rodovias r, int metropoles) {
		List<Povoado> l = new ArrayList<>();
		int m = 0;
		for (Povoado c : Frente4C2Test.cidades(r)) {
			if (c.tipo() == Povoados.Tipo.METROPOLE && m++ >= metropoles) {
				continue;
			}
			l.add(c);
		}
		return l;
	}

	/** A prova no chunk do bloco do meio do veículo: na RegraDa4C2 de antes, fora da lista; com ela, dentro (menos o que a queda engole). */
	private static void provaNoChunk(Rodovias r, Carro c, String doQue) {
		int k0 = Math.floorDiv(c.mestreX(), 16) * 16;
		int k1 = Math.floorDiv(c.mestreZ(), 16) * 16;
		QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, k0, k1, k0 + 15, k1 + 15);
		Estacionar.DeAntes da = RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, k0, k1, q, false));
		// a F6 da rota nova (28/11/2026) fica de fora: as variações do articulado e os carros que elas tiram têm a prova delas (ArticuladosTest)
		Estacionar.DeAntes dh = RegraDaF6.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, k0, k1, q, false));
		assertFalse(da.carros().contains(c), doQue + " na regra de antes da 2ª parte");
		assertTrue(dh.carros().contains(c) || !q.planos().isEmpty(), doQue + " fora da lista do chunk dele");
	}

	// ============================================================================================ o helicóptero no heliponto
	@Test
	void oHelicopteroDeResgateNoHeliponto() {
		Map<String, Integer> n = new TreeMap<>();
		List<String> mapas = new ArrayList<>();
		TipoDeCarro t = TipoDeCarro.HELICOPTERO;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado cidade : cidades(r, 99)) {
				Planta pl = planta(r, cidade);
				for (Predio p : pl.predios()) {
					if (p.tipo() != Predio.Tipo.HOSPITAL) {
						continue;
					}
					n.merge("hospitais", 1, Integer::sum);
					Volume v = r.volume(p, pl.explosoes());
					Obras4R.Heliponto h = Obras4R.heliponto(p, v);
					Helipontos4C2.Pouso ps = Helipontos4C2.doHospital(r, pl, p);
					if (h == null) {
						assertNull(ps, "o helicóptero no hospital sem o H");
						continue;
					}
					n.merge("helipontos", 1, Integer::sum);
					if (new SplittableRandom(Povoados.mistura(p.semente() ^ Helipontos4C2.SAL_DO_HELIPONTO)).nextDouble() < Helipontos4C2.NO_HELIPONTO) {
						n.merge("sorteados", 1, Integer::sum);
					}
					assertNull(RegraDa4C2.naRegraDeAntes(() -> Helipontos4C2.doHospital(r, pl, p)), "o helicóptero na regra de antes da 2ª parte");
					if (ps == null) {
						continue;
					}
					Carro c = ps.helicoptero();
					String doQue = String.format(Locale.ROOT, "o helicóptero em (%.1f, %.1f, %.1f)", c.x(), c.chao(), c.z());
					n.merge("helicoptero_no_heliponto", 1, Integer::sum);
					n.merge("cena/" + ps.cena(), 1, Integer::sum);
					n.merge(c.portaAberta() == 1 ? "porta/direita" : c.portaAberta() == 0 ? "porta/esquerda" : "porta/fechadas", 1, Integer::sum);
					// o de resgate: a cauda, a cruz, as macas, um rotor só; nada de número, de cauda partida, de bancos da tropa nem de camuflagem
					int e = c.extras();
					assertEquals(t, c.tipo(), doQue);
					for (String s : new String[] {"cauda", "socorro_cruz", "socorro_macas"}) {
						assertTrue((e & t.bit(s)) != 0, doQue + " sem " + s);
					}
					assertEquals(1, Integer.bitCount(e & (t.bit("rotor") | t.bit("rotor_torto") | t.bit("travas_rotor"))), doQue + ": o rotor");
					assertEquals(0, e & (t.bit("numero_a") | t.bit("numero_b") | t.bit("cauda_partida") | t.bit("tropa_bancos") | t.bit("travas_escora")), doQue);
					assertEquals(0, TipoDeCarro.variantePintura2(e), doQue + " com a camuflagem");
					assertEquals(h.y(), c.chao(), 1e-9, doQue + " fora do chão da laje");
					assertEquals(0, c.rolagem(), 1e-9, doQue);
					assertTrue(Pegada.temMeio(c), doQue + " sem o bloco do meio");
					if ((e & t.bit("socorro_guincho")) != 0) {
						n.merge("com_guincho", 1, Integer::sum);
					}
					// as células da Pegada: todas sobre a laje (nada fora da beira) e no ar do desenho
					int yh = h.y() - p.piso() - 1;
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						int lx = cel.x() - p.x0();
						int ly = cel.y() - p.piso();
						int lz = cel.z() - p.z0();
						assertTrue(v.em(lx, yh, lz).solida(), doQue + ": a célula " + cel + " fora da laje");
						assertTrue(ly > yh, doQue + ": a célula " + cel + " dentro da laje");
						Peca pc = v.em(lx, ly, lz);
						assertTrue(pc == Peca.AR || pc == Peca.NADA || pc == Peca.LUZ_DO_HELIPONTO, doQue + ": a célula " + cel + " dentro de " + pc);
					}
					// o bloco do meio (o Estacionar o escreve sempre) numa célula de ar
					Peca meio = v.em(c.mestreX() - p.x0(), c.mestreY() - p.piso(), c.mestreZ() - p.z0());
					assertTrue(meio == Peca.AR || meio == Peca.NADA, doQue + ": o bloco do meio em " + meio);
					// os quatro cantos dos esquis dentro do quadrado do H, na laje
					Postura.Matriz m = Postura.matriz(c);
					for (double[] k : new double[][] {{-17, -74}, {17, -74}, {-17, 12}, {17, 12}}) {
						double[] w = m.noMundo(k[0] / 16, 0, k[1] / 16);
						int bx = (int) Math.floor(c.x() + w[0]);
						int bz = (int) Math.floor(c.z() + w[2]);
						assertTrue(Math.abs(bx - h.x()) <= 3 && Math.abs(bz - h.z()) <= 3, doQue + ": um esqui fora do H");
						assertTrue(v.em(bx - p.x0(), yh, bz - p.z0()).solida(), doQue + ": um esqui fora da laje");
					}
					// as pontas das pás (o giro do grupo do rotor em volta do mastro, z -16) sobre a laje
					double giro = ps.cena().equals("rotor_amarrado") ? 8 : ps.cena().equals("rotor_torto") ? 62 : 28;
					double[] alcance = ps.cena().equals("rotor_torto") ? new double[] {-111.1, 107.9} : new double[] {-112, 112};
					for (double d : alcance) {
						double[] w = m.noMundo(Math.sin(Math.toRadians(giro)) * d / 16, 3, (-16 + Math.cos(Math.toRadians(giro)) * d) / 16);
						int bx = (int) Math.floor(c.x() + w[0]);
						int bz = (int) Math.floor(c.z() + w[2]);
						assertTrue(v.em(bx - p.x0(), yh, bz - p.z0()).solida(), doQue + ": a ponta da pá fora da beira");
					}
					// de frente para o vento da biruta (a meia afina para onde ele vai)
					int[] b = Helipontos4C2.biruta(v);
					if (b != null) {
						double alvo = 180 + 90 * ((b[3] + 2) & 3);
						double dif = Math.abs(((c.rumo() - alvo) % 360 + 540) % 360 - 180);
						n.merge(dif <= Helipontos4C2.FOLGA_DO_VENTO + 1e-6 ? "vento/contra" : dif <= 60 ? "vento/de_viés" : "vento/fora", 1, Integer::sum);
					} else {
						n.merge("vento/sem_biruta", 1, Integer::sum);
					}
					if (n.getOrDefault("prova_no_chunk", 0) < 8) {
						provaNoChunk(r, c, doQue);
						n.merge("prova_no_chunk", 1, Integer::sum);
					}
					if (mapas.size() < 3) {
						mapas.add(doQue + ", " + ps.cena() + ", o rumo " + c.rumo() + ":\n" + mapaDaLaje(p, v, h, c, giro, alcance));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o helicóptero de resgate no heliponto (Helipontos4C2): %s%n", n);
		System.out.printf(Locale.ROOT, "[medida] as lajes (de cima: ' ' fora da laje, '.' a laje, 'H' o H, 'L' a luz, 'B' a biruta, 'T' a tela, 'A' o ar, '#' o"
				+ " resto de pé; 'o' o helicóptero, '*' o bloco do meio, '+' a ponta da pá):%n%s%n", String.join("\n", mapas));
		int helicopteros = n.getOrDefault("helicoptero_no_heliponto", 0);
		assertTrue(n.getOrDefault("helipontos", 0) > 0, "nenhum heliponto na amostra");
		assertTrue(helicopteros > 0, "nenhum helicóptero no heliponto");
		assertTrue(helicopteros <= 0.6 * n.get("helipontos"), "o helicóptero em mais de 60% dos helipontos: " + n);
		assertTrue(n.getOrDefault("cena/rotor_inteiro", 0) > 0, "nenhum de rotor inteiro");
	}

	/** A laje do hospital de cima, a 12 blocos do H, com o helicóptero (as colunas da Pegada, o bloco do meio, as pontas das pás). */
	private static String mapaDaLaje(Predio p, Volume v, Obras4R.Heliponto h, Carro c, double giro, double[] alcance) {
		int yh = h.y() - p.piso() - 1;
		java.util.Set<Long> doHelicoptero = new java.util.HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			doHelicoptero.add(Estacionar.coluna(cel.x(), cel.z()));
		}
		java.util.Set<Long> pontas = new java.util.HashSet<>();
		Postura.Matriz m = Postura.matriz(c);
		for (double d : alcance) {
			double[] w = m.noMundo(Math.sin(Math.toRadians(giro)) * d / 16, 3, (-16 + Math.cos(Math.toRadians(giro)) * d) / 16);
			pontas.add(Estacionar.coluna((int) Math.floor(c.x() + w[0]), (int) Math.floor(c.z() + w[2])));
		}
		StringBuilder s = new StringBuilder();
		for (int z = h.z() - 12; z <= h.z() + 12; z++) {
			s.append("    ");
			for (int x = h.x() - 12; x <= h.x() + 12; x++) {
				int lx = x - p.x0();
				int lz = z - p.z0();
				Peca chao = v.em(lx, yh, lz);
				Peca cima = v.em(lx, yh + 1, lz);
				Peca acima = v.em(lx, yh + 2, lz);
				char ch = !chao.solida() ? ' ' : cima == Peca.LUZ_DO_HELIPONTO ? 'L'
						: cima == Peca.POSTE || cima == Peca.CANO || cima == Peca.BIRUTA_DO_HELIPONTO || acima == Peca.BIRUTA_DO_HELIPONTO ? 'B'
						: cima == Peca.ALAMBRADO ? 'T' : cima == Peca.AR_CONDICIONADO ? 'A' : cima.solida() ? '#'
						: chao == Peca.PAINEL_AMARELO || chao == Peca.PAINEL_BRANCO ? 'H' : '.';
				long k = Estacionar.coluna(x, z);
				if (pontas.contains(k)) {
					ch = '+';
				} else if (x == c.mestreX() && z == c.mestreZ()) {
					ch = '*';
				} else if (doHelicoptero.contains(k)) {
					ch = 'o';
				}
				s.append(ch);
			}
			s.append('\n');
		}
		return s.toString();
	}

	/** A garagem de cima, o chão do cômodo e um bloco em volta: 'W' a parede, 'P' a porta de aço, 'e' o entulho, 's' a laje de entulho, '.' o ar; 'c' o carro, 'b' a bicicleta. */
	private static String mapaDaGaragem(Predio p, Volume v, Obras4R.Garagem g, List<Garagens4C2.Item> its) {
		java.util.Map<Long, Character> deles = new java.util.HashMap<>();
		for (Garagens4C2.Item it : its) {
			for (Pegada.Celula cel : Pegada.celulas(it.carro())) {
				if (cel.y() == g.y()) {
					deles.put(Estacionar.coluna(cel.x(), cel.z()), it.carro().tipo() == TipoDeCarro.BICICLETA ? 'b' : 'c');
				}
			}
		}
		StringBuilder s = new StringBuilder();
		for (int z = g.z0() - 2; z <= g.z1() + 2; z++) {
			s.append("    ");
			for (int x = g.x0() - 2; x <= g.x1() + 2; x++) {
				Peca e = v.em(x - p.x0(), g.y() - p.piso(), z - p.z0());
				char ch = e == Peca.ENTULHO ? 'e' : e == Peca.ENTULHO_LAJE ? 's' : e == Peca.PORTAO ? 'P' : e.solida() ? 'W' : '.';
				Character d = deles.get(Estacionar.coluna(x, z));
				s.append(d != null ? d : ch);
			}
			s.append('\n');
		}
		return s.toString();
	}

	// ============================================================================================ a garagem da casa
	@Test
	void oCarroEABicicletaNaGaragemDaCasa() {
		Map<String, Integer> n = new TreeMap<>();
		List<String> mapas = new ArrayList<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado cidade : cidades(r, 1)) {
				Planta pl = planta(r, cidade);
				for (Predio p : pl.predios()) {
					if (p.tipo() != Predio.Tipo.CASA || !Obras4R.garagemSorteada(p)) {
						continue;
					}
					Volume v = r.volume(p, pl.explosoes());
					Obras4R.Garagem g = Obras4R.garagem(p, v);
					List<Garagens4C2.Item> its = Garagens4C2.daCasa(r, pl, p);
					if (g == null) {
						assertTrue(its.isEmpty(), "um veículo na casa sem a garagem");
						continue;
					}
					n.merge("garagens", 1, Integer::sum);
					n.merge("garagens/" + g.estado(), 1, Integer::sum);
					n.merge("fundo_" + (Math.max(g.x1() - g.x0(), g.z1() - g.z0()) + 1), 1, Integer::sum);
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> Garagens4C2.daCasa(r, pl, p)).isEmpty(), "a garagem na regra de antes da 2ª parte");
					// o que o lugar recusou: o sorteado sem o veículo
					boolean temCarro = its.stream().anyMatch(it -> it.carro().tipo() != TipoDeCarro.BICICLETA);
					boolean temBicicleta = its.stream().anyMatch(it -> it.carro().tipo() == TipoDeCarro.BICICLETA);
					if (Garagens4C2.sorteouCarro(p.semente(), g.estado()) && g.comCarroPossivel()) {
						n.merge(temCarro ? "carro_sorteado_e_posto" : "carro_sorteado_sem_lugar", 1, Integer::sum);
					}
					if (Garagens4C2.sorteouBicicleta(p.semente(), g.estado())) {
						n.merge(temBicicleta ? "bicicleta_sorteada_e_posta" : "bicicleta_sorteada_sem_lugar", 1, Integer::sum);
					}
					if (temCarro && (g.estado() == Obras4R.EstadoDaGaragem.DESABADA ? mapas.stream().noneMatch(s -> s.contains("DESABADA"))
							: temBicicleta && mapas.stream().noneMatch(s -> s.contains("e a bicicleta")))) {
						mapas.add(String.format(Locale.ROOT, "  a garagem %s de (%d, %d) a (%d, %d), a porta para %d%s:%n%s", g.estado(), g.x0(), g.z0(), g.x1(), g.z1(),
								g.rumoDaPorta(), temBicicleta ? ", o carro e a bicicleta" : "", mapaDaGaragem(p, v, g, its)));
					}
					Carro carro = null;
					for (Garagens4C2.Item it : its) {
						Carro c = it.carro();
						String doQue = String.format(Locale.ROOT, "%s (%s, %s) em (%.1f, %.1f, %.1f)", c.tipo(), it.cena(), g.estado(), c.x(), c.chao(), c.z());
						assertEquals(g.estado(), it.estado(), doQue);
						assertEquals(g.y(), c.chao(), 1e-9, doQue + " fora do chão da garagem");
						assertTrue(Pegada.temMeio(c), doQue + " sem o bloco do meio");
						// nada atravessa a parede nem a porta: os cantos das caixas dentro do cômodo, as células nele, abaixo do teto
						double[] caixa = caixaNoMundo(c);
						double folga = c.tipo() == TipoDeCarro.BICICLETA ? 0.01 : 1 / 16.0;
						assertTrue(caixa[0] >= g.x0() + folga && caixa[1] <= g.x1() + 1 - folga && caixa[2] >= g.z0() + folga && caixa[3] <= g.z1() + 1 - folga,
								doQue + " passa da parede ou da porta: " + Arrays.toString(caixa));
						assertTrue(caixa[4] <= g.y() + 3, doQue + " passa do teto");
						for (Pegada.Celula cel : Pegada.celulas(c)) {
							assertTrue(cel.x() >= g.x0() && cel.x() <= g.x1() && cel.z() >= g.z0() && cel.z() <= g.z1(), doQue + ": a célula " + cel + " fora");
							assertTrue(cel.y() >= g.y() && cel.y() <= g.y() + 2, doQue + ": a célula " + cel + " fora da altura do cômodo");
							Peca e = v.em(cel.x() - p.x0(), cel.y() - p.piso(), cel.z() - p.z0());
							assertTrue(e == Peca.AR || e == Peca.NADA || e == Peca.ENTULHO || e == Peca.ENTULHO_LAJE, doQue + ": a célula " + cel + " em " + e);
						}
						if (c.tipo() == TipoDeCarro.BICICLETA) {
							n.merge("bicicleta", 1, Integer::sum);
							n.merge("bicicleta/" + it.cena(), 1, Integer::sum);
							assertEquals(Postura.Apoio.BICICLETARIO, c.apoio(), doQue);
							assertTrue(Math.abs(c.rolagem()) >= Garagens4C2.INCLINACAO_MINIMA - 1e-6 && Math.abs(c.rolagem()) <= Garagens4C2.INCLINACAO_MAXIMA + 1e-6,
									doQue + ": a inclinação " + c.rolagem());
							assertTrue(g.estado() != Obras4R.EstadoDaGaragem.DESABADA, doQue + " na desabada");
							// encostada: a uma parede a até 0,03 bloco
							double perto = Math.min(Math.min(caixa[0] - g.x0(), g.x1() + 1 - caixa[1]), Math.min(caixa[2] - g.z0(), g.z1() + 1 - caixa[3]));
							assertTrue(perto <= 0.03, doQue + " longe das paredes: " + perto);
							if (carro != null) {
								assertFalse(Garagens4C2.dividemCelula(c, carro), doQue + ": uma célula do carro");
								n.merge("bicicleta_com_o_carro", 1, Integer::sum);
							}
						} else {
							carro = c;
							n.merge("carro", 1, Integer::sum);
							n.merge("carro/" + it.cena(), 1, Integer::sum);
							n.merge("tipo/" + c.tipo(), 1, Integer::sum);
							assertTrue(Arrays.asList(Garagens4C2.CARROS).contains(c.tipo()), doQue);
							assertTrue(c.deRodas() && c.rolagem() == 0, doQue + " fora das rodas");
							assertEquals(-1, c.portaAberta(), doQue + " de porta aberta");
							assertTrue(g.comCarroPossivel(), doQue + " na garagem depósito");
							// de frente para a porta ou de ré (o giro pequeno)
							double[] f = {new double[] {0, 1, 0, -1}[g.rumoDaPorta() & 3], new double[] {-1, 0, 1, 0}[g.rumoDaPorta() & 3]};
							double fx = -Math.sin(Math.toRadians(c.rumo()));
							double fz = Math.cos(Math.toRadians(c.rumo()));
							double alinhado = fx * f[0] + fz * f[1];
							assertTrue(Math.abs(alinhado) >= Math.cos(Math.toRadians(Garagens4C2.GIRO + 0.01)), doQue + " atravessado na garagem");
							assertEquals(it.cena().equals("de_frente"), alinhado > 0 && g.estado() != Obras4R.EstadoDaGaragem.DESABADA, doQue + ": de frente ou de ré");
							int teto = Amassado.forma(c.amassado(), Amassado.Zona.TETO);
							boolean deCima = teto == Amassado.AFUNDADO || teto == Amassado.TETO_E || teto == Amassado.TETO_D;
							assertEquals(g.estado() == Obras4R.EstadoDaGaragem.DESABADA, deCima, doQue + ": o teto amassado de cima só na desabada");
							if (deCima) {
								assertTrue(c.vidro() >= 1, doQue + ": o vidro inteiro debaixo do teto caído");
								n.merge(teto == Amassado.AFUNDADO ? "teto/afundado" : "teto/torto", 1, Integer::sum);
								// o entulho que fica à mostra em volta dele (a desabada sem nenhum perde o teto caído)
								n.merge(Garagens4C2.entulhoAMostra(c, p, v, g) > 0 ? "desabada_com_entulho_a_mostra" : "desabada_sem_entulho_a_mostra", 1,
										Integer::sum);
							}
							if (n.getOrDefault("prova_no_chunk", 0) < 8) {
								provaNoChunk(r, c, doQue);
								n.merge("prova_no_chunk", 1, Integer::sum);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o carro e a bicicleta na garagem da casa (Garagens4C2): %s%n", n);
		System.out.printf(Locale.ROOT, "[medida] as garagens de cima (o chão do cômodo):%n%s%n", String.join("\n", mapas));
		int comCarroPossivel = n.getOrDefault("garagens", 0) - n.getOrDefault("garagens/DEPOSITO", 0) - n.getOrDefault("garagens/DESABADA", 0);
		int naDesabada = n.getOrDefault("carro/amassado", 0);
		assertTrue(n.getOrDefault("garagens", 0) > 0, "nenhuma garagem na amostra");
		for (String k : new String[] {"carro/de_frente", "carro/de_re", "carro/amassado", "bicicleta/encostada_do_lado", "bicicleta/encostada_no_fundo",
				"bicicleta_com_o_carro", "teto/afundado", "desabada_com_entulho_a_mostra"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhum " + k + ": " + n);
		}
		// o raro fica raro: até 60% das garagens que podem ter (a desabada, o que a define: até 80%)
		assertTrue(n.get("carro") - naDesabada <= 0.6 * comCarroPossivel, "o carro em mais de 60% das garagens: " + n);
		assertTrue(naDesabada <= 0.8 * n.getOrDefault("garagens/DESABADA", 0), "o amassado em mais de 80% das desabadas: " + n);
		assertTrue(n.get("bicicleta") <= 0.6 * n.get("garagens"), "a bicicleta em mais de 60% das garagens: " + n);
	}

	/** A caixa do veículo no mundo, pelos cantos das caixas na pose: {x mínimo, x máximo, z mínimo, z máximo, o alto}. */
	private static double[] caixaNoMundo(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] r = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				r[0] = Math.min(r[0], c.x() + w[0]);
				r[1] = Math.max(r[1], c.x() + w[0]);
				r[2] = Math.min(r[2], c.z() + w[2]);
				r[3] = Math.max(r[3], c.z() + w[2]);
				r[4] = Math.max(r[4], c.chao() + w[1]);
			}
		}
		return r;
	}

	// ============================================================================================ a regra de antes da 4R
	@Test
	void naRegraDeAntesDa4RONadaNasce() {
		DevilsDenCarros.esquecerOMundo();
		try {
			int predios = RegraDa4R.naRegraDeAntes(() -> {
				// o mundo novo dentro da regra de antes: o Rodovias guarda os desenhos
				Rodovias r = ComposicoesTest.mundo(11);
				int k = 0;
				for (Povoado cidade : cidades(r, 1)) {
					Planta pl = planta(r, cidade);
					for (Predio p : pl.predios()) {
						if (p.tipo() == Predio.Tipo.HOSPITAL) {
							assertNull(Helipontos4C2.doHospital(r, pl, p), "o helicóptero na regra de antes da 4R");
							k++;
						} else if (p.tipo() == Predio.Tipo.CASA) {
							assertTrue(Garagens4C2.daCasa(r, pl, p).isEmpty(), "um veículo da garagem na regra de antes da 4R");
							k++;
						}
					}
				}
				return k;
			});
			assertTrue(predios > 0, "nenhum hospital nem casa na amostra");
		} finally {
			DevilsDenCarros.esquecerOMundo();
		}
	}

	// ============================================================================================ a busca do /dd
	@Test
	void aBuscaAchaOQueOMundoPoe() {
		Map<Long, Rodovias> mundos = new LinkedHashMap<>();
		StringBuilder t = new StringBuilder();
		for (String coisa : List.of("helicoptero_no_heliponto", "carro_na_garagem", "carro_na_desabada", "bicicleta_na_garagem")) {
			assertTrue(Busca4C2.COISAS.contains(coisa), coisa + " fora da Busca4C2.COISAS");
			assertFalse(Veiculos4C.COISAS.contains(coisa), coisa + " é de uma coisa da 1ª parte");
			boolean achou = false;
			int[] buscas = Busca4C2.alcance(coisa) == Busca4C2.Alcance.DA_CIDADE ? Busca4C2Test.BUSCAS : new int[] {1500, 3000, 6000, 12000, 24000, 48000};
			for (long sal : Busca4C2Test.MUNDOS) {
				Rodovias r = mundos.computeIfAbsent(sal, ComposicoesTest::mundo);
				Povoado m = Busca4C2Test.metropole(r);
				for (int raio : buscas) {
					List<Busca4C2.Achado> l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
					if (l.isEmpty()) {
						continue;
					}
					Carro c = l.get(0).carro();
					String doQue = coisa + ": " + l.get(0).alvo().texto();
					switch (coisa) {
						case "helicoptero_no_heliponto" -> assertEquals(TipoDeCarro.HELICOPTERO, c.tipo(), doQue);
						case "bicicleta_na_garagem" -> assertEquals(TipoDeCarro.BICICLETA, c.tipo(), doQue);
						default -> {
							assertTrue(Arrays.asList(Garagens4C2.CARROS).contains(c.tipo()), doQue);
							int teto = Amassado.forma(c.amassado(), Amassado.Zona.TETO);
							assertEquals(coisa.equals("carro_na_desabada"), teto == Amassado.AFUNDADO || teto == Amassado.TETO_E || teto == Amassado.TETO_D, doQue);
						}
					}
					int k0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
					int k1 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
					QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, k0, k1, k0 + 15, k1 + 15);
					assertTrue(Estacionar.veiculosDoChunk(r, k0, k1, q, false).carros().contains(c), doQue + ": fora da lista do chunk dele");
					t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, a %.0f blocos da metrópole (%d na busca de %d): %s", coisa, sal,
							Math.hypot(c.x() - m.x(), c.z() - m.z()), l.size(), raio, l.get(0).alvo().texto()));
					achou = true;
					break;
				}
				if (achou) {
					break;
				}
			}
			assertTrue(achou, "nenhum " + coisa + " nas buscas das duas metrópoles");
			// fora da RegraDa4C2, nada
			Rodovias r11 = mundos.computeIfAbsent(11L, ComposicoesTest::mundo);
			Povoado m11 = Busca4C2Test.metropole(r11);
			assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achar(r11, null, coisa, m11.x(), m11.z(), 3000)).isEmpty(), coisa + " na regra de antes");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca da seção I (Busca4C2):%s%n", t);
	}
}
