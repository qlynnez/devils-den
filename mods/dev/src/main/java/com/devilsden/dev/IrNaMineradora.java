package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.mineradora.Mineradoras;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem das mineradoras (a decoração parte 3, a frente 1M, 18/10/2026), com os comandos reservados no plano-onda1:
 * <pre>
 * /dd mineradora ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos da CENA da INDICE-ésima mina mais perto QUE TEM a cena, ALT
 *                                                acima dela
 * /dd mineradora contar RAIO                     as metrópoles a até RAIO, as sorteadas, as com mina e cada mina (a forma, as bancadas,
 *                                                as pilhas, as correias, os caminhões, o desabado, o matacão na moega), no chat e no log
 * </pre>
 * CENA: inteiro, pequena, grande, portaria, cava, rampa, britador, moega, pilhas, correia, minerio, caminhao, desabado, desmonte,
 * estacionamento, silo, oficina (os marcos da planta; pequena e grande: o meio da mina desse tamanho; pilhas, correia, minerio e caminhao: o
 * mais perto deles na mina; a oficina só na grande). O INDICE conta só as minas que têm a cena (a revisão
 * de 18/10/2026: o desabado, o silo e o minério não estão em toda mina, e a foto do roteiro tem de provar). VISTA: lado, outro_lado, frente,
 * tras, diagonal, diagonal_tras e cima, a partir da FRENTE do marco (o lado aberto: PlantaDaMineradora.Marco), de modo que "frente" põe a
 * câmera no ar, olhando para o marco. Procura a até 4.000 blocos e, se não acha, a até 16.000 e a 32.000 (BUSCAS). O contar e o ir dizem o
 * arranjo de cada mina (o espelho, a troca da britagem e o giro da cava: o conserto da onda 1, 25/10/2026).
 */
final class IrNaMineradora {
	private static final List<String> CENAS = List.of("inteiro", "pequena", "grande", "portaria", "cava", "rampa", "britador", "moega", "pilhas",
			"correia", "minerio", "caminhao", "desabado", "desmonte", "estacionamento", "silo", "oficina");

	/**
	 * As buscas do "ir", da mais curta para a mais larga (blocos). O conserto da onda 1 (25/10/2026): a de 32.000 é para a GRANDE (40% das
	 * sorteadas, e ela acha lugar menos vezes: 17 em 76 minas nos mundos de teste, ~1 a cada 1.100 km²); a rodada de 18/10/2026 não achou
	 * nenhuma a até 16.000 da metrópole (-2720, -4573), e na semente 20261003 a mais perto fica a ~24.200 (o ConsertoDaOnda1Test). A de 32.000
	 * leva ~13 s na conta dos testes (os sítios de todas as metrópoles da caixa): o roteiro vai antes para perto da mina.
	 */
	static final int[] BUSCAS = {4000, 16000, 32000};

	private IrNaMineradora() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(IrNaColeta.camera(c -> ir(c, cena))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("mineradora").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.executes(IrNaMineradora::contar)))));
	}

	static List<PlantaDaMineradora> perto(MineradorasDoMundo m, int px, int pz, int raio) {
		List<PlantaDaMineradora> l = new ArrayList<>(m.perto(px - raio, pz - raio, px + raio, pz + raio, 0));
		l.sort((a, b) -> Double.compare(distancia(a, px, pz), distancia(b, px, pz)));
		return l;
	}

	/** As minas a até 'raio', da mais perto para a mais longe, só as que têm o marco da 'cena'. */
	static List<PlantaDaMineradora> comACena(MineradorasDoMundo m, int px, int pz, int raio, String cena) {
		List<PlantaDaMineradora> l = perto(m, px, pz, raio);
		l.removeIf(p -> p.marcos().stream().noneMatch(k -> k.nome().equals(cena)));
		return l;
	}

	static double distancia(PlantaDaMineradora p, int px, int pz) {
		Mineradoras.Sitio s = p.sitio();
		return Math.hypot((s.x0() + s.x1()) / 2.0 - px, (s.z0() + s.z1()) / 2.0 - pz);
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		MineradorasDoMundo m = MineradorasDoMundo.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<PlantaDaMineradora> l = nasBuscas(m, cena, px, pz, indice);
		if (l.size() <= indice) {
			String falha = "[dd] só há " + l.size() + " mineradoras com " + cena + " a até " + BUSCAS[BUSCAS.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		PlantaDaMineradora p = l.get(indice);
		PlantaDaMineradora.Marco melhor = marco(p, cena, px, pz);
		return IrNaColeta.voar(ctx, jogador, new double[] {melhor.x(), melhor.y(), melhor.z()}, melhor.rumo(), p.toString(),
				"mineradora " + cena + " " + indice);
	}

	/** As minas com a cena da primeira busca (BUSCAS) que tem a INDICE-ésima, ou as da última (o "ir" e o ConsertoDaOnda1Test). */
	static List<PlantaDaMineradora> nasBuscas(MineradorasDoMundo m, String cena, int px, int pz, int indice) {
		List<PlantaDaMineradora> l = List.of();
		for (int busca : BUSCAS) {
			l = comACena(m, px, pz, busca, cena);
			if (l.size() > indice) {
				break;
			}
		}
		return l;
	}

	/** O marco da cena na mina, o mais perto de (px, pz) (a câmera vai para ele). */
	static PlantaDaMineradora.Marco marco(PlantaDaMineradora p, String cena, int px, int pz) {
		PlantaDaMineradora.Marco melhor = null;
		for (PlantaDaMineradora.Marco k : p.marcos()) {
			if (k.nome().equals(cena) && (melhor == null || Math.hypot(k.x() - px, k.z() - pz) < Math.hypot(melhor.x() - px, melhor.z() - pz))) {
				melhor = k;
			}
		}
		return melhor;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		MineradorasDoMundo m = MineradorasDoMundo.de(fonte.getLevel());
		int metropoles = 0;
		int sorteadas = 0;
		for (Povoado c : m.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() == Povoados.Tipo.METROPOLE && c.distancia(centro.getX(), centro.getZ()) <= raio) {
				metropoles++;
				sorteadas += Mineradoras.sorteada(m.povoados(), c) ? 1 : 0;
			}
		}
		List<PlantaDaMineradora> l = perto(m, centro.getX(), centro.getZ(), raio);
		StringBuilder lista = new StringBuilder();
		for (PlantaDaMineradora p : l) {
			lista.append(String.format(Locale.ROOT, "%n  %.0f blocos daqui: %s; os caminhões %s", distancia(p, centro.getX(), centro.getZ()), p,
					p.lugaresDoCaminhao()));
		}
		String texto = String.format(Locale.ROOT, "[dd] mineradora contar (raio %d): %d metrópoles, %d sorteadas, %d minas; os motivos no jogo: %s; %.1f s%s",
				raio, metropoles, sorteadas, l.size(), Mineradoras.motivos(), (System.nanoTime() - inicio) / 1e9, lista);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
