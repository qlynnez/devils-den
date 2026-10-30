package com.devilsden.dev;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa2R;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.CalcadaDosLotes;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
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
 * A câmera e a contagem da FRENTE 2R DA DECORAÇÃO PARTE 3 (a rua, o metrô e os prédios da polícia e dos bombeiros, 30/10/2026; proposta do
 * agente):
 * <pre>
 * /dd rua2r ir CENA INDICE VISTA DIST ALT   a câmera a DIST da coisa (a INDICE-ésima mais perto), ALT acima dela
 * /dd rua2r contar RAIO                     o que a frente pôs nas cidades a até RAIO (no log e no chat)
 * </pre>
 * CENA: na rua, a banca (e pelo estado: banca_fechada, banca_aberta, banca_arrombada, banca_queimada, banca_armacao), a sirene (sirene_quatro,
 * sirene_tres, sirene_cogumelo, sirene_torta), o abrigo de alvenaria da vila (abrigo_inteiro, abrigo_sem_teto, abrigo_meio_desabado,
 * abrigo_so_banco) e o da beira da rodovia (abrigo_rodovia, abrigo_rodovia_trilha), a estação dos compartilhados (estacao, estacao_metro: a
 * perto de um acesso do metrô), as tampas (tampa, tampa_poco, grelha, caixa); o chão (calcada: três lotes seguidos de materiais diferentes;
 * praca_pedra; rotatoria_pedra); o metrô (catraca, portao_de_servico, maquina, guiche, sanfonado, sanfonado_fechado, sanfonado_arrombado,
 * sanfonado_caido, catraca_da_rasa, maquina_da_rasa); os prédios (poste_de_descida, sirene_da_torre, delegacia_de_cima: o andar de cima com
 * as paredes de dentro). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima. A frente da coisa: a rua (a banca, a sirene,
 * o abrigo, a estação, a calçada), o lado de fora da área paga (a catraca), o meio do vão (a máquina, o guichê), a estação (o sanfonado), a
 * rua do prédio (o quartel, a delegacia). A busca vai a 2.000, 6.000, 16.000 e 32.000 blocos, cidade a cidade, até achar o INDICE-ésimo.
 */
final class IrNaRua2R {
	static final List<String> DA_RUA = List.of("banca", "banca_fechada", "banca_aberta", "banca_arrombada", "banca_queimada", "banca_armacao", "sirene",
			"sirene_quatro", "sirene_tres", "sirene_cogumelo", "sirene_torta", "sirene_de_pe", "abrigo", "abrigo_inteiro", "abrigo_sem_teto", "abrigo_meio_desabado",
			"abrigo_so_banco", "estacao", "estacao_metro", "tampa", "tampa_poco", "grelha", "caixa");
	static final List<String> DA_RODOVIA = List.of("abrigo_rodovia", "abrigo_rodovia_trilha");
	static final List<String> DO_CHAO = List.of("calcada", "praca_pedra", "rotatoria_pedra");
	static final List<String> DO_METRO = List.of("catraca", "portao_de_servico", "maquina", "maquina_inteira", "guiche", "sanfonado", "sanfonado_fechado",
			"sanfonado_arrombado", "sanfonado_caido", "catraca_da_rasa", "maquina_da_rasa");
	static final List<String> DOS_PREDIOS = List.of("poste_de_descida", "sirene_da_torre", "delegacia_de_cima");
	static final int[] ALCANCES = {2000, 6000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	/** Uma coisa achada: o ponto {x, y, z}, o rumo (a frente) e o texto. */
	record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaRua2R() {
	}

	static List<String> cenas() {
		List<String> l = new ArrayList<>(DA_RUA);
		l.addAll(DA_RODOVIA);
		l.addAll(DO_CHAO);
		l.addAll(DO_METRO);
		l.addAll(DOS_PREDIOS);
		return l;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String cena : cenas()) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("rua2r").then(ir).then(Commands.literal("contar")
				.then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNaRua2R::contar)))));
	}

	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) do Sinalizacao em yaw. */
	private static float yawDoRumo(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Trens.rumo(1, 0);
			case 2 -> Trens.rumo(0, 1);
			case 3 -> Trens.rumo(-1, 0);
			default -> Trens.rumo(0, -1);
		};
	}

	private static float yawDaFrente(Predio.Frente f) {
		return switch (f) {
			case LESTE -> Trens.rumo(1, 0);
			case SUL -> Trens.rumo(0, 1);
			case OESTE -> Trens.rumo(-1, 0);
			default -> Trens.rumo(0, -1);
		};
	}

	/** O filtro do estado de cada cena da rua (a 1ª parte do estado do Objeto). */
	private static Predicate<Objeto> filtro(String cena) {
		String tipo = cena.startsWith("banca") ? "BANCA" : cena.startsWith("sirene") ? "SIRENE" : cena.startsWith("abrigo") ? "ABRIGO_DE_ALVENARIA"
				: "ESTACAO_DE_ALUGUEL";
		String comeco = switch (cena) {
			case "banca_fechada" -> "fechada";
			case "banca_aberta" -> "aberta";
			case "banca_arrombada" -> "arrombada";
			case "banca_queimada" -> "queimada";
			case "banca_armacao" -> "so_a_armacao";
			case "sirene_quatro" -> "quatro";
			case "sirene_tres" -> "tres";
			case "sirene_cogumelo" -> "cogumelo";
			case "sirene_torta" -> "poste torto";
			case "abrigo_inteiro" -> "inteiro";
			case "abrigo_sem_teto" -> "sem_teto";
			case "abrigo_meio_desabado" -> "meio_desabado";
			case "abrigo_so_banco" -> "so_o_banco";
			default -> "";
		};
		boolean doMetro = cena.equals("estacao_metro");
		boolean trilha = cena.equals("abrigo_rodovia_trilha");
		// a sirene de pé: todas menos a caída com a cabeça no chão
		boolean dePe = cena.equals("sirene_de_pe");
		return o -> o.tipo().name().equals(tipo) && o.estado().startsWith(comeco) && (!doMetro || o.estado().contains("metrô"))
				&& (!trilha || o.estado().contains("trilha")) && (!dePe || !o.estado().startsWith("caida"));
	}

	/** As coisas da CENA numa cidade (vila ou metrópole). */
	static List<Achado> naCidade(Rodovias r, Povoado c, String cena) {
		List<Achado> saida = new ArrayList<>();
		String daCidade = String.format(Locale.ROOT, "%s (%d, %d)", c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole" : "a vila", c.x(), c.z());
		boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
		if (DA_RUA.contains(cena) && !cena.startsWith("tampa") && !cena.equals("grelha") && !cena.equals("caixa")) {
			Predicate<Objeto> f = filtro(cena);
			for (Objeto o : r.sinalizacao(c).parte2R()) {
				if (f.test(o)) {
					saida.add(new Achado(new double[] {o.x() + 0.5, o.y(), o.z() + 0.5}, yawDoRumo(o.rumo()), o.tipo().name().toLowerCase(Locale.ROOT) + " ("
							+ o.estado() + ") n" + daCidade, 0));
				}
			}
		} else if (DA_RUA.contains(cena)) {
			for (Sinalizacao.Tampa t : r.sinalizacao(c).tampas()) {
				boolean serve = switch (cena) {
					case "tampa" -> t.forma() == 0 && t.poco() == 0;
					case "tampa_poco" -> t.forma() == 0 && t.poco() > 0;
					case "grelha" -> t.forma() == 1;
					default -> t.forma() == 2;
				};
				if (serve) {
					saida.add(new Achado(new double[] {t.x() + 0.5, t.y(), t.z() + 0.5}, yawDoRumo(t.rumo()), String.format(Locale.ROOT,
							"a tampa (forma %d, estado %d, poço %d) n%s", t.forma(), t.estado(), t.poco(), daCidade), 0));
				}
			}
		} else if (DA_RODOVIA.contains(cena)) {
			if (c.tipo() == Povoados.Tipo.VILA) {
				Predicate<Objeto> f = filtro(cena);
				for (Trecho t : r.rodoviasDaCidade(c)) {
					if (t.via() != Povoados.Via.RODOVIA) {
						continue;
					}
					for (Objeto o : r.sinalizacaoDaRodovia(t).parte2R()) {
						if (f.test(o)) {
							saida.add(new Achado(new double[] {o.x() + 0.5, o.y(), o.z() + 0.5}, yawDoRumo(o.rumo()), "o abrigo da beira da rodovia ("
									+ o.estado() + ") perto d" + daCidade, 0));
						}
					}
				}
			}
		} else if (cena.equals("calcada")) {
			calcadas(r, c, saida, daCidade);
		} else if (cena.equals("praca_pedra")) {
			if (!metropole) {
				for (Predio p : r.planta(c).predios()) {
					int pedra = p.tipo() == Predio.Tipo.PRACA ? CalcadaDosLotes.pedraDaPraca(p.semente()) : -1;
					if (pedra >= 0) {
						saida.add(new Achado(new double[] {(p.x0() + p.x1() + 1) / 2.0, p.piso() + 1, (p.z0() + p.z1() + 1) / 2.0}, yawDaFrente(p.frente()),
								"a praça de pedra portuguesa (" + (pedra == CalcadaDosLotes.PEDRA_ONDAS ? "as ondas" : "a geométrica") + ") d" + daCidade, 0));
					}
				}
			}
		} else if (cena.equals("rotatoria_pedra")) {
			Rotatoria rot = metropole ? r.plantaDaMetropole(c).rotatoria() : null;
			if (rot != null && CalcadaDosLotes.pedraDaRotatoria(rot.semente()) >= 0) {
				for (int d = rot.calcada() + 8; d > rot.pista(); d--) {
					if (rot.zona(rot.cx() + d, rot.cz() + d) == Rotatoria.Zona.CANTO) {
						Rotatoria.Coluna col = rot.coluna(rot.cx() + d, rot.cz() + d);
						double y = col == null ? 64 : col.topo();
						saida.add(new Achado(new double[] {rot.cx() + d + 0.5, y, rot.cz() + d + 0.5}, Trens.rumo(-1, -1), "o canto de pedra portuguesa da "
								+ "rotatória d" + daCidade, 0));
						break;
					}
				}
			}
		} else if (DO_METRO.contains(cena)) {
			PlantaDoMetro m = metropole ? r.plantaDaMetropole(c).metro() : null;
			if (m != null) {
				for (PlanoDoMetro.Peca2R q : PlanoDoMetro.pecasDa2R(m)) {
					boolean serve = switch (cena) {
						case "sanfonado_fechado" -> q.tipo().equals("sanfonado") && q.estado() == PlanoDoMetro.FECHADO;
						case "sanfonado_arrombado" -> q.tipo().equals("sanfonado") && q.estado() == PlanoDoMetro.ARROMBADO;
						case "sanfonado_caido" -> q.tipo().equals("sanfonado") && q.estado() == PlanoDoMetro.CAIDO;
						// a máquina com a frente (a inteira ou a da tela estilhaçada)
						case "maquina_inteira" -> q.tipo().equals("maquina") && q.estado() <= 1;
						default -> q.tipo().equals(cena);
					};
					if (serve) {
						saida.add(new Achado(new double[] {q.x() + 0.5, q.y(), q.z() + 0.5}, Trens.rumo(q.fx(), q.fz()), String.format(Locale.ROOT,
								"%s (estado %d) da estação %d do metrô d%s", q.tipo(), q.estado(), q.estacao(), daCidade), 0));
					}
				}
			}
		} else {
			predios(r, c, cena, saida, daCidade);
		}
		return saida;
	}

	/** A calçada de cada lote: três pedaços seguidos de um lado da rua, de materiais diferentes e nenhum o cimentado; o ponto é o do meio. */
	private static void calcadas(Rodovias r, Povoado c, List<Achado> saida, String daCidade) {
		CalcadaDosLotes cl = CalcadaDosLotes.da(r, c);
		List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
		for (Trecho t : ruas) {
			int ux = Integer.signum(t.b().x() - t.a().x());
			int uz = Integer.signum(t.b().z() - t.a().z());
			int oF = (int) Math.ceil(t.via().meiaPista) + 1;
			for (int lado = -1; lado <= 1; lado += 2) {
				List<double[]> ps = cl.pedacos(t, lado);
				for (int i = 1; i + 1 < ps.size(); i++) {
					double[] a = ps.get(i - 1);
					double[] b = ps.get(i);
					double[] d = ps.get(i + 1);
					boolean seguidos = b[0] - a[1] < 2 && d[0] - b[1] < 2;
					// as famílias diferentes (os 12 ladrilhos são um só: o desenho e a cor mudam, o material não)
					double fa = a[2] < 12 ? 0 : a[2];
					double fb = b[2] < 12 ? 0 : b[2];
					double fd = d[2] < 12 ? 0 : d[2];
					boolean diferentes = fa != fb && fb != fd && fa != fd;
					boolean semCimentado = a[2] != CalcadaDosLotes.CIMENTADO && b[2] != CalcadaDosLotes.CIMENTADO && d[2] != CalcadaDosLotes.CIMENTADO;
					double s = (b[0] + b[1]) / 2;
					if (!seguidos || !diferentes || !semCimentado || s < 4 || s > t.comprimento() - 4) {
						continue;
					}
					int x = t.a().x() + (int) Math.round(ux * s) - uz * lado * oF;
					int z = t.a().z() + (int) Math.round(uz * s) + ux * lado * oF;
					double y = Leito.topoDaCalcada(r.desgaste(), x, z, r.greide().altura(t, s));
					// a frente da calçada é a rua
					saida.add(new Achado(new double[] {x + 0.5, y, z + 0.5}, Trens.rumo(uz * lado, -ux * lado), String.format(Locale.ROOT,
							"a calçada de três lotes (os materiais %.0f, %.0f, %.0f) d%s", a[2], b[2], d[2], daCidade), 0));
					i += 2;
				}
			}
		}
	}

	/**
	 * As peças da 2R no quartel e na delegacia, no MUNDO (o Volume do Rodovias, com o estrago: a 1ª rodada de fotos, 30/10/2026, mirou a
	 * sirene do desenho cru numa torre que o estrago tinha levado): o poste de descida (o pé dele) e a sirene pelas peças; o andar de cima da
	 * delegacia pela PORTA de um cômodo (a parede nova do desenho cru contra o da regra de antes, ainda de pé no mundo, com o vão da porta).
	 */
	private static void predios(Rodovias r, Povoado c, String cena, List<Achado> saida, String daCidade) {
		boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
		List<Predio> predios = metropole ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
		List<com.devilsden.ruinas.cidade.Explosao> explosoes = metropole ? r.plantaDaMetropole(c).explosoes() : r.planta(c).explosoes();
		for (Predio p : predios) {
			boolean quartel = p.tipo() == Predio.Tipo.BOMBEIROS && !cena.equals("delegacia_de_cima");
			boolean delegacia = p.tipo() == Predio.Tipo.DELEGACIA && cena.equals("delegacia_de_cima") && p.andares() >= 2;
			if (!quartel && !delegacia) {
				continue;
			}
			Volume mundo = r.volume(p, explosoes);
			int[] alvo = null;
			int pecas = 0;
			if (quartel) {
				for (int x = 0; x < mundo.largura && alvo == null; x++) {
					for (int z = 0; z < mundo.profundidade && alvo == null; z++) {
						for (int y = 0; y < mundo.altura; y++) {
							String n = mundo.em(x, y, z).name();
							boolean serve = cena.equals("poste_de_descida") ? n.equals("DESCIDA_TAPETE") || n.equals("DESCIDA_SO_TAPETE") : n.startsWith("SIRENE_");
							if (serve) {
								alvo = new int[] {x, y, z};
								pecas++;
								break;
							}
						}
					}
				}
			} else {
				Volume hoje = Arquiteto.desenhoCru(p).volume();
				Volume antes = RegraDa2R.naRegraDeAntes(() -> Arquiteto.desenhoCru(p).volume());
				int y = Predio.ALTURA_DO_ANDAR + 1;
				// a porta: a célula de ar entre duas paredes novas na mesma linha, com o ar dos dois lados dela no mundo
				for (int x = 1; x + 1 < hoje.largura && alvo == null; x++) {
					for (int z = 1; z + 1 < hoje.profundidade && alvo == null; z++) {
						boolean novaX = nova(hoje, antes, x - 1, y, z) && nova(hoje, antes, x + 1, y, z);
						boolean novaZ = nova(hoje, antes, x, y, z - 1) && nova(hoje, antes, x, y, z + 1);
						// a parede corre em x (novaX): passa-se pela porta em z, e o ar dos dois lados dela é em z; e o contrário
						int px = novaX ? 0 : 1;
						int pz = novaX ? 1 : 0;
						if ((novaX || novaZ) && mundo.em(x, y, z) == Peca.AR && mundo.em(x - px, y, z - pz) == Peca.AR && mundo.em(x + px, y, z + pz) == Peca.AR
								&& mundo.em(x + pz, y, z + px) == Peca.PAREDE) {
							alvo = new int[] {x, y, z, novaX ? 1 : 0};
						}
					}
				}
				pecas = alvo == null ? 0 : 1;
			}
			if (alvo == null) {
				continue;
			}
			// a frente: a rua do prédio; na porta, olhando através dela (a parede corre em x: a câmera em z)
			float rumo = alvo.length > 3 ? (alvo[3] == 1 ? Trens.rumo(0, 1) : Trens.rumo(1, 0)) : yawDaFrente(p.frente());
			saida.add(new Achado(new double[] {p.x0() + alvo[0] + 0.5, p.piso() + alvo[1], p.z0() + alvo[2] + 0.5}, rumo, String.format(Locale.ROOT,
					"%s n%s %d×%d d%s (%d)", cena.replace('_', ' '), quartel ? "o quartel" : "a delegacia", p.x1() - p.x0() + 1, p.z1() - p.z0() + 1,
					daCidade, pecas), 0));
		}
	}

	/** A célula é parede no desenho cru de hoje e não era na regra de antes (a parede nova da 2R)? */
	private static boolean nova(Volume hoje, Volume antes, int x, int y, int z) {
		return hoje.em(x, y, z) == Peca.PAREDE && antes.em(x, y, z) != Peca.PAREDE;
	}

	/** As coisas da CENA nas cidades a até 'raio' de (px, pz), da mais perto para a mais longe (a cidade mais perto primeiro, até bastar). */
	static List<Achado> achar(Rodovias r, String cena, int px, int pz, int raio, int bastam) {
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
				// a cidade seguinte só entra se o círculo dela chega mais perto que a última achada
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

	/** A busca que alarga: 2.000, 6.000, 16.000 e 32.000, até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<Achado> nasBuscas(Rodovias r, String cena, int px, int pz, int indice) {
		List<Achado> achados = List.of();
		for (int raio : ALCANCES) {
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
		List<Achado> achados = nasBuscas(r, cena, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + cena + ") a até " + ALCANCES[ALCANCES.length - 1] + " blocos";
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
		String texto = String.format(Locale.ROOT, "[dd] rua2r (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(), a.ponto()[0],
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
		for (String cena : cenas()) {
			List<Achado> l = achar(r, cena, px, pz, raio, Integer.MAX_VALUE);
			n.put(cena, l.size());
			if (!l.isEmpty()) {
				Achado a = l.get(0);
				maisPerto.put(cena, String.format(Locale.ROOT, "(%.0f, %.0f, %.0f) a %.0f", a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia()));
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] rua2r a até %d de (%d, %d): %s; as mais perto %s", raio, px, pz, n, new TreeMap<>(maisPerto));
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
