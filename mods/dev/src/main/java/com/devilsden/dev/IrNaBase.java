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
import com.devilsden.carros.NaBase;
import com.devilsden.carros.Trens;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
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
 * A câmera e a contagem das BASES MILITARES e dos BLOQUEIOS MILITARES (16/10/2026; proposta do agente):
 * <pre>
 * /dd base ir CENA INDICE VISTA DIST ALT              a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima dela
 * /dd base contar RAIO NOME                           as bases a até RAIO (as metrópoles, as sorteadas, as com base, os portes, os
 *                                                     veículos, os motivos), em saida/NOME/base_contagem.json
 * /dd bloqueio_militar ir INDICE VISTA DIST ALT       a câmera no INDICE-ésimo bloqueio militar mais perto (os das entradas das
 *                                                     metrópoles e os dos acessos das bases)
 * /dd bloqueio_militar contar RAIO NOME               os bloqueios militares a até RAIO (onde, as peças, os veículos, os acampamentos, as
 *                                                     recusas), em saida/NOME/bloqueio_militar_contagem.json
 * /dd base_aerea ir CENA INDICE VISTA DIST ALT        o mesmo do base ir, só nas BASES AÉREAS (16/10/2026)
 * /dd bloqueio_militar acampamento INDICE VISTA DIST ALT   a câmera no acampamento dos soldados do INDICE-ésimo bloqueio militar mais perto
 *                                                     que tem um (16/10/2026); a frente é a via
 * /dd bloqueio_militar acampamento INDICE VISTA DIST ALT CHAO   o mesmo, só nos acampamentos com o CHAO (17/10/2026, a frente 1C da
 *                                                     atualização de variação): corte (o acampamento 2 ou mais acima do asfalto: a
 *                                                     via num corte, o caso da foto do dono), aterro (2 ou mais abaixo: a via num
 *                                                     aterro) ou plano (a até 1 dele)
 * </pre>
 * CENA: inteira, portaria, acesso, bloqueio, patio, heliponto, hangar, pista, transporte, caca, paiol, torre, alojamento, refeitorio,
 * tanques, casamata, bombardeado e, desde 16/10/2026, linha_de_voo, hangar_do_caca, torre_de_controle, helicopteros e acampamento (os
 * marcos da planta). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima. Procura a até 4.000 blocos e, se não acha, a
 * até 16.000. O voo e o teleporte do jogador, como o IrNaIndustria.
 */
final class IrNaBase {
	private static final List<String> CENAS = List.of("inteira", "portaria", "acesso", "bloqueio", "patio", "heliponto", "hangar", "pista", "transporte",
			"caca", "paiol", "torre", "alojamento", "refeitorio", "tanques", "casamata", "bombardeado", "linha_de_voo", "hangar_do_caca", "torre_de_controle",
			"helicopteros", "acampamento");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	private record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaBase() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		LiteralArgumentBuilder<CommandSourceStack> irNaAerea = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(camera(c -> irNaBase(c, cena, false))));
			irNaAerea.then(Commands.literal(cena).then(camera(c -> irNaBase(c, cena, true))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("base_aerea").then(irNaAerea)));
		dispatcher.register(Commands.literal("dd").then(Commands.literal("base").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNaBase::contarBases))))));
		dispatcher.register(Commands.literal("dd").then(Commands.literal("bloqueio_militar").then(Commands.literal("ir").then(camera(IrNaBase::irNoBloqueio)))
				.then(Commands.literal("acampamento").then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
						.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
								.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> irNoAcampamento(c, null))
										.then(Commands.argument("chao", StringArgumentType.word())
												.executes(c -> irNoAcampamento(c, StringArgumentType.getString(c, "chao")))))))))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNaBase::contarBloqueios))))));
	}

	private interface Comando {
		int executar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException;
	}

	private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Integer> camera(Comando c) {
		return Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista", StringArgumentType.word())
				.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
						.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c::executar))));
	}

	private static List<Achado> ordenar(List<Achado> saida, int px, int pz) {
		List<Achado> ordenados = new ArrayList<>();
		for (Achado a : saida) {
			ordenados.add(new Achado(a.ponto(), a.rumo(), a.texto(), Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz)));
		}
		ordenados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return ordenados;
	}

	private static List<Achado> acharNaBase(BasesDoMundo m, String cena, int px, int pz, int raio, boolean soAerea) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDaBase p : m.perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Bases.Sitio s = p.sitio();
			if (soAerea && s.porte() != Bases.Porte.BASE_AEREA) {
				continue;
			}
			String daBase = String.format(Locale.ROOT, "a base (%s) da metrópole (%d, %d), H %d", s.porte().name().toLowerCase(Locale.ROOT), s.cidade().x(),
					s.cidade().z(), p.altura());
			for (PlantaDaBase.Marco k : p.marcos()) {
				if (k.nome().equals(cena)) {
					String texto = cena.equals("inteira") ? daBase + "; " + p : daBase + "; " + k.nome();
					saida.add(new Achado(new double[] {k.x(), k.y(), k.z()}, k.rumo(), texto, 0));
				}
			}
		}
		return ordenar(saida, px, pz);
	}

	private static List<Achado> acharBloqueios(BasesDoMundo m, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (BloqueiosMilitares.Bloqueio b : m.bloqueiosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			float rumo = 0;
			if (b.t() != null) {
				double[] d = Povoados.direcaoNaEstacao(b.t(), b.estacao());
				rumo = Trens.rumo(d[0], d[1]);
			}
			String texto = String.format(Locale.ROOT, "o bloqueio militar (%s) da metrópole (%d, %d): %d peças, %d veículos", b.onde(), b.cidade().x(),
					b.cidade().z(), b.pecas().size(), b.veiculos().size());
			saida.add(new Achado(new double[] {b.x() + 0.5, b.y() + 1, b.z() + 0.5}, rumo, texto, 0));
		}
		return ordenar(saida, px, pz);
	}

	private static int irNaBase(CommandContext<CommandSourceStack> ctx, String cena, boolean soAerea) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		BasesDoMundo mundo = BasesDoMundo.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = acharNaBase(mundo, cena, px, pz, 4000, soAerea);
		if (achados.size() <= IntegerArgumentType.getInteger(ctx, "indice")) {
			achados = acharNaBase(mundo, cena, px, pz, 16000, soAerea);
		}
		return voar(ctx, jogador, achados, (soAerea ? "base aérea (" : "base (") + cena + ")");
	}

	/** O chão do acampamento em relação ao asfalto do bloqueio (17/10/2026): corte, aterro ou plano. */
	static String chaoDoAcampamento(BloqueiosMilitares.Bloqueio b, Colocada a) {
		int d = a.y0() - b.y();
		return d >= 2 ? "corte" : d <= -2 ? "aterro" : "plano";
	}

	/** Os acampamentos dos bloqueios militares (o meio da obra, no nível dele; a frente para a via); com 'chao', só os desse chão. */
	private static List<Achado> acharAcampamentos(BasesDoMundo m, int px, int pz, int raio, String chao) {
		List<Achado> saida = new ArrayList<>();
		for (BloqueiosMilitares.Bloqueio b : m.bloqueiosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			for (Colocada a : b.acampamentos()) {
				if (chao != null && !chao.equals(chaoDoAcampamento(b, a))) {
					continue;
				}
				// o meio do DESENHO (a obra tem o anel do talude nos lados e no fundo desde 17/10/2026: o meio dela fica 1,5 para trás)
				double[] meio = a.mundo(a.obra().lu() / 2.0, (a.obra().lv() - BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO) / 2.0);
				String texto = String.format(Locale.ROOT, "o acampamento do bloqueio militar (%s) da metrópole (%d, %d): %d x %d, no nível %d (o asfalto em %d:"
						+ " %s; %d colunas de rampa)", b.onde(), b.cidade().x(), b.cidade().z(), a.obra().lu(), a.obra().lv(), a.y0(), b.y(),
						chaoDoAcampamento(b, a), b.rampa().size());
				saida.add(new Achado(new double[] {meio[0], a.y0() + 1, meio[1]}, PlantaDaIndustria.yaw(a.rumo(0)), texto, 0));
			}
		}
		return ordenar(saida, px, pz);
	}

	private static int irNoAcampamento(CommandContext<CommandSourceStack> ctx, String chao) throws CommandSyntaxException {
		if (chao != null && !List.of("corte", "aterro", "plano").contains(chao)) {
			ctx.getSource().sendFailure(Component.literal("[dd] o chão vai de: corte, aterro, plano"));
			return 0;
		}
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		BasesDoMundo mundo = BasesDoMundo.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = acharAcampamentos(mundo, px, pz, 4000, chao);
		if (achados.size() <= IntegerArgumentType.getInteger(ctx, "indice")) {
			achados = acharAcampamentos(mundo, px, pz, 16000, chao);
		}
		return voar(ctx, jogador, achados, chao == null ? "acampamento do bloqueio militar" : "acampamento do bloqueio militar (" + chao + ")");
	}

	private static int irNoBloqueio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		BasesDoMundo mundo = BasesDoMundo.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = acharBloqueios(mundo, px, pz, 4000);
		if (achados.size() <= IntegerArgumentType.getInteger(ctx, "indice")) {
			achados = acharBloqueios(mundo, px, pz, 16000);
		}
		return voar(ctx, jogador, achados, "bloqueio militar");
	}

	private static int voar(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, List<Achado> achados, String doQue) {
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + doQue + ") a até 16000 blocos";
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
		String texto = String.format(Locale.ROOT, "[dd] %s %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", doQue, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static boolean gravar(CommandSourceStack fonte, String nome, String arquivo, Map<String, Object> json) {
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve(arquivo), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json), StandardCharsets.UTF_8);
			return true;
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return false;
		}
	}

	private static int contarBases(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		BasesDoMundo mundo = BasesDoMundo.de(level);
		Bases bases = mundo.bases();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		int metropoles = 0;
		int sorteadas = 0;
		int com = 0;
		for (Povoado c : bases.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() != Povoados.Tipo.METROPOLE || c.distancia(centro.getX(), centro.getZ()) > raio) {
				continue;
			}
			metropoles++;
			if (bases.sorteada(c)) {
				sorteadas++;
				com += bases.sitio(c) != null ? 1 : 0;
			}
		}
		Map<String, Integer> portes = new TreeMap<>();
		Map<String, Integer> veiculos = new TreeMap<>();
		List<Map<String, Object>> lista = new ArrayList<>();
		for (PlantaDaBase p : mundo.perto(centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio, centro.getZ() + raio, 0)) {
			Bases.Sitio s = p.sitio();
			portes.merge(s.porte().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("metropole", Map.of("x", s.cidade().x(), "z", s.cidade().z(), "raio", s.cidade().raio()));
			m.put("porte", s.porte().name().toLowerCase(Locale.ROOT));
			m.put("nucleo", List.of(s.x0(), s.z0(), s.x1(), s.z1()));
			m.put("H", p.altura());
			double[] a = p.acesso();
			m.put("acesso", a == null ? "nenhum" : Math.round(Math.hypot(a[2] - a[0], a[3] - a[1])));
			m.put("desenho", p.desenho().descricao());
			for (Carro c : NaBase.daBase(p)) {
				veiculos.merge(c.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			veiculos.merge("transporte", NaBase.transportes(p).size(), Integer::sum);
			m.put("veiculos", NaBase.daBase(p).size());
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("metropoles", Map.of("todas", metropoles, "sorteadas", sorteadas, "com_base", com));
		json.put("motivos_no_jogo", Bases.motivos());
		json.put("bases", lista.size());
		json.put("portes", portes);
		json.put("veiculos", veiculos);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		if (!gravar(fonte, nome, "base_contagem.json", json)) {
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] base contar '%s' (raio %d): %d metrópoles, %d sorteadas, %d com base; os portes %s, os veículos %s; %.1f s",
				nome, raio, metropoles, sorteadas, com, portes, veiculos, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contarBloqueios(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		BasesDoMundo mundo = BasesDoMundo.de(rodovias);
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Map<String, Integer> onde = new TreeMap<>();
		Map<String, Integer> veiculos = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		Map<String, Integer> acampamentos = new TreeMap<>();
		List<Map<String, Object>> lista = new ArrayList<>();
		for (Povoado c : mundo.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() == Povoados.Tipo.METROPOLE && c.distancia(centro.getX(), centro.getZ()) <= raio) {
				mundo.bloqueios(c).recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			}
		}
		for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio, centro.getZ() + raio, 0)) {
			onde.merge(b.onde(), 1, Integer::sum);
			List<Carro> carros = NaBase.doBloqueio(b, rodovias);
			for (Carro c : carros) {
				veiculos.merge(c.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("onde", b.onde());
			m.put("x", b.x());
			m.put("z", b.z());
			m.put("pecas", b.pecas().size());
			m.put("veiculos_pedidos", b.veiculos().size());
			m.put("veiculos_postos", carros.size());
			m.put("acampamentos", b.acampamentos().size());
			acampamentos.merge(b.onde(), b.acampamentos().size(), Integer::sum);
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("onde", onde);
		json.put("veiculos", veiculos);
		json.put("recusas", recusas);
		json.put("acampamentos", acampamentos);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		if (!gravar(fonte, nome, "bloqueio_militar_contagem.json", json)) {
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] bloqueio_militar contar '%s' (raio %d): %s, os acampamentos %s, os veículos %s, as recusas %s; %.1f s",
				nome, raio, onde, acampamentos, veiculos, recusas, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
