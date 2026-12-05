package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.novas.anjo.AnjoAdormecido;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estatuas.LugaresDosAnjos;
import com.devilsden.ruinas.estatuas.PontoDeEstatua;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

/**
 * A câmera nos ANJOS GERADOS (05/12/2026; a crítica do anjo, item 3: a prova no mundo novo, diante da igreja, na praça e no parque):
 * <pre>
 * /dd novas ir_anjo igreja|praca|parque INDICE VISTA DIST ALT   a câmera a DIST blocos do INDICE-ésimo anjo mais perto (pela conta do
 *                                                                {@link LugaresDosAnjos}, a até 8.000 blocos, nas vilas e nas metrópoles), ALT acima dos pés; a frente
 *                                                                é a do anjo (o rosto)
 * </pre>
 * Se o anjo já está no mundo (o chunk carregado), a câmera vai pela posição e pelo giro DELE (o y real dos pés); senão, pela conta (o y
 * do piso do prédio): o roteiro chama 2 vezes, a 1ª carrega os chunks e a 2ª acerta. VISTA como no {@code /dd coleta ir}, a partir da
 * direção do meio do prédio para o anjo (a {@code frente} põe a câmera do lado de fora, olhando o anjo com o prédio atrás).
 */
final class IrNoAnjo {
	static final int ALCANCE = 8000;

	private IrNoAnjo() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir_anjo");
		for (String lugar : List.of("igreja", "praca", "parque")) {
			ir = ir.then(Commands.literal(lugar).then(IrNaColeta.camera(c -> ir(c, lugar))));
		}
		dispatcher.register(Commands.literal("dd").requires(f -> f.hasPermission(2)).then(Commands.literal("novas").then(ir)));
	}

	/** Um anjo da conta: o ponto e o prédio. */
	record Achado(PontoDeEstatua ponto, Predio predio, double distancia) {
	}

	static List<Achado> perto(Rodovias r, String lugar, int px, int pz) {
		Predio.Tipo tipo = Predio.Tipo.valueOf(lugar.toUpperCase(Locale.ROOT));
		List<Achado> l = new ArrayList<>();
		// as vilas e as metrópoles a até o alcance (pelas células: o plantasPerto de uma caixa tão grande faria todas as plantas)
		for (Povoado c : r.povoados().nosPerto(px, pz, ALCANCE / Povoados.CELULA_VILA + 1)) {
			if (c.distancia(px, pz) > ALCANCE + c.raio()) {
				continue;
			}
			Planta planta = c.tipo() == Povoados.Tipo.VILA ? r.planta(c) : c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : null;
			if (planta == null) {
				continue;
			}
			for (Predio p : planta.predios()) {
				if (p.tipo() != tipo) {
					continue;
				}
				for (PontoDeEstatua a : LugaresDosAnjos.pontos(p, r.volume(p, planta.explosoes()))) {
					double d = Math.hypot(a.x() + 0.5 - px, a.z() + 0.5 - pz);
					if (d <= ALCANCE) {
						l.add(new Achado(a, p, d));
					}
				}
			}
		}
		l.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return l;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String lugar) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		List<Achado> l = perto(r, lugar, jogador.getBlockX(), jogador.getBlockZ());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		if (indice >= l.size()) {
			String falha = "[novas] só há " + l.size() + " anjo(s) de " + lugar + " a até " + ALCANCE + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = l.get(indice);
		PontoDeEstatua p = a.ponto();
		double x = p.x() + 0.5;
		double y = a.predio().piso();
		double z = p.z() + 0.5;
		float giro = p.giro();
		String de = "pela conta";
		List<AnjoAdormecido> vivos = jogador.serverLevel().getEntitiesOfClass(AnjoAdormecido.class,
				new AABB(x - 3, y - 24, z - 3, x + 3, y + 24, z + 3));
		if (!vivos.isEmpty()) {
			AnjoAdormecido v = vivos.get(0);
			x = v.getX();
			y = v.getY();
			z = v.getZ();
			giro = v.getYRot();
			de = "no mundo, " + v.estadoDoComando();
		}
		// a frente da câmera: do meio do prédio para o anjo (a câmera fica do lado de FORA, com o prédio atrás dele); o giro do anjo é
		// sorteado nos lados e nos fundos e poria a câmera dentro da parede (a 1ª rodada de 05/12/2026)
		double cx = (a.predio().x0() + a.predio().x1() + 1) / 2.0;
		double cz = (a.predio().z0() + a.predio().z1() + 1) / 2.0;
		float rumo = Math.hypot(x - cx, z - cz) < 1.0 ? giro : (float) Math.toDegrees(Math.atan2(-(x - cx), z - cz));
		return IrNaColeta.voar(ctx, jogador, new double[] {x, y, z}, rumo, String.format(Locale.ROOT,
				"o anjo de %s (%s) em (%.1f, %.1f, %.1f), o giro %.0f; o prédio (%d, %d) a (%d, %d), a frente %s; %d anjo(s) de %s a até %d", lugar,
				de, x, y, z, giro, a.predio().x0(), a.predio().z0(), a.predio().x1(), a.predio().z1(), a.predio().frente(), l.size(), lugar, ALCANCE), "novas ir_anjo " + lugar + " " + indice);
	}
}
