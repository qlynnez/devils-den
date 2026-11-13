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
 * NADA FLUTUANDO NA 4D (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; a frente 4D, 13/11/2026): no MODELO
 * (o JSON que o jogo lê, cada variante, o gasto e o tombado; o giro de cada elemento), cada peça da 4D encosta de verdade no que a segura, sem
 * ar no meio, e nenhum pedaço fica solto (a conta do Presos3DTest: os voxels de 1/4 de px que se tocam, cada pedaço com um voxel num apoio).
 * Os apoios: o CHÃO (y = 0) dos do chão; a PAREDE de trás (z = 16) dos de parede (o trilho de ganchos, a fuligem do velário: o bloco de cima
 * do piso); o TETO (y = 16 do bloco debaixo do teto) dos pendurados (a coifa, a placa do forro); a VERGA da janela (y = 32) da persiana (a
 * caída também no chão); o pneu pintado meio ENTERRADO (o modelo atravessa o chão: o y 0 fica dentro dele). As variantes do chão dos de
 * parede (os ganchos caídos) e os tombados, no chão. Os blocos novos da 4D (os de dois blocos, cada parte) e as variantes novas dos de hoje
 * (o carrinho de compras, o balcão, a latinha).
 */
class Presos4DTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");

	/** Os blocos novos da 4D (o bloco dela no fim do Mobilia). */
	static final List<Mobilia> NOVOS = List.of(Mobilia.TRILHO_DE_GANCHOS, Mobilia.EXPOSITOR_DE_PAES, Mobilia.CARRINHO_DE_ASSADEIRAS,
			Mobilia.LATAS_DE_TINTA, Mobilia.BANCADA_DE_INOX, Mobilia.COIFA, Mobilia.MOENDA_DE_CANA, Mobilia.ROUPAS_NO_CHAO, Mobilia.PERSIANA,
			Mobilia.CAIXAS_DE_ARQUIVO, Mobilia.COFRE_ARROMBADO, Mobilia.FORRO_CAIDO, Mobilia.FORRO_PENDURADO, Mobilia.COMPUTADOR_NO_CHAO,
			Mobilia.GAVETA_NO_CHAO, Mobilia.CACOS_DE_LOUCA, Mobilia.MESA_DE_PINGUE_PONGUE, Mobilia.CONFESSIONARIO, Mobilia.VELARIO,
			Mobilia.FULIGEM_NA_PAREDE, Mobilia.PNEU_PINTADO, Mobilia.BALANCA_DECIMAL, Mobilia.SKATE);
	/** Os de hoje com as variantes novas da 4D (só as novas: da primeira dela em diante). */
	static final Map<Mobilia, Integer> DE_HOJE = Map.of(Mobilia.CARRINHO_DE_COMPRAS, 1, Mobilia.BALCAO, 4, Mobilia.LATINHA, 6);

	static final Presos3ITest.Plano TETO = new Presos3ITest.Plano("o teto", 1, 16, true);
	static final Presos3ITest.Plano VERGA = new Presos3ITest.Plano("a verga da janela", 1, 32, true);

	/** Os apoios do desenho da variante (o que o desenho promete; o lugar dele no mundo é o Frente4DTest). */
	static List<Presos3ITest.Plano> apoios(Mobilia m, int v, double fundo) {
		if (m.naParede() && !m.noChaoNaVariante(v)) {
			return List.of(Presos3ITest.PAREDE);
		}
		if (m.noTeto()) {
			return List.of(TETO);
		}
		if (m == Mobilia.PERSIANA) {
			return v == 3 ? List.of(VERGA, Presos3ITest.CHAO) : List.of(VERGA);
		}
		if (m == Mobilia.PNEU_PINTADO && v < 12) {
			// o pneu meio enterrado: o fundo dele (dentro do chão) é o apoio; o Frente4DTest confere que ele atravessa o y 0
			return List.of(new Presos3ITest.Plano("o chão do pneu enterrado", 1, fundo, false));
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
	void todaPecaDa4DEncostaNoQueASegura() throws IOException {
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
		List<String> enterrados = new ArrayList<>();
		for (int[] x : mv) {
			Mobilia m = Mobilia.values()[x[0]];
			for (String base : nomes(m, x[1])) {
				for (String n : List.of(base, base + "_gasto", base + "_tombado")) {
					if (!Files.exists(MODELOS.resolve(n + ".json"))) {
						continue;
					}
					List<PenduradosPresosTest.Elemento> els = PenduradosPresosTest.elementos(n);
					double fundo = Double.MAX_VALUE;
					double topo = -Double.MAX_VALUE;
					for (PenduradosPresosTest.Elemento e : els) {
						for (double[] p : Presos3ITest.cantos(e)) {
							fundo = Math.min(fundo, p[1]);
							topo = Math.max(topo, p[1]);
						}
					}
					if (m == Mobilia.PNEU_PINTADO && x[1] < 12 && !n.endsWith("_tombado")) {
						// o pneu de pé fica meio enterrado: o fundo abaixo do chão e o alto acima (nem enterrado inteiro, nem no ar)
						if (!(fundo < -1 && topo > 4)) {
							enterrados.add(n + " (" + fundo + " a " + topo + ")");
						}
					}
					// o tombado está sempre no chão
					List<Presos3ITest.Plano> planos = n.endsWith("_tombado") ? List.of(Presos3ITest.CHAO) : apoios(m, x[1], fundo);
					String r = Presos3DTest.preso(els, planos, n.endsWith("_tombado"));
					modelos++;
					if (!r.isEmpty()) {
						soltos.put(n, r);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as peças da 4D no modelo: %d modelos, soltos %s%n", modelos, soltos);
		assertTrue(modelos >= 300, "poucos modelos: " + modelos);
		assertTrue(enterrados.isEmpty(), "o pneu pintado que não fica meio enterrado: " + enterrados);
		assertTrue(soltos.isEmpty(), "peças da 4D sem encostar no que as segura: " + soltos);
	}
}
