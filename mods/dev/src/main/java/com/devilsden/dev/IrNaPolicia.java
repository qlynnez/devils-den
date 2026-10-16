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

import com.devilsden.carros.Carro;
import com.devilsden.carros.NoBloqueio;
import com.devilsden.carros.NoPresidio;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;
import com.devilsden.ruinas.presidio.Presidios;
import com.google.gson.GsonBuilder;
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
 * A câmera e a contagem da polícia e dos presídios (M4A3, 16/10/2026; o presídio fora da cidade desde 17/10/2026):
 * <pre>
 * /dd presidio ir INDICE VISTA DIST ALT   a câmera no INDICE-ésimo presídio mais perto: VISTA cidade (atrás do presídio, do lado de longe
 *                                         da cidade, olhando por cima dele para a cidade: o presídio isolado com a cidade ao fundo),
 *                                         lado (de lado, a cidade de um lado e o presídio do outro), quina (a diagonal da quina da frente),
 *                                         fora (do acesso, olhando o portão de fora), acesso (da junção com a rodovia, olhando o presídio),
 *                                         esplanada (perto do portão, olhando o bloqueio policial), dentro (no pátio dos veículos, olhando
 *                                         os pavilhões), fundo (atrás da cerca do fundo) ou cima (do alto, olhando para baixo)
 * /dd presidio contar RAIO NOME           as metrópoles a até RAIO blocos (as sorteadas, as com presídio, as sem lugar), o lote, a frente,
 *                                         o miolo, os andares, a folga da borda da cidade, o acesso, os veículos (o pátio, o bloqueio, o
 *                                         estacionamento) e os motivos (saida/NOME/presidio_contagem.json)
 * /dd bloqueio ir INDICE VISTA DIST ALT   a câmera no INDICE-ésimo bloqueio policial mais perto: VISTA frente (ao longo da rua, de quem
 *                                         chega), lado (da calçada), diagonal ou cima
 * /dd bloqueio contar RAIO NOME           os bloqueios das vilas e metrópoles a até RAIO blocos: o arranjo, a via, as peças, as viaturas
 *                                         (as que couberam), a fila e as recusas (saida/NOME/bloqueio_contagem.json)
 * </pre>
 * Pela conta (não gera terreno, mas faz as plantas: segundos cada). Como os outros ir: o voo e o teleporte do jogador.
 */
final class IrNaPolicia {
	private IrNaPolicia() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.then(Commands.literal("presidio")
						.then(Commands.literal("ir").then(camera(IrNaPolicia::irPresidio)))
						.then(Commands.literal("contar").then(contagem(IrNaPolicia::contarPresidios))))
				.then(Commands.literal("bloqueio")
						.then(Commands.literal("ir").then(camera(IrNaPolicia::irBloqueio)))
						.then(Commands.literal("contar").then(contagem(IrNaPolicia::contarBloqueios)))));
	}

	private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> camera(com.mojang.brigadier.Command<CommandSourceStack> fazer) {
		return Commands.argument("indice", IntegerArgumentType.integer(0, 500))
				.then(Commands.argument("vista", StringArgumentType.word())
						.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 400))
								.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200)).executes(fazer))));
	}

	private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> contagem(com.mojang.brigadier.Command<CommandSourceStack> fazer) {
		return Commands.argument("raio", IntegerArgumentType.integer(64, 32000))
				.then(Commands.argument("nome", StringArgumentType.word()).executes(fazer));
	}

	/** As vilas e metrópoles a até 'raio' de (px, pz), pelas células. */
	private static List<Povoado> cidades(Rodovias rodovias, int px, int pz, int raio, boolean soMetropoles) {
		List<Povoado> lista = new ArrayList<>();
		for (Povoado no : rodovias.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			boolean serve = no.tipo() == Povoados.Tipo.METROPOLE || !soMetropoles && no.tipo() == Povoados.Tipo.VILA;
			if (serve && no.distancia(px, pz) <= raio + no.raio()) {
				lista.add(no);
			}
		}
		lista.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		return lista;
	}

	private static void voar(ServerPlayer jogador, double camX, double camY, double camZ, double alvoX, double alvoY, double alvoZ, boolean cima) {
		double horizontal = Math.hypot(alvoX - camX, alvoZ - camZ);
		float pitch = cima ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = cima ? 0 : (float) Math.toDegrees(Math.atan2(-(alvoX - camX), alvoZ - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
	}

	// ============================================================================================= o presídio
	/**
	 * Os presídios das metrópoles a até 'raio' de (px, pz), do mais perto ao mais longe. Só pede a planta das que o dado deu com presídio, da
	 * metrópole mais perto para a mais longe, e para quando já há 'bastam' (a revisão do M4A3: cada planta custa).
	 */
	private static List<PlantaDoPresidio> presidios(Rodovias rodovias, int px, int pz, int raio, int bastam) {
		List<PlantaDoPresidio> achados = new ArrayList<>();
		for (Povoado m : cidades(rodovias, px, pz, raio, true)) {
			if (achados.size() >= bastam) {
				break;
			}
			if (!Presidios.sorteada(rodovias.povoados(), m)) {
				continue;
			}
			PlantaDoPresidio p = rodovias.presidios().planta(m);
			if (p != null) {
				achados.add(p);
			}
		}
		achados.sort((a, b) -> Double.compare(distancia(a.predio(), px, pz), distancia(b.predio(), px, pz)));
		return achados;
	}

	private static double distancia(Predio p, int px, int pz) {
		return Math.hypot((p.x0() + p.x1() + 1) / 2.0 - px, (p.z0() + p.z1() + 1) / 2.0 - pz);
	}

	private static int irPresidio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<PlantaDoPresidio> achados = presidios(rodovias, px, pz, 20000, indice + 3);
		if (achados.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + achados.size() + " presídios a até 20000 blocos"));
			return 0;
		}
		PlantaDoPresidio planta = achados.get(indice);
		Predio p = planta.predio();
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int d = troca ? p.largura() : p.profundidade();
		double meio = w / 2 + 0.5;
		double y = p.piso();
		double[] cam;
		double[] alvo;
		double alvoY = y + 2;
		switch (vista) {
			case "cidade" -> {
				// atrás do fundo, um pouco de lado, olhando por cima do presídio para a frente (a cidade fica atrás dela)
				cam = PrediosDoPresidio.noMundo(p, meio + distancia * 0.35, d + distancia);
				alvo = PrediosDoPresidio.noMundo(p, meio, 0);
				alvoY = y + 4;
			}
			case "lado" -> {
				// de lado, longe: o presídio no meio, a cidade de um lado (a frente) e o campo do outro
				cam = PrediosDoPresidio.noMundo(p, w + distancia, d * 0.35);
				alvo = PrediosDoPresidio.noMundo(p, meio, d * 0.35);
			}
			case "fora" -> {
				cam = PrediosDoPresidio.noMundo(p, meio, -distancia);
				alvo = PrediosDoPresidio.noMundo(p, meio, PrediosDoPresidio.ESPLANADA);
			}
			case "acesso" -> {
				double[] a = planta.acesso();
				if (a == null) {
					cam = PrediosDoPresidio.noMundo(p, meio, -distancia);
				} else {
					// da junção, além dela (do lado da rodovia), olhando a curva e o portão
					double l = Math.max(1, Math.hypot(a[4] - a[2], a[5] - a[3]));
					cam = new double[] {a[4] + (a[4] - a[2]) / l * distancia, a[5] + (a[5] - a[3]) / l * distancia};
					y = planta.alturaDaJuncao();
				}
				alvo = PrediosDoPresidio.noMundo(p, meio, PrediosDoPresidio.ESPLANADA);
				alvoY = p.piso() + 3;
			}
			case "esplanada" -> {
				cam = PrediosDoPresidio.noMundo(p, meio + distancia * 0.6, 1);
				alvo = PrediosDoPresidio.noMundo(p, meio, 14);
				alvoY = y + 1;
			}
			case "dentro" -> {
				// no meio do pátio dos veículos, olhando para o fundo (os pavilhões)
				int[] patio = PrediosDoPresidio.patioDosVeiculos(p);
				double[] fundo = PrediosDoPresidio.paraOMundo(p.frente(), 0, 1);
				cam = new double[] {(patio[0] + patio[2] + 1) / 2.0 - fundo[0] * distancia, (patio[1] + patio[3] + 1) / 2.0 - fundo[1] * distancia};
				alvo = new double[] {cam[0] + fundo[0] * 20, cam[1] + fundo[1] * 20};
			}
			case "fundo" -> {
				cam = PrediosDoPresidio.noMundo(p, meio, d + distancia);
				alvo = PrediosDoPresidio.noMundo(p, meio, d - 12);
			}
			case "cima" -> {
				cam = PrediosDoPresidio.noMundo(p, meio, d / 2.0);
				alvo = cam;
			}
			default -> {
				// a quina da frente (a da esquerda de quem olha a fachada), olhando o meio
				cam = PrediosDoPresidio.noMundo(p, -distancia * 0.7, -distancia);
				alvo = PrediosDoPresidio.noMundo(p, meio, d / 2.0);
			}
		}
		voar(jogador, cam[0], y + altura, cam[1], alvo[0], alvoY, alvo[1], vista.equals("cima"));
		double[] a = planta.acesso();
		String texto = String.format(Locale.ROOT, "[dd] presídio %d (%s): o lote (%d, %d)-(%d, %d), de frente para o %s (a cidade), o miolo %d x %d, %d andares, "
				+ "estado %.2f, a %d blocos da borda da cidade, o acesso de %.0f blocos; %.0f blocos daqui", indice, vista, p.x0(), p.z0(), p.x1(), p.z1(),
				p.frente().name().toLowerCase(Locale.ROOT), planta.sitio().larguraDoMiolo(), planta.sitio().fundoDoMiolo(), p.andares(), p.estado(),
				planta.sitio().folga(), a == null ? 0 : PlantaDoPresidio.comprimento(a), distancia(p, px, pz));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contarPresidios(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> total = new TreeMap<>();
		for (Povoado m : cidades(rodovias, centro.getX(), centro.getZ(), raio, true)) {
			total.merge("metropoles", 1, Integer::sum);
			if (!Presidios.sorteada(rodovias.povoados(), m)) {
				continue;
			}
			total.merge("sorteadas", 1, Integer::sum);
			PlantaDoPresidio planta = rodovias.presidios().planta(m);
			total.merge(planta != null ? "com_presidio" : "sem_lugar", 1, Integer::sum);
			if (planta == null) {
				continue;
			}
			Predio p = planta.predio();
			Map<String, Object> c = new LinkedHashMap<>();
			c.put("cidade", List.of(m.x(), m.z(), m.raio()));
			c.put("lote", List.of(p.x0(), p.z0(), p.x1(), p.z1()));
			c.put("frente", p.frente().name().toLowerCase(Locale.ROOT));
			c.put("miolo", List.of(planta.sitio().larguraDoMiolo(), planta.sitio().fundoDoMiolo()));
			c.put("andares", p.andares());
			c.put("estado", Math.round(p.estado() * 100) / 100.0);
			c.put("folga_da_borda", planta.sitio().folga());
			double[] a = planta.acesso();
			c.put("acesso", a == null ? 0 : Math.round(PlantaDoPresidio.comprimento(a)));
			c.put("rampa", Math.abs(planta.alturaDaJuncao() - planta.altura()));
			List<Carro> veiculos = NoPresidio.doPredio(planta, p, () -> rodovias.volume(p, planta.explosoes()));
			Map<String, Integer> tipos = new TreeMap<>();
			for (Carro carro : veiculos) {
				tipos.merge(carro.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				total.merge("veiculo_" + carro.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			c.put("veiculos", tipos);
			PrediosDoPresidio.Bloqueio b = PrediosDoPresidio.bloqueio(p);
			c.put("bloqueio", Map.of("pecas", b.pecas().size(), "viaturas", b.viaturas().size()));
			total.merge("pecas_do_bloqueio", b.pecas().size(), Integer::sum);
			lista.add(c);
		}
		DevilsDenDev.LOGGER.info("[dd] presidio contar: os motivos dos candidatos (somados, nesta sessão): {}", Presidios.motivos());
		return gravar(fonte, nome, "presidio_contagem.json", centro, raio, total, lista, inicio, "presidio contar");
	}

	// ============================================================================================= o bloqueio
	/**
	 * Os bloqueios das cidades a até 'raio', do mais perto ao mais longe. A revisão (16/10/2026): as cidades vão da mais perto para a mais
	 * longe e a conta para quando já há 'bastam' bloqueios (cada metrópole custa segundos: antes, todas as plantas a até 6.000 blocos).
	 */
	private static List<Bloqueio> bloqueios(Rodovias rodovias, int px, int pz, int raio, int bastam) {
		List<Bloqueio> lista = new ArrayList<>();
		for (Povoado c : cidades(rodovias, px, pz, raio, false)) {
			if (lista.size() >= bastam) {
				break;
			}
			lista.addAll(rodovias.bloqueios(c).lista());
		}
		lista.sort((a, b) -> Double.compare(Math.hypot(a.x() - px, a.z() - pz), Math.hypot(b.x() - px, b.z() - pz)));
		return lista;
	}

	private static int irBloqueio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Bloqueio> achados = bloqueios(rodovias, px, pz, 16000, indice + 3);
		if (achados.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + achados.size() + " bloqueios a até 16000 blocos"));
			return 0;
		}
		Bloqueio b = achados.get(indice);
		double[] dir = Povoados.direcaoNaEstacao(b.t(), b.estacao());
		double[] meio = Bloqueios.ponto(b.t(), b.estacao(), 0);
		double y = rodovias.greide().altura(b.t(), b.estacao()) + 1;
		double[] para = switch (vista) {
			case "lado" -> new double[] {-dir[1], dir[0]};
			case "diagonal" -> new double[] {(-dir[0] - dir[1]) / Math.sqrt(2), (-dir[1] + dir[0]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {-dir[0], -dir[1]};
		};
		voar(jogador, meio[0] + para[0] * distancia, y + altura, meio[1] + para[1] * distancia, meio[0], y + 0.5, meio[1], vista.equals("cima"));
		int viaturas = NoBloqueio.doBloqueio(b, rodovias).size();
		String texto = String.format(Locale.ROOT, "[dd] bloqueio %d: %s na %s, %s, %d peças, %d veículos planejados (%d no mundo); o meio em (%d, %.0f, %d), "
				+ "%.0f blocos daqui", indice, b.arranjo().name().toLowerCase(Locale.ROOT), b.t().via().name().toLowerCase(Locale.ROOT),
				b.reservas().size() > 1 ? "os dois lados" : "um lado", b.blocos().size(), b.veiculos().size(), viaturas, b.x(), y, b.z(),
				Math.hypot(b.x() - px, b.z() - pz));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contarBloqueios(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> total = new TreeMap<>();
		for (Povoado cidade : cidades(rodovias, centro.getX(), centro.getZ(), raio, false)) {
			Bloqueios bs = rodovias.bloqueios(cidade);
			String tipo = cidade.tipo().name().toLowerCase(Locale.ROOT);
			total.merge(tipo + "s", 1, Integer::sum);
			total.merge(tipo + "s_com_bloqueio", bs.lista().isEmpty() ? 0 : 1, Integer::sum);
			bs.recusas().forEach((k, v) -> total.merge("recusa_" + k, v, Integer::sum));
			for (Bloqueio b : bs.lista()) {
				Map<String, Object> c = new LinkedHashMap<>();
				c.put("cidade", tipo);
				c.put("meio", List.of(b.x(), b.z()));
				c.put("via", b.t().via().name().toLowerCase(Locale.ROOT));
				c.put("arranjo", b.arranjo().name().toLowerCase(Locale.ROOT));
				Map<String, Integer> pecas = new TreeMap<>();
				for (Sinalizacao.Bloco k : b.blocos()) {
					pecas.merge(k.coisa().name().toLowerCase(Locale.ROOT) + (k.estado() == 1 ? "_caido" : ""), 1, Integer::sum);
				}
				c.put("pecas", pecas);
				List<Carro> carros = NoBloqueio.doBloqueio(b, rodovias);
				int policia = 0;
				for (Carro carro : carros) {
					policia += carro.tipo().name().equals("POLICIA") ? 1 : 0;
				}
				c.put("veiculos_planejados", b.veiculos().size());
				c.put("viaturas_no_mundo", policia);
				c.put("fila_no_mundo", carros.size() - policia);
				total.merge("bloqueios", 1, Integer::sum);
				total.merge("via_" + b.t().via().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				total.merge("arranjo_" + b.arranjo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				total.merge("viaturas_planejadas", (int) b.veiculos().stream().filter(v -> v.papel() != Bloqueios.Papel.FILA).count(), Integer::sum);
				total.merge("viaturas_no_mundo", policia, Integer::sum);
				total.merge("fila_no_mundo", carros.size() - policia, Integer::sum);
				pecas.forEach((k, v) -> total.merge("peca_" + k, v, Integer::sum));
				lista.add(c);
			}
		}
		return gravar(fonte, nome, "bloqueio_contagem.json", centro, raio, total, lista, inicio, "bloqueio contar");
	}

	private static int gravar(CommandSourceStack fonte, String nome, String arquivo, BlockPos centro, int raio, Map<String, Integer> total,
			List<Map<String, Object>> lista, long inicio, String comando) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("total", total);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve(arquivo), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] %s '%s' (raio %d): %s; %.1f s", comando, nome, raio, total, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
