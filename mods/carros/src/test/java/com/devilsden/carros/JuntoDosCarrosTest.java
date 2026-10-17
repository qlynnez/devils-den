package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PEÇAS SOLTAS JUNTO DOS CARROS (16/10/2026, JuntoDosCarros): nas rodovias e nas ruas de uma metrópole sintética (o terreno do
 * CarrosTest), com o chão da conta (Frota.apoioDaRoda, o topo do asfalto, do acostamento, do barranco e da calçada) no papel do mundo:
 * nada flutua nem entra no chão (o topo de todas as colunas debaixo da peça é o chão dela), nada encosta num carro nem noutra peça (as
 * células e o retângulo com a folga), cada peça num chunk só e com o bloco do meio; os carros saem iguais (as peças são acréscimo). Nos
 * postos (o desenho do Arquiteto), as pilhas de pneus ficam a céu aberto, no chão do lote, encostadas numa parede ou nos pneus, fora dos
 * carros das bombas. Num chão com paredes e células ocupadas, nenhuma peça entra nelas. As medidas saem impressas ("[medida]").
 */
class JuntoDosCarrosTest {
	private static final Povoados SAL = new Povoados(91, (x, z) -> false);

	private static Greide terreno() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	/** Os trechos do teste: 10 rodovias longas entre vilas e as ruas de uma metrópole. */
	private static List<Trecho> trechos(Greide g, List<Frota.Cidade> cidades) {
		List<Trecho> lista = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			Povoado a = new Povoado(Povoados.Tipo.VILA, 8000 + i * 3000, -6000 + i * 900, 120, 3 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, 8000 + i * 3000 + 2600, -6000 + i * 900 + 1900, 120, 40 + i);
			lista.add(SAL.trecho(a, b));
			cidades.add(null);
		}
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		PlantaDaMetropole planta = PlantaDaMetropole.de(metro, SAL, g, List.of(), new double[] {25, 25, 25, 25});
		for (Trecho rua : planta.ruas()) {
			lista.add(rua);
			cidades.add(new Frota.Cidade(metro.semente(), true));
		}
		return lista;
	}

	private static String contagem(Map<String, int[]> m) {
		StringBuilder s = new StringBuilder();
		m.forEach((k, v) -> s.append(k).append('=').append(v[0]).append(' '));
		return s.toString().trim();
	}

	private static long chave(int x, int y, int z) {
		return JuntoDosCarros.chave(x, y, z);
	}

	/** Os chunks (x0, z0) que os retângulos dos candidatos tocam. */
	private static Set<Long> chunks(List<JuntoDosCarros.Solta> candidatos) {
		Set<Long> s = new LinkedHashSet<>();
		for (JuntoDosCarros.Solta pc : candidatos) {
			for (Carro p : pc.lugares()) {
				double[] l = JuntoDosCarros.Retangulo.de(p).limites(0);
				for (int x : new int[] {(int) Math.floor(l[0]) >> 4, (int) Math.floor(l[2]) >> 4}) {
					for (int z : new int[] {(int) Math.floor(l[1]) >> 4, (int) Math.floor(l[3]) >> 4}) {
						s.add(((long) x << 32) ^ (z & 0xFFFFFFFFL));
					}
				}
			}
		}
		return s;
	}

	/** As sementes das peças (cada peça tem uma; os lugares de reserva dela, a mesma). */
	private static Set<Long> sementes(List<JuntoDosCarros.Solta> pecas) {
		Set<Long> s = new HashSet<>();
		for (JuntoDosCarros.Solta pc : pecas) {
			for (Carro p : pc.lugares()) {
				assertEquals(pc.primeiro().semente(), p.semente(), "um lugar de reserva com outra semente");
				assertEquals(pc.primeiro().tipo(), p.tipo(), "um lugar de reserva com outro tipo");
			}
			s.add(pc.primeiro().semente());
		}
		return s;
	}

	/**
	 * ⛑ 17/10/2026 (a integração da onda 1; um conflito semântico entre a 1V e a 1E): a conta roda com a rede da rodovia (a de hoje) e na regra de
	 * antes dos postes (RedeDaRodovia.naRegraDeAntes). A 1V mediu as peças na cor do carro com os postes de antes (39 de 140, 28%: o teste guardava
	 * 25%); com a rede da 1E, as 10 rodovias longas têm menos carros batidos no poste (664 carros contra 681: o batido segue os postes do regime) e
	 * menos peças de batido (o capô 11 → 5, a frente arrancada 12 → 9): 29 de 124 (23%). Na regra de antes, a conta dá os números da 1V (a guarda
	 * de 25% fica nela, a prova de que as peças da 1V não mudaram); com a rede, a guarda é de 20% (antes da 1V, 13%: o estudo dos veículos, §0).
	 */
	@Test
	void nasRuasENasRodoviasNadaFlutuaNadaEncostaEOsCarrosNaoMudam() {
		int[] hoje = asPecasDosTrechos("");
		int[] antes = com.devilsden.ruinas.estrada.RedeDaRodovia.naRegraDeAntes(() -> asPecasDosTrechos(" (na regra de antes dos postes)"));
		assertTrue(antes[0] >= 0.25 * antes[1], "poucas peças na cor do carro na regra de antes dos postes: " + antes[0] + " de " + antes[1]);
		assertTrue(hoje[0] >= 0.20 * hoje[1], "poucas peças na cor do carro com a rede da rodovia: " + hoje[0] + " de " + hoje[1]);
	}

	/** A conta das peças dos trechos (as regras de cada peça, os carros que não mudam), impressa com o rótulo: {na cor do carro, postas}. */
	private static int[] asPecasDosTrechos(String rotulo) {
		Greide g = terreno();
		Desgaste d = new Desgaste(SAL);
		List<Frota.Cidade> cidades = new ArrayList<>();
		List<Trecho> lista = trechos(g, cidades);
		Map<String, int[]> porTipo = new TreeMap<>();
		int carros = 0;
		int semRodas = 0;
		int semRodasComRoda = 0;
		int semPorta = 0;
		int semPortaComPorta = 0;
		int candidatosTotal = 0;
		int postasTotal = 0;
		int comACorDoCarro = 0;
		int deRodovia = 0;
		double km = 0;
		for (int i = 0; i < lista.size(); i++) {
			Trecho t = lista.get(i);
			Frota.Cidade cidade = cidades.get(i);
			List<Carro> doTrecho = cidade == null ? Frota.sortear(t, g, d) : Frota.sortear(t, g, d, cidade);
			List<Carro> antes = List.copyOf(doTrecho);
			if (!t.rua()) {
				km += t.comprimento() / 1000.0;
			}
			List<JuntoDosCarros.Solta> candidatos = new ArrayList<>();
			for (Carro c : doTrecho) {
				List<JuntoDosCarros.Solta> dele = JuntoDosCarros.doCarro(c);
				assertEquals(dele, JuntoDosCarros.doCarro(c), "a mesma conta, as mesmas peças");
				candidatos.addAll(dele);
			}
			List<JuntoDosCarros.Solta> doAcostamento = JuntoDosCarros.daRodovia(t, g, d);
			Set<Long> doAcostamentoS = sementes(doAcostamento);
			assertEquals(doAcostamento, JuntoDosCarros.daRodovia(t, g, d), "a mesma conta, os mesmos pneus");
			candidatos.addAll(doAcostamento);
			candidatosTotal += candidatos.size();
			// o mundo da conta: o chão é o do trecho; as células dos carros já estão postas
			Set<Long> dosCarros = new HashSet<>();
			for (Carro c : doTrecho) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					dosCarros.add(chave(cel.x(), cel.y(), cel.z()));
				}
			}
			JuntoDosCarros.Chao chao = new JuntoDosCarros.Chao() {
				@Override
				public double topo(int bx, int bz, double perto) {
					return Frota.apoioDaRoda(t, g, d, bx + 0.5, bz + 0.5);
				}

				@Override
				public boolean livre(int x, int y, int z) {
					return !dosCarros.contains(chave(x, y, z));
				}
			};
			List<Carro> postas = new ArrayList<>();
			for (long ch : chunks(candidatos)) {
				int x0 = (int) (ch >> 32) << 4;
				int z0 = (int) ch << 4;
				for (Carro p : JuntoDosCarros.noChunk(candidatos, doTrecho, x0, z0, chao)) {
					// cada peça num chunk só
					assertTrue(p.x() >= x0 - 1 && p.x() <= x0 + 17 && p.z() >= z0 - 1 && p.z() <= z0 + 17, "a peça longe do chunk dela");
					postas.add(p);
				}
			}
			// nenhuma peça duas vezes (dois chunks, dois lugares)
			Set<Long> vistas = new HashSet<>();
			for (Carro p : postas) {
				assertTrue(vistas.add(p.semente()), "uma peça posta duas vezes: " + p);
			}
			conferir(postas, doTrecho, (bx, bz) -> Frota.apoioDaRoda(t, g, d, bx + 0.5, bz + 0.5));
			// os carros não mudam: a lista do trecho e o sorteio de novo saem iguais
			assertEquals(antes, doTrecho, "a lista dos carros mudou");
			assertEquals(antes, cidade == null ? Frota.sortear(t, g, d) : Frota.sortear(t, g, d, cidade), "o sorteio dos carros mudou");
			postasTotal += postas.size();
			for (Carro p : postas) {
				porTipo.computeIfAbsent(p.tipo().name(), k -> new int[1])[0]++;
				comACorDoCarro += naCorDoCarro(p) ? 1 : 0;
				deRodovia += doAcostamentoS.contains(p.semente()) ? 1 : 0;
			}
			for (Carro c : doTrecho) {
				carros++;
				Set<Long> dele = sementes(JuntoDosCarros.doCarro(c));
				boolean roda = false;
				boolean porta = false;
				for (Carro p : postas) {
					if (dele.contains(p.semente())) {
						roda |= p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO || p.tipo() == TipoDeCarro.PECA_RODA;
						porta |= p.tipo() == TipoDeCarro.PECA_PORTA_DE_CARRO;
					}
				}
				if (c.rodas() == 2 && JuntoDosCarros.temPecas(c.tipo())) {
					semRodas++;
					semRodasComRoda += roda ? 1 : 0;
				}
				if (c.portaFaltando() >= 0 && JuntoDosCarros.temPecas(c.tipo()) && !JuntoDosCarros.grande(c.tipo())) {
					semPorta++;
					semPortaComPorta += porta ? 1 : 0;
				}
			}
		}
		System.out.printf("[medida] %d carros em %d trechos (%.1f km de rodovia)%s: %d candidatos, %d peças postas (%.0f%%); por tipo %s%n", carros,
				lista.size(), km, rotulo, candidatosTotal, postasTotal, 100.0 * postasTotal / Math.max(1, candidatosTotal), contagem(porTipo));
		System.out.printf("[medida] sem rodas com a roda perto: %d de %d; sem porta com a porta no chão: %d de %d; pneus do acostamento: %d (%.1f por km)%n",
				semRodasComRoda, semRodas, semPortaComPorta, semPorta, deRodovia, deRodovia / Math.max(0.1, km));
		// ⛑ 17/10/2026 (a atualização de variação, a 1V; o plano §5.2 B): a cor do carro nas peças postas (a porta, o capô, a frente arrancada, o
		// para-choque pintado, as miudezas com o retrovisor); antes, 13% (o estudo dos veículos, §0); medido 28% (a meta do plano era 35%: metade
		// das peças postas são as rodas do carro sem rodas). O teste guarda os 25%
		System.out.printf(java.util.Locale.ROOT, "[medida] as peças postas na cor do carro%s: %d de %d (%.0f%%)%n", rotulo, comACorDoCarro, postasTotal,
				100.0 * comACorDoCarro / Math.max(1, postasTotal));
		for (TipoDeCarro t : List.of(TipoDeCarro.PECA_RODA_DE_CARRO, TipoDeCarro.PECA_PORTA_DE_CARRO, TipoDeCarro.PECA_PARA_CHOQUE,
				TipoDeCarro.PECA_MIUDEZAS)) {
			assertTrue(porTipo.getOrDefault(t.name(), new int[1])[0] > 0, t + ": nenhuma posta");
		}
		assertTrue(deRodovia > 0, "nenhum pneu no acostamento");
		assertTrue(semRodasComRoda > semRodas * 0.25, "a roda perto do carro sem rodas: " + semRodasComRoda + " de " + semRodas);
		return new int[] {comACorDoCarro, postasTotal};
	}

	/** O topo da coluna (o chão do mundo da conta). */
	private interface Topo {
		double em(int bx, int bz);
	}

	/**
	 * As regras de toda peça posta: o bloco do meio, o chão de um topo só em todas as colunas debaixo dela (nada no ar, nada enterrado),
	 * a célula mais baixa no chão, nenhuma célula nem encosto (a folga) com os veículos nem com as outras peças.
	 */
	private static void conferir(List<Carro> postas, List<Carro> veiculos, Topo topo) {
		Set<Long> ocupadas = new HashSet<>();
		List<JuntoDosCarros.Retangulo> retangulos = new ArrayList<>();
		for (Carro v : veiculos) {
			for (Pegada.Celula cel : Pegada.celulas(v)) {
				ocupadas.add(chave(cel.x(), cel.y(), cel.z()));
			}
			retangulos.add(JuntoDosCarros.Retangulo.de(v));
		}
		for (Carro p : postas) {
			assertTrue(Pegada.temMeio(p), "a peça sem o bloco do meio: " + p);
			JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(p);
			double[] l = k.limites(JuntoDosCarros.FOLGA);
			int tocadas = 0;
			assertEquals((int) Math.floor(l[0]) >> 4, (int) Math.floor(l[2]) >> 4, "a peça em dois chunks (x): " + p);
			assertEquals((int) Math.floor(l[1]) >> 4, (int) Math.floor(l[3]) >> 4, "a peça em dois chunks (z): " + p);
			for (int bx = (int) Math.floor(l[0]); bx <= (int) Math.floor(l[2]); bx++) {
				for (int bz = (int) Math.floor(l[1]); bz <= (int) Math.floor(l[3]); bz++) {
					if (!k.tocaColuna(bx, bz, JuntoDosCarros.FOLGA - 1e-6)) {
						continue;
					}
					tocadas++;
					assertEquals(p.chao(), topo.em(bx, bz), 1e-6, "a peça fora do chão em (" + bx + ", " + bz + "): " + p);
				}
			}
			assertTrue(tocadas > 0, "a peça sem coluna debaixo: " + p);
			// toda coluna com célula está debaixo da peça (o chão dela foi conferido)
			int baixo = Integer.MAX_VALUE;
			for (Pegada.Celula cel : Pegada.celulas(p)) {
				assertTrue(k.tocaColuna(cel.x(), cel.z(), JuntoDosCarros.FOLGA), "uma célula fora da sombra da peça: " + p);
				baixo = Math.min(baixo, cel.y());
				assertTrue(ocupadas.add(chave(cel.x(), cel.y(), cel.z())), "a peça dentro de um veículo ou de outra peça: " + p);
			}
			assertEquals((int) Math.floor(p.chao() + 0.5), baixo, "a célula mais baixa no chão: " + p);
			for (JuntoDosCarros.Retangulo o : retangulos) {
				assertFalse(k.encosta(o, JuntoDosCarros.FOLGA - 1e-6), "a peça encostada num veículo ou noutra peça: " + p);
			}
			retangulos.add(k);
		}
	}

	private static Predio posto(int largura, int fundo, Predio.Frente frente, long semente) {
		return new Predio(Predio.Tipo.POSTO, 100, 200, 100 + largura - 1, 200 + fundo - 1, 1, 70, Predio.Estilo.CONCRETO, frente, 0.6, semente);
	}

	@Test
	void nosPostosAsPilhasFicamNoChaoDoLoteEncostadasEACeuAberto() {
		SplittableRandom r = new SplittableRandom(17);
		int postos = 0;
		int comPilha = 0;
		int pilhas = 0;
		int soltos = 0;
		int[] alturas = new int[6];
		for (int i = 0; i < 120; i++) {
			Predio p = posto(18 + r.nextInt(9), 16 + r.nextInt(5), Predio.Frente.values()[r.nextInt(4)], r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<Carro> carros = Vagas.sortear(p, v);
			List<JuntoDosCarros.Solta> candidatos = JuntoDosCarros.doPosto(p, v);
			assertEquals(candidatos, JuntoDosCarros.doPosto(p, v), "o mesmo posto, as mesmas pilhas");
			Set<Long> dosCarros = new HashSet<>();
			for (Carro c : carros) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					dosCarros.add(chave(cel.x(), cel.y(), cel.z()));
				}
			}
			Topo topo = (bx, bz) -> {
				int x = bx - p.x0();
				int z = bz - p.z0();
				if (!v.dentro(x, 0, z)) {
					return Double.NaN;
				}
				for (int y = 3; y >= 0; y--) {
					if (v.em(x, y, z).solida()) {
						return p.piso() + y + 1;
					}
				}
				return Double.NaN;
			};
			JuntoDosCarros.Chao chao = new JuntoDosCarros.Chao() {
				@Override
				public double topo(int bx, int bz, double perto) {
					return topo.em(bx, bz);
				}

				@Override
				public boolean livre(int x, int y, int z) {
					return !v.em(x - p.x0(), y - p.piso(), z - p.z0()).solida() && !dosCarros.contains(chave(x, y, z));
				}
			};
			List<Carro> postas = new ArrayList<>();
			for (long ch : chunks(candidatos)) {
				postas.addAll(JuntoDosCarros.noChunk(candidatos, carros, (int) (ch >> 32) << 4, (int) ch << 4, chao));
			}
			conferir(postas, carros, topo);
			postos++;
			boolean algum = false;
			for (Carro c : postas) {
				assertEquals(p.piso() + 1, c.chao(), 1e-9, "no chão do lote: " + c);
				int x = (int) Math.floor(c.x()) - p.x0();
				int z = (int) Math.floor(c.z()) - p.z0();
				for (int y = 1; y < 10; y++) {
					assertFalse(v.em(x, y, z).solida(), "debaixo de " + v.em(x, y, z) + ": " + c);
				}
				if (c.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS) {
					pilhas++;
					algum = true;
					int n = 2;
					for (int k = 3; k <= 5; k++) {
						boolean tem = (c.extras() & c.tipo().bit("pneu_" + k)) != 0;
						assertTrue(!tem || n == k - 1, "a pilha com um buraco: " + c);
						n += tem ? 1 : 0;
					}
					alturas[n]++;
					// encostada: um dos 4 vizinhos é parede (2 de altura), pneus ou tambor
					boolean encostada = false;
					for (int[] dd : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
						Peca b = v.em(x + dd[0], 1, z + dd[1]);
						encostada |= b == Peca.PNEUS || b == Peca.TAMBOR || b.solida() && v.em(x + dd[0], 2, z + dd[1]).solida();
					}
					assertTrue(encostada, "a pilha solta no pátio: " + c);
				} else {
					assertEquals(TipoDeCarro.PECA_RODA_DE_CARRO, c.tipo());
					soltos++;
				}
			}
			comPilha += algum ? 1 : 0;
		}
		System.out.printf("[medida] %d postos: %d com pilha de pneus, %d pilhas (de 2 a 5 pneus: %d, %d, %d, %d), %d pneus soltos%n", postos, comPilha,
				pilhas, alturas[2], alturas[3], alturas[4], alturas[5], soltos);
		assertTrue(comPilha > postos * 0.6, "postos com pilha: " + comPilha + " de " + postos);
	}

	@Test
	void numChaoComParedesEOcupadasNenhumaPecaEntraNelas() {
		// os carros de teste num chão plano em 70, com paredes de 1 bloco (o topo em 71), buracos (sem chão) e células ocupadas espalhadas
		SplittableRandom r = new SplittableRandom(23);
		List<Carro> carros = new ArrayList<>();
		TipoDeCarro[] tipos = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.CAMINHAO_BAU};
		for (int i = 0; i < 400; i++) {
			TipoDeCarro t = tipos[i % tipos.length];
			int amassado = Amassado.com(Amassado.com(0, Amassado.Zona.FRENTE, Amassado.PAREDE), Amassado.Zona.LADO_E, Amassado.LEVE);
			carros.add(new Carro(t, (i % 20) * 24 + 8.3, (i / 20) * 24 + 8.7, 70, (float) (r.nextDouble() * 360), 0, 0, Postura.Apoio.CHAO, 0x8E3328, -1,
					2, 2, 2, -1, i % 2, amassado, 0, 0, r.nextLong()));
		}
		Set<Long> paredes = new HashSet<>();
		Set<Long> buracos = new HashSet<>();
		Set<Long> ocupadas = new HashSet<>();
		for (int x = 0; x < 20 * 24 + 16; x++) {
			for (int z = 0; z < 20 * 24 + 16; z++) {
				double u = r.nextDouble();
				long k = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
				if (u < 0.06) {
					paredes.add(k);
				} else if (u < 0.09) {
					buracos.add(k);
				} else if (u < 0.12) {
					ocupadas.add(chave(x, 70, z));
				}
			}
		}
		Topo topo = (bx, bz) -> {
			long k = ((long) bx << 32) ^ (bz & 0xFFFFFFFFL);
			return paredes.contains(k) ? 71 : buracos.contains(k) ? Double.NaN : 70;
		};
		JuntoDosCarros.Chao chao = new JuntoDosCarros.Chao() {
			@Override
			public double topo(int bx, int bz, double perto) {
				return topo.em(bx, bz);
			}

			@Override
			public boolean livre(int x, int y, int z) {
				return !ocupadas.contains(chave(x, y, z));
			}
		};
		List<JuntoDosCarros.Solta> candidatos = new ArrayList<>();
		for (Carro c : carros) {
			candidatos.addAll(JuntoDosCarros.doCarro(c));
		}
		List<Carro> postas = new ArrayList<>();
		for (long ch : chunks(candidatos)) {
			postas.addAll(JuntoDosCarros.noChunk(candidatos, carros, (int) (ch >> 32) << 4, (int) ch << 4, chao));
		}
		conferir(postas, carros, topo);
		for (Carro p : postas) {
			assertEquals(70, p.chao(), 1e-9, "a peça em cima de uma parede: " + p);
			for (Pegada.Celula cel : Pegada.celulas(p)) {
				assertFalse(ocupadas.contains(chave(cel.x(), cel.y(), cel.z())), "a peça numa célula ocupada: " + p);
			}
		}
		System.out.printf("[medida] no chão com paredes (6%%), buracos (3%%) e células ocupadas (3%%): %d candidatos, %d postos%n", candidatos.size(),
				postas.size());
		assertTrue(postas.size() > candidatos.size() * 0.2 && postas.size() < candidatos.size(), "as recusas: " + postas.size() + " de " + candidatos.size());
	}

	@Test
	void osTiposDasPecasSaoPecasForaDaRua() {
		for (TipoDeCarro t : JuntoDosCarros.TIPOS) {
			assertEquals(TipoDeCarro.Categoria.PECA, t.categoria, t + ": a categoria");
			assertFalse(t.categoria.daRua(), t + ": fora da rua");
			for (Mistura.Lugar l : Mistura.Lugar.values()) {
				assertEquals(0, Mistura.peso(t, l), t + " em " + l);
			}
			assertTrue(t.ordinal() < TipoDeCarro.JIPE.ordinal(), t + ": antes dos militares");
		}
		// a roda solta deitada e de pé, a porta, o capô, o para-choque, as miudezas e a pilha têm o bloco do meio no meio de um bloco (a
		// roda de pé, de 4 px, cai entre as retas da Pegada: o comMeio a empurra)
		for (TipoDeCarro t : JuntoDosCarros.TIPOS) {
			for (float rolagem : t == TipoDeCarro.PECA_RODA_DE_CARRO ? new float[] {0, 90} : new float[] {0}) {
				Carro c = JuntoDosCarros.comMeio(new Carro(t, 100.5, 200.5, 70, 0, 0, rolagem, Postura.Apoio.CHAO, 0xA0A0A0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1));
				assertTrue(Pegada.temMeio(c), t + " rolagem " + rolagem + ": sem o bloco do meio");
			}
		}
	}

	/**
	 * ⛑ 16/10/2026 (a ressalva do dono: "vi uma roda de um carro perpendicular 90 graus em relação ao solo, o que foi bem estranho, já que
	 * num cenário real, elas estariam caídas"): NENHUMA roda solta de pé, em nenhum lugar de nenhuma peça: a do carro sem rodas (a de carro
	 * e a grande do caminhão e do ônibus), o pneu do acostamento e o pneu solto do posto ficam deitados (a rolagem de 90 graus, para um lado
	 * ou para o outro). As pilhas de pneus continuam de pé (são uma pilha).
	 */
	@Test
	void nenhumaRodaSoltaDePe() {
		Greide g = terreno();
		Desgaste d = new Desgaste(SAL);
		List<Frota.Cidade> cidades = new ArrayList<>();
		List<Trecho> lista = trechos(g, cidades);
		int rodas = 0;
		int grandes = 0;
		int doAcostamento = 0;
		int doPosto = 0;
		for (int i = 0; i < lista.size(); i++) {
			Trecho t = lista.get(i);
			List<Carro> doTrecho = cidades.get(i) == null ? Frota.sortear(t, g, d) : Frota.sortear(t, g, d, cidades.get(i));
			List<JuntoDosCarros.Solta> pecas = new ArrayList<>();
			for (Carro c : doTrecho) {
				pecas.addAll(JuntoDosCarros.doCarro(c));
			}
			for (JuntoDosCarros.Solta s : pecas) {
				for (Carro p : s.lugares()) {
					if (p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO || p.tipo() == TipoDeCarro.PECA_RODA) {
						assertEquals(90, Math.abs(p.rolagem()), 1e-6, "a roda solta de pé: " + p);
						rodas += p == s.primeiro() ? 1 : 0;
						grandes += p == s.primeiro() && p.tipo() == TipoDeCarro.PECA_RODA ? 1 : 0;
					}
				}
			}
			for (JuntoDosCarros.Solta s : JuntoDosCarros.daRodovia(t, g, d)) {
				for (Carro p : s.lugares()) {
					assertEquals(90, Math.abs(p.rolagem()), 1e-6, "o pneu do acostamento de pé: " + p);
				}
				doAcostamento++;
			}
		}
		SplittableRandom r = new SplittableRandom(17);
		for (int i = 0; i < 120; i++) {
			Predio p = posto(18 + r.nextInt(9), 16 + r.nextInt(5), Predio.Frente.values()[r.nextInt(4)], r.nextLong());
			for (JuntoDosCarros.Solta s : JuntoDosCarros.doPosto(p, Arquiteto.projetar(p, List.of()))) {
				Carro c = s.primeiro();
				if (c.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO) {
					assertEquals(90, Math.abs(c.rolagem()), 1e-6, "o pneu solto do posto de pé: " + c);
					doPosto++;
				}
			}
		}
		System.out.printf("[medida] as rodas soltas, todas deitadas: %d junto dos carros (%d grandes), %d no acostamento, %d nos postos%n", rodas, grandes,
				doAcostamento, doPosto);
		assertTrue(rodas > 20 && doAcostamento > 20 && doPosto > 5, "poucas rodas conferidas");
	}

	/**
	 * ⛑ 16/10/2026 (a revisão): a caixa do daRodovia (o chunk só monta os pneus de perto) não muda nenhum pneu: todo pneu da conta inteira
	 * que o filtro do candidatos aceitaria (o sorteado a até 10 blocos do chunk) sai na conta com a caixa, igual.
	 */
	@Test
	void aCaixaDoAcostamentoNaoMudaNenhumPneu() {
		Greide g = terreno();
		Desgaste d = new Desgaste(SAL);
		List<Frota.Cidade> cidades = new ArrayList<>();
		int conferidos = 0;
		for (Trecho t : trechos(g, cidades)) {
			List<JuntoDosCarros.Solta> todos = JuntoDosCarros.daRodovia(t, g, d);
			for (JuntoDosCarros.Solta pc : todos) {
				Carro p = pc.primeiro();
				int x0 = Math.floorDiv((int) Math.floor(p.x()), 16) * 16;
				int z0 = Math.floorDiv((int) Math.floor(p.z()), 16) * 16;
				for (int[] viz : new int[][] {{0, 0}, {-16, 0}, {16, 0}, {0, -16}, {0, 16}}) {
					int cx = x0 + viz[0];
					int cz = z0 + viz[1];
					if (p.x() < cx - 10 || p.x() > cx + 26 || p.z() < cz - 10 || p.z() > cz + 26) {
						continue;
					}
					List<JuntoDosCarros.Solta> comCaixa = JuntoDosCarros.daRodovia(t, g, d, new double[] {cx - 21, cz - 21, cx + 37, cz + 37});
					assertTrue(comCaixa.contains(pc), "o pneu sumiu com a caixa do chunk (" + cx + ", " + cz + "): " + p);
					assertTrue(comCaixa.size() < todos.size() || todos.size() <= 2, "a caixa não cortou nada");
					conferidos++;
				}
			}
		}
		System.out.printf("[medida] a caixa do acostamento: %d pneus conferidos%n", conferidos);
		assertTrue(conferidos > 20, "poucos pneus conferidos: " + conferidos);
	}

	/**
	 * ⛑ 16/10/2026 (a revisão): O CUSTO das peças no chunk, no mundo 11 de verdade (o Rodovias do jogo, as ruas, as vagas e os postos de
	 * uma metrópole e as rodovias que saem dela): os candidatos e o noChunk (com o chão todo plano e livre: o pior caso, todo lugar vai até
	 * o fim da conta) ao lado do veiculosDoChunk de antes, chunk a chunk, na segunda passada (a primeira aquece os guardados).
	 */
	@Test
	void oCustoPorChunk() {
		// os guardados pela semente (a Frota, as vagas...) de outra classe e deste mundo não passam de um teste para o outro
		DevilsDenCarros.esquecerOMundo();
		try {
			medirOCusto();
		} finally {
			DevilsDenCarros.esquecerOMundo();
		}
	}

	private static void medirOCusto() {
		Rodovias mundo = HashDeAntes.mundo();
		Povoado m = QuedasNaMetropoleTest.metropoles(mundo).get(0);
		JuntoDosCarros.Chao plano = new JuntoDosCarros.Chao() {
			@Override
			public double topo(int bx, int bz, double perto) {
				return perto;
			}

			@Override
			public boolean livre(int x, int y, int z) {
				return true;
			}
		};
		int raio = 14;
		double antes = 0;
		double pecas = 0;
		double pior = 0;
		int chunks = 0;
		int postas = 0;
		for (int passada = 0; passada < 2; passada++) {
			for (int cx = -raio; cx < raio; cx++) {
				for (int cz = -raio; cz < raio; cz++) {
					int x0 = Math.floorDiv(m.x(), 16) * 16 + cx * 16;
					int z0 = Math.floorDiv(m.z(), 16) * 16 + cz * 16;
					long t0 = System.nanoTime();
					List<Carro> carros = Estacionar.veiculosDoChunk(mundo, x0, z0, QuedasNaMetropole.NoChunk.NADA).carros();
					long t1 = System.nanoTime();
					List<JuntoDosCarros.Solta> candidatos = JuntoDosCarros.candidatos(mundo, x0, z0, carros);
					List<Carro> aqui = JuntoDosCarros.noChunk(candidatos, carros, x0, z0, plano);
					long t2 = System.nanoTime();
					if (passada == 1) {
						antes += (t1 - t0) / 1e6;
						pecas += (t2 - t1) / 1e6;
						pior = Math.max(pior, (t2 - t1) / 1e6);
						chunks++;
						postas += aqui.size();
					}
				}
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] o custo das peças em %d chunks da metrópole: %.3f ms por chunk (o pior, %.2f ms), ao lado de %.3f ms "
				+ "do veiculosDoChunk; %d peças postas no chão plano%n", chunks, pecas / chunks, pior, antes / chunks, postas);
		assertTrue(postas > 0, "nenhuma peça na metrópole");
		assertTrue(pecas / chunks < 2.0, "as peças custam " + pecas / chunks + " ms por chunk");
	}

	/** A peça mostra a cor do carro? (a porta, o capô, a frente arrancada, o para-choque pintado, as miudezas com o retrovisor) */
	static boolean naCorDoCarro(Carro p) {
		return switch (p.tipo()) {
			case PECA_PORTA_DE_CARRO, PECA_CAPO, PECA_FRENTE_DE_CARRO -> true;
			case PECA_PARA_CHOQUE -> p.cor() != JuntoDosCarros.PLASTICO;
			case PECA_MIUDEZAS -> (p.extras() & p.tipo().bit("retrovisor")) != 0;
			default -> false;
		};
	}

	/**
	 * ⛑ 17/10/2026 (a atualização de variação, a 1V; o plano §5.2 B: "nenhuma peça com a luminância média abaixo de 55", antes a pilha tinha 27 e
	 * a roda 62, a cor do asfalto): a luz média do que se vê de cada peça (os pixels opacos do PNG dos detalhes e os da pintura tingidos com um
	 * cinza médio de carro, 0x8A8C8E), de todos os tipos das peças dos carros.
	 */
	@Test
	void asPecasTemContraste() throws java.io.IOException {
		java.nio.file.Path pasta = java.nio.file.Path.of("src", "main", "resources", "assets", "devilsden_carros", "textures", "carro");
		Map<String, Double> luz = new TreeMap<>();
		for (TipoDeCarro t : JuntoDosCarros.TIPOS) {
			double soma = 0;
			int n = 0;
			for (String camada : new String[] {"_detalhes_inteiro.png", "_pintura.png"}) {
				java.nio.file.Path arq = pasta.resolve(t.nome() + camada);
				if (!java.nio.file.Files.exists(arq)) {
					continue;
				}
				java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(arq.toFile());
				double tinta = camada.equals("_pintura.png") ? 0x8A / 255.0 : 1;
				for (int y = 0; y < img.getHeight(); y++) {
					for (int x = 0; x < img.getWidth(); x++) {
						int argb = img.getRGB(x, y);
						if ((argb >>> 24) < 128) {
							continue;
						}
						soma += tinta * (0.3 * (argb >> 16 & 255) + 0.59 * (argb >> 8 & 255) + 0.11 * (argb & 255));
						n++;
					}
				}
			}
			luz.put(t.nome(), soma / Math.max(1, n));
		}
		System.out.println("[medida] a luz média do que se vê das peças dos carros: " + luz);
		for (Map.Entry<String, Double> e : luz.entrySet()) {
			assertTrue(e.getValue() >= 55, e.getKey() + ": a luz média " + e.getValue());
		}
	}
}
