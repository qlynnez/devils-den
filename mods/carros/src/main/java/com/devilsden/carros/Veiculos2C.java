package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O QUE A FRENTE 2C PÔS, PARA A CÂMERA (a decoração parte 3, a onda 2, 30/10/2026; o /dd veiculos2c do devilsden_dev, IrNosVeiculos2C, e o
 * Veiculos2CNasBuscasTest): cada COISA da 2C no quadrado de lado 2 'raio' em volta de (px, pz), do mais perto para o mais longe, como um ALVO (o
 * lugar, o chão, o rumo e o texto). Só leitura: a mesma conta que o mundo põe.
 */
public final class Veiculos2C {
	/** As coisas que a câmera procura. */
	public static final List<String> COISAS = List.of("camburao", "camburao_na_delegacia", "camburao_no_bloqueio", "camburao_no_presidio",
			"patio_de_apreensao", "caminhao_na_baia", "baia_vazia", "carro_de_treino", "resgate", "ambulancia_de_caixa", "ambulancia_na_marquise",
			"socorro", "gerador", "rebocador", "esteira", "barra", "cena_atendimento", "motor_no_berco", "caca_em_manutencao", "pecas_do_hangar",
			"pertences", "malas_novas", "carrinho_de_bordo", "mala_rigida", "bolsa_de_viagem", "desencarcerador", "bolsa_de_resgate", "teto_cortado", "mala_de_bordo", "mala_grande");

	/** Um alvo da câmera: o meio, o chão, o rumo (o do jogo) e o que é. */
	public record Alvo(double x, double y, double z, float rumo, String texto) {
	}

	private Veiculos2C() {
	}

	private static Alvo de(Carro c, String texto) {
		return new Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)", c.tipo().nome(), texto, c.x(),
				c.chao(), c.z()));
	}

	/** Os alvos da coisa perto de (px, pz), do mais perto para o mais longe. */
	public static List<Alvo> achar(Rodovias r, String coisa, int px, int pz, int raio) {
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		List<Alvo> l = new ArrayList<>();
		switch (coisa) {
			case "camburao", "camburao_na_delegacia", "camburao_no_presidio", "patio_de_apreensao", "caminhao_na_baia", "baia_vazia", "carro_de_treino",
					"ambulancia_de_caixa", "ambulancia_na_marquise", "socorro", "desencarcerador", "bolsa_de_resgate", "teto_cortado" -> cidade(r, coisa, x0, z0, x1,
					z1, l);
			default -> {
			}
		}
		if (coisa.equals("camburao") || coisa.equals("camburao_no_bloqueio")) {
			for (Bloqueios.Bloqueio b : r.bloqueiosDasCidadesPerto(x0, z0, x1, z1, 24)) {
				for (Carro c : Camburoes.doBloqueio(r, b)) {
					if (Camburoes.camburao(c)) {
						l.add(de(c, "no bloqueio"));
					}
				}
			}
		}
		if (coisa.equals("resgate") || coisa.equals("ambulancia_de_caixa") || coisa.equals("desencarcerador") || coisa.equals("teto_cortado")) {
			Set<Long> vistos = new HashSet<>();
			for (Trecho t : r.trechosPerto(x0, z0, x1, z1)) {
				if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
					continue;
				}
				for (Resgates.Cena c : Resgates.daRodovia(r, t)) {
					Carro v = c.veiculos().get(0);
					if (coisa.equals("resgate")) {
						l.add(de(v, c.veiculos().size() + " veículos, " + c.miudos().size() + " miúdos"));
					}
					// a ambulância de caixa do resgate (a do hospital é rara: no mundo da semente 20261003, nenhuma a até 32.000 da metrópole das
					// rodadas, com 2 ambulâncias na frente de 11 hospitais a até 16.000)
					for (Carro a : c.veiculos()) {
						if (coisa.equals("ambulancia_de_caixa") && a.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA) {
							l.add(de(a, "no resgate da rodovia"));
						}
						if (coisa.equals("teto_cortado") && a.tipo() == TipoDeCarro.PECA_TETO_DE_CARRO) {
							l.add(de(a, "no resgate da rodovia"));
						}
					}
					miudos(c.miudos(), coisa, "no resgate da rodovia", l);
				}
			}
		}
		if (coisa.equals("gerador") || coisa.equals("rebocador") || coisa.equals("esteira") || coisa.equals("barra") || coisa.equals("cena_atendimento")
				|| coisa.equals("motor_no_berco") || coisa.equals("malas_novas") || coisa.equals("carrinho_de_bordo") || coisa.equals("mala_rigida")
				|| coisa.equals("bolsa_de_viagem") || coisa.equals("mala_de_bordo") || coisa.equals("mala_grande")) {
			for (PlantaDoAeroporto p : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
				aeroporto(r, p, coisa, l);
			}
		}
		if (coisa.equals("caca_em_manutencao") || coisa.equals("pecas_do_hangar") || coisa.equals("pertences")) {
			BasesDoMundo mundo = BasesDoMundo.de(r);
			if (!coisa.equals("pertences")) {
				for (PlantaDaBase p : mundo.perto(x0, z0, x1, z1, 0)) {
					List<Carro> antes = NaBase.daBase(p);
					for (Carro c : NaBase2C.daBase(p, antes).veiculos()) {
						if (coisa.equals("caca_em_manutencao") && c.tipo() == TipoDeCarro.CACA && !antes.contains(c)) {
							l.add(de(c, "em manutenção"));
						}
						if (coisa.equals("pecas_do_hangar") && c.tipo().categoria == TipoDeCarro.Categoria.PECA && !antes.contains(c)) {
							l.add(de(c, "no hangar do caça"));
						}
					}
				}
			} else {
				for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(x0, z0, x1, z1, 0)) {
					NaBase2C.DaBase d = NaBase2C.doBloqueio(b, NaBase.doBloqueio(b, r));
					if (d.mancha() != null) {
						Carga.Mancha m = d.mancha();
						int y = d.miudos().isEmpty() ? b.y() + 1 : d.miudos().get(0).y();
						l.add(new Alvo(m.x(), y, m.z(), 0, String.format(Locale.ROOT, "os pertences (%d malas) em (%.1f, %d, %.1f)", d.miudos().size(), m.x(), y,
								m.z())));
					}
				}
			}
		}
		l.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return l;
	}

	private static void cidade(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Alvo> l) {
		for (Planta planta : r.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				switch (p.tipo()) {
					case DELEGACIA -> {
						if (coisa.equals("camburao") || coisa.equals("camburao_na_delegacia")) {
							for (Carro c : Camburoes.daFrente(r, p, NaFrente.doPredio(r, p))) {
								if (Camburoes.camburao(c)) {
									l.add(de(c, "na frente da delegacia"));
								}
							}
						}
						NoPatioDaDelegacia.Patio pt = NoPatioDaDelegacia.doPredio(r, planta, p);
						if (pt.arranjo() != null && coisa.equals("patio_de_apreensao")) {
							var ret = pt.retangulo();
							l.add(new Alvo((ret.x0() + ret.x1() + 1) / 2.0, ret.y(), (ret.z0() + ret.z1() + 1) / 2.0, 0, String.format(Locale.ROOT,
									"o pátio de apreensão (%s, %d veículos) em (%d..%d, %d, %d..%d)", pt.arranjo(), pt.veiculos().size(), ret.x0(), ret.x1(),
									ret.y(), ret.z0(), ret.z1())));
						}
						if (pt.arranjo() != null && coisa.equals("camburao")) {
							for (Carro c : pt.veiculos()) {
								if (Camburoes.camburao(c)) {
									l.add(de(c, "no pátio de apreensão"));
								}
							}
						}
					}
					case PRESIDIO -> {
						if (coisa.equals("camburao") || coisa.equals("camburao_no_presidio")) {
							java.util.function.Supplier<com.devilsden.ruinas.cidade.Volume> desenho = () -> r.volume(p, planta.explosoes());
							for (Carro c : Camburoes.doPresidio(r, planta, p, desenho, NoPresidio.doPredio(planta, p, desenho))) {
								if (Camburoes.camburao(c)) {
									l.add(de(c, "no presídio"));
								}
							}
						}
					}
					case BOMBEIROS -> {
						NoQuartel.Quartel q = NoQuartel.doPredio(r, planta, p);
						for (NoQuartel.Baia b : q.baias()) {
							if (coisa.equals("caminhao_na_baia") && b.veiculo() != null) {
								l.add(de(b.veiculo(), "na baia"));
							}
							if (coisa.equals("ambulancia_de_caixa") && b.veiculo() != null && b.veiculo().tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA) {
								l.add(de(b.veiculo(), "na baia do quartel"));
							}
							if (coisa.equals("baia_vazia") && b.estado() == NoQuartel.EstadoDaBaia.VAZIA_COM_MANCHA) {
								var ret = b.retangulo();
								l.add(new Alvo((ret.x0() + ret.x1() + 1) / 2.0, ret.y(), (ret.z0() + ret.z1() + 1) / 2.0, 0, String.format(Locale.ROOT,
										"a baia vazia com a mancha em (%d..%d, %d, %d..%d)", ret.x0(), ret.x1(), ret.y(), ret.z0(), ret.z1())));
							}
						}
						miudos(q.miudos(), coisa, "no carro de treino", l);
						if (coisa.equals("teto_cortado")) {
							for (Carro c : q.veiculos()) {
								if (c.tipo() == TipoDeCarro.PECA_TETO_DE_CARRO) {
									l.add(de(c, "no carro de treino"));
								}
							}
						}
						if (coisa.equals("carro_de_treino")) {
							for (Carro c : q.veiculos()) {
								if (c.tipo() == TipoDeCarro.HATCH_SEM_TETO || c.tipo() == TipoDeCarro.SEDA_SEM_TETO) {
									l.add(de(c, "o carro de treino"));
								}
							}
						}
					}
					case HOSPITAL -> {
						List<Carro> frente = NaFrente.doPredio(r, p);
						if (frente.isEmpty()) {
							break;
						}
						NoHospital.Frente f = NoHospital.doPredio(r, planta, p, frente);
						Carro a = f.veiculos().get(0);
						if (coisa.equals("ambulancia_de_caixa") && a.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA) {
							l.add(de(a, "na frente do hospital"));
						}
						if (coisa.equals("ambulancia_na_marquise") && f.naMarquise()) {
							l.add(de(a, "debaixo da marquise"));
						}
						if (coisa.equals("socorro") && f.socorro() != null) {
							l.add(de(a, "o socorro interrompido"));
						}
						miudos(f.miudos(), coisa, "no socorro", l);
					}
					default -> {
					}
				}
			}
		}
	}

	private static void aeroporto(Rodovias r, PlantaDoAeroporto p, String coisa, List<Alvo> l) {
		AtendimentoDeSolo.Patio pt = AtendimentoDeSolo.doAeroporto(p);
		for (NoAeroporto.NoPatio v : pt.veiculos()) {
			Carro c = v.carro();
			boolean quer = switch (coisa) {
				case "gerador" -> c.tipo() == TipoDeCarro.GERADOR_DE_SOLO;
				case "rebocador" -> c.tipo() == TipoDeCarro.REBOCADOR_DE_AVIOES;
				case "esteira" -> c.tipo() == TipoDeCarro.ESTEIRA_DE_PORAO;
				case "barra" -> c.tipo() == TipoDeCarro.PECA_BARRA_DE_REBOQUE;
				case "cena_atendimento" -> v.posicao() >= 0 && pt.posicaoDaCena() >= 0 && c.tipo() == TipoDeCarro.ESTEIRA_DE_PORAO && cena(p, pt, v);
				default -> false;
			};
			if (quer) {
				l.add(de(c, coisa.equals("cena_atendimento") ? "a cena do atendimento parado" : "no pátio"));
			}
		}
		if (coisa.equals("motor_no_berco")) {
			for (Carro c : Destrocos2C.doAeroporto(p, r)) {
				l.add(de(c, (c.extras() & c.tipo().bit("motor")) != 0 ? "com o motor" : "o berço vazio"));
			}
		}
		if (coisa.equals("malas_novas") || coisa.equals("carrinho_de_bordo") || coisa.equals("mala_rigida") || coisa.equals("bolsa_de_viagem")
				|| coisa.equals("mala_de_bordo") || coisa.equals("mala_grande")) {
			for (Avioes.Miudo m : Avioes.doAeroporto(p, r).miudos()) {
				Miudos2C.Miudo n = Destrocos2C.trocar(m);
				boolean quer = n != null && switch (coisa) {
					case "carrinho_de_bordo" -> n.coisa() == Miudos2C.Coisa.CARRINHO_DE_BORDO;
					case "mala_rigida" -> n.coisa() == Miudos2C.Coisa.MALA_DE_BORDO || n.coisa() == Miudos2C.Coisa.MALA_GRANDE;
					case "bolsa_de_viagem" -> n.coisa() == Miudos2C.Coisa.BOLSA_DE_VIAGEM;
					case "mala_de_bordo" -> n.coisa() == Miudos2C.Coisa.MALA_DE_BORDO;
					case "mala_grande" -> n.coisa() == Miudos2C.Coisa.MALA_GRANDE;
					default -> n.coisa() != Miudos2C.Coisa.CARRINHO_DE_BORDO;
				};
				if (quer) {
					// ⛑ 13/11/2026 (a autoauditoria final, o item B.7): o texto diz a mala como o mundo a põe, depois da troca da 2ª parte da 4C
					// (MalasDa4C2.trocar: a rachada, a estourada, o estojo de violão); antes, "MALA_DE_BORDO" para a mala que podia estar rachada
					Miudos2C.Miudo f = MalasDa4C2.trocar(n);
					String forma = f.coisa() == n.coisa() ? "" : f.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO ? " (a troca: o estojo de violão)"
							: f.forma() == 2 && n.coisa() != Miudos2C.Coisa.BOLSA_DE_VIAGEM ? " (a troca: estourada)" : " (a troca: rachada)";
					l.add(new Alvo(n.x() + 0.5, n.y(), n.z() + 0.5, 0, String.format(Locale.ROOT, "%s%s nos destroços em (%d, %d, %d)", f.coisa(), forma, n.x(),
							n.y(), n.z())));
				}
			}
		}
	}

	/** Os miúdos da coisa (o desencarcerador, a bolsa de resgate) numa lista de miúdos de um lugar. */
	private static void miudos(List<Miudos2C.Miudo> ms, String coisa, String onde, List<Alvo> l) {
		Miudos2C.Coisa quer = switch (coisa) {
			case "desencarcerador" -> Miudos2C.Coisa.DESENCARCERADOR;
			case "bolsa_de_resgate" -> Miudos2C.Coisa.BOLSA_DE_RESGATE;
			default -> null;
		};
		if (quer == null) {
			return;
		}
		for (Miudos2C.Miudo m : ms) {
			if (m.coisa() == quer) {
				l.add(new Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, 0, String.format(Locale.ROOT, "%s (%s) em (%d, %d, %d)", m.coisa(), onde, m.x(), m.y(), m.z())));
			}
		}
	}

	/** A esteira é a da posição da cena? (a mesma posição do pátio: o índice das posições) */
	private static boolean cena(PlantaDoAeroporto p, AtendimentoDeSolo.Patio pt, NoAeroporto.NoPatio v) {
		int i = 0;
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		for (int k = 0; k < lugares.size(); k++) {
			if (lugares.get(k).onde() != PlantaDoAeroporto.Onde.POSICAO) {
				continue;
			}
			if (k == pt.posicaoDaCena()) {
				return v.posicao() == i;
			}
			i++;
		}
		return false;
	}
}
