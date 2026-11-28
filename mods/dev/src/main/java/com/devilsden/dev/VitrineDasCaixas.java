package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
 * /dd caixas perto BLOCO RAIO D    a câmera a D blocos da caixa BLOCO mais perto (o id da decoração, ou ruinas.id e carros.id; entre aspas,
 *                                  o estado: "ruinas.pallet[forma=caixas]"), nos chunks carregados a até RAIO; do lado da frente dela, ou do
 *                                  1º lado com o ar livre até ela na altura dela e na de cima (senão, de cima)
 * /dd caixas perto BLOCO RAIO D FAMILIA DESGASTE   o mesmo, só a caixa em que o cliente sorteia o DESGASTE (o sufixo do modelo, como
 *                                  "lascado2"; "naointeiro" é qualquer um menos o inteiro), pela sequência da FAMILIA (a revisão da F3)
 * /dd caixas desgaste BLOCO ESTADO FAMILIA DESGASTE   põe a caixa (o ESTADO como no blockstate, "forma=podre") nas 3 primeiras posições a
 *                                  leste de quem chama em que o cliente sorteia o DESGASTE, no chão de concreto, e a câmera a 2 blocos
 * </pre>
 * O SORTEIO do cliente (a regra do MisturaDoClienteTest): a semente da posição (Mth.getSeed), o gerador de 48 bits e o
 * Math.abs((int) nextLong()) % total, na ordem da lista. As SEQUENCIAS repetem as listas do lab/mistura_das_caixas.py (a FAMILIAS): toda
 * lista de um material tem a mesma ordem e os mesmos pesos (o medidor confere). Como a conta não lê os recursos, o ANTES (sem as listas)
 * acha as mesmas posições.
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
			{"produtos_no_chao", "estado=inteiro,variante=1", "os produtos no chão: o saco de arroz (o pacote de plástico, a família dele)"},
			{"ruinas:pallet", "forma=caixas,laje=false", "o pallet com as caixas (Ruínas)"},
			{"ruinas:banca_da_feira", "forma=seca", "a banca da feira (os caixotes; Ruínas)"},
			{"ruinas:caixa_militar", "forma=0", "a caixa militar fechada (Ruínas)"},
			{"ruinas:dentes_soltos", "forma=1", "os dentes de caçamba na caixa de madeira (Ruínas)"},
			{"carros:caixa_de_isopor", "cor=0,forma=0", "a caixa de isopor branca fechada (Carros)"},
			{"carros:caixa_de_isopor", "cor=0,forma=1", "a caixa de isopor branca aberta (Carros)"},
			// a revisão da F3 (28/11/2026): as quatro caixas que não tinham foto
			{"esteira_de_roletes", "estado=inteiro,variante=1", "a esteira de roletes (as caixas)"},
			{"prateleira_de_parede", "estado=inteiro,variante=0", "a prateleira de parede (os produtos)"},
			{"prateleiras_caidas", "estado=inteiro,variante=1", "as prateleiras caídas (as caixinhas)"},
			{"carrinho_de_compras", "estado=inteiro,variante=4", "o carrinho de compras com os pacotes"}};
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
								.then(Commands.argument("distancia", IntegerArgumentType.integer(1, 8)).executes(VitrineDasCaixas::perto)
										.then(Commands.argument("familia", StringArgumentType.word())
												.then(Commands.argument("desgaste", StringArgumentType.word()).executes(VitrineDasCaixas::perto)))))))
				.then(Commands.literal("desgaste").then(Commands.argument("bloco", StringArgumentType.string())
						.then(Commands.argument("estado", StringArgumentType.string())
								.then(Commands.argument("familia", StringArgumentType.word())
										.then(Commands.argument("desgaste", StringArgumentType.word()).executes(VitrineDasCaixas::desgaste))))))));
	}

	/**
	 * O bloco pelo id curto (o da decoração; ruinas:id e carros:id, ou ruinas.id e carros.id no comando: o Brigadier não aceita o ":" num
	 * argumento sem aspas, e o comando falhava calado).
	 */
	static Block bloco(String id) {
		id = id.replace('.', ':');
		if (id.contains("[")) {
			id = id.substring(0, id.indexOf('['));
		}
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
	 * As SEQUENCIAS das listas de cada família (o lab/mistura_das_caixas.py, a FAMILIAS: o sufixo do modelo e o peso, na ordem da lista).
	 */
	static final Map<String, Object[]> SEQUENCIAS = Map.of(
			"papelao_solto", new Object[] {"inteiro", 8, "desbotado1", 5, "desbotado2", 5, "umido1", 5, "umido2", 5, "rasgado1", 3, "rasgado2", 3,
					"desmanchando1", 3, "desmanchando2", 3},
			"papelao_dentro", new Object[] {"inteiro", 4, "desbotado1", 6, "umido1", 5, "desmanchando1", 5},
			"pacote", new Object[] {"inteiro", 6, "desbotado1", 7, "umido1", 7},
			"madeira", new Object[] {"inteiro", 12, "cinza1", 5, "cinza2", 5, "podre1", 5, "podre2", 5, "lascado1", 4, "lascado2", 4},
			"plastico", new Object[] {"inteiro", 14, "desbotado1", 6, "desbotado2", 6, "rachado1", 4, "rachado2", 4, "sem_canto1", 3, "sem_canto2", 3},
			"isopor", new Object[] {"inteiro", 18, "rachado1", 6, "rachado2", 6, "sem_canto1", 5, "sem_canto2", 5});

	/** O desgaste que o cliente sorteia na posição, pela sequência da família (null se a família não existe). */
	static String sorteio(String familia, BlockPos p) {
		Object[] s = SEQUENCIAS.get(familia);
		if (s == null) {
			return null;
		}
		int total = 0;
		for (int i = 1; i < s.length; i += 2) {
			total += (Integer) s[i];
		}
		net.minecraft.util.RandomSource r = new net.minecraft.world.level.levelgen.LegacyRandomSource(0L);
		r.setSeed(net.minecraft.util.Mth.getSeed(p.getX(), p.getY(), p.getZ()));
		int indice = Math.abs((int) r.nextLong()) % total;
		for (int i = 0; i < s.length; i += 2) {
			indice -= (Integer) s[i + 1];
			if (indice < 0) {
				return (String) s[i];
			}
		}
		return "inteiro";
	}

	/** O sorteio da posição serve ao filtro ('naointeiro' é qualquer um menos o inteiro)? */
	static boolean serve(String familia, String desgaste, BlockPos p) {
		if (familia == null) {
			return true;
		}
		String s = sorteio(familia, p);
		return "naointeiro".equals(desgaste) ? s != null && !"inteiro".equals(s) : desgaste.equals(s);
	}

	/** O estado pedido entre colchetes ("ruinas.pallet[forma=caixas]") confere com o do bloco? */
	static boolean temOEstado(BlockState s, String id) {
		if (!id.contains("[")) {
			return true;
		}
		for (String par : id.substring(id.indexOf('[') + 1, id.lastIndexOf(']')).split(",")) {
			String[] kv = par.split("=");
			Property<?> p = s.getBlock().getStateDefinition().getProperty(kv[0]);
			if (p == null || !kv[1].equals(nomeDoValor(s, p))) {
				return false;
			}
		}
		return true;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static String nomeDoValor(BlockState s, Property p) {
		return p.getName(s.getValue(p));
	}

	private static String opcional(CommandContext<CommandSourceStack> ctx, String nome) {
		try {
			return StringArgumentType.getString(ctx, nome);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * A CAIXA MAIS PERTO no mundo: varre os chunks carregados a até RAIO de quem chama (a altura, metade disso), acha o bloco mais perto (com o
	 * estado pedido e, se dado, o desgaste que o cliente sorteia ali) e põe a câmera a D blocos dele, o olho 1,7 acima do pé da caixa, olhando
	 * o meio dela: do lado da frente (o rumo do bloco) se o ar está livre até lá na altura da caixa e na de cima (a revisão da F3: uma caixa no
	 * chão na frente do alvo o escondia), senão do 1º lado livre, senão de cima.
	 */
	static int perto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String qual = StringArgumentType.getString(ctx, "bloco");
		String familia = opcional(ctx, "familia");
		String desgaste = opcional(ctx, "desgaste");
		Block alvo = bloco(qual);
		if (alvo == Blocks.AIR) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas perto: o bloco não existe: " + qual));
			return 0;
		}
		if (familia != null && !SEQUENCIAS.containsKey(familia)) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas perto: a família não existe: " + familia + " " + SEQUENCIAS.keySet()));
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
					BlockState s = level.getBlockState(pos.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz));
					if (!s.is(alvo) || !temOEstado(s, qual) || !serve(familia, desgaste, pos)) {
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
			String falha = "[dd] caixas perto: só há 0 (" + qual + (familia != null ? " " + desgaste : "") + ") a até " + raio + " blocos";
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
		// a frente em todas as distâncias antes dos lados (a 2ª revisão: o laço pegava o lado a 3 antes da frente a 2)
		for (Direction l : lados) {
			for (int k = d; k >= 2 && escolhido == null; k--) {
				boolean ok = true;
				for (int i = 1; i <= k && ok; i++) {
					BlockPos p = melhor.relative(l, i);
					ok = livre(level, p) && livre(level, p.above());
				}
				if (ok) {
					escolhido = l;
					dist = k;
				}
			}
			if (escolhido != null) {
				break;
			}
		}
		String lado;
		if (escolhido != null) {
			BlockPos cam = melhor.relative(escolhido, dist);
			olhar(jogador, cam.getX() + 0.5, melhor.getY() + 1.7, cam.getZ() + 0.5, melhor.getX() + 0.5, melhor.getY() + 0.4, melhor.getZ() + 0.5);
			lado = "a " + dist + " blocos do lado " + escolhido.getName();
		} else {
			// nenhum lado livre: de cima, um pouco para a frente, subindo até o pé e a cabeça ficarem no ar livre (a 2ª revisão: o jogo
			// empurrava a câmera posta dentro de um bloco)
			BlockPos cam = melhor.relative(frente, 1).above(2);
			for (int sobe = 0; sobe < 8 && !(livre(level, cam) && livre(level, cam.above())); sobe++) {
				cam = cam.above();
			}
			olhar(jogador, cam.getX() + 0.5, cam.getY() + 1.62, cam.getZ() + 0.5, melhor.getX() + 0.5, melhor.getY() + 0.4, melhor.getZ() + 0.5);
			lado = "de cima (nenhum lado livre), o pé em y " + cam.getY();
			if (jogador.blockPosition().distManhattan(cam) > 1) {
				lado += " (AVISO: a câmera não ficou onde foi posta: " + jogador.blockPosition() + ")";
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] caixas perto: %s em (%d, %d, %d) %s; o cliente sorteia %s; a câmera %s", qual, melhor.getX(),
				melhor.getY(), melhor.getZ(), s, familia != null ? sorteio(familia, melhor) : "?", lado);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A CAIXA COM O DESGASTE PEDIDO (a revisão da F3: as fotos de perto do lascado, do úmido, do rasgado e do cinza): procura, a leste de quem
	 * chama (de x + 2 em diante, a 3 blocos ao sul), as 3 primeiras posições em que o cliente sorteia o DESGASTE pela sequência da FAMILIA,
	 * com 2 blocos de vão entre elas; põe ali o chão de concreto, o ar em volta e a caixa no ESTADO dado (de frente para o norte, salvo o
	 * facing do estado); e a câmera a 2,2 blocos ao norte da 1ª, o olho 1,75 acima do pé dela, olhando o meio dela.
	 */
	static int desgaste(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String qual = StringArgumentType.getString(ctx, "bloco");
		String estado = StringArgumentType.getString(ctx, "estado");
		String familia = StringArgumentType.getString(ctx, "familia");
		String desgaste = StringArgumentType.getString(ctx, "desgaste");
		Block alvo = bloco(qual);
		if (alvo == Blocks.AIR || !SEQUENCIAS.containsKey(familia)) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas desgaste: o bloco ou a família não existe: " + qual + " " + familia));
			return 0;
		}
		BlockState s = com(alvo.defaultBlockState(), "facing", "north");
		for (String par : estado.split(",")) {
			String[] kv = par.split("=");
			if (kv.length == 2) {
				s = com(s, kv[0], kv[1]);
			}
		}
		int y = jogador.getBlockY();
		int z = jogador.getBlockZ() + 3;
		List<BlockPos> achadas = new ArrayList<>();
		for (int x = jogador.getBlockX() + 2; x < jogador.getBlockX() + 400 && achadas.size() < 3; x++) {
			BlockPos p = new BlockPos(x, y, z);
			if (desgaste.equals(sorteio(familia, p)) && (achadas.isEmpty() || x - achadas.get(achadas.size() - 1).getX() >= 3)) {
				achadas.add(p);
			}
		}
		if (achadas.isEmpty()) {
			ctx.getSource().sendFailure(Component.literal("[dd] caixas desgaste: nenhuma posição com " + desgaste + " em 400 blocos"));
			return 0;
		}
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (BlockPos p : achadas) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -3; dz <= 1; dz++) {
					level.setBlock(m.set(p.getX() + dx, y - 1, p.getZ() + dz), com.devilsden.ruinas.BlocosRuinas.CONCRETO.defaultBlockState(), 2);
					for (int dy = 0; dy <= 3; dy++) {
						level.setBlock(m.set(p.getX() + dx, y + dy, p.getZ() + dz), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			level.setBlock(p, s, 2);
		}
		BlockPos a = achadas.get(0);
		// o olho a 1,75 do chão (o pé fica acima do concreto: com o olho a 1,3, o pé caía dentro do chão e o jogo empurrava a câmera para longe)
		olhar(jogador, a.getX() + 0.5, y + 1.75, a.getZ() - 2.2, a.getX() + 0.5, y + 0.35, a.getZ() + 0.5);
		String texto = String.format(Locale.ROOT, "[dd] caixas desgaste: %s [%s] com %s (%s) em %s; a câmera a 2 blocos ao norte da 1ª", qual, estado,
				desgaste, familia, achadas);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
