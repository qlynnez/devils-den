package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A CÂMERA DA 2ª PARTE DA FRENTE 4C (Busca4C2, 10/11/2026; o /dd veiculos4c do devilsden_dev): no mundo de teste (ComposicoesTest.mundo 11; o 22
 * quando o 11 não tem a coisa a até 24.000 blocos), a partir da metrópole mais perto de (12.288, 12.288) (a do meio do quadrado dos distritos
 * que o Frente4C2Test mede), cada coisa da Busca4C2.COISAS se acha nas buscas crescentes (1.500 a 24.000 blocos, as da cidade do /dd; a que o /dd
 * procura até 48.000, as dos quartéis, das rodovias e dos lugares, numa última busca de 48.000 quando os dois mundos não a têm a até 24.000), e
 * o alvo é o que O MUNDO PÕE: o tipo e os acessórios do corte, e o veículo na lista do chunk do meio dele (o Estacionar.veiculosDoChunk; a picape no
 * NaIndustria.perto; a carreta e a mesa no AtendimentoDeSolo.perto4C2 e no miudosPerto4C2; a porta e o patinete nas peças soltas do
 * Pecas4C2.pecasSoltas do chunk). Fora da RegraDa4C2, nada; nenhum nome é de uma coisa da 1ª parte. O ponto e o tempo de cada coisa vão no
 * [medida] (o -i do gradle).
 */
class Busca4C2Test {
	static final long[] MUNDOS = {11, 22};
	/** As buscas crescentes (as da cidade do /dd veiculos4c: IrNosVeiculos4C.DA_CIDADE). */
	static final int[] BUSCAS = {1500, 3000, 6000, 12000, 24000};

	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
		Pecas4C2.esquecer();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
		Pecas4C2.esquecer();
	}

	/** Os distritos do mundo de teste (os vulcões do sal, como no Frente4C2Test). */
	static IndustriasDoMundo industrias(Rodovias r, long sal) {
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
		return IndustriasDoMundo.de(r, vulcoes);
	}

	/** A metrópole de onde a busca parte: a mais perto de (12.288, 12.288). */
	static Povoado metropole(Rodovias r) {
		Povoado melhor = null;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			if (melhor == null || Math.hypot(m.x() - 12288, m.z() - 12288) < Math.hypot(melhor.x() - 12288, melhor.z() - 12288)) {
				melhor = m;
			}
		}
		return melhor;
	}

	/** A chave do chunk de (x, z): {x0, z0}. */
	private static int[] chunk(double x, double z) {
		return new int[] {Math.floorDiv((int) Math.floor(x), 16) * 16, Math.floorDiv((int) Math.floor(z), 16) * 16};
	}

	/** Os veículos do chunk de (x, z) como o mundo os põe (a lista do Estacionar, sem o filtro da coleta: a das provas). */
	private static Estacionar.DeAntes doChunk(Rodovias r, double x, double z) {
		int[] k = chunk(x, z);
		QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, k[0], k[1], k[0] + 15, k[1] + 15);
		return Estacionar.veiculosDoChunk(r, k[0], k[1], q, false);
	}

	/** A peça solta do lugar 'lugar' está nas peças soltas do Pecas4C2 do chunk de (x, z) (os veículos dele como o mundo os põe)? */
	private static boolean nasSoltas(Rodovias r, double x, double z, Carro lugar) {
		int[] k = chunk(x, z);
		for (JuntoDosCarros.Solta s : Pecas4C2.pecasSoltas(r, k[0], k[1], doChunk(r, x, z).carros())) {
			if (s.lugares().contains(lugar)) {
				return true;
			}
		}
		return false;
	}

	/** O alvo é o que o mundo põe: o tipo e os acessórios do corte, e o veículo (ou o miúdo, a peça) na conta do chunk dele. */
	private static void conferir(Rodovias r, IndustriasDoMundo ind, String coisa, Busca4C2.Achado a) {
		Carro c = a.carro();
		String doQue = coisa + ": " + a.alvo().texto();
		switch (coisa) {
			case "ambulancia_de_caixa" -> assertEquals(TipoDeCarro.AMBULANCIA_DE_CAIXA, c.tipo(), doQue);
			case "treino_nos_tambores" -> {
				assertTrue((c.tipo() == TipoDeCarro.HATCH_SEM_TETO || c.tipo() == TipoDeCarro.SEDA_SEM_TETO) && c.rodas() == 2, doQue);
				// os tambores debaixo dele: na lista dos miúdos do chunk do meio dele (os 4 no chão do pátio, a até 2 blocos do meio)
				assertTrue(doChunk(r, c.x(), c.z()).miudos3C().stream().anyMatch(m -> m.coisa() == Miudos2C.Coisa.TAMBOR
						&& Math.abs(m.x() + 0.5 - c.x()) <= 2 && Math.abs(m.z() + 0.5 - c.z()) <= 2), doQue + ": sem os tambores no chunk");
			}
			case "bicicleta_na_praca" -> assertEquals(TipoDeCarro.BICICLETA_INFANTIL, c.tipo(), doQue);
			case "carro_no_hidrante" -> assertTrue(NoPoste.batidoNoPoste(c), doQue + ": sem a frente na forma do poste");
			case "viatura_atras" -> assertEquals(TipoDeCarro.POLICIA, c.tipo(), doQue);
			case "moto_de_transito" -> {
				assertEquals(TipoDeCarro.MOTO_DA_POLICIA, c.tipo(), doQue);
				assertEquals(Veiculos4C2.LIMAO, c.cor2(), doQue + ": sem o limão");
			}
			case "moto_de_resgate" -> {
				TipoDeCarro t = TipoDeCarro.MOTO_DA_POLICIA;
				int precisa = t.bit("alforje_e") | t.bit("alforje_d") | t.bit("socorro_cruz") | t.bit("socorro_chama");
				assertEquals(t, c.tipo(), doQue);
				assertEquals(precisa, c.extras() & precisa, doQue + ": sem os alforjes, a cruz ou a chama");
				assertEquals(Veiculos4C2.BRANCO_DO_RESGATE, c.cor2(), doQue + ": sem os alforjes brancos");
			}
			case "rede_do_caminhoneiro" -> {
				assertEquals(TipoDeCarro.CAMINHAO_BAU, c.tipo(), doQue);
				assertTrue((c.extras() & TipoDeCarro.CAMINHAO_BAU.bit("rede_de_dormir")) != 0, doQue + ": sem a rede");
			}
			case "picape_do_saque" -> {
				assertEquals(TipoDeCarro.PICAPE, c.tipo(), doQue);
				assertTrue((c.extras() & TipoDeCarro.PICAPE.bit("cacamba_rolo")) != 0, doQue + ": sem o rolo de cabo");
				int[] k = chunk(c.x(), c.z());
				assertTrue(NaIndustria.perto(ind, k[0], k[1], k[0] + 15, k[1] + 15).contains(c), doQue + ": fora do NaIndustria.perto do chunk dele");
				return;
			}
			case "caminhao_na_rampa" -> {
				assertEquals(TipoDeCarro.CAMINHAO_DE_LIXO, c.tipo(), doQue);
				assertTrue(Math.abs(c.inclinacao()) >= 3, doQue + ": sem a inclinação da rampa");
			}
			case "carreta_tombada" -> {
				assertEquals(TipoDeCarro.CARRETA_DE_CONTEINER, c.tipo(), doQue);
				assertEquals(90, Math.abs(c.rolagem()), 1e-6, doQue + ": de pé");
				int[] k = chunk(c.x(), c.z());
				assertTrue(AtendimentoDeSolo.perto4C2(r, k[0], k[1], k[0] + 15, k[1] + 15).stream().anyMatch(v -> v.carro().equals(c)),
						doQue + ": fora do pátio do chunk dele");
				return;
			}
			case "mesa_do_atendimento" -> {
				Miudos2C.Miudo m = a.miudo();
				assertTrue(m.coisa() == Miudos2C.Coisa.MESA_DOBRAVEL || m.coisa() == Miudos2C.Coisa.CADEIRA_DE_PLASTICO, doQue);
				int[] k = chunk(m.x(), m.z());
				assertTrue(AtendimentoDeSolo.miudosPerto4C2(r, k[0], k[1], k[0] + 15, k[1] + 15).contains(m), doQue + ": fora dos miúdos do chunk dele");
				return;
			}
			case "pilha_de_patinetes" -> assertEquals(TipoDeCarro.PECA_PILHA_DE_PATINETES, c.tipo(), doQue);
			case "patinete_no_patamar" -> {
				assertEquals(TipoDeCarro.PATINETE, c.tipo(), doQue);
				assertTrue(nasSoltas(r, c.x(), c.z(), c), doQue + ": fora das peças soltas do chunk dele");
				return;
			}
			case "porta_do_xadrez" -> {
				assertEquals(TipoDeCarro.PECA_PORTA_DO_XADREZ, c.tipo(), doQue);
				assertTrue(Pecas4C2.semPorta(a.dono()), doQue + ": o camburão com a porta");
				assertTrue(doChunk(r, a.dono().x(), a.dono().z()).carros().contains(a.dono()), doQue + ": o camburão fora da lista do chunk dele");
				assertTrue(nasSoltas(r, a.dono().x(), a.dono().z(), c), doQue + ": a porta fora das peças soltas do chunk do camburão");
				return;
			}
			case "armario_aberto" -> {
				assertEquals(TipoDeCarro.AMBULANCIA, c.tipo(), doQue);
				assertTrue((c.extras() & TipoDeCarro.AMBULANCIA.bit("van_armario_aberto")) != 0, doQue + ": sem o armário aberto");
				assertEquals(2, c.portaAberta(), doQue + ": sem a porta de trás aberta");
			}
			// as estações dos compartilhados (Compartilhados4C2, 12/11/2026)
			case "bicicleta_na_doca" -> assertTrue(c.tipo() == TipoDeCarro.BICICLETA || c.tipo() == TipoDeCarro.BICICLETA_DEPENADA, doQue);
			case "patinete_na_zona" -> assertEquals(TipoDeCarro.PATINETE, c.tipo(), doQue);
			case "bicicleta_largada" -> {
				assertEquals(TipoDeCarro.BICICLETA, c.tipo(), doQue);
				assertTrue(Math.abs(c.rolagem()) > 80, doQue + ": de pé");
			}
			// o ônibus articulado (Articulados, 12/11/2026): a caixa da frente, na lista do chunk do meio dela (abaixo)
			case "onibus_articulado" -> assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, c.tipo(), doQue);
			// as variações do articulado (a F6 da rota nova, 28/11/2026; Articulados.NA_BUSCA): a caixa da frente da variação, na lista do chunk do
			// meio dela (abaixo); o alvo é a caixa da frente de antes (o ArticuladosTest confere)
			case "articulado_canivete", "articulado_rasgado", "articulado_desengatado", "articulado_tombado" ->
				assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, c.tipo(), doQue);
			// a seção B (12/11/2026): o fora de estrada nos cavaletes da oficina da mina (OficinaDaMina4C2; na lista do chunk dele, abaixo) e o
			// carrinho de bordo meio enterrado (CarrinhoEnterrado: o carrinho da chapa dos destroços da queda, nos miúdos do chunk dele)
			case "fora_de_estrada_na_oficina" -> {
				assertEquals(TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA, c.tipo(), doQue);
				assertTrue((c.extras() & c.tipo().bit("tras_nos_cavaletes")) != 0, doQue + ": sem os cavaletes");
				Mecanismo pose = doChunk(r, c.x(), c.z()).pose(c);
				assertTrue(pose.base9().falta(1), doQue + ": com os pneus de trás");
			}
			case "carrinho_enterrado" -> {
				Miudos2C.Miudo e = a.miudo();
				assertEquals(Miudos2C.Coisa.CARRINHO_ENTERRADO, e.coisa(), doQue);
				int[] k = chunk(e.x(), e.z());
				boolean noChunk = false;
				for (Avioes.Miudo m : Quedas.perto(r, k[0], k[1], k[0] + 15, k[1] + 15).avioes().miudos()) {
					if (m.x() == e.x() && m.y() == e.y() && m.z() == e.z()) {
						noChunk |= e.equals(CarrinhoEnterrado.enterrado(Destrocos2C.trocar(m)));
					}
				}
				assertTrue(noChunk, doQue + ": fora dos miúdos das quedas do chunk dele");
				return;
			}
			// a seção E (13/11/2026): o patinete encostado no poste ou na lixeira (PatinetesEncostados; na lista do chunk dele, abaixo)
			case "patinete_encostado" -> assertTrue(c.tipo() == TipoDeCarro.PATINETE && PatinetesEncostados.encostado(c), doQue);
			// a seção F (13/11/2026): a mala rachada e o estojo de violão (MalasDa4C2: o miúdo trocado nas malas do chunk dele, como o mundo põe)
			case "mala_rachada", "estojo_de_violao" -> {
				Miudos2C.Miudo e = a.miudo();
				assertTrue(coisa.equals("estojo_de_violao") ? e.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO
						: e.coisa() == Miudos2C.Coisa.MALA_DE_BORDO_RACHADA || e.coisa() == Miudos2C.Coisa.MALA_GRANDE_RACHADA, doQue);
				int[] k = chunk(e.x(), e.z());
				assertTrue(MalasDa4C2Test.trocadasNoChunk(r, k[0], k[1]).contains(e), doQue + ": fora das malas do chunk dele");
				return;
			}
			// a seção I (13/11/2026): o helicóptero de resgate no heliponto (Helipontos4C2) e o carro, o amassado e a bicicleta da garagem da casa
			// (Garagens4C2); na lista do chunk dele, abaixo
			case "helicoptero_no_heliponto" -> {
				assertEquals(TipoDeCarro.HELICOPTERO, c.tipo(), doQue);
				assertTrue((c.extras() & c.tipo().bit("socorro_cruz")) != 0, doQue + ": sem a cruz");
			}
			case "carro_na_garagem", "carro_na_desabada" -> {
				assertTrue(java.util.Arrays.asList(Garagens4C2.CARROS).contains(c.tipo()), doQue);
				int teto = Amassado.forma(c.amassado(), Amassado.Zona.TETO);
				assertEquals(coisa.equals("carro_na_desabada"), teto == Amassado.AFUNDADO || teto == Amassado.TETO_E || teto == Amassado.TETO_D,
						doQue + ": o teto amassado de cima só na desabada");
			}
			case "bicicleta_na_garagem" -> assertTrue(c.tipo() == TipoDeCarro.BICICLETA && c.apoio() == Postura.Apoio.BICICLETARIO, doQue);
			// a seção J (13/11/2026): a carcaça, a de baixo da pilha e a carroça sem roda do lixão da vila (LixaoDaVila4C2: o mundo decide no chunk
			// dono, pelo chão dele; o alvo é o primeiro lugar de uma coisa desse chunk)
			case "lixao_da_vila", "carcacas_empilhadas", "carroca_sem_roda" -> {
				assertEquals(coisa.equals("carroca_sem_roda"), c.tipo() == TipoDeCarro.CARROCA_DE_CATADOR, doQue);
				assertEquals(2, coisa.equals("carroca_sem_roda") ? 2 : c.rodas(), doQue + ": a carcaça com as rodas");
				int[] k = chunk(c.x(), c.z());
				assertTrue(LixaoDaVila4C2.doChunk(r, k[0], k[1]).stream().anyMatch(p -> !p.lugares().isEmpty() && p.lugares().get(0).equals(c)),
						doQue + ": fora das coisas do lixão do chunk dele");
				return;
			}
			// a seção H (13/11/2026): o carro da fila em cima da fita de pregos (CarroNaFita: as rodas no aro; na lista do chunk dele, abaixo) e o auto
			// de linha no túnel do metrô (AutoDeLinhaDoMetro: nos trens do chunk dele, como o mundo põe)
			case "carro_na_fita" -> assertTrue(CarroNaFita.naFita(c) && c.rodas() == 1, doQue);
			case "auto_de_linha_no_metro" -> {
				assertEquals(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, c.tipo(), doQue);
				int[] k = chunk(c.x(), c.z());
				assertTrue(AutoDeLinhaDoMetro.doChunk(r, k[0], k[1]).stream().anyMatch(v -> v.carro().equals(c)), doQue + ": fora dos trens do chunk dele");
				return;
			}
			default -> throw new IllegalStateException("a coisa sem conferência: " + coisa);
		}
		// os veículos da lista do Estacionar: na do chunk do meio dele
		assertTrue(doChunk(r, c.x(), c.z()).carros().contains(c), doQue + ": fora da lista do chunk dele");
	}

	/**
	 * A coisa nas buscas 'buscas' a partir da metrópole de cada mundo (o 11, depois o 22): a primeira que acha confere o alvo (a falha vai para
	 * 'erros') e escreve a medida em 't'. Achou em algum mundo?
	 */
	private static boolean procurar(String coisa, int[] buscas, Map<Long, Rodovias> mundos, Map<Long, IndustriasDoMundo> distritos, StringBuilder t,
			List<String> erros) {
		for (long sal : MUNDOS) {
			Rodovias r = mundos.computeIfAbsent(sal, ComposicoesTest::mundo);
			IndustriasDoMundo ind = distritos.computeIfAbsent(sal, s -> industrias(r, s));
			Povoado m = metropole(r);
			long t0 = System.nanoTime();
			List<Busca4C2.Achado> l = List.of();
			int raio = 0;
			for (int b : buscas) {
				raio = b;
				l = Busca4C2.achados(r, ind, coisa, m.x(), m.z(), b);
				if (!l.isEmpty()) {
					break;
				}
			}
			double s = (System.nanoTime() - t0) / 1e9;
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, nenhum a até %d da metrópole (%d, %d) (%.1f s)", coisa, sal, raio, m.x(), m.z(), s));
				continue;
			}
			Busca4C2.Achado a = l.get(0);
			long t1 = System.nanoTime();
			String conferido = "conferido";
			try {
				conferir(r, ind, coisa, a);
			} catch (AssertionError e) {
				erros.add(e.getMessage());
				conferido = "NÃO BATE";
			}
			t.append(String.format(Locale.ROOT, "%n  %s: no mundo %d, a %.0f blocos da metrópole (%d, %d) (%d na busca de %d, %.1f s; %s em %.1f s): %s",
					coisa, sal, Math.hypot(a.alvo().x() - m.x(), a.alvo().z() - m.z()), m.x(), m.z(), l.size(), raio, s, conferido,
					(System.nanoTime() - t1) / 1e9, a.alvo().texto()));
			return true;
		}
		return false;
	}

	@Test
	void cadaCoisaSeAchaEBateComOQueOMundoPoe() {
		for (String coisa : Busca4C2.COISAS) {
			assertFalse(Veiculos4C.COISAS.contains(coisa), "o nome " + coisa + " é de uma coisa da 1ª parte");
		}
		Map<Long, Rodovias> mundos = new LinkedHashMap<>();
		Map<Long, IndustriasDoMundo> distritos = new LinkedHashMap<>();
		StringBuilder t = new StringBuilder();
		List<String> faltam = new ArrayList<>();
		// as conferências que falham vão juntas no fim (a medida de todas as coisas sai mesmo assim)
		List<String> erros = new ArrayList<>();
		long inicio = System.nanoTime();
		for (String coisa : Busca4C2.COISAS) {
			// a 1ª volta: as buscas até 24.000 nos dois mundos; a 2ª, só para as coisas que o /dd procura até 48.000 (as dos quartéis, das
			// rodovias e dos lugares) e só se a 1ª não achou em nenhum mundo: a última busca do /dd (⛑ 10/11/2026: a carreta tombada, só na cena
			// largada às pressas, não estava a até 24.000 da metrópole de nenhum dos dois mundos)
			boolean achou = procurar(coisa, BUSCAS, mundos, distritos, t, erros);
			if (!achou && Busca4C2.alcance(coisa) != Busca4C2.Alcance.DA_CIDADE) {
				achou = procurar(coisa, new int[] {48000}, mundos, distritos, t, erros);
			}
			if (!achou) {
				faltam.add(coisa);
			}
		}
		// fora da RegraDa4C2, nada (e nada é calculado: a busca para antes de pedir qualquer conta)
		Rodovias r11 = mundos.get(11L);
		Povoado m11 = metropole(r11);
		for (String coisa : Busca4C2.COISAS) {
			assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achar(r11, distritos.get(11L), coisa, m11.x(), m11.z(), 24000)).isEmpty(),
					coisa + " na regra de antes");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca da 2ª parte da 4C (Busca4C2), %.1f s ao todo:%s%n", (System.nanoTime() - inicio) / 1e9, t);
		assertTrue(erros.isEmpty(), "o alvo não bate com o que o mundo põe: " + erros);
		assertTrue(faltam.isEmpty(), "cada coisa da 2ª parte se acha a até 24.000 blocos de uma metrópole (as que o /dd procura mais longe, a até "
				+ "48.000): faltam " + faltam);
	}
}
