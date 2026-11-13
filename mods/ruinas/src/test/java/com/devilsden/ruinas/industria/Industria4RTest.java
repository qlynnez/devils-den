package com.devilsden.ruinas.industria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;

/**
 * A FRENTE 4R NOS LOTES DA INDÚSTRIA (a decoração parte 3, a onda 4, 10/11/2026): o tombador nos silos de grãos (deitado, erguido, torto; a
 * grelha e o fosso aberto; o contrato tombador), o barrilete de válvulas na química (fechada, aberta, sem o volante, o volante no chão, a de
 * canto) e os fardos no armazém, com o mínimo de cada um; e a prova do limite (◆ o tombador): na regra de antes, nada; com a 4R, só mudam o
 * chão e o alto do retângulo do tombador e as células dos materiais da 4R (e o tubo das pontas do barrilete). Nenhuma checagem é de tempo.
 */
class Industria4RTest {
	static final Set<Material> DA_4R = Set.of(Material.TOMBADOR, Material.TOMBADOR_INCLINADO, Material.VALVULA, Material.FARDO_PRENSADO,
			Material.FARDO_ESTRAGADO);
	static final int[][] MEDIDAS = {{64, 64}, {72, 76}, {80, 84}, {70, 70}};

	static Desenhos.Lote lote(TipoDePlanta t, int k) {
		int[] m = MEDIDAS[k % MEDIDAS.length];
		return Desenhos.planta(t, m[0], m[1], 31000L * (t.ordinal() + 1) + k * 7919L, 0.3 + (k % 6) * 0.12);
	}

	static void contar(Obra.Pronta o, Map<String, Integer> conta) {
		for (int v = 0; v < o.lv(); v++) {
			for (int u = 0; u < o.lu(); u++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i + 1 < c.length; i += 2) {
					int codigo = c[i + 1] & 0xFFFF;
					Material m = Obra.material(codigo);
					if (DA_4R.contains(m)) {
						conta.merge(m.name() + " " + (m == Material.TOMBADOR_INCLINADO ? "" : String.valueOf(Obra.extra(codigo) & 7)), 1, Integer::sum);
					}
				}
			}
		}
	}

	@Test
	void oTombadorOBarrileteEOsFardos() {
		Map<String, Integer> conta = new TreeMap<>();
		Map<String, Integer> marcos = new TreeMap<>();
		int graos = 0;
		for (TipoDePlanta t : List.of(TipoDePlanta.SILOS, TipoDePlanta.QUIMICA, TipoDePlanta.ARMAZEM)) {
			for (int k = 0; k < (t == TipoDePlanta.SILOS ? 360 : 80); k++) {
				Desenhos.Lote l = lote(t, k);
				contar(l.obra(), conta);
				if (t == TipoDePlanta.SILOS && l.descricao().contains("grãos")) {
					graos++;
				}
				for (Desenhos.Marco m : l.marcos()) {
					if (m.nome().startsWith("tombador") || m.nome().startsWith("barrilete") || m.nome().equals("fardos")) {
						marcos.merge(m.nome(), 1, Integer::sum);
					}
				}
				Industria4R.Tombador tb = Industria4R.tombador(l);
				if (l.marcos().stream().anyMatch(m -> m.nome().equals("tombador_erguido"))) {
					assertNotNull(tb, "o contrato sem o tombador erguido do marco");
					assertEquals(Industria4R.EstadoDoTombador.ERGUIDO, tb.estado());
					assertEquals(22.5, tb.graus(), 1e-9);
				}
			}
		}
		System.out.println("[4R indústria] " + graos + " lotes de grãos; os marcos " + marcos + "; as células " + conta);
		for (String onde : List.of("tombador_deitado", "tombador_erguido", "tombador_torto", "tombador_com_grelha", "tombador_sem_grelha", "barrilete", "fardos")) {
			assertTrue(marcos.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
		for (String onde : List.of("VALVULA " + BlocosDa4R.VALVULA_FECHADA, "VALVULA " + BlocosDa4R.VALVULA_ABERTA, "VALVULA " + BlocosDa4R.VALVULA_SEM_VOLANTE,
				"VALVULA " + BlocosDa4R.VALVULA_DE_CANTO, "VALVULA " + BlocosDa4R.VOLANTE_NO_CHAO, "TOMBADOR_INCLINADO ", "TOMBADOR " + BlocosDa4R.TOMBADOR_CILINDRO,
				"TOMBADOR " + BlocosDa4R.TOMBADOR_MURETA)) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhuma célula: " + onde);
		}
		int tombadores = marcos.getOrDefault("tombador_deitado", 0) + marcos.getOrDefault("tombador_erguido", 0) + marcos.getOrDefault("tombador_torto", 0);
		double fracao = tombadores / (double) Math.max(1, graos);
		assertTrue(fracao > 0.2 && fracao <= 0.6, "o tombador em " + fracao + " dos lotes de grãos");
	}

	@Test
	void soOTombadorEAsPecasDa4RMudamOsLotes() {
		int mudaram = 0;
		for (TipoDePlanta t : List.of(TipoDePlanta.SILOS, TipoDePlanta.QUIMICA, TipoDePlanta.ARMAZEM, TipoDePlanta.METALURGICA)) {
			for (int k = 0; k < 40; k++) {
				int kk = k;
				Desenhos.Lote antes = RegraDa4R.naRegraDeAntes(() -> lote(t, kk));
				Desenhos.Lote depois = lote(t, k);
				Obra.Pronta a = antes.obra();
				Obra.Pronta b = depois.obra();
				Map<String, Integer> c = new TreeMap<>();
				contar(a, c);
				assertTrue(c.isEmpty(), "uma peça da 4R na regra de antes: " + c);
				Industria4R.Tombador tb = Industria4R.tombador(depois);
				for (int v = 0; v < a.lv(); v++) {
					for (int u = 0; u < a.lu(); u++) {
						for (int y = 0; y < Math.max(a.la(), b.la()); y++) {
							Material ma = a.em(u, y, v);
							Material mb = b.em(u, y, v);
							if (ma == mb) {
								continue;
							}
							boolean noTombador = tb != null && u >= tb.u0() - 1 && u <= tb.u0() + Industria4R.LARGURA_DO_TOMBADOR
									&& (tb.sentido() > 0 ? v >= tb.v0() - Industria4R.FOSSO && v < tb.v0() + Industria4R.COMPRIMENTO_DO_TOMBADOR
											: v <= tb.v0() + Industria4R.FOSSO && v > tb.v0() - Industria4R.COMPRIMENTO_DO_TOMBADOR);
							boolean daPeca = ma == Material.NADA && (DA_4R.contains(mb) || mb == Material.TUBO);
							assertTrue(noTombador || daPeca, "mudou fora da 4R: " + t + " " + k + " (" + u + ", " + y + ", " + v + "): " + ma + " -> " + mb);
							mudaram++;
						}
					}
				}
				assertEquals(antes.veiculos(), depois.veiculos(), "os veículos do lote mudaram");
			}
		}
		assertTrue(mudaram > 0);
		System.out.println("[4R indústria] o limite: " + mudaram + " células mudaram, todas da 4R");
	}
}
