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

import com.devilsden.carros.Avioes;
import com.devilsden.carros.NasPistasDeTerra;
import com.devilsden.carros.Trens;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Pistas;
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
 * A câmera e a contagem das PISTAS DE TERRA (M4A2g, 09/10/2026; proposta do agente):
 * <pre>
 * /dd pista ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima do chão dela
 * /dd pista contar RAIO NOME                a contagem das pistas a até RAIO blocos (as cidades, as sorteadas, as que acharam lugar, os
 *                                           motivos, as plantas, os aviões), pela conta (sem gerar terreno), em saida/NOME/pistas_contagem.json;
 *                                           nos chunks já carregados, o VÃO no mundo debaixo de cada apoio dos aviões de rodas
 * </pre>
 * CENA: pista (o meio dela: a VISTA pelo eixo, lado de través e frente da cabeceira), hangar (o hangarzinho, pela porta), aviao (qualquer
 * avião das pistas, pelo rumo dele), biruta, tambores (o estrado ou o primeiro tambor) e trilha (a junção na rodovia, olhando para a
 * porta); desde a integração do M4A2f e g (09/10/2026), os aviões por jeito, para as fotos: amarrado (o D0 do pátio, a aviação geral),
 * nariz_no_chao (o D1 de nariz no chão, fora do hangarzinho desabado) e capotado (o D2 de rodas para cima), e vazia (o meio da pista
 * sem avião nenhum, como a cena pista). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima. Procura a até 4.000
 * blocos e, se não acha, a até 16.000. Como o ir dos aviões (IrNoAviao): o voo e o teleporte do jogador.
 */
final class IrNaPista {
	private static final List<String> CENAS = List.of("pista", "hangar", "aviao", "biruta", "tambores", "trilha", "amarrado", "nariz_no_chao",
			"capotado", "vazia");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	/** O que a câmera olha: o ponto {x, y, z}, o rumo (a convenção do Carro: 0 sul, 90 oeste), a descrição e a distância a quem chamou. */
	private record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaPista() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
					.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
							.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("pista").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(IrNaPista::contar))))));
	}

	/** As pistas de terra a até 'raio' de (px, pz). */
	private static List<PlantaDaPista> pistas(Rodovias r, int px, int pz, int raio) {
		return r.pistas().perto(px - raio, pz - raio, px + raio, pz + raio, 0);
	}

	/** O rumo do Carro (0 sul, 90 oeste) do vetor (dx, dz). */
	private static float rumo(double dx, double dz) {
		return Trens.rumo(dx, dz);
	}

	/** O avião serve à cena (aviao: qualquer um; amarrado: o D0 do pátio; nariz_no_chao e capotado: o jeito)? */
	static boolean doJeito(Avioes.Aviao a, String cena) {
		return switch (cena) {
			case "amarrado" -> a.cena() == Avioes.Cena.AVIACAO_GERAL && a.grau() == 0;
			case "nariz_no_chao", "capotado" -> a.jeito().equals(cena);
			default -> true;
		};
	}

	/** As coisas da cena nas pistas a até 'raio', da mais perto à mais longe. */
	private static List<Achado> achar(Rodovias r, String cena, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDaPista p : pistas(r, px, pz, raio)) {
			Pistas.Sitio s = p.sitio();
			int h = p.altura();
			String daPista = String.format(Locale.ROOT, "a pista da %s (%d, %d): %d x %d, H %d", s.cidade().tipo(), s.cidade().x(), s.cidade().z(),
					s.comprimento(), 2 * s.meia() + 1, h);
			switch (cena) {
				case "pista" -> {
					double[] a = s.direcao(1, 0);
					saida.add(new Achado(new double[] {s.cx(), h + 1, s.cz()}, rumo(a[0], a[1]), daPista, 0));
				}
				case "vazia" -> {
					if (NasPistasDeTerra.daPista(p, r).avioes().isEmpty()) {
						double[] a = s.direcao(1, 0);
						saida.add(new Achado(new double[] {s.cx(), h + 1, s.cz()}, rumo(a[0], a[1]), daPista + ", sem avião", 0));
					}
				}
				case "hangar" -> {
					Predio q = p.hangar();
					float rumo = switch (q.frente()) {
						case NORTE -> 180;
						case SUL -> 0;
						case LESTE -> 270;
						case OESTE -> 90;
					};
					saida.add(new Achado(new double[] {(q.x0() + q.x1() + 1) / 2.0, h + 1, (q.z0() + q.z1() + 1) / 2.0}, rumo,
							daPista + ", o hangarzinho " + (p.desabado() ? "desabado" : "de pé"), 0));
				}
				case "aviao", "amarrado", "nariz_no_chao", "capotado" -> {
					Avioes.Plano plano = NasPistasDeTerra.daPista(p, r);
					for (Avioes.Aviao a : plano.avioes()) {
						if (!doJeito(a, cena)) {
							continue;
						}
						saida.add(new Achado(a.centro(), a.rumo(), String.format(Locale.ROOT, "%s; o avião %s, %s de %d, D%d%s, %s, %s, a ferrugem %d", daPista,
								a.cena(), a.familia(), a.toneis(), a.grau(), a.fogo() ? " com fogo" : "", a.jeito(), a.esquema(), a.ferrugem()), 0));
					}
				}
				case "biruta", "tambores" -> {
					for (PlantaDaPista.Objeto o : p.objetos()) {
						boolean serve = cena.equals("biruta") ? o.coisa() == PlantaDaPista.Coisa.BIRUTA
								: o.coisa() == PlantaDaPista.Coisa.ESTRADO || o.coisa() == PlantaDaPista.Coisa.TAMBOR;
						if (serve) {
							double[] a = s.direcao(1, 0);
							saida.add(new Achado(new double[] {o.x() + 0.5, h + 1, o.z() + 0.5}, rumo(a[0], a[1]),
									daPista + ", " + o.coisa() + " (o estado " + o.estado() + ")", 0));
							break;
						}
					}
				}
				default -> {
					double[] t = p.trilha();
					if (t != null) {
						saida.add(new Achado(new double[] {t[2], h + 1, t[3]}, rumo(t[0] - t[2], t[1] - t[3]),
								String.format(Locale.ROOT, "%s; a trilha de %.0f blocos", daPista, Math.hypot(t[2] - t[0], t[3] - t[1])), 0));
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
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = achar(rodovias, cena, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = achar(rodovias, cena, px, pz, 16000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + cena + ") nas pistas de terra a até 16000 blocos";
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
		String texto = String.format(Locale.ROOT, "[dd] pista de terra (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(),
				a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		Pistas pistas = rodovias.pistas().pistas();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		String custoAntes = rodovias.custo();
		// as cidades da área (os nós da rede: as vilas e as metrópoles)
		int vilas = 0;
		int metropoles = 0;
		int sorteadas = 0;
		int elegiveis = 0;
		int achadas = 0;
		for (Povoado c : rodovias.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.distancia(centro.getX(), centro.getZ()) > raio) {
				continue;
			}
			vilas += c.tipo() == Povoados.Tipo.VILA ? 1 : 0;
			metropoles += c.tipo() == Povoados.Tipo.METROPOLE ? 1 : 0;
			if (!pistas.sorteada(c)) {
				continue;
			}
			sorteadas++;
			if (!pistas.elegivel(c)) {
				continue;
			}
			elegiveis++;
			achadas += pistas.sitio(c) != null ? 1 : 0;
		}
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> porCena = new TreeMap<>();
		Map<String, Integer> porGrau = new TreeMap<>();
		Map<String, Integer> porJeito = new TreeMap<>();
		Map<String, Integer> porFamilia = new TreeMap<>();
		Map<String, Integer> recusas = new TreeMap<>();
		Map<String, Integer> objetos = new TreeMap<>();
		Map<String, Integer> pistasCom = new TreeMap<>();
		Map<String, Integer> ondeOsTambores = new TreeMap<>();
		List<Double> vaos = new ArrayList<>();
		int desabados = 0;
		int semTrilha = 0;
		int doOutroLado = 0;
		double ms = 0;
		for (PlantaDaPista p : pistas(rodovias, centro.getX(), centro.getZ(), raio)) {
			Pistas.Sitio s = p.sitio();
			Avioes.Plano plano = NasPistasDeTerra.daPista(p, rodovias);
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("cidade", Map.of("tipo", s.cidade().tipo().name(), "x", s.cidade().x(), "z", s.cidade().z(), "raio", s.cidade().raio()));
			m.put("meio", Map.of("x", Math.round(s.cx()), "z", Math.round(s.cz())));
			m.put("comprimento", s.comprimento());
			m.put("largura", 2 * s.meia() + 1);
			m.put("eixo_graus", Math.round(Math.toDegrees(s.angulo())));
			m.put("H", p.altura());
			m.put("folga", s.folga());
			m.put("medidas_do_chao", s.medidas());
			m.put("estado", Math.round(p.estado() * 100) / 100.0);
			m.put("hangar_desabado", p.desabado());
			m.put("hangar_do_outro_lado", s.hangarDoOutroLado());
			double[] t = p.trilha();
			m.put("trilha", t == null ? "nenhuma" : Math.round(Math.hypot(t[2] - t[0], t[3] - t[1])));
			desabados += p.desabado() ? 1 : 0;
			semTrilha += t == null ? 1 : 0;
			doOutroLado += s.hangarDoOutroLado() ? 1 : 0;
			Map<String, Integer> deste = new TreeMap<>();
			for (PlantaDaPista.Objeto o : p.objetos()) {
				deste.merge(o.coisa().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				objetos.merge(o.coisa().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			deste.keySet().forEach(k -> pistasCom.merge(k, 1, Integer::sum));
			m.put("objetos", deste);
			String tambores = p.tambores() == null ? "nenhum" : p.tambores().name().toLowerCase(Locale.ROOT);
			m.put("tambores", tambores);
			ondeOsTambores.merge(tambores, 1, Integer::sum);
			List<Map<String, Object>> avioes = new ArrayList<>();
			for (Avioes.Aviao a : plano.avioes()) {
				porCena.merge(a.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				porGrau.merge("D" + a.grau() + (a.fogo() ? "_fogo" : ""), 1, Integer::sum);
				porJeito.merge(a.jeito(), 1, Integer::sum);
				porFamilia.merge(a.familia() + "_" + a.toneis(), 1, Integer::sum);
				Map<String, Object> av = new LinkedHashMap<>();
				av.put("cena", a.cena().name().toLowerCase(Locale.ROOT));
				av.put("familia", a.familia());
				av.put("modelo", a.toneis());
				av.put("grau", a.grau());
				av.put("fogo", a.fogo());
				av.put("jeito", a.jeito());
				av.put("pintura", a.esquema());
				av.put("centro", Map.of("x", Math.round(a.centro()[0]), "y", Math.round(a.centro()[1]), "z", Math.round(a.centro()[2])));
				List<Double> vs = new ArrayList<>();
				for (double[] ap : a.apoios()) {
					double v = IrNoAviao.vaoNoMundo(level, ap);
					if (!Double.isNaN(v)) {
						vs.add(Math.round(v * 1000) / 1000.0);
						vaos.add(v);
					}
				}
				if (!vs.isEmpty()) {
					av.put("vao_no_mundo", vs);
				}
				avioes.add(av);
			}
			m.put("avioes", avioes);
			m.put("recusas", plano.recusas());
			m.put("ms", Math.round(plano.ms() * 10) / 10.0);
			plano.recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			ms += plano.ms();
			lista.add(m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("cidades", Map.of("vilas", vilas, "metropoles", metropoles, "sorteadas", sorteadas, "elegiveis", elegiveis, "com_pista", achadas));
		json.put("motivos_no_jogo", Pistas.motivos());
		json.put("pistas", lista.size());
		json.put("hangares_desabados", desabados);
		json.put("sem_trilha", semTrilha);
		json.put("hangares_do_outro_lado", doOutroLado);
		json.put("objetos", objetos);
		json.put("pistas_com", pistasCom);
		json.put("onde_os_tambores", ondeOsTambores);
		json.put("avioes_por_cena", porCena);
		json.put("avioes_por_grau", porGrau);
		json.put("avioes_por_jeito", porJeito);
		json.put("avioes_por_familia", porFamilia);
		vaos.sort(null);
		json.put("vao_no_mundo", vaos.isEmpty() ? Map.of("apoios", 0) : Map.of("apoios", vaos.size(), "menor", Math.round(vaos.get(0) * 1000) / 1000.0, "maior",
				Math.round(vaos.get(vaos.size() - 1) * 1000) / 1000.0, "mediana", Math.round(vaos.get(vaos.size() / 2) * 1000) / 1000.0));
		json.put("recusas", recusas);
		json.put("ms_por_pista", lista.isEmpty() ? 0 : Math.round(ms / lista.size() * 10) / 10.0);
		json.put("custo_do_chao_antes", custoAntes);
		json.put("custo_do_chao_depois", rodovias.custo());
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("pistas_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		int total = porCena.values().stream().mapToInt(Integer::intValue).sum();
		String texto = String.format(Locale.ROOT, "[dd] pista contar '%s' (raio %d): %d vilas e %d metrópoles, %d sorteadas, %d com pista; %d pistas, %d aviões"
				+ " %s; vão no mundo em %d apoios; %.1f s", nome, raio, vilas, metropoles, sorteadas, achadas, lista.size(), total, porCena, vaos.size(),
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
