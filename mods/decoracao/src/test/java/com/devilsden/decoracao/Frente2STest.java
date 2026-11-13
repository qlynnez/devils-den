package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carga;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.militar.Bases.Porte;

/**
 * A FRENTE 2S (a decoração parte 3, a onda 2, 30/10/2026; a lista §3.3 e §3.4): os setores do hospital, os itens novos nas faixas e só nos
 * ambientes deles, o mínimo de cada linha (um zero na medida é defeito), a regra do MUNDO na conta (a conta não é o mundo: o pendurado debaixo
 * do teto em bloco inteiro, com o ar de cima a baixo; o de parede com a parede de verdade no bloco dele; o do chão no ar com o piso firme),
 * as cenas raras, o socorro na marquise e os interiores da base (a roupa de cama, o despencado, o baú, a partida e o paiol).
 */
class Frente2STest {
	/**
	 * As provas desta classe são as das frentes de antes, na regra de antes da 4S (12/11/2026: a 4S muda o hospital, a farmácia, a
	 * delegacia, o quartel, o presídio e os públicos do abrigo de mangueira; a prova dela é o Frente4STest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}

	/** Os hospitais da amostra (de 3 a 6 andares, como os das vilas e das metrópoles) e o mobiliado de cada um. */
	record Mobiliado(Predio p, Volume v, List<Comodo> comodos, Interiores.Mobiliado m) {
	}

	static List<Mobiliado> amostra(Tipo tipo, int quantos, long semente) {
		SplittableRandom r = new SplittableRandom(semente);
		List<Mobiliado> l = new ArrayList<>();
		for (int k = 0; k < quantos; k++) {
			Predio p = InterioresTest.predio(tipo, r);
			if (tipo == Tipo.HOSPITAL) {
				p = new Predio(p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), 3 + r.nextInt(4), p.piso(), p.estilo(), p.frente(), p.estado(), p.semente());
			}
			Volume v = Arquiteto.projetar(p, List.of());
			l.add(new Mobiliado(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
		return l;
	}

	/** Os móveis do cômodo k (pelo y do piso; os pendurados no teto pela coluna e pelo y debaixo do teto do cômodo). */
	static List<Interiores.Movel> doComodo(Mobiliado h, int k) {
		Comodo c = h.comodos().get(k);
		List<Interiores.Movel> l = new ArrayList<>();
		for (Interiores.Movel m : h.m().moveis()) {
			int lx = m.x() - h.p().x0();
			int lz = m.z() - h.p().z0();
			int ly = m.y() - h.p().piso();
			boolean pendurado = m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO;
			if (c.contem(lx, lz) && (ly == c.y || pendurado && ly > c.y && ly < c.y + 4)) {
				l.add(m);
			}
		}
		return l;
	}

	@Test
	void osSetoresDoHospital() {
		List<Mobiliado> hs = amostra(Tipo.HOSPITAL, 80, 0x25_0001L);
		int triagem = 0;
		int laboratorio = 0;
		int interna = 0;
		int consultorios = 0;
		int comCorredor = 0;
		int andaresDeCima = 0;
		int centros4 = 0;
		int de4 = 0;
		int centros3 = 0;
		int de3 = 0;
		int uti = 0;
		Map<Ambiente, Integer> total = new EnumMap<>(Ambiente.class);
		for (Mobiliado h : hs) {
			Set<Ambiente> tem = new HashSet<>();
			Set<Integer> corredores = new HashSet<>();
			for (int k = 0; k < h.comodos().size(); k++) {
				Ambiente a = h.m().ambientes().get(k);
				tem.add(a);
				total.merge(a, 1, Integer::sum);
				consultorios += a == Ambiente.CONSULTORIO ? 1 : 0;
				if (a == Ambiente.CORREDOR_DO_HOSPITAL) {
					corredores.add(h.comodos().get(k).y);
				}
			}
			triagem += tem.contains(Ambiente.TRIAGEM) ? 1 : 0;
			laboratorio += tem.contains(Ambiente.LABORATORIO) ? 1 : 0;
			interna += tem.contains(Ambiente.FARMACIA_INTERNA) ? 1 : 0;
			uti += tem.contains(Ambiente.UTI) ? 1 : 0;
			comCorredor += corredores.size();
			andaresDeCima += h.p().andares() - 1;
			if (h.p().andares() >= 4) {
				de4++;
				centros4 += tem.contains(Ambiente.CENTRO_CIRURGICO) ? 1 : 0;
			} else if (h.p().andares() == 3) {
				de3++;
				centros3 += tem.contains(Ambiente.CENTRO_CIRURGICO) ? 1 : 0;
			}
			// na regra de antes, o hospital é a recepção e os quartos
			Interiores.Mobiliado antes = RegraDa2S.naRegraDeAntes(() -> Interiores.mobiliado(h.p(), h.v()));
			for (Ambiente a : antes.ambientes()) {
				assertTrue(a == Ambiente.RECEPCAO || a == Ambiente.ENFERMARIA || a == Ambiente.NENHUM, "na regra de antes, um setor: " + a);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os setores em %d hospitais: a triagem em %d, o laboratório em %d, a farmácia interna em %d, %d consultórios, "
				+ "o corredor em %d de %d andares de cima, o centro cirúrgico em %d de %d hospitais de 4+ andares e %d de %d de 3, a UTI em %d; os cômodos %s%n",
				hs.size(), triagem, laboratorio, interna, consultorios, comCorredor, andaresDeCima, centros4, de4, centros3, de3, uti, total);
		assertTrue(triagem >= hs.size() * 0.8, "a triagem: " + triagem);
		assertTrue(laboratorio >= hs.size() * 0.3 && laboratorio <= hs.size() * 0.7, "o laboratório (50%): " + laboratorio);
		assertTrue(interna >= hs.size() * 0.4 && interna <= hs.size() * 0.8, "a farmácia interna (60%): " + interna);
		assertTrue(consultorios >= hs.size(), "os consultórios: " + consultorios);
		assertTrue(comCorredor >= andaresDeCima * 0.7, "o corredor de cima: " + comCorredor + " de " + andaresDeCima);
		assertTrue(centros4 >= de4 * 0.8 && centros3 > 0 && centros3 < de3, "o centro cirúrgico: " + centros4 + "/" + de4 + ", " + centros3 + "/" + de3);
		assertTrue(uti >= (centros4 + centros3) * 0.8, "a UTI: " + uti);
	}

	/** O que define o cômodo pode ir até 80% (a ficha: a maca de exame no consultório, a bancada no laboratório, a mesa e o foco no centro). */
	static double maximo(Mobilia m, Ambiente a) {
		boolean define = m == Mobilia.MACA_DE_EXAME && a == Ambiente.CONSULTORIO || m == Mobilia.BANCADA_DE_LABORATORIO && a == Ambiente.LABORATORIO
				|| (m == Mobilia.MESA_CIRURGICA || m == Mobilia.FOCO_CIRURGICO || m == Mobilia.REGUA_DE_GASES) && a == Ambiente.CENTRO_CIRURGICO
				|| m == Mobilia.REGUA_DE_GASES && a == Ambiente.UTI || m == Mobilia.CAPELA_DE_EXAUSTAO && a == Ambiente.LABORATORIO;
		return define ? 1.0 : 0.6;
	}

	@Test
	void osItensNovosNasFaixasESoNosAmbientesDeles() {
		List<Mobiliado> todos = new ArrayList<>(amostra(Tipo.HOSPITAL, 120, 0x25_0002L));
		todos.addAll(amostra(Tipo.FARMACIA, 300, 0x25_0003L));
		Map<Ambiente, Integer> total = new EnumMap<>(Ambiente.class);
		Map<String, Integer> com = new TreeMap<>();
		Map<Mobilia, Integer> quantos = new EnumMap<>(Mobilia.class);
		for (Mobiliado h : todos) {
			for (int k = 0; k < h.comodos().size(); k++) {
				Ambiente a = h.m().ambientes().get(k);
				if (h.comodos().get(k).tamanho() < 6 || a == Ambiente.NENHUM) {
					continue;
				}
				total.merge(a, 1, Integer::sum);
				Set<Mobilia> aqui = new HashSet<>();
				for (Interiores.Movel m : doComodo(h, k)) {
					if (InterioresDaSaude.ONDE.containsKey(m.mobilia()) && m.mobilia() != Mobilia.MACA) {
						assertTrue(InterioresDaSaude.ONDE.get(m.mobilia()).contains(a), m.mobilia() + " fora dos ambientes dele: " + a);
						aqui.add(m.mobilia());
						quantos.merge(m.mobilia(), 1, Integer::sum);
					}
				}
				for (Mobilia m : aqui) {
					com.merge(m + "@" + a, 1, Integer::sum);
				}
			}
		}
		StringBuilder relato = new StringBuilder();
		StringBuilder fora = new StringBuilder();
		for (Map.Entry<Mobilia, Set<Ambiente>> e : InterioresDaSaude.ONDE.entrySet()) {
			if (e.getKey() == Mobilia.MACA) {
				continue;
			}
			// um zero na medida é defeito: cada item novo aparece
			assertTrue(quantos.getOrDefault(e.getKey(), 0) > 0, e.getKey() + ": nenhum na amostra");
			for (Ambiente a : e.getValue()) {
				int t = total.getOrDefault(a, 0);
				int n = com.getOrDefault(e.getKey() + "@" + a, 0);
				double f = t == 0 ? 0 : n / (double) t;
				relato.append(String.format(Locale.ROOT, " %s@%s=%.0f%%(%d)", e.getKey(), a, 100 * f, t));
				// a faixa de 20 a 60% (o que define, até 100%) nos ambientes com 30 cômodos ou mais na amostra; a faixa-guia e o carrinho são por
				// hospital e por andar (abaixo); os remédios da enfermaria e da farmácia, por cômodo
				boolean porCasa = e.getKey() == Mobilia.FAIXA_GUIA_NO_PISO || e.getKey() == Mobilia.CORTINA_DE_TRILHO && a == Ambiente.ENFERMARIA;
				if (t >= 30 && !porCasa && (f < 0.2 - 1e-9 || f > maximo(e.getKey(), a) + 1e-9)) {
					fora.append(String.format(Locale.ROOT, " %s@%s=%.0f%%", e.getKey(), a, 100 * f));
				}
			}
		}
		System.out.println("[medida] a 2S por ambiente (cômodos com o item / cômodos):" + relato + "; quantos: " + quantos);
		assertTrue(fora.isEmpty(), "fora da faixa:" + fora);
	}

	@Test
	void aFaixaGuiaPorHospital() {
		List<Mobiliado> hs = amostra(Tipo.HOSPITAL, 120, 0x25_0004L);
		int com = 0;
		int duas = 0;
		int setas = 0;
		for (Mobiliado h : hs) {
			Set<Integer> cores = new HashSet<>();
			for (Interiores.Movel m : h.m().moveis()) {
				if (m.mobilia() == Mobilia.FAIXA_GUIA_NO_PISO) {
					cores.add(m.variante() % 3);
					setas += m.variante() >= 3 ? 1 : 0;
				}
			}
			com += cores.isEmpty() ? 0 : 1;
			duas += cores.size() >= 2 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a faixa-guia em %d de %d hospitais (%d com duas cores), %d setas%n", com, hs.size(), duas, setas);
		assertTrue(com >= hs.size() * 0.25 && com <= hs.size() * 0.55 && duas > 0 && setas > 0, "a faixa-guia (40% dos hospitais): " + com);
	}

	@Test
	void aContaPassaPelaRegraDoMundo() {
		// a conta não é o mundo: cada peça da 2S passa pela regra que o Mobiliar usa, no Volume que a Construcao escreve (a laje do hospital em
		// bloco inteiro: InterioresDaSaude.TETO_FIRME)
		List<Mobiliado> todos = new ArrayList<>(amostra(Tipo.HOSPITAL, 120, 0x25_0005L));
		todos.addAll(amostra(Tipo.FARMACIA, 200, 0x25_0006L));
		int pendurados = 0;
		int trilhos = 0;
		int reguas = 0;
		int doChao = 0;
		for (Mobiliado h : todos) {
			Predio p = h.p();
			Volume v = h.v();
			Set<Long> teto = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Interiores.Movel m : h.m().moveis()) {
				if (!InterioresDaSaude.ONDE.containsKey(m.mobilia()) || m.mobilia() == Mobilia.MACA) {
					continue;
				}
				int lx = m.x() - p.x0();
				int ly = m.y() - p.piso();
				int lz = m.z() - p.z0();
				if (m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
					int topo = m.mobilia().doTrilho() ? ly + 2 : ly + 1;
					for (int y = ly - 1; y < topo; y++) {
						assertEquals(Peca.AR, v.em(lx, y, lz), "o pendurado sem o ar de cima a baixo: " + m);
					}
					assertTrue(InterioresDaSaude.TETO_FIRME.contains(v.em(lx, topo, lz)), "o pendurado sem o teto firme: " + m + " em " + v.em(lx, topo, lz));
					if (m.mobilia().doTrilho()) {
						// a cortina: o pé-direito de 3 (o pano até 4 px do chão) e o piso firme debaixo da célula do chão
						assertTrue(v.em(lx, ly - 2, lz).solida(), "a cortina sem o piso: " + m);
						trilhos++;
					}
					assertTrue(teto.add(((long) lx << 40) ^ ((long) ly << 20) ^ lz), "dois pendurados no mesmo bloco: " + m);
					colunas.add(((long) lx << 40) ^ ((long) (ly - (m.mobilia().doTrilho() ? 1 : 0)) / 4 << 20) ^ lz);
					pendurados++;
				} else if (m.mobilia().naParede()) {
					// o de parede (no bloco de cima do piso): o ar nele e a parede de verdade atrás, no bloco dele
					assertEquals(Peca.AR, v.em(lx, ly + 1, lz), "a régua dentro de algo: " + m);
					assertTrue(Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly + 1, lz - Comodos.DZ[m.rumo()])), "a régua sem a parede atrás: " + m);
					reguas++;
				} else {
					// o do chão: no ar, com o piso firme embaixo (a face de cima firme: o bloco inteiro do piso)
					assertTrue(v.em(lx, ly, lz) == Peca.AR && v.em(lx, ly - 1, lz).solida(), "o do chão voando ou dentro de algo: " + m);
					doChao++;
				}
			}
			// nenhum pendurado na coluna da luminária da parte 2
			for (Interiores.Emprestado e : h.m().emprestados()) {
				if (e.qual() == Interiores.Emprestimo.LUMINARIA_DE_TETO && e.acima() > 0) {
					long col = ((long) (e.x() - p.x0()) << 40) ^ ((long) (e.y() - p.piso() + e.acima() - 1) / 4 << 20) ^ (e.z() - p.z0());
					assertTrue(!colunas.contains(col), "o pendurado na coluna da luminária: " + e);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra do mundo: %d pendurados no teto (%d cortinas no trilho), %d réguas na parede, %d do chão%n", pendurados,
				trilhos, reguas, doChao);
		assertTrue(pendurados > 0 && trilhos > 0 && reguas > 0 && doChao > 0, "a medida achou um zero");
	}

	@Test
	void asCenasDaSaudeFicamRaras() {
		List<Mobiliado> farmacias = amostra(Tipo.FARMACIA, 600, 0x25_0007L);
		List<Mobiliado> hospitais = amostra(Tipo.HOSPITAL, 200, 0x25_0008L);
		int saqueadas = 0;
		int lotados = 0;
		int triagens = 0;
		for (Mobiliado h : farmacias) {
			saqueadas += h.m().cena() == Interiores.Cena.FARMACIA_SAQUEADA ? 1 : 0;
		}
		int internas = 0;
		for (Mobiliado h : hospitais) {
			if (h.m().cena() == Interiores.Cena.FARMACIA_SAQUEADA) {
				internas++;
			}
			if (h.m().cena() == Interiores.Cena.CORREDOR_LOTADO) {
				if (h.m().ambientes().get(h.m().comodoDaCena()) == Ambiente.RECEPCAO) {
					triagens++;
				} else {
					lotados++;
				}
			}
		}
		// o λ: ~6 farmácias de rua e ~0,5 hospital por caminhada de 10 km (a metrópole tem ~20 farmácias e 1 hospital; a caminhada vê um terço
		// dela e as vilas do caminho): a proposta, medida no medidor da integração
		double lambdaFarmacia = 6.0 * saqueadas / farmacias.size();
		double lambdaCorredor = 0.5 * (lotados + triagens + internas) / hospitais.size();
		System.out.printf(Locale.ROOT, "[medida] as cenas: a farmácia saqueada em %d de %d farmácias (λ ≈ %.2f por caminhada) e em %d de %d hospitais (a "
				+ "interna); o corredor lotado em %d e a triagem lotada em %d de %d hospitais (λ ≈ %.3f)%n", saqueadas, farmacias.size(), lambdaFarmacia,
				internas, hospitais.size(), lotados, triagens, hospitais.size(), lambdaCorredor);
		assertTrue(saqueadas > 0 && lotados > 0, "uma cena da 2S não nasceu: " + saqueadas + ", " + lotados);
		assertTrue(lambdaFarmacia <= 0.5 && lambdaCorredor <= 0.5, "as cenas da 2S passam do λ de 0,5");
		assertTrue(saqueadas <= farmacias.size() * 0.1 && lotados + triagens <= hospitais.size() * 0.15, "as cenas não são raras");
	}

	@Test
	void oSocorroTemAMacaEOCilindro() {
		// a mancha SOCORRO que a 2C deixa atrás da ambulância: a maca de rodas (de pé ou tombada) e o cilindro tombado, pela semente da mancha
		int macas = 0;
		int tombadas = 0;
		int cilindros = 0;
		for (int k = 0; k < 400; k++) {
			Carro amb = new Carro(TipoDeCarro.AMBULANCIA, 100.5 + k, 200.5, 64, 90f * (k % 4), 0, 0, Postura.Apoio.CHAO, 0, 0, 0, 0, 0, -1, -1, 0, 0, 0, k);
			Carga.Mancha m = new Carga.Mancha(amb.x() - 3, amb.z(), 1.5, Carga.Tipo.SOCORRO, 0x5000L + k * 7919L, List.of());
			List<Interiores.Movel> l = InterioresDaSaude.doSocorro(m, amb);
			assertEquals(l, InterioresDaSaude.doSocorro(m, amb), "o mesmo resultado duas vezes");
			for (Interiores.Movel x : l) {
				assertEquals(64, x.y(), "o socorro fora do chão da ambulância: " + x);
				if (x.mobilia() == Mobilia.MACA) {
					macas++;
					tombadas += x.estado() == Mobilia.Estado.TOMBADO ? 1 : 0;
				} else {
					assertEquals(Mobilia.CILINDRO_DE_OXIGENIO, x.mobilia());
					cilindros++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o socorro: a maca em %d de 400 manchas (%d tombadas), o cilindro em %d%n", macas, tombadas, cilindros);
		assertTrue(macas > 240 && macas < 360 && tombadas > macas * 0.25 && tombadas < macas * 0.55 && cilindros == 400, "o socorro fora da faixa");
		assertTrue(RegraDa2S.naRegraDeAntes(() -> InterioresDaSaude.socorrosPerto(null, 0, 0)).isEmpty(), "na regra de antes, o socorro da 2S nasceu");
	}

	@Test
	void aBaseDaSaude() {
		int beliches = 0;
		int[] roupa = new int[5];
		int baus = 0;
		int partidas = 0;
		int[] paiois = new int[3];
		int militares = 0;
		int vizinhos = 0;
		int terra = 0;
		int semTerra = 0;
		int terraDosOutros = 0;
		int colunasDeTerra = 0;
		int meiosDeTerra = 0;
		int semRampa = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				InterioresDaBase.Mobiliada b = InterioresDaBaseTest.base(p, k);
				Set<Long> despencados = new HashSet<>();
				Set<Long> ocupadas = new HashSet<>();
				for (Interiores.Movel m : b.moveis()) {
					if (!m.mobilia().naParede()) {
						ocupadas.add(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z());
					}
					if (m.mobilia() == Mobilia.BELICHE) {
						beliches++;
						roupa[m.variante()]++;
						if (m.variante() == 4) {
							despencados.add(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z());
						}
					}
					baus += m.mobilia() == Mobilia.BAU_DE_PE_DE_CAMA ? 1 : 0;
				}
				for (long d : despencados) {
					for (long e : new long[] {d + (1L << 40), d - (1L << 40), d + 1, d - 1}) {
						vizinhos += despencados.contains(e) ? 1 : 0;
					}
				}
				for (InterioresDaBase.Emprestado e : b.militares()) {
					assertTrue(!ocupadas.contains(((long) e.x() << 40) ^ ((long) e.y() << 20) ^ e.z()), "o militar em cima de um móvel: " + e);
					assertTrue(ocupadas.add(((long) e.x() << 40) ^ ((long) e.y() << 20) ^ e.z()), "dois militares na mesma célula: " + e);
					militares++;
				}
				partidas += b.partida() ? 1 : 0;
				if (b.paiol() != null) {
					paiois[b.paiol().ordinal()]++;
				}
				if (b.paiol() != null) {
					// a terra que entrou no paiol meio enterrado (o entulho e o lixo da 2S; a foto de 31/10/2026 mostrou o paiol sem ela),
					// contra a das bases dos outros paióis (o entulho da 2B, o de antes)
					int aqui = 0;
					for (Interiores.Movel m : b.moveis()) {
						aqui += m.mobilia() == Mobilia.ENTULHO_SOLTO || m.mobilia() == Mobilia.LIXO_ESPALHADO ? 1 : 0;
					}
					if (b.paiol() == InterioresDaBase.Paiol.ENTERRADO) {
						// a RAMPA (a revisão do integrador, 31/10/2026): as colunas de terra e a mais alta, em meios blocos
						int colunas = 0;
						int alta = 0;
						for (InterioresDaBase.Emprestado e : b.militares()) {
							if (e.qual() == InterioresDaBase.Militar.TERRA) {
								colunas++;
								alta = Math.max(alta, e.forma());
								meiosDeTerra += e.forma();
							}
						}
						colunasDeTerra += colunas;
						semRampa += colunas < 3 || alta < 3 ? 1 : 0;
						terra += aqui;
						semTerra += aqui == 0 ? 1 : 0;
					} else {
						terraDosOutros += aqui;
						for (InterioresDaBase.Emprestado e : b.militares()) {
							assertTrue(e.qual() != InterioresDaBase.Militar.TERRA, "a terra fora do paiol meio enterrado");
						}
					}
				}
			}
		}
		int bases = 3 * InterioresDaBaseTest.AMOSTRA;
		System.out.printf(Locale.ROOT, "[medida] a base da 2S: %d beliches (o de antes %d, arrumado %d, enrolado %d, desfeito %d, despencado %d), %d baús, "
				+ "a partida em %d de %d bases, o paiol arrombado %d, lacrado %d, enterrado %d, %d blocos militares emprestados%n", beliches, roupa[0], roupa[1],
				roupa[2], roupa[3], roupa[4], baus, partidas, bases, paiois[0], paiois[1], paiois[2], militares);
		assertTrue(beliches > 200 && roupa[1] > 0 && roupa[2] > 0 && roupa[3] > 0 && roupa[4] > 0, "a roupa de cama: um zero");
		assertTrue(roupa[4] <= beliches * 0.14 && roupa[4] >= beliches * 0.03, "o despencado (8%): " + roupa[4]);
		assertEquals(0, vizinhos, "dois despencados vizinhos");
		assertTrue(baus >= beliches * 0.15 && baus <= beliches * 0.5, "o baú no pé (40%): " + baus + " de " + beliches);
		assertTrue(partidas >= bases * 0.12 && partidas <= bases * 0.4, "a partida (1 em 4 bases): " + partidas);
		assertTrue(paiois[0] > paiois[1] && paiois[1] > 0 && paiois[2] > 0, "os paióis");
		assertTrue(militares > 0, "nenhum bloco militar emprestado");
		double media = terra / (double) paiois[2];
		double mediaDosOutros = terraDosOutros / (double) (paiois[0] + paiois[1]);
		System.out.printf(Locale.ROOT, "[medida] o paiol meio enterrado: a rampa de terra com %d colunas em %d bases (%.1f por base, %.1f meios blocos de "
				+ "altura em média; %d sem a rampa de 3 colunas e 1,5 bloco); o pé da rampa com %d entulhos e lixos (%.1f por base; nas bases dos outros "
				+ "paióis, %.1f)%n", colunasDeTerra, paiois[2], colunasDeTerra / (double) paiois[2], meiosDeTerra / (double) Math.max(1, colunasDeTerra),
				semRampa, terra, media, mediaDosOutros);
		assertEquals(0, semRampa, "todo paiol meio enterrado da amostra com a rampa (3 colunas, a mais alta com 1,5 bloco ou mais)");
	}
}
