package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.militar.QuedasDeHelicoptero;
import com.devilsden.ruinas.povoado.Povoados;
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
 * A câmera e a contagem da FRENTE 2B DA DECORAÇÃO PARTE 3 (as bases por fora, 30/10/2026; proposta do agente):
 * <pre>
 * /dd campanha ir CENA INDICE VISTA DIST ALT   a câmera a DIST da coisa (a INDICE-ésima mais perto), ALT acima dela
 * /dd campanha contar RAIO                     o que a frente pôs a até RAIO (no log e no chat)
 * </pre>
 * CENA: os marcos das bases (mastro, mastro_partido, mastro_caido, sala_de_radio, parabolica, parabolica_rachada, radar, radar_tombado,
 * barraca_grande, barraca_hospital, barraca_comando, barraca_dormitorio, barraca_arriada, barraca_rasgada, acampamento_desmontado,
 * ninho_com_rede, casamata_com_rede, ouricos_da_portaria, rede_no_patio e barraca_inteira, a de pé sem estrago); os dos bloqueios (rompido, ouricos, rede_no_bloqueio,
 * gerador_no_bloqueio, desmontado_no_bloqueio: o acampamento do bloqueio com a lona dobrada); a queda do helicóptero (queda, e pelo jeito:
 * queda_de_lado, queda_capotado, queda_de_nariz, queda_com_rede). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima.
 * A busca vai a 4.000, 16.000, 32.000 e 64.000 blocos (a queda é raríssima: 1 em ~6 bases), até achar o INDICE-ésimo.
 */
final class IrNaCampanha {
	static final List<String> DAS_BASES = List.of("mastro", "mastro_partido", "mastro_caido", "sala_de_radio", "parabolica", "parabolica_rachada", "radar",
			"radar_tombado", "barraca_grande", "barraca_hospital", "barraca_comando", "barraca_dormitorio", "barraca_arriada", "barraca_rasgada",
			"acampamento_desmontado", "ninho_com_rede", "casamata_com_rede", "ouricos_da_portaria", "rede_no_patio", "barraca_inteira");
	static final List<String> DOS_BLOQUEIOS = List.of("rompido", "ouricos", "rede_no_bloqueio", "gerador_no_bloqueio", "desmontado_no_bloqueio");
	static final List<String> DAS_QUEDAS = List.of("queda", "queda_de_lado", "queda_capotado", "queda_de_nariz", "queda_com_rede");
	static final int[] ALCANCES = {4000, 16000, 32000, 64000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	/** Uma coisa achada: o ponto {x, y, z}, o rumo (a frente) e o texto. */
	record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaCampanha() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		List<String> cenas = new ArrayList<>(DAS_BASES);
		cenas.addAll(DOS_BLOQUEIOS);
		cenas.addAll(DAS_QUEDAS);
		for (String cena : cenas) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("campanha").then(ir).then(Commands.literal("contar")
				.then(Commands.argument("raio", IntegerArgumentType.integer(64, 64000)).executes(IrNaCampanha::contar)))));
	}

	/** As coisas da CENA a até 'raio' de (px, pz), da mais perto para a mais longe. */
	static List<Achado> achar(Rodovias r, String cena, int px, int pz, int raio) {
		BasesDoMundo m = BasesDoMundo.de(r);
		List<Achado> saida = new ArrayList<>();
		if (DAS_BASES.contains(cena)) {
			for (PlantaDaBase p : m.perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				// a barraca INTEIRA (a 1ª rodada de fotos, 30/10/2026: as duas que a busca achou eram arriadas): a barraca grande sem o marco da
				// arriada nem o da rasgada no mesmo lugar
				java.util.Set<String> estragadas = new java.util.HashSet<>();
				for (PlantaDaBase.Marco k : p.marcos()) {
					if (k.nome().equals("barraca_arriada") || k.nome().equals("barraca_rasgada")) {
						estragadas.add(Math.round(k.x()) + "," + Math.round(k.z()));
					}
				}
				for (PlantaDaBase.Marco k : p.marcos()) {
					boolean inteira = cena.equals("barraca_inteira") && k.nome().equals("barraca_grande")
							&& !estragadas.contains(Math.round(k.x()) + "," + Math.round(k.z()));
					if (k.nome().equals(cena) || inteira) {
						saida.add(new Achado(new double[] {k.x(), k.y(), k.z()}, k.rumo(), String.format(Locale.ROOT, "a base (%s) da metrópole (%d, %d)",
								p.sitio().porte().name().toLowerCase(Locale.ROOT), p.sitio().cidade().x(), p.sitio().cidade().z()), 0));
					}
				}
			}
		} else if (DOS_BLOQUEIOS.contains(cena)) {
			for (BloqueiosMilitares.Bloqueio b : m.bloqueiosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				double[] ponto = noBloqueio(b, cena);
				if (ponto == null) {
					continue;
				}
				float rumo = 0;
				if (b.t() != null) {
					double[] d = Povoados.direcaoNaEstacao(b.t(), b.estacao());
					rumo = Trens.rumo(d[0], d[1]);
				}
				saida.add(new Achado(ponto, rumo, String.format(Locale.ROOT, "o bloqueio militar (%s) da metrópole (%d, %d)%s", b.onde(), b.cidade().x(),
						b.cidade().z(), b.rompido() ? ", rompido" : ""), 0));
			}
		} else {
			QuedasDeHelicoptero qs = QuedasDeHelicoptero.de(r);
			for (QuedasDeHelicoptero.Queda q : qs.perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				String jeito = q.jeito().name().toLowerCase(Locale.ROOT);
				if (!cena.equals("queda") && !cena.equals("queda_" + jeito)) {
					continue;
				}
				saida.add(new Achado(new double[] {q.x() + 0.5, q.y() + 1, q.z() + 0.5}, q.rumo(), String.format(Locale.ROOT,
						"a queda do helicóptero (%s, o sulco de %d%s)", jeito.replace('_', ' '), q.sulco(), q.radio() ? ", o rádio largado" : ""), 0));
			}
		}
		List<Achado> ordenados = new ArrayList<>();
		for (Achado a : saida) {
			ordenados.add(new Achado(a.ponto(), a.rumo(), a.texto(), Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz)));
		}
		ordenados.removeIf(a -> a.distancia() > raio);
		ordenados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return ordenados;
	}

	/** O ponto da coisa do bloqueio (ou null se o bloqueio não tem). */
	static double[] noBloqueio(BloqueiosMilitares.Bloqueio b, String cena) {
		double[] meio = {b.x() + 0.5, b.y() + 1, b.z() + 0.5};
		switch (cena) {
			case "rompido":
				return b.rompido() ? meio : null;
			case "ouricos", "rede_no_bloqueio", "gerador_no_bloqueio": {
				Material m = cena.equals("ouricos") ? Material.OURICO : cena.equals("rede_no_bloqueio") ? Material.REDE : Material.GERADOR;
				for (BloqueiosMilitares.Peca q : b.pecas()) {
					if (q.m() == m) {
						return new double[] {q.x() + 0.5, b.y() + 1, q.z() + 0.5};
					}
				}
				return null;
			}
			default: {
				for (Colocada a : b.acampamentos()) {
					Obra.Pronta o = a.obra();
					for (int u = 0; u < o.lu(); u++) {
						for (int v = 0; v < o.lv(); v++) {
							short[] c = o.coluna(u, v);
							for (int i = 0; c != null && i < c.length; i += 2) {
								if (Obra.material(c[i + 1]) == Material.LONA && (Obra.extra(c[i + 1]) >> 1 & 7) == 4) {
									double[] w = a.mundo(u + 0.5, v + 0.5);
									return new double[] {w[0], a.y0() + 1, w[1]};
								}
							}
						}
					}
				}
				return null;
			}
		}
	}

	/** A busca que alarga: 4.000, 16.000, 32.000 e 64.000, até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<Achado> nasBuscas(Rodovias r, String cena, int px, int pz, int indice) {
		List<Achado> achados = List.of();
		for (int raio : ALCANCES) {
			achados = achar(r, cena, px, pz, raio);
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
		String texto = String.format(Locale.ROOT, "[dd] campanha (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(), a.ponto()[0],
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
		List<String> todas = new ArrayList<>(DAS_BASES);
		todas.addAll(DOS_BLOQUEIOS);
		todas.addAll(DAS_QUEDAS);
		for (String cena : todas) {
			n.put(cena, achar(r, cena, px, pz, raio).size());
		}
		String texto = String.format(Locale.ROOT, "[dd] campanha a até %d: %s; os candidatos das quedas %s", raio, n,
				new TreeMap<>(QuedasDeHelicoptero.MOTIVOS));
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O yaw do rumo local (para quem chama de fora). */
	static float yaw(Colocada c) {
		return PlantaDaIndustria.yaw(c.rumo(0));
	}
}
