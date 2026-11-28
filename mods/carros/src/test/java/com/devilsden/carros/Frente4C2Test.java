package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 10/11/2026; o Carros): os cortes das frentes de antes, cada um medido nos mundos de
 * teste (ComposicoesTest.mundo 11 e 22) com o mínimo do que o define (um zero na medida é defeito), as frequências contra a ficha (o raro fica
 * raro) e a PROVA DO LIMITE (na RegraDa4C2, as listas do main de antes da 2ª parte exatas; com ela, só as trocas dela no lugar e os novos dela).
 * Os números vão no [medida] (o -i do gradle).
 */
class Frente4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** As cidades da amostra: as metrópoles e as 60 primeiras vilas de cada mundo. */
	static List<Povoado> cidades(Rodovias r) {
		List<Povoado> l = new ArrayList<>(MotoDaPoliciaTest.metropoles(r));
		int vilas = 0;
		for (int cx = 0; cx < 24 && vilas < 60; cx++) {
			for (int cz = 0; cz < 24 && vilas < 60; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					l.add(v);
					vilas++;
				}
			}
		}
		return l;
	}

	// ============================================================================================ cada corte no mundo
	@Test
	void osCortesNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> trechos = new HashSet<>();
			Set<Long> predios = new HashSet<>();
			Set<Long> hidrantes = new HashSet<>();
			for (Povoado m : cidades(r)) {
				boolean metropole = m.tipo() == Povoados.Tipo.METROPOLE;
				int a = m.raio() + (metropole ? 1500 : 200);
				// a ambulância de caixa na rua e na rodovia (as vans da Frota), e a viatura atrás do carro-forte arrombado
				for (Trecho t : r.trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a)) {
					if (t.ferrovia() || !trechos.add(t.semente())) {
						continue;
					}
					if (!t.rua()) {
						n.merge("rodovia_em_blocos", (int) t.comprimento(), Integer::sum);
					}
					for (Carro c : Frota.daEstrada(r, t)) {
						if (c.tipo() == TipoDeCarro.CAMINHAO_BAU && !t.rua()) {
							n.merge("baus_da_rodovia", 1, Integer::sum);
							Carro rd = Veiculos4C2.comRede(c);
							if (rd != null) {
								n.merge("rede_do_caminhoneiro", 1, Integer::sum);
								assertEquals(c.extras(), rd.extras() & ~TipoDeCarro.CAMINHAO_BAU.bit("rede_de_dormir"), "a rede mudou os acessórios de antes");
							}
						}
						if (c.tipo() != TipoDeCarro.AMBULANCIA) {
							continue;
						}
						n.merge("ambulancias_da_frota", 1, Integer::sum);
						Carro caixa = Veiculos4C2.ambulanciaDeCaixa(r, t, c);
						if (caixa != null) {
							n.merge("ambulancia_de_caixa_na_rua", 1, Integer::sum);
							assertEquals(c.x(), caixa.x(), 1e-9, "a de caixa fora do lugar da van");
							assertEquals(c.rumo(), caixa.rumo(), 1e-6, "a de caixa virou");
							assertTrue(Pegada.temMeio(caixa), "a de caixa sem o bloco do meio");
						}
					}
					if (t.rua()) {
						for (Carro c : NaCalcada.daParte3(r, t)) {
							if (c.tipo() == TipoDeCarro.MOTO_DA_POLICIA) {
								n.merge("motos_da_calcada", 1, Integer::sum);
								Carro tr = Veiculos4C2.deTransito(c);
								if (tr != null) {
									n.merge("moto_de_transito", 1, Integer::sum);
									assertEquals(Veiculos4C2.LIMAO, tr.cor2(), "a de trânsito sem o limão");
									assertEquals(c.x(), tr.x(), 1e-9, "a de trânsito saiu do lugar");
								}
							}
						}
					}
					if (!t.rua()) {
						List<CarrosFortes.Cena> antes = RegraDa4C2.naRegraDeAntes(() -> CarrosFortes.daRodovia(r, t));
						for (CarrosFortes.Cena cena : CarrosFortes.daRodovia(r, t)) {
							n.merge("carro_forte_arrombado", 1, Integer::sum);
							if (cena.carroForte().rolagem() == 0) {
								n.merge("arrombado_de_rodas", 1, Integer::sum);
							}
							if (cena.viatura() != null) {
								n.merge("viatura_atras", 1, Integer::sum);
							}
						}
						for (CarrosFortes.Cena cena : antes) {
							if (cena.viatura() != null) {
								n.merge("viatura_atras_antes", 1, Integer::sum);
							}
						}
					}
				}
				for (Planta planta : r.plantasPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					for (Predio p : planta.predios()) {
						if (!predios.add(p.semente())) {
							continue;
						}
						// os tambores debaixo do carro de treino
						if (p.tipo() == Predio.Tipo.BOMBEIROS && planta instanceof PlantaDaMetropole) {
							for (Carro c : NoQuartel.doPredio(r, planta, p).veiculos()) {
								if ((c.tipo() == TipoDeCarro.HATCH_SEM_TETO || c.tipo() == TipoDeCarro.SEDA_SEM_TETO) && c.rodas() == 2) {
									n.merge("treinos", 1, Integer::sum);
								}
							}
							for (Veiculos4C2.Treino tr : Veiculos4C2.treinos(r, p.x0(), p.z0(), p.x1(), p.z1())) {
								n.merge("treino_nos_tambores", 1, Integer::sum);
								assertEquals(4, tr.pilhas().size(), "o treino sem as 4 pilhas");
								assertTrue(tr.tambores().size() >= 3, "o treino com menos de 3 tambores");
								assertEquals(tr.pilhas().get(0).chao() + Veiculos4C2.ALTURA_DO_TAMBOR, tr.depois().chao(), 1e-9,
										"o carro fora da altura do tambor");
								for (Miudos2C.Miudo t : tr.tambores()) {
									assertEquals((int) Math.floor(tr.pilhas().get(0).chao() + 1e-6), t.y(), "o tambor fora do chão do pátio");
								}
							}
						}
						// a moto de resgate na frente do quartel
						if (p.tipo() == Predio.Tipo.BOMBEIROS) {
							n.merge("quarteis", 1, Integer::sum);
							for (Veiculos4C2.Item it : Veiculos4C2.motoDeResgate(r, planta, p)) {
								n.merge("moto_de_resgate", 1, Integer::sum);
								Carro c = it.carro();
								TipoDeCarro tm = TipoDeCarro.MOTO_DA_POLICIA;
								int precisa = tm.bit("alforje_e") | tm.bit("alforje_d") | tm.bit("socorro_cruz") | tm.bit("socorro_chama");
								assertEquals(precisa, c.extras() & precisa, "a de resgate sem os alforjes, a cruz ou a chama");
								assertEquals(Veiculos4C2.BRANCO_DO_RESGATE, c.cor2(), "a de resgate sem os alforjes brancos");
							}
						}
						// a bicicleta infantil na praça da vila
						if (p.tipo() == Predio.Tipo.PRACA && planta instanceof PlantaDaVila) {
							n.merge("pracas_da_vila", 1, Integer::sum);
							for (Veiculos4C2.Item it : Veiculos4C2.naPraca(r, planta, p)) {
								n.merge("bicicleta_na_praca", 1, Integer::sum);
								n.merge("bicicleta_na_praca/" + it.cena(), 1, Integer::sum);
								Carro c = it.carro();
								assertTrue(c.x() >= p.x0() && c.x() <= p.x1() + 1 && c.z() >= p.z0() && c.z() <= p.z1() + 1, "a bicicleta fora da praça");
							}
						}
					}
				}
				// o carro no hidrante torto
				for (Sinalizacao.Hidrante h : Sinalizacao.hidrantesPerto(r, m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					if (h.estado() != 3 || !hidrantes.add(((long) h.x() << 32) ^ (h.z() & 0xFFFFFFFFL))) {
						continue;
					}
					n.merge("hidrantes_tortos", 1, Integer::sum);
					Carro c = Veiculos4C2.noHidrante(r, h);
					if (c != null) {
						n.merge("carro_no_hidrante", 1, Integer::sum);
						assertTrue(NoPoste.batidoNoPoste(c), "o carro do hidrante sem a frente amassada na forma do poste");
						int[] q = NoPoste.poste(c);
						assertTrue(Math.abs(q[0] - h.x()) <= 1 && Math.abs(q[1] - h.z()) <= 1, "a frente do carro longe do hidrante");
						assertTrue(c.deRodas(), "o carro do hidrante fora das rodas");
					}
				}
			}
		}
		// o caminhão do aterro na rampa e a carreta, a mesa e a cadeira do atendimento de solo largado
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> aterros = new HashSet<>();
			Set<Long> aeroportos = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (com.devilsden.ruinas.residuos.PlantaDoAterroSanitario p : com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).perto(m.x() - 3000,
						m.z() - 3000, m.x() + 3000, m.z() + 3000, 0)) {
					if (!aterros.add(p.cidade().semente())) {
						continue;
					}
					n.merge("aterros", 1, Integer::sum);
					Veiculos4C2.Rampa rp = Veiculos4C2.naRampa(p);
					if (rp != null) {
						n.merge("caminhao_na_rampa", 1, Integer::sum);
						assertTrue(Math.abs(rp.entra().inclinacao()) >= 3, "o caminhão da rampa sem a inclinação: " + rp.entra().inclinacao());
						assertEquals(rp.sai().semente(), rp.entra().semente(), "o caminhão da rampa não é o da plataforma");
					}
				}
				for (com.devilsden.ruinas.cidade.PlantaDoAeroporto p : r.aeroportos().perto(m.x() - 1500, m.z() - 1500, m.x() + 1500, m.z() + 1500, 0)) {
					if (!aeroportos.add(p.sitio().semente())) {
						continue;
					}
					AtendimentoDeSolo.Patio base = AtendimentoDeSolo.doAeroporto(p);
					if (base.posicaoDaCena() < 0) {
						continue;
					}
					// os de antes não mudam: o pátio da 2C é o mesmo na regra de antes, e o da 2ª parte vem à parte, fora das colunas deles
					assertEquals(RegraDa4C2.naRegraDeAntes(() -> AtendimentoDeSolo.doAeroporto(p)).veiculos(), base.veiculos(), "o pátio da 2C mudou");
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> AtendimentoDeSolo.extrasDa4C2(p, r)).veiculos().isEmpty(), "a 2ª parte na regra de antes");
					AtendimentoDeSolo.Patio pt = AtendimentoDeSolo.extrasDa4C2(p, r);
					n.merge("cenas_do_atendimento", 1, Integer::sum);
					if (base.largada().apressas()) {
						n.merge("largadas_as_pressas", 1, Integer::sum);
					}
					Set<Long> colunas = new HashSet<>();
					for (Miudos2C.Miudo mi : base.miudos()) {
						colunas.add(AtendimentoDeSolo.coluna(mi.x(), mi.z()));
					}
					for (Miudos2C.Miudo mi : Aeroporto4C.doAeroporto(p, r).miudos()) {
						colunas.add(AtendimentoDeSolo.coluna(mi.x(), mi.z()));
					}
					for (NoAeroporto.NoPatio v : pt.veiculos()) {
						assertEquals(TipoDeCarro.CARRETA_DE_CONTEINER, v.carro().tipo(), "a 2ª parte pôs outro veículo na cena");
						assertEquals(90, Math.abs(v.carro().rolagem()), 1e-6, "a carreta da cena de pé");
						assertTrue(base.largada().apressas(), "a carreta tombada fora da largada às pressas");
						for (Pegada.Celula cel : Pegada.celulas(v.carro())) {
							assertFalse(colunas.contains(AtendimentoDeSolo.coluna(cel.x(), cel.z())), "a carreta em cima de um miúdo de antes");
						}
						n.merge("carreta_tombada", 1, Integer::sum);
					}
					for (Miudos2C.Miudo mi : pt.miudos()) {
						assertFalse(colunas.contains(AtendimentoDeSolo.coluna(mi.x(), mi.z())), "o miúdo da 2ª parte na coluna de um de antes");
						if (mi.coisa() == Miudos2C.Coisa.MESA_DOBRAVEL) {
							n.merge("mesa_do_atendimento", 1, Integer::sum);
						} else if (mi.coisa() == Miudos2C.Coisa.CADEIRA_DE_PLASTICO) {
							n.merge("cadeira_do_atendimento", 1, Integer::sum);
						}
					}
				}
			}
		}
		// a picape do saque do cobre no marco da 3O (os distritos das indústrias dos dois mundos)
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
				List<double[]> c = new ArrayList<>();
				for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
					for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
						Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
						c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
					}
				}
				return c;
			};
			for (PlantaDaIndustria p : IndustriasDoMundo.de(r, vulcoes).perto(0, 0, 4 * 6144, 4 * 6144, 0)) {
				n.merge("distritos", 1, Integer::sum);
				for (PlantaDaIndustria.Marco m : p.marcos()) {
					if (!m.nome().equals("picape_do_saque")) {
						continue;
					}
					n.merge("marcos_do_saque", 1, Integer::sum);
					Carro c = NaIndustria.picapeDoSaque(m);
					if (c != null) {
						n.merge("picape_do_saque", 1, Integer::sum);
						assertTrue((c.extras() & TipoDeCarro.PICAPE.bit("cacamba_rolo")) != 0, "a picape do saque sem o rolo de cabo");
						assertTrue(Math.hypot(c.x() - m.x(), c.z() - m.z()) < 2, "a picape longe do marco");
						assertEquals(m.y() + 1, c.chao(), 1e-9, "a picape fora do piso do sítio (o marco de altura 0 é o piso)");
					}
				}
			}
		}
		double rede = n.getOrDefault("rede_do_caminhoneiro", 0) / Math.max(1, n.getOrDefault("rodovia_em_blocos", 0) / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] os cortes da 2ª parte da 4C: %s; a rede %.2f por 10 km de rodovia%n", n, rede);
		assertTrue(rede <= 0.5, "a rede do caminhoneiro passa de 0,5 por 10 km: " + rede);
		for (String c : new String[] {"ambulancia_de_caixa_na_rua", "treino_nos_tambores", "bicicleta_na_praca", "carro_no_hidrante", "viatura_atras",
				"moto_de_transito", "moto_de_resgate", "rede_do_caminhoneiro", "picape_do_saque", "caminhao_na_rampa", "carreta_tombada", "mesa_do_atendimento",
				"cadeira_do_atendimento"}) {
			assertTrue(n.getOrDefault(c, 0) > 0, "nenhum " + c);
		}
		// o raro fica raro: até 60% dos lugares (o carro de treino, o hidrante torto, a praça, a van da rua)
		// ⛑ 13/11/2026: a mesa da equipe não é o detalhe de todas as cenas largadas (saía em 11 de 11)
		assertTrue(n.get("mesa_do_atendimento") <= 0.8 * n.get("cenas_do_atendimento"), "a mesa em mais de 80% das cenas largadas: " + n);
		assertTrue(n.get("ambulancia_de_caixa_na_rua") <= 0.6 * n.get("ambulancias_da_frota"), "a de caixa em mais de 60% das vans da rua");
		assertTrue(n.get("treino_nos_tambores") <= 0.6 * n.get("treinos"), "os tambores em mais de 60% dos treinos");
		assertTrue(n.get("bicicleta_na_praca") <= 0.6 * n.get("pracas_da_vila"), "a bicicleta em mais de 60% das praças");
		assertTrue(n.get("carro_no_hidrante") <= 0.6 * n.get("hidrantes_tortos"), "o carro em mais de 60% dos hidrantes tortos");
		assertTrue(n.get("viatura_atras") >= n.getOrDefault("viatura_atras_antes", 0), "a viatura atrás diminuiu");
		assertTrue(n.get("moto_de_transito") <= 0.6 * n.get("motos_da_calcada"), "a de trânsito em mais de 60% das motos da calçada");
		assertTrue(n.get("moto_de_resgate") <= 0.6 * n.get("quarteis"), "a de resgate em mais de 60% dos quartéis");
	}

	// ============================================================================================ a prova do limite
	@Test
	void aRegraDeAntesSaiExataEA2aParteSoMudaOsDela() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> chunks = new LinkedHashSet<>();
		List<Povoado> cs = cidades(r);
		int metro = 0;
		int vilas = 0;
		for (Povoado m : cs) {
			boolean metropole = m.tipo() == Povoados.Tipo.METROPOLE;
			if (metropole ? metro++ >= 1 : vilas++ >= 12) {
				continue;
			}
			int a = m.raio() + 30;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
				}
			}
		}
		Map<String, Integer> trocas = new TreeMap<>();
		Map<String, Integer> novos = new TreeMap<>();
		int iguais = 0;
		for (long k : chunks) {
			final int cx = (int) (k >> 32) * 16;
			final int cz = (int) k * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
			Estacionar.DeAntes da = RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false));
			// a F6 da rota nova (28/11/2026) fica de fora desta prova: as variações do articulado e os carros soltos que elas tiram têm a prova
			// delas (o ArticuladosTest, aRegraDeAntesSaiExataEAF6SoMudaODela)
			Estacionar.DeAntes dh = RegraDaF6.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false));
			List<Carro> antes = da.carros();
			List<Carro> hoje = dh.carros();
			Map<Long, Carro> hojePorSemente = new HashMap<>();
			List<Carro> deHoje = new ArrayList<>(hoje);
			for (Carro c : hoje) {
				hojePorSemente.putIfAbsent(c.semente(), c);
			}
			for (Carro a : antes) {
				if (deHoje.remove(a)) {
					iguais++;
					continue;
				}
				Carro h = hojePorSemente.get(a.semente());
				if (a.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS && (h == null || h.tipo() == a.tipo() && !hoje.contains(a))) {
					// a pilha de pneus do treino que foi para os tambores
					trocas.merge("pilha_do_treino", 1, Integer::sum);
					continue;
				}
				if (a.tipo() == TipoDeCarro.ONIBUS && RegraDaF6.naRegraDeAntes(() -> Articulados.virou(a))) {
					// o ônibus que virou o articulado (12/11/2026; Articulados): a caixa da frente tem a semente dele; as duas caixas podem estar
					// na lista de outro chunk (o meio de cada uma anda até 9 blocos), e entram lá como novas
					trocas.merge("onibus_articulado", 1, Integer::sum);
					if (h != null && h.tipo() == TipoDeCarro.ONIBUS_ARTICULADO) {
						deHoje.remove(h);
					}
					continue;
				}
				if (CarroNaFita.saiu(a)) {
					// a seção H (13/11/2026; CarroNaFita): o carro da fila que passou pela fita de pregos, no lugar dele, com os pneus no aro (a mesma
					// semente, a mesma pose)
					trocas.merge("carro_na_fita", 1, Integer::sum);
					if (h != null && CarroNaFita.naFita(h)) {
						assertEquals(1, h.rodas(), "o carro da fita sem as rodas no aro");
						assertEquals(a.cor(), h.cor(), "o carro da fita mudou a pintura");
						assertEquals(a.x(), h.x(), 1e-9, "o carro da fita saiu do lugar");
						assertEquals(a.z(), h.z(), 1e-9, "o carro da fita saiu do lugar");
						deHoje.remove(h);
					}
					continue;
				}
				assertNotNull(h, "o chunk (" + cx + ", " + cz + "): " + a.tipo() + " sumiu com a 2ª parte");
				if (a.tipo() == TipoDeCarro.AMBULANCIA && h.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA) {
					assertEquals(a.x(), h.x(), 1e-9, "a de caixa fora do lugar");
					assertEquals(a.z(), h.z(), 1e-9, "a de caixa fora do lugar");
					trocas.merge("ambulancia_de_caixa", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.MOTO_DA_POLICIA && h.tipo() == TipoDeCarro.MOTO_DA_POLICIA && h.cor2() == Veiculos4C2.LIMAO) {
					assertEquals(a.x(), h.x(), 1e-9, "a de trânsito saiu do lugar");
					assertEquals(a.extras(), h.extras(), "a de trânsito mudou os acessórios");
					trocas.merge("moto_de_transito", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.AMBULANCIA && h.tipo() == TipoDeCarro.AMBULANCIA
						&& h.extras() == (a.extras() | TipoDeCarro.AMBULANCIA.bit("van_armario_aberto"))) {
					assertEquals(a.x(), h.x(), 1e-9, "a van do armário saiu do lugar");
					trocas.merge("armario_aberto", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO && h.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
					// o caminhão da plataforma do aterro que foi para a rampa (a mesma semente)
					trocas.merge("caminhao_na_rampa", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.CAMINHAO_BAU && h.tipo() == TipoDeCarro.CAMINHAO_BAU) {
					assertEquals(a.extras() | TipoDeCarro.CAMINHAO_BAU.bit("rede_de_dormir"), h.extras(), "o baú mudou além da rede");
					assertEquals(a.x(), h.x(), 1e-9, "o baú da rede saiu do lugar");
					trocas.merge("rede_do_caminhoneiro", 1, Integer::sum);
				} else if ((a.tipo() == TipoDeCarro.HATCH_SEM_TETO || a.tipo() == TipoDeCarro.SEDA_SEM_TETO) && h.tipo() == a.tipo()) {
					assertEquals(a.x(), h.x(), 1e-9, "o treino saiu do lugar");
					assertEquals(a.z(), h.z(), 1e-9, "o treino saiu do lugar");
					assertEquals(Veiculos4C2.ALTURA_DO_TAMBOR - 0.5, h.chao() - a.chao(), 1e-9, "o treino fora da altura do tambor");
					trocas.merge("treino", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA && h.tipo() == a.tipo()) {
					// a seção B (12/11/2026; OficinaDaMina4C2): o caminhão da oficina da mina nos cavaletes, no lugar, só com o acessório novo
					assertEquals(a.extras() | TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA.bit("tras_nos_cavaletes"), h.extras(), "o da oficina mudou além dos cavaletes");
					assertEquals(a.x(), h.x(), 1e-9, "o da oficina saiu do lugar");
					assertEquals(a.z(), h.z(), 1e-9, "o da oficina saiu do lugar");
					trocas.merge("fora_de_estrada_na_oficina", 1, Integer::sum);
				} else if (a.tipo() == TipoDeCarro.PATINETE && h.tipo() == TipoDeCarro.PATINETE && PatinetesEncostados.encostado(h)) {
					// a seção E (13/11/2026; PatinetesEncostados): o patinete da calçada encostado no poste ou na lixeira, no lugar dele (a mesma
					// semente, a pintura e a bateria; a até o ALCANCE e um bloco e meio dele)
					assertEquals(a.cor(), h.cor(), "o encostado mudou a pintura");
					assertEquals(a.extras(), h.extras(), "o encostado mudou a bateria");
					assertTrue(Math.hypot(a.x() - h.x(), a.z() - h.z()) <= PatinetesEncostados.ALCANCE + 1.5, "o encostado longe do lugar dele");
					trocas.merge("patinete_encostado", 1, Integer::sum);
				} else {
					fail("o chunk (" + cx + ", " + cz + "): " + a.tipo() + " virou " + h.tipo());
					continue;
				}
				deHoje.remove(h);
			}
			// o que sobrou de hoje é só da 2ª parte: a bicicleta infantil da praça, o carro do hidrante (a frente na forma do poste), a viatura
			// atrás do arrombado
			// a seção I (13/11/2026; Helipontos4C2, Garagens4C2): o helicóptero na laje do hospital e o carro e a bicicleta da garagem da casa
			List<Carro> daSecaoI = new ArrayList<>(Helipontos4C2.perto(r, cx, cz, cx + 15, cz + 15));
			daSecaoI.addAll(Garagens4C2.perto(r, cx, cz, cx + 15, cz + 15));
			for (Carro c : deHoje) {
				if (daSecaoI.contains(c)) {
					novos.merge(c.tipo() == TipoDeCarro.HELICOPTERO ? "heliponto_completo" : "garagem_da_casa", 1, Integer::sum);
					continue;
				}
				// a seção H (13/11/2026; CarroNaFita): o carro novo em cima da fita de pregos
				if (CarroNaFita.naFita(c)) {
					novos.merge("carro_na_fita", 1, Integer::sum);
					continue;
				}
				String novo = c.tipo() == TipoDeCarro.MOTO_DA_POLICIA && (c.extras() & TipoDeCarro.MOTO_DA_POLICIA.bit("socorro_cruz")) != 0 ? "moto_de_resgate"
						: c.tipo() == TipoDeCarro.PECA_PILHA_DE_PATINETES ? "pilha_de_patinetes"
						// as estações dos compartilhados (Compartilhados4C2, 12/11/2026): a presa e a largada, os patinetes da zona
						: c.tipo() == TipoDeCarro.BICICLETA || c.tipo() == TipoDeCarro.BICICLETA_DEPENADA ? "bicicleta_da_frota"
						: c.tipo() == TipoDeCarro.PATINETE ? "patinete_da_zona"
						: c.tipo() == TipoDeCarro.BICICLETA_INFANTIL ? "bicicleta_na_praca"
						// o ônibus articulado (Articulados, 12/11/2026): as caixas cujo ônibus está na lista de outro chunk
						: c.tipo() == TipoDeCarro.ONIBUS_ARTICULADO || c.tipo() == TipoDeCarro.ONIBUS_ARTICULADO_TRAS ? "onibus_articulado"
						: NoPoste.batidoNoPoste(c) ? "carro_no_hidrante"
						: c.tipo() == TipoDeCarro.POLICIA ? "viatura_atras" : null;
				assertNotNull(novo, "o chunk (" + cx + ", " + cz + "): " + c.tipo() + " entrou sem ser da 2ª parte");
				novos.merge(novo, 1, Integer::sum);
			}
			// os miúdos: os de antes todos, mais os tambores
			List<Miudos2C.Miudo> mh = new ArrayList<>(dh.miudos3C());
			for (Miudos2C.Miudo m : da.miudos3C()) {
				assertTrue(mh.remove(m), "o chunk (" + cx + ", " + cz + "): o miúdo " + m.coisa() + " sumiu com a 2ª parte");
			}
			for (Miudos2C.Miudo m : mh) {
				assertEquals(Miudos2C.Coisa.TAMBOR, m.coisa(), "o chunk (" + cx + ", " + cz + "): o miúdo " + m.coisa() + " entrou sem ser da 2ª parte");
				novos.merge("tambor", 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da 2ª parte da 4C em %d chunks: %d veículos iguais, os novos %s, as trocas %s%n",
				chunks.size(), iguais, novos, trocas);
		assertTrue(!novos.isEmpty() || !trocas.isEmpty(), "a amostra tem a 2ª parte");
	}
}
