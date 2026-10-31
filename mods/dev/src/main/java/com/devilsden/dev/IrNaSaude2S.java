package com.devilsden.dev;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Saude2S;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A câmera e a contagem da frente 2S da decoração parte 3 (a onda 2, 30/10/2026; a decoração: Saude2S):
 * <pre>
 * /dd saude2s ir COISA INDICE VISTA DIST ALT
 * /dd saude2s contar RAIO
 * /dd saude2s vitrine          (e /dd saude2s vitrine ver N: a câmera de frente para a fileira N)
 * </pre>
 * O "ir" acha as coisas a até alcances(coisa) blocos de onde o jogador está (a busca seguinte só se a de antes não tem o INDICE-ésimo; o mais perto é o
 * 0) e põe a câmera como o /dd coleta ir (IrNaColeta.voar). As coisas: Saude2S.COISAS (os setores, as peças, as cenas, o socorro e a base). O
 * "contar" soma cada uma no raio. Dentro do prédio, a câmera do voar fica longe: o roteiro a põe pelo tp, no ponto que o log deu.
 */
final class IrNaSaude2S {
	/** As buscas (blocos, em x e em z), da primeira para a mais larga: as bases são raras (até 64.000, como o /dd campanha; o BasesDoMundo é leve). */
	static final int[] ALCANCES = {2000, 6000, 16000, 32000, 64000};
	/**
	 * As buscas do hospital no jogo (31/10/2026): só até 16.000. A rodada d3-2s travou o servidor por mais de 6 min no socorro (o plantasPerto
	 * de uma caixa de 32.000 ou de 64.000 no jogo, o retrato da thread; o /dd decoracao ir já media 14 s na de 8.000); a de 16.000 leva ~1 min,
	 * dentro do "sincronizar 6000" do roteiro, e o que não está nela falha sem travar a rodada. A conta dos testes (o Saude2SNasBuscasTest)
	 * usa a lista longa, que lá é rápida.
	 */
	static final int[] ALCANCES_DO_HOSPITAL = {2000, 6000, 16000};

	/**
	 * As raras do hospital (a 2ª rodada, 31/10/2026: nenhuma a 16.000 no jogo; na conta, a mais perto da metrópole a ~15.300 a 16.000): a
	 * capela, o corredor lotado e o foco caído vão até 32.000. A 1ª busca dessa caixa leva minutos (o roteiro pede "sincronizar 12000"); as
	 * seguintes, na mesma caixa, saem do que o Rodovias já guardou.
	 */
	static final java.util.Set<String> RARAS = java.util.Set.of("capela", "corredor_lotado", "foco_caido");
	static final int[] ALCANCES_DAS_RARAS = {2000, 6000, 16000, 32000};

	/** As buscas de 'coisa' no jogo: a base pela lista longa, as raras do hospital até 32.000, o resto do hospital até 16.000. */
	static int[] alcances(String coisa) {
		return Saude2S.eDaBase(coisa) ? ALCANCES : RARAS.contains(coisa) ? ALCANCES_DAS_RARAS : ALCANCES_DO_HOSPITAL;
	}

	private IrNaSaude2S() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : Saude2S.COISAS) {
			ir = ir.then(Commands.literal(coisa).then(IrNaColeta.camera(c -> ir(c, coisa))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("saude2s").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 8000)).executes(IrNaSaude2S::contar)))
				.then(Commands.literal("vitrine").executes(IrNaSaude2S::vitrine).then(Commands.literal("ver")
						.then(Commands.argument("fileira", IntegerArgumentType.integer(0, DA_VITRINE.length - 1)).executes(IrNaSaude2S::ver))))));
	}

	/** Os alvos da primeira busca de 'alcances' que tem o INDICE-ésimo, ou os da última (o "ir" e o Saude2SNasBuscasTest). */
	static List<Saude2S.Alvo> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice, int[] alcances) {
		List<Saude2S.Alvo> l = List.of();
		for (int busca : alcances) {
			l = Saude2S.achar(r, coisa, px, pz, busca);
			if (indice < l.size()) {
				break;
			}
		}
		return l;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String coisa) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int[] alcances = alcances(coisa);
		List<Saude2S.Alvo> l = nasBuscas(r, coisa, jogador.getBlockX(), jogador.getBlockZ(), indice, alcances);
		if (indice >= l.size()) {
			String falha = "[dd] só há " + l.size() + " (" + coisa + ") a até " + alcances[alcances.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Saude2S.Alvo a = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x(), a.y(), a.z()}, a.rumo(), a.texto(), "saude2s " + coisa + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String coisa : Saude2S.COISAS) {
			int n = Saude2S.achar(r, coisa, centro.getX(), centro.getZ(), raio).size();
			if (n > 0) {
				conta.put(coisa, n);
			}
		}
		String texto = String.format(java.util.Locale.ROOT, "[dd] saude2s contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O passo entre as fileiras da vitrine: a câmera de cada uma fica a 6 blocos dela, na frente da de antes (que fica atrás da câmera). */
	static final int PASSO = 7;
	/** A última vitrine: {x0, y, z0} e as colunas de cada fileira (o "vitrine ver" centra a câmera nelas); null antes da 1ª. */
	private static int[] origem;
	private static final int[] COLUNAS = new int[16];

	/** As fileiras da vitrine: os blocos novos da 2S e o beliche (as variantes do quartel). */
	static final Mobilia[] DA_VITRINE = {Mobilia.BELICHE, Mobilia.BAU_DE_PE_DE_CAMA, Mobilia.CARRO_DE_LIMPEZA, Mobilia.REGUA_DE_GASES,
			Mobilia.CORTINA_DE_TRILHO, Mobilia.MACA_DE_EXAME, Mobilia.BANCADA_DE_LABORATORIO, Mobilia.CAPELA_DE_EXAUSTAO, Mobilia.MESA_CIRURGICA,
			Mobilia.FOCO_CIRURGICO, Mobilia.REMEDIOS_ESPALHADOS, Mobilia.FAIXA_GUIA_NO_PISO};

	/**
	 * A VITRINE DA 2S: o tablado de concreto com uma fileira por bloco (de frente para o norte, a 1ª em z + 4, uma a cada PASSO), cada variante
	 * inteira e, depois, o gasto, o tombado, o aberto e o quebrado que o bloco tem; o de parede com a parede atrás, o pendurado (o foco) e o do
	 * trilho (a cortina) com o teto em cima, o de dois blocos com as duas metades. A câmera no alto, atrás da 1ª fileira, olhando para elas; o
	 * "vitrine ver N" põe a câmera de frente para a fileira N, a 6 blocos (a fileira inteira no quadro; a rodada de 31/10/2026: com as
	 * fileiras a 3 blocos, a de antes tapava a seguinte, e a vitrine no chão punha a câmera dentro do morro: o roteiro a faz no ar).
	 */
	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() - 7;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = x0 - 2; x <= x0 + 22; x++) {
			for (int z = z0 - 2; z <= z0 + (DA_VITRINE.length - 1) * PASSO + 3; z++) {
				level.setBlock(pos.set(x, y - 1, z), Blocks.GRAY_CONCRETE.defaultBlockState(), 2);
				for (int dy = 0; dy < 5; dy++) {
					level.setBlock(pos.set(x, y + dy, z), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		for (int linha = 0; linha < DA_VITRINE.length; linha++) {
			Mobilia m = DA_VITRINE[linha];
			int z = z0 + linha * PASSO;
			int coluna = 0;
			java.util.List<Object[]> postos = new java.util.ArrayList<>();
			for (int v = 0; v < m.variantes(); v++) {
				postos.add(new Object[] {Mobilia.Estado.INTEIRO, v});
			}
			postos.add(new Object[] {Mobilia.Estado.GASTO, 0});
			if (m.tomba) {
				postos.add(new Object[] {Mobilia.Estado.TOMBADO, 0});
			}
			if (m.abre()) {
				postos.add(new Object[] {Mobilia.Estado.ABERTO, 0});
			}
			if (m.quebra()) {
				postos.add(new Object[] {Mobilia.Estado.QUEBRADO, 0});
			}
			for (Object[] p : postos) {
				int x = x0 + coluna * 2;
				coluna++;
				Mobilia.Estado e = (Mobilia.Estado) p[0];
				BlockState s = BlocosDaDecoracao.bloco(m).estado(0, e, (Integer) p[1]);
				if (m.naParede()) {
					level.setBlock(pos.set(x, y + 1, z + 1), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + 1, z), s, 2);
				} else if (m.noTeto() && e != Mobilia.Estado.TOMBADO) {
					level.setBlock(pos.set(x, y + 3, z), Blocks.WHITE_CONCRETE.defaultBlockState(), 2);
					level.setBlock(pos.set(x, y + (m.doTrilho() ? 1 : 2), z), s, 2);
				} else if (m.duplo()) {
					level.setBlock(pos.set(x, y, z + 1), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(pos.set(x, y, z), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else {
					level.setBlock(pos.set(x, y, z), s, 2);
				}
			}
			COLUNAS[linha] = coluna;
		}
		origem = new int[] {x0, y, z0};
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x0 + 6.5, y + 22, z0 - 14, 0, 45);
		ctx.getSource().sendSuccess(() -> Component.literal("[dd] saude2s vitrine: os blocos da 2S e o beliche, as variantes e os estados"), false);
		return 1;
	}

	/** A câmera de frente para a fileira N da última vitrine: a 6 blocos, o olho 2 acima do tablado, centrada nas colunas dela. */
	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		if (origem == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] saude2s vitrine ver: faça a vitrine antes"));
			return 0;
		}
		int linha = IntegerArgumentType.getInteger(ctx, "fileira");
		double x = origem[0] + COLUNAS[linha] - 1 + 0.5;
		double z = origem[2] + linha * PASSO - 6;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, origem[1] + 0.4, z, 0, 8);
		String texto = String.format(java.util.Locale.ROOT, "[dd] saude2s vitrine ver %d: %s, %d colunas", linha,
				DA_VITRINE[linha].name().toLowerCase(java.util.Locale.ROOT), COLUNAS[linha]);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
