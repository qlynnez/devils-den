package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

import net.minecraft.nbt.CompoundTag;

/**
 * Os GUARDADOS (a 3ª leva da decoração, 16/10/2026; o overhaul do loot): todo baú e todo barril do desenho vira UM móvel guardado (com o
 * inventário), no mesmo lugar, virado para onde o baú olhava, nunca tombado; o móvel lê como o cômodo (a farmácia, o armário de remédios; a
 * casa, o guarda-roupa, o gaveteiro, a geladeira; o galpão, a bancada e o tambor); o mesmo resultado duas vezes; e a tabela e a semente do
 * loot passam do baú para o móvel como o jogo grava (LootTable e LootTableSeed).
 */
class GuardadosTest {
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

	@Test
	void todoBauViraUmMovelGuardado() {
		SplittableRandom r = new SplittableRandom(1016);
		Map<Tipo, Map<Mobilia, Integer>> porTipo = new EnumMap<>(Tipo.class);
		int baus = 0;
		for (Tipo tipo : new Tipo[] {Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.TORRE, Tipo.MERCADO, Tipo.CONVENIENCIA, Tipo.FARMACIA, Tipo.HOSPITAL,
				Tipo.POSTO, Tipo.LOJA, Tipo.ESCOLA, Tipo.IGREJA, Tipo.SHOPPING, Tipo.DELEGACIA, Tipo.BOMBEIROS, Tipo.ESQUELETO}) {
			for (int k = 0; k < 60; k++) {
				Predio p = InterioresTest.predio(tipo, r);
				Volume v = Arquiteto.projetar(p, List.of());
				List<Guardados.Guardado> g = Guardados.doPredio(p, v);
				assertEquals(g, Guardados.doPredio(p, v), "o mesmo resultado duas vezes");
				int pecas = 0;
				for (int y = 0; y < v.altura; y++) {
					for (int z = 0; z < v.profundidade; z++) {
						for (int x = 0; x < v.largura; x++) {
							pecas += Guardados.deGuardar(v.em(x, y, z)) ? 1 : 0;
						}
					}
				}
				assertEquals(pecas, g.size(), tipo + ": um móvel por baú");
				Set<Long> lugares = new HashSet<>();
				for (Guardados.Guardado x : g) {
					assertTrue(x.mobilia().guardado(), "o móvel sem inventário: " + x);
					assertTrue(x.estado() != Mobilia.Estado.TOMBADO, "o guardado tombado: " + x);
					assertTrue(Guardados.deGuardar(v.em(x.x() - p.x0(), x.y() - p.piso(), x.z() - p.z0())), "fora do lugar do baú: " + x);
					assertEquals(v.rumo(x.x() - p.x0(), x.y() - p.piso(), x.z() - p.z0()), x.rumo(), "o rumo do baú");
					assertTrue(lugares.add(((long) x.x() << 40) ^ ((long) x.y() << 20) ^ x.z()), "dois no mesmo lugar");
					porTipo.computeIfAbsent(tipo, t -> new EnumMap<>(Mobilia.class)).merge(x.mobilia(), 1, Integer::sum);
				}
				baus += g.size();
			}
		}
		System.out.println("[GuardadosTest] " + baus + " baús viraram: " + porTipo);
		assertTrue(baus > 300, "poucos baús: " + baus);
		// o móvel lê como o cômodo
		soDe(porTipo, Tipo.FARMACIA, Mobilia.ARMARIO_DE_REMEDIOS);
		soDe(porTipo, Tipo.MERCADO, Mobilia.GELADEIRA_DE_BEBIDAS);
		soDe(porTipo, Tipo.TORRE, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARMARIO_DE_ACO);
		soDe(porTipo, Tipo.BOMBEIROS, Mobilia.ARMARIO_DE_BOMBEIRO);
		soDe(porTipo, Tipo.DELEGACIA, Mobilia.ARMARIO_DE_ARMAS, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARMARIO_DE_ACO);
		temDe(porTipo, Tipo.CASA, Mobilia.GUARDA_ROUPA);
		temDe(porTipo, Tipo.CASA, Mobilia.GELADEIRA);
		soDe(porTipo, Tipo.ESQUELETO, Mobilia.GAVETEIRO, Mobilia.TAMBOR);
	}

	@Test
	void oGalpaoViraBancadaETambor() {
		assertEquals(Mobilia.TAMBOR, Guardados.movel(Ambiente.NENHUM, "GALPAO", true, 0.1));
		assertEquals(Mobilia.BANCADA_DE_FERRAMENTAS, Guardados.movel(Ambiente.NENHUM, "ARMAZEM", false, 0.1));
		assertEquals(Mobilia.ARMARIO_DE_ACO, Guardados.movel(Ambiente.NENHUM, "HANGAR", false, 0.9));
		for (Ambiente a : Ambiente.values()) {
			for (double u : new double[] {0.05, 0.4, 0.7, 0.95}) {
				assertTrue(Guardados.movel(a, "CASA", false, u).guardado(), a + " sem guardado");
				assertTrue(Guardados.movel(a, "CASA", true, u).guardado(), a + " sem guardado (o barril)");
			}
		}
	}

	@Test
	void oLootPassaDoBauParaOMovel() {
		CompoundTag bau = new CompoundTag();
		bau.putString("LootTable", "devilsden_ruinas:chests/farmacia");
		bau.putLong("LootTableSeed", -1234567890123L);
		Mobiliar.Loot l = Mobiliar.loot(bau);
		assertEquals("devilsden_ruinas:chests/farmacia", l.tabela().toString());
		assertEquals(-1234567890123L, l.semente());
		// o baú já saqueado (sem tabela) vira o móvel vazio
		assertNull(Mobiliar.loot(new CompoundTag()));
		assertNull(Mobiliar.loot((net.minecraft.world.level.block.entity.BlockEntity) null));
	}

	/** A revisão (16/10/2026): a gravação do baú passa inteira e sem sobra (a tabela e a semente, ou os itens, e o nome; nada mais). */
	@Test
	void oConteudoDoBauPassaInteiro() {
		CompoundTag bau = new CompoundTag();
		bau.putString("LootTable", "devilsden_ruinas:chests/farmacia");
		bau.putLong("LootTableSeed", 42L);
		bau.putString("CustomName", "{\"text\":\"x\"}");
		bau.putString("Lixo", "nao passa");
		CompoundTag t = Mobiliar.paraOGuardado(bau);
		assertEquals("devilsden_ruinas:chests/farmacia", t.getString("LootTable"));
		assertEquals(42L, t.getLong("LootTableSeed"));
		assertTrue(t.contains("CustomName"));
		assertTrue(!t.contains("Lixo") && !t.contains("Items"), "só a tabela: " + t);
		// sem tabela, os itens (o baú que alguém encheu à mão não perde nada)
		CompoundTag cheio = new CompoundTag();
		net.minecraft.nbt.ListTag itens = new net.minecraft.nbt.ListTag();
		CompoundTag um = new CompoundTag();
		um.putByte("Slot", (byte) 3);
		um.putString("id", "minecraft:bread");
		um.putByte("Count", (byte) 2);
		itens.add(um);
		cheio.put("Items", itens);
		CompoundTag t2 = Mobiliar.paraOGuardado(cheio);
		assertEquals(1, t2.getList("Items", 10).size());
		assertTrue(!t2.contains("LootTable"));
		// o já saqueado e o sem baú: vazio (o móvel nasce vazio)
		assertTrue(Mobiliar.paraOGuardado(new CompoundTag()).isEmpty());
		assertTrue(Mobiliar.paraOGuardado(null).isEmpty());
	}

	private static void soDe(Map<Tipo, Map<Mobilia, Integer>> porTipo, Tipo t, Mobilia... permitidos) {
		Map<Mobilia, Integer> dele = porTipo.getOrDefault(t, Map.of());
		assertTrue(!dele.isEmpty(), t + " sem guardados");
		Set<Mobilia> ok = Set.of(permitidos);
		for (Mobilia m : dele.keySet()) {
			assertTrue(ok.contains(m), t + ": " + m + " não lê como o cômodo (" + dele + ")");
		}
	}

	private static void temDe(Map<Tipo, Map<Mobilia, Integer>> porTipo, Tipo t, Mobilia m) {
		assertTrue(porTipo.getOrDefault(t, Map.of()).getOrDefault(m, 0) > 0, t + " sem nenhum " + m + ": " + porTipo.get(t));
	}
}
