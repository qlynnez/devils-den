package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoAeroporto;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da frente 1R da decoração parte 3 (18/10/2026), com os comandos reservados no plano-onda1 (o outdoor e o mupi
 * saíram com o corte da onda 1):
 * <pre>
 * /dd cidade ir hidrante|orelhao|painel|mapa|numero|esteira|vocacao INDICE VISTA DIST ALT   a câmera a DIST blocos do INDICE-ésimo mais perto
 *                                       (pela conta: a Sinalizacao.parte3, o PlanoDoMetro.itensDaParte3, o terminal do aeroporto, a vila), ALT
 *                                       acima dele; a frente é a dele (a rua, a plataforma, o saguão)
 * /dd cidade contar RAIO                 os hidrantes e os orelhões por estado, os painéis, as faixas e os números do metrô, as esteiras e as
 *                                       vilas por vocação a até RAIO, no chat e no log
 * </pre>
 * VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima (como o /dd coleta ir). O hidrante e o orelhão também por estado
 * (hidrante_torto, hidrante_arrancado, hidrante_sem_tampas, orelhao_caido, orelhao_fone_pendurado, orelhao_torto), o orelhão da fileira
 * (orelhao_fileira) e a vila pela vocação (vocacao_estrada, vocacao_igreja, vocacao_feira, vocacao_escola: o roteiro pega três vilas de
 * vocações diferentes, a revisão de 18/10/2026; vocacao sozinho, a mais perto de qualquer uma). Procura a até 3.000
 * blocos (a rua), 6.000 (o metrô) e 24.000 (a esteira do aeroporto, pelos aeroportos da caixa: o conserto da onda 1, 25/10/2026).
 */
final class IrNaCidade {
	/** Os tipos do ir (o hidrante e o orelhão também por estado: o primeiro do estado pedido). */
	static final List<String> TIPOS = List.of("hidrante", "hidrante_torto", "hidrante_arrancado", "hidrante_sem_tampas", "orelhao", "orelhao_caido",
			"orelhao_fone_pendurado", "orelhao_torto", "orelhao_fileira", "painel", "mapa", "numero", "esteira", "vocacao", "vocacao_estrada",
			"vocacao_igreja", "vocacao_feira", "vocacao_escola");

	/**
	 * Até onde o ir procura: a rua, 3.000 blocos; o metrô, 6.000; a esteira do aeroporto, 24.000 (o conserto da onda 1: os aeroportos ficam em
	 * ~20% das metrópoles, e o mais perto da metrópole das rodadas, a ~12.900); a vila, as 2 células em volta.
	 */
	static int alcance(String tipo) {
		return tipo.equals("esteira") ? 24000 : tipo.equals("painel") || tipo.equals("mapa") || tipo.equals("numero") ? 6000 : 3000;
	}

	private IrNaCidade() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String tipo : TIPOS) {
			ir = ir.then(Commands.literal(tipo).then(IrNaColeta.camera(c -> ir(c, tipo))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("cidade").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 6000)).executes(IrNaCidade::contar)))));
	}

	/** Uma coisa da frente: o lugar, o rumo (a frente: 0 norte, 1 leste, 2 sul, 3 oeste) e a descrição. */
	record Coisa(double x, double y, double z, int rumo, String texto) {
	}

	/** O yaw do jogo da frente da coisa (o rumo 0 norte, 1 leste, 2 sul, 3 oeste). */
	static float yaw(Coisa c) {
		return new float[] {180, 270, 0, 90}[c.rumo() & 3];
	}

	/** As coisas do tipo a até 'raio' de (px, pz), da mais perto para a mais longe. */
	static List<Coisa> perto(Rodovias r, String tipo, int px, int pz, int raio) {
		List<Coisa> l = new ArrayList<>();
		String estado = null;
		for (String base : List.of("hidrante", "orelhao", "vocacao")) {
			if (tipo.startsWith(base + "_")) {
				estado = tipo.substring(base.length() + 1);
				tipo = base;
			}
		}
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		switch (tipo) {
			case "hidrante", "orelhao" -> {
				Sinalizacao.Tipo t = tipo.equals("hidrante") ? Sinalizacao.Tipo.HIDRANTE : Sinalizacao.Tipo.ORELHAO;
				for (Sinalizacao s : r.sinalizacoesPerto(x0, z0, x1, z1, List.of())) {
					for (Sinalizacao.Objeto o : s.parte3()) {
						// o estado (o primeiro pedaço da descrição; na fileira, os estados de cada um com "+") ou a fileira inteira
						boolean doEstado = estado == null || (estado.equals("fileira") ? o.estado().contains("fileira de")
								: o.estado().split(", ")[0].contains(estado));
						if (o.tipo() == t && doEstado) {
							l.add(new Coisa(o.x() + 0.5, o.y(), o.z() + 0.5, o.rumo(), "o " + tipo + " " + o.estado()));
						}
					}
				}
			}
			case "painel", "mapa", "numero" -> {
				String nome = tipo.equals("painel") ? "anuncio" : tipo;
				for (Povoado c : metropolesNoRaio(r, px, pz, raio, com.devilsden.ruinas.cidade.PlantaDoMetro.RAIO_MINIMO)) {
					PlantaDaMetropole pl = r.plantaDaMetropole(c);
					if (pl.metro() == null) {
						continue;
					}
					for (PlanoDoMetro.ItemDaParte3 i : PlanoDoMetro.itensDaParte3(pl.metro())) {
						if (i.tipo().equals(nome)) {
							l.add(new Coisa(i.x() + 0.5, i.y(), i.z() + 0.5, i.rumo(), String.format(Locale.ROOT, "o %s do metrô (variante %d, estação %d)",
									tipo, i.v(), i.estacao())));
						}
					}
				}
			}
			case "esteira" -> {
				// o conserto da onda 1 (25/10/2026): pelos AEROPORTOS da caixa, e não pelas metrópoles: o Rodovias.metropolesPerto só vê as 9
				// células de vila em volta do meio da caixa (o Rodovias.perto, feito para a caixa de um chunk), e a busca de 16.000 da rodada de
				// 18/10/2026 (o d3-cidade) viu 2 metrópoles sem aeroporto e achou 0 esteiras: o aeroporto mais perto fica a ~12.900 blocos
				for (PlantaDoAeroporto pa : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
					for (Predio p : pa.predios()) {
						for (int[] c : PrediosDoAeroporto.aneisDaRestituicao(p)) {
							l.add(new Coisa(p.x0() + (c[0] + c[2]) / 2.0 + 0.5, p.piso() + 1, p.z0() + (c[1] + c[3]) / 2.0 + 0.5, 0,
									"a esteira de restituição do terminal " + p.semente()));
						}
					}
				}
			}
			default -> {
				Povoados pv = r.povoados();
				for (Povoado v : pv.nosPerto(px, pz, 2)) {
					if (v.tipo() != Povoados.Tipo.VILA) {
						continue;
					}
					int t = PlantaDaVila.tentativa(v, pv);
					String vocacao = PlantaDaVila.kit(v, pv, t).vocacao().name().toLowerCase(Locale.ROOT);
					if (estado != null && !estado.equals(vocacao)) {
						continue;
					}
					l.add(new Coisa(v.x() + 0.5, r.greide().alturaDoNo(v), v.z() + 0.5, 0, String.format(Locale.ROOT, "a vila da %s (tentativa %d): %s",
							PlantaDaVila.kit(v, pv, t).vocacao().name().toLowerCase(Locale.ROOT), t, kit(r.planta(v).predios()))));
				}
			}
		}
		l.removeIf(c -> Math.hypot(c.x() - px, c.z() - pz) > raio);
		l.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return l;
	}

	/**
	 * As metrópoles de raio 'raioMinimo' ou mais com o círculo a até 'raio' de (px, pz), da mais perto para a mais longe, pelas células de vila
	 * em volta (o conserto da onda 1, 25/10/2026: o Rodovias.metropolesPerto só vê as 9 células do meio da caixa, feito para a caixa de um
	 * chunk; numa caixa de milhares de blocos, perdia as metrópoles de fora delas). Só os povoados: a planta é de quem chama.
	 */
	static List<Povoado> metropolesNoRaio(Rodovias r, int px, int pz, int raio, int raioMinimo) {
		List<Povoado> l = new ArrayList<>();
		for (Povoado c : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			// o mínimo pelo raio SORTEADO (o do metrô: a J2, 26/11/2026); a distância, pelo disco
			if (c.tipo() == Povoados.Tipo.METROPOLE && c.raioSorteado() >= raioMinimo && c.distancia(px, pz) <= raio + c.raio()) {
				l.add(c);
			}
		}
		l.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		return l;
	}

	/** O kit dos estabelecimentos grandes da vila, pelo nome. */
	static String kit(List<Predio> predios) {
		Map<String, Integer> n = new TreeMap<>();
		for (Predio p : predios) {
			if (p.tipo().estabelecimento() && p.tipo() != Predio.Tipo.LOJA && p.tipo() != Predio.Tipo.FARMACIA && p.tipo() != Predio.Tipo.CONVENIENCIA) {
				n.merge(p.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
		}
		return n.toString();
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String tipo) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		List<Coisa> l = perto(r, tipo, jogador.getBlockX(), jogador.getBlockZ(), alcance(tipo));
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		if (indice >= l.size()) {
			String falha = "[dd] só há " + l.size() + " (" + tipo + ") a até " + alcance(tipo) + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Coisa c = l.get(indice);
		float rumo = yaw(c);
		return IrNaColeta.voar(ctx, jogador, new double[] {c.x(), c.y(), c.z()}, rumo, String.format(Locale.ROOT, "%s em (%.0f, %.0f, %.0f)", c.texto(),
				c.x(), c.y(), c.z()), "cidade " + tipo + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String tipo : List.of("hidrante", "orelhao", "painel", "mapa", "numero", "esteira", "vocacao")) {
			for (Coisa c : perto(r, tipo, centro.getX(), centro.getZ(), raio)) {
				String chave = tipo.equals("hidrante") || tipo.equals("orelhao") ? tipo + " " + c.texto().split(" ")[2].replace(",", "")
						: tipo.equals("vocacao") ? "vila " + c.texto().split(" ")[3] : tipo;
				conta.merge(chave, 1, Integer::sum);
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] cidade contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
