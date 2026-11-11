package com.devilsden.ruinas.mineradora;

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

import com.devilsden.ruinas.energia.DesenhosDaEnergia;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.estrada.CercaDaRodovia;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.RedeDaRodovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.TransformadorDePoste;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.industria.RegraDa3O;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FRENTE 3O DA DECORAÇÃO PARTE 3 (31/10/2026): as 11 linhas medidas nos dois mundos de teste da mina (98 × 98 km, o Rodovias inteiro no chão
 * de relevo, com todos os sítios): o MÍNIMO de cada linha e do que define cada variante (um zero na medida é defeito), as FREQUÊNCIAS (cada
 * item nos lugares dele) e o λ do saque do cobre; a PROVA DO LIMITE (na RegraDa3O de antes, as obras de antes; com ela, só as células da 3O
 * mudam); e a REGRA DE COLOCAÇÃO de cada peça no chão que a obra faz (o pátio e o fundo da cava planos, o transformador fora das peças do
 * poste, a cerca fora das vias, dos sítios e dos prédios e o vão sem fio no barranco).
 */
class Frente3OTest {
	static final Set<Material> DA_3O = Set.of(Material.BOBINA, Material.BOBINA_2, Material.MOITAO, Material.BOMBA, Material.BOMBA_2, Material.CONTENTOR,
			Material.BOMBONA, Material.BOMBONA_2, Material.CARRETEL, Material.CADEIRA, Material.PLACA, Material.PLACA_2, Material.PLACA_NO_ALAMBRADO,
			Material.PLACA_NO_ALAMBRADO_2, Material.PLACA_CAIDA, Material.TAMPA_DA_CANALETA, Material.TOCO_DE_CABO, Material.SECCIONADORA, Material.PENEIRA,
			Material.PENEIRA_2, Material.PNEU_GIGANTE, Material.PNEU_GIGANTE_2);

	/** Conta as células de cada material (e de cada material com a forma: "MATERIAL:forma") na obra. */
	static void contar(Obra.Pronta o, Map<String, Integer> n) {
		for (int u = 0; u < o.lu(); u++) {
			for (int v = 0; v < o.lv(); v++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					int codigo = c[i + 1] & 0xFFFF;
					Material m = Obra.material(codigo);
					if (DA_3O.contains(m)) {
						n.merge(m.name(), 1, Integer::sum);
						n.merge(m.name().replace("_2", "") + ":" + (Obra.extra(codigo) & 7), 1, Integer::sum);
					}
				}
			}
		}
	}

	static int soma(Map<String, Integer> n, String... chaves) {
		int s = 0;
		for (String k : chaves) {
			s += n.getOrDefault(k, 0);
		}
		return s;
	}

	/** As plantas dos distritos dos dois mundos. */
	static List<PlantaDaIndustria> distritos() {
		List<PlantaDaIndustria> l = new ArrayList<>();
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			IndustriasDoMundo im = IndustriasDoMundo.de(w.rodovias, MineradorasTest.vulcoes(sal));
			for (Povoado m : w.metropoles) {
				PlantaDaIndustria p = im.planta(m);
				if (p != null) {
					l.add(p);
				}
			}
		}
		return l;
	}

	// ============================================================================================ a indústria
	@Test
	void aIndustriaPorFora() {
		Map<String, Integer> n = new TreeMap<>();
		Map<TipoDePlanta, int[]> lotes = new EnumMap<>(TipoDePlanta.class);
		int distritos = 0;
		int comSaque = 0;
		int saqueDuplo = 0;
		Map<String, Integer> marcos = new TreeMap<>();
		for (PlantaDaIndustria p : distritos()) {
			distritos++;
			int saques = 0;
			for (PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
				Map<String, Integer> nl = new TreeMap<>();
				contar(l.colocada().obra(), nl);
				int[] c = lotes.computeIfAbsent(l.tipo(), x -> new int[8]);
				c[0]++;
				c[1] += soma(nl, "BOBINA", "BOBINA_2") > 0 ? 1 : 0;
				c[2] += soma(nl, "BOMBA", "BOMBA_2") > 0 ? 1 : 0;
				c[3] += soma(nl, "CONTENTOR", "BOMBONA", "BOMBONA_2") > 0 ? 1 : 0;
				c[4] += soma(nl, "CARRETEL") > 0 ? 1 : 0;
				c[5] += soma(nl, "SECCIONADORA") > 0 ? 1 : 0;
				c[6] += soma(nl, "PLACA", "PLACA_2", "PLACA_NO_ALAMBRADO", "PLACA_NO_ALAMBRADO_2", "PLACA_CAIDA") > 0 ? 1 : 0;
				c[7] += soma(nl, "MOITAO") > 0 ? 1 : 0;
				saques += soma(nl, "TOCO_DE_CABO") > 0 ? 1 : 0;
				nl.forEach((k, x) -> n.merge(k, x, Integer::sum));
			}
			for (PlantaDaIndustria.Marco m : p.marcos()) {
				marcos.merge(m.nome(), 1, Integer::sum);
			}
			comSaque += saques > 0 ? 1 : 0;
			saqueDuplo += saques > 1 ? 1 : 0;
		}
		System.out.println("[medida] a indústria por fora, as células: " + n);
		System.out.println("[medida] os marcos da 3O: " + marcos.entrySet().stream().filter(e -> !e.getKey().startsWith("subestacao") && !Set.of("galpao",
				"chamine", "alto_forno", "tanques", "torre", "flare", "silos", "elevador", "forno", "armazem", "transformador", "torre_de_transmissao",
				"escritorio", "caixa_dagua").contains(e.getKey())).toList());
		lotes.forEach((t, c) -> System.out.printf(Locale.ROOT, "[medida] %s: %d lotes; com bobina %.0f%%, bomba %.0f%%, recipientes %.0f%%, carretel %.0f%%,"
				+ " seccionadora %.0f%%, placa %.0f%%, moitão %.0f%%%n", t, c[0], 100.0 * c[1] / c[0], 100.0 * c[2] / c[0], 100.0 * c[3] / c[0],
				100.0 * c[4] / c[0], 100.0 * c[5] / c[0], 100.0 * c[6] / c[0], 100.0 * c[7] / c[0]));
		System.out.printf(Locale.ROOT, "[medida] o saque do cobre em %d de %d distritos (%.0f%%), %d com dois%n", comSaque, distritos, 100.0 * comSaque / distritos,
				saqueDuplo);
		// os mínimos de cada linha e do que define cada variante
		for (String k : new String[] {"BOBINA:0", "BOBINA:1", "BOBINA:2", "BOBINA:3", "BOBINA:5", "BOBINA:6", "MOITAO:0", "MOITAO:1", "BOMBA:0", "BOMBA:1",
				"BOMBA:2", "BOMBA:3", "BOMBA:4", "CONTENTOR:0", "CONTENTOR:2", "CONTENTOR:3", "BOMBONA:0", "BOMBONA:1", "BOMBONA:3", "CARRETEL:0", "CARRETEL:2",
				"CARRETEL:4", "CARRETEL:5", "CADEIRA:0", "PLACA:0", "PLACA:1", "PLACA:5", "PLACA:6", "PLACA_NO_ALAMBRADO:0", "PLACA_CAIDA:1", "SECCIONADORA:0",
				"SECCIONADORA:1", "SECCIONADORA:3", "SECCIONADORA:6", "TAMPA_DA_CANALETA:1", "TOCO_DE_CABO:0", "TOCO_DE_CABO:1"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhum " + k + " nos distritos");
		}
		for (String k : new String[] {"saque_do_cobre", "saque_patio_inteiro", "rombo", "picape_do_saque", "bobina_pendurada", "moitao", "carretel_mesa"}) {
			assertTrue(marcos.getOrDefault(k, 0) > 0, "nenhum marco " + k);
		}
		int[] met = lotes.get(TipoDePlanta.METALURGICA);
		int[] qui = lotes.get(TipoDePlanta.QUIMICA);
		int[] sub = lotes.get(TipoDePlanta.SUBESTACAO);
		assertTrue(met[1] >= 0.30 * met[0] && met[1] <= 0.70 * met[0], "a bobina fora de 30 a 70% das metalúrgicas");
		assertTrue(qui[2] >= 0.35 * qui[0] && qui[2] <= 0.80 * qui[0], "a bomba fora de 35 a 80% das químicas");
		assertTrue(sub[5] >= 0.5 * sub[0] && sub[5] <= 0.8 * sub[0], "a seccionadora fora de 50 a 80% dos lotes de subestação");
		// o raro fica raro: nenhuma linha passa de 80% dos lotes de um tipo (nem a placa, que é a mais comum)
		lotes.forEach((t, c) -> {
			for (int j = 1; j <= 7; j++) {
				assertTrue(c[j] <= 0.8 * c[0], t + ": a coluna " + j + " em mais de 80% dos lotes");
			}
		});
		assertTrue(n.getOrDefault("SECCIONADORA:0", 0) >= 0.35 * soma(n, "SECCIONADORA:0", "SECCIONADORA:1", "SECCIONADORA:2"), "poucas abertas");
		assertEquals(0, saqueDuplo, "um distrito com dois saques");
		assertTrue(comSaque >= 0.18 * distritos && comSaque <= 0.45 * distritos, "o saque fora de ~1 em 3 distritos");
	}

	/**
	 * A PROVA DO LIMITE NA INDÚSTRIA: o lote desenhado na RegraDa3O de antes é o de antes; com a 3O, toda célula que muda é da 3O (ou a base de
	 * viga dela, ou o gancho da ponte: a chapa e o elo que viram o moitão e a bobina; ou, no lote do saque, a vala, a tela cortada e as aletas
	 * encostadas); os veículos iguais; os marcos de antes iguais e na mesma ordem.
	 */
	@Test
	void aProvaDoLimiteNaIndustria() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		SplittableRandom r = new SplittableRandom(3030);
		int lotes = 0;
		int mudadas = 0;
		for (TipoDePlanta t : TipoDePlanta.values()) {
			for (int i = 0; i < 60; i++) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(13) : 64 + r.nextInt(37);
				int lv = 64 + r.nextInt(29);
				long semente = r.nextLong();
				double estado = 0.25 + 0.65 * r.nextDouble();
				boolean saque = i % 4 == 0 && t != TipoDePlanta.ARMAZEM;
				Desenhos.Lote antes = RegraDa3O.naRegraDeAntes(() -> Desenhos.planta(t, lu, lv, semente, estado));
				Desenhos.Lote hoje = saque ? Desenhos.plantaComSaque(t, lu, lv, semente, estado) : Desenhos.planta(t, lu, lv, semente, estado);
				assertEquals(antes.veiculos(), hoje.veiculos(), "os veículos mudaram: " + t);
				assertEquals(antes.marcos(), hoje.marcos().subList(0, antes.marcos().size()), "os marcos de antes mudaram: " + t);
				mudadas += diferenca(antes.obra(), hoje.obra(), saque, t + " " + semente);
				lotes++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite na indústria: %d lotes, %d células mudadas, todas da 3O%n", lotes, mudadas);
		assertTrue(mudadas > 0);
			return null;
		});
	}

	/** As células que mudam de 'antes' para 'hoje' (falha se alguma não for da 3O ou do que ela pode mexer). */
	static int diferenca(Obra.Pronta antes, Obra.Pronta hoje, boolean saque, String nome) {
		assertEquals(antes.lu(), hoje.lu());
		assertEquals(antes.lv(), hoje.lv());
		int mudadas = 0;
		for (int u = 0; u < hoje.lu(); u++) {
			for (int v = 0; v < hoje.lv(); v++) {
				for (int y = 0; y < Math.max(antes.la(), hoje.la()); y++) {
					Material a = antes.em(u, y, v);
					Material h = hoje.em(u, y, v);
					if (a == h) {
						continue;
					}
					mudadas++;
					boolean ok = DA_3O.contains(h) || h == Material.VIGA && a == Material.NADA && DA_3O.contains(hoje.em(u, y + 1, v))
							|| h == Material.VIGA && a == Material.NADA && hoje.em(u, y + 2, v) == Material.SECCIONADORA
							|| (a == Material.CHAPA || a == Material.CORRENTE) && (h == Material.MOITAO || h == Material.BOBINA || h == Material.BOBINA_2)
							|| saque && (a == Material.ALAMBRADO && (h == Material.NADA) || a == Material.NADA && (h == Material.ALAMBRADO || h == Material.GRADE)
									|| a == Material.GRADE && h == Material.NADA || y == 0 && (h == Material.AR || h == Material.TOCO_DE_CABO));
					assertTrue(ok, nome + ": a célula (" + u + ", " + y + ", " + v + ") de " + a + " para " + h);
				}
			}
		}
		return mudadas;
	}

	// ============================================================================================ as subestações das cidades
	@Test
	void asSubestacoesDasCidades() {
		Map<String, Integer> n = new TreeMap<>();
		int[] metro = new int[2];
		int[] vila = new int[2];
		int mudadas = 0;
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			for (SubestacoesDasCidades.Sitio s : SubestacoesDoMundo.de(w.rodovias).subestacoes(0, 0, MineradorasTest.LADO, MineradorasTest.LADO)) {
				Map<String, Integer> ns = new TreeMap<>();
				contar(s.desenho().obra(), ns);
				boolean m = s.desenho().forma().startsWith("grande");
				(m ? metro : vila)[0]++;
				(m ? metro : vila)[1] += soma(ns, "SECCIONADORA") > 0 ? 1 : 0;
				ns.forEach((k, x) -> n.merge(k, x, Integer::sum));
			}
		}
		// a prova: o desenho na regra de antes (a forma, o rótulo do medidor, igual)
		SplittableRandom r = new SplittableRandom(77);
		for (int i = 0; i < 120; i++) {
			boolean m = i % 2 == 0;
			long semente = r.nextLong();
			double estado = 0.25 + 0.65 * r.nextDouble();
			DesenhosDaEnergia.Desenho antes = RegraDa3O.naRegraDeAntes(() -> DesenhosDaEnergia.subestacao(m, semente, estado));
			DesenhosDaEnergia.Desenho hoje = DesenhosDaEnergia.subestacao(m, semente, estado);
			assertEquals(antes.forma(), hoje.forma());
			assertEquals(antes.chegada().size(), hoje.chegada().size());
			mudadas += diferenca(antes.obra(), hoje.obra(), false, "subestação " + semente);
		}
		System.out.printf(Locale.ROOT, "[medida] as subestações das cidades: a seccionadora em %d de %d da metrópole e %d de %d da vila; as células %s;"
				+ " a prova: %d células mudadas, todas da 3O%n", metro[1], metro[0], vila[1], vila[0], n, mudadas);
		assertTrue(metro[1] >= 0.55 * metro[0] && metro[1] <= 0.8 * metro[0], "a seccionadora fora de 55 a 80% das da metrópole");
		assertTrue(vila[1] > 0 && n.getOrDefault("PLACA_NO_ALAMBRADO:0", 0) + n.getOrDefault("PLACA_NO_ALAMBRADO:7", 0) > 0 && soma(n, "CARRETEL") > 0);
	}

	// ============================================================================================ a mina
	@Test
	void aMina() {
		Map<String, Integer> marcos = new TreeMap<>();
		int minas = 0;
		int grandes = 0;
		int[] pneus = new int[8];
		int obrasDa3O = 0;
		for (PlantaDaMineradora p : PlantaDaMineradoraTest.todas()) {
			minas++;
			grandes += p.sitio().grande() ? 1 : 0;
			int n = 0;
			for (PlantaDaMineradora.Marco m : p.marcos()) {
				marcos.merge(m.nome(), 1, Integer::sum);
				n += m.nome().startsWith("pneu_") ? 1 : 0;
			}
			pneus[Math.min(7, n)]++;
			// a prova do limite: na regra de antes, as obras e os marcos de antes; com a 3O, os de antes na mesma ordem e os novos no fim
			PlantaDaMineradora antes = RegraDa3O.naRegraDeAntes(() -> mundoDe(p).mundo.nova(p.sitio()));
			assertTrue(p.obras().size() >= antes.obras().size());
			for (int i = 0; i < antes.obras().size(); i++) {
				Colocada a = antes.obras().get(i);
				Colocada b = p.obras().get(i);
				assertTrue(a.x0() == b.x0() && a.z0() == b.z0() && a.y0() == b.y0() && a.frente() == b.frente()
						&& java.util.Arrays.deepEquals(a.obra().colunas(), b.obra().colunas()), "a obra de antes " + i + " mudou");
			}
			assertEquals(antes.marcos(), p.marcos().subList(0, antes.marcos().size()), "os marcos de antes mudaram");
			assertEquals(antes.correias(), p.correias());
			assertEquals(antes.lugaresDoCaminhao(), p.lugaresDoCaminhao());
			// a regra de colocação: cada obra da 3O no chão plano dela (o pátio ou o fundo da cava), sem encostar em outra obra
			for (int i = antes.obras().size(); i < p.obras().size(); i++) {
				Colocada c = p.obras().get(i);
				obrasDa3O++;
				int[] q = c.retangulo();
				for (int x = q[0]; x <= q[2]; x++) {
					for (int z = q[1]; z <= q[3]; z++) {
						PlantaDaMineradora.Chao ch = p.chao(x, z);
						assertTrue(ch == PlantaDaMineradora.Chao.PATIO || ch == PlantaDaMineradora.Chao.CAVA, "a obra da 3O fora do pátio e da cava: " + ch);
						assertEquals(c.y0(), p.alvo(x, z, RelevoDeChao.chao(x, z)), "a obra da 3O fora do chão dela");
					}
				}
				for (int j = 0; j < p.obras().size(); j++) {
					int[] o = p.obras().get(j).retangulo();
					assertTrue(j == i || o[0] > q[2] || o[2] < q[0] || o[1] > q[3] || o[3] < q[1], "a obra da 3O encosta noutra");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a mina: %d minas (%d grandes), %d obras da 3O; os marcos %s; os pneus por mina (0 a 7) %s%n", minas, grandes,
				obrasDa3O, marcos, java.util.Arrays.toString(pneus));
		for (String k : new String[] {"bomba_de_drenagem", "torre_de_peneiramento", "peneira_reserva", "telas", "pneu_de_pe", "pneu_deitado", "pneu_marco",
				"carretel_mina", "placa_epi", "placa_guarita"}) {
			assertTrue(marcos.getOrDefault(k, 0) > 0, "nenhum " + k + " nas minas");
		}
		int drenagem = marcos.getOrDefault("bomba_de_drenagem", 0);
		assertTrue(drenagem >= 0.3 * minas && drenagem <= 0.7 * minas, "a bomba de drenagem fora de 30 a 70% das cavas");
		int torres = marcos.getOrDefault("torre_de_peneiramento", 0) + marcos.getOrDefault("torre_desabada", 0);
		assertTrue(torres >= 0.3 * grandes, "a torre em menos de 30% das grandes");
		// nenhum detalhe em todas as minas (o dono, 06/10/2026): o pneu gigante e o carretel em no máximo 80% delas
		int comPneu = minas - pneus[0];
		assertTrue(comPneu >= 0.5 * minas && comPneu <= 0.8 * minas, "o pneu gigante fora de 50 a 80% das minas: " + comPneu);
		int comCarretel = marcos.getOrDefault("carretel_mina", 0);
		assertTrue(comCarretel >= 0.4 * minas && comCarretel <= 0.8 * minas, "o carretel fora de 40 a 80% das minas: " + comCarretel);
	}

	/** O mundo de teste da planta (o do sal dela). */
	static MineradorasTest.Mundo mundoDe(PlantaDaMineradora p) {
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			if (w.plantas().contains(p)) {
				return w;
			}
		}
		throw new IllegalStateException("planta de outro mundo");
	}

	/** O chão de relevo dos mundos de teste. */
	static final class RelevoDeChao {
		static int chao(int x, int z) {
			return com.devilsden.ruinas.estrada.RelevoDeMentira.chao(x, z);
		}
	}

	// ============================================================================================ o transformador de poste
	/** A região do meio de um mundo (24 × 24 km), as rodovias dela. */
	static List<Trecho> rodovias(MineradorasTest.Mundo w) {
		int m = MineradorasTest.LADO / 2;
		List<Trecho> l = new ArrayList<>();
		for (Trecho t : w.rodovias.povoados().trechosPerto(m - 12_000, m - 12_000, m + 12_000, m + 12_000, 0)) {
			if (!t.rua() && !t.ferrovia()) {
				l.add(t);
			}
		}
		return l;
	}

	@Test
	void oTransformadorDePoste() {
		Map<RedeDaRodovia.Transformador, Integer> estados = new EnumMap<>(RedeDaRodovia.Transformador.class);
		int postesDaVila = 0;
		int comTransformador = 0;
		int quedas = 0;
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			Desgaste d = w.rodovias.desgaste();
			Greide g = w.rodovias.greide();
			for (Trecho t : rodovias(w)) {
				List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, d);
				Set<Long> com = new HashSet<>();
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, d)) {
					if (p.feitio() != PostesDeLuz.Feitio.MADEIRA || RedeDaRodovia.em(pedacos, p.estacao()).regime() != RedeDaRodovia.Regime.MADEIRA) {
						continue;
					}
					int base = FichaDosFios.base(t, g, p);
					TransformadorDePoste.Lugar l = TransformadorDePoste.lugar(t, d, pedacos, p, base);
					boolean daVila = RedeDaRodovia.em(pedacos, p.estacao()).s0() <= 1e-9 && t.a().tipo() == Povoados.Tipo.VILA
							|| RedeDaRodovia.em(pedacos, p.estacao()).s1() >= t.comprimento() - 1e-6 && t.b().tipo() == Povoados.Tipo.VILA;
					postesDaVila += daVila && p.estado() == PostesDeLuz.Estado.INTEIRO ? 1 : 0;
					if (l == null) {
						continue;
					}
					assertTrue(daVila, "o transformador fora da zona da vila");
					comTransformador += p.estado() == PostesDeLuz.Estado.INTEIRO ? 1 : 0;
					estados.merge(l.estado(), 1, Integer::sum);
					com.add(p.k());
					assertTrue(!com.contains(p.k() - 2), "dois transformadores seguidos");
					// a regra de colocação: o bloco fora das peças do poste (o tronco, a cruzeta, o caído)
					for (PostesDeLuz.Peca c : PostesDeLuz.pecas(p)) {
						assertTrue(!(p.x() + c.dx() == l.x() && p.z() + c.dz() == l.z() && base + c.dy() == l.y()), "o transformador em cima do poste");
					}
					int q = TransformadorDePoste.quedas(l, p, base).size();
					assertEquals(l.forma() == 0 ? 3 : l.forma() == 1 ? 2 : 0, q, "as quedas das buchas");
					quedas += q;
				}
			}
			// na regra de antes, nenhum
			Trecho t0 = rodovias(w).get(0);
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t0, d)) {
				assertEquals(null, RegraDa3O.naRegraDeAntes(() -> RedeDaRodovia.transformador(t0, d, RedeDaRodovia.pedacos(t0, d), p)));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o transformador de poste: %d de %d postes de madeira inteiros das zonas das vilas (%.1f%%); os estados %s; %d"
				+ " quedas das buchas%n", comTransformador, postesDaVila, 100.0 * comTransformador / postesDaVila, estados, quedas);
		for (RedeDaRodovia.Transformador e : RedeDaRodovia.Transformador.values()) {
			assertTrue(estados.getOrDefault(e, 0) > 0, "nenhum transformador " + e);
		}
		assertTrue(comTransformador >= 0.06 * postesDaVila && comTransformador <= 0.2 * postesDaVila, "fora de 1 a cada 5 a 16 postes");
	}

	// ============================================================================================ a cerca e a porteira
	@Test
	void aCercaEAPorteira() {
		double meio = 0;
		double comCerca = 0;
		double dosDoisLados = 0;
		Map<CercaDaRodovia.Estado, Integer> estados = new EnumMap<>(CercaDaRodovia.Estado.class);
		Map<CercaDaRodovia.EstadoDaPorteira, Integer> porteiras = new EnumMap<>(CercaDaRodovia.EstadoDaPorteira.class);
		Set<String> caras = new HashSet<>();
		int mouroes = 0;
		int recusados = 0;
		int deitados = 0;
		int[] fios = new int[4];
		int estrados = 0;
		long nanosDoPlano = 0;
		long nanosDaRecusa = 0;
		int chunks = 0;
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			Rodovias r = w.rodovias;
			Desgaste d = r.desgaste();
			Greide g = r.greide();
			for (Trecho t : rodovias(w)) {
				long t0 = System.nanoTime();
				CercaDaRodovia.Plano plano = CercaDaRodovia.plano(r, t);
				nanosDoPlano += System.nanoTime() - t0;
				double za = 0;
				for (CercaDaRodovia.Pedaco p : plano.pedacos()) {
					comCerca += p.lado() > 0 || !temOutroLado(plano, p) ? p.s1() - p.s0() : 0;
					dosDoisLados += p.lado() < 0 && temOutroLado(plano, p) ? p.s1() - p.s0() : 0;
					caras.add(p.fios() + "/" + p.tom() + "/" + (int) p.distancia());
				}
				meio += Math.max(0, t.comprimento() - 1500);
				for (CercaDaRodovia.Porteira q : plano.porteiras()) {
					porteiras.merge(q.estado(), 1, Integer::sum);
					estrados += q.estrado() ? 1 : 0;
				}
				List<CercaDaRodovia.Mourao> ms = CercaDaRodovia.mouroes(t, d, plano, 0, t.comprimento());
				Map<Long, CercaDaRodovia.Recusas> porChunk = new java.util.HashMap<>();
				for (int i = 0; i < ms.size(); i++) {
					CercaDaRodovia.Mourao m = ms.get(i);
					mouroes++;
					estados.merge(m.estado(), 1, Integer::sum);
					deitados += m.forma() == 2 ? 1 : 0;
					long chave = ((long) Math.floorDiv(m.x(), 16) << 32) ^ (Math.floorDiv(m.z(), 16) & 0xFFFFFFFFL);
					long t1 = System.nanoTime();
					CercaDaRodovia.Recusas rec = porChunk.computeIfAbsent(chave, k -> {
						int x0 = Math.floorDiv(m.x(), 16) * 16;
						int z0 = Math.floorDiv(m.z(), 16) * 16;
						return CercaDaRodovia.recusas(r, x0, z0, x0 + 15, z0 + 15);
					});
					boolean recusado = rec.recusa(t, m.x(), m.z());
					nanosDaRecusa += System.nanoTime() - t1;
					recusados += recusado ? 1 : 0;
					if (i + 1 < ms.size() && ms.get(i + 1).pedaco() == m.pedaco() && ms.get(i + 1).k() == m.k() + 1) {
						List<FichaDosFios.Fio> f = CercaDaRodovia.fios(t, d, g, m, ms.get(i + 1));
						fios[0] += f.stream().filter(x -> x.confere()).count();
						fios[1] += f.stream().filter(x -> !x.confere() && x.ta() == 0 && x.flecha() > 0 && x.dy() == 0 && x.by() < x.ay() - 0.3).count();
						fios[2] += m.estado() == CercaDaRodovia.Estado.CAIDA && !f.isEmpty() ? 1 : 0;
						fios[3] += f.isEmpty() && m.dePe() && ms.get(i + 1).dePe() && m.estado() != CercaDaRodovia.Estado.SO_MOUROES
								&& Math.abs(g.chaoEm(m.x(), m.z()) - g.chaoEm(ms.get(i + 1).x(), ms.get(i + 1).z())) > 2 ? 1 : 0;
					}
				}
				chunks += porChunk.size();
			}
		}
		int nPorteiras = porteiras.values().stream().mapToInt(Integer::intValue).sum();
		System.out.printf(Locale.ROOT, "[medida] a cerca: %.1f km com cerca de %.1f km de meio de rodovia (%.0f%%), %.1f km dos dois lados; %d mourões (%d"
				+ " recusados: %.1f%%; %d deitados), os estados %s; os fios esticados %d, as pontas partidas %d, os vãos caídos %d, os vãos sem fio no barranco %d;"
				+ " %d caras de pedaço; %d porteiras %s (%d com o estrado; uma a cada %.0f blocos de cerca)%n", comCerca / 1000, meio / 1000,
				100 * comCerca / meio, dosDoisLados / 1000, mouroes, recusados, 100.0 * recusados / mouroes, deitados, estados, fios[0], fios[1], fios[2],
				fios[3], caras.size(), nPorteiras, porteiras, estrados, (comCerca + dosDoisLados) / Math.max(1, nPorteiras));
		System.out.printf(Locale.ROOT, "[medida] o custo da cerca: o plano %.3f ms por rodovia, a recusa %.3f ms por chunk com mourão (%d chunks)%n",
				nanosDoPlano / 1e6 / Math.max(1, rodovias(MineradorasTest.mundo(11)).size() + rodovias(MineradorasTest.mundo(22)).size()),
				nanosDaRecusa / 1e6 / Math.max(1, chunks), chunks);
		assertTrue(comCerca >= 0.15 * meio && comCerca <= 0.45 * meio, "a cerca fora de ~30% do meio das rodovias");
		assertTrue(dosDoisLados > 0, "nenhuma cerca dos dois lados");
		for (CercaDaRodovia.Estado e : CercaDaRodovia.Estado.values()) {
			assertTrue(estados.getOrDefault(e, 0) > 0, "nenhum trecho " + e);
			assertTrue(estados.getOrDefault(e, 0) < 0.7 * mouroes, "o estado " + e + " em tudo: padrão");
		}
		for (CercaDaRodovia.EstadoDaPorteira e : CercaDaRodovia.EstadoDaPorteira.values()) {
			assertTrue(porteiras.getOrDefault(e, 0) > 0, "nenhuma porteira " + e);
		}
		assertTrue(fios[0] > 0 && fios[1] > 0 && fios[2] > 0 && deitados > 0 && estrados > 0, "faltou o arame, a ponta partida, a caída ou o estrado");
		assertTrue(recusados > 0 && recusados < 0.35 * mouroes, "a recusa fora de 0 a 35%");
		assertTrue(caras.size() >= 8, "a cerca com cara de padrão");
		for (long c : CercaDaRodovia.CANAIS) {
			for (long rr : RedeDaRodovia.CANAIS) {
				assertTrue(c != rr, "o canal da cerca é da rede");
			}
		}
	}

	static boolean temOutroLado(CercaDaRodovia.Plano plano, CercaDaRodovia.Pedaco p) {
		for (CercaDaRodovia.Pedaco q : plano.pedacos()) {
			if (q != p && q.s0() == p.s0() && q.lado() == -p.lado()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O λ POR CAMINHADA DE 10 KM (as caminhadas das sondas, como o MineradorasTest): o saque do cobre (o distrito com a cena visto a até 512 do
	 * caminho; o teto da ficha, 0,5) e as porteiras a até 40 do caminho (a ficha: ~1 por caminhada).
	 */
	@Test
	void oLambdaPorCaminhada() {
		int caminhadas = 0;
		int saques = 0;
		int porteiras = 0;
		for (long sal : MineradorasTest.SAIS) {
			MineradorasTest.Mundo w = MineradorasTest.mundo(sal);
			Povoados pv = w.rodovias.povoados();
			IndustriasDoMundo im = IndustriasDoMundo.de(w.rodovias, MineradorasTest.vulcoes(sal));
			List<int[]> comSaque = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				PlantaDaIndustria p = im.planta(m);
				if (p != null && p.marcos().stream().anyMatch(k -> k.nome().equals("saque_do_cobre"))) {
					comSaque.add(p.alcance());
				}
			}
			List<double[]> pontosDasPorteiras = new ArrayList<>();
			for (Trecho t : pv.trechosPerto(0, 0, MineradorasTest.LADO, MineradorasTest.LADO, 0)) {
				if (t.rua() || t.ferrovia()) {
					continue;
				}
				for (CercaDaRodovia.Porteira q : CercaDaRodovia.plano(w.rodovias, t).porteiras()) {
					pontosDasPorteiras.add(new double[] {q.ax(), q.az()});
				}
			}
			List<Povoado> inicios = new ArrayList<>();
			for (int cx = 16_000 / Povoados.CELULA_VILA; cx < (MineradorasTest.LADO - 16_000) / Povoados.CELULA_VILA; cx++) {
				for (int cz = 16_000 / Povoados.CELULA_VILA; cz < (MineradorasTest.LADO - 16_000) / Povoados.CELULA_VILA; cz++) {
					Povoado no = pv.noDaCelula(cx, cz);
					if (no != null && no.tipo() == Povoados.Tipo.VILA) {
						inicios.add(no);
					}
				}
			}
			SplittableRandom q = new SplittableRandom(sal * 7777);
			java.util.Collections.shuffle(inicios, new java.util.Random(sal));
			int feitas = 0;
			for (Povoado inicio : inicios) {
				if (feitas >= 30) {
					break;
				}
				List<double[]> pontos = MineradorasTest.andar(pv, inicio, q);
				if (pontos == null) {
					continue;
				}
				feitas++;
				for (int[] a : comSaque) {
					saques += MineradorasTest.vistoDeLonge(pontos, a[0], a[1], a[2], a[3]) ? 1 : 0;
				}
				for (double[] g : pontosDasPorteiras) {
					for (double[] p : pontos) {
						if (Math.hypot(p[0] - g[0], p[1] - g[1]) < 40) {
							porteiras++;
							break;
						}
					}
				}
			}
			caminhadas += feitas;
		}
		double lambdaSaque = (double) saques / caminhadas;
		double lambdaPorteira = (double) porteiras / caminhadas;
		System.out.printf(Locale.ROOT, "[medida] %d caminhadas de 10 km: o saque do cobre λ %.3f (o teto 0,5); as porteiras λ %.2f (a ficha ~1)%n", caminhadas,
				lambdaSaque, lambdaPorteira);
		assertTrue(lambdaSaque <= 0.5, "o saque do cobre acima do teto");
		assertTrue(lambdaPorteira > 0.2 && lambdaPorteira < 3, "as porteiras fora de ~1 por caminhada");
	}
}
