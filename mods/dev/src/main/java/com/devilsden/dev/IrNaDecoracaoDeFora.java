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

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDaBase;
import com.devilsden.decoracao.InterioresDaIndustria;
import com.devilsden.decoracao.InterioresDoMetro;
import com.devilsden.decoracao.LixoNasRuas;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da frente 1F da decoração parte 3 (a decoração de fora, 18/10/2026; os comandos reservados no plano-onda1):
 * <pre>
 * /dd decoracao_fora ir base INDICE VISTA DIST ALT [AMBIENTE]   a câmera no móvel que define o INDICE-ésimo cômodo das bases mais perto (do
 *                                                               AMBIENTE, se dado: alojamento, paiol, garagem_militar...; no paiol, o armário
 *                                                               de armas aberto antes)
 * /dd decoracao_fora ir usinagem INDICE VISTA DIST ALT          no INDICE-ésimo torno das metalúrgicas mais perto
 * /dd decoracao_fora ir metro INDICE VISTA DIST ALT             no INDICE-ésimo miúdo do metrô (pela base 10 da 1R)
 * /dd decoracao_fora ir miudo INDICE VISTA DIST ALT [MOVEL]     no INDICE-ésimo miúdo de verdade das calçadas a até 160 blocos (o MOVEL:
 *                                                               latinha, garrafa_pet, jornal_no_chao, jornal_enrolado, revistas,
 *                                                               pilha_de_jornais, ou jornais_na_porta)
 * /dd decoracao_fora ir carrinho INDICE VISTA DIST ALT          no INDICE-ésimo carrinho de bebê das calçadas das cidades a até 16.000
 * /dd decoracao_fora contar RAIO                                a contagem a até RAIO (em saida/decoracao_fora/contagem.json)
 * </pre>
 * VISTA: frente, tras, lado, outro_lado, diagonal, diagonal_tras e cima, em volta da FRENTE do móvel (a câmera a DIST dele, ALT acima,
 * olhando para ele): "frente 3 1" é a vista do operador do torno, da porta do armário. As bases, as metalúrgicas e o metrô a até 4.000 e, se
 * não acha, a até 16.000. O chat e o log dizem o que achou.
 */
final class IrNaDecoracaoDeFora {
	private static final List<String> VISTAS = List.of("frente", "tras", "lado", "outro_lado", "diagonal", "diagonal_tras", "cima");
	private static final int[] DX = {0, 1, 0, -1};
	private static final int[] DZ = {-1, 0, 1, 0};
	/** A folga da caixa do metrô fora do círculo da cidade (as linhas vão até o raio − 32: o PlantaDoMetro). */
	static final int FOLGA_DO_METRO = 32;

	/** O que se acha: o móvel (o lugar e a frente), o texto e a distância ao jogador. */
	record Achado(Interiores.Movel m, String texto, double distancia) {
	}

	private interface Busca {
		List<Achado> achar(ServerLevel level, Rodovias rodovias, int px, int pz, int raio);
	}

	private IrNaDecoracaoDeFora() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		ir.then(Commands.literal("base").then(camera(c -> ir(c, (l, r, x, z, raio) -> naBase(r, x, z, raio, null), "base"),
				Commands.argument("ambiente", StringArgumentType.word()).executes(c -> ir(c, (l, r, x, z, raio) -> naBase(r, x, z, raio,
						StringArgumentType.getString(c, "ambiente")), "base (" + StringArgumentType.getString(c, "ambiente") + ")")))));
		ir.then(Commands.literal("usinagem").then(camera(c -> ir(c, IrNaDecoracaoDeFora::naUsinagem, "usinagem"), null)));
		ir.then(Commands.literal("metro").then(camera(c -> ir(c, IrNaDecoracaoDeFora::noMetro, "metrô"), null)));
		ir.then(Commands.literal("miudo").then(camera(c -> ir(c, (l, r, x, z, raio) -> miudos(r, x, z, null), "miúdo"),
				Commands.argument("movel", StringArgumentType.word()).executes(c -> ir(c, (l, r, x, z, raio) -> miudos(r, x, z,
						StringArgumentType.getString(c, "movel")), "miúdo (" + StringArgumentType.getString(c, "movel") + ")")))));
		ir.then(Commands.literal("carrinho").then(camera(c -> ir(c, IrNaDecoracaoDeFora::carrinhos, "carrinho de bebê"), null)));
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao_fora").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000)).executes(IrNaDecoracaoDeFora::contar)))));
	}

	private interface Comando {
		int executar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException;
	}

	private static RequiredArgumentBuilder<CommandSourceStack, Integer> camera(Comando c, RequiredArgumentBuilder<CommandSourceStack, String> extra) {
		RequiredArgumentBuilder<CommandSourceStack, Integer> alt = Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c::executar);
		if (extra != null) {
			alt.then(extra);
		}
		return Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista", StringArgumentType.word())
				.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(alt)));
	}

	private static List<Achado> ordenar(List<Achado> l, int px, int pz) {
		List<Achado> saida = new ArrayList<>();
		for (Achado a : l) {
			saida.add(new Achado(a.m(), a.texto(), Math.hypot(a.m().x() + 0.5 - px, a.m().z() + 0.5 - pz)));
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	/** O móvel que define o ambiente (a câmera olha para ele). */
	private static boolean define(Ambiente a, Interiores.Movel m, InterioresDaBase.Mobiliada mob) {
		return switch (a) {
			case ALOJAMENTO -> m.mobilia() == Mobilia.BELICHE;
			case PAIOL -> m.mobilia() == Mobilia.ARMARIO_DE_ARMAS;
			case GARAGEM_MILITAR, HANGAR_DO_CACA -> m.mobilia() == Mobilia.BANCADA_DE_FERRAMENTAS;
			case SALA_DE_RADIO -> m.mobilia() == Mobilia.MESA_DE_ESCRITORIO;
			case REFEITORIO -> m.mobilia() == Mobilia.MESA_DE_REFEITORIO;
			case TORRE_DA_BASE -> m.mobilia() == Mobilia.PAINEL_DE_CONTROLE || m.mobilia() == Mobilia.CADEIRA_DE_PLASTICO;
			default -> !m.mobilia().naParede();
		};
	}

	private static List<Achado> naBase(Rodovias rodovias, int px, int pz, int raio, String ambiente) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDaBase p : BasesDoMundo.de(rodovias).perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			InterioresDaBase.Mobiliada mob = InterioresDaBase.daBase(p);
			int i = 0;
			for (InterioresDaBase.ComodoDaBase c : mob.comodos()) {
				List<Interiores.Movel> dele = mob.moveis().subList(i, i + c.moveis());
				i += c.moveis();
				if (ambiente != null && !c.ambiente().name().equalsIgnoreCase(ambiente)) {
					continue;
				}
				Interiores.Movel alvo = null;
				for (Interiores.Movel m : dele) {
					if (define(c.ambiente(), m, mob) && (alvo == null || mob.aberto(m) && !mob.aberto(alvo))) {
						alvo = m;
					}
				}
				if (alvo == null && !dele.isEmpty()) {
					alvo = dele.get(0);
				}
				if (alvo == null) {
					continue;
				}
				int abertos = 0;
				for (Interiores.Movel m : dele) {
					abertos += mob.aberto(m) ? 1 : 0;
				}
				saida.add(new Achado(alvo, String.format(Locale.ROOT, "a base (%s) da metrópole (%d, %d): o %s (%s, %d células%s), %d móveis%s; olhando %s",
						p.sitio().porte().name().toLowerCase(Locale.ROOT), p.sitio().cidade().x(), p.sitio().cidade().z(), c.parte(), c.ambiente(), c.tamanho(),
						c.bombardeado() ? ", bombardeado" : "", c.moveis(), abertos > 0 ? ", " + abertos + " armário(s) de armas aberto(s)" : "", alvo.mobilia()), 0));
			}
		}
		return ordenar(saida, px, pz);
	}

	private static List<Achado> naUsinagem(ServerLevel level, Rodovias rodovias, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (PlantaDaIndustria p : IndustriasDoMundo.de(level).perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			for (PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
				if (InterioresDaIndustria.deQue(l.tipo()) != InterioresDaIndustria.DeQue.METALURGICA) {
					continue;
				}
				for (Interiores.Movel m : Mobiliar.daObra(l.colocada(), InterioresDaIndustria.DeQue.METALURGICA, l.estado())) {
					if (m.mobilia() == Mobilia.TORNO_MECANICO) {
						saida.add(new Achado(m, String.format(Locale.ROOT, "o torno (a variante %d) da usinagem da metalúrgica de %s", m.variante(), l.descricao()), 0));
					}
				}
			}
		}
		return ordenar(saida, px, pz);
	}

	/**
	 * Os miúdos do metrô (a base 10 da 1R) das metrópoles a até 'raio', do mais perto para o mais longe. O conserto da onda 1 (25/10/2026): a
	 * busca pegava só os miúdos a até 512 blocos de QUEM CHAMOU (a caixa em volta do jogador, e não a do metrô); o d3-fora (18/10/2026) chamou
	 * longe das metrópoles (depois da usinagem) e o contar no ponto de nascer, e achou "o metrô {}" com o metrô de pé e mobiliado. Agora a caixa
	 * é a da cidade inteira (o círculo dela e a folga dos túneis), e as metrópoles vêm pelas células (IrNaCidade.metropolesNoRaio): o
	 * ConsertoDaOnda1Test mede os miúdos do metrô da metrópole (-2720, -4573).
	 */
	static List<Achado> noMetro(ServerLevel level, Rodovias rodovias, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		// as metrópoles pelas células em volta (o metropolesPerto do Rodovias só vê as 9 do meio da caixa: IrNaCidade.metropolesNoRaio)
		for (Povoado c : IrNaCidade.metropolesNoRaio(rodovias, px, pz, raio, com.devilsden.ruinas.cidade.PlantaDoMetro.RAIO_MINIMO)) {
			PlantaDaMetropole planta = rodovias.plantaDaMetropole(c);
			if (planta.metro() == null) {
				continue;
			}
			int[] r = {c.x() - c.raio() - FOLGA_DO_METRO, c.z() - c.raio() - FOLGA_DO_METRO, c.x() + c.raio() + FOLGA_DO_METRO, c.z() + c.raio() + FOLGA_DO_METRO};
			for (Interiores.Movel m : InterioresDoMetro.doMetro(planta.metro(), r[0], r[1], r[2], r[3])) {
				saida.add(new Achado(m, "o " + m.mobilia() + " (a variante " + m.variante() + ") do metrô", 0));
			}
		}
		return ordenar(saida, px, pz);
	}

	/** O y do miúdo da calçada (o topo da conta, como o Mobiliar). */
	private static int topo(Rodovias rodovias, LixoNasRuas.Lixo l) {
		return (int) Math.floor(LixoNasRuas.topoDaColuna(rodovias, l));
	}

	private static List<Achado> miudos(Rodovias rodovias, int px, int pz, String movel) {
		List<Achado> saida = new ArrayList<>();
		for (int cx = (px - 160) >> 4; cx <= (px + 160) >> 4; cx++) {
			for (int cz = (pz - 160) >> 4; cz <= (pz + 160) >> 4; cz++) {
				int x0 = cx << 4;
				int z0 = cz << 4;
				List<Povoados.Trecho> trechos = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
				List<LixoNasRuas.Lixo> l = new ArrayList<>(LixoNasRuas.doChunk(trechos, x0, z0));
				l.addAll(LixoNasRuas.focosDoChunk(rodovias, trechos, x0, z0));
				for (LixoNasRuas.Lixo f : l) {
					boolean meu = f.mobilia().variantes() > 1 || f.mobilia() == Mobilia.LATINHA;
					if (!meu || movel != null && !f.mobilia().name().equalsIgnoreCase(movel)) {
						continue;
					}
					int v = LixoNasRuas.variante(f.mobilia(), f.x(), f.z());
					saida.add(new Achado(new Interiores.Movel(f.x(), topo(rodovias, f), f.z(), f.mobilia(), f.rumo(), Mobilia.Estado.GASTO, false, v),
							"o " + f.mobilia() + " (a variante " + v + ") na calçada", 0));
				}
				if (movel == null || movel.equalsIgnoreCase("jornais_na_porta")) {
					for (LixoNasRuas.Lixo f : LixoNasRuas.jornaisNaPorta(rodovias, trechos, x0, z0)) {
						int v = LixoNasRuas.varianteDaPorta(f.x(), f.z());
						saida.add(new Achado(new Interiores.Movel(f.x(), topo(rodovias, f), f.z(), f.mobilia(), f.rumo(), Mobilia.Estado.GASTO, false, v),
								"os jornais na porta (" + (v + 1) + " rolos)", 0));
					}
				}
			}
		}
		return ordenar(saida, px, pz);
	}

	private static List<Achado> carrinhos(ServerLevel level, Rodovias rodovias, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		for (Povoado c : rodovias.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() != Povoados.Tipo.VILA && c.tipo() != Povoados.Tipo.METROPOLE || c.distancia(px, pz) > raio) {
				continue;
			}
			int r = c.raio() + 16;
			for (int x0 = Math.floorDiv(c.x() - r, 16) * 16; x0 <= c.x() + r; x0 += 16) {
				for (int z0 = Math.floorDiv(c.z() - r, 16) * 16; z0 <= c.z() + r; z0 += 16) {
					for (LixoNasRuas.Lixo f : LixoNasRuas.carrinhosDoChunk(rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0)) {
						int v = LixoNasRuas.variante(f.mobilia(), f.x(), f.z());
						saida.add(new Achado(new Interiores.Movel(f.x(), topo(rodovias, f), f.z(), f.mobilia(), f.rumo(), Mobilia.Estado.GASTO, false, v),
								String.format(Locale.ROOT, "o carrinho de bebê (a variante %d) na calçada da cidade (%d, %d)", v, c.x(), c.z()), 0));
					}
				}
			}
		}
		return ordenar(saida, px, pz);
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, Busca busca, String doQue) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Rodovias rodovias = Rodovias.de(level);
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<Achado> achados = busca.achar(level, rodovias, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = busca.achar(level, rodovias, px, pz, 16000);
		}
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		if (achados.size() <= indice) {
			String falha = "[dd] decoracao_fora: só há " + achados.size() + " (" + doQue + ") por perto";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = achados.get(indice);
		Interiores.Movel m = a.m();
		double[] cam = camera(m, vista, IntegerArgumentType.getInteger(ctx, "distancia"), IntegerArgumentType.getInteger(ctx, "altura"));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, cam[0], cam[1], cam[2], (float) cam[3], (float) cam[4]);
		String texto = String.format(Locale.ROOT, "[dd] decoracao_fora %s %d: %s; em (%d, %d, %d), %.0f blocos daqui", doQue, indice, a.texto(), m.x(), m.y(), m.z(),
				a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A câmera {x, y, z, yaw, pitch} a 'distancia' blocos do móvel na vista (a partir da frente dele), 'altura' acima do chão dele, olhando para
	 * ele (o ConsertoDaOnda1Test segue o roteiro por ela).
	 */
	static double[] camera(Interiores.Movel m, String vista, int distancia, int altura) {
		double[] f = {DX[m.rumo() & 3], DZ[m.rumo() & 3]};
		double[] d = {-f[1], f[0]};
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		double ax = m.x() + 0.5;
		double ay = m.y() + 0.5;
		double az = m.z() + 0.5;
		double camX = ax + para[0] * distancia;
		double camZ = az + para[1] * distancia;
		double camY = m.y() + altura;
		double horizontal = Math.hypot(ax - camX, az - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - ay, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? 0 : (float) Math.toDegrees(Math.atan2(-(ax - camX), az - camZ));
		return new double[] {camX, camY, camZ, yaw, pitch};
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int px = centro.getX();
		int pz = centro.getZ();
		long inicio = System.nanoTime();
		Map<String, Integer> comodos = new TreeMap<>();
		int bases = 0;
		int abertos = 0;
		for (PlantaDaBase p : BasesDoMundo.de(rodovias).perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			bases++;
			InterioresDaBase.Mobiliada mob = InterioresDaBase.daBase(p);
			for (InterioresDaBase.ComodoDaBase c : mob.comodos()) {
				comodos.merge(c.ambiente().name(), 1, Integer::sum);
			}
			abertos += mob.abertos().size();
		}
		Map<String, Integer> tornos = new TreeMap<>();
		for (Achado a : naUsinagem(level, rodovias, px, pz, raio)) {
			tornos.merge("v" + a.m().variante(), 1, Integer::sum);
		}
		Map<String, Integer> metro = new TreeMap<>();
		for (Achado a : noMetro(level, rodovias, px, pz, raio)) {
			metro.merge(a.m().mobilia().name(), 1, Integer::sum);
		}
		Map<String, Integer> miudos = new TreeMap<>();
		// a busca dos miúdos (miudos) anda até 160 blocos: o rótulo diz o raio de verdade (a revisão da 1F; antes dizia "a até 512")
		int raioDosMiudos = Math.min(raio, 160);
		for (Achado a : miudos(rodovias, px, pz, null)) {
			if (a.distancia() <= raioDosMiudos) {
				miudos.merge(a.m().mobilia().name() + ":v" + a.m().variante(), 1, Integer::sum);
			}
		}
		List<Achado> carrinhos = carrinhos(level, rodovias, px, pz, raio);
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("bases", bases);
		json.put("comodos_das_bases", comodos);
		json.put("armarios_de_armas_abertos", abertos);
		json.put("tornos_por_variante", tornos);
		json.put("metro", metro);
		json.put("miudos_a_ate_" + raioDosMiudos, miudos);
		json.put("carrinhos", carrinhos.size());
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve("decoracao_fora");
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao_fora contar (raio %d): %d bases %s, %d armários abertos; %d tornos; o metrô %s; %d carrinhos;"
				+ " os miúdos a até %d: %s; %.1f s", raio, bases, comodos, abertos, tornos.values().stream().mapToInt(Integer::intValue).sum(), metro,
				carrinhos.size(), raioDosMiudos, miudos, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
