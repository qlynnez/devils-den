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

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.carros.loot.AbrirVeiculo;
import com.devilsden.carros.loot.Compartimento;
import com.devilsden.carros.loot.CompartimentosDoVeiculo;
import com.devilsden.carros.loot.ContainerDoVeiculo;
import com.devilsden.carros.loot.LootDoVeiculo;
import com.devilsden.carros.loot.PlanoDoLoot;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os subcomandos de {@code /dd loot veiculos} do loot nos veículos (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a lista em
 * docs/design/estudos/alpha-jogavel/lista-l2.md). SÓ a L2 escreve aqui (a família dev-l2); tudo mora debaixo do literal {@code veiculos}
 * (a regra do integrador de 20/11/2026: nenhum literal das outras frentes; o Brigadier junta os ramos de mesmo nome).
 *
 * <pre>
 * /dd loot veiculos vitrine X Y Z [cheia]        um de cada tipo do pacote 1 (e as variações dos acessórios) em fila, de 8 em 8 blocos em x,
 *                                                de frente para o sul, no chão de pedra em Y; "cheia": todo compartimento com a tabela
 * /dd loot veiculos provar X Y Z NOME            abre por trás e pela frente cada veículo da vitrine de X Y Z (como o clique), e grava em
 *                                                saida/NOME/vitrine.json o compartimento, a tela, os itens e o sinal de cada um
 * /dd loot veiculos abrir POS tras|frente NOME   o comando de abrir (a estação): o jogador vai para o lado do veículo do bloco POS (um pedaço
 *                                                ou o do meio), olha o ponto e o veículo abre como no clique; saida/NOME/abrir.json
 * /dd loot veiculos tela NOME                    a tela aberta agora: é a nossa? os lugares, os itens, a distância ao ponto e ao bloco da
 *                                                ficha, o stillValid; saida/NOME/tela.json
 * /dd loot veiculos fechar                       fecha a tela do jogador
 * /dd loot veiculos ver POS tras|frente DIST     a câmera a DIST blocos do lado do veículo, olhando o ponto (a foto do sinal)
 * /dd loot veiculos quebrar POS NOME             quebra o veículo (o derramar): os itens que ele tinha contra os que caíram; saida/NOME/quebrar.json
 * /dd loot veiculos medir RAIO NOME              os veículos dos chunks carregados a até RAIO chunks: por tipo e compartimento, quantos com a
 *                                                tabela contra a chance da lista; saida/NOME/medir.json
 * </pre>
 * O pacote 2 (20/11/2026; o LootVeiculosPacote2): {@code vitrine2 X Y Z [cheia]} e {@code provar2 X Y Z NOME} (os tipos novos em grade, cada
 * um por trás e pela frente, ou por baixo e por cima na seção de avião), {@code aviao RAIO NOME [cheio]} (as seções dos aviões do mundo:
 * cada célula clicada cai na seção dona, e o compartimento é o dela) e {@code miudos X Y Z NOME} (os miúdos que vasculham: 40 de cada,
 * o 1º e o 2º clique, a forma aberta e a vazia).
 */
final class ComandosLootVeiculos {
	/** O passo da vitrine em x (blocos). */
	static final int PASSO = 8;
	/** A altura do clique, do chão do veículo (blocos). */
	static final double ALTURA_DO_CLIQUE = 0.6;

	/** Um item da vitrine: o tipo, os acessórios e o nome. */
	record Item(TipoDeCarro tipo, int extras, String nome) {
	}

	private ComandosLootVeiculos() {
	}

	/** A vitrine: um de cada tipo do pacote 1 com um dentro, as variações dos acessórios e dois dos fora (a bicicleta e o reboque). */
	static List<Item> itens() {
		List<Item> l = new ArrayList<>();
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN, TipoDeCarro.PICAPE_DUPLA}) {
			l.add(new Item(t, 0, t.nome()));
		}
		l.add(new Item(TipoDeCarro.PICAPE_DUPLA, TipoDeCarro.PICAPE_DUPLA.bit("capota"), "picape_dupla com a capota"));
		l.add(new Item(TipoDeCarro.PICAPE_DUPLA, TipoDeCarro.PICAPE_DUPLA.bit("xadrez"), "picape_dupla com o xadrez (o camburão)"));
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.POLICIA, TipoDeCarro.AMBULANCIA, TipoDeCarro.BOMBEIRO, TipoDeCarro.ONIBUS,
				TipoDeCarro.CAMINHAO_BAU, TipoDeCarro.CAMINHAO_TANQUE, TipoDeCarro.CAMINHAO_ABERTO}) {
			l.add(new Item(t, 0, t.nome()));
		}
		l.add(new Item(TipoDeCarro.CAMINHAO_ABERTO, TipoDeCarro.CAMINHAO_ABERTO.bit("caixotes"), "caminhao_aberto com os caixotes"));
		l.add(new Item(TipoDeCarro.BASCULANTE, 0, "basculante"));
		l.add(new Item(TipoDeCarro.MOTO, 0, "moto"));
		l.add(new Item(TipoDeCarro.MOTO, TipoDeCarro.MOTO.bit("bau"), "moto com o bauleto"));
		l.add(new Item(TipoDeCarro.MOTO, TipoDeCarro.MOTO.bit("entrega"), "moto com o baú de entrega"));
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.JIPE, TipoDeCarro.CAMINHAO_MILITAR, TipoDeCarro.BLINDADO, TipoDeCarro.HELICOPTERO,
				TipoDeCarro.CAMINHAO_TANQUE_MILITAR}) {
			l.add(new Item(t, 0, t.nome()));
		}
		l.add(new Item(TipoDeCarro.CAMINHAO_COM_SHELTER, TipoDeCarro.CAMINHAO_COM_SHELTER.bit("shelter"), "caminhao_com_shelter com o shelter"));
		l.add(new Item(TipoDeCarro.BICICLETA, 0, "bicicleta (fora)"));
		l.add(new Item(TipoDeCarro.REBOQUE_MILITAR, 0, "reboque_militar (fora)"));
		return l;
	}

	/** O veículo do item k da vitrine de (x, y, z): o meio em (x + 8k + 0.5, z + 0.5), de frente para o sul (o rumo 0). */
	static Carro carroDaVitrine(Item it, int k, BlockPos origem) {
		return new Carro(it.tipo(), origem.getX() + PASSO * k + 0.5, origem.getZ() + 0.5, origem.getY(), 0, 0, 0, Postura.Apoio.CHAO, 0x8E8F86, -1, 1,
				0, 0, -1, -1, 0, it.extras(), 0, 1000L + k);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(Commands.literal("veiculos")
				.then(Commands.literal("vitrine").then(Commands.argument("origem", BlockPosArgument.blockPos())
						.executes(c -> vitrine(c, false))
						.then(Commands.literal("cheia").executes(c -> vitrine(c, true)))))
				.then(Commands.literal("provar").then(Commands.argument("origem", BlockPosArgument.blockPos())
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootVeiculos::provar))))
				.then(Commands.literal("abrir").then(Commands.argument("pos", BlockPosArgument.blockPos())
						.then(Commands.literal("tras").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> abrir(c, true))))
						.then(Commands.literal("frente").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> abrir(c, false))))))
				.then(Commands.literal("tela").then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootVeiculos::tela)))
				.then(Commands.literal("fechar").executes(ComandosLootVeiculos::fechar))
				.then(Commands.literal("ver").then(Commands.argument("pos", BlockPosArgument.blockPos())
						.then(Commands.literal("tras").then(Commands.argument("dist", IntegerArgumentType.integer(1, 32)).executes(c -> ver(c, true))))
						.then(Commands.literal("frente").then(Commands.argument("dist", IntegerArgumentType.integer(1, 32)).executes(c -> ver(c, false))))))
				.then(Commands.literal("quebrar").then(Commands.argument("pos", BlockPosArgument.blockPos())
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootVeiculos::quebrar))))
				.then(Commands.literal("medir").then(Commands.argument("raio", IntegerArgumentType.integer(1, 32))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosLootVeiculos::medir))))
				// o pacote 2 (20/11/2026): a vitrine e o provar dos tipos novos, o avião do mundo por seção, os miúdos
				.then(Commands.literal("vitrine2").then(Commands.argument("origem", BlockPosArgument.blockPos())
						.executes(c -> LootVeiculosPacote2.vitrine(c, false))
						.then(Commands.literal("cheia").executes(c -> LootVeiculosPacote2.vitrine(c, true)))))
				.then(Commands.literal("provar2").then(Commands.argument("origem", BlockPosArgument.blockPos())
						.then(Commands.argument("nome", StringArgumentType.word()).executes(LootVeiculosPacote2::provar))))
				.then(Commands.literal("aviao").then(Commands.argument("raio", IntegerArgumentType.integer(1, 32))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(c -> LootVeiculosPacote2.aviao(c, false))
								.then(Commands.literal("cheio").executes(c -> LootVeiculosPacote2.aviao(c, true))))))
				.then(Commands.literal("miudos").then(Commands.argument("origem", BlockPosArgument.blockPos())
						.then(Commands.argument("nome", StringArgumentType.word()).executes(LootVeiculosPacote2::miudos)))))));
	}

	// ------------------------------------------------------------------------------------ a vitrine

	private static int vitrine(CommandContext<CommandSourceStack> ctx, boolean cheia) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos origem = BlockPosArgument.getBlockPos(ctx, "origem");
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Item> l = itens();
		int com = 0;
		for (int k = 0; k < l.size(); k++) {
			Carro c = carroDaVitrine(l.get(k), k, origem);
			int cx = origem.getX() + PASSO * k;
			// a vitrine de antes no mesmo lugar sai sem derramar (o Clearable antes do ar: tirar um pedaço quebra o veículo inteiro)
			for (int x = cx - 3; x <= cx + 3; x++) {
				for (int z = origem.getZ() - 9; z <= origem.getZ() + 9; z++) {
					for (int y = origem.getY() - 1; y < origem.getY() + 7; y++) {
						if (level.getBlockEntity(pos.set(x, y, z)) instanceof CarroBlockEntity velho) {
							velho.clearContent();
						}
					}
				}
			}
			for (int x = cx - 3; x <= cx + 3; x++) {
				for (int z = origem.getZ() - 9; z <= origem.getZ() + 9; z++) {
					for (int y = origem.getY(); y < origem.getY() + 7; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
					level.setBlock(pos.set(x, origem.getY() - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
				}
			}
			for (int chx = Math.floorDiv(cx - 3, 16); chx <= Math.floorDiv(cx + 3, 16); chx++) {
				for (int chz = Math.floorDiv(origem.getZ() - 9, 16); chz <= Math.floorDiv(origem.getZ() + 9, 16); chz++) {
					Estacionar.colocar(level, c, Mecanismo.REPOUSO, chx * 16, chz * 16, pos, null);
				}
			}
			CarroBlockEntity be = fichaDe(level, c);
			if (be != null && cheia) {
				be.planejarLoot(level.getSeed(), true);
			}
			com += be != null ? 1 : 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos vitrine: %d itens (%d com a ficha) de (%d, %d, %d) a cada %d blocos em x%s",
				l.size(), com, origem.getX(), origem.getY(), origem.getZ(), PASSO, cheia ? ", cheia" : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return com;
	}

	/** A ficha do veículo posto (a coluna do meio dele, de baixo para cima), ou null. */
	@Nullable
	static CarroBlockEntity fichaDe(ServerLevel level, Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == c.mestreX() && cel.z() == c.mestreZ() && level.getBlockEntity(new BlockPos(cel.x(), cel.y(), cel.z())) instanceof CarroBlockEntity be
					&& be.tipo() == c.tipo()) {
				return be;
			}
		}
		return null;
	}

	/** Abre por trás e pela frente cada veículo da vitrine de 'origem', como o clique, e grava o que cada um deu. */
	private static int provar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos origem = BlockPosArgument.getBlockPos(ctx, "origem");
		String nome = StringArgumentType.getString(ctx, "nome");
		List<Item> l = itens();
		List<Map<String, Object>> linhas = new ArrayList<>();
		int abertos = 0;
		for (int k = 0; k < l.size(); k++) {
			Carro posto = carroDaVitrine(l.get(k), k, origem);
			CarroBlockEntity be = fichaDe(level, posto);
			for (boolean tras : new boolean[] {true, false}) {
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("indice", k);
				m.put("veiculo", l.get(k).nome());
				m.put("lado", tras ? "tras" : "frente");
				if (be == null) {
					m.put("erro", "sem a ficha");
					linhas.add(m);
					continue;
				}
				Carro c = be.carro();
				Vec3 ponto = ponto(c, tras);
				m.put("porta_aberta_antes", be.portaAberta());
				Compartimento k0 = CompartimentosDoVeiculo.doClique(c, ponto.x, ponto.y, ponto.z);
				LootDoVeiculo.Guarda antes = k0 == null || be.loot() == null ? null : be.loot().guarda(k0.nome());
				m.put("tabela_no_plano", antes == null || antes.tabela() == null ? "vazio" : antes.tabela().toString());
				olhar(jogador, level, lugarDoJogador(c, tras, 1.2), ponto);
				InteractionResult r = AbrirVeiculo.usar(level, be.getBlockPos(), jogador, ponto);
				m.put("resultado", r.toString());
				descreverTela(jogador, m);
				m.put("porta_aberta_depois", be.portaAberta());
				abertos += r == InteractionResult.CONSUME ? 1 : 0;
				jogador.closeContainer();
				linhas.add(m);
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("origem", List.of(origem.getX(), origem.getY(), origem.getZ()));
		json.put("abertos", abertos);
		json.put("cliques", linhas);
		gravar(ctx, nome, "vitrine.json", json);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos provar: %d cliques, %d abriram (saida/%s/vitrine.json)", linhas.size(), abertos, nome);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return abertos;
	}

	// ------------------------------------------------------------------------------------ o abrir, a tela, a câmera

	/** O ponto do clique por trás (logo atrás da traseira, no meio) ou pela frente e pelo lado (a porta da frente, do lado direito). */
	static Vec3 ponto(Carro c, boolean tras) {
		double meio = c.tipo().comprimento / 32.0;
		double[] w = tras ? CompartimentosDoVeiculo.noMundo(c, 0, ALTURA_DO_CLIQUE, meio + 0.1)
				: CompartimentosDoVeiculo.noMundo(c, c.tipo().largura / 32.0 + 0.1, ALTURA_DO_CLIQUE, -meio + 0.4);
		return new Vec3(w[0], w[1], w[2]);
	}

	/** Onde o jogador fica para clicar (ou fotografar): 'dist' blocos para fora do ponto, no chão do veículo. */
	static Vec3 lugarDoJogador(Carro c, boolean tras, double dist) {
		double meio = c.tipo().comprimento / 32.0;
		double[] w = tras ? CompartimentosDoVeiculo.noMundo(c, 0, 0, meio + dist)
				: CompartimentosDoVeiculo.noMundo(c, c.tipo().largura / 32.0 + dist, 0, -meio + 0.4);
		return new Vec3(w[0], c.chao(), w[2]);
	}

	/** Põe o jogador em 'onde', olhando 'alvo'. */
	static void olhar(ServerPlayer jogador, ServerLevel level, Vec3 onde, Vec3 alvo) {
		double dx = alvo.x - onde.x;
		double dy = alvo.y - (onde.y + jogador.getEyeHeight());
		double dz = alvo.z - onde.z;
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		jogador.teleportTo(level, onde.x, onde.y, onde.z, yaw, pitch);
	}

	@Nullable
	private static CarroBlockEntity fichaNoBloco(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
		BlockPos mestre = ParteDoCarro.mestreDe(level, pos);
		if (mestre == null || !(level.getBlockEntity(mestre) instanceof CarroBlockEntity be)) {
			ctx.getSource().sendFailure(Component.literal("[dd] nenhum veículo em " + pos.toShortString()));
			return null;
		}
		return be;
	}

	private static int abrir(CommandContext<CommandSourceStack> ctx, boolean tras) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		String nome = StringArgumentType.getString(ctx, "nome");
		CarroBlockEntity be = fichaNoBloco(ctx);
		if (be == null) {
			return 0;
		}
		Carro c = be.carro();
		Vec3 ponto = ponto(c, tras);
		olhar(jogador, level, lugarDoJogador(c, tras, 1.2), ponto);
		InteractionResult r = AbrirVeiculo.usar(level, be.getBlockPos(), jogador, ponto);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("veiculo", c.tipo().nome());
		m.put("lado", tras ? "tras" : "frente");
		m.put("resultado", r.toString());
		m.put("ficha", List.of(be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ()));
		descreverTela(jogador, m);
		gravar(ctx, nome, "abrir.json", m);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos abrir %s %s: %s %s", c.tipo().nome(), tras ? "tras" : "frente", r,
				m.getOrDefault("compartimento", "-"));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return r == InteractionResult.CONSUME ? 1 : 0;
	}

	/** O que a tela aberta do jogador é (a nossa: o compartimento, os lugares, os itens, as distâncias, o stillValid). */
	static void descreverTela(ServerPlayer jogador, Map<String, Object> m) {
		AbstractContainerMenu menu = jogador.containerMenu;
		boolean nossa = menu != jogador.inventoryMenu && !menu.slots.isEmpty() && menu.slots.get(0).container instanceof ContainerDoVeiculo;
		m.put("tela_aberta", menu != jogador.inventoryMenu);
		m.put("tela_nossa", nossa);
		m.put("tela_classe", menu.getClass().getSimpleName());
		if (!nossa) {
			return;
		}
		ContainerDoVeiculo c = (ContainerDoVeiculo) menu.slots.get(0).container;
		int pilhas = 0;
		int itens = 0;
		List<String> lista = new ArrayList<>();
		for (int i = 0; i < c.getContainerSize(); i++) {
			ItemStack s = c.getItem(i);
			if (!s.isEmpty()) {
				pilhas++;
				itens += s.getCount();
				lista.add(s.getCount() + " " + s.getItem());
			}
		}
		BlockPos f = c.ficha().getBlockPos();
		m.put("compartimento", c.guarda().nome());
		m.put("lugares", c.getContainerSize());
		m.put("pilhas", pilhas);
		m.put("itens", itens);
		m.put("lista", lista);
		m.put("ponto", List.of(c.ponto().x, c.ponto().y, c.ponto().z));
		m.put("distancia_ao_ponto", Math.sqrt(jogador.distanceToSqr(c.ponto())));
		m.put("distancia_a_ficha", Math.sqrt(jogador.distanceToSqr(f.getX() + 0.5, f.getY() + 0.5, f.getZ() + 0.5)));
		m.put("still_valid", menu.stillValid(jogador));
		m.put("porta_aberta", c.ficha().portaAberta());
	}

	private static int tela(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		String nome = StringArgumentType.getString(ctx, "nome");
		Map<String, Object> m = new LinkedHashMap<>();
		descreverTela(jogador, m);
		gravar(ctx, nome, "tela.json", m);
		String texto = "[dd] loot veiculos tela: " + m;
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return Boolean.TRUE.equals(m.get("tela_nossa")) ? 1 : 0;
	}

	private static int fechar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ctx.getSource().getPlayerOrException().closeContainer();
		return 1;
	}

	private static int ver(CommandContext<CommandSourceStack> ctx, boolean tras) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		CarroBlockEntity be = fichaNoBloco(ctx);
		if (be == null) {
			return 0;
		}
		Carro c = be.carro();
		olhar(jogador, ctx.getSource().getLevel(), lugarDoJogador(c, tras, IntegerArgumentType.getInteger(ctx, "dist")), ponto(c, tras));
		return 1;
	}

	// ------------------------------------------------------------------------------------ o quebrar e a medida

	private static int quebrar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		String nome = StringArgumentType.getString(ctx, "nome");
		CarroBlockEntity be = fichaNoBloco(ctx);
		if (be == null) {
			return 0;
		}
		BlockPos mestre = be.getBlockPos().immutable();
		Carro c = be.carro();
		// o que ele tem: o fechado sorteia antes (o mesmo que o derramar faz), e a conta é a dos itens
		LootDoVeiculo loot = be.lootPlanejado(level.getSeed());
		int tinha = 0;
		for (LootDoVeiculo.Guarda g : loot.guardas()) {
			g.desembrulhar(level, Vec3.atCenterOf(mestre), null);
			for (ItemStack s : g.itens()) {
				tinha += s.getCount();
			}
		}
		be.setChanged();
		AABB caixa = new AABB(mestre).inflate(TipoDeCarro.ALCANCE + 2);
		int antes = contarItens(level, caixa);
		boolean quebrou = level.destroyBlock(mestre, false);
		int caiu = contarItens(level, caixa) - antes;
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("veiculo", c.tipo().nome());
		m.put("quebrou", quebrou);
		m.put("itens_que_tinha", tinha);
		m.put("itens_que_cairam", caiu);
		m.put("ficha_depois", level.getBlockEntity(mestre) != null);
		gravar(ctx, nome, "quebrar.json", m);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos quebrar %s: tinha %d itens, caíram %d", c.tipo().nome(), tinha, caiu);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return caiu;
	}

	static int contarItens(ServerLevel level, AABB caixa) {
		int n = 0;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			n += e.getItem().getCount();
		}
		return n;
	}

	private static int medir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int cx0 = jogador.chunkPosition().x;
		int cz0 = jogador.chunkPosition().z;
		// por tipo: veículos, com plano; por compartimento: total, com a tabela, a chance da lista (a do tipo, sem o estado)
		Map<String, int[]> porTipo = new TreeMap<>();
		Map<String, double[]> porCompartimento = new TreeMap<>();
		int chunks = 0;
		int veiculos = 0;
		for (int cx = cx0 - raio; cx <= cx0 + raio; cx++) {
			for (int cz = cz0 - raio; cz <= cz0 + raio; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				chunks++;
				for (BlockEntity b : chunk.getBlockEntities().values()) {
					if (!(b instanceof CarroBlockEntity be)) {
						continue;
					}
					veiculos++;
					Carro c = be.carro();
					int[] t = porTipo.computeIfAbsent(c.tipo().nome(), x -> new int[3]);
					t[0]++;
					t[1] += be.loot() != null ? 1 : 0;
					t[2] += be.loot() != null && be.loot().temTabela() ? 1 : 0;
					if (be.loot() == null) {
						continue;
					}
					for (Compartimento k : CompartimentosDoVeiculo.de(c.tipo(), c.extras())) {
						LootDoVeiculo.Guarda g = be.loot().guarda(k.nome());
						double[] d = porCompartimento.computeIfAbsent(c.tipo().nome() + " " + k.nome(), x -> new double[5]);
						d[0]++;
						d[1] += g != null && (g.tabela() != null || g.aberto()) ? 1 : 0;
						d[2] = k.chance();
						d[3] += PlanoDoLoot.chance(k, c);
						d[4] += g != null && g.aberto() ? 1 : 0;
					}
				}
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro_do_chunk", List.of(cx0, cz0));
		json.put("raio_em_chunks", raio);
		json.put("chunks_carregados", chunks);
		json.put("veiculos", veiculos);
		Map<String, Object> tipos = new LinkedHashMap<>();
		porTipo.forEach((k, v) -> tipos.put(k, Map.of("veiculos", v[0], "com_plano", v[1], "com_tabela", v[2])));
		json.put("por_tipo", tipos);
		Map<String, Object> comps = new LinkedHashMap<>();
		porCompartimento.forEach((k, v) -> {
			Map<String, Object> c = new LinkedHashMap<>();
			c.put("compartimentos", (int) v[0]);
			c.put("com_tabela_ou_aberto", (int) v[1]);
			c.put("medida", v[0] == 0 ? 0 : v[1] / v[0]);
			c.put("chance_da_lista", v[2]);
			c.put("chance_com_o_estado", v[0] == 0 ? 0 : v[3] / v[0]);
			c.put("abertos", (int) v[4]);
			comps.put(k, c);
		});
		json.put("por_compartimento", comps);
		gravar(ctx, nome, "medir.json", json);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos medir: %d veículos em %d chunks carregados (saida/%s/medir.json)", veiculos, chunks,
				nome);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return veiculos;
	}

	static boolean gravar(CommandContext<CommandSourceStack> ctx, String nome, String arquivo, Object json) {
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve(arquivo), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
			return true;
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return false;
		}
	}
}
