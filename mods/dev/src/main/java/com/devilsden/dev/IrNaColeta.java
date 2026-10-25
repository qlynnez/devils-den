package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Rodovias;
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
 * A câmera e a contagem das lixeiras e das caçambas (a atualização de variação, a frente 1L, 17/10/2026), com os comandos reservados no
 * plano da variação (§9.5):
 * <pre>
 * /dd coleta ir lixeira|cacamba INDICE VISTA DIST ALT   a câmera a DIST blocos do INDICE-ésimo ponto mais perto (pela conta: o
 *                                                       PontosDeColeta), ALT acima dele; a frente é a rua
 * /dd coleta contar RAIO                                os pontos a até RAIO (as lixeiras por modelo, forma, ferrugem e cheia; as caçambas
 *                                                       por estado e lugar), no chat e no log
 * </pre>
 * VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima (como o /dd base ir). Procura nas cidades a até 1.500 blocos.
 */
final class IrNaColeta {
	static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	private static final String[] FORMAS = {"inteira", "torta", "caida", "so_poste"};
	private static final String[] MODELOS = {"suspensa", "de_grade", "com_tampa"};
	private static final String[] CACAMBAS = {"inteira", "gasta", "tombada", "sem_tampa"};

	private IrNaColeta() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("coleta")
				.then(Commands.literal("ir")
						.then(Commands.literal("lixeira").then(camera(c -> ir(c, PontosDeColeta.Tipo.LIXEIRA))))
						.then(Commands.literal("cacamba").then(camera(c -> ir(c, PontosDeColeta.Tipo.CACAMBA)))))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000)).executes(IrNaColeta::contar)))));
	}

	interface Comando {
		int executar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException;
	}

	static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Integer> camera(Comando c) {
		return Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista", StringArgumentType.word())
				.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
						.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c::executar))));
	}

	/** Os pontos das cidades a até 'raio' de (px, pz), do mais perto para o mais longe. */
	static List<PontosDeColeta.Ponto> perto(Rodovias r, int px, int pz, int raio) {
		List<PontosDeColeta.Ponto> l = new ArrayList<>(PontosDeColeta.perto(r, px - raio, pz - raio, px + raio, pz + raio));
		l.removeIf(p -> Math.hypot(p.x() - px, p.z() - pz) > raio);
		l.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return l;
	}

	static String descrever(PontosDeColeta.Ponto p) {
		if (p.tipo() == PontosDeColeta.Tipo.CACAMBA) {
			return String.format(Locale.ROOT, "a caçamba %s %s", CACAMBAS[p.estado() & 3], p.naPista() ? "na pista" : "na calçada");
		}
		return String.format(Locale.ROOT, "a lixeira %s %s, ferrugem %d%s", MODELOS[Math.min(2, p.modelo())], FORMAS[PontosDeColeta.forma(p.estado())],
				PontosDeColeta.ferrugem(p.estado()), PontosDeColeta.cheia(p.estado()) ? ", cheia" : "");
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, PontosDeColeta.Tipo tipo) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		List<PontosDeColeta.Ponto> l = perto(r, jogador.getBlockX(), jogador.getBlockZ(), 1500);
		l.removeIf(p -> p.tipo() != tipo);
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		if (indice >= l.size()) {
			String falha = "[dd] só há " + l.size() + " (" + tipo.name().toLowerCase(Locale.ROOT) + ") a até 1500 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		PontosDeColeta.Ponto p = l.get(indice);
		// a frente do ponto é a rua (o rumo: 0 norte, 1 leste, 2 sul, 3 oeste); o yaw do jogo (0 sul, 90 oeste)
		float rumo = new float[] {180, 270, 0, 90}[p.rumo() & 3];
		return voar(ctx, jogador, new double[] {p.x() + 0.5, p.y(), p.z() + 0.5}, rumo, String.format(Locale.ROOT, "%s em (%d, %d, %d)", descrever(p),
				p.x(), p.y(), p.z()), "coleta " + tipo.name().toLowerCase(Locale.ROOT) + " " + indice);
	}

	/** A câmera a DIST blocos do ponto, na vista pedida, ALT acima dele, olhando para ele (o jeito do /dd base ir). */
	static int voar(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, double[] a, float rumo, String texto, String doQue) {
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		double[] cam = posicao(a, rumo, vista, IntegerArgumentType.getInteger(ctx, "distancia"), IntegerArgumentType.getInteger(ctx, "altura"));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cam[0], cam[1], cam[2], (float) cam[3], (float) cam[4]);
		String linha = String.format(Locale.ROOT, "[dd] %s: %s; %.0f blocos daqui", doQue, texto, Math.hypot(a[0] - jogador.getX(), a[2] - jogador.getZ()));
		DevilsDenDev.LOGGER.info(linha);
		ctx.getSource().sendSuccess(() -> Component.literal(linha), false);
		return 1;
	}

	/**
	 * A câmera do voar {x, y, z, yaw, pitch}: a 'distancia' blocos do ponto 'a' na vista (a partir da frente 'rumo', o yaw do jogo), 'altura'
	 * acima dele, olhando para ele (o ConsertoDaOnda1Test segue o roteiro por ela: o próximo comando procura a partir daqui).
	 */
	static double[] posicao(double[] a, float rumo, String vista, int distancia, int altura) {
		double[] f = Trens.frente(rumo);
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
		double alvoY = a[1] + 0.5;
		double camX = a[0] + para[0] * distancia;
		double camZ = a[2] + para[1] * distancia;
		double camY = alvoY + altura;
		double horizontal = Math.hypot(a[0] - camX, a[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? rumo : (float) Math.toDegrees(Math.atan2(-(a[0] - camX), a[2] - camZ));
		return new double[] {camX, camY, camZ, yaw, pitch};
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		int lixeiras = 0;
		int cacambas = 0;
		for (PontosDeColeta.Ponto p : perto(r, centro.getX(), centro.getZ(), raio)) {
			if (p.tipo() == PontosDeColeta.Tipo.CACAMBA) {
				cacambas++;
				conta.merge("cacamba " + CACAMBAS[p.estado() & 3] + (p.naPista() ? " pista" : " calcada"), 1, Integer::sum);
			} else {
				lixeiras++;
				conta.merge("lixeira " + MODELOS[Math.min(2, p.modelo())] + " " + FORMAS[PontosDeColeta.forma(p.estado())], 1, Integer::sum);
				conta.merge("lixeira cheia " + PontosDeColeta.cheia(p.estado()), 1, Integer::sum);
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] coleta contar (raio %d): %d lixeiras e %d caçambas; %s; %.1f s", raio, lixeiras, cacambas, conta,
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
