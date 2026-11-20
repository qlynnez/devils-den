package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Construcao;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.TabelasDoLoot.Nivel;
import com.devilsden.ruinas.loot.TabelasDoLoot.Papel;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * O LOOT NOS MÓVEIS FECHADOS (a L1 da Alpha jogável, o pacote 1, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l1p1.md, a
 * seção 8), sem o jogo, na amostra dos 4 pontos que põem móvel (os prédios com a troca do baú, as bases, a indústria, o metrô) e da barricada:
 * todo papel × nível com móvel com a tabela; o aberto, o tombado, o quebrado e a variante aberta nunca com tabela; a chance medida perto da
 * conta; o cofre fechado raro; os guardados com a tabela por casa; os ids da TabelasDoLoot; a mesma resposta duas vezes e em qualquer ordem;
 * a lista dos móveis intacta; a conta pura da rede de segurança.
 */
class LootNosMoveisTest {
	static final long SEMENTE = 20261003L;

	/** A amostra dos prédios: o tipo e quantos (os níveis T0 a T3 e os de cada um). */
	static final Object[][] PREDIOS = {{Tipo.CASA, 160}, {Tipo.SOBRADO, 60}, {Tipo.EDIFICIO, 30}, {Tipo.ESQUELETO, 40}, {Tipo.MURO, 40},
			{Tipo.TORRE, 12}, {Tipo.MERCADO, 40}, {Tipo.CONVENIENCIA, 40}, {Tipo.LOJA, 100}, {Tipo.ESCOLA, 40}, {Tipo.IGREJA, 30},
			{Tipo.SHOPPING, 10}, {Tipo.POSTO, 40}, {Tipo.GALPAO, 40}, {Tipo.BANCO, 40}, {Tipo.OFICINA, 30}, {Tipo.FEIRA, 20}, {Tipo.PRACA, 20},
			{Tipo.TERMINAL, 8}, {Tipo.FARMACIA, 80}, {Tipo.HOSPITAL, 30}, {Tipo.BOMBEIROS, 60}, {Tipo.DELEGACIA, 120}, {Tipo.PRESIDIO, 24}};

	/** Um móvel posto e o plano dele (null: o vazio), com a fonte e a chance que a conta esperava. */
	record Achado(String fonte, Mobilia m, Mobilia.Estado e, int variante, int x, int y, int z, LootNosMoveis.Lugar lugar,
			LootNosMoveis.Plano plano) {
	}

	/** A amostra inteira, feita uma vez (é grande). */
	static List<Achado> amostra;
	/** Os guardados com a tabela por casa (a troca e os do Interiores). */
	static List<Integer> porCasa;

	static synchronized List<Achado> amostra() {
		if (amostra != null) {
			return amostra;
		}
		List<Achado> l = new ArrayList<>();
		List<Integer> casas = new ArrayList<>();
		// 1. os prédios: os móveis do Interiores (o Mobiliar.por) e a troca do baú da Construcao
		for (Object[] q : PREDIOS) {
			Tipo t = (Tipo) q[0];
			for (Predio p : Frente2ATest.amostra(t, (Integer) q[1], 0x11_0001L)) {
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
				Mobiliar.LootDoPredio loot = Mobiliar.lootDoPredio(p, () -> v, mob);
				int comTabela = 0;
				for (Interiores.Movel m : mob.moveis()) {
					LootNosMoveis.Lugar lugar = loot.de(m);
					Achado a = new Achado("predio", m.mobilia(), m.estado(), m.variante(), m.x(), m.y(), m.z(), lugar,
							LootNosMoveis.planejar(m.mobilia(), m.estado(), m.variante(), m.x(), m.y(), m.z(), SEMENTE, lugar));
					l.add(a);
					comTabela += a.plano() != null ? 1 : 0;
				}
				for (Guardados.Guardado g : Guardados.doPredio(p, v)) {
					LootNosMoveis.Plano plano = troca(p, g);
					l.add(new Achado("troca", g.mobilia(), g.estado(), Math.max(0, g.variante()), g.x(), g.y(), g.z(), null, plano));
					comTabela += plano != null ? 1 : 0;
				}
				if (t == Tipo.CASA) {
					casas.add(comTabela);
				}
			}
		}
		// 2. as bases (o InterioresDaBase.construir): os 3 portes
		for (Porte p : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				InterioresDaBase.Mobiliada mob = InterioresDaBaseTest.base(p, k);
				LootNosMoveis.Lugar[] lugares = InterioresDaBase.lootDaBase(mob, InterioresDaBaseTest.estado(k));
				assertEquals(mob.moveis().size(), lugares.length);
				for (int i = 0; i < mob.moveis().size(); i++) {
					Interiores.Movel m = mob.moveis().get(i);
					Mobilia.Estado e = mob.aberto(m) ? Mobilia.Estado.ABERTO : m.estado();
					// o quadro da obra é local: a posição leva o porte e a base, para cada base sortear o dela
					int x = m.x() + 4096 * (p.ordinal() * 64 + k);
					l.add(new Achado("base", m.mobilia(), e, m.variante(), x, m.y(), m.z(), lugares[i],
							LootNosMoveis.planejar(m.mobilia(), e, m.variante(), x, m.y(), m.z(), SEMENTE, lugares[i])));
				}
			}
		}
		// 3. a indústria (o Mobiliar.industria): a entrada e os lotes de cada tipo
		SplittableRandom r = new SplittableRandom(0x11_0003L);
		for (int k = 0; k < 24; k++) {
			long semente = r.nextLong();
			double estado = 0.3 + 0.6 * r.nextDouble();
			List<Object[]> obras = new ArrayList<>();
			obras.add(new Object[] {Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra(), InterioresDaIndustria.DeQue.ENTRADA});
			for (TipoDePlanta tp : TipoDePlanta.values()) {
				int lu = tp == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				obras.add(new Object[] {Desenhos.planta(tp, lu, 64 + r.nextInt(28), semente ^ tp.ordinal(), estado).obra(), InterioresDaIndustria.deQue(tp)});
			}
			LootNosMoveis.Lugar lugar = new LootNosMoveis.Lugar(LootNosMoveis.NIVEL_DA_INDUSTRIA, LootNosMoveis.chance(estado));
			int n = 0;
			for (Object[] o : obras) {
				for (Interiores.Movel m : InterioresDaIndustria.local((com.devilsden.ruinas.industria.Obra.Pronta) o[0],
						(InterioresDaIndustria.DeQue) o[1], semente, estado)) {
					int x = m.x() + 4096 * (k * 16 + n);
					l.add(new Achado("industria", m.mobilia(), m.estado(), m.variante(), x, m.y(), m.z(), lugar,
							LootNosMoveis.planejar(m.mobilia(), m.estado(), m.variante(), x, m.y(), m.z(), SEMENTE, lugar)));
				}
				n++;
			}
		}
		// 4. o metrô (o InterioresDoMetro.construir), no metrô de mentira do InterioresDoMetroTest
		for (Interiores.Movel m : InterioresDoMetro.doChao(InterioresDoMetroTest.chao(), InterioresDoMetroTest.paredes(), 99)) {
			l.add(new Achado("metro", m.mobilia(), m.estado(), m.variante(), m.x(), m.y(), m.z(), LootNosMoveis.NO_METRO,
					LootNosMoveis.planejar(m.mobilia(), m.estado(), m.variante(), m.x(), m.y(), m.z(), SEMENTE, LootNosMoveis.NO_METRO)));
		}
		amostra = Collections.unmodifiableList(l);
		porCasa = List.copyOf(casas);
		return amostra;
	}

	/** O plano da troca: o baú da Construcao (a categoria do tipo, os 15% saqueados) e a tabela trocada pelo papel do móvel. */
	static LootNosMoveis.Plano troca(Predio p, Guardados.Guardado g) {
		ResourceLocation doPredio = TabelasDoLoot.doPredio(p.tipo());
		if (doPredio == null || Construcao.saqueado(p, new BlockPos(g.x(), g.y(), g.z()))) {
			return null;
		}
		CompoundTag bau = new CompoundTag();
		bau.putString("LootTable", doPredio.toString());
		bau.putLong("LootTableSeed", 77L);
		CompoundTag t = LootNosMoveis.trocarTabela(Mobiliar.paraOGuardado(bau), g.mobilia(), SEMENTE, g.x(), g.y(), g.z());
		assertEquals(77L, t.getLong("LootTableSeed"), "a troca muda a semente");
		return new LootNosMoveis.Plano(new ResourceLocation(t.getString("LootTable")), t.getLong("LootTableSeed"));
	}

	@Test
	void todoPapelVezesNivelTemMovelComATabela() {
		Map<String, Integer> conta = new TreeMap<>();
		Map<String, Map<String, Integer>> porFonte = new TreeMap<>();
		int cofres = 0;
		for (Achado a : amostra()) {
			if (a.plano() == null) {
				continue;
			}
			String id = a.plano().tabela().getPath();
			conta.merge(id, 1, Integer::sum);
			porFonte.computeIfAbsent(a.fonte(), k -> new TreeMap<>()).merge(id, 1, Integer::sum);
			cofres += a.plano().tabela().equals(TabelasDoLoot.COFRE_FECHADO) ? 1 : 0;
		}
		System.out.println("[LootNosMoveisTest] os móveis com a tabela, por id: " + conta);
		System.out.println("[LootNosMoveisTest] por fonte: " + porFonte);
		List<String> faltam = new ArrayList<>();
		for (Papel papel : Papel.values()) {
			for (Nivel nivel : Nivel.values()) {
				if (conta.getOrDefault(TabelasDoLoot.doMovel(papel, nivel).getPath(), 0) == 0) {
					faltam.add(papel + "×" + nivel);
				}
			}
		}
		assertTrue(faltam.isEmpty(), "papel × nível sem nenhum móvel com a tabela (um zero é defeito): " + faltam);
		assertTrue(cofres > 0, "nenhum cofre fechado com a tabela do cofre");
		// a base militar, a indústria e os prédios ganham loot (o metrô: os vasculháveis do pacote 2)
		for (String fonte : new String[] {"predio", "troca", "base", "industria"}) {
			assertTrue(!porFonte.getOrDefault(fonte, Map.of()).isEmpty(), "a fonte " + fonte + " sem loot");
		}
		// o paiol e o armário de armas fechado da base dão espadas e armaduras (a ARMA de T4)
		assertTrue(porFonte.get("base").getOrDefault("chests/arma_t4", 0) > 0, "a base sem a ARMA de T4: " + porFonte.get("base"));
	}

	@Test
	void oAbertoOTombadoEOQuebradoNuncaComTabela() {
		int fechados = 0;
		int vazios = 0;
		for (Achado a : amostra()) {
			boolean vazio = LootNosMoveis.vazioPeloDesenho(a.m(), a.e(), a.variante());
			if (vazio) {
				vazios += a.m().guardado() ? 1 : 0;
				assertNull(a.plano(), "o vazio pelo desenho com a tabela: " + a);
			} else if (a.m().guardado()) {
				fechados++;
			}
			if (!a.m().guardado()) {
				assertNull(a.plano(), "o móvel sem a ficha com a tabela: " + a);
			}
		}
		System.out.printf(Locale.ROOT, "[LootNosMoveisTest] os guardados da amostra: %d fechados, %d vazios pelo desenho%n", fechados, vazios);
		assertTrue(vazios > 0 && fechados > 0, "a amostra sem aberto ou sem fechado");
		// os de hoje, um por um
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.GAVETEIRO, Mobilia.Estado.ABERTO, 0));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.TAMBOR, Mobilia.Estado.TOMBADO, 0));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.BAU_DE_PE_DE_CAMA, Mobilia.Estado.QUEBRADO, 0));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.ARMARIO_DE_ARMAS, Mobilia.Estado.ABERTO, 0), "o armário de armas aberto (as armas à mostra)");
		for (int v = 0; v < 4; v++) {
			assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.COFRE_ARROMBADO, Mobilia.Estado.GASTO, v), "o cofre arrombado " + v);
		}
		assertTrue(!LootNosMoveis.vazioPeloDesenho(Mobilia.COFRE_ARROMBADO, Mobilia.Estado.INTEIRO, LootNosMoveis.COFRE_FECHADO));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.ARMARIO_DE_ACO, Mobilia.Estado.INTEIRO, 2));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.ARMARIO_DE_ACO, Mobilia.Estado.INTEIRO, 3));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.Estado.GASTO, 3));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.BAU_DE_BRINQUEDOS, Mobilia.Estado.INTEIRO, 4));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.GUARDA_VOLUMES, Mobilia.Estado.INTEIRO, 6));
		assertTrue(LootNosMoveis.vazioPeloDesenho(Mobilia.GELADEIRA_DE_VACINAS, Mobilia.Estado.INTEIRO, 1));
		assertTrue(!LootNosMoveis.vazioPeloDesenho(Mobilia.GUARDA_VOLUMES, Mobilia.Estado.INTEIRO, 4), "a metade arrombada guarda (a metade)");
	}

	@Test
	void aChanceMedidaPertoDaConta() {
		Map<String, double[]> porFonte = new TreeMap<>();
		for (Achado a : amostra()) {
			if (a.lugar() == null || !a.m().guardado() || LootNosMoveis.vazioPeloDesenho(a.m(), a.e(), a.variante())) {
				continue;
			}
			double esperada = a.m() == Mobilia.COFRE_ARROMBADO ? LootNosMoveis.CHANCE_DO_COFRE_FECHADO
					: a.lugar().chance() * LootNosMoveis.daVariante(a.m(), a.variante());
			double[] s = porFonte.computeIfAbsent(a.fonte(), k -> new double[3]);
			s[0]++;
			s[1] += esperada;
			s[2] += a.plano() != null ? 1 : 0;
		}
		for (Map.Entry<String, double[]> e : porFonte.entrySet()) {
			double[] s = e.getValue();
			System.out.printf(Locale.ROOT, "[LootNosMoveisTest] %s: %d fechados, a conta %.1f%%, a medida %.1f%%%n", e.getKey(), (int) s[0],
					100 * s[1] / s[0], 100 * s[2] / s[0]);
			if (s[0] >= 400) {
				assertTrue(Math.abs(s[2] - s[1]) / s[0] <= 0.03, e.getKey() + ": a medida longe da conta");
			}
			// a Q37: de 15 a 40% no total (o paiol lacrado e o cofre puxam para cima; os saqueados, para baixo)
			if (!e.getKey().equals("metro") && s[0] >= 400) {
				assertTrue(s[2] / s[0] >= 0.15 && s[2] / s[0] <= 0.40, e.getKey() + ": a fração fora de 15 a 40%");
			}
		}
		// a troca: os 15% saqueados de hoje (a Construcao), nada mais
		int troca = 0;
		int comTabela = 0;
		for (Achado a : amostra()) {
			if (a.fonte().equals("troca")) {
				troca++;
				comTabela += a.plano() != null ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[LootNosMoveisTest] a troca: %d de %d baús com a tabela%n", comTabela, troca);
		assertTrue(comTabela >= 0.80 * troca && comTabela <= 0.90 * troca, "a troca fora dos 85%");
	}

	@Test
	void oCofreFechadoERaroEOArrombadoVazio() {
		LootNosMoveis.Lugar lugar = new LootNosMoveis.Lugar(Nivel.T1, 0.3);
		int com = 0;
		int n = 20_000;
		for (int k = 0; k < n; k++) {
			LootNosMoveis.Plano p = LootNosMoveis.planejar(Mobilia.COFRE_ARROMBADO, Mobilia.Estado.INTEIRO, LootNosMoveis.COFRE_FECHADO, k, 64,
					-k * 7, SEMENTE, lugar);
			if (p != null) {
				assertEquals(TabelasDoLoot.COFRE_FECHADO, p.tabela());
				com++;
			}
			for (int v = 0; v < 4; v++) {
				assertNull(LootNosMoveis.planejar(Mobilia.COFRE_ARROMBADO, Mobilia.Estado.INTEIRO, v, k, 64, -k * 7, SEMENTE, lugar));
			}
		}
		System.out.printf(Locale.ROOT, "[LootNosMoveisTest] o cofre fechado: %.1f%% com a tabela do cofre%n", 100.0 * com / n);
		assertTrue(com >= 0.70 * n && com <= 0.90 * n, "o cofre fechado fora de 70 a 90%: " + com);
	}

	@Test
	void osGuardadosComATabelaPorCasa() {
		amostra();
		double media = porCasa.stream().mapToInt(Integer::intValue).average().orElse(0);
		int max = porCasa.stream().mapToInt(Integer::intValue).max().orElse(0);
		long zero = porCasa.stream().filter(k -> k == 0).count();
		System.out.printf(Locale.ROOT, "[LootNosMoveisTest] por casa: a média %.2f guardados com a tabela, o máximo %d, %d de %d sem nenhum%n", media,
				max, zero, porCasa.size());
		// os pontos de comida esperados por casa (a conta exata dos pesos da L0, o loot-alvos.json das Ruínas)
		Map<String, Double> comida = comidaDaL0();
		if (!comida.isEmpty()) {
			double pontos = 0;
			int casas = 0;
			for (Achado a : amostra()) {
				if (a.plano() != null && (a.fonte().equals("predio") || a.fonte().equals("troca"))) {
					pontos += comida.getOrDefault(a.plano().tabela().toString(), 0.0);
				}
			}
			for (Object[] q : PREDIOS) {
				casas += (Integer) q[1];
			}
			System.out.printf(Locale.ROOT, "[LootNosMoveisTest] os pontos de comida esperados por prédio da amostra: %.1f%n", pontos / casas);
		}
		assertTrue(media >= 0.5 && media <= 8, "a média por casa fora de 0,5 a 8: " + media);
	}

	@Test
	void todoIdGravadoEDaL0ECabeNoMovel() {
		for (Achado a : amostra()) {
			if (a.plano() == null) {
				continue;
			}
			ResourceLocation t = a.plano().tabela();
			assertTrue(TabelasDoLoot.todas().containsKey(t), "o id fora da TabelasDoLoot: " + t);
			assertTrue(TabelasDoLoot.menor(t) <= GuardaDaMobilia.lugares(a.m()), "a tabela não cabe no móvel: " + a);
			assertNotEquals(0L, a.plano().semente(), "a semente 0: " + a);
		}
	}

	@Test
	void aMesmaRespostaEmQualquerOrdemEAListaIntacta() {
		List<Achado> l = amostra();
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < l.size(); i += 7) {
			ordem.add(i);
		}
		Collections.shuffle(ordem, new java.util.Random(11));
		for (int i : ordem) {
			Achado a = l.get(i);
			if (a.lugar() == null) {
				continue;
			}
			assertEquals(a.plano(), LootNosMoveis.planejar(a.m(), a.e(), a.variante(), a.x(), a.y(), a.z(), SEMENTE, a.lugar()), "outra resposta: " + a);
		}
		// o sorteio do cômodo intacto: os móveis do prédio iguais antes e depois do ajudante (o ajudante só lê o móvel e a posição)
		SplittableRandom r = new SplittableRandom(0x11_0005L);
		for (Tipo t : new Tipo[] {Tipo.CASA, Tipo.DELEGACIA, Tipo.FARMACIA, Tipo.MERCADO}) {
			Predio p = InterioresTest.predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			Interiores.Mobiliado antes = Interiores.mobiliado(p, v);
			for (Interiores.Movel m : antes.moveis()) {
				LootNosMoveis.planejar(m.mobilia(), m.estado(), m.variante(), m.x(), m.y(), m.z(), SEMENTE, LootNosMoveis.doPredio(p));
			}
			assertEquals(antes, Interiores.mobiliado(p, v), t + ": a lista dos móveis mudou");
		}
		// a outra semente do mundo dá outra resposta (a semente entra na conta)
		int iguais = 0;
		int n = 0;
		for (Achado a : l) {
			if (a.lugar() != null && a.m().guardado() && n < 3000) {
				n++;
				iguais += java.util.Objects.equals(a.plano(), LootNosMoveis.planejar(a.m(), a.e(), a.variante(), a.x(), a.y(), a.z(), SEMENTE + 1,
						a.lugar())) ? 1 : 0;
			}
		}
		assertTrue(iguais < n, "a semente do mundo não muda nada");
	}

	@Test
	void aBarricadaGuardaComVinteDeT0() {
		int com = 0;
		int n = 20_000;
		for (int k = 0; k < n; k++) {
			for (Mobilia m : new Mobilia[] {Mobilia.GELADEIRA, Mobilia.GUARDA_ROUPA}) {
				LootNosMoveis.Plano p = LootNosMoveis.planejar(m, Mobilia.Estado.GASTO, 0, 3 * k, 70, k, SEMENTE, LootNosMoveis.NA_BARRICADA);
				if (p != null) {
					com++;
					assertTrue(p.tabela().getPath().endsWith("_t0"), "a barricada fora do T0: " + p);
				}
				assertNull(LootNosMoveis.planejar(m, Mobilia.Estado.TOMBADO, 0, 3 * k, 70, k, SEMENTE, LootNosMoveis.NA_BARRICADA));
			}
			// o sofá e o colchão não guardam
			assertNull(LootNosMoveis.planejar(Mobilia.SOFA, Mobilia.Estado.GASTO, 0, 3 * k, 70, k, SEMENTE, LootNosMoveis.NA_BARRICADA));
		}
		assertTrue(Math.abs(com / (2.0 * n) - LootNosMoveis.CHANCE_NA_BARRICADA) < 0.015, "a barricada longe de 20%: " + com);
	}

	@Test
	void oAchadoDeOutroPapelVariaSemTomarOLugar() {
		Map<Mobilia, Map<Papel, Integer>> conta = new EnumMap<>(Mobilia.class);
		for (Mobilia m : LootNosMoveis.ACHADOS.keySet()) {
			for (int k = 0; k < 20_000; k++) {
				conta.computeIfAbsent(m, x -> new EnumMap<>(Papel.class)).merge(LootNosMoveis.papel(m, LootNosMoveis.lugar(SEMENTE, k, 64, -k)), 1,
						Integer::sum);
			}
			Map<Papel, Integer> c = conta.get(m);
			for (LootNosMoveis.Achado a : LootNosMoveis.ACHADOS.get(m)) {
				assertNotEquals(LootNosMoveis.doGuarda(GuardaDaMobilia.papel(m)), a.papel(), m + ": o achado é o papel dele");
				double outro = c.getOrDefault(a.papel(), 0) / 20_000.0;
				assertTrue(Math.abs(outro - a.chance()) < 0.015, m + ": o achado " + a + " longe da conta: " + c);
			}
			assertTrue(c.getOrDefault(LootNosMoveis.doGuarda(GuardaDaMobilia.papel(m)), 0) > 10_000, m + ": o papel dele não é o principal: " + c);
		}
		// o móvel sem a linha guarda só o papel dele
		for (int k = 0; k < 1000; k++) {
			assertEquals(Papel.COMIDA, LootNosMoveis.papel(Mobilia.GELADEIRA, LootNosMoveis.lugar(SEMENTE, k, 64, k)));
		}
	}

	/** A REDE DE SEGURANÇA (a conta pura): o baú vira o gaveteiro, o barril o tambor, virado como ele, com a gravação inteira e a tabela trocada. */
	@Test
	void aRedeTrocaOBauPeloGaveteiroComTudo() {
		assertEquals(Mobilia.GAVETEIRO, Mobiliar.daRede(false));
		assertEquals(Mobilia.TAMBOR, Mobiliar.daRede(true));
		assertTrue(Mobiliar.daRede(false).guardado() && Mobiliar.daRede(true).guardado());
		assertEquals(0, Mobiliar.rumoDaRede(Direction.NORTH));
		assertEquals(1, Mobiliar.rumoDaRede(Direction.EAST));
		assertEquals(2, Mobiliar.rumoDaRede(Direction.SOUTH));
		assertEquals(3, Mobiliar.rumoDaRede(Direction.WEST));
		assertEquals(0, Mobiliar.rumoDaRede(Direction.UP), "o barril em pé");
		// a tabela de um dos 14 vira a do papel do móvel no mesmo nível, com a mesma semente e o nome
		CompoundTag bau = new CompoundTag();
		bau.putString("LootTable", "devilsden_ruinas:chests/delegacia");
		bau.putLong("LootTableSeed", 99L);
		bau.putString("CustomName", "{\"text\":\"x\"}");
		CompoundTag t = LootNosMoveis.trocarTabela(Mobiliar.paraOGuardado(bau), Mobilia.GAVETEIRO, SEMENTE, 10, 64, 10);
		assertTrue(t.getString("LootTable").endsWith("_t3"), "o nível da delegacia: " + t);
		assertTrue(t.getString("LootTable").contains("geral") || t.getString("LootTable").contains("remedio"), "o papel do gaveteiro: " + t);
		assertEquals(99L, t.getLong("LootTableSeed"));
		assertTrue(t.contains("CustomName"));
		assertEquals("devilsden_ruinas:chests/delegacia", bau.getString("LootTable"), "a troca mexeu na gravação de antes");
		// os itens (o baú que alguém encheu à mão) passam sem tabela; o id que não é dos 14 fica
		CompoundTag cheio = new CompoundTag();
		net.minecraft.nbt.ListTag itens = new net.minecraft.nbt.ListTag();
		CompoundTag um = new CompoundTag();
		um.putByte("Slot", (byte) 0);
		um.putString("id", "minecraft:bread");
		um.putByte("Count", (byte) 3);
		itens.add(um);
		cheio.put("Items", itens);
		CompoundTag t2 = LootNosMoveis.trocarTabela(Mobiliar.paraOGuardado(cheio), Mobilia.TAMBOR, SEMENTE, 1, 2, 3);
		assertEquals(1, t2.getList("Items", 10).size());
		assertTrue(!t2.contains("LootTable"));
		CompoundTag outro = new CompoundTag();
		outro.putString("LootTable", "minecraft:chests/simple_dungeon");
		assertEquals("minecraft:chests/simple_dungeon",
				LootNosMoveis.trocarTabela(Mobiliar.paraOGuardado(outro), Mobilia.GAVETEIRO, SEMENTE, 1, 2, 3).getString("LootTable"));
		// o estado do móvel da rede: nunca o tombado, nem sempre o mesmo
		Map<Mobilia.Estado, Integer> estados = new HashMap<>();
		for (int k = 0; k < 2000; k++) {
			estados.merge(LootNosMoveis.estadoDaRede(SEMENTE, k, 64, -k), 1, Integer::sum);
		}
		assertEquals(2, estados.size(), "o estado da rede: " + estados);
		assertTrue(!estados.containsKey(Mobilia.Estado.TOMBADO));
	}

	/** Os pontos de comida de cada tabela (a conta exata dos pesos da L0: o loot-alvos.json das Ruínas), ou vazio sem o arquivo. */
	static Map<String, Double> comidaDaL0() {
		Path p = Paths.get("..", "ruinas", "src", "test", "resources", "loot-alvos.json");
		Map<String, Double> m = new HashMap<>();
		try {
			JsonObject t = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("tabelas");
			for (String id : t.keySet()) {
				m.put(id, t.getAsJsonObject(id).get("comida").getAsDouble());
			}
		} catch (Exception e) {
			System.out.println("[LootNosMoveisTest] sem o loot-alvos.json da L0: " + e);
		}
		return m;
	}
}
