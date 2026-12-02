package com.devilsden.dev;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;

import com.devilsden.dev.mapa.AmostraBiomas;
import com.devilsden.dev.mapa.MapaPlanta;
import com.devilsden.dev.mapa.MapaPovoados;
import com.devilsden.dev.mapa.TarefaBedrock;
import com.devilsden.dev.mapa.TarefaMapa;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaRodovia;
import com.devilsden.ruinas.cidade.PlantaDaRuina;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.BlocosVulcao;
import com.devilsden.terra.vulcao.Erupcao;
import com.devilsden.terra.vulcao.Respiradouro;
import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Os comandos de teste, todos debaixo de {@code /dd}:
 * <pre>
 * /dd mapa &lt;raio&gt; &lt;nome&gt;                     mapa + contagem de um quadrado em volta de quem chamou
 * /dd ir &lt;x&gt; &lt;z&gt; &lt;altura&gt; &lt;yaw&gt; &lt;pitch&gt;    voa até (x, z), "altura" blocos acima do chão, olhando para onde pedir
 * /dd ir_vulcao &lt;distancia&gt; &lt;altura&gt; &lt;pitch&gt;   câmera ao sul do vulcão mais perto, olhando para ele
 * /dd erupcao &lt;raio&gt; · /dd erupcao_vulcao        força a erupção de uma cratera perto, ou da caldeira
 * </pre>
 * Os outros (biomas, colocar, sinal, ir_fluido, ir_bioma, ir_bloco, os de medir e os das estradas: povoados,
 * ir_estrada, ir_povoado, planta) estão em docs/arquitetura/05-ferramentas-de-teste.md. Os do loot (M3d: loot,
 * baus, ir_bau, abrir_bau, fechar), em ComandosLoot. Os dos carros (M4a: carros, ir_carro), em ComandosCarros. Os do
 * mobiliário das ruas (o ajuste do M4a: mobiliario, ir_rua, comparar_pare, placas), em ComandosRuas. Os da ferrovia
 * (M4A1a: ferrovia perfil e, em VitrineDaFerrovia, ferrovia vitrine), em ComandosFerrovia; o da sinalização da
 * passagem de nível (cancela vitrine), em ComandosCancela.
 */
public final class ComandosDev {
	private ComandosDev() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("mapa")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 2048))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosDev::mapa))))
				// o Topo do Nether, etapa 1 (02/12/2026): as colunas sem bedrock em y = −64 (o esperado é 0), em saida/NOME.txt
				.then(Commands.literal("bedrock")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 2048))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosDev::bedrock))))
				.then(Commands.literal("ir")
						.then(Commands.argument("x", IntegerArgumentType.integer())
								.then(Commands.argument("z", IntegerArgumentType.integer())
										.then(camera(ComandosDev::ir)))))
				.then(Commands.literal("biomas")
						.then(Commands.argument("raio", IntegerArgumentType.integer(256, 32768))
								.then(Commands.argument("passo", IntegerArgumentType.integer(4, 256))
										.then(Commands.argument("nome", StringArgumentType.word())
												.executes(ComandosDev::biomas)))))
				.then(Commands.literal("colocar")
						.then(Commands.argument("feature", ResourceLocationArgument.id())
								.then(Commands.argument("frente", IntegerArgumentType.integer(-64, 64))
										.then(Commands.argument("lado", IntegerArgumentType.integer(-64, 64))
												.executes(ComandosDev::colocar)))))
				.then(Commands.literal("sinal")
						.then(Commands.argument("n", IntegerArgumentType.integer(0))
								.executes(ComandosDev::sinal)))
				.then(Commands.literal("ir_fluido")
						.then(Commands.argument("fluido", ResourceLocationArgument.id())
								.then(Commands.argument("raio_chunks", IntegerArgumentType.integer(1, 64))
										.then(camera(ComandosDev::irFluido)))))
				.then(Commands.literal("ir_bioma")
						.then(Commands.argument("bioma", ResourceLocationArgument.id())
								.then(camera(ComandosDev::irBioma))))
				.then(Commands.literal("ir_bloco")
						.then(Commands.argument("bloco", ResourceLocationArgument.id())
								.then(Commands.argument("raio_chunks", IntegerArgumentType.integer(1, 64))
										.then(camera(ComandosDev::irBloco)))))
				.then(Commands.literal("ir_vulcao")
						.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 1000))
								.then(Commands.argument("altura", IntegerArgumentType.integer(0, 300))
										.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
												.executes(ComandosDev::irVulcao)))))
				.then(Commands.literal("erupcao")
						.then(Commands.argument("raio", IntegerArgumentType.integer(1, 128))
								.executes(ComandosDev::erupcao)))
				.then(Commands.literal("erupcao_vulcao")
						.executes(ComandosDev::erupcaoVulcao))
				.then(Commands.literal("vida")
						.executes(ComandosDev::vida))
				.then(Commands.literal("contar")
						.then(Commands.argument("bloco", ResourceLocationArgument.id())
								.then(Commands.argument("dy", IntegerArgumentType.integer(-64, 64))
										.then(Commands.argument("raio", IntegerArgumentType.integer(0, 64))
												.executes(ComandosDev::contar)))))
				.then(Commands.literal("povoados")
						.then(Commands.argument("raio", IntegerArgumentType.integer(512, 32768))
								.then(Commands.argument("passo", IntegerArgumentType.integer(4, 256))
										.then(Commands.argument("nome", StringArgumentType.word())
												.executes(ComandosDev::povoados)))))
				.then(Commands.literal("ir_predio")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 100))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 100))
																.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
																		.executes(ComandosDev::irPredio))))))))
				.then(Commands.literal("planta")
						.then(Commands.argument("nome", StringArgumentType.word())
								.executes(ComandosDev::planta)))
				.then(Commands.literal("estabelecimentos")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 4000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosDev::estabelecimentos))))
				.then(Commands.literal("ir_estrada")
						.then(Commands.argument("alvo", StringArgumentType.word())
								.then(Commands.argument("vista", StringArgumentType.word())
										.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
												.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200))
														.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
																.executes(ComandosDev::irEstrada)))))))
				.then(Commands.literal("ir_povoado")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(camera(ComandosDev::irPovoado))))
				// onde o jogador nasceu (a J1, 26/11/2026): o modo, o alvo, o ponto, as recusas e a conta de hoje
				.then(Commands.literal("nascer").executes(ComandosDev::nascer))
				.then(Commands.literal("ferrovia")
						.then(Commands.literal("perfil")
								.then(Commands.argument("raio", IntegerArgumentType.integer(64, 32768))
										.then(Commands.argument("nome", StringArgumentType.word())
												.executes(ComandosFerrovia::perfil)))))
				.then(Commands.literal("loot")
						.then(Commands.argument("categoria", StringArgumentType.word())
								.then(Commands.argument("vezes", IntegerArgumentType.integer(1, 100000))
										.then(Commands.argument("nome", StringArgumentType.word())
												.executes(ComandosLoot::loot)))))
				.then(Commands.literal("baus")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosLoot::baus))))
				.then(Commands.literal("ir_bau")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
										.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
												.executes(ComandosLoot::irBau)))))
				.then(Commands.literal("abrir_bau").executes(ComandosLoot::abrirBau))
				.then(Commands.literal("fechar").executes(ComandosLoot::fechar))
				.then(Commands.literal("carros")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosCarros::carros))))
				.then(Commands.literal("ir_carro")
						.then(Commands.argument("filtro", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200))
																.executes(ComandosCarros::irCarro)))))))
				.then(Commands.literal("mobiliario")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosRuas::mobiliario))))
				.then(Commands.literal("ir_rua")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200))
																.executes(ComandosRuas::irRua)))))))
				.then(Commands.literal("comparar_pare")
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 200))
								.executes(ComandosRuas::compararPare)))
				.then(Commands.literal("placas")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.executes(ComandosRuas::placas)))
				.then(ComandosCancela.comando())
				.then(Commands.literal("perfil")
						.then(Commands.argument("x", IntegerArgumentType.integer())
								.then(Commands.argument("z", IntegerArgumentType.integer())
										.then(Commands.argument("dx", IntegerArgumentType.integer(-1, 1))
												.then(Commands.argument("dz", IntegerArgumentType.integer(-1, 1))
														.then(Commands.argument("passos", IntegerArgumentType.integer(1, 1024))
																.then(Commands.argument("nome", StringArgumentType.word())
																		.executes(ComandosDev::perfil))))))))
				.then(Commands.literal("contar_em")
						.then(Commands.argument("bloco", ResourceLocationArgument.id())
								.then(Commands.argument("x", IntegerArgumentType.integer())
										.then(Commands.argument("y", IntegerArgumentType.integer(-64, 320))
												.then(Commands.argument("z", IntegerArgumentType.integer())
														.then(Commands.argument("raio", IntegerArgumentType.integer(0, 64))
																.executes(ComandosDev::contarEm))))))));
	}

	/**
	 * O perfil do chão ao longo de uma linha (M3c3): de (X, Z), PASSOS passos de (DX, DZ). Em cada ponto: o
	 * topo do que está lá (com os prédios), o chão firme (Estrada.chao), o chão cru do gerador, o chão
	 * aplainado que a metrópole pede ali, o prédio do lote (o tipo e o piso) e a rua mais perto (a
	 * distância e a altura do asfalto). Salva em saida/NOME/perfil.csv. Só nos chunks já gerados.
	 */
	private static int perfil(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerLevel level = ctx.getSource().getLevel();
		Rodovias rodovias = Rodovias.de(level);
		int x0 = IntegerArgumentType.getInteger(ctx, "x");
		int z0 = IntegerArgumentType.getInteger(ctx, "z");
		int dx = IntegerArgumentType.getInteger(ctx, "dx");
		int dz = IntegerArgumentType.getInteger(ctx, "dz");
		int passos = IntegerArgumentType.getInteger(ctx, "passos");
		String nome = StringArgumentType.getString(ctx, "nome");
		int xa = Math.min(x0, x0 + dx * passos);
		int xb = Math.max(x0, x0 + dx * passos);
		int za = Math.min(z0, z0 + dz * passos);
		int zb = Math.max(z0, z0 + dz * passos);
		java.util.List<PlantaDaMetropole> metropoles = rodovias.metropolesPerto(xa, za, xb, zb, PlantaDaMetropole.FORA_DO_CHAO);
		java.util.List<Trecho> ruas = rodovias.trechosPerto(xa, za, xb, zb);
		java.util.List<Planta> plantas = rodovias.plantasPerto(xa, za, xb, zb);
		StringBuilder csv = new StringBuilder("x;z;topo;chao_firme;chao_cru;aplainado;predio;piso;lado_da_rua;asfalto\n");
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int medidos = 0;
		int diferentes = 0;
		for (int k = 0; k <= passos; k++) {
			int x = x0 + dx * k;
			int z = z0 + dz * k;
			if (!level.hasChunk(x >> 4, z >> 4)) {
				csv.append(x).append(';').append(z).append(";sem chunk\n");
				continue;
			}
			int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
			int firme = Estrada.chao(level, pos, x, z);
			int cru = rodovias.greide().chaoEm(x, z);
			String aplainado = "";
			for (PlantaDaMetropole m : metropoles) {
				int alvo = m.chaoAplainado(x, z, cru);
				aplainado = String.valueOf(alvo);
			}
			String predio = "";
			String piso = "";
			for (Planta planta : plantas) {
				for (Predio p : planta.predios()) {
					if (x >= p.x0() && x <= p.x1() && z >= p.z0() && z <= p.z1()) {
						predio = p.tipo().name().toLowerCase(java.util.Locale.ROOT);
						piso = String.valueOf(p.piso());
					}
				}
			}
			Trecho rua = null;
			Povoados.Posicao naRua = null;
			for (Trecho t : ruas) {
				Povoados.Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
				if (q != null && (naRua == null || Math.abs(q.lado()) < Math.abs(naRua.lado()))) {
					naRua = q;
					rua = t;
				}
			}
			String lado = naRua == null ? "" : String.format(java.util.Locale.ROOT, "%.1f", Math.abs(naRua.lado()));
			String asfalto = rua == null ? "" : String.format(java.util.Locale.ROOT, "%.2f", rodovias.greide().altura(rua, naRua.estacao()));
			csv.append(x).append(';').append(z).append(';').append(topo).append(';').append(firme).append(';').append(cru).append(';')
					.append(aplainado).append(';').append(predio).append(';').append(piso).append(';').append(lado).append(';').append(asfalto)
					.append('\n');
			medidos++;
			if (predio.isEmpty() && !aplainado.isEmpty() && naRua != null && Math.abs(naRua.lado()) > (rua.via().borda + 1)
					&& firme != Integer.parseInt(aplainado)) {
				diferentes++;
			}
		}
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("perfil.csv"), csv.toString(), java.nio.charset.StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para salvar o perfil: " + e));
			return 0;
		}
		int medidosFinal = medidos;
		int diferentesFinal = diferentes;
		String texto = String.format(java.util.Locale.ROOT,
				"[dd] perfil '%s': %d pontos medidos; fora dos lotes e das ruas, %d com o chão firme diferente do aplainado", nome,
				medidosFinal, diferentesFinal);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * Como o contar, mas numa posição fixa (X, Y, Z): não depende de onde o jogador está. ⛑ 03/10/2026
	 * — no teste da chuva, o jogador desceu um bloco ao virar sobrevivência (pousou na terra arada), e
	 * o contar relativo passou a olhar a camada errada.
	 */
	private static int contarEm(CommandContext<CommandSourceStack> ctx) {
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "bloco");
		Block alvo = BuiltInRegistries.BLOCK.get(id);
		BlockPos centro = new BlockPos(IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "y"),
				IntegerArgumentType.getInteger(ctx, "z"));
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		int n = 0;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (ctx.getSource().getLevel().getBlockState(centro.offset(dx, 0, dz)).is(alvo)) {
					n++;
				}
			}
		}
		int total = n;
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] " + id + " em Y " + centro.getY() + " (raio " + raio + " em volta de "
				+ centro.getX() + ", " + centro.getZ() + "): " + total), false);
		return 1;
	}

	/**
	 * Escreve no log a vida e a velocidade de quem chamou: mede o dano da chuva ácida e a lentidão da
	 * tempestade de areia (a velocidade de andar do jogador é 0,1; com a lentidão, 0,06).
	 */
	private static int vida(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		String texto = String.format(java.util.Locale.ROOT, "[dd] vida %.1f de %.1f, velocidade %.3f, em (%d, %d, %d)",
				jogador.getHealth(), jogador.getMaxHealth(), jogador.getAttributeValue(Attributes.MOVEMENT_SPEED),
				jogador.getBlockX(), jogador.getBlockY(), jogador.getBlockZ());
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** Conta um bloco numa camada: DY blocos acima dos pés de quem chamou, num quadrado de raio RAIO. */
	private static int contar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "bloco");
		Block alvo = BuiltInRegistries.BLOCK.get(id);
		int dy = IntegerArgumentType.getInteger(ctx, "dy");
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos pes = jogador.blockPosition();
		int n = 0;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (jogador.serverLevel().getBlockState(pes.offset(dx, dy, dz)).is(alvo)) {
					n++;
				}
			}
		}
		int total = n;
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] " + id + " na camada " + dy + " (raio " + raio + "): " + total), false);
		return 1;
	}

	/** Os três argumentos de câmera comuns a ir e ir_bioma: altura acima do chão, yaw e pitch. */
	private static ArgumentBuilder<CommandSourceStack, ?> camera(com.mojang.brigadier.Command<CommandSourceStack> executar) {
		return Commands.argument("altura", IntegerArgumentType.integer(0, 300))
				.then(Commands.argument("yaw", FloatArgumentType.floatArg(-360, 360))
						.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
								.executes(executar)));
	}

	/** O {@code /dd bedrock RAIO NOME} (o Topo do Nether, etapa 1): a TarefaBedrock, aos poucos, como o mapa. */
	private static int bedrock(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		if (TarefaBedrock.emAndamento()) {
			fonte.sendFailure(Component.literal("[dd] já tem uma contagem da bedrock em andamento"));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		try {
			TarefaBedrock.iniciar(fonte, BlockPos.containing(fonte.getPosition()), raio, nome);
		} catch (Exception e) {
			fonte.sendFailure(Component.literal("[dd] não deu para começar a contagem da bedrock: " + e));
			return 0;
		}
		fonte.sendSuccess(() -> Component.literal("[dd] bedrock '" + nome + "' começou (raio " + raio + ")"), false);
		return 1;
	}

	private static int mapa(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		if (TarefaMapa.emAndamento()) {
			fonte.sendFailure(Component.literal("[dd] já tem um mapa em andamento"));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		try {
			TarefaMapa.iniciar(fonte, BlockPos.containing(fonte.getPosition()), raio, nome);
		} catch (Exception e) {
			fonte.sendFailure(Component.literal("[dd] não deu para começar o mapa: " + e));
			return 0;
		}
		fonte.sendSuccess(() -> Component.literal("[dd] mapa '" + nome + "' começou (raio " + raio + ")"), false);
		return 1;
	}

	/**
	 * Põe uma feature configurada (a mesma da geração natural) no chão, "frente" blocos adiante de quem
	 * chamou e "lado" blocos para a direita. Serve para fotografar de perto o que é raro (um espinho de
	 * rocha, uma cratera). ⛑ 03/10/2026 — o "/place feature" do jogo, chamado pelo roteiro, foi
	 * recusado como "comando desconhecido" sem dizer o motivo; este caminho não depende dele.
	 */
	private static int colocar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerPlayer jogador = fonte.getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "feature");
		var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(id);
		if (feature == null) {
			fonte.sendFailure(Component.literal("[dd] feature desconhecida: " + id));
			return 0;
		}
		double yaw = Math.toRadians(jogador.getYRot());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		int frente = IntegerArgumentType.getInteger(ctx, "frente");
		int lado = IntegerArgumentType.getInteger(ctx, "lado");
		int x = (int) Math.floor(jogador.getX() + fx * frente - fz * lado);
		int z = (int) Math.floor(jogador.getZ() + fz * frente + fx * lado);
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
		boolean ok = feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), new BlockPos(x, y, z));
		fonte.sendSuccess(() -> Component.literal("[dd] " + id + (ok ? " colocada em " : " NÃO coube em ") + "(" + x + ", " + y + ", " + z + ")"), false);
		return ok ? 1 : 0;
	}

	/** A barreira do roteiro: grava saida/sinal-N. Como o servidor executa em ordem, sai depois de tudo o que veio antes. */
	private static int sinal(CommandContext<CommandSourceStack> ctx) {
		Path arquivo = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida")
				.resolve("sinal-" + IntegerArgumentType.getInteger(ctx, "n"));
		try {
			Files.createDirectories(arquivo.getParent());
			Files.writeString(arquivo, "ok");
			return 1;
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar o sinal: " + e));
			return 0;
		}
	}

	private static int biomas(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			String resumo = AmostraBiomas.executar(fonte, IntegerArgumentType.getInteger(ctx, "raio"),
					IntegerArgumentType.getInteger(ctx, "passo"), StringArgumentType.getString(ctx, "nome"));
			fonte.sendSuccess(() -> Component.literal(resumo), false);
			return 1;
		} catch (Exception e) {
			fonte.sendFailure(Component.literal("[dd] amostra de biomas falhou: " + e));
			return 0;
		}
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		voar(ctx, IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "z"));
		return 1;
	}

	/**
	 * Vai até o bioma pedido mais próximo (a mesma busca do /locate biome) e anda mais 48 blocos para
	 * dentro dele, se continuar no mesmo bioma: a foto não sai na borda.
	 */
	private static int irBioma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "bioma");
		Predicate<Holder<Biome>> eOBioma = b -> b.unwrapKey().map(k -> k.location().equals(id)).orElse(false);
		BlockPos inicio = BlockPos.containing(fonte.getPosition());
		Pair<BlockPos, Holder<Biome>> achado = level.findClosestBiome3d(eOBioma, inicio, 6400, 32, 64);
		if (achado == null) {
			fonte.sendFailure(Component.literal("[dd] bioma não encontrado: " + id));
			return 0;
		}
		BlockPos alvo = achado.getFirst();
		double dx = alvo.getX() - inicio.getX();
		double dz = alvo.getZ() - inicio.getZ();
		double distancia = Math.sqrt(dx * dx + dz * dz);
		if (distancia > 1) {
			BlockPos dentro = BlockPos.containing(alvo.getX() + 48 * dx / distancia, alvo.getY(), alvo.getZ() + 48 * dz / distancia);
			if (eOBioma.test(level.getBiome(dentro))) {
				alvo = dentro;
			}
		}
		voar(ctx, alvo.getX(), alvo.getZ());
		BlockPos destino = alvo;
		fonte.sendSuccess(() -> Component.literal("[dd] em " + id + " (" + destino.getX() + ", " + destino.getZ() + ")"), false);
		return 1;
	}

	/**
	 * Procura o fluido pedido nos chunks em volta, anel por anel a partir de quem chamou, de cima para
	 * baixo, e voa até o primeiro achado. Serve para fotografar o que é raro (as poças de água
	 * contaminada, por exemplo). Gera os chunks que ainda não existem, então raio grande demora.
	 */
	private static int irFluido(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "fluido");
		Fluid alvo = BuiltInRegistries.FLUID.get(id);
		if (alvo == Fluids.EMPTY) {
			fonte.sendFailure(Component.literal("[dd] fluido desconhecido: " + id));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio_chunks");
		BlockPos inicio = BlockPos.containing(fonte.getPosition());
		for (int r = 0; r <= raio; r++) {
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue;
					}
					BlockPos achado = procurarNoChunk(level.getChunk((inicio.getX() >> 4) + dx, (inicio.getZ() >> 4) + dz),
							estado -> estado.getFluidState().getType().isSame(alvo));
					if (achado != null) {
						voar(ctx, achado.getX(), achado.getZ());
						fonte.sendSuccess(() -> Component.literal("[dd] " + id + " em (" + achado.getX() + ", " + achado.getY() + ", " + achado.getZ() + ")"), false);
						return 1;
					}
				}
			}
		}
		fonte.sendFailure(Component.literal("[dd] nenhum " + id + " a até " + raio + " chunks"));
		return 0;
	}

	/** O primeiro bloco que satisfaz 'procurado' no chunk, de cima para baixo. */
	private static BlockPos procurarNoChunk(LevelChunk chunk, Predicate<BlockState> procurado) {
		LevelChunkSection[] secoes = chunk.getSections();
		for (int s = secoes.length - 1; s >= 0; s--) {
			LevelChunkSection secao = secoes[s];
			if (secao.hasOnlyAir() || !secao.getStates().maybeHas(procurado)) {
				continue;
			}
			int y0 = (chunk.getMinSection() + s) << 4;
			for (int y = 15; y >= 0; y--) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						if (procurado.test(secao.getBlockState(x, y, z))) {
							return new BlockPos(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z);
						}
					}
				}
			}
		}
		return null;
	}

	/**
	 * Como o ir_fluido, mas para um bloco (o fogo radioativo, o respiradouro de uma cratera): anel por
	 * anel a partir de quem chamou. A câmera fica ALTURA blocos acima do chão do achado e, com pitch
	 * abaixo de 60, recua para trás o bastante para o achado ficar no meio da foto.
	 */
	private static int irBloco(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "bloco");
		Block alvo = BuiltInRegistries.BLOCK.get(id);
		if (alvo == Blocks.AIR) {
			fonte.sendFailure(Component.literal("[dd] bloco desconhecido: " + id));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio_chunks");
		BlockPos inicio = BlockPos.containing(fonte.getPosition());
		for (int r = 0; r <= raio; r++) {
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue;
					}
					BlockPos achado = procurarNoChunk(level.getChunk((inicio.getX() >> 4) + dx, (inicio.getZ() >> 4) + dz), estado -> estado.is(alvo));
					if (achado != null) {
						voarOlhando(fonte.getPlayerOrException(), achado.getX(), achado.getZ(), IntegerArgumentType.getInteger(ctx, "altura"),
								FloatArgumentType.getFloat(ctx, "yaw"), FloatArgumentType.getFloat(ctx, "pitch"));
						fonte.sendSuccess(() -> Component.literal("[dd] " + id + " em (" + achado.getX() + ", " + achado.getY() + ", " + achado.getZ() + ")"), false);
						return 1;
					}
				}
			}
		}
		fonte.sendFailure(Component.literal("[dd] nenhum " + id + " a até " + raio + " chunks"));
		return 0;
	}

	/**
	 * Põe a câmera DISTANCIA blocos ao sul do centro do vulcão mais perto, ALTURA blocos acima do chão,
	 * olhando para o norte (para o vulcão). Com distância 0, fica em cima da caldeira.
	 */
	private static int irVulcao(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Vulcoes.Centro vulcao = Vulcoes.maisPerto(SalDosVulcoes.de(level), jogador.getBlockX(), jogador.getBlockZ());
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		voarPara(jogador, vulcao.x(), vulcao.z() + distancia, IntegerArgumentType.getInteger(ctx, "altura"), 180.0F,
				FloatArgumentType.getFloat(ctx, "pitch"));
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] vulcão em (" + vulcao.x() + ", " + vulcao.z() + ")"), false);
		return 1;
	}

	/** Força a erupção do respiradouro mais perto de quem chamou, a até RAIO blocos (chunks carregados). */
	private static int erupcao(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos perto = null;
		double menor = Double.MAX_VALUE;
		int cx = jogador.getBlockX() >> 4;
		int cz = jogador.getBlockZ() >> 4;
		int r = (raio >> 4) + 1;
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				LevelChunk chunk = level.getChunk(cx + dx, cz + dz);
				LevelChunkSection[] secoes = chunk.getSections();
				for (int s = 0; s < secoes.length; s++) {
					if (secoes[s].hasOnlyAir() || !secoes[s].getStates().maybeHas(estado -> estado.is(BlocosVulcao.RESPIRADOURO))) {
						continue;
					}
					int y0 = (chunk.getMinSection() + s) << 4;
					for (int y = 0; y < 16; y++) {
						for (int z = 0; z < 16; z++) {
							for (int x = 0; x < 16; x++) {
								if (secoes[s].getBlockState(x, y, z).is(BlocosVulcao.RESPIRADOURO)) {
									BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z);
									double d = pos.distSqr(jogador.blockPosition());
									if (d < menor && Math.sqrt(d) <= raio + 64) {
										menor = d;
										perto = pos;
									}
								}
							}
						}
					}
				}
			}
		}
		if (perto == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] nenhum respiradouro a até " + raio + " blocos"));
			return 0;
		}
		BlockPos achado = perto;
		Erupcao.erupcao(level, achado, level.getBlockState(achado).getValue(Respiradouro.FORCA), level.getRandom());
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] erupção em (" + achado.getX() + ", " + achado.getY() + ", " + achado.getZ() + ")"), false);
		return 1;
	}

	/** Força a erupção grande da caldeira do vulcão mais perto (procura o respiradouro na coluna do centro). */
	private static int erupcaoVulcao(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Vulcoes.Centro vulcao = Vulcoes.maisPerto(SalDosVulcoes.de(level), jogador.getBlockX(), jogador.getBlockZ());
		LevelChunk chunk = level.getChunk(vulcao.x() >> 4, vulcao.z() >> 4);
		for (int y = level.getMaxBuildHeight() - 1; y >= level.getMinBuildHeight(); y--) {
			BlockPos pos = new BlockPos(vulcao.x(), y, vulcao.z());
			if (chunk.getBlockState(pos).is(BlocosVulcao.RESPIRADOURO)) {
				Erupcao.erupcao(level, pos, chunk.getBlockState(pos).getValue(Respiradouro.FORCA), level.getRandom());
				ctx.getSource().sendSuccess(() -> Component.literal("[dd] erupção da caldeira em (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"), false);
				return 1;
			}
		}
		ctx.getSource().sendFailure(Component.literal("[dd] a caldeira em (" + vulcao.x() + ", " + vulcao.z() + ") não tem respiradouro"));
		return 0;
	}

	/** O mapa dos povoados e das rodovias (MapaPovoados), sem gerar terreno. */
	private static int povoados(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			String resumo = MapaPovoados.executar(fonte, IntegerArgumentType.getInteger(ctx, "raio"),
					IntegerArgumentType.getInteger(ctx, "passo"), StringArgumentType.getString(ctx, "nome"));
			DevilsDenDev.LOGGER.info(resumo);
			fonte.sendSuccess(() -> Component.literal(resumo), false);
			return 1;
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[dd] mapa dos povoados falhou", e);
			fonte.sendFailure(Component.literal("[dd] mapa dos povoados falhou: " + e));
			return 0;
		}
	}

	/**
	 * Põe a câmera num prédio perto de quem chamou (nas vilas, nas ruínas e na beira das rodovias; a
	 * busca vai a 1.500 blocos e, se não achar, a 4.000 e a 8.000): o de número INDICE (0 é o mais perto)
	 * do TIPO (casa, sobrado, esqueleto, muro, praca
	 * e, desde o M3c2, os estabelecimentos: loja, farmacia, conveniencia, posto, mercado, hospital,
	 * delegacia, escola, shopping, igreja, bombeiros, galpao; e, desde o M3c3, torre, edificio,
	 * estacionamento, parque e desabado: qualquer prédio que desabou de um lado, com a vista virada para o
	 * lado que caiu). O "mais perto" é de quem chamou: para o mesmo prédio, volte antes ao mesmo lugar. VISTA fora: DISTANCIA blocos à frente da fachada, olhando para ela; dentro: no meio do térreo,
	 * olhando para o fundo; fundo: DISTANCIA blocos atrás do prédio, olhando para ele; quina: na diagonal da
	 * quina da frente, olhando para o meio dele; saguao (M3c3): 5 blocos antes do meio do lote, olhando para
	 * o núcleo da torre. ALTURA conta a partir do piso.
	 */
	private static int irPredio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		// "desabado" (M3c3): qualquer prédio que desabou de um lado; a vista olha o lado que caiu
		boolean desabados = StringArgumentType.getString(ctx, "tipo").equals("desabado");
		Predio.Tipo tipo = null;
		if (!desabados) {
			try {
				tipo = Predio.Tipo.valueOf(StringArgumentType.getString(ctx, "tipo").toUpperCase(java.util.Locale.ROOT));
			} catch (IllegalArgumentException e) {
				ctx.getSource().sendFailure(Component.literal("[dd] tipo desconhecido: " + java.util.Arrays.toString(Predio.Tipo.values())
						+ " ou desabado"));
				return 0;
			}
		}
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		// ⛑ 06/10/2026 — na 1a rodada do M3c2, o shopping, o galpão e a conveniência não estavam a 1.500 blocos da
		// vila: a busca cresce (1.500, 4.000 e 8.000) até achar o bastante do tipo
		java.util.List<Predio> doTipo = new java.util.ArrayList<>();
		int alcance = 0;
		for (int busca : new int[] {1500, 4000, 8000}) {
			alcance = busca;
			doTipo.clear();
			for (Planta planta : rodovias.plantasPerto(px - busca, pz - busca, px + busca, pz + busca)) {
				for (Predio p : planta.predios()) {
					boolean serve = desabados ? com.devilsden.ruinas.cidade.Arquiteto.desabamento(p) != null : p.tipo() == tipo;
					if (serve && !doTipo.contains(p)) {
						doTipo.add(p);
					}
				}
			}
			if (doTipo.size() > indice) {
				break;
			}
		}
		doTipo.sort(java.util.Comparator.comparingDouble(p -> Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz)));
		if (doTipo.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + doTipo.size() + " do tipo " + (desabados ? "desabado" : tipo) + " a até "
					+ alcance + " blocos"));
			return 0;
		}
		Predio p = doTipo.get(indice);
		// a normal da fachada (para fora) e o meio dela; no desabado, a do lado que caiu
		int nx = p.frente() == Predio.Frente.LESTE ? 1 : p.frente() == Predio.Frente.OESTE ? -1 : 0;
		int nz = p.frente() == Predio.Frente.SUL ? 1 : p.frente() == Predio.Frente.NORTE ? -1 : 0;
		com.devilsden.ruinas.cidade.Arquiteto.Desabamento caiu = desabados ? com.devilsden.ruinas.cidade.Arquiteto.desabamento(p) : null;
		if (caiu != null) {
			nx = caiu.lado() == 1 ? 1 : caiu.lado() == 3 ? -1 : 0;
			nz = caiu.lado() == 2 ? 1 : caiu.lado() == 0 ? -1 : 0;
		}
		double mx = (p.x0() + p.x1() + 1) / 2.0;
		double mz = (p.z0() + p.z1() + 1) / 2.0;
		double fx = nx > 0 ? p.x1() + 1 : nx < 0 ? p.x0() : mx;
		double fz = nz > 0 ? p.z1() + 1 : nz < 0 ? p.z0() : mz;
		String vista = StringArgumentType.getString(ctx, "vista");
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double cx;
		double cz;
		float yaw;
		switch (vista) {
			case "dentro" -> {
				cx = mx;
				cz = mz;
				yaw = (float) Math.toDegrees(Math.atan2(nx, -nz));
			}
			case "saguao" -> {
				// no saguão da torre ou do edifício (M3c3): 5 blocos antes do meio do lote, olhando para o núcleo
				// (⛑ 06/10/2026 — com "dentro", a câmera caiu na parede do núcleo, que fica no meio)
				double recuo = (nx != 0 ? p.x1() - p.x0() + 1 : p.z1() - p.z0() + 1) / 2.0 - 5;
				cx = fx - nx * recuo;
				cz = fz - nz * recuo;
				yaw = (float) Math.toDegrees(Math.atan2(nx, -nz));
			}
			case "fundo" -> {
				// atrás do prédio, olhando para o fundo dele
				double bx = nx < 0 ? p.x1() + 1 : nx > 0 ? p.x0() : mx;
				double bz = nz < 0 ? p.z1() + 1 : nz > 0 ? p.z0() : mz;
				cx = bx - nx * distancia;
				cz = bz - nz * distancia;
				yaw = (float) Math.toDegrees(Math.atan2(-nx, nz));
			}
			case "quina" -> {
				// na diagonal da quina da frente (a da esquerda de quem olha a fachada), olhando para o meio do prédio
				double tx = -nz;
				double tz = nx;
				double meiaFachada = (nx != 0 ? p.z1() - p.z0() + 1 : p.x1() - p.x0() + 1) / 2.0;
				cx = fx + tx * (meiaFachada + distancia * 0.7) + nx * distancia;
				cz = fz + tz * (meiaFachada + distancia * 0.7) + nz * distancia;
				yaw = (float) Math.toDegrees(Math.atan2(-(mx - cx), mz - cz));
			}
			default -> {
				cx = fx + nx * distancia;
				cz = fz + nz * distancia;
				// olhando para dentro do prédio (o contrário da normal); yaw 0 olha para +z
				yaw = (float) Math.toDegrees(Math.atan2(nx, -nz));
			}
		}
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), cx, p.piso() + 1 + IntegerArgumentType.getInteger(ctx, "altura"), cz, yaw,
				FloatArgumentType.getFloat(ctx, "pitch"));
		String texto = String.format(java.util.Locale.ROOT, "[dd] %s %d de %d: lote (%d, %d) a (%d, %d), %d andar(es), estilo %s, estado %.2f, fachada %s%s",
				desabados ? "DESABADO " + p.tipo() : tipo, indice, doTipo.size(), p.x0(), p.z0(), p.x1(), p.z1(), p.andares(), p.estilo(), p.estado(),
				p.frente(), caiu == null ? "" : String.format(java.util.Locale.ROOT, "; caiu o lado %d a partir do andar %d (%.0f%% do prédio)",
						caiu.lado(), caiu.andar(), caiu.fracao() * 100));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * Os estabelecimentos (M3c2) a até RAIO blocos de quem chamou, sem gerar terreno: onde fica cada um,
	 * de que tipo, de onde (vila, ruína ou rodovia), o piso e o estado. Salva em
	 * saida/NOME/estabelecimentos.json e diz quantos há de cada tipo.
	 */
	private static int estabelecimentos(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		java.util.Map<String, Integer> contagem = new java.util.TreeMap<>();
		java.util.List<java.util.Map<String, Object>> lista = new java.util.ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			String origem = planta instanceof PlantaDaVila ? "vila" : planta instanceof PlantaDaRuina ? "solto" : planta instanceof PlantaDaRodovia
					? "rodovia" : planta instanceof com.devilsden.ruinas.cidade.PlantaDaMetropole ? "metropole" : "?";
			for (Predio p : planta.predios()) {
				double distancia = Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz);
				if (!p.tipo().estabelecimento() || distancia > raio) {
					continue;
				}
				contagem.merge(p.tipo().name().toLowerCase(java.util.Locale.ROOT), 1, Integer::sum);
				java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
				item.put("tipo", p.tipo().name().toLowerCase(java.util.Locale.ROOT));
				item.put("origem", origem);
				item.put("x", (p.x0() + p.x1()) / 2);
				item.put("z", (p.z0() + p.z1()) / 2);
				item.put("lote", (p.x1() - p.x0() + 1) + "x" + (p.z1() - p.z0() + 1));
				item.put("andares", p.andares());
				item.put("piso", p.piso());
				item.put("estado", Math.round(p.estado() * 100) / 100.0);
				item.put("fachada", p.frente().name().toLowerCase(java.util.Locale.ROOT));
				item.put("distancia", (int) distancia);
				lista.add(item);
			}
		}
		lista.sort(java.util.Comparator.comparingInt(m -> (Integer) m.get("distancia")));
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			java.util.Map<String, Object> json = new java.util.LinkedHashMap<>();
			json.put("centro", java.util.Map.of("x", px, "z", pz));
			json.put("raio", raio);
			json.put("quantos", contagem);
			json.put("candidatos_a_posto", PlantaDaRodovia.motivos());
			json.put("estabelecimentos", lista);
			Files.writeString(pasta.resolve("estabelecimentos.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json),
					java.nio.charset.StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar a lista: " + e));
			return 0;
		}
		String texto = "[dd] estabelecimentos a até " + raio + " blocos: " + contagem + "; os candidatos a posto: " + PlantaDaRodovia.motivos();
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A planta da vila mais perto (MapaPlanta), sem gerar terreno. */
	private static int planta(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			String resumo = MapaPlanta.executar(fonte, StringArgumentType.getString(ctx, "nome"));
			DevilsDenDev.LOGGER.info(resumo);
			fonte.sendSuccess(() -> Component.literal(resumo), false);
			return 1;
		} catch (Exception e) {
			DevilsDenDev.LOGGER.error("[dd] planta falhou", e);
			fonte.sendFailure(Component.literal("[dd] planta falhou: " + e));
			return 0;
		}
	}

	/** Um ponto de rodovia candidato a foto: o trecho, a estação e a distância até quem chamou. */
	private record PontoDeEstrada(Trecho trecho, double estacao, double distancia) {
	}

	/**
	 * Põe a câmera numa rodovia, no ponto mais perto de quem chamou que sirva ao ALVO:
	 * qualquer · rua (uma rua de vila, a até 400 blocos) · ponte (o asfalto mais de 7 blocos acima do chão cru) · corte (o chão cru mais de 5
	 * acima) · aterro (de 2,5 a 4,5 acima) · destruida (logo antes de um trecho destruído) · coberta
	 * (o meio de um trecho coberto) · chegada (M3c3: o fim da rodovia que chega numa metrópole a até 1.500
	 * blocos, olhando para a cidade) · ou o nome de um bioma (deserto_queimado, ermo_de_pedra…).
	 * VISTA frente: a câmera fica DISTANCIA blocos para trás, no meio da pista, olhando ao longo dela.
	 * VISTA lado: DISTANCIA blocos para o lado, olhando para a estrada. ALTURA conta a partir do asfalto.
	 * A busca sai da conta (greide e desgaste), sem gerar terreno; longe dos povoados (150 blocos).
	 * ⚠ O "chão cru" não tem as crateras nem as ravinas: as pontes sobre elas não entram na busca.
	 */
	private static int irEstrada(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Rodovias rodovias = Rodovias.de(level);
		Greide greide = rodovias.greide();
		Desgaste desgaste = rodovias.desgaste();
		String alvo = StringArgumentType.getString(ctx, "alvo");
		String vista = StringArgumentType.getString(ctx, "vista");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		java.util.List<PontoDeEstrada> pontos = new java.util.ArrayList<>();
		// "rua": as ruas das vilas e das metrópoles a até 400 blocos; "avenida": as avenidas das metrópoles (M3c3);
		// o resto: as rodovias a até 6 km, longe dos povoados
		java.util.List<Trecho> candidatos = alvo.equals("rua") || alvo.equals("avenida")
				? rodovias.trechosPerto(px - 400, pz - 400, px + 400, pz + 400).stream()
						.filter(t -> alvo.equals("rua") ? t.rua() : t.via() == Povoados.Via.AVENIDA).toList()
				: alvo.equals("chegada") ? java.util.List.of()
				: rodovias.povoados().trechosPerto(px - 6000, pz - 6000, px + 6000, pz + 6000, 0);
		// "chegada" (M3c3): 6 blocos antes do fim da rodovia que termina numa metrópole a até 1.500 blocos
		java.util.Map<Trecho, Boolean> paraTras = new java.util.IdentityHashMap<>();
		if (alvo.equals("chegada")) {
			for (Trecho t : rodovias.povoados().trechosPerto(px - 1500, pz - 1500, px + 1500, pz + 1500, 0)) {
				double[] dePe = rodovias.faixaConstruida(t, px - 1500, pz - 1500, px + 1500, pz + 1500);
				if (dePe == null) {
					continue;
				}
				// a metrópole na ponta b: olhar para a frente; na ponta a, para trás
				boolean naPontaB = dePe[0] == 0;
				double s = naPontaB ? dePe[1] - 6 : dePe[0] + 6;
				double[] p = Povoados.pontoNaEstacao(t, s);
				pontos.add(new PontoDeEstrada(t, s, Math.hypot(p[0] - px, p[1] - pz)));
				paraTras.put(t, !naPontaB);
			}
		}
		for (Trecho t : candidatos) {
			double pontas = t.rua() ? 8 : 150;
			for (double s = pontas; s < t.comprimento() - pontas; s += t.rua() ? 4 : 8) {
				double[] p = Povoados.pontoNaEstacao(t, s);
				pontos.add(new PontoDeEstrada(t, s, Math.hypot(p[0] - px, p[1] - pz)));
			}
		}
		pontos.sort(java.util.Comparator.comparingDouble(PontoDeEstrada::distancia));
		var biomas = level.getChunkSource().getGenerator().getBiomeSource();
		var amostrador = level.getChunkSource().randomState().sampler();
		for (PontoDeEstrada ponto : pontos) {
			Trecho t = ponto.trecho();
			double s = ponto.estacao();
			boolean serve = switch (alvo) {
				case "qualquer", "rua", "avenida", "chegada" -> true;
				case "ponte" -> greide.altura(t, s) - greide.chaoNoMeio(t, s) > 7 && !desgaste.destruido(t, s);
				case "corte" -> greide.chaoNoMeio(t, s) - greide.altura(t, s) > 5 && !desgaste.destruido(t, s);
				case "aterro" -> {
					double vao = greide.altura(t, s) - greide.chaoNoMeio(t, s);
					yield vao >= 2.5 && vao <= 4.5 && !desgaste.destruido(t, s);
				}
				case "destruida" -> desgaste.destruido(t, s + 16) && !desgaste.destruido(t, s);
				// a cobertura chega no máximo a 3/4 da pista (Desgaste.COBERTURA_MAXIMA)
				case "coberta" -> desgaste.cobertura(t, s) > 0.6;
				default -> {
					double[] p = Povoados.pontoNaEstacao(t, s);
					yield biomas.getNoiseBiome(QuartPos.fromBlock((int) p[0]), QuartPos.fromBlock(64), QuartPos.fromBlock((int) p[1]), amostrador)
							.unwrapKey().map(k -> k.location().getPath().equals(alvo)).orElse(false) && desgaste.cobertura(t, s) == 0
							&& !desgaste.destruido(t, s);
				}
			};
			if (!serve) {
				continue;
			}
			double[] p = Povoados.pontoNaEstacao(t, s);
			double[] dir = Povoados.direcaoNaEstacao(t, s);
			boolean virar = paraTras.getOrDefault(t, false);
			if (virar) {
				dir = new double[] {-dir[0], -dir[1]};
			}
			double h = greide.altura(t, s);
			int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
			double cx;
			double cz;
			float yaw;
			if (vista.equals("lado")) {
				// do lado da normal (-dirZ, dirX), olhando de volta para a estrada
				cx = p[0] - dir[1] * distancia;
				cz = p[1] + dir[0] * distancia;
				yaw = (float) Math.toDegrees(Math.atan2(-dir[1], -dir[0]));
			} else {
				// atrás, olhando ao longo da estrada (yaw 0 olha para +z; o olhar é (-sen yaw, cos yaw))
				cx = p[0] - dir[0] * distancia;
				cz = p[1] - dir[1] * distancia;
				yaw = (float) Math.toDegrees(Math.atan2(-dir[0], dir[1]));
			}
			// ⛑ 04/10/2026 — contando só do asfalto do alvo, duas câmeras nasceram dentro do morro
			// (m3a_floresta e m3a_ponte): agora ficam também acima do chão cru de onde estão e, olhando
			// ao longo da estrada, acima do asfalto de onde estão.
			double y = Math.floor(h) + 1 + IntegerArgumentType.getInteger(ctx, "altura");
			y = Math.max(y, greide.chaoEm((int) Math.floor(cx), (int) Math.floor(cz)) + 3);
			if (!vista.equals("lado")) {
				double atras = virar ? Math.min(t.comprimento(), s + distancia) : Math.max(0, s - distancia);
				y = Math.max(y, Math.floor(greide.altura(t, atras)) + 3);
			}
			jogador.getAbilities().flying = true;
			jogador.onUpdateAbilities();
			jogador.teleportTo(level, cx, y, cz, yaw, FloatArgumentType.getFloat(ctx, "pitch"));
			String texto = String.format(java.util.Locale.ROOT,
					"[dd] estrada (%s) em (%.0f, %.0f): estação %.0f de %.0f, de (%d, %d) a (%d, %d), asfalto em Y %.1f, chão cru em Y %d; %s",
					alvo, p[0], p[1], s, t.comprimento(), t.a().x(), t.a().z(), t.b().x(), t.b().z(), h, greide.chaoNoMeio(t, s), rodovias.custo());
			DevilsDenDev.LOGGER.info(texto);
			ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
			return 1;
		}
		ctx.getSource().sendFailure(Component.literal("[dd] nenhuma estrada (" + alvo + ") a até 6 km"));
		return 0;
	}

	/**
	 * Onde o jogador nasce (a frente J1, 26/11/2026): a linha "[nascer]" do mundo (o modo, o alvo, o ponto, as recusas e o tempo da escolha;
	 * a desta sessão ou a salva no mundo), o ponto do level.dat com o ângulo e a regra spawnRadius, onde quem chamou está e a conta de hoje
	 * (a dificuldade de agora: o ponto do mundo não muda com ela).
	 */
	private static int nascer(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getServer().overworld();
		String r = com.devilsden.ruinas.nascer.NascerPelaDificuldade.resultadoSalvo(level);
		net.minecraft.core.BlockPos p = level.getSharedSpawnPos();
		StringBuilder s = new StringBuilder("[dd] nascer: ");
		s.append(r == null ? "o mundo não nasceu pela escolha da J1 (o nascer do jogo, de antes)" : r);
		s.append(String.format(java.util.Locale.ROOT, "; o ponto do mundo (%d, %d, %d), ângulo %.0f, spawnRadius %d", p.getX(), p.getY(),
				p.getZ(), level.getSharedSpawnAngle(), level.getGameRules().getInt(net.minecraft.world.level.GameRules.RULE_SPAWN_RADIUS)));
		net.minecraft.world.entity.Entity quem = ctx.getSource().getEntity();
		if (quem != null) {
			s.append("; quem chamou está em ").append(quem.blockPosition().toShortString()).append(", yaw ").append(Math.round(quem.getYRot()));
		}
		s.append("; ").append(com.devilsden.ruinas.nascer.NascerPelaDificuldade.contaDeHoje(level));
		String texto = s.toString();
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** Voa até o centro do povoado mais perto do TIPO (vila, metropole ou ruina), com a câmera de sempre. */
	private static int irPovoado(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Povoados povoados = Rodovias.de(jogador.serverLevel()).povoados();
		String tipo = StringArgumentType.getString(ctx, "tipo");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		java.util.List<Povoado> candidatos = new java.util.ArrayList<>();
		if (tipo.equals("ruina")) {
			int cx = Math.floorDiv(px, Povoados.CELULA_RUINA);
			int cz = Math.floorDiv(pz, Povoados.CELULA_RUINA);
			for (int i = -6; i <= 6; i++) {
				for (int j = -6; j <= 6; j++) {
					Povoado r = povoados.ruinaDaCelula(cx + i, cz + j);
					if (r != null) {
						candidatos.add(r);
					}
				}
			}
		} else {
			for (Povoado no : povoados.nosPerto(px, pz, 4)) {
				if (no.tipo().name().equalsIgnoreCase(tipo)) {
					candidatos.add(no);
				}
			}
		}
		Povoado achado = candidatos.stream().min(java.util.Comparator.comparingDouble(n -> n.distancia(px, pz))).orElse(null);
		if (achado == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] nenhum povoado do tipo " + tipo + " por perto"));
			return 0;
		}
		voarOlhando(jogador, achado.x(), achado.z(), IntegerArgumentType.getInteger(ctx, "altura"), FloatArgumentType.getFloat(ctx, "yaw"),
				FloatArgumentType.getFloat(ctx, "pitch"));
		String texto = "[dd] " + achado.tipo().name().toLowerCase(java.util.Locale.ROOT) + " em (" + achado.x() + ", " + achado.z()
				+ "), raio " + achado.raio();
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static void voar(CommandContext<CommandSourceStack> ctx, int x, int z) throws CommandSyntaxException {
		voarPara(ctx.getSource().getPlayerOrException(), x, z, IntegerArgumentType.getInteger(ctx, "altura"),
				FloatArgumentType.getFloat(ctx, "yaw"), FloatArgumentType.getFloat(ctx, "pitch"));
	}

	/** Como voarPara, mas recuando na direção contrária ao olhar, para (x, z) ficar no meio da foto. */
	private static void voarOlhando(ServerPlayer jogador, int x, int z, int altura, float yaw, float pitch) {
		if (pitch >= 60) {
			voarPara(jogador, x, z, altura, yaw, pitch);
			return;
		}
		ServerLevel level = jogador.serverLevel();
		int topo = level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
		// os olhos ficam 1,6 acima dos pés; yaw 0 olha para +z, então a câmera vai para -z do alvo
		double recuo = (altura + 1.6) / Math.tan(Math.toRadians(Math.max(pitch, 5.0F)));
		double r = Math.toRadians(yaw);
		double cx = x + 0.5 + Math.sin(r) * recuo;
		double cz = z + 0.5 - Math.cos(r) * recuo;
		int bx = (int) Math.floor(cx);
		int bz = (int) Math.floor(cz);
		int chaoDaCamera = level.getChunk(bx >> 4, bz >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, bx & 15, bz & 15);
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, cx, Math.max(topo + 1 + altura, chaoDaCamera + 2), cz, yaw, pitch);
	}

	private static void voarPara(ServerPlayer jogador, int x, int z, int altura, float yaw, float pitch) {
		ServerLevel level = jogador.serverLevel();
		// ChunkAccess.getHeight devolve o bloco do topo; o ar logo acima é +1.
		int topo = level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x + 0.5, topo + 1 + altura, z + 0.5, yaw, pitch);
	}
}
