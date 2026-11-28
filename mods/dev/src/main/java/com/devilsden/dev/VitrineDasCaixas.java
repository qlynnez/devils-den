package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * A VITRINE DAS CAIXAS (a F3 da rota nova, 28/11/2026; /dd caixas): a mistura pelo cliente (os desgastes do mesmo volume na lista do
 * blockstate, que o jogo sorteia pela posição; o lab/mistura_das_caixas.py) só aparece numa GRADE do mesmo estado. No chão de concreto, as
 * grades de N × N de cada caixa, todas de frente para o norte, de onde vem a câmera; duas fileiras (a 2ª 16 blocos ao sul). E a câmera na caixa
 * mais perto no mundo (o mercado, o depósito, a feira, a calçada, a base). ⚠ Escreve no mundo de teste.
 * <pre>
 * /dd caixas                       as grades (a 1ª fileira 8 blocos ao sul de quem chama)
 * /dd caixas ver G D               a câmera a D blocos ao norte da frente da grade G, o olho 2 blocos acima do chão, olhando o meio dela
 * /dd caixas perto BLOCO RAIO D    a câmera a D blocos da caixa BLOCO mais perto (o id da decoração, ou ruinas.id e carros.id), nos chunks
 *                                  carregados a até RAIO; do lado da frente dela, ou do 1º lado com o ar livre até ela
 * </pre>
 */
final class VitrineDasCaixas {
	/** O lado da grade (N × N caixas). */
	static final int N = 4;
	/** O vão entre as grades (blocos). */
	static final int VAO = 2;
	/** As grades por fileira. */
	static final int POR_FILEIRA = 10;
	/** O passo entre as fileiras (blocos, de norte a sul). */
	static final int FILEIRA = 16;
	/**
	 * As grades: o bloco (o id da decoração, ou ruinas:id e carros:id), o estado (as propriedades além do rumo) e o nome. A caixa na laje
	 * fica de fora (é a caixa de papelão descida na meia laje: a mesma textura).
	 */
	static final String[][] GRADES = {
			{"caixa_de_papelao", "estado=inteiro,variante=0", "a caixa de papelão (a de sempre), inteira"},
			{"caixa_de_papelao", "estado=gasto,variante=0", "a caixa de papelão, gasta"},
			{"caixa_de_papelao", "estado=inteiro,variante=1", "a caixa de papelão amarrada com a corda"},
			{"caixa_de_papelao", "estado=inteiro,variante=5", "a caixa de papelão amarrada rasgada"},
			{"caixas_de_arquivo", "estado=inteiro,variante=2", "a pilha de arquivo parda (papelão)"},
			{"caixas_de_arquivo", "estado=inteiro,variante=0", "a pilha de arquivo azul (polionda)"},
			{"engradados", "estado=inteiro", "os engradados (plástico)"},
			{"banca_de_caixotes", "estado=inteiro", "a banca de caixotes (madeira)"},
			{"bau_de_pe_de_cama", "estado=inteiro,variante=0", "o baú de pé de cama (madeira)"},
			{"bau_de_brinquedos", "estado=inteiro,variante=0", "o baú de brinquedos (madeira pintada)"},
			{"prateleira_porta_pallet", "estado=inteiro,variante=0", "a porta-pallet (a caixa esquecida)"},
			{"gondola", "estado=inteiro,variante=0", "a gôndola (os pacotes)"},
			{"embalagem_de_comida", "estado=inteiro,variante=0", "a caixa de pizza"},
			{"produtos_no_chao", "estado=inteiro,variante=0", "os produtos no chão"},
			{"ruinas:pallet", "forma=caixas,laje=false", "o pallet com as caixas (Ruínas)"},
			{"ruinas:banca_da_feira", "forma=seca", "a banca da feira (os caixotes; Ruínas)"},
			{"ruinas:caixa_militar", "forma=0", "a caixa militar fechada (Ruínas)"},
			{"ruinas:dentes_soltos", "forma=1", "os dentes de caçamba na caixa de madeira (Ruínas)"},
			{"carros:caixa_de_isopor", "cor=0,forma=0", "a caixa de isopor branca fechada (Carros)"},
			{"carros:caixa_de_isopor", "cor=0,forma=1", "a caixa de isopor branca aberta (Carros)"}};
	/** O canto noroeste da 1ª grade (o pé das caixas). */
	static volatile int[] canto;

	private VitrineDasCaixas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("caixas").executes(VitrineDasCaixas::montar)
				.then(Commands.literal("ver").then(Commands.argument("grade", IntegerArgumentType.integer(0, GRADES.length - 1))
						.then(Commands.argument("distancia", IntegerArgumentType.integer(1, 12)).executes(VitrineDasCaixas::ver))))
				.then(Commands.literal("perto").then(Commands.argument("bloco", StringArgumentType.string())
						.then(Commands.argument("raio", IntegerArgumentType.integer(4, 192))
								.then(Commands.argument("distancia", IntegerArgumentType.integer(1, 8)).executes(VitrineDasCaixas::perto)))))));
	}

	/**
	 * O bloco pelo id curto (o da decoração; ruinas:id e carros:id, ou ruinas.id e carros.id no comando: o Brigadier não aceita o ":" num
	 * argumento sem aspas, e o comando falhava calado).
	 */
	static Block bloco(String id) {
		id = id.replace('.', ':');
		String ns = id.startsWith("ruinas:") ? "devilsden_ruinas" : id.startsWith("carros:") ? "devilsden_carros" : "devilsden_decoracao";
		String nome = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
		return BuiltInRegistries.BLOCK.get(new ResourceLocation(ns, nome));
	}

	/** O estado com a propriedade dada pelo nome e pelo valor serializado (o mesmo texto do blockstate). */
	@SuppressWarnings({"unchecked", "rawtypes"})
	static BlockState com(BlockState s, String nome, String valor) {
		Property p = s.getBlock().getStateDefinition().getProperty(nome);
		if (p == null) {
			return s;
		}
		java.util.Optional v = p.getValue(valor);
		return v.isPresent() ? s.setValue(p, (Comparable) v.get()) : s;
	}

	/** O estado da grade g, de frente para o norte. */
	static BlockState estado(int g) {
		BlockState s = com(bloco(GRADES[g][0]).defaultBlockState(), "facing", "north");
		for (String par : GRADES[g][1].split(",")) {
			String[] kv = par.split("=");
			s = com(s, kv[0], kv[1]);
		}
		return s;
	}

	/** O canto noroeste da grade g (o x, o z). */
	static int[] cantoDa(int g) {
		return new int[] {canto[0] + (g % POR_FILEIRA) * (N + VAO), canto[2] + (g / POR_FILEIRA) * FILEIRA};
	}

	static int montar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int largura = POR_FILEIRA * (N + VAO);
		int x0 = jogador.getBlockX() - largura / 2;
		int y0 = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 8;
		canto = new int[] {x0, y0, z0};
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int fileiras = (GRADES.length + POR_FILEIRA - 1) / POR_FILEIRA;
		// o chão de concreto e o ar em cima (3 blocos: a porta-pallet tem 26 px), da frente da câmera (8 ao norte) ao fim da última fileira
		for (int x = x0 - VAO; x <= x0 + largura; x++) {
			for (int z = z0 - 9; z <= z0 + (fileiras - 1) * FILEIRA + N + 1; z++) {
				level.setBlock(pos.set(x, y0 - 1, z), com.devilsden.ruinas.BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				for (int y = y0; y <= y0 + 3; y++) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		List<String> faltam = new ArrayList<>();
		for (int g = 0; g < GRADES.length; g++) {
			if (bloco(GRADES[g][0]) == Blocks.AIR) {
				faltam.add(GRADES[g][0]);
				continue;
			}
			BlockState s = estado(g);
			int[] c = cantoDa(g);
			for (int i = 0; i < N; i++) {
				for (int j = 0; j < N; j++) {
					level.setBlock(pos.set(c[0] + i, y0, c[1] + j), s, 2);
				}
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] caixas: %d grades de %d x %d em (%d, %d, %d)%s", GRADES.length, N, N, x0, y0, z0,
				faltam.isEmpty() ? "" : "; os blocos que não existem: " + faltam);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A câmera com o olho em (x, olho, z), olhando para o ponto (ax, ay, az). */
	static void olhar(ServerPlayer jogador, double x, double olho, double z, double ax, double ay, double az) {
		double dx = ax - x;
		double dz = az - z;
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(ay - olho, Math.hypot(dx, dz)));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, olho - 1.62, z, yaw, pitch);
	}

	static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (canto == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas: a vitrine ainda não foi posta (/dd caixas)"));
			return 0;
		}
		int g = IntegerArgumentType.getInteger(ctx, "grade");
		int d = IntegerArgumentType.getInteger(ctx, "distancia");
		int[] c = cantoDa(g);
		double meioX = c[0] + N / 2.0;
		double meioZ = c[1] + N / 2.0;
		olhar(jogador, meioX, canto[1] + 2.0, c[1] - d, meioX, canto[1] + 0.35, meioZ);
		String texto = String.format(Locale.ROOT, "[dd] caixas ver %d a %d blocos: %s", g, d, GRADES[g][2]);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O ar livre (sem colisão) na célula. */
	static boolean livre(ServerLevel level, BlockPos p) {
		return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
	}

	/**
	 * A CAIXA MAIS PERTO no mundo: varre os chunks carregados a até RAIO de quem chama (a altura, metade disso), acha o bloco mais perto e põe a
	 * câmera a D blocos dele, o olho 1,7 acima do pé da caixa, olhando o meio dela: do lado da frente (o rumo do bloco) se o ar está livre até
	 * lá, senão do 1º lado livre (a esquerda, a direita, o de trás), senão mais perto.
	 */
	static int perto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String qual = StringArgumentType.getString(ctx, "bloco");
		Block alvo = bloco(qual);
		if (alvo == Blocks.AIR) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas perto: o bloco não existe: " + qual));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		int d = IntegerArgumentType.getInteger(ctx, "distancia");
		BlockPos c = jogador.blockPosition();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos melhor = null;
		double d2 = Double.MAX_VALUE;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (!level.hasChunkAt(pos.set(c.getX() + dx, c.getY(), c.getZ() + dz))) {
					continue;
				}
				for (int dy = -raio / 2; dy <= raio / 2; dy++) {
					if (!level.getBlockState(pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz)).is(alvo)) {
						continue;
					}
					double q = (double) dx * dx + dy * dy + dz * dz;
					if (q < d2) {
						d2 = q;
						melhor = pos.immutable();
					}
				}
			}
		}
		if (melhor == null) {
			String falha = "[dd] caixas perto: só há 0 (" + qual + ") a até " + raio + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		BlockState s = level.getBlockState(melhor);
		Property<?> rumo = s.getBlock().getStateDefinition().getProperty("facing");
		Direction frente = rumo != null && s.getValue(rumo) instanceof Direction f ? f : Direction.NORTH;
		Direction[] lados = {frente, frente.getCounterClockWise(), frente.getClockWise(), frente.getOpposite()};
		Direction escolhido = null;
		int dist = d;
		for (int k = d; k >= 1 && escolhido == null; k--) {
			for (Direction l : lados) {
				boolean ok = true;
				for (int i = 1; i <= k && ok; i++) {
					BlockPos p = melhor.relative(l, i);
					ok = livre(level, p.above()) && (i < k || livre(level, p));
				}
				if (ok) {
					escolhido = l;
					dist = k;
					break;
				}
			}
		}
		if (escolhido == null) {
			escolhido = frente;
		}
		BlockPos cam = melhor.relative(escolhido, dist);
		olhar(jogador, cam.getX() + 0.5, melhor.getY() + 1.7, cam.getZ() + 0.5, melhor.getX() + 0.5, melhor.getY() + 0.4, melhor.getZ() + 0.5);
		String texto = String.format(Locale.ROOT, "[dd] caixas perto: %s em (%d, %d, %d) %s; a câmera a %d blocos do lado %s", qual, melhor.getX(),
				melhor.getY(), melhor.getZ(), s, dist, escolhido.getName());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
