package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.CarroPartido;
import com.devilsden.carros.MotosDaPolicia;
import com.devilsden.carros.NaCalcada;
import com.devilsden.carros.NaFerrovia;
import com.devilsden.carros.Composicoes;
import com.devilsden.carros.NaMineradora;
import com.devilsden.carros.NoAterroSanitario;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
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
 * A câmera e a contagem da frente 1C da decoração parte 3 (18/10/2026; os comandos reservados no plano-onda1 §2.5):
 * <pre>
 * /dd veiculos ir moto_da_policia|moto_na_delegacia|moto_no_bloqueio|moto_no_presidio|moto_na_calcada|patinete|fora_de_estrada|metade|lixo_no_aterro|gondola INDICE VISTA DIST ALT
 * /dd veiculos contar RAIO
 * </pre>
 * O "ir" acha os veículos do tipo a até alcance(tipo) blocos de onde o jogador está (o mais perto é o 0) e põe a câmera como o /dd coleta ir (a
 * vista, a distância e a altura: IrNaColeta.voar). A moto da polícia vem das delegacias, dos bloqueios, dos presídios e da calçada (a
 * moto_da_policia, todas; desde a revisão da 1C, 18/10/2026, cada lugar também à parte, para o roteiro fotografar cada um: a moto_na_delegacia,
 * a moto_no_bloqueio, a moto_no_presidio e a moto_na_calcada); o patinete, da calçada; o fora de estrada, das minas (a 1M); a metade, dos
 * carros partidos das rodovias (a dianteira de cada um); o lixo no aterro, dos aterros; a gôndola, só a carregada de minério (o minério de
 * ferro empobrecido). O "contar" soma cada um no raio, pelo jeito.
 */
final class IrNosVeiculos {
	/**
	 * Até onde o "ir" procura (blocos, em x e em z): na cidade, 900; a gôndola, 1.500; a mina, o aterro e o bloqueio, 2.500; o carro partido,
	 * raro na rodovia, 4.000; a moto da delegacia, do presídio e da calçada, raras (~0,25, ~0,06 e ~0,5 por metrópole no mundo 11), 6.000.
	 */
	static int alcance(String tipo) {
		return switch (tipo) {
			case "gondola" -> 1500;
			case "fora_de_estrada", "lixo_no_aterro", "moto_no_bloqueio" -> 2500;
			case "metade" -> 4000;
			case "moto_na_delegacia", "moto_no_presidio", "moto_na_calcada" -> 6000;
			default -> 900;
		};
	}

	/**
	 * As buscas do "ir", da primeira (o alcance) para a mais larga: o carro partido também a 8.000 e a 16.000 (o conserto da onda 1, 25/10/2026:
	 * ele sai em ~2% dos batidos de frente da rodovia, λ ≈ 0,15 por 10 km, e a rodada de 18/10/2026 não achou nenhum a até 4.000 da metrópole
	 * (-2720, -4573); na semente 20261003, o mais perto fica a ~7.100 blocos, e há 6 na caixa de 16.000: o ConsertoDaOnda1Test). A de 16.000
	 * leva ~10 s na conta dos testes (a Frota de toda rodovia da caixa): só se as de antes não acham.
	 */
	static int[] buscas(String tipo) {
		return tipo.equals("metade") ? new int[] {4000, 8000, 16000} : new int[] {alcance(tipo)};
	}
	private static final List<String> TIPOS = List.of("moto_da_policia", "moto_na_delegacia", "moto_no_bloqueio", "moto_no_presidio", "moto_na_calcada",
			"patinete", "fora_de_estrada", "metade", "lixo_no_aterro", "gondola");

	private IrNosVeiculos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String tipo : TIPOS) {
			ir = ir.then(Commands.literal(tipo).then(IrNaColeta.camera(c -> ir(c, tipo))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 2000)).executes(IrNosVeiculos::contar)))));
	}

	/** Os veículos do tipo no quadrado de lado 2 'raio' em volta de (px, pz), do mais perto para o mais longe. */
	static List<Carro> achar(Rodovias r, String tipo, int px, int pz, int raio) {
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		List<Carro> l = new ArrayList<>();
		switch (tipo) {
			case "moto_da_policia" -> {
				l.addAll(MotosDaPolicia.perto(r, x0, z0, x1, z1));
				l.addAll(NaCalcada.parte3Perto(r, x0, z0, x1, z1));
				l.removeIf(c -> c.tipo() != TipoDeCarro.MOTO_DA_POLICIA);
			}
			case "moto_na_delegacia", "moto_no_presidio" -> {
				for (Planta planta : r.plantasPerto(x0, z0, x1, z1)) {
					for (Predio p : planta.predios()) {
						if (tipo.equals("moto_na_delegacia") && p.tipo() == Predio.Tipo.DELEGACIA) {
							l.addAll(MotosDaPolicia.daDelegacia(r, p));
						}
						if (tipo.equals("moto_no_presidio") && p.tipo() == Predio.Tipo.PRESIDIO) {
							l.addAll(MotosDaPolicia.doPresidio(r, planta, p));
						}
					}
				}
			}
			case "moto_no_bloqueio" -> {
				for (Bloqueios.Bloqueio b : r.bloqueiosDasCidadesPerto(x0, z0, x1, z1, 24)) {
					l.addAll(MotosDaPolicia.doBloqueio(r, b));
				}
			}
			case "moto_na_calcada" -> {
				l.addAll(NaCalcada.parte3Perto(r, x0, z0, x1, z1));
				l.removeIf(c -> c.tipo() != TipoDeCarro.MOTO_DA_POLICIA);
			}
			case "patinete" -> {
				l.addAll(NaCalcada.parte3Perto(r, x0, z0, x1, z1));
				l.removeIf(c -> c.tipo() != TipoDeCarro.PATINETE);
			}
			case "fora_de_estrada" -> l.addAll(NaMineradora.perto(r, x0, z0, x1, z1));
			case "metade" -> {
				l.addAll(CarroPartido.perto(r, x0, z0, x1, z1).metades());
				l.removeIf(c -> c.tipo() != TipoDeCarro.PECA_METADE_DIANTEIRA);
			}
			case "lixo_no_aterro" -> l.addAll(NoAterroSanitario.perto(r, x0, z0, x1, z1));
			case "gondola" -> {
				for (NaFerrovia f : Composicoes.perto(r, x0, z0, x1, z1)) {
					Carro c = f.carro();
					if (c.tipo() == TipoDeCarro.GONDOLA && (c.extras() & c.tipo().bit("minerio")) != 0) {
						l.add(c);
					}
				}
			}
			default -> {
			}
		}
		// sem repetir (o mesmo veículo de duas listas) e do mais perto para o mais longe
		Map<Long, Carro> unicos = new TreeMap<>();
		for (Carro c : l) {
			unicos.putIfAbsent(c.semente() ^ Double.doubleToLongBits(c.x()) * 31, c);
		}
		List<Carro> saida = new ArrayList<>(unicos.values());
		saida.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return saida;
	}

	/** Os veículos da primeira busca (buscas) que tem o INDICE-ésimo, ou os da última (o "ir" e o ConsertoDaOnda1Test). */
	static List<Carro> nasBuscas(Rodovias r, String tipo, int px, int pz, int indice) {
		List<Carro> l = List.of();
		for (int busca : buscas(tipo)) {
			l = achar(r, tipo, px, pz, busca);
			if (indice < l.size()) {
				break;
			}
		}
		return l;
	}

	/** O jeito do veículo (para o texto e a contagem). */
	static String jeito(Carro c) {
		String pose = c.rolagem() == 0 ? "de pé" : Math.abs(c.rolagem()) < 20 ? "no descanso" : "deitado";
		return switch (c.tipo()) {
			case CAMINHAO_FORA_DE_ESTRADA -> String.format(Locale.ROOT, "frota %d%s%s", NaMineradora.numeroPintado(c),
					(c.extras() & c.tipo().bit("carga")) != 0 ? ", carregado" : "", Math.abs(c.rolagem()) == 90 ? ", tombado" : "");
			case CAMINHAO_DE_LIXO -> Math.abs(c.rolagem()) == 90 ? "tombado" : c.portaAberta() == 2 ? "despejando" : "parado";
			case PATINETE -> pose + ((c.extras() & c.tipo().bit("bateria")) == 0 ? ", sem a bateria" : "");
			case MOTO_DA_POLICIA -> (c.extras() & c.tipo().bit("cavalete")) != 0 ? "no cavalete" : pose;
			default -> pose;
		};
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String tipo) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		int[] buscas = buscas(tipo);
		List<Carro> l = nasBuscas(r, tipo, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (indice >= l.size()) {
			String falha = "[dd] só há " + l.size() + " (" + tipo + ") a até " + buscas[buscas.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Carro c = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {c.x(), c.chao(), c.z()}, c.rumo(), String.format(Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)",
				c.tipo().nome(), jeito(c), c.x(), c.chao(), c.z()), "veiculos " + tipo + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String tipo : TIPOS) {
			for (Carro c : achar(r, tipo, centro.getX(), centro.getZ(), raio)) {
				conta.merge(tipo, 1, Integer::sum);
				conta.merge(tipo + " " + jeito(c), 1, Integer::sum);
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] veiculos contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
