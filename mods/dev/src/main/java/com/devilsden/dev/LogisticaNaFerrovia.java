package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Paleteiras;
import com.devilsden.carros.Paleteiras.Paleteira;
import com.devilsden.ruinas.cidade.Logistica;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A logística no mundo (o ajuste do M4A1, 07/10/2026: as paleteiras do mod Carros e os pallets das Ruínas), debaixo de
 * {@code /dd ferrovia}:
 * <pre>
 * /dd ferrovia ir TIPO INDICE VISTA DIST ALT   (IrNaFerrovia) com TIPO paleteira (as dos terminais de carga), pallet (um grupo
 *                                              de pallets de um lote do terminal: o armazém, o cais, o pátio de carga),
 *                                              mercado_paleteira e mercado_pallet (os dos mercados): a câmera em volta dele,
 *                                              na frente (ao_longo), contra, lado, outro_lado, diagonal ou cima
 * </pre>
 * Procura a até 1.500 blocos e, se não acha, a até 6.000. O pallet é o primeiro de cada grupo (os vizinhos de lado contam junto):
 * a forma dele vai no texto (Logistica.forma, a mesma conta da Construcao).
 */
final class LogisticaNaFerrovia {
	static final List<String> TIPOS = List.of("paleteira", "pallet", "mercado_paleteira", "mercado_pallet");

	/** O que achou: o ponto, a altura do chão, a frente (para a vista), a descrição e a distância. */
	private record Alvo(double x, double y, double z, double fx, double fz, String descricao, double distancia) {
	}

	private LogisticaNaFerrovia() {
	}

	private static List<Alvo> alvos(Rodovias r, String tipo, int px, int pz, int raio) {
		List<Alvo> saida = new ArrayList<>();
		boolean mercado = tipo.startsWith("mercado_");
		boolean paleteira = tipo.endsWith("paleteira");
		List<Predio> lotes = new ArrayList<>();
		List<Planta> plantas = new ArrayList<>();
		if (mercado) {
			for (Planta planta : r.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
				for (Predio p : planta.predios()) {
					if (p.tipo() == Predio.Tipo.MERCADO && !lotes.contains(p)) {
						lotes.add(p);
						plantas.add(planta);
					}
				}
			}
		} else {
			for (PlantaDoTerminal t : r.terminaisPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				if (paleteira) {
					for (Paleteira pa : Paleteiras.doTerminal(r, t)) {
						saida.add(alvo(pa.carro(), pa.lote(), px, pz));
					}
					continue;
				}
				for (Predio p : t.predios()) {
					lotes.add(p);
					plantas.add(t);
				}
			}
		}
		for (int i = 0; i < lotes.size(); i++) {
			Predio p = lotes.get(i);
			Planta planta = plantas.get(i);
			if (mercado && paleteira) {
				for (Paleteira pa : Paleteiras.doMercado(p, () -> r.volume(p, planta.explosoes()))) {
					saida.add(alvo(pa.carro(), p, px, pz));
				}
				continue;
			}
			Volume v = r.volume(p, planta.explosoes());
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					// o primeiro de cada grupo: sem pallet do lado de -x nem do de -z
					if (!Logistica.pallet(v.em(x, 1, z)) || Logistica.pallet(v.em(x - 1, 1, z)) || Logistica.pallet(v.em(x, 1, z - 1))) {
						continue;
					}
					int wx = p.x0() + x;
					int wz = p.z0() + z;
					Logistica.Forma f = Logistica.forma(v.em(x, 1, z), p.semente(), wx, p.piso() + 1, wz);
					double d = Math.hypot(wx + 0.5 - px, wz + 0.5 - pz);
					String descricao = String.format(Locale.ROOT, "%s (%s) no lote %s de (%d, %d)", v.em(x, 1, z).name().toLowerCase(Locale.ROOT),
							f.name().toLowerCase(Locale.ROOT), p.tipo().name().toLowerCase(Locale.ROOT), p.x0(), p.z0());
					saida.add(new Alvo(wx + 0.5, p.piso() + 1, wz + 0.5, 0, 1, descricao, d));
				}
			}
		}
		saida.removeIf(a -> a.distancia() > raio);
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	private static Alvo alvo(Carro c, Predio lote, int px, int pz) {
		double rr = Math.toRadians(c.rumo());
		String descricao = String.format(Locale.ROOT, "paleteira (extras %d, rolagem %.0f) no lote %s de (%d, %d)", c.extras(), c.rolagem(),
				lote.tipo().name().toLowerCase(Locale.ROOT), lote.x0(), lote.z0());
		return new Alvo(c.x(), c.chao(), c.z(), -Math.sin(rr), Math.cos(rr), descricao, Math.hypot(c.x() - px, c.z() - pz));
	}

	static int ir(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, Rodovias rodovias, String tipo, int indice, String vista) {
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Alvo> achados = alvos(rodovias, tipo, px, pz, 1500);
		if (achados.size() <= indice) {
			achados = alvos(rodovias, tipo, px, pz, 6000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") a até 6000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Alvo a = achados.get(indice);
		CargaNaFerrovia.mirar(ctx, jogador, rodovias, a.x(), a.y(), a.z(), a.fx(), a.fz(), vista);
		String texto = String.format(Locale.ROOT, "[dd] logística (%s) %d: %s, em (%.1f, %.1f, %.1f), %.0f blocos daqui", tipo, indice, a.descricao(),
				a.x(), a.y(), a.z(), a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
