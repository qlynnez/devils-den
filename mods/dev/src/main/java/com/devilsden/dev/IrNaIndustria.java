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
import com.devilsden.carros.NaIndustria;
import com.devilsden.carros.Trens;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem dos DISTRITOS INDUSTRIAIS (M4A5, 16/10/2026; proposta do agente):
 * <pre>
 * /dd industria ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima dela
 * /dd industria contar RAIO NOME                a contagem dos distritos a até RAIO blocos (as metrópoles, as sorteadas, as com distrito,
 *                                               os lotes por tipo, os veículos, os motivos), pela conta, em saida/NOME/industria_contagem.json
 * </pre>
 * CENA: inteira (o meio do distrito, olhando ao longo da espinha), portaria (da rodovia para dentro), acesso (a junção na rodovia), cada
 * tipo de lote (metalurgica, quimica, silos, subestacao, armazem: o meio do lote, de frente para a rua) e cada marco dos desenhos
 * (galpao, chamine, alto_forno, tanques, torre, flare, silos_bateria, elevador, forno, transformador, torre_de_transmissao, escritorio,
 * caixa_dagua). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima (as do /dd pista). Procura a até 4.000 blocos e, se
 * não acha, a até 16.000. O voo e o teleporte do jogador, como o IrNaPista.
 */
final class IrNaIndustria {
	private static final List<String> CENAS = List.of("inteira", "portaria", "acesso", "metalurgica", "quimica", "silos", "subestacao", "armazem", "galpao",
			"chamine", "alto_forno", "tanques", "torre", "flare", "silos_bateria", "elevador", "forno", "transformador", "torre_de_transmissao", "escritorio",
			"caixa_dagua");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	private record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaIndustria() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
					.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
							.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("industria").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNaIndustria::contar))))));
	}

	private static List<PlantaDaIndustria> distritos(IndustriasDoMundo m, int px, int pz, int raio) {
		return m.perto(px - raio, pz - raio, px + raio, pz + raio, 0);
	}

	/** As coisas da cena nos distritos a até 'raio', da mais perto à mais longe. */
	private static List<Achado> achar(IndustriasDoMundo m, String cena, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDaIndustria p : distritos(m, px, pz, raio)) {
			Industrias.Sitio s = p.sitio();
			int h = p.altura();
			String doDistrito = String.format(Locale.ROOT, "o distrito da metrópole (%d, %d): %d lotes, H %d", s.cidade().x(), s.cidade().z(), p.lotes().size(), h);
			// o rumo de dentro para fora pela espinha (da ponta do fundo para a portaria)
			int[] fundo = s.noMundo(s.comprimento() - 1, 0);
			int[] porta = s.noMundo(0, 0);
			float paraAPortaria = Trens.rumo(porta[0] - fundo[0], porta[1] - fundo[1]);
			switch (cena) {
				case "inteira" -> saida.add(new Achado(new double[] {(s.x0() + s.x1() + 1) / 2.0, h + 1, (s.z0() + s.z1() + 1) / 2.0}, paraAPortaria,
						doDistrito + "; " + p, 0));
				case "portaria" -> {
					double[] pt = s.portaria();
					saida.add(new Achado(new double[] {pt[0], h + 1, pt[1]}, paraAPortaria, doDistrito + ", a portaria", 0));
				}
				case "acesso" -> {
					double[] a = p.acesso();
					if (a != null) {
						saida.add(new Achado(new double[] {a[2], p.alturaDaJuncao() + 1, a[3]}, Trens.rumo(a[2] - a[0], a[3] - a[1]),
								String.format(Locale.ROOT, "%s; o acesso de %.0f blocos", doDistrito, Math.hypot(a[2] - a[0], a[3] - a[1])), 0));
					}
				}
				case "metalurgica", "quimica", "silos", "subestacao", "armazem" -> {
					for (PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
						if (l.tipo().name().equalsIgnoreCase(cena)) {
							PlantaDaIndustria.Colocada c = l.colocada();
							double[] meio = c.mundo(c.obra().lu() / 2.0, c.obra().lv() / 2.0);
							saida.add(new Achado(new double[] {meio[0], h + 1, meio[1]}, PlantaDaIndustria.yaw(c.rumo(0)),
									String.format(Locale.ROOT, "%s; %s (estado %.2f)", doDistrito, l.descricao(), l.estado()), 0));
						}
					}
				}
				default -> {
					String nome = cena.equals("silos_bateria") ? "silos" : cena;
					for (PlantaDaIndustria.Marco k : p.marcos()) {
						if (k.nome().equals(nome)) {
							saida.add(new Achado(new double[] {k.x(), k.y(), k.z()}, k.rumo(), doDistrito + "; " + k.nome() + " (" + k.doLote() + ")", 0));
						}
					}
				}
			}
		}
		List<Achado> ordenados = new ArrayList<>();
		for (Achado a : saida) {
			ordenados.add(new Achado(a.ponto(), a.rumo(), a.texto(), Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz)));
		}
		ordenados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return ordenados;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		IndustriasDoMundo mundo = IndustriasDoMundo.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = achar(mundo, cena, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = achar(mundo, cena, px, pz, 16000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + cena + ") nos distritos industriais a até 16000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = achados.get(indice);
		double[] f = Trens.frente(a.rumo());
		double[] d = Trens.direita(f);
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoY = a.ponto()[1] + 1;
		double camX = a.ponto()[0] + para[0] * distancia;
		double camZ = a.ponto()[2] + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] indústria (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		IndustriasDoMundo mundo = IndustriasDoMundo.de(level);
		Industrias ind = mundo.industrias();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		int metropoles = 0;
		int sorteadas = 0;
		int com = 0;
		for (Povoado c : ind.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() != Povoados.Tipo.METROPOLE || c.distancia(centro.getX(), centro.getZ()) > raio) {
				continue;
			}
			metropoles++;
			if (ind.sorteada(c)) {
				sorteadas++;
				com += ind.sitio(c) != null ? 1 : 0;
			}
		}
		Map<String, Integer> lotes = new TreeMap<>();
		Map<String, Integer> veiculos = new TreeMap<>();
		List<Map<String, Object>> lista = new ArrayList<>();
		int semVeiculo = 0;
		for (PlantaDaIndustria p : distritos(mundo, centro.getX(), centro.getZ(), raio)) {
			Industrias.Sitio s = p.sitio();
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("metropole", Map.of("x", s.cidade().x(), "z", s.cidade().z(), "raio", s.cidade().raio()));
			m.put("nucleo", List.of(s.x0(), s.z0(), s.x1(), s.z1()));
			m.put("H", p.altura());
			m.put("folga", s.folga());
			m.put("cerca", p.muro() ? "muro" : "alambrado");
			double[] a = p.acesso();
			m.put("acesso", a == null ? "nenhum" : Math.round(Math.hypot(a[2] - a[0], a[3] - a[1])));
			List<String> deste = new ArrayList<>();
			for (PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
				lotes.merge(l.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				deste.add(String.format(Locale.ROOT, "%s (estado %.2f)", l.descricao(), l.estado()));
			}
			m.put("lotes", deste);
			m.put("entrada", p.descricaoDaEntrada());
			int montados = 0;
			for (PlantaDaIndustria.Veiculo v : p.veiculos()) {
				Carro c = NaIndustria.montar(v);
				if (c == null) {
					semVeiculo++;
					continue;
				}
				montados++;
				veiculos.merge(c.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			m.put("veiculos", montados);
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("metropoles", Map.of("todas", metropoles, "sorteadas", sorteadas, "com_distrito", com));
		json.put("motivos_no_jogo", Industrias.motivos());
		json.put("distritos", lista.size());
		json.put("lotes", lotes);
		json.put("veiculos", veiculos);
		json.put("veiculos_sem_lugar", semVeiculo);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("industria_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] industria contar '%s' (raio %d): %d metrópoles, %d sorteadas, %d com distrito; %d distritos, os lotes %s,"
				+ " os veículos %s (%d sem lugar); %.1f s", nome, raio, metropoles, sorteadas, com, lista.size(), lotes, veiculos, semVeiculo,
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
