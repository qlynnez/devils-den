package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.dev.variedade.Assinaturas;
import com.devilsden.dev.variedade.Caminhadas;
import com.devilsden.dev.variedade.Caminhadas.Caminho;
import com.devilsden.dev.variedade.Fontes;
import com.devilsden.dev.variedade.Medicao;
import com.devilsden.dev.variedade.Relatorio;
import com.devilsden.ruinas.cidade.Estabelecimentos;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.povoado.Povoados;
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
 * O MEDIDOR DE REPETIÇÃO no jogo (a atualização de variação, frente 2P, 17/10/2026; o plano da variação, §6.3 e §9.5; a conta pura no pacote
 * variedade, a mesma do VariedadeTest), no mundo do jogo (o Rodovias.de do nível), a partir de quem chamou:
 * <pre>
 * /dd variedade [caminhadas] [km]                  as caminhadas (3 de 10 km, se nada for dito) a partir das vilas mais perto: as
 *                                                  checagens duras e as catracas no chat, o relatório inteiro no log
 * /dd variedade circulo [raio]                     o censo no círculo (5.000 blocos, se nada for dito): quantas de cada família rara
 * /dd variedade postos RAIO                        os postos a até RAIO e o arranjo de cada um (o pente fino), no chat e no log
 * /dd variedade posto ARRANJO INDICE VISTA DIST ALT  a câmera no INDICE-ésimo posto mais perto do ARRANJO (classico, de_lado,
 *                                                  loja_na_frente, duas_coberturas, caminhoneiro, pequeno, integrado, sobrado), a DIST
 *                                                  blocos do meio do lote, ALT acima; a frente é a rodovia
 * </pre>
 * VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima (as do /dd coleta ir). O comando é demorado (segundos): no roteiro, o
 * sincronizar depois dele.
 */
public final class ComandosVariedade {
	private ComandosVariedade() {
	}

	/** Os comandos do /dd variedade. */
	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("variedade")
				.executes(c -> caminhar(c, 3, 10))
				.then(Commands.argument("caminhadas", IntegerArgumentType.integer(1, 30))
						.executes(c -> caminhar(c, IntegerArgumentType.getInteger(c, "caminhadas"), 10))
						.then(Commands.argument("km", IntegerArgumentType.integer(1, 40))
								.executes(c -> caminhar(c, IntegerArgumentType.getInteger(c, "caminhadas"), IntegerArgumentType.getInteger(c, "km")))))
				.then(Commands.literal("circulo")
						.executes(c -> circulo(c, 5000))
						.then(Commands.argument("raio", IntegerArgumentType.integer(256, 20000))
								.executes(c -> circulo(c, IntegerArgumentType.getInteger(c, "raio")))))
				.then(Commands.literal("postos")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000)).executes(ComandosVariedade::postos)))
				.then(Commands.literal("posto")
						.then(Commands.argument("arranjo", StringArgumentType.word()).then(IrNaColeta.camera(ComandosVariedade::irNoPosto))))));
	}

	private static void dizer(CommandSourceStack fonte, String texto) {
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
	}

	private static int caminhar(CommandContext<CommandSourceStack> ctx, int quantas, int km) {
		CommandSourceStack fonte = ctx.getSource();
		long t0 = System.nanoTime();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		Rodovias r = Rodovias.de(fonte.getLevel());
		IndustriasDoMundo ind = IndustriasDoMundo.de(fonte.getLevel());
		Povoados pv = r.povoados();
		// as vilas a até 12 km, da mais perto para a mais longe
		int a = 12_000;
		List<Povoados.Povoado> inicios = Caminhadas.vilas(pv, centro.getX() - a, centro.getZ() - a, centro.getX() + a, centro.getZ() + a, 0);
		inicios.sort((p, q) -> Double.compare(Math.hypot(p.x() - centro.getX(), p.z() - centro.getZ()), Math.hypot(q.x() - centro.getX(), q.z() - centro.getZ())));
		List<Caminho> cs = Caminhadas.caminhadas(pv, inicios, quantas, km * 1000.0, centro.getX() * 31L + centro.getZ());
		Medicao.Resumo resumo = new Medicao.Resumo();
		for (Caminho c : cs) {
			resumo.por(Medicao.ver(r, ind, c, true, true, Fontes.TODAS));
		}
		List<Relatorio.Checagem> checagens = new ArrayList<>(Relatorio.duros(resumo, true));
		checagens.addAll(Relatorio.catracas(resumo, true, true));
		DevilsDenDev.LOGGER.info("[dd] variedade: o relatório\n" + Relatorio.texto(resumo) + Relatorio.texto(checagens));
		int furos = 0;
		for (Relatorio.Checagem c : checagens) {
			if (!c.passou()) {
				furos++;
				fonte.sendSuccess(() -> Component.literal("[dd] " + c), false);
			}
		}
		dizer(fonte, String.format(Locale.ROOT, "[dd] variedade: %d caminhadas de %d km (pedidas %d); o arranjo do posto %.2f repetições por caminhada, o kit "
				+ "da vila %.2f, o veículo gêmeo %.0f%%; %d de %d checagens furaram (o relatório inteiro no log); %.1f s", cs.size(), km, quantas,
				resumo.repeticoes("arranjo_do_posto", 0), resumo.repeticoes("kit_da_vila", 1), 100 * resumo.razao("veiculo", 1), furos, checagens.size(),
				(System.nanoTime() - t0) / 1e9));
		return 1;
	}

	private static int circulo(CommandContext<CommandSourceStack> ctx, int raio) {
		CommandSourceStack fonte = ctx.getSource();
		long t0 = System.nanoTime();
		BlockPos c = BlockPos.containing(fonte.getPosition());
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, List<Integer>> contados = new TreeMap<>();
		Medicao.contar(contados, 0, Medicao.pontos(r, IndustriasDoMundo.de(fonte.getLevel()), c.getX() - raio, c.getZ() - raio, c.getX() + raio, c.getZ() + raio),
				List.of(new double[] {c.getX(), c.getZ()}), raio);
		Map<String, Integer> n = new TreeMap<>();
		contados.forEach((k, v) -> n.put(k, v.get(0)));
		dizer(fonte, String.format(Locale.ROOT, "[dd] variedade circulo (raio %d em %d, %d): %s; %.1f s", raio, c.getX(), c.getZ(), n, (System.nanoTime() - t0) / 1e9));
		return 1;
	}

	/** Os postos a até 'raio' de (px, pz), do mais perto para o mais longe. */
	static List<Predio> postos(Rodovias r, int px, int pz, int raio) {
		List<Predio> l = new ArrayList<>();
		for (Planta planta : r.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.POSTO && !l.contains(p) && Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz) <= raio) {
					l.add(p);
				}
			}
		}
		l.sort((a, b) -> Double.compare(Math.hypot((a.x0() + a.x1()) / 2.0 - px, (a.z0() + a.z1()) / 2.0 - pz),
				Math.hypot((b.x0() + b.x1()) / 2.0 - px, (b.z0() + b.z1()) / 2.0 - pz)));
		return l;
	}

	private static int postos(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos c = BlockPos.containing(fonte.getPosition());
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> caras = new TreeMap<>();
		List<String> linhas = new ArrayList<>();
		for (Predio p : postos(r, c.getX(), c.getZ(), raio)) {
			String cara = Assinaturas.arranjoDoPosto(p, Assinaturas.desenho(p));
			caras.merge(cara, 1, Integer::sum);
			linhas.add(String.format(Locale.ROOT, "%s em (%d, %d)", cara, (p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2));
		}
		DevilsDenDev.LOGGER.info("[dd] variedade postos: " + String.join("; ", linhas));
		dizer(fonte, String.format(Locale.ROOT, "[dd] variedade postos (raio %d): %d postos, %d caras: %s", raio, linhas.size(), caras.size(), caras));
		return 1;
	}

	private static int irNoPosto(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		String nome = StringArgumentType.getString(ctx, "arranjo").toUpperCase(Locale.ROOT);
		Estabelecimentos.Arranjo arranjo;
		try {
			arranjo = Estabelecimentos.Arranjo.valueOf(nome);
		} catch (IllegalArgumentException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] os arranjos: " + java.util.Arrays.toString(Estabelecimentos.Arranjo.values()).toLowerCase(Locale.ROOT)));
			return 0;
		}
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<Predio> l = new ArrayList<>();
		int alcance = 0;
		for (int busca : new int[] {2000, 6000, 16000}) {
			alcance = busca;
			l = postos(r, jogador.getBlockX(), jogador.getBlockZ(), busca);
			l.removeIf(p -> Estabelecimentos.arranjoDoPosto(p) != arranjo);
			if (l.size() > indice) {
				break;
			}
		}
		if (l.size() <= indice) {
			String falha = String.format(Locale.ROOT, "[dd] só há %d postos %s a até %d blocos", l.size(), arranjo.name().toLowerCase(Locale.ROOT), alcance);
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Predio p = l.get(indice);
		// a frente do posto é a rodovia; o yaw do jogo (0 sul, 90 oeste), como no /dd coleta ir
		float rumo = switch (p.frente()) {
			case NORTE -> 180;
			case LESTE -> 270;
			case SUL -> 0;
			case OESTE -> 90;
		};
		double[] meio = {(p.x0() + p.x1() + 1) / 2.0, p.piso(), (p.z0() + p.z1() + 1) / 2.0};
		return IrNaColeta.voar(ctx, jogador, meio, rumo, String.format(Locale.ROOT, "o posto %s em (%d, %d, %d)",
				Assinaturas.arranjoDoPosto(p, Assinaturas.desenho(p)), (int) meio[0], p.piso(), (int) meio[2]), "variedade posto " + nome.toLowerCase(Locale.ROOT)
						+ " " + indice);
	}
}
