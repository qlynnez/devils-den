package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Bloqueios.Papel;
import com.devilsden.ruinas.estrada.Bloqueios.Veiculo;
import com.devilsden.ruinas.estrada.Metro4R;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.estrada.Rua4R.FitaDePregos;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A SEÇÃO H DA 2ª PARTE DA FRENTE 4C (13/11/2026): o carro da fila em cima da fita de pregos da 4R (CarroNaFita) e o auto de linha no túnel do
 * metrô onde a 4R o marca (AutoDeLinhaDoMetro), nos mundos de teste (ComposicoesTest.mundo 11 e 22): as medidas (um zero é defeito), as regras
 * (as rodas no aro, o eixo da frente na fita, nada encostando; as rodas nos trilhos, nada no terceiro trilho, os cones no chão firme) e as regras
 * de antes (sem a 2ª parte e sem a 4R, nada). Os números vão no [medida].
 */
class ViaEFita4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	// ============================================================================================ a fita de pregos
	@Test
	void oCarroDaFilaEmCimaDaFita() {
		Map<String, Integer> n = new TreeMap<>();
		double ruas = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> trechos = new HashSet<>();
			for (Povoado cidade : Frente4C2Test.cidades(r)) {
				boolean metropole = cidade.tipo() == Povoados.Tipo.METROPOLE;
				for (Trecho t : metropole ? r.plantaDaMetropole(cidade).ruas() : r.planta(cidade).ruas()) {
					if (trechos.add(t.semente())) {
						ruas += t.comprimento();
					}
				}
				List<FitaDePregos> fitas = Rua4R.fitasDePregos(r, cidade);
				for (Bloqueio b : r.bloqueios(cidade).lista()) {
					if (b.tipo() != Bloqueios.Tipo.POLICIA) {
						continue;
					}
					n.merge("bloqueios", 1, Integer::sum);
					FitaDePregos f = null;
					for (FitaDePregos x : fitas) {
						if (x.bloqueio() == b) {
							f = x;
						}
					}
					if (f == null) {
						continue;
					}
					n.merge("fitas", 1, Integer::sum);
					// hoje (a 4R sem a seção H): o carro da fila do lado da fita que já fica em cima dela (a pegada numa célula da fita)
					Set<Long> daFita = new HashSet<>();
					for (int[] k : f.celulas()) {
						daFita.add(((long) k[0] << 32) ^ (k[1] & 0xFFFFFFFFL));
					}
					boolean temFila = false;
					for (Veiculo v : b.veiculos()) {
						if (v.papel() != Papel.FILA || v.sentido() != f.chegada()) {
							continue;
						}
						temFila = true;
						long s = NoBloqueio.sementeDe(v);
						for (Carro c : Camburoes.doBloqueio(r, b)) {
							if (c.semente() != s) {
								continue;
							}
							n.merge("fila_do_lado_da_fita", 1, Integer::sum);
							boolean emCima = false;
							for (Pegada.Celula cel : Pegada.celulas(c)) {
								emCima |= daFita.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
							}
							if (emCima) {
								n.merge("fila_ja_em_cima_hoje", 1, Integer::sum);
								if (c.rodas() == 0) {
									n.merge("fila_ja_em_cima_hoje_com_pneus", 1, Integer::sum);
								}
							}
						}
					}
					if (temFila) {
						n.merge("fitas_com_a_fila_do_lado", 1, Integer::sum);
					}
					List<CarroNaFita.Cena> cenas = CarroNaFita.daCidade(r, cidade, b);
					// as regras de antes: sem a 2ª parte da 4C e sem a 4R (o contrato vazio), nada
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> CarroNaFita.cena(r, cidade, b)).isEmpty(), "a cena na regra de antes da 2ª parte");
					assertTrue(RegraDa4R.naRegraDeAntes(() -> CarroNaFita.cena(r, cidade, b)).isEmpty(), "a cena na regra de antes da 4R");
					if (!cenas.isEmpty()) {
						n.merge("fitas_com_a_cena", 1, Integer::sum);
					}
					Trecho t = b.t();
					double sf = CarroNaFita.meioDaFita(f);
					for (CarroNaFita.Cena cena : cenas) {
						Carro e = cena.entra();
						n.merge("carro_na_fita", 1, Integer::sum);
						n.merge("carro_na_fita/" + cena.jeito(), 1, Integer::sum);
						n.merge("carro_na_fita/" + e.tipo().nome(), 1, Integer::sum);
						assertEquals(1, e.rodas(), "o carro da fita sem as rodas no aro");
						assertTrue(e.deRodas() && Pegada.temMeio(e), "o carro da fita fora das rodas ou sem o bloco do meio");
						assertTrue(CarroNaFita.naFita(e), "o carro da fita fora da lista das provas");
						// o eixo da frente: no meio da fita (o novo) ou já depois dela (a fila que passou)
						double yaw = Math.toRadians(e.rumo());
						double a = -e.tipo().eixoFrente / 16.0;
						double sEixo = Povoados.posicao(t, e.x() - Math.sin(yaw) * a, e.z() + Math.cos(yaw) * a).estacao();
						if (cena.sai() == null) {
							assertEquals("novo", cena.jeito());
							assertEquals(sf, sEixo, 0.35, "o eixo da frente do carro novo fora da fita");
							assertTrue(Frota.folgaDasRodas(e, t, r.greide(), r.desgaste()) <= Frota.FOLGA_MAXIMA, "a roda do carro novo no ar");
							assertFalse(daFita.contains(((long) e.mestreX() << 32) ^ (e.mestreZ() & 0xFFFFFFFFL)), "o bloco do meio numa célula da fita");
						} else {
							Carro s = cena.sai();
							assertTrue((sEixo - sf) * f.chegada() >= -CarroNaFita.RODA_NA_FITA - 1e-9, "o carro da fila no aro parou antes da fita");
							assertEquals(s.semente(), e.semente(), "a troca não é o mesmo carro");
							assertEquals(s.tipo(), e.tipo(), "a troca mudou o tipo");
							assertEquals(s.cor(), e.cor(), "a troca mudou a pintura");
							assertEquals(s.amassado(), e.amassado(), "a troca mudou os amassados");
							assertEquals(s.x(), e.x(), 1e-9, "a troca saiu do lugar");
							assertEquals(s.z(), e.z(), 1e-9, "a troca saiu do lugar");
							assertEquals(0, s.rodas(), "a troca de quem já estava no aro");
							if (daFita.contains(((long) e.mestreX() << 32) ^ (e.mestreZ() & 0xFFFFFFFFL))) {
								n.merge("fila_com_o_meio_numa_celula_da_fita_de_antes", 1, Integer::sum);
							}
						}
						// no mundo: na lista do chunk do meio dele, sem encostar em ninguém dela
						int cx = Math.floorDiv((int) Math.floor(e.x()), 16) * 16;
						int cz = Math.floorDiv((int) Math.floor(e.z()), 16) * 16;
						List<Carro> doChunk = Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15), false).carros();
						if (!doChunk.contains(e)) {
							n.merge("carro_na_fita_filtrado", 1, Integer::sum);
							continue;
						}
						List<Carro> outros = new ArrayList<>(doChunk);
						outros.remove(e);
						if (cena.sai() == null) {
							assertFalse(NaFrente.encostaEmAlgum(e, outros), "o carro novo da fita encosta noutro veículo do chunk dele");
						}
						if (cena.sai() != null) {
							assertFalse(doChunk.contains(cena.sai()), "o carro da fila ficou também com os pneus inteiros");
						}
					}
				}
			}
		}
		double porDezKm = n.getOrDefault("carro_na_fita", 0) / (ruas / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] o carro em cima da fita de pregos (CarroNaFita): %s; %.0f blocos de rua, %.2f por 10 km de rua%n", n, ruas,
				porDezKm);
		assertTrue(n.getOrDefault("carro_na_fita", 0) > 0, "nenhum carro na fita");
		assertTrue(n.getOrDefault("carro_na_fita/em_cima", 0) > 0, "nenhuma troca no lugar do carro da fila em cima da fita");
		assertTrue(n.getOrDefault("carro_na_fita/novo", 0) > 0, "nenhum carro novo (a fila do outro lado)");
		// o raro: o carro novo em até 60% das fitas sem a fila do lado; a cena (a troca e o novo) em até 60% das fitas
		assertTrue(n.get("carro_na_fita/novo") <= 0.6 * (n.get("fitas") - n.getOrDefault("fitas_com_a_fila_do_lado", 0)), "o novo em mais de 60%: " + n);
		assertTrue(n.get("fitas_com_a_cena") <= 0.6 * n.get("fitas"), "a cena em mais de 60% das fitas: " + n);
		assertTrue(porDezKm <= 0.5, "a cena passa de 0,5 por 10 km de rua: " + porDezKm);
		// a autoauditoria final (B.6, a volta do integrador, 13/11/2026): os carros da fila com o bloco do meio numa célula da fita, os que o
		// conserto sobe para a célula de cima (o AutoauditoriaCarrosTest.aCelulaDoMeioAcimaDaFita conta os mesmos)
		assertEquals(18, n.getOrDefault("fila_com_o_meio_numa_celula_da_fita_de_antes", 0), "os carros da fila com o meio na fita: " + n);
	}

	// ============================================================================================ o auto de linha no túnel
	@Test
	void oAutoDeLinhaNoTunelDoMetro() {
		Map<String, Integer> n = new TreeMap<>();
		Map<String, Integer> motivos = new TreeMap<>();
		List<String> onde = new ArrayList<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado mp : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDoMetro m = r.plantaDaMetropole(mp).metro();
				if (m == null || m.linhas().isEmpty()) {
					continue;
				}
				n.merge("metros", 1, Integer::sum);
				// as regras de antes: sem a 2ª parte e sem a 4R (o contrato vazio), nada
				assertTrue(RegraDa4C2.naRegraDeAntes(() -> AutoDeLinhaDoMetro.doMetro(m)).isEmpty(), "o auto de linha na regra de antes da 2ª parte");
				assertNull(RegraDa4R.naRegraDeAntes(() -> AutoDeLinhaDoMetro.calcular(m)), "o auto de linha na regra de antes da 4R");
				Metro4R.AutoDeLinha a = Metro4R.autoDeLinha(m);
				if (a == null) {
					continue;
				}
				n.merge("marcas_da_4r", 1, Integer::sum);
				List<String> mot = new ArrayList<>();
				AutoDeLinhaDoMetro.NoTunel v = AutoDeLinhaDoMetro.calcular(m, mot);
				for (String x : mot) {
					motivos.merge(x, 1, Integer::sum);
				}
				if (v == null) {
					n.merge("sem_lugar", 1, Integer::sum);
					continue;
				}
				assertEquals(v, AutoDeLinhaDoMetro.doMetro(m).orElseThrow(), "a conta guardada não é a mesma");
				n.merge("auto_de_linha", 1, Integer::sum);
				n.merge("carga/" + v.carga(), 1, Integer::sum);
				n.merge("deslize/" + v.deslize(), 1, Integer::sum);
				n.merge("cones/" + v.cones().size(), 1, Integer::sum);
				Carro c = v.carro();
				TipoDeCarro t = TipoDeCarro.AUTO_DE_LINHA_DO_METRO;
				assertEquals(t, c.tipo());
				Linha l = null;
				for (Linha li : m.linhas()) {
					if (li.numero() == v.linha()) {
						l = li;
					}
				}
				assertNotNull(l);
				onde.add(String.format(Locale.ROOT, "(%.1f, %.2f, %.1f) %s, a via %d, o deslize %d, %d cones, incl %.2f", c.x(), c.chao(), c.z(), v.carga(),
						v.via(), v.deslize(), v.cones().size(), c.inclinacao()));
				// as rodas nos trilhos: o pé de cada roda (y 0 do modelo, x ±MEIA_BITOLA, z de cada rodeiro) no topo do trilho debaixo dela, e o meio
				// dela no eixo do trilho (a via a ±MEIA_BITOLA do eixo dela)
				for (double zEixo : new double[] {t.eixoFrente, t.eixoTras}) {
					for (double xRoda : new double[] {-TipoDeCarro.MEIA_BITOLA, TipoDeCarro.MEIA_BITOLA}) {
						double[] w = DesenhoDoModelo.noMundo(c, new double[] {xRoda, 0, zEixo});
						double s = VagoesDoMetro.fileira(l, w[0], w[2]);
						assertEquals(VagoesDoMetro.trilho(l, s), w[1], 0.5 / 16, "a roda fora do topo do trilho (" + xRoda + ", " + zEixo + ")");
						double[] eixoDaVia = VagoesDoMetro.mundo(l, s, v.via());
						double lado = l.norteSul() ? w[0] - eixoDaVia[0] : w[2] - eixoDaVia[1];
						assertEquals(TipoDeCarro.MEIA_BITOLA / 16, Math.abs(lado), 0.02, "a roda fora do trilho de lado");
					}
				}
				// a porta aberta nunca do lado da passarela (aberta, ela entraria no bloco dela)
				if (c.portaAberta() >= 0) {
					n.merge("porta_aberta", 1, Integer::sum);
					double[] dir = Trens.direita(VagoesDoMetro.direcao(l, v.sentido()));
					double[] u = VagoesDoMetro.lateral(l);
					int daPassarela = (dir[0] * u[0] + dir[1] * u[1]) * Integer.signum(v.via()) > 0 ? 1 : 0;
					assertTrue(c.portaAberta() != daPassarela, "a porta aberta do lado da passarela");
				}
				// o vão do metrô, os vagões e o terceiro trilho
				assertTrue(new VagoesDoMetro.Vao(m).cabe(c, VagoesDoMetro.AFUNDA_NO_TRILHO), "o auto de linha fora do vão do metrô");
				VagoesDoMetro.Volume eu = VagoesDoMetro.Volume.de(c);
				for (VagoesDoMetro.NoMetro o : VagoesDoMetro.daMetropole(m)) {
					assertFalse(eu.encosta(VagoesDoMetro.Volume.de(o.carro())), "o auto de linha encosta num vagão");
				}
				assertFalse(AutoDeLinhaDoMetro.noTerceiroTrilho(m, c), "o auto de linha no terceiro trilho");
				n.merge("pecas_do_terceiro_trilho_conferidas", AutoDeLinhaDoMetro.terceirosPerto(m, c).size(), Integer::sum);
				// os cones: na passarela do lado dele, na célula de ar do plano com o topo firme embaixo, perto dele, fora das colunas dele
				Set<Long> doAuto = new HashSet<>();
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					doAuto.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
				}
				VagoesDoMetro.Vao vao = new VagoesDoMetro.Vao(m);
				for (Miudos2C.Miudo k : v.cones()) {
					n.merge("cones", 1, Integer::sum);
					assertEquals(Miudos2C.Coisa.CONE, k.coisa());
					assertEquals(v.via() + 2 * Integer.signum(v.via()), l.lado(k.x(), k.z()), "o cone fora da passarela do lado dele");
					PlanoDoMetro.Coluna col = vao.coluna(k.x(), k.z());
					assertNotNull(col, "o cone fora do metrô");
					assertNull(VagoesDoMetro.solido(col, k.y()), "o cone dentro de um bloco do plano");
					double[] baixo = VagoesDoMetro.solido(col, k.y() - 1);
					assertTrue(baixo != null && baixo[1] >= 1 - 1e-9 && baixo[2] == 0, "o cone sem o chão firme embaixo");
					assertTrue(Math.hypot(k.x() + 0.5 - c.x(), k.z() + 0.5 - c.z()) <= 7, "o cone longe do auto de linha");
					assertFalse(doAuto.contains(((long) k.x() << 32) ^ (k.z() & 0xFFFFFFFFL)), "o cone numa coluna do auto de linha");
				}
				// os cones na via (os acessórios só de desenho): o pé de cada um no topo dos dormentes debaixo dele (a até 1 px), na via com os dormentes
				for (int k = 0; k < AutoDeLinhaDoMetro.CONES_NA_VIA.length; k++) {
					if ((c.extras() & t.bit(AutoDeLinhaDoMetro.CONES_NA_VIA[k])) == 0) {
						continue;
					}
					n.merge("cones_na_via", 1, Integer::sum);
					n.merge("cones_na_via/" + AutoDeLinhaDoMetro.CONES_NA_VIA[k], 1, Integer::sum);
					double[] pe = AutoDeLinhaDoMetro.PE_DOS_CONES[k];
					double[] w = DesenhoDoModelo.noMundo(c, new double[] {pe[0], AutoDeLinhaDoMetro.PE_NA_VIA, pe[1]});
					double s = VagoesDoMetro.fileira(l, w[0], w[2]);
					assertEquals(VagoesDoMetro.trilho(l, s) - 2 / 16.0, w[1], 1 / 16.0 + 1e-9, "o cone na via fora do topo dos dormentes");
					int estado = AutoDeLinhaDoMetro.estadoDaVia(vao, l, (int) Math.floor(s), v.via());
					assertTrue(estado == PlanoDoMetro.TRILHO_INTEIRO || estado == PlanoDoMetro.SO_DORMENTES, "o cone na via sem os dormentes");
				}
				if ((c.extras() & (t.bit("cone_frente") | t.bit("cone_frente_caido") | t.bit("cone_tras"))) == 0 && v.cones().isEmpty()) {
					n.merge("sem_cone_nenhum", 1, Integer::sum);
				}
				// o mundo o põe: o chunk do meio dele tem o auto de linha (a lista dos trens) e os cones do chunk
				int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
				int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
				assertTrue(AutoDeLinhaDoMetro.doChunk(r, cx, cz).stream().anyMatch(f -> f.carro().equals(c)), "o auto de linha fora do chunk dele");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o auto de linha no túnel do metrô (AutoDeLinhaDoMetro): %s; por que os lugares tentados não serviram: %s;"
				+ " onde: %s%n", n, motivos, onde);
		assertTrue(n.getOrDefault("auto_de_linha", 0) > 0, "nenhum auto de linha");
		assertTrue(n.getOrDefault("cones", 0) > 0, "nenhum cone na passarela");
		assertTrue(n.getOrDefault("cones_na_via", 0) > 0, "nenhum cone na via");
		assertTrue(n.getOrDefault("sem_cone_nenhum", 0) <= 0.1 * n.get("auto_de_linha"), "o auto de linha sem cone nenhum: " + n);
		assertTrue(n.get("auto_de_linha") >= 0.5 * n.get("marcas_da_4r"), "o auto de linha em menos da metade das marcas da 4R: " + n);
	}

	// ============================================================================================ a busca do /dd veiculos4c
	/**
	 * As duas coisas da seção H na Busca4C2 (o /dd veiculos4c ir carro_na_fita, auto_de_linha_no_metro): achadas a até 24.000 blocos da metrópole
	 * do Busca4C2Test, e o alvo é o que o mundo põe (o carro na lista do chunk dele; o auto de linha nos trens do chunk dele). Na regra de antes,
	 * nada.
	 */
	@Test
	void aBuscaAchaOQueOMundoPoe() {
		StringBuilder t = new StringBuilder();
		for (String coisa : new String[] {"carro_na_fita", "auto_de_linha_no_metro"}) {
			assertTrue(Busca4C2.COISAS.contains(coisa), coisa + " fora da Busca4C2");
			assertEquals(Busca4C2.Alcance.DA_CIDADE, Busca4C2.alcance(coisa));
			boolean achou = false;
			for (long sal : new long[] {11, 22}) {
				Rodovias r = ComposicoesTest.mundo(sal);
				Povoado m = Busca4C2Test.metropole(r);
				assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achados(r, null, coisa, m.x(), m.z(), 24000)).isEmpty(), coisa + " na regra de antes");
				for (int raio : new int[] {1500, 3000, 6000, 12000, 24000}) {
					List<Busca4C2.Achado> l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
					if (l.isEmpty()) {
						continue;
					}
					Carro c = l.get(0).carro();
					int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
					int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
					if (coisa.equals("carro_na_fita")) {
						assertTrue(CarroNaFita.naFita(c) && c.rodas() == 1, coisa + ": " + l.get(0).alvo().texto());
						assertTrue(Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15), false).carros().contains(c),
								coisa + ": fora da lista do chunk dele");
					} else {
						assertEquals(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, c.tipo(), coisa);
						assertTrue(AutoDeLinhaDoMetro.doChunk(r, cx, cz).stream().anyMatch(v -> v.carro().equals(c)), coisa + ": fora dos trens do chunk dele");
					}
					t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, %d na busca de %d: %s", coisa, sal, l.size(), raio, l.get(0).alvo().texto()));
					achou = true;
					break;
				}
				if (achou) {
					break;
				}
			}
			assertTrue(achou, "nenhum " + coisa + " a até 24.000 da metrópole");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca da seção H:%s%n", t);
	}

	// ============================================================================================ o terceiro trilho da 4R (a medida)
	/**
	 * A MEDIDA do terceiro trilho da 4R em relação ao trilho de fora da via (o que o auto de linha confere): de cada peça do terceiro trilho dos
	 * chunks do meio de cada linha, o quanto ela fica do eixo da via (px) e o quanto o topo dela passa do topo do trilho (px). Só a medida (a 4R é
	 * de outra frente): o auto de linha não entra onde ela encosta nele.
	 */
	@Test
	void oTerceiroTrilhoDa4RPertoDoTrilhoDeFora() {
		Map<String, Integer> n = new TreeMap<>();
		double ladoMin = Double.MAX_VALUE;
		double ladoMax = -Double.MAX_VALUE;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			int metros = 0;
			for (Povoado mp : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDoMetro m = r.plantaDaMetropole(mp).metro();
				if (m == null || m.linhas().isEmpty() || metros++ >= 6) {
					continue;
				}
				for (Linha l : m.linhas()) {
					for (int k = 0; k < 3; k++) {
						int s = l.de() + (l.ate() - l.de()) * (k + 1) / 4;
						int x = l.x(s, 0) & ~15;
						int z = l.z(s, 0) & ~15;
						for (int[] p : Metro4R.terceirosDoPlano(m, PlanoDoMetro.doChunk(m, x, z))) {
							if (p[5] != l.numero()) {
								continue;
							}
							n.merge("pecas", 1, Integer::sum);
							n.merge("forma " + p[3], 1, Integer::sum);
							int via = p[7] - p[8];
							double trilho = VagoesDoMetro.trilho(l, p[4] + 0.5);
							for (double[] q : AutoDeLinhaDoMetro.caixasDoTerceiro(p)) {
								// o lado de cada caixa a partir do eixo da via (px)
								double eixo = l.norteSul() ? l.eixo() + 0.5 + via : l.eixo() + 0.5 + via;
								double a = l.norteSul() ? q[0] : q[2];
								double b = l.norteSul() ? q[3] : q[5];
								double d0 = Math.min(Math.abs(a - eixo), Math.abs(b - eixo)) * 16;
								double d1 = Math.max(Math.abs(a - eixo), Math.abs(b - eixo)) * 16;
								ladoMin = Math.min(ladoMin, d0);
								ladoMax = Math.max(ladoMax, d1);
							}
							// desde a autoauditoria final (13/11/2026, o item B.5): o desenho sobe o nível da peça (p[9])
							double topo = p[1] + (p[3] == 0 ? 7 : p[3] == 3 ? 3 : 5) / 16.0 + p[9] / 16.0;
							long acima = Math.round((topo - trilho) * 16);
							n.merge("topo acima do boleto " + acima + " px", 1, Integer::sum);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o terceiro trilho da 4R: %s; as peças de %.1f a %.1f px do eixo da via (o trilho de fora corre de %.0f a %.0f)%n",
				n, ladoMin, ladoMax, TipoDeCarro.MEIA_BITOLA - 1, TipoDeCarro.MEIA_BITOLA + 1);
		assertTrue(n.getOrDefault("pecas", 0) > 0, "nenhuma peça do terceiro trilho na amostra");
	}
}
