package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.estrada.FerroviaNoChao;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Arrancado;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Ponte;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Tunel;
import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Plano;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da ferrovia construída (M4A1a, rodada 2), debaixo de {@code /dd ferrovia}:
 * <pre>
 * /dd ferrovia ir TIPO INDICE VISTA DIST ALT   a câmera a DIST blocos do lugar (o INDICE-ésimo mais perto do TIPO), ALT
 *                                              blocos acima do topo do lastro dele, olhando para ele
 * /dd ferrovia contar RAIO NOME                a contagem da ferrovia a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                              saida/NOME/ferrovia_contagem.json: os km de cada obra, as passagens por tipo,
 *                                              as colunas que o plano constrói (por obra, por faixa, os donos por estado),
 *                                              os trilhos soltos, as sinalizações e o custo
 * </pre>
 * TIPO: patio (o meio do pátio), passagem (ou nivel: o cruzamento de nível), por_cima, por_baixo, cortada, tunel (a boca),
 * viaduto, trelica, vao_caido, boca_entulhada, ramal (a agulha), para_choque, reta (o meio de uma perna reta em x ou z),
 * diagonal, curva (o meio de uma corda) e arrancado (o meio de um pedaço arrancado). Desde a via contínua (o ajuste do dono de
 * 07/10/2026): rampa (o meio de um trecho de leito subindo a 80% ou mais da subida máxima por 64 blocos), rampa_curva (o mesmo
 * numa corda), divisa (a borda de um passo numa rampa onde o dono muda de bloco: o trilho de cima emenda no de baixo) e
 * crista (a virada do greide linear, o topo de uma lombada ou o fundo de um vale, com a curva vertical). Desde o lastro contínuo
 * (08/10/2026): so_lastro (o meio de um pedaço arrancado só com o lastro numa reta ou diagonal, com o lastro subindo 2 px ou
 * mais de uma ponta à outra: onde as camadas de antes faziam o degrau) e so_lastro_curva (o mesmo numa corda: a curva
 * arrancada fica sempre só com o lastro); da revisão dele, cortada_beira (na passagem cortada, de cada lado, o primeiro dono da
 * beira da rodovia: a laje do só o lastro acaba e ficam as camadas, para a laje não passar por cima do talude da rodovia).
 * Desde a beira da via (08/10/2026): rampa_diagonal (o mesmo que a rampa, numa perna diagonal: ali a coroa de fora do dono
 * aparece além da laje, e o ombro e a berma correm em zigue-zague; o lastro e o cascalho inclinados, sem as marcas de 2 px);
 * as outras rampas, o so_lastro e o cortada_beira também mostram a beira nova.
 * Desde o M4A1b, também os do terminal de
 * carga e das estações (galpao, terminal, conteineres, portico, estacao, parada) e o /dd ferrovia carga: CargaNaFerrovia; e os
 * trens e as máquinas no lugar (trem, parado, vagao_solto, descarrilado, sanfona, na_linha, empilhadeira, reach_stacker,
 * auto_de_linha): TrensNaFerrovia. Desde o ajuste do M4A1 (07/10/2026), a logística (paleteira, pallet, mercado_paleteira,
 * mercado_pallet): LogisticaNaFerrovia.
 * VISTA, em volta do lugar: ao_longo (de trás, ao longo da via), contra (de frente), lado, outro_lado, diagonal e cima.
 * Procura nos trilhos a até 1.500 blocos e, se não acha, a até 6.000. Como o ir_carro: o voo e o teleporte do jogador.
 */
final class IrNaFerrovia {
	/** Um lugar da ferrovia: o trilho, a estação, o que é e a distância até quem chamou. */
	private record Lugar(Trilho trilho, double estacao, String tipo, double distancia) {
	}

	private static final List<String> TIPOS = List.of("patio", "passagem", "nivel", "por_cima", "por_baixo", "cortada", "tunel", "viaduto", "trelica",
			"vao_caido", "boca_entulhada", "ramal", "para_choque", "reta", "diagonal", "curva", "arrancado", "so_lastro", "so_lastro_curva", "cortada_beira",
			"rampa", "rampa_curva", "rampa_diagonal", "divisa", "crista");
	/** Os lugares do M4A1b (o terminal de carga e as estações), que não são estações de um trilho: CargaNaFerrovia. */
	private static final List<String> DO_TERMINAL = CargaNaFerrovia.TIPOS;

	private IrNaFerrovia() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("ferrovia")
				.then(Commands.literal("ir")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200))
																.executes(IrNaFerrovia::ir)))))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 4096))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNaFerrovia::contar))))
				.then(Commands.literal("carga")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 16384))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(CargaNaFerrovia::carga))))));
	}

	/** Os lugares do TIPO nos trilhos a até 'raio' de (px, pz), do mais perto ao mais longe. */
	private static List<Lugar> lugares(FerroviaNoChao f, Rodovias rodovias, String tipo, int px, int pz, int raio) {
		List<Lugar> saida = new ArrayList<>();
		for (Trilho t : rodovias.ferrovias().trilhosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			double comprimento = t.trecho().comprimento();
			List<Double> estacoes = new ArrayList<>();
			switch (tipo) {
				case "patio" -> {
					if (t.papel() == Papel.PATIO && t.ordem() == 1) {
						estacoes.add(comprimento / 2);
					}
				}
				case "ramal" -> {
					if (t.papel() == Papel.RAMAL) {
						estacoes.add(0.0);
					}
				}
				case "para_choque" -> {
					if (t.papel() != Papel.LINHA) {
						estacoes.add(comprimento);
					}
				}
				case "rampa", "rampa_curva", "rampa_diagonal", "divisa", "crista" -> {
					if (t.papel() != Papel.PATIO) {
						estacoes.addAll(daRampa(f.obras(t), t, tipo));
					}
				}
				case "reta", "diagonal", "curva" -> {
					if (t.papel() == Papel.PATIO) {
						break;
					}
					for (Perna p : t.pernas()) {
						boolean serve = tipo.equals("reta") ? p.rumo() % 8 == 0 : tipo.equals("diagonal") ? p.rumo() % 8 == 4 : p.rumo() % 4 != 0;
						if (serve && p.comprimento() >= 12) {
							estacoes.add(p.s0() + p.comprimento() / 2);
						}
					}
				}
				default -> {
					if (t.papel() == Papel.PATIO) {
						break;
					}
					ObrasDoTrilho o = f.obras(t);
					switch (tipo) {
						case "passagem", "nivel", "por_cima", "por_baixo", "cortada" -> {
							PerfilDoTrilho.Tipo procurado = switch (tipo) {
								case "por_cima" -> PerfilDoTrilho.Tipo.POR_CIMA;
								case "por_baixo" -> PerfilDoTrilho.Tipo.POR_BAIXO;
								case "cortada" -> PerfilDoTrilho.Tipo.CORTADA;
								default -> PerfilDoTrilho.Tipo.NIVEL;
							};
							for (Zona z : o.zonas()) {
								if (z.tipo() == procurado) {
									estacoes.add(z.sTrilho());
								}
							}
						}
						case "tunel" -> o.tuneis().forEach(tu -> estacoes.add(tu.s0()));
						case "boca_entulhada" -> {
							for (Tunel tu : o.tuneis()) {
								if (tu.entulhoA() > 0) {
									estacoes.add(tu.s0());
								}
								if (tu.entulhoB() > 0) {
									estacoes.add(tu.s1());
								}
							}
						}
						case "viaduto", "trelica" -> {
							for (Ponte p : o.pontes()) {
								if (p.trelica() == tipo.equals("trelica")) {
									estacoes.add((p.s0() + p.s1()) / 2);
								}
							}
						}
						case "vao_caido" -> {
							for (Ponte p : o.pontes()) {
								for (int i = 0; i < p.caidos().length; i++) {
									if (p.caidos()[i]) {
										estacoes.add((p.apoios()[i] + p.apoios()[i + 1]) / 2);
									}
								}
							}
						}
						case "arrancado" -> {
							for (Arrancado a : o.arrancados()) {
								double meio = (a.s0() + a.s1()) / 2;
								if (o.arrancado(meio) != null && o.ponte(meio) == null && o.tunel(meio) == null) {
									estacoes.add(meio);
								}
							}
						}
						case "so_lastro", "so_lastro_curva" -> {
							// o lastro contínuo (08/10/2026): o meio de um pedaço arrancado só com o lastro (na reta, ou a curva, que
							// arrancada fica sempre só com o lastro), numa rampa: o lastro sobe 2 px ou mais de uma ponta à outra, onde as
							// camadas de antes faziam o degrau
							for (Arrancado a : o.arrancados()) {
								double meio = (a.s0() + a.s1()) / 2;
								if (o.arrancado(meio) == null || o.ponte(meio) != null || o.tunel(meio) != null) {
									continue;
								}
								boolean corda = com.devilsden.ruinas.povoado.Desenho.passo(t, meio).rumoQueSai() % 4 != 0;
								if (corda != tipo.equals("so_lastro_curva") || !corda && a.soDormentes()) {
									continue;
								}
								if (Math.abs(o.topoNaBorda(a.s1()) - o.topoNaBorda(a.s0())) >= 2) {
									estacoes.add(meio);
								}
							}
						}
						case "cortada_beira" -> {
							// a beira da rodovia na passagem cortada (⛑ 08/10/2026, a revisão do lastro contínuo): de cada lado, o
							// primeiro dono, vindo de fora, cuja laje passaria por cima da faixa ou do talude da rodovia (ali, as
							// camadas): a emenda da laje do só o lastro com as camadas da beira
							for (Zona z : o.zonas()) {
								if (z.tipo() != PerfilDoTrilho.Tipo.CORTADA || z.deTrilho()) {
									continue;
								}
								for (int lado = -1; lado <= 1; lado += 2) {
									for (double s = z.sTrilho() + lado * (z.zona() + PlanoDaFerrovia.CORTADA_SO_LASTRO); lado * (s - z.sTrilho()) > 0; s -= lado * 0.5) {
										com.devilsden.ruinas.povoado.Desenho.Dono d = s <= 0 || s >= comprimento ? null : donoNaEstacao(t, s);
										if (d != null && PlanoDaFerrovia.lajeNaRodovia(o, s, d)) {
											estacoes.add(d.estacao());
											break;
										}
									}
								}
							}
						}
						default -> {
						}
					}
				}
			}
			for (double s : estacoes) {
				double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
				double d = Math.hypot(p[0] - px, p[1] - pz);
				if (d <= raio) {
					saida.add(new Lugar(t, s, tipo, d));
				}
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	/** O dono do trilho cujo passo fica mais perto da estação (os donos em volta do ponto dela), ou null. */
	private static com.devilsden.ruinas.povoado.Desenho.Dono donoNaEstacao(Trilho t, double s) {
		double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
		int x = (int) Math.floor(p[0]);
		int z = (int) Math.floor(p[1]);
		com.devilsden.ruinas.povoado.Desenho.Dono melhor = null;
		for (com.devilsden.ruinas.povoado.Desenho.Dono d : com.devilsden.ruinas.povoado.Desenho.donos(t, x - 2, z - 2, x + 2, z + 2)) {
			if (melhor == null || Math.abs(d.estacao() - s) < Math.abs(melhor.estacao() - s)) {
				melhor = d;
			}
		}
		return melhor;
	}

	/**
	 * Os lugares da via contínua num trilho (estações): a RAMPA (o leito subindo a 80% ou mais da subida máxima nos 64
	 * blocos em volta, um a cada 200), a mesma numa corda (RAMPA_CURVA) ou numa diagonal (RAMPA_DIAGONAL, a beira da via,
	 * 08/10/2026), a DIVISA (a borda de um passo, numa rampa, em que o
	 * dono muda de bloco: GeometriaDoTrilho.linhaDoDono) e a CRISTA (as viradas do greide, FioEsticado.viradas). Fora das
	 * zonas de passagem e das pontas.
	 */
	private static List<Double> daRampa(ObrasDoTrilho o, Trilho t, String tipo) {
		List<Double> saida = new ArrayList<>();
		double l = t.trecho().comprimento();
		double sub = t.papel() == Papel.RAMAL ? com.devilsden.ruinas.povoado.Ferrovias.SUBIDA_RAMAL : com.devilsden.ruinas.povoado.Ferrovias.SUBIDA_LINHA;
		if (tipo.equals("crista")) {
			int n = (int) Math.floor(l);
			double[] s = new double[n + 1];
			double[] h = new double[n + 1];
			for (int i = 0; i <= n; i++) {
				s[i] = i;
				h[i] = o.alturaDaVia(i);
			}
			for (double v : com.devilsden.ruinas.estrada.FioEsticado.viradas(s, h, 1 / 32.0)) {
				if (v > 100 && v < l - 100 && o.zona(v) == null) {
					saida.add(v);
				}
			}
			return saida;
		}
		double ultima = Double.NEGATIVE_INFINITY;
		for (double s = 100; s < l - 100; s += 4) {
			if (o.zona(s) != null || o.perfil().obra(s) != PerfilDoTrilho.Obra.LEITO) {
				continue;
			}
			double g = (o.alturaDaVia(s + 32) - o.alturaDaVia(s - 32)) / 64;
			if (Math.abs(g) < 0.8 * sub) {
				continue;
			}
			com.devilsden.ruinas.povoado.Desenho.Passo p = com.devilsden.ruinas.povoado.Desenho.passo(t, s);
			boolean corda = p.rumoQueSai() % 4 != 0;
			boolean diagonal = p.rumoQueSai() % 8 == 4;
			if (tipo.equals("rampa_diagonal") ? !diagonal : tipo.equals("rampa_curva") != corda && !tipo.equals("divisa")) {
				continue;
			}
			if (tipo.equals("divisa")) {
				int a = com.devilsden.ruinas.estrada.GeometriaDoTrilho.linhaDoDono(o.topoNaBorda(p.de()));
				int b = com.devilsden.ruinas.estrada.GeometriaDoTrilho.linhaDoDono(o.topoNaBorda(p.ate()));
				if (a == b || p.ate() - ultima < 200) {
					continue;
				}
				saida.add(p.ate());
				ultima = p.ate();
				continue;
			}
			if (s - ultima >= 200) {
				saida.add(s);
				ultima = s;
			}
		}
		return saida;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		FerroviaNoChao f = rodovias.ferroviaNoChao();
		String tipo = StringArgumentType.getString(ctx, "tipo");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (DO_TERMINAL.contains(tipo)) {
			return CargaNaFerrovia.ir(ctx, jogador, rodovias, tipo, indice, vista);
		}
		if (TrensNaFerrovia.TIPOS.contains(tipo)) {
			return TrensNaFerrovia.ir(ctx, jogador, rodovias, tipo, indice, vista);
		}
		if (LogisticaNaFerrovia.TIPOS.contains(tipo)) {
			return LogisticaNaFerrovia.ir(ctx, jogador, rodovias, tipo, indice, vista);
		}
		if (!TIPOS.contains(tipo)) {
			ctx.getSource().sendFailure(Component.literal("[dd] tipo desconhecido: " + tipo + " (" + String.join(", ", TIPOS) + ", "
					+ String.join(", ", DO_TERMINAL) + ", " + String.join(", ", TrensNaFerrovia.TIPOS) + ", " + String.join(", ", LogisticaNaFerrovia.TIPOS)
					+ ")"));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Lugar> achados = lugares(f, rodovias, tipo, px, pz, 1500);
		if (achados.size() <= indice) {
			achados = lugares(f, rodovias, tipo, px, pz, 6000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") na ferrovia a até 6000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Lugar l = achados.get(indice);
		Trilho t = l.trilho();
		double[] alvo = Povoados.pontoNaEstacao(t.trecho(), l.estacao());
		double[] d = Povoados.direcaoNaEstacao(t.trecho(), l.estacao());
		double nx = -d[1];
		double nz = d[0];
		double[] para = switch (vista) {
			case "contra" -> new double[] {d[0], d[1]};
			case "lado" -> new double[] {nx, nz};
			case "outro_lado" -> new double[] {-nx, -nz};
			case "diagonal" -> new double[] {(-d[0] + nx) / Math.sqrt(2), (-d[1] + nz) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {-d[0], -d[1]};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoY = rodovias.perfilDoTrilho().altura(t, l.estacao());
		double camX = alvo[0] + para[0] * distancia;
		double camZ = alvo[1] + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		camY = Math.max(camY, rodovias.greide().chaoEm((int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		double horizontal = Math.hypot(alvo[0] - camX, alvo[1] - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? (float) Math.toDegrees(Math.atan2(-d[0], d[1]))
				: (float) Math.toDegrees(Math.atan2(-(alvo[0] - camX), alvo[1] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] ferrovia (%s) %d: %s de semente %d, estação %.1f de %.1f, em (%.1f, %.2f, %.1f), %.0f blocos daqui",
				tipo, indice, t.papel().name().toLowerCase(Locale.ROOT), t.semente(), l.estacao(), t.trecho().comprimento(), alvo[0], alvoY, alvo[1],
				l.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		FerroviaNoChao f = rodovias.ferroviaNoChao();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int px = centro.getX();
		int pz = centro.getZ();
		long inicio = System.nanoTime();
		String custoAntes = rodovias.custo();
		Map<String, Double> km = new TreeMap<>();
		Map<String, Integer> passagens = new TreeMap<>();
		Map<String, Integer> pontes = new TreeMap<>();
		int tuneis = 0;
		int bocasEntulhadas = 0;
		int desabamentos = 0;
		int arrancados = 0;
		for (Trilho t : rodovias.ferrovias().trilhosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			km.merge("papel_" + t.papel().name().toLowerCase(Locale.ROOT), t.trecho().comprimento() / 1000, Double::sum);
			ObrasDoTrilho o = f.obras(t);
			for (PerfilDoTrilho.TrechoDeObra ob : o.perfil().obras()) {
				km.merge("obra_" + ob.obra().name().toLowerCase(Locale.ROOT), (ob.s1() - ob.s0()) / 1000, Double::sum);
			}
			for (Ponte p : o.pontes()) {
				String nomeDaPonte = p.trelica() ? "trelica" : p.sobreRodovia() ? "viaduto_sobre_rodovia" : "viaduto";
				pontes.merge(nomeDaPonte, 1, Integer::sum);
				km.merge("ponte_" + nomeDaPonte, (p.s1() - p.s0()) / 1000, Double::sum);
				for (boolean c : p.caidos()) {
					pontes.merge("vaos_caidos", c ? 1 : 0, Integer::sum);
				}
				pontes.merge("vaos", p.caidos().length, Integer::sum);
			}
			for (Tunel tu : o.tuneis()) {
				tuneis++;
				bocasEntulhadas += (tu.entulhoA() > 0 ? 1 : 0) + (tu.entulhoB() > 0 ? 1 : 0);
				desabamentos += tu.desabamentos().size();
			}
			for (Zona z : o.zonas()) {
				passagens.merge((z.deTrilho() ? "trilho_" : "") + z.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			arrancados += o.arrancados().size();
		}
		// o plano de cada chunk do quadrado: as colunas que a construção põe
		Map<String, Integer> porObra = new TreeMap<>();
		Map<String, Integer> porFaixa = new TreeMap<>();
		Map<String, Integer> donos = new TreeMap<>();
		Map<String, Integer> naRodovia = new TreeMap<>();
		int soltos = 0;
		int sinalizacoes = 0;
		int chunks = 0;
		for (int cx = Math.floorDiv(px - raio, 16); cx <= Math.floorDiv(px + raio, 16); cx++) {
			for (int cz = Math.floorDiv(pz - raio, 16); cz <= Math.floorDiv(pz + raio, 16); cz++) {
				int x0 = cx * 16;
				int z0 = cz * 16;
				Plano p = PlanoDaFerrovia.doChunk(f, x0, z0, PlanoDaFerrovia.rodovias(rodovias.povoados(), rodovias.greide(), x0, z0));
				if (p.vazio()) {
					continue;
				}
				chunks++;
				for (Coluna c : p.colunas()) {
					porObra.merge(c.obra().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					porFaixa.merge(c.faixa().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					if (c.dono()) {
						donos.merge(c.estado().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					}
					if (c.cruza() != PlanoDaFerrovia.Cruza.NADA) {
						naRodovia.merge(c.cruza().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					}
				}
				soltos += p.soltos().size();
				sinalizacoes += p.sinalizacoes().size();
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		Map<String, Double> kmArredondado = new TreeMap<>();
		km.forEach((k, v) -> kmArredondado.put(k, Math.round(v * 100) / 100.0));
		json.put("km", kmArredondado);
		json.put("passagens", passagens);
		json.put("pontes", pontes);
		json.put("tuneis", Map.of("tuneis", tuneis, "bocas_entulhadas", bocasEntulhadas, "desabamentos", desabamentos));
		json.put("pedacos_arrancados", arrancados);
		Map<String, Object> plano = new LinkedHashMap<>();
		plano.put("chunks_com_ferrovia", chunks);
		plano.put("colunas_por_obra", porObra);
		plano.put("colunas_por_faixa", porFaixa);
		plano.put("donos_por_estado", donos);
		plano.put("colunas_na_rodovia", naRodovia);
		plano.put("trilhos_soltos", soltos);
		plano.put("sinalizacoes_por_chunk", sinalizacoes);
		json.put("plano", plano);
		json.put("custo_antes", custoAntes);
		json.put("custo_depois", rodovias.custo());
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("ferrovia_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] ferrovia contar '%s' (raio %d): km %s; passagens %s; pontes %s; %d túneis; %d chunks, colunas %s; %.1f s",
				nome, raio, kmArredondado, passagens, pontes, tuneis, chunks, porObra, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
