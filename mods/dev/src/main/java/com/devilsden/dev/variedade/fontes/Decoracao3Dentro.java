package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.decoracao.Aeroporto4A;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.decoracao.Guardados;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Interiores3D;
import com.devilsden.decoracao.InterioresDaEmergencia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Rua3I;
import com.devilsden.decoracao.Rua4A;
import com.devilsden.decoracao.Rua4D;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "decoracao3_dentro": os prédios mobiliados como no mundo (Interiores.mobiliado com os pós-passes das frentes, e o que o Mobiliar
 * põe junto: os guardados, a calçada da 3D e da 4A, o térreo da 4D, as manchas das baias da 2A, o macaco debaixo das asas da 4A), contados
 * por caminhada. Nasceu com a frente 1D (18/10/2026, o plano-onda1 §2.6: só os blocos da 1D); desde a AUTOAUDITORIA FINAL da decoração
 * parte 3 (13/11/2026), cobre os blocos novos das ondas 1 a 4 (Mobilia, do BUFFET ao fim do enum) em todos os prédios que o mundo mobília
 * (as plantas do Rodovias.plantasPerto: as vilas, as metrópoles, os aeroportos, os terminais, as estações, os presídios e as rodovias).
 * As famílias:
 * <ul>
 * <li>"comodo:AMBIENTE": os cômodos de 6 células ou mais com algum móvel (o denominador dos tetos: 20 a 60% dos cômodos do ambiente, até
 * 80% o que define o cômodo);</li>
 * <li>"MOBILIA@AMBIENTE": o bloco novo da parte 3 num desses cômodos, uma vez por cômodo;</li>
 * <li>"fora:MOBILIA@AMBIENTE": o bloco novo num ambiente fora da lista dele (o Interiores.ONDE_DA_PARTE_3: o limite é 0), em qualquer cômodo;</li>
 * <li>"mesma:GRUPO@AMBIENTE": duas peças que dizem a mesma coisa no mesmo cômodo (os grupos do MESMA_COISA; a complementaridade);</li>
 * <li>"arranjo:AMBIENTE": o arranjo inteiro do cômodo com bloco novo e 4 móveis ou mais (a assinatura: cada móvel com o lugar no cômodo, o
 * rumo e a variante): o mesmo arranjo duas vezes na caminhada é a repetição;</li>
 * <li>as cenas, uma por prédio que a tem (o nome do Interiores.Cena em minúsculas; a sala saqueada fica na decoracao2) e o bota-fora da
 * calçada da 3I ("bota_fora_da_calcada", o Rua3I das casas e dos sobrados): o λ por caminhada, até 0,5 com a folga da amostra (o
 * Relatorio.comFolga: 0,774 nas 60 caminhadas; o bota-fora também na catraca do medido);</li>
 * <li>"calcada:MOBILIA": o bloco novo fora dos cômodos (a calçada da frente), sem denominador.</li>
 * </ul>
 * O lugar de cada coisa do cômodo: a primeira célula dele (com o andar no centésimo: dois cômodos nunca se confundem).
 */
public final class Decoracao3Dentro implements Fonte {
	/** Os blocos novos da decoração parte 3: do BUFFET (o 1º da onda 1) ao último do enum (a 4D). */
	public static final Set<Mobilia> DA_PARTE_3 = EnumSet.range(Mobilia.BUFFET, Mobilia.values()[Mobilia.values().length - 1]);

	/**
	 * AS PEÇAS QUE DIZEM A MESMA COISA (a complementaridade do pedido da autoauditoria: "duas peças que dizem a mesma coisa não podem cair juntas
	 * no mesmo cômodo"): cada grupo é uma história contada duas vezes com blocos diferentes. O nome do grupo e os blocos.
	 */
	public static final Map<String, Set<Mobilia>> MESMA_COISA = mesmaCoisa();

	private static Map<String, Set<Mobilia>> mesmaCoisa() {
		Map<String, Set<Mobilia>> m = new TreeMap<>();
		// a mercadoria no chão: os produtos do saque do mercado (1D) e os remédios da farmácia saqueada (2S)
		m.put("produtos_no_chao", EnumSet.of(Mobilia.PRODUTOS_NO_CHAO, Mobilia.REMEDIOS_ESPALHADOS));
		// (fora dos grupos, a 1ª medida cheia, 13/11/2026: o arquivo revirado da parte 2 e as caixas de arquivo da 4D são móveis diferentes do
		// mesmo escritório, o arquivo de aço e as caixas de papelão, e não a mesma peça contada duas vezes; as cédulas da 3D e o cofre arrombado
		// da 4D contam o mesmo saque, de dois lados: o cofre forçado e o dinheiro que caiu dele)
		// a lixeira do cômodo: a de pedal (4S) e a seletiva (4A)
		m.put("lixeira", EnumSet.of(Mobilia.LIXEIRA_DE_PEDAL, Mobilia.LIXEIRA_DE_COLETA_SELETIVA));
		// os cacos no chão: os de vidro (a variação) e os de louça (4D)
		m.put("cacos", EnumSet.of(Mobilia.CACOS_DE_VIDRO, Mobilia.CACOS_DE_LOUCA));
		// a TV: a de tubo de sempre e a do suporte (1D)
		m.put("tv", EnumSet.of(Mobilia.TV_DE_TUBO, Mobilia.TV_NO_SUPORTE));
		// a balança: a antropométrica da saúde (4S) e a decimal da estação (4D)
		m.put("balanca", EnumSet.of(Mobilia.BALANCA_ANTROPOMETRICA, Mobilia.BALANCA_DECIMAL));
		return m;
	}

	/** O bota-fora da 3I nas casas e nos sobrados (as coisas do Rua3I.botaFora: a mudança, a reforma, a limpeza de casa). */
	static final Set<Mobilia> DO_BOTA_FORA = EnumSet.of(Mobilia.COLCHAO_NO_CHAO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.SOFA, Mobilia.CADEIRA_DE_MADEIRA,
			Mobilia.SACOS_DE_LIXO, Mobilia.ENTULHO_SOLTO, Mobilia.PRIVADA, Mobilia.PIA_DE_BANHEIRO, Mobilia.VASO_DE_PLANTA_SECA, Mobilia.TV_DE_TUBO,
			Mobilia.TAPETE_SUJO, Mobilia.POLTRONA);

	@Override
	public String nome() {
		return "decoracao3_dentro";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (Planta pl : r.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : pl.predios()) {
				if (p.x0() < x0 || p.x0() > x1 || p.z0() < z0 || p.z0() > z1) {
					continue;
				}
				// o bota-fora da calçada (a 3I), pelo que o Rua3I põe (o mesmo do mundo)
				if (p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) {
					for (Rua3I.Item it : Rua3I.doPredio(r, pl, p)) {
						if (DO_BOTA_FORA.contains(it.mobilia())) {
							l.add(new Coisa("bota_fora_da_calcada", (p.x0() + p.x1()) / 2.0, (p.z0() + p.z1()) / 2.0, p.tipo().name(), p.semente()));
							break;
						}
					}
				}
				if (Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM) {
					continue;
				}
				predio(r, pl, p, l);
			}
		}
		return l;
	}

	/** As coisas de um prédio mobiliado. */
	static void predio(Rodovias r, Planta pl, Predio p, List<Coisa> l) {
		Volume v = r.volume(p, pl.explosoes());
		List<Comodo> comodos = Interiores.comodos(p, v);
		Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
		// tudo o que o Mobiliar põe por este prédio: os móveis, os guardados novos, a calçada da 3D e da 4A, o térreo da 4D, as manchas das
		// baias da 2A e o macaco debaixo das asas da 4A
		List<Interiores.Movel> todos = new ArrayList<>(mob.moveis());
		for (Guardados.Guardado g : Guardados.doPredio(p, v)) {
			todos.add(new Interiores.Movel(g.x(), g.y(), g.z(), g.mobilia(), g.rumo(), g.estado(), false, g.variante()));
		}
		List<Interiores.Movel> da3D = Interiores3D.daCalcada(r, pl, p, mob);
		todos.addAll(da3D);
		todos.addAll(Rua4A.daCalcada(r, pl, p, da3D));
		todos.addAll(Rua4D.noTerreo(r, pl, p, mob));
		todos.addAll(InterioresDaEmergencia.manchasNasBaias(r, pl, p));
		if (pl instanceof PlantaDoAeroporto aeroporto && p.tipo() == Predio.Tipo.HANGAR) {
			todos.addAll(Aeroporto4A.debaixoDasAsas(r, aeroporto, p));
		}
		List<List<Interiores.Movel>> doComodo = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			doComodo.add(new ArrayList<>());
		}
		for (Interiores.Movel m : todos) {
			int ly = m.y() - p.piso();
			int k = comodoDe(comodos, m.x() - p.x0(), ly, m.z() - p.z0());
			if (k >= 0) {
				doComodo.get(k).add(m);
			} else if (DA_PARTE_3.contains(m.mobilia())) {
				l.add(new Coisa("calcada:" + m.mobilia(), m.x() + 0.5, m.z() + 0.5, m.mobilia() + ":v" + m.variante(),
						Povoados.mistura(m.mobilia().ordinal() * 31L + m.variante() * 7L + m.rumo())));
			}
		}
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			Ambiente a = k < mob.ambientes().size() ? mob.ambientes().get(k) : Ambiente.NENHUM;
			List<Interiores.Movel> ms = doComodo.get(k);
			double cx = p.x0() + c.celulas[0] % c.largura + 0.5 + 0.01 * c.y;
			double cz = p.z0() + c.celulas[0] / c.largura + 0.5;
			Set<Mobilia> presentes = EnumSet.noneOf(Mobilia.class);
			Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
			for (Interiores.Movel m : ms) {
				presentes.add(m.mobilia());
				if (DA_PARTE_3.contains(m.mobilia())) {
					novos.add(m.mobilia());
				}
			}
			long sem = p.semente() * 31 + k;
			for (Mobilia m : novos) {
				Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(m);
				if (onde == null || !onde.contains(a)) {
					l.add(new Coisa("fora:" + m + "@" + a, cx, cz, a.name(), sem));
				}
			}
			for (Map.Entry<String, Set<Mobilia>> g : MESMA_COISA.entrySet()) {
				int n = 0;
				for (Mobilia m : g.getValue()) {
					n += presentes.contains(m) ? 1 : 0;
				}
				if (n >= 2) {
					l.add(new Coisa("mesma:" + g.getKey() + "@" + a, cx, cz, a.name(), sem));
				}
			}
			// o teto caído da 1D e o forro caído da 4D no mesmo cômodo: o teto que caiu contado duas vezes
			if (k == mob.comodoDaCena() && mob.cena() == Interiores.Cena.TETO_CAIDO && presentes.contains(Mobilia.FORRO_CAIDO)) {
				l.add(new Coisa("mesma:teto_caido@" + a, cx, cz, a.name(), sem));
			}
			// o denominador: todo cômodo de 6 células ou mais com o ambiente (com ou sem móvel: o coreto e a laje vazios também são o lugar da
			// ficha; a 1ª medida cheia contava só os com móvel, e a fração do item que mobília sozinho o cômodo saía cheia)
			if (c.tamanho() < 6 || a == Ambiente.NENHUM) {
				continue;
			}
			l.add(new Coisa("comodo:" + a, cx, cz, a.name(), sem));
			for (Mobilia m : novos) {
				l.add(new Coisa(m + "@" + a, cx, cz, a.name(), sem));
			}
			if (!novos.isEmpty() && ms.size() >= 4) {
				l.add(new Coisa("arranjo:" + a, cx, cz, a.name(), arranjo(c, p, ms)));
			}
		}
		// a garagem embutida da 4R (a presença de verdade: o Obras4R.garagem, com o Volume; o lugar, a casa)
		if (p.tipo() == Predio.Tipo.CASA) {
			double mx = (p.x0() + p.x1()) / 2.0;
			double mz = (p.z0() + p.z1()) / 2.0;
			l.add(new Coisa("lugar:casa", mx, mz, "casa", p.semente()));
			com.devilsden.ruinas.cidade.Obras4R.Garagem g = com.devilsden.ruinas.cidade.Obras4R.garagem(p, v);
			if (g != null) {
				l.add(new Coisa("garagem", mx, mz, "garagem_" + g.estado(), p.semente()));
			}
		}
		if (mob.cena() != null && mob.cena() != Interiores.Cena.SALA_SAQUEADA) {
			l.add(new Coisa(mob.cena().name().toLowerCase(Locale.ROOT), (p.x0() + p.x1()) / 2.0, (p.z0() + p.z1()) / 2.0, p.tipo().name(), p.semente()));
		}
	}

	/** O cômodo (o índice) da célula do prédio no andar ly, ou -1. */
	static int comodoDe(List<Comodo> comodos, int lx, int ly, int lz) {
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.y == ly && c.contem(lx, lz)) {
				return k;
			}
		}
		return -1;
	}

	/** A assinatura do arranjo inteiro do cômodo: cada móvel com o lugar no cômodo (o canto de menor x e z), o rumo, a variante e o estado. */
	static long arranjo(Comodo c, Predio p, List<Interiores.Movel> ms) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		for (int i : c.celulas) {
			x0 = Math.min(x0, i % c.largura);
			z0 = Math.min(z0, i / c.largura);
		}
		List<String> s = new ArrayList<>();
		for (Interiores.Movel m : ms) {
			s.add(m.mobilia() + "@" + (m.x() - p.x0() - x0) + "," + (m.z() - p.z0() - z0) + "," + m.rumo() + "," + m.variante() + "," + m.estado());
		}
		java.util.Collections.sort(s);
		return Povoados.mistura(s.toString().hashCode() * 31L + s.size());
	}
}
