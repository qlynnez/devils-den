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
 * NADA FLUTUANDO NA 4S (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; a frente 4S, 12/11/2026): no
 * MODELO (o JSON que o jogo lê, cada variante, o gasto e o tombado; o giro de cada elemento), cada peça da 4S encosta de verdade no que a
 * segura, sem ar no meio, e nenhum pedaço fica solto (a conta do Presos3DTest: os voxels de 1/4 de px que se tocam, cada pedaço com um voxel
 * num apoio). Os apoios: o CHÃO (y = 0) dos do chão; a PAREDE de trás (z = 16) dos de parede (o espelho, o abrigo, o porta-prontuários, o
 * negatoscópio: o bloco de cima do piso) e do corrimão (colado na parede, sem tocar o chão); a régua toca os dois. As variantes do chão dos
 * de parede (o porta-prontuários caído, o filme caído) e os tombados, no chão. Os blocos novos da 4S (os de dois blocos, cada parte) e as
 * variantes novas dos de hoje (a grade e a porta da cela, a mesa com a máquina de escrever, a cadeira de rodas dobrada, a cama de UTI, o
 * soro com as bombas, o carrinho com o desfibrilador).
 */
class Presos4STest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");

	/** Os blocos novos da 4S (o bloco dela no fim do Mobilia). */
	static final List<Mobilia> NOVOS = List.of(Mobilia.ARMARIO_DE_PROVAS, Mobilia.ESPELHO_FALSO, Mobilia.REGUA_DE_ALTURA, Mobilia.TRIPE_DE_CAMERA,
			Mobilia.MAQUINA_DE_COSTURA, Mobilia.BANDEJA_DA_CELA, Mobilia.SUPORTE_DE_EPR, Mobilia.ABRIGO_DE_MANGUEIRA, Mobilia.MANGUEIRA_ESTENDIDA,
			Mobilia.CADEIRA_DE_PRESSAO, Mobilia.GELADEIRA_DE_VACINAS, Mobilia.EXPOSITOR_GIRATORIO, Mobilia.CORRIMAO_DE_PAREDE,
			Mobilia.PORTA_PRONTUARIOS, Mobilia.CARRO_DE_MEDICACAO, Mobilia.RESPIRADOR, Mobilia.CARRINHO_DE_CURATIVO, Mobilia.NEGATOSCOPIO,
			Mobilia.APARELHO_DE_RAIO_X, Mobilia.CADEIRA_DE_COLETA, Mobilia.CARRO_DE_ANESTESIA, Mobilia.LAVABO_CIRURGICO, Mobilia.LAVADORA_INDUSTRIAL,
			Mobilia.CAMARA_FRIA_DE_GAVETAS, Mobilia.BALANCA_ANTROPOMETRICA, Mobilia.CADEIRA_DE_DENTISTA, Mobilia.LIXEIRA_DE_PEDAL);
	/** Os de hoje com as variantes novas da 4S (só as novas: da primeira dela em diante). */
	static final Map<Mobilia, Integer> DE_HOJE = Map.of(Mobilia.GRADE_DE_CELA, 1, Mobilia.PORTA_DE_CELA, 1, Mobilia.MESA_DE_ESCRITORIO, 7,
			Mobilia.CADEIRA_DE_RODAS, 1, Mobilia.CAMA_HOSPITALAR, 1, Mobilia.SUPORTE_DE_SORO, 1, Mobilia.CARRINHO_DE_EMERGENCIA, 1);

	/** Os apoios do desenho da variante (o que o desenho promete; o lugar dele no mundo é o Frente4STest). */
	static List<Presos3ITest.Plano> apoios(Mobilia m, int v) {
		if (m.naParede() && !m.noChaoNaVariante(v) || m == Mobilia.CORRIMAO_DE_PAREDE) {
			return List.of(Presos3ITest.PAREDE);
		}
		if (m == Mobilia.REGUA_DE_ALTURA) {
			return List.of(Presos3ITest.CHAO, Presos3ITest.PAREDE);
		}
		return List.of(Presos3ITest.CHAO);
	}

	/** Os nomes dos modelos da variante (o de dois blocos: as duas partes). */
	static List<String> nomes(Mobilia m, int v) {
		String sufixo = v == 0 ? "" : "_v" + v;
		if (m.duplo()) {
			return List.of(m.id() + "_cabeceira" + sufixo, m.id() + "_pes" + sufixo);
		}
		return List.of(m.id() + sufixo);
	}

	@Test
	void todaPecaDa4SEncostaNoQueASegura() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		int modelos = 0;
		List<int[]> mv = new ArrayList<>();
		for (Mobilia m : NOVOS) {
			for (int v = 0; v < m.variantes(); v++) {
				mv.add(new int[] {m.ordinal(), v});
			}
		}
		for (Map.Entry<Mobilia, Integer> e : DE_HOJE.entrySet()) {
			for (int v = e.getValue(); v < e.getKey().variantes(); v++) {
				mv.add(new int[] {e.getKey().ordinal(), v});
			}
		}
		for (int[] x : mv) {
			Mobilia m = Mobilia.values()[x[0]];
			for (String base : nomes(m, x[1])) {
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
		}
		System.out.printf(Locale.ROOT, "[medida] as peças da 4S no modelo: %d modelos, soltos %s%n", modelos, soltos);
		assertTrue(modelos >= 380, "poucos modelos: " + modelos);
		assertTrue(soltos.isEmpty(), "peças da 4S sem encostar no que as segura: " + soltos);
	}
}
