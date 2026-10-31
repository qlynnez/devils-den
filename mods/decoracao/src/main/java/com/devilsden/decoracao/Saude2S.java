package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.PlantaDaBase;

/**
 * AS BUSCAS DA FRENTE 2S (a decoração parte 3, a onda 2, 30/10/2026), sem o jogo: cada COISA da 2S perto de (px, pz), da mais perto para a
 * mais longe, numa caixa de 'busca' blocos (o /dd saude2s do dev e o Saude2SNasBuscasTest): os setores do hospital (o meio do cômodo), cada
 * peça nova (o lugar do móvel; as variantes que valem mostrar), as cenas da saúde, o socorro (a maca da mancha) e os interiores da base (o
 * beliche despencado, o baú, a partida às pressas e os três paióis). Conta pura, pelos prédios e pelas bases das plantas.
 */
public final class Saude2S {
	/** Um alvo: o lugar (o y do chão do cômodo, ou o do bloco do pendurado), o rumo da câmera (graus, o do jogo) e o texto do log. */
	public record Alvo(double x, double y, double z, float rumo, String texto) {
	}

	/** As coisas que se procuram (a ordem do roteiro). */
	public static final List<String> COISAS = List.of("triagem", "consultorio", "laboratorio", "farmacia_interna", "corredor", "centro_cirurgico", "uti",
			"maca_de_exame", "escadinha", "regua", "regua_pendurada", "cortina", "cortina_meio_aberta", "cortina_caida", "foco", "foco_caido",
			"mesa_cirurgica", "bancada", "capela", "carrinho", "placa", "remedios", "faixa", "farmacia_saqueada", "corredor_lotado", "socorro",
			"beliche_arrumado", "beliche_enrolado", "beliche_despencado", "bau", "bau_arrombado", "partida", "paiol_arrombado", "paiol_lacrado",
			"paiol_enterrado");

	private Saude2S() {
	}

	/** O rumo do jogo (graus) que olha a frente do móvel de rumo 'r' (0 norte, 1 leste, 2 sul, 3 oeste: a frente olha para lá). */
	static float graus(int r) {
		return ((r + 2) & 3) * 90f;
	}

	/** A coisa é da base (os beliches, os baús, a partida, os paióis)? O resto é do hospital (e da farmácia). */
	public static boolean eDaBase(String coisa) {
		return coisa.startsWith("beliche") || coisa.startsWith("bau") || coisa.equals("partida") || coisa.startsWith("paiol");
	}

	/** As coisas de 'coisa' na caixa de 'busca' em volta de (px, pz), da mais perto para a mais longe. */
	public static List<Alvo> achar(Rodovias rodovias, String coisa, int px, int pz, int busca) {
		List<Alvo> l = new ArrayList<>();
		if (eDaBase(coisa)) {
			daBase(rodovias, coisa, px - busca, pz - busca, px + busca, pz + busca, l);
		} else if (coisa.equals("socorro")) {
			for (Planta planta : rodovias.plantasPerto(px - busca, pz - busca, px + busca, pz + busca)) {
				for (Predio p : planta.predios()) {
					if (p.tipo() == Predio.Tipo.HOSPITAL) {
						// o socorro: a maca (75%) ou, sem ela, o cilindro (sempre)
						List<Interiores.Movel> s = InterioresDaSaude.socorroDoHospital(rodovias, planta, p);
						if (!s.isEmpty()) {
							Interiores.Movel m = s.get(0);
							l.add(new Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, graus(m.rumo()), String.format(Locale.ROOT, "o socorro (%s, %s) em (%d, %d, %d)",
									m.mobilia().id(), m.estado().name().toLowerCase(Locale.ROOT), m.x(), m.y(), m.z())));
						}
					}
				}
			}
		} else {
			doHospital(rodovias, coisa, px - busca, pz - busca, px + busca, pz + busca, l);
		}
		l.sort(Comparator.comparingDouble(a -> Math.hypot(a.x() - px, a.z() - pz)));
		// o mesmo lugar uma vez só (o socorro de um hospital em mais de um chunk)
		List<Alvo> sem = new ArrayList<>();
		for (Alvo a : l) {
			boolean visto = false;
			for (Alvo b : sem) {
				visto |= Math.abs(a.x() - b.x()) < 0.1 && Math.abs(a.z() - b.z()) < 0.1 && Math.abs(a.y() - b.y()) < 0.1;
			}
			if (!visto) {
				sem.add(a);
			}
		}
		return sem;
	}

	/** O ambiente do setor da coisa (o meio do cômodo), ou null. */
	static Ambiente setor(String coisa) {
		return switch (coisa) {
			case "triagem" -> Ambiente.TRIAGEM;
			case "consultorio" -> Ambiente.CONSULTORIO;
			case "laboratorio" -> Ambiente.LABORATORIO;
			case "farmacia_interna" -> Ambiente.FARMACIA_INTERNA;
			case "corredor" -> Ambiente.CORREDOR_DO_HOSPITAL;
			case "centro_cirurgico" -> Ambiente.CENTRO_CIRURGICO;
			case "uti" -> Ambiente.UTI;
			default -> null;
		};
	}

	/** A peça da coisa (o móvel e a variante que conta), ou null. */
	static Predicate<Interiores.Movel> peca(String coisa) {
		return switch (coisa) {
			case "maca_de_exame" -> m -> m.mobilia() == Mobilia.MACA_DE_EXAME && m.variante() < 4;
			case "escadinha" -> m -> m.mobilia() == Mobilia.MACA_DE_EXAME && m.variante() >= 4;
			case "regua" -> m -> m.mobilia() == Mobilia.REGUA_DE_GASES && m.variante() <= 1;
			case "regua_pendurada" -> m -> m.mobilia() == Mobilia.REGUA_DE_GASES && m.variante() >= 3;
			case "cortina" -> m -> m.mobilia() == Mobilia.CORTINA_DE_TRILHO && m.variante() <= 2;
			case "cortina_meio_aberta" -> m -> m.mobilia() == Mobilia.CORTINA_DE_TRILHO && m.variante() == 3;
			case "cortina_caida" -> m -> m.mobilia() == Mobilia.CORTINA_DE_TRILHO && m.variante() >= 4;
			case "foco" -> m -> m.mobilia() == Mobilia.FOCO_CIRURGICO && m.estado() != Mobilia.Estado.TOMBADO;
			case "foco_caido" -> m -> m.mobilia() == Mobilia.FOCO_CIRURGICO && m.estado() == Mobilia.Estado.TOMBADO;
			case "mesa_cirurgica" -> m -> m.mobilia() == Mobilia.MESA_CIRURGICA && !m.pes();
			case "bancada" -> m -> m.mobilia() == Mobilia.BANCADA_DE_LABORATORIO;
			case "capela" -> m -> m.mobilia() == Mobilia.CAPELA_DE_EXAUSTAO;
			case "carrinho" -> m -> m.mobilia() == Mobilia.CARRO_DE_LIMPEZA && m.variante() <= 1;
			case "placa" -> m -> m.mobilia() == Mobilia.CARRO_DE_LIMPEZA && m.variante() >= 2;
			case "remedios" -> m -> m.mobilia() == Mobilia.REMEDIOS_ESPALHADOS;
			case "faixa" -> m -> m.mobilia() == Mobilia.FAIXA_GUIA_NO_PISO && m.variante() >= 3;
			default -> null;
		};
	}

	/** Os alvos dos hospitais e das farmácias da caixa: o setor (o meio do cômodo), a peça (o lugar dela) e as cenas (o meio do cômodo da cena). */
	private static void doHospital(Rodovias rodovias, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		Ambiente setor = setor(coisa);
		Predicate<Interiores.Movel> peca = peca(coisa);
		Interiores.Cena cena = coisa.equals("farmacia_saqueada") ? Interiores.Cena.FARMACIA_SAQUEADA
				: coisa.equals("corredor_lotado") ? Interiores.Cena.CORREDOR_LOTADO : null;
		boolean daFarmacia = coisa.equals("remedios") || coisa.equals("farmacia_saqueada");
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.HOSPITAL && !(daFarmacia && p.tipo() == Predio.Tipo.FARMACIA) || !p.encosta(x0, z0, x1, z1, 0)) {
					continue;
				}
				Interiores.Mobiliado mob = Mobiliar.mobiliadoDoPredio(rodovias, planta, p);
				if (peca != null) {
					for (Interiores.Movel m : mob.moveis()) {
						if (peca.test(m)) {
							// o de parede está no bloco de cima do piso (a câmera mira o bloco dele)
							l.add(new Alvo(m.x() + 0.5, m.y() + (m.mobilia().naParede() ? 1 : 0), m.z() + 0.5, graus(m.rumo()), String.format(Locale.ROOT, "%s (%s, v%d) no %s em (%d, %d, %d)",
									coisa, m.estado().name().toLowerCase(Locale.ROOT), m.variante(), p.tipo().name().toLowerCase(Locale.ROOT), m.x(), m.y(), m.z())));
						}
					}
					continue;
				}
				if (setor == null && cena == null) {
					continue;
				}
				if (cena != null && mob.cena() != cena) {
					continue;
				}
				Volume v = rodovias.volume(p, planta.explosoes());
				List<Comodo> comodos = Interiores.comodos(p, v);
				for (int k = 0; k < comodos.size() && k < mob.ambientes().size(); k++) {
					if (cena != null ? k != mob.comodoDaCena() : mob.ambientes().get(k) != setor) {
						continue;
					}
					Comodo c = comodos.get(k);
					double sx = 0;
					double sz = 0;
					for (int i : c.celulas) {
						sx += i % c.largura + 0.5;
						sz += i / c.largura + 0.5;
					}
					double mx = p.x0() + sx / c.tamanho();
					double mz = p.z0() + sz / c.tamanho();
					l.add(new Alvo(mx, p.piso() + c.y, mz, 0f, String.format(Locale.ROOT, "%s (%d células) no %s em (%.0f, %d, %.0f)", coisa, c.tamanho(),
							p.tipo().name().toLowerCase(Locale.ROOT), mx, p.piso() + c.y, mz)));
				}
			}
		}
	}

	/** Os alvos das bases da caixa: o beliche pela variante, o baú, a partida (o meio do alojamento dela) e o paiol de cada jeito. */
	private static void daBase(Rodovias rodovias, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		for (PlantaDaBase base : BasesDoMundo.de(rodovias).perto(x0, z0, x1, z1, 0)) {
			InterioresDaBase.Mobiliada mob = InterioresDaBase.daBase(base);
			if (coisa.startsWith("paiol") || coisa.equals("partida")) {
				boolean serve = coisa.equals("partida") ? mob.partida() : mob.paiol() != null && coisa.equals("paiol_" + mob.paiol().name().toLowerCase(Locale.ROOT));
				if (!serve) {
					continue;
				}
				String parte = coisa.equals("partida") ? "alojamento" : "paiol";
				for (InterioresDaBase.ComodoDaBase c : mob.comodos()) {
					if (c.parte().equals(parte)) {
						l.add(new Alvo(c.u(), c.y(), c.v(), 0f, String.format(Locale.ROOT, "%s da base em (%.0f, %d, %.0f)", coisa, c.u(), c.y(), c.v())));
						break;
					}
				}
				continue;
			}
			for (Interiores.Movel m : mob.moveis()) {
				boolean serve = switch (coisa) {
					case "beliche_arrumado" -> m.mobilia() == Mobilia.BELICHE && m.variante() == 1;
					case "beliche_enrolado" -> m.mobilia() == Mobilia.BELICHE && m.variante() == 2;
					case "beliche_despencado" -> m.mobilia() == Mobilia.BELICHE && m.variante() == 4;
					case "bau" -> m.mobilia() == Mobilia.BAU_DE_PE_DE_CAMA && m.estado() != Mobilia.Estado.QUEBRADO;
					case "bau_arrombado" -> m.mobilia() == Mobilia.BAU_DE_PE_DE_CAMA && m.estado() == Mobilia.Estado.QUEBRADO;
					default -> false;
				};
				if (serve) {
					l.add(new Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, graus(m.rumo()), String.format(Locale.ROOT, "%s (%s, v%d) na base em (%d, %d, %d)", coisa,
							m.estado().name().toLowerCase(Locale.ROOT), m.variante(), m.x(), m.y(), m.z())));
				}
			}
		}
	}
}
