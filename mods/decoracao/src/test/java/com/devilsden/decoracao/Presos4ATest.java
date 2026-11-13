package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

/**
 * NADA FLUTUANDO NA 4A (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; a frente 4A, 10/11/2026): no
 * MODELO (o JSON que o jogo lê, cada variante, o gasto e o tombado; o giro de cada elemento), cada peça da 4A encosta de verdade no que a
 * segura, sem ar no meio e sem passar dele, e nenhum pedaço fica solto (a conta do Presos3DTest: os voxels de 1/4 de px que se tocam, cada
 * pedaço com um voxel num apoio). Os apoios: o CHÃO (y = 0) dos do chão; a PAREDE de trás (z = 16) da lixeira de inox presa na parede (as
 * variantes 7 a 9) e do macaco dobrado encostado (a 2, também no chão). Os blocos novos da 4A e as variantes novas dos de hoje (o armário de
 * aço do soldado, a caixa despachada, o baú de madeira crua, o armário do vestiário).
 */
class Presos4ATest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");

	/** Os blocos novos da 4A (o bloco dela no fim do Mobilia). */
	static final List<Mobilia> NOVOS = List.of(Mobilia.CALDEIRAO_BASCULANTE, Mobilia.PLATAFORMA_DE_MANUTENCAO, Mobilia.CONSOLE_DE_RADAR,
			Mobilia.ESTEIRA_ROLANTE_PLANA, Mobilia.MAQUINA_DE_EMBALAR_MALAS, Mobilia.GUARDA_VOLUMES, Mobilia.TORRE_DE_PERFUMES,
			Mobilia.EXPOSITOR_DE_REVISTAS, Mobilia.CABINE_DE_IMIGRACAO, Mobilia.MACACO_DE_AVIAO, Mobilia.MEDIDOR_DE_BAGAGEM, Mobilia.MOCHILA,
			Mobilia.REATOR_DE_AGITACAO, Mobilia.ENSACADEIRA, Mobilia.BANCO_DE_BATERIAS, Mobilia.BANCO_DE_VESTIARIO, Mobilia.MIUDOS_DOS_SILOS,
			Mobilia.LIXEIRA_DE_COLETA_SELETIVA);
	/** Os de hoje com as variantes novas da 4A (só as novas: da 1 em diante). */
	static final List<Mobilia> DE_HOJE = List.of(Mobilia.ARMARIO_DE_ACO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.BAU_DE_PE_DE_CAMA,
			Mobilia.ARMARIO_DE_BOMBEIRO);

	/** Os apoios do desenho da variante (o que o desenho promete; o lugar dele no mundo é o Frente4ATest). */
	static List<Presos3ITest.Plano> apoios(Mobilia m, int v) {
		if (m == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && v >= 7 && v <= 9) {
			return List.of(Presos3ITest.PAREDE);
		}
		if (m == Mobilia.MACACO_DE_AVIAO && v == 2) {
			return List.of(Presos3ITest.CHAO, Presos3ITest.PAREDE);
		}
		return List.of(Presos3ITest.CHAO);
	}

	@Test
	void todaPecaDa4AEncostaNoQueASegura() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		int modelos = 0;
		List<int[]> mv = new ArrayList<>();
		for (Mobilia m : NOVOS) {
			for (int v = 0; v < m.variantes(); v++) {
				mv.add(new int[] {m.ordinal(), v});
			}
		}
		for (Mobilia m : DE_HOJE) {
			for (int v = 1; v < m.variantes(); v++) {
				mv.add(new int[] {m.ordinal(), v});
			}
		}
		for (int[] x : mv) {
			Mobilia m = Mobilia.values()[x[0]];
			String base = PenduradosPresosTest.modelo(m, x[1]);
			for (String n : List.of(base, base + "_gasto", base + "_tombado")) {
				if (!Files.exists(MODELOS.resolve(n + ".json"))) {
					continue;
				}
				// o tombado está sempre no chão
				List<Presos3ITest.Plano> planos = n.endsWith("_tombado") ? List.of(Presos3ITest.CHAO) : apoios(m, x[1]);
				String r = Presos3DTest.preso(PenduradosPresosTest.elementos(n), planos, n.endsWith("_tombado"));
				modelos++;
				if (!r.isEmpty()) {
					soltos.put(n, r);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as peças da 4A no modelo: %d modelos, soltos %s%n", modelos, soltos);
		assertTrue(modelos >= 300, "poucos modelos: " + modelos);
		assertTrue(soltos.isEmpty(), "peças da 4A sem encostar no que as segura: " + soltos);
	}
}
