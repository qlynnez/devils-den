package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.GuardaDaMobilia.Guarda;
import com.devilsden.decoracao.GuardaDaMobilia.Jeito;
import com.devilsden.decoracao.GuardaDaMobilia.Papel;
import com.devilsden.decoracao.bloco.UsoDaMobilia;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

/**
 * A GUARDA DE CADA MÓVEL (a R-A2 da Alpha, 19/11/2026, o gancho; a L1, o pacote 2, 20/11/2026, os valores): a lista aprovada pelo integrador
 * (docs/design/estudos/alpha-jogavel/lista-l1p2.md). É a prova do "hoje": quem mudar a tabela muda este teste junto. Os números: 23
 * GUARDADOS (os 19 de antes, com o tamanho pelo móvel, e 4 novos), 75 VASCULHAM, 7 CAMAS e o resto NADA; todo tamanho com a tela do jogo;
 * nenhum de dois blocos guarda; um vasculhável sem nenhuma variante que guarda é defeito (um zero na medida); a forma aberta é sempre vazia;
 * a tag dos vasculháveis igual à lista; a tabela de cada vasculhável é um id da L0.
 */
class GuardaDaMobiliaTest {
	/** Os 4 guardados novos da L1 (o pacote 2). */
	private static final Set<Mobilia> NOVOS = EnumSet.of(Mobilia.CARRINHO_DE_FERRAMENTAS, Mobilia.FREEZER_HORIZONTAL, Mobilia.ESTANTE_DE_LIVROS,
			Mobilia.ARMARIO_DE_PROVAS);
	/** As camas: as 6 do pedido e a rede (PROPOSTA). */
	private static final Set<Mobilia> CAMAS = EnumSet.of(Mobilia.CAMA_HOSPITALAR, Mobilia.CAMA_DE_CASAL, Mobilia.CAMA_DE_SOLTEIRO, Mobilia.BELICHE,
			Mobilia.COLCHAO_NO_CHAO, Mobilia.MACA, Mobilia.REDE_DE_DORMIR);

	private static Map<Jeito, Integer> contagem() {
		Map<Jeito, Integer> n = new EnumMap<>(Jeito.class);
		for (Mobilia m : Mobilia.values()) {
			n.merge(GuardaDaMobilia.jeito(m), 1, Integer::sum);
		}
		return n;
	}

	@Test
	void aListaDoPacoteDoisNosNumeros() {
		Map<Jeito, Integer> n = contagem();
		assertEquals(23, n.get(Jeito.GUARDADO), "os guardados: os 19 de antes e os 4 novos");
		assertEquals(75, n.get(Jeito.VASCULHAR), "os vasculháveis da lista");
		assertEquals(7, n.get(Jeito.CAMA), "as camas");
		assertEquals(Mobilia.values().length - 23 - 75 - 7, n.get(Jeito.NADA), "o resto NADA");
		for (Mobilia m : Mobilia.values()) {
			// os 19 de antes seguem guardados (a Construcao põe o baú que o Guardados troca por eles; o GuardadosTest)
			if (m.naListaDosGuardados() || NOVOS.contains(m)) {
				assertEquals(Jeito.GUARDADO, GuardaDaMobilia.jeito(m), m + ": o guardado da lista");
			}
			assertEquals(CAMAS.contains(m), GuardaDaMobilia.jeito(m) == Jeito.CAMA, m + ": a cama");
			// o Mobilia.guardado() (o GuardadosTest e quem mais o lê) segue a tabela
			assertEquals(GuardaDaMobilia.temFicha(m), m.guardado(), m + ": o guardado() e a tabela divergem");
			assertEquals(GuardaDaMobilia.jeito(m) == Jeito.GUARDADO, GuardaDaMobilia.temFicha(m), m.toString());
		}
	}

	/** O tamanho de cada guardado pelo móvel (a pesquisa do loot, §2.4): 5 a gaveta só, 9 as gavetas e os pequenos, 18 os altos, 27 a parede. */
	@Test
	void osTamanhosDosGuardadosTemATela() {
		Map<Mobilia, Integer> esperado = new EnumMap<>(Mobilia.class);
		esperado.put(Mobilia.CRIADO_MUDO, 5);
		for (Mobilia m : new Mobilia[] {Mobilia.GAVETEIRO, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARMARIO_DE_COZINHA, Mobilia.ARMARIO_DE_REMEDIOS,
				Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.BAU_DE_BRINQUEDOS, Mobilia.GELADEIRA_DE_VACINAS,
				Mobilia.COFRE_ARROMBADO, Mobilia.BAU_DE_PE_DE_CAMA, Mobilia.CARRINHO_DE_FERRAMENTAS}) {
			esperado.put(m, 9);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.GUARDA_ROUPA, Mobilia.GELADEIRA, Mobilia.GELADEIRA_DE_BEBIDAS, Mobilia.ARMARIO_DE_ACO,
				Mobilia.ARMARIO_DE_ARMAS, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.TAMBOR, Mobilia.FREEZER_HORIZONTAL, Mobilia.ESTANTE_DE_LIVROS,
				Mobilia.ARMARIO_DE_PROVAS}) {
			esperado.put(m, 18);
		}
		esperado.put(Mobilia.GUARDA_VOLUMES, 27);
		assertEquals(23, esperado.size());
		Set<Integer> usados = new HashSet<>();
		for (Mobilia m : Mobilia.values()) {
			int lugares = GuardaDaMobilia.lugares(m);
			if (GuardaDaMobilia.temFicha(m)) {
				assertEquals(esperado.get(m), lugares, m + ": os lugares");
				assertTrue(GuardaDaMobilia.TAMANHOS_COM_TELA.contains(lugares), m + ": " + lugares + " lugares sem a tela do jogo");
				// nenhuma tabela da L0 dá mais pilhas que o menor guardado (o over-fill: LootTable.java:141-145)
				assertTrue(lugares >= TabelasDoLoot.MENOR_DO_GUARDADO, m + ": menor que o menor das tabelas");
				usados.add(lugares);
			} else {
				assertEquals(0, lugares, m + ": os lugares de quem não guarda");
			}
		}
		assertEquals(Set.of(5, 9, 18, 27), usados, "as 4 telas em uso: o funil, o ejetor, o baú de 2 e o de 3 fileiras");
	}

	/** Nenhum de dois blocos guarda (os 11 de dois blocos não têm onde guardar; as camas são CAMA): o BlocoGuardadoDuplo segue sem uso. */
	@Test
	void nenhumDeDoisBlocosGuarda() {
		for (Mobilia m : Mobilia.values()) {
			assertFalse(m.duplo() && GuardaDaMobilia.temFicha(m), m + ": de dois blocos e guardado (o registro escolheria o BlocoGuardadoDuplo)");
		}
	}

	/** O papel dos guardados é o da pesquisa do loot (§4.6, PROPOSTA); o dos 4 novos, o da lista; os vasculháveis por papel e o lixo. */
	@Test
	void oPapelDeCadaUm() {
		Map<Mobilia, Papel> esperado = new EnumMap<>(Mobilia.class);
		for (Mobilia m : new Mobilia[] {Mobilia.GELADEIRA, Mobilia.ARMARIO_DE_COZINHA, Mobilia.GELADEIRA_DE_BEBIDAS, Mobilia.FREEZER_HORIZONTAL}) {
			esperado.put(m, Papel.COMIDA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.GUARDA_ROUPA, Mobilia.ARMARIO_DE_ACO, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.BAU_DE_PE_DE_CAMA,
				Mobilia.GUARDA_VOLUMES}) {
			esperado.put(m, Papel.ROUPA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.ARMARIO_DE_ARMAS, Mobilia.COFRE_ARROMBADO, Mobilia.ARMARIO_DE_PROVAS}) {
			esperado.put(m, Papel.ARMA);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.GAVETEIRO, Mobilia.CRIADO_MUDO, Mobilia.ARQUIVO_DE_ACO, Mobilia.BAU_DE_BRINQUEDOS,
				Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.TAMBOR, Mobilia.CARRINHO_DE_FERRAMENTAS, Mobilia.ESTANTE_DE_LIVROS}) {
			esperado.put(m, Papel.GERAL);
		}
		for (Mobilia m : new Mobilia[] {Mobilia.ARMARIO_DE_REMEDIOS, Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.GELADEIRA_DE_VACINAS}) {
			esperado.put(m, Papel.REMEDIO);
		}
		assertEquals(23, esperado.size(), "os 23 guardados");
		Map<Papel, Integer> vasculham = new EnumMap<>(Papel.class);
		int doLixo = 0;
		for (Mobilia m : Mobilia.values()) {
			if (GuardaDaMobilia.temFicha(m)) {
				assertEquals(esperado.get(m), GuardaDaMobilia.papel(m), m + ": o papel do guardado");
			} else if (GuardaDaMobilia.jeito(m) == Jeito.VASCULHAR) {
				if (GuardaDaMobilia.doLixo(m)) {
					doLixo++;
				} else {
					vasculham.merge(GuardaDaMobilia.papel(m), 1, Integer::sum);
				}
			} else {
				assertEquals(Papel.GERAL, GuardaDaMobilia.papel(m), m + ": o papel de quem não guarda é o GERAL");
				assertFalse(GuardaDaMobilia.doLixo(m), m + ": do lixo sem vasculhar");
			}
		}
		assertEquals(Map.of(Papel.COMIDA, 14, Papel.ROUPA, 18, Papel.GERAL, 26, Papel.REMEDIO, 7), vasculham, "os vasculháveis por papel");
		assertEquals(10, doLixo, "os vasculháveis do lixo");
	}

	/**
	 * O VAZIO PELO DESENHO: o aberto, o tombado e o quebrado em todos; as variantes vazias existem no móvel e só nos que guardam; e todo móvel
	 * que guarda tem ao menos uma variante que guarda (um vasculhável sempre vazio seria um zero na medida: um defeito).
	 */
	@Test
	void oVazioPeloDesenho() {
		for (Mobilia m : Mobilia.values()) {
			for (int v = 0; v < m.variantes(); v++) {
				assertTrue(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.ABERTO, v), m + ": o aberto é o vazio");
				assertTrue(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.TOMBADO, v), m + ": o tombado é o vazio");
				assertTrue(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.QUEBRADO, v), m + ": o quebrado é o vazio");
				assertEquals(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.INTEIRO, v), GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.GASTO, v),
						m + ": o gasto guarda como o inteiro");
			}
			Set<Integer> vazias = GuardaDaMobilia.variantesVazias(m);
			for (int v : vazias) {
				assertTrue(v >= 0 && v < m.variantes(), m + ": a variante vazia " + v + " não existe (" + m.variantes() + ")");
			}
			Jeito j = GuardaDaMobilia.jeito(m);
			if (!vazias.isEmpty()) {
				assertTrue(j == Jeito.GUARDADO || j == Jeito.VASCULHAR, m + ": variantes vazias num móvel que não guarda");
			}
			if (j == Jeito.GUARDADO || j == Jeito.VASCULHAR) {
				assertTrue(vazias.size() < m.variantes(), m + ": nenhuma variante guarda (um zero na medida)");
			}
		}
	}

	/** A FORMA ABERTA: só nos vasculháveis de um bloco; a de partida guarda, a de chegada é vazia (senão o móvel soltaria de novo). */
	@Test
	void aFormaAbertaESempreVazia() {
		int pares = 0;
		for (Mobilia m : Mobilia.values()) {
			Map<Integer, Integer> abertas = new TreeMap<>(GuardaDaMobilia.formasAbertas(m));
			if (abertas.isEmpty()) {
				continue;
			}
			assertEquals(Jeito.VASCULHAR, GuardaDaMobilia.jeito(m), m + ": a forma aberta é do vasculhar");
			assertFalse(m.duplo(), m + ": o de dois blocos não troca de forma (as duas metades)");
			for (Map.Entry<Integer, Integer> e : abertas.entrySet()) {
				int de = e.getKey();
				int para = e.getValue();
				assertTrue(de < m.variantes() && para < m.variantes(), m + ": a variante " + de + "→" + para + " não existe");
				assertFalse(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.INTEIRO, de), m + ": a de partida " + de + " já é vazia");
				assertTrue(GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.INTEIRO, para), m + ": a aberta " + para + " guarda (soltaria de novo)");
				assertEquals(para, GuardaDaMobilia.varianteAberta(m, de), m.toString());
				pares++;
			}
		}
		assertEquals(30, pares, "os pares da forma aberta da lista");
		assertEquals(-1, GuardaDaMobilia.varianteAberta(Mobilia.MOCHILA, 1), "a mochila azul não tem a aberta: a marca no anexo");
		// o armarinho do espelho é o único vasculhável com o ABERTO desenhado (o UsoDaMobilia o abre pelo estado)
		Set<Mobilia> abremPeloEstado = EnumSet.noneOf(Mobilia.class);
		for (Mobilia m : Mobilia.values()) {
			if (GuardaDaMobilia.jeito(m) == Jeito.VASCULHAR && m.abre()) {
				abremPeloEstado.add(m);
			}
		}
		assertEquals(EnumSet.of(Mobilia.ESPELHO_DE_BANHEIRO), abremPeloEstado);
	}

	/** A tag devilsden_ruinas:vasculhaveis da decoração (o posto à mão nasce revirado; o censo da L0 conta) é a lista dos vasculháveis. */
	@Test
	void aTagDosVasculhaveisEALista() throws Exception {
		JsonObject tag;
		try (InputStream in = GuardaDaMobiliaTest.class.getResourceAsStream("/data/devilsden_ruinas/tags/blocks/vasculhaveis.json")) {
			assertTrue(in != null, "a tag dos vasculháveis não está nos recursos da decoração");
			tag = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
		assertFalse(tag.get("replace").getAsBoolean(), "a tag soma (as Ruínas e o Carros põem os deles)");
		Set<String> naTag = new HashSet<>();
		for (JsonElement e : tag.getAsJsonArray("values")) {
			assertTrue(naTag.add(e.getAsString()), "repetido na tag: " + e);
		}
		Set<String> esperado = new HashSet<>();
		for (Mobilia m : Mobilia.values()) {
			if (GuardaDaMobilia.jeito(m) == Jeito.VASCULHAR) {
				esperado.add(DevilsDenDecoracao.MOD_ID + ":" + m.id());
			}
		}
		assertEquals(esperado, naTag);
	}

	/** A tabela de cada vasculhável é um id da L0 (a tabela que falta é o vazio calado no jogo); os papéis têm o nome dos da TabelasDoLoot. */
	@Test
	void aTabelaDeCadaVasculhavelEDaLZero() {
		for (Papel p : Papel.values()) {
			assertEquals(p.name(), TabelasDoLoot.Papel.valueOf(p.name()).name());
		}
		for (Mobilia m : Mobilia.values()) {
			if (GuardaDaMobilia.jeito(m) != Jeito.VASCULHAR) {
				continue;
			}
			ResourceLocation t = UsoDaMobilia.tabela(m);
			assertTrue(TabelasDoLoot.todas().containsKey(t), m + ": a tabela " + t + " não é da L0");
			assertEquals(TabelasDoLoot.MENOR_DO_VASCULHAR, TabelasDoLoot.menor(t), m + ": " + t + " não é do vasculhar");
			if (GuardaDaMobilia.doLixo(m)) {
				assertEquals(TabelasDoLoot.LIXO, t, m.toString());
			} else {
				assertNotEquals(TabelasDoLoot.LIXO, t, m.toString());
			}
		}
	}

	/** A chance do vasculhar no padrão da Q37 (de 20 a 35%). */
	@Test
	void aChanceDoVasculharNoPadraoDaQ37() {
		assertTrue(GuardaDaMobilia.CHANCE_DO_VASCULHAR >= 0.20 && GuardaDaMobilia.CHANCE_DO_VASCULHAR <= 0.35, "a chance fora da faixa da Q37");
	}

	/** A guarda recusa os lugares errados: o GUARDADO só com a tela do jogo (5, 9 e as fileiras de 9 até 54), os outros 0. */
	@Test
	void aGuardaRecusaOsLugaresErrados() {
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 0, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 10, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 1, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.GUARDADO, 55, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.NADA, 27, Papel.GERAL));
		assertThrows(IllegalArgumentException.class, () -> new Guarda(Jeito.VASCULHAR, 9, Papel.COMIDA));
		assertThrows(NullPointerException.class, () -> new Guarda(null, 0, Papel.GERAL));
		for (int lugares : new int[] {5, 9, 18, 27, 36, 45, 54}) {
			assertTrue(new Guarda(Jeito.GUARDADO, lugares, Papel.COMIDA).temFicha());
		}
		assertFalse(new Guarda(Jeito.CAMA, 0, Papel.GERAL).temFicha());
		assertFalse(new Guarda(Jeito.VASCULHAR, 0, Papel.GERAL).temFicha());
	}
}
