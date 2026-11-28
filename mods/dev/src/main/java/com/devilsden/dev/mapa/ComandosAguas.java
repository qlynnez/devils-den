package com.devilsden.dev.mapa;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.devilsden.dev.DevilsDenDev;
import com.devilsden.terra.agua.AguasDoMundo;
import com.devilsden.terra.agua.Mar;
import com.devilsden.terra.agua.Rios;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Os comandos das águas secas (a B4 da rota nova, 28/11/2026), debaixo de {@code /dd aguas}; a sintaxe e as saídas no doc 05:
 * <pre>
 * /dd aguas mapa &lt;raio&gt; &lt;passo&gt; &lt;nome&gt;                   o mapa do mar nos limites da P21 (MapaAguas), sem gerar terreno
 * /dd aguas perfis &lt;nome&gt;                                o chão de hoje em cortes na costa (o LIMITE) e nos vales com rio, 8 rumos
 * /dd aguas ir &lt;limite&gt; &lt;yaw&gt; &lt;recuo&gt; &lt;altura&gt; &lt;pitch&gt;   a câmera na costa do 'limite' que o jogo achou no rumo 'yaw'
 * </pre>
 * Só leitura das contas (o AguasDoMundo): nada muda no mundo, menos os chunks que a câmera do "ir" carrega.
 */
public final class ComandosAguas {
	/** Os perfis: até onde procurar a costa e o vale, e o passo da procura. */
	static final int PROCURA = 12000;
	static final int PASSO_DA_PROCURA = 8;

	private ComandosAguas() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("aguas")
						.then(Commands.literal("mapa")
								.then(Commands.argument("raio", IntegerArgumentType.integer(256, 32768))
										.then(Commands.argument("passo", IntegerArgumentType.integer(4, 256))
												.then(Commands.argument("nome", StringArgumentType.word())
														.executes(ComandosAguas::mapa)))))
						.then(Commands.literal("perfis")
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosAguas::perfis)))
						.then(Commands.literal("ir")
								.then(Commands.argument("limite", DoubleArgumentType.doubleArg(-1.2, 0.5))
										.then(Commands.argument("yaw", FloatArgumentType.floatArg(-360, 360))
												.then(Commands.argument("recuo", IntegerArgumentType.integer(0, 2000))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 300))
																.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
																		.executes(ComandosAguas::ir)))))))));
	}

	private static int mapa(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			String resumo = MapaAguas.executar(fonte, IntegerArgumentType.getInteger(ctx, "raio"), IntegerArgumentType.getInteger(ctx, "passo"),
					StringArgumentType.getString(ctx, "nome"));
			DevilsDenDev.LOGGER.info(resumo);
			fonte.sendSuccess(() -> Component.literal(resumo), false);
			return 1;
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[dd] o mapa das águas falhou", e);
			fonte.sendFailure(Component.literal("[dd] o mapa das águas falhou: " + e));
			return 0;
		}
	}

	/** O rumo do yaw do jogo (o yaw 0 olha para +z, o 90 para −x). */
	static double[] rumo(double yaw) {
		double r = Math.toRadians(yaw);
		return new double[] {-Math.sin(r), Math.cos(r)};
	}

	/** O primeiro ponto do rumo, a partir de (x, z), em que o mar no 'limite' muda; null se não mudar até a PROCURA. */
	static int[] costa(Mar mar, int x, int z, double[] d) {
		boolean comeco = mar.noMar(x, z);
		for (int s = PASSO_DA_PROCURA; s <= PROCURA; s += PASSO_DA_PROCURA) {
			int px = (int) Math.floor(x + d[0] * s);
			int pz = (int) Math.floor(z + d[1] * s);
			if (mar.noMar(px, pz) != comeco) {
				return new int[] {px, pz, comeco ? 1 : 0};
			}
		}
		return null;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerPlayer jogador = fonte.getPlayerOrException();
		ServerLevel level = fonte.getLevel();
		double limite = DoubleArgumentType.getDouble(ctx, "limite");
		float yaw = FloatArgumentType.getFloat(ctx, "yaw");
		int recuo = IntegerArgumentType.getInteger(ctx, "recuo");
		Mar mar = AguasDoMundo.de(level).mar().comLimite(limite);
		double[] d = rumo(yaw);
		int[] c = costa(mar, (int) Math.floor(fonte.getPosition().x), (int) Math.floor(fonte.getPosition().z), d);
		if (c == null) {
			fonte.sendFailure(Component.literal(String.format(Locale.ROOT, "[dd] nenhuma costa do mar abaixo de %.2f em %d blocos no yaw %.0f", limite,
					PROCURA, yaw)));
			return 0;
		}
		// a câmera fica em terra, a 'recuo' da costa, olhando o mar: saindo da terra, antes da costa; saindo do mar, depois dela, de costas
		boolean saiuDoMar = c[2] == 1;
		double sinal = saiuDoMar ? 1 : -1;
		int cx = (int) Math.floor(c[0] + sinal * d[0] * recuo);
		int cz = (int) Math.floor(c[1] + sinal * d[1] * recuo);
		float olhar = saiuDoMar ? yaw + 180 : yaw;
		int topo = level.getChunk(cx >> 4, cz >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, cx & 15, cz & 15);
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, cx + 0.5, topo + 1 + IntegerArgumentType.getInteger(ctx, "altura"), cz + 0.5, olhar,
				FloatArgumentType.getFloat(ctx, "pitch"));
		String msg = String.format(Locale.ROOT, "[dd] a costa do mar abaixo de %.2f no yaw %.0f: (%d, %d); a câmera em (%d, %d), o chão em %d, olhando "
				+ "o mar (yaw %.0f)", limite, yaw, c[0], c[1], cx, cz, topo, olhar);
		DevilsDenDev.LOGGER.info(msg);
		fonte.sendSuccess(() -> Component.literal(msg), false);
		return 1;
	}

	/**
	 * Os cortes do chão de HOJE (o chão cru, o mesmo do Rodovias: getBaseHeight − 1) em 8 rumos a partir de quem chamou: na 1ª costa do
	 * LIMITE (de −512 a +512 em volta dela, a cada 8) e no 1º canal de rio (o PV abaixo do CANAL com a máscara; de −256 a +256, a cada 4).
	 * Escreve saida/&lt;nome&gt;/perfis.csv e perfis.json (o degrau da costa e a fundura e a largura do vale de cada corte).
	 */
	private static int perfis(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			ServerLevel level = fonte.getLevel();
			AguasDoMundo.Aguas aguas = AguasDoMundo.de(level);
			RandomState estado = level.getChunkSource().randomState();
			var gerador = level.getChunkSource().getGenerator();
			int x0 = (int) Math.floor(fonte.getPosition().x);
			int z0 = (int) Math.floor(fonte.getPosition().z);
			StringBuilder csv = new StringBuilder("perfil,tipo,s,x,z,c,pv,forca,chao\n");
			List<Map<String, Object>> resumo = new ArrayList<>();
			for (int r = 0; r < 8; r++) {
				double[] d = rumo(r * 45.0);
				int[] costa = costa(aguas.mar(), x0, z0, d);
				if (costa != null) {
					// do lado da terra para o lado do mar
					double sinal = costa[2] == 1 ? -1 : 1;
					resumo.add(corte(csv, level, gerador, estado, aguas, "costa_" + r, costa[0], costa[1], sinal * d[0], sinal * d[1], 512, 8));
				}
				int[] canal = null;
				for (int s = PASSO_DA_PROCURA; s <= PROCURA && canal == null; s += PASSO_DA_PROCURA) {
					int px = (int) Math.floor(x0 + d[0] * s);
					int pz = (int) Math.floor(z0 + d[1] * s);
					if (aguas.rios().faixa(px, pz) == Rios.Faixa.CANAL) {
						canal = new int[] {px, pz};
					}
				}
				if (canal != null) {
					resumo.add(corte(csv, level, gerador, estado, aguas, "vale_" + r, canal[0], canal[1], d[0], d[1], 256, 4));
				}
			}
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(StringArgumentType.getString(ctx, "nome"));
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("perfis.csv"), csv, StandardCharsets.UTF_8);
			Files.writeString(pasta.resolve("perfis.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(resumo),
					StandardCharsets.UTF_8);
			Files.writeString(pasta.resolve("PRONTO"), "ok", StandardCharsets.UTF_8);
			String msg = String.format(Locale.ROOT, "[dd] %d perfis das águas em saida/%s: %s", resumo.size(), StringArgumentType.getString(ctx, "nome"),
					resumo);
			DevilsDenDev.LOGGER.info(msg);
			fonte.sendSuccess(() -> Component.literal(msg), false);
			return 1;
		} catch (IOException | RuntimeException e) {
			DevilsDenDev.LOGGER.error("[dd] os perfis das águas falharam", e);
			fonte.sendFailure(Component.literal("[dd] os perfis das águas falharam: " + e));
			return 0;
		}
	}

	/** Um corte de 'meio' para cada lado de (x, z) no rumo (dx, dz), a cada 'passo': o CSV e o resumo. */
	private static Map<String, Object> corte(StringBuilder csv, ServerLevel level, net.minecraft.world.level.chunk.ChunkGenerator gerador, RandomState estado,
			AguasDoMundo.Aguas aguas, String nome, int x, int z, double dx, double dz, int meio, int passo) {
		List<int[]> chao = new ArrayList<>();
		double[] pvs = new double[2 * meio / passo + 1];
		int i = 0;
		for (int s = -meio; s <= meio; s += passo, i++) {
			int px = (int) Math.floor(x + dx * s);
			int pz = (int) Math.floor(z + dz * s);
			int y = gerador.getBaseHeight(px, pz, Heightmap.Types.WORLD_SURFACE_WG, level, estado) - 1;
			double pv = aguas.rios().picosEVales(px, pz);
			pvs[i] = pv;
			chao.add(new int[] {s, y});
			csv.append(nome).append(',').append(nome.substring(0, nome.indexOf('_'))).append(',').append(s).append(',').append(px).append(',').append(pz)
					.append(',').append(String.format(Locale.ROOT, "%.4f,%.4f,%.3f", aguas.mar().continentalidade(px, pz), pv, aguas.rios().forca(px, pz)))
					.append(',').append(y).append('\n');
		}
		Map<String, Object> r = new LinkedHashMap<>();
		r.put("perfil", nome);
		r.put("x", x);
		r.put("z", z);
		if (nome.startsWith("costa")) {
			// o degrau: a média do chão do lado da terra (s de −meio a −meio/4) menos a do lado do mar (de meio/4 a meio)
			double terra = chao.stream().filter(p -> p[0] <= -meio / 4).mapToInt(p -> p[1]).average().orElse(Double.NaN);
			double mar = chao.stream().filter(p -> p[0] >= meio / 4).mapToInt(p -> p[1]).average().orElse(Double.NaN);
			r.put("chao_da_terra", Math.round(terra * 10) / 10.0);
			r.put("chao_do_mar", Math.round(mar * 10) / 10.0);
			r.put("degrau", Math.round((terra - mar) * 10) / 10.0);
		} else {
			// a fundura: o mais alto dos dois lados (até meio) menos o chão no canal; a largura: o trecho contínuo com o PV abaixo da VARZEA
			int noCanal = chao.get(meio / passo)[1];
			int esquerda = chao.stream().filter(p -> p[0] < 0).mapToInt(p -> p[1]).max().orElse(noCanal);
			int direita = chao.stream().filter(p -> p[0] > 0).mapToInt(p -> p[1]).max().orElse(noCanal);
			int a = meio / passo;
			int b = meio / passo;
			while (a > 0 && pvs[a - 1] < Rios.VARZEA) {
				a--;
			}
			while (b < pvs.length - 1 && pvs[b + 1] < Rios.VARZEA) {
				b++;
			}
			r.put("chao_no_canal", noCanal);
			r.put("fundura", Math.min(esquerda, direita) - noCanal);
			r.put("largura_do_vale", (b - a + 1) * passo);
		}
		return r;
	}
}
