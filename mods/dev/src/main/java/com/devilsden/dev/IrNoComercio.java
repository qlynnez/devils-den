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
import com.devilsden.carros.NaFrente;
import com.devilsden.carros.NaOficina;
import com.devilsden.ruinas.cidade.ComercioDaCidade;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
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
 * A câmera e a contagem do comércio das cidades (a ressalva 5 do dono, 17/10/2026: o banco, a oficina mecânica e a feira):
 * <pre>
 * /dd comercio ir TIPO INDICE VISTA DIST ALT   a câmera no INDICE-ésimo banco, oficina ou feira (TIPO) mais perto: VISTA quina (a diagonal
 *                                              da quina da frente, olhando o meio), fora (da rua, olhando a fachada), dentro (no térreo,
 *                                              olhando o fundo: o balcão e o cofre, os portões e o fosso, o corredor da feira), fundo (atrás
 *                                              dele) ou cima (do alto, olhando para baixo)
 * /dd feira ir INDICE VISTA DIST ALT           o mesmo, na feira (o atalho)
 * /dd comercio contar RAIO NOME                as vilas e as metrópoles a até RAIO blocos: os bancos, as oficinas (os carros de dentro e o do
 *                                              meio-fio) e as feiras (saida/NOME/comercio_contagem.json)
 * </pre>
 * O banco e a oficina também saem pelo /dd ir_predio banco|oficina INDICE VISTA DIST ALT PITCH. Pela conta (não gera terreno, mas faz as
 * plantas: segundos cada). Como os outros ir: o voo e o teleporte do jogador.
 */
final class IrNoComercio {
	private IrNoComercio() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.then(Commands.literal("comercio")
						.then(Commands.literal("ir").then(Commands.argument("tipo", StringArgumentType.word()).then(camera(IrNoComercio::ir))))
						.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000))
								.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNoComercio::contar)))))
				.then(Commands.literal("feira")
						.then(Commands.literal("ir").then(camera(ctx -> irNo(ctx, Predio.Tipo.FEIRA))))));
	}

	private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> camera(com.mojang.brigadier.Command<CommandSourceStack> fazer) {
		return Commands.argument("indice", IntegerArgumentType.integer(0, 500))
				.then(Commands.argument("vista", StringArgumentType.word())
						.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
								.then(Commands.argument("altura", IntegerArgumentType.integer(0, 200)).executes(fazer))));
	}

	/** As vilas e as metrópoles a até 'raio' de (px, pz), da mais perto para a mais longe. */
	private static List<Povoado> cidades(Rodovias rodovias, int px, int pz, int raio) {
		List<Povoado> lista = new ArrayList<>();
		for (Povoado no : rodovias.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			boolean serve = no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA;
			if (serve && no.distancia(px, pz) <= raio + no.raio()) {
				lista.add(no);
			}
		}
		lista.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
		return lista;
	}

	private static Planta planta(Rodovias rodovias, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? rodovias.plantaDaMetropole(c) : rodovias.planta(c);
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		Predio.Tipo tipo;
		try {
			tipo = Predio.Tipo.valueOf(StringArgumentType.getString(ctx, "tipo").toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			tipo = null;
		}
		if (tipo != Predio.Tipo.BANCO && tipo != Predio.Tipo.OFICINA && tipo != Predio.Tipo.FEIRA) {
			ctx.getSource().sendFailure(Component.literal("[dd] tipo do comércio: banco, oficina ou feira"));
			return 0;
		}
		return irNo(ctx, tipo);
	}

	private static int irNo(CommandContext<CommandSourceStack> ctx, Predio.Tipo tipo) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		// das cidades mais perto para as mais longe, até achar o bastante (a feira: só as vilas que o dado deu com ela)
		List<Predio> achados = new ArrayList<>();
		for (Povoado c : cidades(rodovias, px, pz, 20000)) {
			if (achados.size() > indice + 3) {
				break;
			}
			if (tipo == Predio.Tipo.FEIRA && (c.tipo() != Povoados.Tipo.VILA || !ComercioDaCidade.temFeira(rodovias.povoados(), c))) {
				continue;
			}
			for (Predio p : planta(rodovias, c).predios()) {
				if (p.tipo() == tipo) {
					achados.add(p);
				}
			}
		}
		achados.sort((a, b) -> Double.compare(Math.hypot((a.x0() + a.x1()) / 2.0 - px, (a.z0() + a.z1()) / 2.0 - pz),
				Math.hypot((b.x0() + b.x1()) / 2.0 - px, (b.z0() + b.z1()) / 2.0 - pz)));
		if (achados.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + achados.size() + " do tipo " + tipo + " a até 20000 blocos"));
			return 0;
		}
		Predio p = achados.get(indice);
		int nx = p.frente() == Predio.Frente.LESTE ? 1 : p.frente() == Predio.Frente.OESTE ? -1 : 0;
		int nz = p.frente() == Predio.Frente.SUL ? 1 : p.frente() == Predio.Frente.NORTE ? -1 : 0;
		double mx = (p.x0() + p.x1() + 1) / 2.0;
		double mz = (p.z0() + p.z1() + 1) / 2.0;
		double fx = nx > 0 ? p.x1() + 1 : nx < 0 ? p.x0() : mx;
		double fz = nz > 0 ? p.z1() + 1 : nz < 0 ? p.z0() : mz;
		double fundo = nx != 0 ? p.x1() - p.x0() + 1 : p.z1() - p.z0() + 1;
		double y = p.piso();
		double camX;
		double camZ;
		double alvoX = mx;
		double alvoZ = mz;
		double alvoY = y + 1.5;
		switch (vista) {
			case "fora" -> {
				camX = fx + nx * distancia;
				camZ = fz + nz * distancia;
				alvoX = fx;
				alvoZ = fz;
			}
			case "dentro" -> {
				// a 2 blocos da fachada para dentro (DIST a mais), olhando o fundo: o balcão e o cofre, o fosso e o elevador, o corredor
				double d = Math.min(fundo - 2, 2 + distancia);
				camX = fx - nx * d;
				camZ = fz - nz * d;
				alvoX = camX - nx * 20;
				alvoZ = camZ - nz * 20;
			}
			case "fundo" -> {
				double bx = nx < 0 ? p.x1() + 1 : nx > 0 ? p.x0() : mx;
				double bz = nz < 0 ? p.z1() + 1 : nz > 0 ? p.z0() : mz;
				camX = bx - nx * distancia;
				camZ = bz - nz * distancia;
				alvoX = bx;
				alvoZ = bz;
			}
			case "cima" -> {
				camX = mx;
				camZ = mz;
			}
			default -> {
				// a quina da frente (a da esquerda de quem olha a fachada), olhando o meio
				double tx = -nz;
				double tz = nx;
				double meiaFachada = (nx != 0 ? p.z1() - p.z0() + 1 : p.x1() - p.x0() + 1) / 2.0;
				camX = fx + tx * (meiaFachada + distancia * 0.7) + nx * distancia;
				camZ = fz + tz * (meiaFachada + distancia * 0.7) + nz * distancia;
			}
		}
		double camY = y + altura;
		double horizontal = Math.hypot(alvoX - camX, alvoZ - camZ);
		boolean cima = vista.equals("cima");
		float pitch = cima ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = cima ? 0 : (float) Math.toDegrees(Math.atan2(-(alvoX - camX), alvoZ - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] %s %d: o lote (%d, %d)-(%d, %d), de frente para o %s, %d andar(es), estado %.2f; %.0f blocos daqui",
				tipo.name().toLowerCase(Locale.ROOT), indice, p.x0(), p.z0(), p.x1(), p.z1(), p.frente().name().toLowerCase(Locale.ROOT), p.andares(),
				p.estado(), Math.hypot(mx - px, mz - pz));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> total = new TreeMap<>();
		for (Povoado c : cidades(rodovias, centro.getX(), centro.getZ(), raio)) {
			Planta planta = planta(rodovias, c);
			String qual = c.tipo() == Povoados.Tipo.METROPOLE ? "metropoles" : "vilas";
			total.merge(qual, 1, Integer::sum);
			Map<String, Integer> daCidade = new TreeMap<>();
			List<Map<String, Object>> oficinas = new ArrayList<>();
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BANCO && p.tipo() != Predio.Tipo.OFICINA && p.tipo() != Predio.Tipo.FEIRA) {
					continue;
				}
				String t = p.tipo().name().toLowerCase(Locale.ROOT);
				daCidade.merge(t, 1, Integer::sum);
				total.merge(t + "_" + qual, 1, Integer::sum);
				if (p.tipo() == Predio.Tipo.OFICINA) {
					List<Carro> dentro = NaOficina.doPredio(p, () -> rodovias.volume(p, planta.explosoes()));
					List<Carro> naFrente = NaFrente.doPredio(rodovias, p);
					total.merge("carros_nas_oficinas", dentro.size(), Integer::sum);
					total.merge("carros_no_meio_fio_das_oficinas", naFrente.size(), Integer::sum);
					Map<String, Object> o = new LinkedHashMap<>();
					o.put("lote", List.of(p.x0(), p.z0(), p.x1(), p.z1()));
					o.put("dentro", dentro.size());
					o.put("meio_fio", naFrente.size());
					oficinas.add(o);
				}
			}
			if (daCidade.isEmpty()) {
				continue;
			}
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("cidade", qual);
			m.put("centro", List.of(c.x(), c.z()));
			m.put("raio", c.raio());
			m.put("comercio", daCidade);
			m.put("oficinas", oficinas);
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("total", total);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("comercio_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] comercio contar '%s' (raio %d): %s; %.1f s", nome, raio, total, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
