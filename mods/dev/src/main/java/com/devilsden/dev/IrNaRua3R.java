package com.devilsden.dev;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.cidade.Obras3R;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.cidade.Borracharias;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Defensas;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua3R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da FRENTE 3R DA DECORAÇÃO PARTE 3 (a onda 3, 31/10/2026; proposta do agente):
 * <pre>
 * /dd rua3r ir CENA INDICE VISTA DIST ALT   a câmera a DIST da coisa (a INDICE-ésima mais perto), ALT acima dela
 * /dd rua3r contar RAIO                     o que a frente pôs a até RAIO (no log e no chat)
 * </pre>
 * CENA: a fita (fita, fita_esticada, fita_frouxa, fita_partida, fita_caida; porta_lacrada; interdicao, interdicao_picape,
 * interdicao_cavaletes, interdicao_caida); o cartaz (cartaz_muro, cartaz_fachada, cartaz_tapume, cartaz_poste); a barricada (barricada,
 * barricada_carros, barricada_moveis, barricada_pneus, barricada_rompida, barricada_dupla); a obra (andaime, andaime_inteiro,
 * andaime_tela_em_cima, andaime_sem_tela, andaime_desabado, andaime_dois_niveis; tapume; cacamba, cacamba_tombada, cacamba_calcada); o
 * coreto (coreto, coreto_parque, coreto_inteiro, coreto_sem_telhado, coreto_meio_desabado, coreto_faltando_colunas, coreto_grade, coreto_chapa);
 * a rodovia (borracharia, borracharia_desabada, borracharia_so_a_placa, defensa, defensa_ponte, defensa_amassada, cruz, cruz_capelinha,
 * cruz_caida, cruz_duas); o táxi (taxi, taxi_hospital, taxi_estacao, taxi_rua, guarita_tombada, mototaxi). VISTA: lado, outro_lado, frente,
 * tras, diagonal, diagonal_tras e cima. A busca vai a 2.000, 6.000 e 16.000 blocos (a da barricada e a da defensa, as raras, a 32.000; a
 * defensa mede o chão cru a cada 32 blocos das rodovias perto: até 4.000).
 */
final class IrNaRua3R {
	static final List<String> CENAS = List.of("fita", "fita_esticada", "fita_frouxa", "fita_partida", "fita_caida", "porta_lacrada", "interdicao",
			"interdicao_picape", "interdicao_cavaletes", "interdicao_caida", "cartaz_muro", "cartaz_fachada", "cartaz_tapume", "cartaz_poste", "barricada",
			"barricada_carros", "barricada_moveis", "barricada_pneus", "barricada_rompida", "barricada_dupla", "andaime", "andaime_inteiro",
			"andaime_tela_em_cima", "andaime_sem_tela", "andaime_desabado", "andaime_dois_niveis", "tapume", "cacamba", "cacamba_tombada", "cacamba_calcada",
			"coreto", "coreto_parque", "coreto_inteiro", "coreto_sem_telhado", "coreto_meio_desabado", "coreto_faltando_colunas", "coreto_grade",
			"coreto_chapa", "borracharia", "borracharia_inteira", "borracharia_desabada", "borracharia_so_a_placa", "defensa", "defensa_ponte", "defensa_amassada", "cruz",
			"cruz_capelinha", "cruz_caida", "cruz_duas", "taxi", "taxi_hospital", "taxi_estacao", "taxi_rua", "guarita_tombada", "mototaxi");
	static final int[] ALCANCES = {2000, 6000, 16000};
	static final int[] ALCANCES_RAROS = {2000, 6000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	/** A ORIGEM FIXA das buscas (o /dd rua3r origem X Z; a lição: a busca parte de uma origem fixa, não de onde a câmera está); null: a câmera. */
	static int[] origem;

	private IrNaRua3R() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("rua3r").then(ir).then(Commands.literal("contar")
				.then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNaRua3R::contar))).then(Commands.literal("origem")
						.then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] rua3r: a origem das buscas em " + origem[0] + ", " + origem[1]), false);
							return 1;
						}))))));
	}

	static float yawDoRumo(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Trens.rumo(1, 0);
			case 2 -> Trens.rumo(0, 1);
			case 3 -> Trens.rumo(-1, 0);
			default -> Trens.rumo(0, -1);
		};
	}

	static float yawDaFrente(Predio.Frente f) {
		return switch (f) {
			case LESTE -> Trens.rumo(1, 0);
			case SUL -> Trens.rumo(0, 1);
			case OESTE -> Trens.rumo(-1, 0);
			default -> Trens.rumo(0, -1);
		};
	}

	static boolean daRodovia(String cena) {
		return cena.startsWith("borracharia") || cena.startsWith("defensa") || cena.startsWith("cruz");
	}

	static boolean rara(String cena) {
		return cena.startsWith("barricada") || cena.startsWith("defensa") || cena.startsWith("interdicao") || cena.equals("porta_lacrada");
	}

	private static Achado achado(double x, double y, double z, float rumo, String texto) {
		return new Achado(new double[] {x, y, z}, rumo, texto, 0);
	}

	/** As coisas da CENA numa cidade (as da cidade e as dos prédios dela). */
	static List<Achado> naCidade(Rodovias r, Povoado c, String cena) {
		List<Achado> l = new ArrayList<>();
		boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
		Planta planta = metropole ? r.plantaDaMetropole(c) : r.planta(c);
		if (cena.startsWith("fita") || cena.startsWith("interdicao") || cena.startsWith("taxi") || cena.equals("guarita_tombada") || cena.equals("mototaxi")
				|| cena.equals("cartaz_poste")) {
			Rua3R.Cidade rc = Rua3R.daCidade(r, c);
			if (cena.startsWith("fita")) {
				int jeito = switch (cena) {
					case "fita_esticada" -> 0;
					case "fita_frouxa" -> 1;
					case "fita_partida" -> 2;
					case "fita_caida" -> 3;
					default -> -1;
				};
				for (Rua3R.Fita f : rc.fitas()) {
					if (f.coisaA() >= 0 && (jeito < 0 || f.jeito() == jeito)) {
						l.add(achado((f.ax() + f.bx()) / 2.0 + 0.5, alturaDaRua(r, f.ax(), f.az()), (f.az() + f.bz()) / 2.0 + 0.5,
								yawDoRumo(f.rumoA()), "a fita (o jeito " + f.jeito() + ")"));
					}
				}
			} else if (cena.startsWith("interdicao")) {
				int jeito = cena.equals("interdicao_picape") ? 0 : cena.equals("interdicao_cavaletes") ? 1 : cena.equals("interdicao_caida") ? 2 : -1;
				for (Rua3R.Interdicao i : rc.interdicoes()) {
					if (jeito < 0 || i.jeito() == jeito) {
						double[] dir = Povoados.direcaoNaEstacao(i.t(), i.estacao());
						l.add(achado(i.x() + 0.5, alturaDaRua(r, i.x(), i.z()), i.z() + 0.5, Trens.rumo(dir[0], dir[1]), "a interdição (o jeito " + i.jeito() + ")"));
					}
				}
			} else if (cena.equals("cartaz_poste")) {
				for (int[] a : rc.aneis()) {
					l.add(achado(a[0] + 0.5, alturaDaRua(r, a[0], a[1]) + 1, a[1] + 0.5, yawDoRumo(a[4]), "o cartaz no poste"));
				}
			} else {
				for (Rua3R.PontoDeTaxi p : rc.pontos()) {
					boolean serve = switch (cena) {
						case "mototaxi" -> p.tipo() == Rua3R.TipoDoPonto.MOTOTAXI;
						case "guarita_tombada" -> p.estadoDaGuarita() == 2;
						case "taxi" -> p.tipo() == Rua3R.TipoDoPonto.TAXI;
						default -> p.tipo() == Rua3R.TipoDoPonto.TAXI;
					};
					if (!serve) {
						continue;
					}
					int x = p.guaritaX() >= 0 || p.tipo() == Rua3R.TipoDoPonto.TAXI ? p.guaritaX() : p.x();
					int z = p.guaritaX() >= 0 || p.tipo() == Rua3R.TipoDoPonto.TAXI ? p.guaritaZ() : p.z();
					l.add(achado(x + 0.5, alturaDaRua(r, x, z), z + 0.5, yawDoRumo(p.rumo()), "o ponto " + p.tipo() + " (" + p.vagas() + " vagas)"));
				}
				if (cena.equals("taxi_hospital") || cena.equals("taxi_estacao") || cena.equals("taxi_rua")) {
					// o filtro pelo lugar: o prédio da frente (o hospital, a estação) a até 30 da guarita, ou nenhum (a rua)
					List<Achado> filtrados = new ArrayList<>();
					for (Achado a : l) {
						Predio.Tipo perto = null;
						for (Predio q : planta.predios()) {
							if ((q.tipo() == Predio.Tipo.HOSPITAL || q.tipo() == Predio.Tipo.ESTACAO || q.tipo() == Predio.Tipo.SHOPPING)
									&& q.encosta((int) a.ponto()[0], (int) a.ponto()[2], (int) a.ponto()[0], (int) a.ponto()[2], 14)) {
								perto = q.tipo();
							}
						}
						boolean serve = cena.equals("taxi_hospital") ? perto == Predio.Tipo.HOSPITAL : cena.equals("taxi_estacao") ? perto == Predio.Tipo.ESTACAO
								: perto == null;
						if (serve) {
							filtrados.add(a);
						}
					}
					l = filtrados;
				}
			}
			return l;
		}
		if (cena.startsWith("barricada")) {
			for (Bloqueios.Barricada b : r.bloqueios(c).barricadas()) {
				String jeito = b.jeito().name().toLowerCase(Locale.ROOT);
				if (cena.equals("barricada") || jeito.startsWith(cena.substring("barricada_".length()).replace("pneus", "pneus_e"))) {
					double[] dir = Povoados.direcaoNaEstacao(b.t(), b.estacao());
					l.add(achado(b.x() + 0.5, alturaDaRua(r, b.x(), b.z()), b.z() + 0.5, Trens.rumo(dir[0], dir[1]), "a barricada (" + jeito + ")"));
				}
			}
			return l;
		}
		if (cena.startsWith("cacamba")) {
			for (PontosDeColeta.Ponto p : PontosDeColeta.plano(r, c).pontos()) {
				if (p.tipo() != PontosDeColeta.Tipo.ENTULHO || cena.equals("cacamba_tombada") && p.estado() != 3 || cena.equals("cacamba_calcada") && p.naPista()) {
					continue;
				}
				l.add(achado(p.x() + 0.5, p.y(), p.z() + 0.5, yawDoRumo(p.rumo()), "a caçamba de entulho (o estado " + p.estado() + ", a cor " + p.modelo() + ")"));
			}
			return l;
		}
		// as obras dos prédios: o andaime, o tapume, o coreto, os cartazes, a porta lacrada
		for (Predio p : planta.predios()) {
			boolean serve = switch (cena) {
				case "andaime", "andaime_inteiro", "andaime_tela_em_cima", "andaime_sem_tela", "andaime_desabado", "andaime_dois_niveis" -> p.tipo() == Predio.Tipo.ESQUELETO;
				case "tapume", "cartaz_tapume", "cartaz_muro" -> p.tipo() == Predio.Tipo.MURO;
				case "coreto", "coreto_inteiro", "coreto_sem_telhado", "coreto_meio_desabado", "coreto_faltando_colunas", "coreto_grade", "coreto_chapa" ->
						p.tipo() == Predio.Tipo.PRACA && p.andares() >= 1 || Obras3R.coretoNoParque(p);
				case "coreto_parque" -> Obras3R.coretoNoParque(p);
				case "porta_lacrada" -> Obras3R.portaLacrada(p);
				case "cartaz_fachada" -> p.tipo() != Predio.Tipo.MURO;
				default -> false;
			};
			if (!serve) {
				continue;
			}
			double cx = (p.x0() + p.x1() + 1) / 2.0;
			double cz = (p.z0() + p.z1() + 1) / 2.0;
			if (cena.startsWith("andaime")) {
				Obras3R.JeitoDoAndaime j = Obras3R.andaime(p);
				// o andaime inteiro no quadro: só os esqueletos de até 6 andares (os das vilas e os baixos da metrópole)
				if (j == null || p.andares() > 6 || !cena.equals("andaime") && !cena.equals("andaime_" + j.name().toLowerCase(Locale.ROOT))) {
					continue;
				}
				l.add(achado(cx, p.piso() + 4, cz, yawDaFrente(p.frente()), "o andaime (" + j + ", " + p.andares() + " andares)"));
			} else if (cena.startsWith("coreto")) {
				Obras3R.EstadoDoCoreto e = Obras3R.estadoDoCoreto(p.semente());
				boolean chapa = p.tipo() == Predio.Tipo.PRACA ? p.andares() == 2 : false;
				boolean serveEstado = switch (cena) {
					case "coreto_inteiro" -> e == Obras3R.EstadoDoCoreto.INTEIRO;
					case "coreto_sem_telhado" -> e == Obras3R.EstadoDoCoreto.SEM_TELHADO;
					case "coreto_meio_desabado" -> e == Obras3R.EstadoDoCoreto.MEIO_DESABADO;
					case "coreto_faltando_colunas" -> e == Obras3R.EstadoDoCoreto.FALTANDO_COLUNAS;
					case "coreto_grade" -> e == Obras3R.EstadoDoCoreto.GRADE_ARRANCADA;
					case "coreto_chapa" -> chapa;
					default -> true;
				};
				if (serveEstado) {
					l.add(achado(cx, p.piso() + 2, cz, yawDaFrente(p.frente()), "o coreto (" + e + (chapa ? ", de chapa" : "") + ", " + p.tipo() + ")"));
				}
			} else if (cena.equals("porta_lacrada")) {
				for (Volume.Marca m : r.volume(p, planta.explosoes()).marcas()) {
					if (m.tipo() == Volume.PORTA) {
						l.add(achado(p.x0() + m.x() + 0.5, p.piso() + 1, p.z0() + m.z() + 0.5, yawDoRumo(m.rumo()), "a delegacia com a porta lacrada"));
					}
				}
			} else {
				// o tapume e os cartazes: pelo Volume do prédio (os colados e as peças)
				Volume v = r.volume(p, planta.explosoes());
				if (cena.equals("tapume") || cena.equals("cartaz_tapume")) {
					int n = 0;
					for (int x = 0; x < v.largura && n == 0; x++) {
						for (int z = 0; z < v.profundidade && n == 0; z++) {
							if (v.em(x, 1, z) == com.devilsden.ruinas.cidade.Peca.TAPUME
									&& (cena.equals("tapume") || Obras3R.cartazNoTapume(p.semente(), p.x0() + x, p.z0() + z) > 0)) {
								l.add(achado(p.x0() + x + 0.5, p.piso() + 1, p.z0() + z + 0.5, yawDaFrente(p.frente()), "o tapume do muro"));
								n++;
							}
						}
					}
				} else if (!v.colados().isEmpty()) {
					Volume.Marca m = v.colados().get(0);
					l.add(achado(p.x0() + m.x() + 0.5, p.piso() + m.y(), p.z0() + m.z() + 0.5, yawDoRumo(m.rumo()), v.colados().size() + " cartazes em " + p.tipo()));
				}
			}
		}
		return l;
	}

	/** A altura da rua na coluna (o chão cru do greide: só para a câmera; a coisa fica a até 2 dele). */
	static double alturaDaRua(Rodovias r, int x, int z) {
		List<Trecho> perto = r.trechosPerto(x, z, x, z);
		Leito le = Leito.em(perto, x, z);
		if (le != null) {
			return Math.floor(r.greide().altura(le.rua(), Math.max(0, Math.min(le.rua().comprimento(), le.estacao())))) + 1;
		}
		return r.greide().chaoEm(x, z) + 1;
	}

	/** As coisas da CENA nas rodovias a até 'raio' de (px, pz) (a borracharia, a defensa, a cruz). */
	static List<Achado> naRodovia(Rodovias r, String cena, int px, int pz, int raio) {
		List<Achado> l = new ArrayList<>();
		int alcance = cena.startsWith("defensa") ? Math.min(raio, 4000) : raio;
		for (Trecho t : r.trechosPerto(px - alcance, pz - alcance, px + alcance, pz + alcance)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			if (cena.startsWith("borracharia")) {
				for (Predio p : r.plantaDaRodovia(t).predios()) {
					if (p.tipo() != Predio.Tipo.BORRACHARIA) {
						continue;
					}
					Borracharias.Jeito j = Borracharias.jeito(p.semente());
					if (cena.equals("borracharia_inteira") && j != Borracharias.Jeito.INTEIRA
							|| cena.equals("borracharia_desabada") && j != Borracharias.Jeito.DESABADA || cena.equals("borracharia_so_a_placa") && j != Borracharias.Jeito.SO_A_PLACA) {
						continue;
					}
					l.add(achado((p.x0() + p.x1() + 1) / 2.0, p.piso() + 1, (p.z0() + p.z1() + 1) / 2.0, yawDaFrente(p.frente()), "a borracharia (" + j + ")"));
				}
			} else if (cena.startsWith("cruz")) {
				for (Rua3R.Peca p : Rua3R.daRodovia(r, t).pecas()) {
					int forma = p.estado();
					boolean serve = switch (cena) {
						case "cruz_capelinha" -> forma == 5 || forma == 6;
						case "cruz_caida" -> forma == 4;
						case "cruz_duas" -> forma == 3;
						default -> true;
					};
					if (serve) {
						l.add(achado(p.x() + 0.5, r.greide().chaoEm(p.x(), p.z()) + 1, p.z() + 0.5, yawDoRumo(p.rumo()), "a cruz (a forma " + forma + ")"));
					}
				}
			} else if (cena.equals("defensa_amassada")) {
				for (double[] a : Defensas.amassadas(r, t)) {
					double[] w = Bloqueios.ponto(t, a[0], a[1] * (t.via().borda - 0.5));
					double[] dir = Povoados.direcaoNaEstacao(t, a[0]);
					l.add(achado(w[0], Math.floor(r.greide().altura(t, a[0])) + 1, w[1], Trens.rumo(dir[0], dir[1]), "a defensa amassada"));
				}
			} else {
				// a defensa: o chão cru a cada 32 blocos (o lado direito), a ponte ou o aterro alto e o pedaço com a defensa
				for (double s = 40; s < t.comprimento() - 40; s += 32) {
					for (int lado : new int[] {1, -1}) {
						double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
						if (Math.hypot(w[0] - px, w[1] - pz) > alcance || r.desgaste().destruido(t, s)) {
							continue;
						}
						int h = (int) Math.floor(r.greide().altura(t, s));
						int chao = r.greide().chaoEm((int) Math.floor(w[0]), (int) Math.floor(w[1]));
						boolean ponte = Leito.ponte(h, chao);
						Defensas.Onde onde = Defensas.onde(t, s, h, chao, ponte);
						if (onde == null || onde == Defensas.Onde.CURVA || cena.equals("defensa_ponte") && onde != Defensas.Onde.PONTE
								|| !Defensas.temNoPedaco(t, s, lado, onde)) {
							continue;
						}
						boolean comprido = true;
						for (int d = -8; d <= 8 && comprido; d += 16) {
							double[] wd = Bloqueios.ponto(t, s + d, lado * (t.via().borda - 0.5));
							int hd = (int) Math.floor(r.greide().altura(t, s + d));
							comprido = Defensas.onde(t, s + d, hd, r.greide().chaoEm((int) Math.floor(wd[0]), (int) Math.floor(wd[1])), false) != null
									&& hd - r.greide().chaoEm((int) Math.floor(wd[0]), (int) Math.floor(wd[1])) >= Defensas.ATERRO_ALTO;
						}
						boolean trilho = false;
						for (Trecho f : r.trechosPerto((int) w[0] - 40, (int) w[1] - 40, (int) w[0] + 40, (int) w[1] + 40)) {
							trilho |= f.ferrovia();
						}
						if (!comprido || trilho) {
							continue;
						}
						double[] dir = Povoados.direcaoNaEstacao(t, s);
						l.add(achado(w[0], h + 1, w[1], Trens.rumo(dir[0], dir[1]), "a defensa (" + onde + ")"));
					}
				}
			}
		}
		for (int i = 0; i < l.size(); i++) {
			Achado a = l.get(i);
			l.set(i, new Achado(a.ponto(), a.rumo(), a.texto(), Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz)));
		}
		l.removeIf(a -> a.distancia() > raio);
		l.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return l;
	}

	/** As coisas da CENA a até 'raio' de (px, pz), da mais perto para a mais longe (a cidade mais perto primeiro, até bastar). */
	static List<Achado> achar(Rodovias r, String cena, int px, int pz, int raio, int bastam) {
		if (daRodovia(cena)) {
			return naRodovia(r, cena, px, pz, raio);
		}
		List<Povoado> cidades = new ArrayList<>();
		for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			boolean serve = no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA;
			if (serve && no.distancia(px, pz) <= raio + no.raio()) {
				cidades.add(no);
			}
		}
		cidades.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		List<Achado> saida = new ArrayList<>();
		for (Povoado c : cidades) {
			if (saida.size() >= bastam) {
				double ultima = saida.get(bastam - 1).distancia();
				if (c.distancia(px, pz) - c.raio() - 2000 > ultima) {
					break;
				}
			}
			for (Achado a : naCidade(r, c, cena)) {
				double d = Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz);
				if (d <= raio) {
					saida.add(new Achado(a.ponto(), a.rumo(), a.texto(), d));
				}
			}
			saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		}
		return saida;
	}

	/** A busca que alarga (o comando e o teste): 2.000, 6.000 e 16.000 (as raras até 32.000), até achar o INDICE-ésimo. */
	static List<Achado> nasBuscas(Rodovias r, String cena, int px, int pz, int indice) {
		List<Achado> achados = List.of();
		for (int raio : rara(cena) ? ALCANCES_RAROS : ALCANCES) {
			achados = achar(r, cena, px, pz, raio, indice + 1);
			if (achados.size() > indice) {
				return achados;
			}
		}
		return achados;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = origem != null ? origem[0] : jogador.getBlockX();
		int pz = origem != null ? origem[1] : jogador.getBlockZ();
		List<Achado> achados = nasBuscas(r, cena, px, pz, indice);
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + cena + ") nas buscas da 3R";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = achados.get(indice);
		double[] f = Trens.frente(a.rumo());
		double[] d = Trens.direita(f);
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoY = a.ponto()[1] + 1;
		double camX = a.ponto()[0] + para[0] * distancia;
		double camZ = a.ponto()[2] + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] rua3r (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Rodovias r = Rodovias.de(fonte.getLevel());
		int px = (int) Math.floor(fonte.getPosition().x);
		int pz = (int) Math.floor(fonte.getPosition().z);
		Map<String, Integer> n = new TreeMap<>();
		Map<String, String> maisPerto = new HashMap<>();
		for (String cena : CENAS) {
			if (cena.startsWith("defensa") && raio > 4000) {
				continue;
			}
			List<Achado> l = achar(r, cena, px, pz, raio, Integer.MAX_VALUE);
			n.put(cena, l.size());
			if (!l.isEmpty()) {
				Achado a = l.get(0);
				maisPerto.put(cena, String.format(Locale.ROOT, "(%.0f, %.0f, %.0f) a %.0f", a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia()));
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] rua3r a até %d de (%d, %d): %s; as mais perto %s", raio, px, pz, n, new TreeMap<>(maisPerto));
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
