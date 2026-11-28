package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;

/**
 * A SEÇÃO B DA 2ª PARTE DA FRENTE 4C (12/11/2026; o Carros): o FORA DE ESTRADA NA OFICINA DA MINA (OficinaDaMina4C2: sem os pneus de trás, nos
 * cavaletes, os pneus gigantes de pé encostados na parede) e o CARRINHO DE BORDO MEIO ENTERRADO (CarrinhoEnterrado), medidos nos mundos de
 * teste (ComposicoesTest.mundo 11 e 22): o mínimo do que define cada um (um zero na medida é defeito), o raro que fica raro, a troca no lugar
 * (o caminhão de antes, só com o acessório e a pose) e a regra de antes (nada). Os números vão no [medida] (o -i do gradle).
 */
class OficinaECarrinho4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	// ============================================================================================ o fora de estrada na oficina
	@Test
	void oForaDeEstradaNaOficinaNosCavaletes() {
		Map<String, Integer> n = new TreeMap<>();
		TipoDeCarro t = TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA;
		for (Object[] o : Frente3CTest.minas()) {
			Rodovias r = (Rodovias) o[0];
			MineradorasDoMundo md = (MineradorasDoMundo) o[1];
			PlantaDaMineradora p = (PlantaDaMineradora) o[2];
			n.merge("minas", 1, Integer::sum);
			boolean temLugar = false;
			for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				temLugar |= l.cena() == Cena.NA_OFICINA;
			}
			if (!temLugar) {
				assertTrue(OficinaDaMina4C2.daMina(md, p).isEmpty(), "o caminhão nos cavaletes sem o lugar da oficina");
				continue;
			}
			n.merge("oficinas", 1, Integer::sum);
			assertTrue(RegraDa4C2.naRegraDeAntes(() -> OficinaDaMina4C2.perto(md, p.sitio().x0(), p.sitio().z0(), p.sitio().x1(), p.sitio().z1())).isEmpty(),
					"a oficina nos cavaletes na regra de antes");
			var of = OficinaDaMina4C2.daMina(md, p);
			if (of.isEmpty()) {
				continue;
			}
			OficinaDaMina4C2.Oficina ofi = of.get();
			n.merge("nos_cavaletes", 1, Integer::sum);
			// a troca no lugar: o caminhão de antes (o do NaMineradora.perto), só com o acessório; a pose sem os pneus de trás
			Carro antes = ofi.sai();
			Carro c = ofi.entra();
			assertTrue(NaMineradora.perto(md, (int) Math.floor(antes.x()), (int) Math.floor(antes.z()), (int) Math.floor(antes.x()),
					(int) Math.floor(antes.z())).contains(antes), "o de antes não é o do NaMineradora");
			assertEquals(antes.extras() | t.bit("tras_nos_cavaletes"), c.extras(), "o caminhão mudou além dos cavaletes");
			assertEquals(antes.x(), c.x(), 1e-9);
			assertEquals(antes.z(), c.z(), 1e-9);
			assertEquals(antes.chao(), c.chao(), 1e-9, "o caminhão desceu (o eixo fica na altura do pneu)");
			assertEquals(antes.rumo(), c.rumo(), 1e-6);
			assertEquals(antes.cor(), c.cor());
			assertTrue(ofi.pose().base9().falta(1), "a pose com os pneus de trás");
			assertFalse(ofi.pose().base9().falta(0), "a pose sem o pneu da frente");
			// a prova do limite no chunk do caminhão (a do Frente4C2Test não pega mina): na regra de antes, o de rodas; com a 2ª parte, o dos
			// cavaletes no lugar dele, com a pose, e nenhum veículo de antes some
			if (n.getOrDefault("prova_no_chunk", 0) < 4) {
				int k0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
				int k1 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
				QuedasNaMetropole.NoChunk qm = QuedasNaMetropole.perto(r, k0, k1, k0 + 15, k1 + 15);
				Estacionar.DeAntes da = RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, k0, k1, qm, false));
				// a F6 da rota nova (28/11/2026) fica de fora: as variações do articulado e os carros que elas tiram têm a prova delas (ArticuladosTest)
				Estacionar.DeAntes dh = RegraDaF6.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, k0, k1, qm, false));
				assertTrue(da.carros().contains(antes) && !da.carros().contains(c), "na regra de antes, o caminhão de rodas");
				assertTrue(dh.carros().contains(c) && !dh.carros().contains(antes), "com a 2ª parte, o caminhão nos cavaletes no lugar do de rodas");
				assertTrue(dh.pose(c).base9().falta(1), "o caminhão do chunk com os pneus de trás");
				for (Carro v : da.carros()) {
					assertTrue(v.equals(antes) || dh.carros().contains(v), "o " + v.tipo() + " sumiu do chunk da oficina com a 2ª parte");
				}
				n.merge("prova_no_chunk", 1, Integer::sum);
			}
			// os pneus de pé: as 4 partes de cada um, na oficina, encostados na parede (chapa ou viga atrás), o piso embaixo, longe do caminhão
			int pneus = ofi.pneus().size() / 4;
			assertEquals(0, ofi.pneus().size() % 4, "um pneu pela metade");
			n.merge("pneus_de_pe", pneus, Integer::sum);
			n.merge("com_" + pneus + "_pneus", 1, Integer::sum);
			Colocada oficina = OficinaDaMina4C2.oficina(p, c);
			assertNotNull(oficina, "o caminhão da oficina fora da oficina");
			Set<Long> doCaminhao = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				doCaminhao.add(Estacionar.coluna(cel.x(), cel.z()));
			}
			for (OficinaDaMina4C2.ParteDoPneu pp : ofi.pneus()) {
				int[] uv = oficina.local(pp.x(), pp.z());
				int[] r0 = oficina.retangulo();
				assertTrue(pp.x() >= r0[0] && pp.x() <= r0[2] && pp.z() >= r0[1] && pp.z() <= r0[3], "o pneu fora da oficina");
				int altura = pp.y() - oficina.y0();
				assertEquals(pp.parte() < 2 ? 1 : 2, altura, "o pneu fora do piso da oficina");
				assertEquals(Material.AR, oficina.obra().em(uv[0], altura, uv[1]), "o pneu dentro de uma parede");
				assertTrue(oficina.obra().em(uv[0], 0, uv[1]).solido(), "o pneu sem o piso embaixo");
				assertEquals(antes.chao(), oficina.y0() + 1, 1e-9, "o pneu fora do chão do caminhão");
				// a parede atrás (o lado contrário da FACING) e o ar na frente (para dentro da oficina)
				int[] atras = oficina.local(pp.x() - pp.facing().getStepX(), pp.z() - pp.facing().getStepZ());
				int[] frente = oficina.local(pp.x() + pp.facing().getStepX(), pp.z() + pp.facing().getStepZ());
				if (pp.parte() < 2) {
					assertTrue(oficina.obra().em(atras[0], 1, atras[1]).solido(), "o pneu sem a parede atrás");
				}
				assertEquals(Material.AR, oficina.obra().em(frente[0], altura, frente[1]), "o pneu de costas para a oficina");
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						assertFalse(doCaminhao.contains(Estacionar.coluna(pp.x() + dx, pp.z() + dz)), "o pneu encostado no caminhão");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o fora de estrada na oficina da mina (OficinaDaMina4C2): %s%n", n);
		// um zero é defeito; o raro fica raro (até 60% das oficinas); os pneus de pé em quase todas
		assertTrue(n.getOrDefault("nos_cavaletes", 0) > 0, "nenhuma oficina com o caminhão nos cavaletes");
		assertTrue(n.getOrDefault("nos_cavaletes", 0) <= 0.6 * n.getOrDefault("oficinas", 0), "os cavaletes em mais de 60% das oficinas");
		assertTrue(n.getOrDefault("pneus_de_pe", 0) > 0, "nenhum pneu de pé encostado");
		assertTrue(n.getOrDefault("com_0_pneus", 0) <= 0.2 * n.getOrDefault("nos_cavaletes", 0), "a oficina nos cavaletes sem os pneus em mais de 20%");
		assertTrue(n.getOrDefault("com_2_pneus", 0) > 0, "nenhuma oficina com os dois pneus");
	}

	// ============================================================================================ a busca do /dd veiculos4c
	/**
	 * As duas coisas da busca (Busca4C2: "fora_de_estrada_na_oficina" e "carrinho_enterrado") se acham a partir da metrópole do Busca4C2Test e são o
	 * que o mundo põe: o caminhão na lista do chunk dele, com a pose sem os pneus de trás; o carrinho nos miúdos das quedas do chunk dele.
	 */
	@Test
	void aBuscaAchaOsDoisComoOMundoPoe() {
		StringBuilder t = new StringBuilder();
		for (String coisa : new String[] {"fora_de_estrada_na_oficina", "carrinho_enterrado"}) {
			assertEquals(Busca4C2.Alcance.DOS_LUGARES, Busca4C2.alcance(coisa));
			boolean achou = false;
			for (long sal : new long[] {11, 22}) {
				Rodovias r = ComposicoesTest.mundo(sal);
				com.devilsden.ruinas.povoado.Povoados.Povoado m = Busca4C2Test.metropole(r);
				for (int raio : new int[] {3000, 12000, 48000}) {
					List<Busca4C2.Achado> l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
					if (l.isEmpty()) {
						continue;
					}
					Busca4C2.Achado a = l.get(0);
					t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, %d na busca de %d: %s", coisa, sal, l.size(), raio, a.alvo().texto()));
					if (coisa.startsWith("fora")) {
						Carro c = a.carro();
						int k0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
						int k1 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
						Estacionar.DeAntes d = Estacionar.veiculosDoChunk(r, k0, k1, QuedasNaMetropole.perto(r, k0, k1, k0 + 15, k1 + 15), false);
						assertTrue(d.carros().contains(c), "o caminhão da busca fora da lista do chunk dele");
						assertTrue(d.pose(c).base9().falta(1), "o caminhão do chunk com os pneus de trás");
					} else {
						Miudos2C.Miudo e = a.miudo();
						int k0 = Math.floorDiv(e.x(), 16) * 16;
						int k1 = Math.floorDiv(e.z(), 16) * 16;
						boolean noChunk = false;
						for (Avioes.Miudo mi : Quedas.perto(r, k0, k1, k0 + 15, k1 + 15).avioes().miudos()) {
							noChunk |= mi.x() == e.x() && mi.y() == e.y() && mi.z() == e.z() && e.equals(CarrinhoEnterrado.enterrado(Destrocos2C.trocar(mi)));
						}
						assertTrue(noChunk, "o carrinho da busca fora dos miúdos das quedas do chunk dele");
					}
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio)).isEmpty(), coisa + " na regra de antes");
					achou = true;
					break;
				}
				if (achou) {
					break;
				}
			}
			assertTrue(achou, "a busca não acha " + coisa + " a até 48.000 blocos das metrópoles dos dois mundos");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca da seção B (Busca4C2):%s%n", t);
	}

	// ============================================================================================ o carrinho meio enterrado
	@Test
	void oCarrinhoDeBordoMeioEnterrado() {
		Map<String, Integer> n = new TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			int quedas = 0;
			for (Queda q : QuedasTest.doMundo(r)) {
				if (quedas++ >= 45) {
					break;
				}
				n.merge("quedas", 1, Integer::sum);
				for (Miudos2C.Miudo c : CarrinhoEnterrado.carrinhosDaQueda(q, r)) {
					n.merge("carrinhos", 1, Integer::sum);
					assertEquals(null, RegraDa4C2.naRegraDeAntes(() -> CarrinhoEnterrado.enterrado(c)), "o enterrado na regra de antes");
					Miudos2C.Miudo e = CarrinhoEnterrado.enterrado(c);
					if (e == null) {
						continue;
					}
					n.merge("enterrados", 1, Integer::sum);
					n.merge("enterrado/" + (e.forma() == 0 ? "de_pe" : e.forma() == 1 ? "inclinado" : "tombado"), 1, Integer::sum);
					// na mesma célula, a mesma cor e o mesmo rumo; o tombado fica tombado, o de pé fica de pé (reto ou inclinado)
					assertEquals(Miudos2C.Coisa.CARRINHO_ENTERRADO, e.coisa());
					assertEquals(c.x(), e.x());
					assertEquals(c.y(), e.y());
					assertEquals(c.z(), e.z());
					assertEquals(c.cor(), e.cor());
					assertEquals(c.rumo(), e.rumo());
					assertEquals(c.forma() == 2, e.forma() == 2, "o tombado virou de pé (ou o contrário)");
					// o mesmo sorteio em qualquer chunk
					assertEquals(e, CarrinhoEnterrado.enterrado(c));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o carrinho de bordo meio enterrado (CarrinhoEnterrado), se o chão é de areia: %s%n", n);
		int carrinhos = n.getOrDefault("carrinhos", 0);
		int enterrados = n.getOrDefault("enterrados", 0);
		assertTrue(carrinhos > 0, "nenhum carrinho de bordo nos destroços das quedas");
		for (String f : new String[] {"de_pe", "inclinado", "tombado"}) {
			assertTrue(n.getOrDefault("enterrado/" + f, 0) > 0, "nenhum carrinho enterrado " + f);
		}
		// o sorteio é metade dos carrinhos em areia (a parte em areia é do mundo): entre 30% e 70% na amostra, nunca mais de 60% + a folga
		assertTrue(enterrados >= 0.3 * carrinhos && enterrados <= 0.7 * carrinhos, "o enterrado fora da metade dos carrinhos: " + enterrados + " de " + carrinhos);
		// a busca do /dd acha os de uma queda com o mesmo sorteio
		Rodovias r = ComposicoesTest.mundo(11);
		for (Queda q : QuedasTest.doMundo(r)) {
			List<Miudos2C.Miudo> cs = CarrinhoEnterrado.carrinhosDaQueda(q, r);
			for (Miudos2C.Miudo c : cs) {
				Miudos2C.Miudo e = CarrinhoEnterrado.enterrado(c);
				if (e != null) {
					boolean achou = false;
					for (Miudos2C.Miudo[] par : CarrinhoEnterrado.dasQuedasPerto(r, e.x() - 2, e.z() - 2, e.x() + 2, e.z() + 2)) {
						achou |= par[1].equals(e) && par[0].equals(c);
					}
					assertTrue(achou, "a busca não acha o carrinho enterrado em (" + e.x() + ", " + e.z() + ")");
					assertTrue(RegraDa4C2.naRegraDeAntes(() -> CarrinhoEnterrado.dasQuedasPerto(r, e.x() - 2, e.z() - 2, e.x() + 2, e.z() + 2)).isEmpty(),
							"a busca na regra de antes");
					return;
				}
			}
		}
	}
}
