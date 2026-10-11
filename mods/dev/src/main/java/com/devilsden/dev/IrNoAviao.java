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

import com.devilsden.carros.Avioes;
import com.devilsden.carros.Trens;
import com.devilsden.carros.bloco.BlocoCarro;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.estrada.Rodovias;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A câmera e a contagem dos AVIÕES nos aeroportos (M4A2e2, 08/10/2026; o plano do M4A2, 8.3; proposta do agente), debaixo de
 * {@code /dd aviao} (a vitrine, {@code /dd aviao vitrine} e {@code /dd aviao ir N ...}, é a VitrineDosAvioes; estes ficam ao lado):
 * <pre>
 * /dd aviao ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos do avião (o INDICE-ésimo mais perto da CENA), ALT acima do chão dele
 * /dd aviao contar RAIO NOME                a contagem dos aviões dos aeroportos a até RAIO blocos, pela conta (Avioes: sem gerar
 *                                           terreno), em saida/NOME/avioes_contagem.json; nos chunks já carregados, o VÃO medido no
 *                                           mundo debaixo de cada apoio dos aviões de rodas (a crítica do M4A2, 2); com as quedas fora dos
 *                                           aeroportos (IrNaQueda) e, desde o M4A2h-e (10/10/2026), as quedas dentro das metrópoles
 *                                           (IrNaQuedaDaMetropole.contagem: "quedas_nas_metropoles")
 * </pre>
 * CENA: posicao, hangar, aviacao_geral, taxiway, pista, fora (fora da pista), acidente, atingido (o D3 em volta da cratera da
 * fileira), esmagado (no hangar desabado) e fogo (qualquer cena com o fogo). VISTA, em volta do avião, pelo rumo dele: lado (o
 * esquerdo), outro_lado, frente (do nariz), tras, diagonal (3/4 da frente, do lado esquerdo), diagonal_tras e cima. Procura nos
 * aeroportos a até 4.000 blocos e, se não acha, a até 16.000. Como o ir do aeroporto: o voo e o teleporte do jogador.
 */
final class IrNoAviao {
	private static final List<String> CENAS = List.of("posicao", "hangar", "aviacao_geral", "taxiway", "pista", "fora", "acidente", "atingido",
			"esmagado", "fogo");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	/** Um avião achado: o plano do aeroporto, o resumo dele e a distância até quem chamou. */
	private record Achado(Avioes.Plano plano, Avioes.Aviao aviao, double distancia) {
	}

	private IrNoAviao() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
					.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 400))
							.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 300)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNoAviao::contar))))));
	}

	/** O avião serve à cena pedida? */
	static boolean serve(Avioes.Aviao a, String cena) {
		return switch (cena) {
			case "posicao" -> a.cena() == Avioes.Cena.POSICAO;
			case "hangar" -> a.cena() == Avioes.Cena.HANGAR;
			case "aviacao_geral" -> a.cena() == Avioes.Cena.AVIACAO_GERAL;
			case "taxiway" -> a.cena() == Avioes.Cena.TAXIWAY;
			case "pista" -> a.cena() == Avioes.Cena.PISTA;
			case "fora" -> a.cena() == Avioes.Cena.FORA_DA_PISTA;
			case "acidente" -> a.cena() == Avioes.Cena.ACIDENTE;
			case "atingido" -> a.jeito().equals("atingido");
			case "esmagado" -> a.jeito().startsWith("esmagado");
			default -> a.fogo();
		};
	}

	/** Os aviões da cena nos aeroportos a até 'raio' de (px, pz), do mais perto ao mais longe. */
	private static List<Achado> achar(Rodovias r, String cena, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDoAeroporto p : r.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Avioes.Plano plano = Avioes.doAeroporto(p, r);
			for (Avioes.Aviao a : plano.avioes()) {
				double d = Math.hypot(a.centro()[0] - px, a.centro()[2] - pz);
				if (serve(a, cena) && d <= raio) {
					saida.add(new Achado(plano, a, d));
				}
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = achar(rodovias, cena, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = achar(rodovias, cena, px, pz, 16000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " aviões (" + cena + ") nos aeroportos a até 16000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado ac = achados.get(indice);
		Avioes.Aviao a = ac.aviao();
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
		double alvoY = a.centro()[1] + 1;
		double camX = a.centro()[0] + para[0] * distancia;
		double camZ = a.centro()[2] + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(a.centro()[0] - camX, a.centro()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.centro()[0] - camX), a.centro()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT,
				"[dd] avião (%s) %d: %s, %s de %d tonéis, D%d%s, %s, o esquema %s, a ferrugem %d; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena,
				indice, a.cena(), a.familia(), a.toneis(), a.grau(), a.fogo() ? " com fogo" : "", a.jeito(), a.esquema(), a.ferrugem(), a.centro()[0],
				a.centro()[1], a.centro()[2], ac.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * O VÃO no mundo debaixo de um apoio ({x, y, z}): a distância do ponto ao topo do bloco firme de baixo (só nos chunks carregados; o
	 * pedaço de veículo não conta). NaN se o chunk não está carregado ou nada firme até 8 blocos abaixo.
	 */
	static double vaoNoMundo(ServerLevel level, double[] apoio) {
		int x = (int) Math.floor(apoio[0]);
		int z = (int) Math.floor(apoio[2]);
		if (!level.hasChunk(x >> 4, z >> 4)) {
			return Double.NaN;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = (int) Math.floor(apoio[1] + 0.5); y > apoio[1] - 8; y--) {
			BlockState s = level.getBlockState(pos.set(x, y, z));
			if (s.getBlock() instanceof ParteDoCarro || s.getBlock() instanceof BlocoCarro || s.isAir()) {
				continue;
			}
			if (!s.getCollisionShape(level, pos).isEmpty()) {
				return apoio[1] - (y + s.getCollisionShape(level, pos).max(Direction.Axis.Y));
			}
		}
		return Double.NaN;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> porCena = new TreeMap<>();
		Map<String, Integer> porGrau = new TreeMap<>();
		Map<String, Integer> porJeito = new TreeMap<>();
		Map<String, Integer> porFamilia = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		Map<String, Integer> sorteados = new TreeMap<>();
		int secoes = 0;
		int pecas = 0;
		int miudos = 0;
		int fogos = 0;
		double ms = 0;
		List<Double> vaos = new ArrayList<>();
		for (PlantaDoAeroporto p : rodovias.aeroportos().perto(centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio, centro.getZ() + raio, 0)) {
			Avioes.Plano plano = Avioes.doAeroporto(p, rodovias);
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("classe", p.sitio().classe().name());
			m.put("centro", Map.of("x", p.sitio().cx(), "z", p.sitio().cz()));
			m.put("estado", Math.round(p.estado() * 100) / 100.0);
			Map<String, Integer> deste = new TreeMap<>();
			List<Map<String, Object>> avioes = new ArrayList<>();
			for (Avioes.Aviao a : plano.avioes()) {
				deste.merge(a.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				porCena.merge(a.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				porGrau.merge("D" + a.grau() + (a.fogo() ? "_fogo" : ""), 1, Integer::sum);
				porJeito.merge(a.jeito(), 1, Integer::sum);
				porFamilia.merge(a.familia() + "_" + a.toneis(), 1, Integer::sum);
				Map<String, Object> av = new LinkedHashMap<>();
				av.put("cena", a.cena().name().toLowerCase(Locale.ROOT));
				av.put("familia", a.familia());
				av.put("toneis", a.toneis());
				av.put("grau", a.grau());
				av.put("fogo", a.fogo());
				av.put("jeito", a.jeito());
				av.put("esquema", a.esquema());
				av.put("ferrugem", a.ferrugem());
				av.put("centro", Map.of("x", Math.round(a.centro()[0]), "y", Math.round(a.centro()[1]), "z", Math.round(a.centro()[2])));
				av.put("secoes", a.secoes());
				av.put("pecas", a.pecas());
				List<Double> vs = new ArrayList<>();
				for (double[] ap : a.apoios()) {
					double v = vaoNoMundo(level, ap);
					if (!Double.isNaN(v)) {
						vs.add(Math.round(v * 1000) / 1000.0);
						vaos.add(v);
					}
				}
				if (!vs.isEmpty()) {
					av.put("vao_no_mundo", vs);
				}
				avioes.add(av);
			}
			m.put("avioes_por_cena", deste);
			m.put("avioes", avioes);
			m.put("secoes", plano.secoes().size());
			m.put("pecas", plano.pecas().size());
			m.put("miudos", plano.miudos().size());
			m.put("fogos", plano.fogos().size());
			m.put("ms", Math.round(plano.ms() * 10) / 10.0);
			m.put("sorteados", plano.sorteados());
			m.put("recusas", plano.recusas());
			plano.recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			plano.sorteados().forEach((k, v) -> sorteados.merge(k, v, Integer::sum));
			secoes += plano.secoes().size();
			pecas += plano.pecas().size();
			miudos += plano.miudos().size();
			fogos += plano.fogos().size();
			ms += plano.ms();
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("aeroportos", lista.size());
		json.put("avioes_por_cena", porCena);
		json.put("avioes_por_grau", porGrau);
		json.put("avioes_por_jeito", porJeito);
		json.put("avioes_por_familia", porFamilia);
		json.put("secoes", secoes);
		json.put("pecas", pecas);
		json.put("miudos", miudos);
		json.put("fogos", fogos);
		vaos.sort(null);
		json.put("vao_no_mundo", vaos.isEmpty() ? Map.of("apoios", 0) : Map.of("apoios", vaos.size(), "menor", Math.round(vaos.get(0) * 1000) / 1000.0, "maior",
				Math.round(vaos.get(vaos.size() - 1) * 1000) / 1000.0, "mediana", Math.round(vaos.get(vaos.size() / 2) * 1000) / 1000.0));
		json.put("lugares_que_sortearam_aviao", sorteados);
		json.put("recusas", recusas);
		json.put("ms_por_aeroporto", lista.isEmpty() ? 0 : Math.round(ms / lista.size() * 10) / 10.0);
		json.put("lista", lista);
		// as quedas fora dos aeroportos (M4A2f, 09/10/2026: IrNaQueda)
		Map<String, Object> quedas = IrNaQueda.contagem(level, rodovias, centro, raio);
		json.put("quedas_fora_dos_aeroportos", quedas);
		// as quedas de avião dentro das metrópoles (M4A2h-e, 10/10/2026: IrNaQuedaDaMetropole, a mesma do /dd metropole queda contar)
		Map<String, Object> naMetropole = IrNaQuedaDaMetropole.contagem(level, rodovias, centro, raio);
		json.put("quedas_nas_metropoles", naMetropole);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("avioes_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		int total = porCena.values().stream().mapToInt(Integer::intValue).sum();
		String texto = String.format(Locale.ROOT, "[dd] aviao contar '%s' (raio %d): %d aeroportos, %d aviões %s; %d seções, %d peças, %d miúdos;"
				+ " vão no mundo em %d apoios; %s; %s; %.1f s", nome, raio, lista.size(), total, porCena, secoes, pecas, miudos, vaos.size(),
				IrNaQueda.resumo(quedas), IrNaQuedaDaMetropole.resumo(naMetropole), (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
