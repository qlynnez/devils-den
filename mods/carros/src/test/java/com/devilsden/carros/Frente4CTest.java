package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FRENTE 4C DA DECORAÇÃO PARTE 3 (a onda 4, 05/11/2026; o Carros): cada linha medida nos mundos de teste (ComposicoesTest.mundo 11 e 22) com o
 * mínimo do que DEFINE cada variante (um zero na medida é defeito), as frequências contra a lista (o raro fica raro: até 60% dos lugares, 80% só
 * o que define o lugar; a cena com λ ≤ 0,5 por 10 km), a REGRA DO LUGAR de verdade (o chão da obra da mina, o piso livre da base, o pátio do
 * aeroporto, a calçada) e a PROVA DO LIMITE (na regra de antes, as listas de antes exatas; com a 4C, só as dela entram e só as trocadas no lugar
 * mudam, no lugar delas). Os números vão no [medida] (o -i do gradle).
 */
class Frente4CTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	private static boolean tem(Carro c, String extra) {
		return (c.extras() & c.tipo().bit(extra)) != 0;
	}

	private static Set<Long> colunas(Carro c) {
		Set<Long> s = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			s.add(Estacionar.coluna(cel.x(), cel.z()));
		}
		return s;
	}

	// ============================================================================================ a viatura, as persianas, a frota, o auto-escada
	@Test
	void naCidadeAViaturaAsPersianasAFrotaEOAutoEscada() {
		Map<String, Integer> n = new TreeMap<>();
		int viaturas = 0;
		int bombeiros = 0;
		int quarteis = 0;
		int quarteisDaMetropole = 0;
		int comFrota = 0;
		double ruaDasMetropoles = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDaMetropole planta = r.plantaDaMetropole(m);
				Set<Long> ruas = new HashSet<>();
				for (Trecho t : r.trechosPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					if (t.rua() && ruas.add(t.semente())) {
						ruaDasMetropoles += t.comprimento();
					}
				}
				Set<Long> comEscada = new HashSet<>();
				for (Predio p : planta.predios()) {
					if (p.tipo() == Predio.Tipo.DELEGACIA) {
						for (Carro c0 : NaFrente.doPredio(r, p)) {
							if (c0.tipo() != TipoDeCarro.POLICIA) {
								continue;
							}
							viaturas++;
							Carro c = Viaturas4C.trocada(c0);
							assertEquals(c0.x(), c.x(), 1e-9, "a viatura saiu do lugar");
							assertEquals(c0.extras() & ~TipoDeCarro.POLICIA.bit("giroflex"), c.extras() & c0.extras() & ~TipoDeCarro.POLICIA.bit("giroflex"),
									"a viatura perdeu um acessório de antes");
							for (String a : new String[] {"viatura_antena", "viatura_antena_torta", "viatura_antena_partida", "viatura_farol_frente",
									"viatura_farol_lado", "viatura_giroflex_torto", "viatura_giroflex_pendurado", "viatura_microfone", "viatura_colete_capo",
									"viatura_colete_teto"}) {
								if (tem(c, a)) {
									n.merge(a, 1, Integer::sum);
								}
							}
							assertTrue(!tem(c, "viatura_microfone") || c.portaAberta() == 0, "o microfone sem a porta do motorista aberta");
							assertTrue(!tem(c, "viatura_giroflex_pendurado") || c.portaAberta() != 1 && c.portaFaltando() != 1,
									"o giroflex pendurado com a porta da direita aberta");
							assertTrue(!(tem(c, "giroflex") && (tem(c, "viatura_giroflex_torto") || tem(c, "viatura_giroflex_pendurado"))),
									"dois giroflex");
						}
					}
					if (p.tipo() != Predio.Tipo.BOMBEIROS) {
						continue;
					}
					quarteis++;
					quarteisDaMetropole++;
					List<Carro> doQuartel = new ArrayList<>(NaFrente.doPredio(r, p));
					doQuartel.addAll(NoQuartel.doPredio(r, planta, p).veiculos());
					for (Carro c0 : doQuartel) {
						if (c0.tipo() != TipoDeCarro.BOMBEIRO) {
							continue;
						}
						bombeiros++;
						Object[] pa = Bombeiros4C.persianas(c0);
						if (pa == null) {
							continue;
						}
						Carro c = (Carro) pa[0];
						Mecanismo mec = (Mecanismo) pa[1];
						int f = mec.base9().faltando();
						assertTrue(f != 0, "a persiana aberta sem nenhuma aberta");
						n.merge("persianas", 1, Integer::sum);
						n.merge(Integer.bitCount(f) == 1 ? "persianas_uma" : f == 0xFF ? "persianas_todas" : "persianas_de_um_lado", 1, Integer::sum);
						n.merge(tem(c, "persianas_carga") ? "persianas_cheio" : "persianas_vazio", 1, Integer::sum);
						if (!Bombeiros4C.caidos(c, mec).isEmpty()) {
							n.merge("persianas_caidas", 1, Integer::sum);
						}
					}
					List<Bombeiros4C.Item> itens = Bombeiros4C.doQuartel(r, planta, p);
					Set<Long> ocupadas = new HashSet<>();
					for (Carro c : doQuartel) {
						ocupadas.addAll(colunas(c));
					}
					boolean frota = false;
					for (Bombeiros4C.Item it : itens) {
						Carro c = it.carro();
						for (long k : colunas(c)) {
							assertTrue(ocupadas.add(k), c.tipo() + " encosta noutro veículo do quartel");
						}
						n.merge(c.tipo().nome() + "/" + it.cena(), 1, Integer::sum);
						if (c.tipo() != TipoDeCarro.AUTO_ESCADA) {
							frota = true;
						} else {
							assertTrue(comEscada.add(p.semente()), "dois auto-escadas no mesmo quartel");
						}
						if (c.tipo() == TipoDeCarro.PICAPE_DE_COMANDO && tem(c, "caixa")) {
							n.merge("picape_com_a_caixa", 1, Integer::sum);
						}
						if (c.tipo() == TipoDeCarro.CAMINHAO_TANQUE) {
							assertTrue(tem(c, "socorro_chama_e") && tem(c, "socorro_chama_d"), "o auto-tanque sem a chama");
						}
					}
					comFrota += frota ? 1 : 0;
				}
			}
		}
		// ⛑ 06/11/2026 (o julgamento da 4C): a cena do auto-escada erguido (a erguida, até a janela e a torta) com λ ≤ 0,5 por caminhada de 10 km nas
		// ruas das metrópoles da amostra, no máximo uma por quartel (o quartel tem um auto-escada só: o doQuartel)
		int erguidas = n.getOrDefault("auto_escada/erguida", 0) + n.getOrDefault("auto_escada/ate_a_janela", 0) + n.getOrDefault("auto_escada/torta", 0);
		double lambda = erguidas / Math.max(1, ruaDasMetropoles / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] a cidade da 4C: %d viaturas, %d caminhões de bombeiro, %d quartéis (%d com a frota); %s; o auto-escada erguido "
				+ "%.3f por 10 km (%.0f blocos de rua)%n", viaturas, bombeiros, quarteis, comFrota, n, lambda, ruaDasMetropoles);
		assertTrue(erguidas > 0, "nenhum auto-escada erguido");
		assertTrue(lambda <= 0.5, "o auto-escada erguido acima de 0,5 por 10 km: " + lambda);
		for (String k : new String[] {"viatura_antena", "viatura_antena_torta", "viatura_antena_partida", "viatura_farol_frente", "viatura_farol_lado",
				"viatura_microfone", "persianas_uma", "persianas_de_um_lado", "persianas_todas", "persianas_cheio", "persianas_vazio", "persianas_caidas"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhuma " + k);
		}
		int antenas = n.getOrDefault("viatura_antena", 0) + n.getOrDefault("viatura_antena_torta", 0) + n.getOrDefault("viatura_antena_partida", 0);
		assertTrue(antenas <= 0.8 * viaturas, "a antena acima de 80% das viaturas: " + antenas);
		assertTrue(n.getOrDefault("persianas", 0) <= 0.6 * bombeiros, "as persianas acima de 60% dos caminhões: " + n.getOrDefault("persianas", 0));
		assertTrue(comFrota <= 0.6 * quarteis, "a frota acima de 60% dos quartéis: " + comFrota);
		int frotaTotal = 0;
		for (Map.Entry<String, Integer> e : n.entrySet()) {
			if (e.getKey().startsWith("auto_resgate/") || e.getKey().startsWith("caminhao_tanque/") || e.getKey().startsWith("picape_de_comando/")) {
				frotaTotal += e.getValue();
			}
		}
		assertTrue(frotaTotal > 0, "nenhum veículo da frota");
		for (String tipo : new String[] {"auto_resgate/", "caminhao_tanque/", "picape_de_comando/"}) {
			assertTrue(n.keySet().stream().anyMatch(k -> k.startsWith(tipo)), "nenhum " + tipo);
		}
		assertTrue(n.keySet().stream().anyMatch(k -> k.startsWith("auto_escada/")), "nenhum auto-escada");
	}

	// ============================================================================================ as bases militares
	@Test
	void nasBasesAsViaturasCarregadasOHelicopteroEOsNovos() {
		Map<String, Integer> n = new TreeMap<>();
		int bases = 0;
		int jipes = 0;
		int helicopteros = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			BasesDoMundo md = BasesDoMundo.de(r);
			Set<Long> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (PlantaDaBase p : md.perto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000, 0)) {
					if (!vistas.add(p.sitio().semente())) {
						continue;
					}
					bases++;
					List<Carro> antes = NaBase2C.daBase(p, NaBase.daBase(p)).veiculos();
					List<Carro> hoje = NaBase4C.daBase(p, antes);
					assertTrue(hoje.size() >= antes.size(), "a 4C tirou veículo da base");
					Set<Long> ocupadas = new HashSet<>();
					for (int i = 0; i < hoje.size(); i++) {
						Carro c = hoje.get(i);
						if (i < antes.size()) {
							Carro a = antes.get(i);
							assertEquals(a.semente(), c.semente(), "a troca mudou a ordem");
							assertEquals(a.x(), c.x(), 1e-9, "a troca saiu do lugar");
							assertEquals(a.tipo(), c.tipo(), "a troca mudou o tipo");
							jipes += c.tipo() == TipoDeCarro.JIPE ? 1 : 0;
							helicopteros += c.tipo() == TipoDeCarro.HELICOPTERO ? 1 : 0;
						} else {
							// o novo: no piso livre do desenho, sem encostar em ninguém
							for (Pegada.Celula cel : Pegada.celulas(c)) {
								assertTrue(NaBase4C.chaoLivre(p, cel.x(), cel.z()), c.tipo() + " fora do piso livre da base em " + cel);
							}
							n.merge("novo/" + c.tipo().nome(), 1, Integer::sum);
						}
						for (String a : new String[] {"transmissao_antena", "sapa_ferramentas", "socorro_macas", "tropa_mochilas", "tropa_lona_enrolada",
								"tropa_carga_caida", "tropa_escotilha", "tropa_interior", "travas_rotor", "travas_capas", "travas_escora", "socorro_guincho",
								"tropa_bancos", "mangueira_puxada", "tampas_abertas", "shelter_mastro", "shelter_cruz", "shelter_porta_aberta",
								"shelter_porta_no_chao", "carga", "carga_lona", "tanque", "gerador", "cozinha", "torre_de_luz", "inteira", "torta", "partida",
								"cavaletes"}) {
							if (c.tipo().bit(a) != 0 && tem(c, a)) {
								n.merge(c.tipo().nome() + "/" + a, 1, Integer::sum);
							}
						}
					}
					for (Carro c : hoje) {
						if (c.tipo() == TipoDeCarro.REBOQUE_MILITAR && Veiculos4C.engatado(c, hoje)) {
							n.merge("reboque_engatado", 1, Integer::sum);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as bases da 4C: %d bases, %d jipes, %d helicópteros; %s%n", bases, jipes, helicopteros, n);
		assertTrue(bases >= 4, "poucas bases na amostra: " + bases);
		for (String k : new String[] {"jipe/transmissao_antena", "jipe/sapa_ferramentas", "jipe/socorro_macas", "caminhao_militar/tropa_mochilas",
				"caminhao_militar/tropa_lona_enrolada", "blindado/tropa_escotilha", "blindado/tropa_interior", "helicoptero/travas_rotor",
				"helicoptero/socorro_macas", "helicoptero/travas_escora", "novo/caminhao_tanque_militar", "novo/caminhao_com_shelter", "novo/reboque_militar",
				"novo/peca_pa_do_rotor", "novo/peca_shelter", "caminhao_tanque_militar/mangueira_puxada", "caminhao_com_shelter/shelter_cruz",
				"caminhao_com_shelter/shelter_mastro", "peca_pa_do_rotor/inteira", "peca_pa_do_rotor/torta", "peca_pa_do_rotor/partida",
				"peca_pa_do_rotor/cavaletes", "reboque_engatado"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhum " + k);
		}
	}

	// ============================================================================================ os aeroportos
	@Test
	void nosAeroportosACarretaOCciOsCalcosEOIsopor() {
		Map<String, Integer> n = new TreeMap<>();
		int aeroportos = 0;
		int filas = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistos = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (PlantaDoAeroporto p : r.aeroportos().perto(m.x() - 1500, m.z() - 1500, m.x() + 1500, m.z() + 1500, 0)) {
					if (!vistos.add(p.sitio().semente())) {
						continue;
					}
					aeroportos++;
					Aeroporto4C.DoAeroporto d = Aeroporto4C.doAeroporto(p, r);
					Map<Long, Carro> deAntes = new HashMap<>();
					for (NoAeroporto.NoPatio v : NoAeroporto.doAeroporto(p)) {
						deAntes.put(v.carro().semente(), v.carro());
						filas += v.carro().tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM ? 1 : 0;
					}
					for (Carro c : d.trocas().values()) {
						Carro a = deAntes.get(c.semente());
						assertNotNull(a, "a carreta trocada sem a de antes");
						assertEquals(a.x(), c.x(), 1e-9, "a carreta saiu do lugar");
						assertEquals(TipoDeCarro.CARRETA_DE_BAGAGEM.comprimento, c.tipo().comprimento, "a caixa da carreta mudou");
						assertEquals(TipoDeCarro.CARRETA_DE_BAGAGEM.largura, c.tipo().largura, "a caixa da carreta mudou");
						n.merge("carreta", 1, Integer::sum);
						for (String a2 : new String[] {"conteiner", "conteiner_aberto", "pallet"}) {
							if (tem(c, a2)) {
								n.merge("carreta/" + a2, 1, Integer::sum);
							}
						}
					}
					for (NoAeroporto.NoPatio v : d.veiculos()) {
						n.merge(v.grupo() < 3000 ? "cci_no_quartel" : "cci_no_destroco", 1, Integer::sum);
						for (Pegada.Celula cel : Pegada.celulas(v.carro())) {
							assertTrue(p.chaoLivre(cel.x(), cel.z()), "o CCI fora do chão livre do aeroporto em " + cel);
						}
					}
					for (Miudos2C.Miudo mi : d.miudos()) {
						n.merge(mi.coisa().name(), 1, Integer::sum);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os aeroportos da 4C: %d aeroportos, %d carretas de bagagem nas filas; %s%n", aeroportos, filas, n);
		for (String k : new String[] {"carreta", "carreta/conteiner", "carreta/conteiner_aberto", "carreta/pallet", "cci_no_quartel", "CALCO_DE_RODA"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhum " + k);
		}
		assertTrue(n.getOrDefault("carreta", 0) <= 0.6 * filas, "a carreta de contêiner acima de 60% das carretas: " + n.getOrDefault("carreta", 0));
	}

	// ============================================================================================ a mina: a perfuratriz e o pipa
	@Test
	void naMinaAPerfuratrizEOPipaNoChaoDaObra() {
		Map<String, Integer> cenas = new TreeMap<>();
		int minas = 0;
		int comPerfuratriz = 0;
		int comPipa = 0;
		for (Object[] o : Frente3CTest.minas()) {
			MineradorasDoMundo md = (MineradorasDoMundo) o[1];
			PlantaDaMineradora p = (PlantaDaMineradora) o[2];
			minas++;
			boolean perf = false;
			boolean pipa = false;
			Set<Long> colunas = new HashSet<>();
			for (var l : p.lugaresDoCaminhao()) {
				colunas.addAll(colunas(NaMineradora.caminhao(l, NaMineradora.daMina(md, l))));
			}
			for (NaMineradora3C.Maquina m : NaMineradora3C.daMina(md, p).maquinas()) {
				colunas.addAll(colunas(m.carro()));
			}
			for (NaMineradora3C.Maquina m : NaMineradora4C.daMina(md, p)) {
				Carro c = m.carro();
				cenas.merge(c.tipo().nome() + "/" + m.cena(), 1, Integer::sum);
				perf |= c.tipo() == TipoDeCarro.PERFURATRIZ;
				pipa |= c.tipo() == TipoDeCarro.CAMINHAO_TANQUE;
				// a regra do chão da obra: cada coluna da pegada no topo da planta (o chão do veículo), sem outro veículo
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					assertEquals((int) Math.round(c.chao()) - 1, p.alvo(cel.x(), cel.z(), (int) Math.round(c.chao()) - 1),
							c.tipo() + " fora do chão da obra em " + cel);
					assertTrue(colunas.add(Estacionar.coluna(cel.x(), cel.z())) || cel.y() > c.mestreY(), c.tipo() + " encosta noutro veículo em " + cel);
				}
				if (c.tipo() == TipoDeCarro.PERFURATRIZ) {
					assertEquals(PlantaDaMineradora.Chao.CAVA, p.chao(c.mestreX(), c.mestreZ()), "a perfuratriz fora da bancada da cava");
				} else {
					assertTrue(tem(c, "rega_barra") || tem(c, "rega_barra_torta") || tem(c, "rega_barra_caida"), "o pipa sem a barra");
				}
			}
			comPerfuratriz += perf ? 1 : 0;
			comPipa += pipa ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a mina da 4C em %d minas: a perfuratriz em %d, o pipa em %d; as cenas %s%n", minas, comPerfuratriz, comPipa,
				cenas);
		assertTrue(minas >= 10, "poucas minas na amostra: " + minas);
		for (String k : new String[] {"perfuratriz/em_pe", "perfuratriz/deitada", "perfuratriz/torta", "caminhao_tanque/pipa"}) {
			assertTrue(cenas.getOrDefault(k, 0) > 0, "nenhuma " + k);
		}
		// a perfuratriz define a mina (o dono pediu: uma por mina), até o teto de 80% + a segunda; o pipa em até 80%
		assertTrue(comPerfuratriz >= 0.5 * minas, "a perfuratriz em menos da metade das minas: " + comPerfuratriz);
		assertTrue(comPipa <= 0.8 * minas, "o pipa acima de 80% das minas: " + comPipa);
	}

	// ============================================================================================ a calçada: a bicicleta infantil
	// ⛑ 06/11/2026 (o julgamento da 4C: "cada item só nos lugares da lista dele"; a RU 16: "as calçadas da vila, as praças, a frente da escola"):
	// a calçada da rua só na vila; na metrópole, só a frente da escola (a praça da vila ficou de fora: o relatório). Cada onde contado à parte
	@Test
	void naCalcadaABicicletaInfantilRara() {
		Map<String, Integer> n = new TreeMap<>();
		double ruaDaVila = 0;
		int escolas = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			List<Povoado> cidades = new ArrayList<>();
			int k = 0;
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				if (k++ < 4) {
					cidades.add(m);
				}
			}
			int vilas = 0;
			for (int cx = 0; cx < 24 && vilas < 60; cx++) {
				for (int cz = 0; cz < 24 && vilas < 60; cz++) {
					Povoado v = r.povoados().noDaCelula(cx, cz);
					if (v != null && v.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.VILA) {
						cidades.add(v);
						vilas++;
					}
				}
			}
			Set<Long> predios = new HashSet<>();
			for (Povoado m : cidades) {
				boolean metropole = m.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE;
				Set<Long> vistos = new HashSet<>();
				for (Trecho t : r.trechosPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					if (!t.rua() || !vistos.add(t.semente())) {
						continue;
					}
					if (!metropole) {
						ruaDaVila += t.comprimento();
					}
					for (Calcada4C.Item it : Calcada4C.daRua(r, t)) {
						Carro c = it.carro();
						n.merge(it.cena(), 1, Integer::sum);
						n.merge("bicicletas", 1, Integer::sum);
						n.merge((metropole ? "metropole/" : "vila/") + it.onde(), 1, Integer::sum);
						assertTrue(!metropole || !it.onde().equals("rua"), "a bicicleta infantil na calçada da rua da metrópole");
						if (it.cena().equals("tombada")) {
							assertTrue(!tem(c, "rodinha_e") || !tem(c, "rodinha_d"), "a tombada com as duas rodinhas");
						}
						assertTrue(Pegada.temMeio(c), "a bicicleta sem o bloco do meio");
					}
				}
				for (com.devilsden.ruinas.cidade.Planta planta : r.plantasPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					for (Predio p : planta.predios()) {
						if (p.tipo() == Predio.Tipo.ESCOLA && predios.add(p.semente())) {
							escolas++;
						}
					}
				}
			}
		}
		int naEscola = n.getOrDefault("metropole/escola", 0) + n.getOrDefault("vila/escola", 0);
		double lambda = n.getOrDefault("vila/rua", 0) / Math.max(1, ruaDaVila / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] a calçada da 4C: %.0f blocos de rua das vilas, %d escolas; %s; na calçada da vila %.2f por 10 km%n",
				ruaDaVila, escolas, n, lambda);
		for (String c : new String[] {"de_pe", "apoiada", "tombada", "vila/rua"}) {
			assertTrue(n.getOrDefault(c, 0) > 0, "nenhuma bicicleta " + c);
		}
		assertTrue(naEscola > 0, "nenhuma bicicleta na frente da escola");
		assertTrue(naEscola <= 0.6 * escolas, "a bicicleta em mais de 60% das escolas: " + naEscola + " de " + escolas);
	}

	// ============================================================================================ a prova do limite
	@Test
	void aRegraDeAntesSaiExataEA4CSoAcrescentaOsDela() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> chunks = new LinkedHashSet<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			int a = m.raio() + 30;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
				}
			}
			break;
		}
		MineradorasDoMundo md = MineradorasDoMundo.de(r);
		List<PlantaDaMineradora> plantas = new ArrayList<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (PlantaDaMineradora p : md.perto(m.x() - 2500, m.z() - 2500, m.x() + 2500, m.z() + 2500, 0)) {
				if (!plantas.contains(p) && plantas.size() < 4) {
					plantas.add(p);
				}
			}
		}
		for (PlantaDaMineradora pm : plantas) {
			int[] q = pm.alcance();
			for (int x0 = Math.floorDiv(q[0], 16) * 16; x0 <= q[2]; x0 += 16) {
				for (int z0 = Math.floorDiv(q[1], 16) * 16; z0 <= q[3]; z0 += 16) {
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
			List<Carro> antes = RegraDa4C.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
			// ⛑ 10/11/2026 (a 2ª parte da 4C): a prova da 1ª parte na regra de antes da 2ª (a prova dela é o Frente4C2Test)
			List<Carro> hoje = RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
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
				assertNotNull(h, "o chunk (" + cx + ", " + cz + "): " + a.tipo() + " sumiu com a 4C");
				String troca;
				if (a.tipo() == TipoDeCarro.POLICIA && h.tipo() == TipoDeCarro.POLICIA) {
					troca = "viatura";
					assertEquals(a.extras() & ~TipoDeCarro.POLICIA.bit("giroflex"), h.extras() & a.extras() & ~TipoDeCarro.POLICIA.bit("giroflex"),
							"a viatura perdeu um acessório de antes");
				} else if (a.tipo() == TipoDeCarro.BOMBEIRO && h.tipo() == TipoDeCarro.BOMBEIRO) {
					troca = "persianas";
					assertEquals(a.extras(), h.extras() & ~TipoDeCarro.BOMBEIRO.bit("persianas_carga"), "o caminhão de bombeiro mudou além da carga");
				} else if (a.tipo() == TipoDeCarro.BOMBEIRO && h.tipo() == TipoDeCarro.AUTO_RESGATE) {
					// o auto-resgate do resgate na rodovia: a mesma frente, recuado o que ele é mais comprido (ao longo do rumo)
					double recuo = (TipoDeCarro.AUTO_RESGATE.comprimento - TipoDeCarro.BOMBEIRO.comprimento) / 32.0;
					assertEquals(recuo, Math.hypot(a.x() - h.x(), a.z() - h.z()), 1e-6, "o auto-resgate fora do lugar do caminhão");
					assertEquals(a.rumo(), h.rumo(), 1e-6, "o auto-resgate virou");
					deHoje.remove(h);
					trocas.merge("resgate", 1, Integer::sum);
					continue;
				} else {
					fail("o chunk (" + cx + ", " + cz + "): " + a.tipo() + " virou " + h.tipo());
					continue;
				}
				deHoje.remove(h);
				assertEquals(a.x(), h.x(), 1e-9, troca + " saiu do lugar");
				assertEquals(a.z(), h.z(), 1e-9, troca + " saiu do lugar");
				trocas.merge(troca, 1, Integer::sum);
			}
			// o que sobrou de hoje é só da 4C: os tipos novos, o auto-tanque da frota e o pipa (o caminhão-tanque com os acessórios da 4C), o auto-
			// resgate do resgate (no lugar do caminhão de bombeiro: a mesma semente)
			for (Carro c : deHoje) {
				boolean da4C = switch (c.tipo()) {
					case AUTO_ESCADA, AUTO_RESGATE, PICAPE_DE_COMANDO, PERFURATRIZ, BICICLETA_INFANTIL -> true;
					case CAMINHAO_TANQUE -> tem(c, "socorro_chama_e") || tem(c, "rega_pivo");
					default -> false;
				};
				assertTrue(da4C, "o chunk (" + cx + ", " + cz + "): " + c.tipo() + " entrou sem ser da 4C");
				novos.merge(c.tipo().nome(), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da 4C em %d chunks: %d veículos iguais, os novos da 4C %s, as trocas no lugar %s%n",
				chunks.size(), iguais, novos, trocas);
		assertTrue(!novos.isEmpty(), "a amostra tem veículos da 4C");
	}

	private static void fail(String m) {
		org.junit.jupiter.api.Assertions.fail(m);
	}
}
