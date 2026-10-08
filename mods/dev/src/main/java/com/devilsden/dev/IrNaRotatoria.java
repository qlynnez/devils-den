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
import com.devilsden.carros.NaRotatoria;
import com.devilsden.ruinas.cidade.Monumentos;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Rotatoria.Centro;
import com.devilsden.ruinas.cidade.Rotatoria.Objeto;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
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
 * A câmera e a contagem das rotatórias do centro das metrópoles (07/10/2026), debaixo de {@code /dd metropole}:
 * <pre>
 * /dd metropole ir TIPO INDICE VISTA DIST ALT   a câmera a DIST blocos do lugar (o INDICE-ésimo mais perto do TIPO), ALT blocos
 *                                               acima do chão dele, olhando para ele
 * /dd metropole contar RAIO NOME                a contagem das rotatórias a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                               saida/NOME/rotatoria_contagem.json: o centro de cada uma (o tipo, o estrago, a
 *                                               frente), a ilha, os objetos, as placas, as faixas, os carros e o acesso do metrô
 * </pre>
 * TIPO: rotatoria (o centro da ilha, qualquer), fonte (só a fonte), monumento (qualquer monumento), obelisco, coluna, equestre,
 * relogio, escultura, boca (a entrada de uma avenida, na linha de dê a preferência), placa (a placa de dê a preferência),
 * faixa (a faixa de pedestre da boca), canto (o canteiro de um canto da praça), poste (um poste da calçada de fora),
 * poste_do_canto (o de um canto), poste_inteiro, poste_toco, poste_caido, poste_torto e poste_sumido (os da calçada e os dos
 * cantos, pelo estado: as juntas em toda parte, 07/10/2026, para as fotos do cotovelo, da luminária pendurada, do toco com as
 * lascas e do caído no chão), arvore (uma árvore da ilha), carro (um carro do anel), batido (o que bateu na ilha) e acesso (o
 * topo da escada do metrô da praça).
 * VISTA, pelo raio da rotatória que passa no lugar: fora (de fora, olhando para o centro), dentro (do lado do centro, olhando
 * para fora), lado (ao longo do anel), diagonal (de fora, a 45 graus) e cima. Procura nas metrópoles a até 9 km e, se não
 * acha, a até 20 km (faz as plantas que faltam: segundos cada). Como o ir do metrô: o voo e o teleporte do jogador.
 */
final class IrNaRotatoria {
	/** Um lugar da rotatória: a planta, o ponto, a altura do chão, o que é e a distância até quem chamou. */
	private record Lugar(PlantaDaMetropole planta, double x, double z, double y, String descricao, double distancia) {
	}

	private static final List<String> TIPOS = List.of("rotatoria", "fonte", "monumento", "obelisco", "coluna", "equestre", "relogio", "escultura",
			"boca", "placa", "faixa", "canto", "poste", "poste_do_canto", "poste_inteiro", "poste_toco", "poste_caido", "poste_torto", "poste_sumido",
			"arvore", "carro", "batido", "acesso");

	private IrNaRotatoria() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("metropole")
				.then(Commands.literal("ir")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 400))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 300))
																.executes(IrNaRotatoria::ir)))))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNaRotatoria::contar))))));
	}

	/** As metrópoles a até 'raio' de (px, pz), pelas células (não gera terreno, mas faz as plantas). */
	private static List<PlantaDaMetropole> metropoles(Rodovias rodovias, int px, int pz, int raio) {
		List<PlantaDaMetropole> lista = new ArrayList<>();
		Povoados povoados = rodovias.povoados();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = povoados.metropoleDaCelula(cx, cz);
				if (m != null && m.distancia(px, pz) <= raio + m.raio()) {
					lista.add(rodovias.plantaDaMetropole(m));
				}
			}
		}
		return lista;
	}

	/** O chão da coluna pela conta da rotatória (o topo do plano), ou o chão aplainado. */
	private static double chao(Rotatoria r, PlantaDaMetropole p, int x, int z) {
		Rotatoria.Coluna c = r.coluna(x, z);
		return c != null ? c.topo() : p.chaoDaPlanta(x, z) + 1;
	}

	private static List<Lugar> lugares(Rodovias rodovias, String tipo, int px, int pz, int raio) {
		List<Lugar> saida = new ArrayList<>();
		for (PlantaDaMetropole p : metropoles(rodovias, px, pz, raio)) {
			Rotatoria r = p.rotatoria();
			if (r == null) {
				continue;
			}
			List<double[]> pontos = new ArrayList<>();
			List<String> nomes = new ArrayList<>();
			Centro centro = r.tipoDoCentro();
			String doCentro = centro.name().toLowerCase(Locale.ROOT) + " (estrago " + Monumentos.estrago(r.centro().estado()) + ")";
			switch (tipo) {
				case "rotatoria", "fonte", "monumento", "obelisco", "coluna", "equestre", "relogio", "escultura" -> {
					boolean serve = switch (tipo) {
						case "rotatoria" -> true;
						case "monumento" -> centro != Centro.FONTE;
						default -> centro.name().equalsIgnoreCase(tipo);
					};
					if (serve) {
						pontos.add(new double[] {r.cx() + 0.5, r.cz() + 0.5, r.centro().piso()});
						nomes.add(doCentro);
					}
				}
				case "boca" -> {
					for (int k = 0; k < 4; k++) {
						int[] b = r.noBraco(k, r.pista() + 1, -4);
						pontos.add(new double[] {b[0] + 0.5, b[1] + 0.5, chao(r, p, b[0], b[1])});
						nomes.add("boca " + k);
					}
				}
				case "placa", "faixa" -> {
					Sinalizacao s = rodovias.sinalizacao(p.metropole());
					for (Sinalizacao.Objeto o : s.objetos()) {
						boolean serve = tipo.equals("placa") ? o.tipo() == Sinalizacao.Tipo.PREFERENCIA
								: o.tipo() == Sinalizacao.Tipo.FAIXA && o.estado().startsWith("rotatória");
						if (serve) {
							pontos.add(new double[] {o.x() + 0.5, o.z() + 0.5, o.y()});
							nomes.add(o.tipo().name().toLowerCase(Locale.ROOT) + " " + o.estado());
						}
					}
				}
				case "canto", "poste", "arvore", "poste_do_canto" -> {
					String procurado = tipo.equals("canto") ? "canteiro" : tipo;
					for (Objeto o : r.objetos()) {
						if (o.tipo().equals(procurado)) {
							pontos.add(new double[] {o.x() + 0.5, o.z() + 0.5, o.y()});
							nomes.add(o.tipo() + " " + o.estado());
						}
					}
				}
				case "poste_inteiro", "poste_toco", "poste_caido", "poste_torto", "poste_sumido" -> {
					// os postes pelo estado, os da calçada de fora e os dos cantos (as juntas em toda parte, 07/10/2026)
					String estado = tipo.substring("poste_".length());
					for (Objeto o : r.objetos()) {
						if (o.tipo().startsWith("poste") && o.estado().equals(estado)) {
							pontos.add(new double[] {o.x() + 0.5, o.z() + 0.5, o.y()});
							nomes.add(o.tipo() + " " + o.estado());
						}
					}
				}
				case "carro", "batido" -> {
					List<Carro> carros = NaRotatoria.daRotatoria(r, p.metropole().semente());
					for (int i = 0; i < carros.size(); i++) {
						Carro c = carros.get(i);
						double rho = Math.hypot(c.x() - (r.cx() + 0.5), c.z() - (r.cz() + 0.5));
						double fx = -Math.sin(Math.toRadians(c.rumo()));
						double fz = Math.cos(Math.toRadians(c.rumo()));
						boolean paraDentro = -(fx * (c.x() - (r.cx() + 0.5)) + fz * (c.z() - (r.cz() + 0.5))) / rho > 0.5;
						boolean batido = paraDentro && rho < r.ilha() + 4;
						if (tipo.equals("carro") || batido) {
							pontos.add(new double[] {c.x(), c.z(), c.chao()});
							nomes.add(c.tipo().name().toLowerCase(Locale.ROOT) + (batido ? " (bateu na ilha)" : ""));
						}
					}
				}
				default -> {
					PlantaDoMetro m = p.metro();
					if (m != null) {
						for (PlantaDoMetro.Acesso a : m.acessos()) {
							if (a.naPraca()) {
								pontos.add(new double[] {(a.x0() + a.x1() + 1) / 2.0, (a.z0() + a.z1() + 1) / 2.0, a.topoDaEscada() + 1});
								nomes.add("acesso do metrô da praça");
							}
						}
					}
				}
			}
			for (int i = 0; i < pontos.size(); i++) {
				double[] q = pontos.get(i);
				saida.add(new Lugar(p, q[0], q[1], q[2], nomes.get(i), Math.hypot(q[0] - px, q[1] - pz)));
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		String tipo = StringArgumentType.getString(ctx, "tipo");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!TIPOS.contains(tipo)) {
			ctx.getSource().sendFailure(Component.literal("[dd] tipo desconhecido: " + tipo + " (" + String.join(", ", TIPOS) + ")"));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Lugar> achados = lugares(rodovias, tipo, px, pz, 9000);
		if (achados.size() <= indice) {
			achados = lugares(rodovias, tipo, px, pz, 20000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") nas rotatórias a até 20000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Lugar l = achados.get(indice);
		Rotatoria r = l.planta().rotatoria();
		// o raio da rotatória que passa no lugar (no centro, o rumo de quem chamou)
		double ox = l.x() - (r.cx() + 0.5);
		double oz = l.z() - (r.cz() + 0.5);
		double n = Math.hypot(ox, oz);
		if (n < 1) {
			ox = px - l.x();
			oz = pz - l.z();
			n = Math.hypot(ox, oz);
			if (n < 1) {
				ox = 1;
				oz = 0;
				n = 1;
			}
		}
		ox /= n;
		oz /= n;
		double[] para = switch (vista) {
			case "dentro" -> new double[] {-ox, -oz};
			case "lado" -> new double[] {oz, -ox};
			case "diagonal" -> new double[] {(ox + oz) / Math.sqrt(2), (oz - ox) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {ox, oz};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoY = l.y() + 1;
		double camX = l.x() + para[0] * distancia;
		double camZ = l.z() + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(l.x() - camX, l.z() - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? 0 : (float) Math.toDegrees(Math.atan2(-(l.x() - camX), l.z() - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] rotatória (%s) %d: %s; a metrópole em (%d, %d), a ilha de raio %d com %s; o lugar em (%.1f, %.1f, %.1f), "
				+ "%.0f blocos daqui", tipo, indice, l.descricao(), r.cx(), r.cz(), r.ilha(), r.tipoDoCentro().name().toLowerCase(Locale.ROOT), l.x(), l.y(),
				l.z(), l.distancia());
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
		for (PlantaDaMetropole p : metropoles(rodovias, centro.getX(), centro.getZ(), raio)) {
			Rotatoria r = p.rotatoria();
			Map<String, Object> c = new LinkedHashMap<>();
			c.put("centro", List.of(r.cx(), r.cz()));
			c.put("raio_da_metropole", p.metropole().raio());
			c.put("ilha", r.ilha());
			c.put("anel_ate", r.pista());
			c.put("calcada_ate", r.calcada());
			c.put("centro_tipo", r.tipoDoCentro().name().toLowerCase(Locale.ROOT));
			c.put("centro_estrago", Monumentos.estrago(r.centro().estado()));
			c.put("centro_frente", r.centro().frente().name().toLowerCase(Locale.ROOT));
			c.put("centro_piso", r.centro().piso());
			total.merge("centro_" + r.tipoDoCentro().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			Map<String, Integer> objetos = new TreeMap<>();
			for (Objeto o : r.objetos()) {
				objetos.merge(o.tipo() + "_" + o.estado(), 1, Integer::sum);
			}
			c.put("objetos", objetos);
			Map<String, Integer> sinais = new TreeMap<>();
			for (Sinalizacao.Objeto o : rodovias.sinalizacao(p.metropole()).objetos()) {
				if (o.tipo() == Sinalizacao.Tipo.PREFERENCIA) {
					sinais.merge("placa_" + o.estado(), 1, Integer::sum);
					total.merge("placas", 1, Integer::sum);
				} else if (o.tipo() == Sinalizacao.Tipo.FAIXA && o.estado().startsWith("rotatória")) {
					sinais.merge("faixa", 1, Integer::sum);
					total.merge("faixas", 1, Integer::sum);
				}
			}
			c.put("mobiliario", sinais);
			List<Carro> carros = NaRotatoria.daRotatoria(r, p.metropole().semente());
			c.put("carros", carros.size());
			total.merge("carros", carros.size(), Integer::sum);
			int acessos = 0;
			if (p.metro() != null) {
				for (PlantaDoMetro.Acesso a : p.metro().acessos()) {
					acessos += a.naPraca() ? 1 : 0;
				}
			}
			c.put("acessos_do_metro_na_praca", acessos);
			total.merge("acessos_do_metro_na_praca", acessos, Integer::sum);
			lista.add(c);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio", raio);
		json.put("rotatorias", lista.size());
		json.put("total", total);
		json.put("lista", lista);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("rotatoria_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] metropole contar '%s' (raio %d): %d rotatórias; %s; %.1f s", nome, raio, lista.size(), total,
				(System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
