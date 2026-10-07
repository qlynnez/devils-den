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

import com.devilsden.ruinas.cidade.PlantaDaEstacao;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Terminais;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * O terminal de carga e as estações (M4A1b), debaixo de {@code /dd ferrovia}:
 * <pre>
 * /dd ferrovia ir TIPO INDICE VISTA DIST ALT   (IrNaFerrovia) com TIPO galpao (o meio de um armazém), terminal (a testa, na
 *                                              frente dos para-choques), conteineres (o meio de uma pilha), portico, estacao (a
 *                                              de testa: o prédio ou o largo) e parada (a plataforma da parada ao lado)
 * /dd ferrovia carga RAIO NOME                 a contagem por lugar a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                              saida/NOME/ferrovia_carga.json: para cada metrópole com terminal, os galpões (G),
 *                                              a cota, os trens e os maquinários (a regra do dono), o pórtico, os lotes por tipo,
 *                                              as pilhas, as docas, as ruas e a rua da cidade, e o que o mod Carros pôs
 *                                              ("postos": os trens e as máquinas por cena, os veículos, se conferem com a
 *                                              planta); desde a terraplenagem (07/10/2026), por que cada fila parou
 *                                              ("fins_das_filas": cota, reta, desnivel, nao_aberto), o nível do núcleo e as
 *                                              medidas do chão cru da planta; para cada estação, o tipo, as plataformas e a
 *                                              rua; e os totais (com os terminais sem galpão e os fins das filas)
 * </pre>
 * A VISTA dos lugares do terminal é em volta do rumo da frente do lote (o armazém olha para a rua de carga; a estação, para a
 * vila): ao_longo (de trás da frente), contra, lado, outro_lado, diagonal e cima.
 */
final class CargaNaFerrovia {
	static final List<String> TIPOS = List.of("galpao", "terminal", "conteineres", "portico", "estacao", "parada");

	/** Um lugar do terminal ou da estação: o meio, a altura, o rumo da frente (vetor) e a distância até quem chamou. */
	private record Alvo(double x, double y, double z, double dx, double dz, String descricao, double distancia) {
	}

	private CargaNaFerrovia() {
	}

	/** O vetor (x, z) da frente do prédio. */
	private static double[] frente(Predio p) {
		return switch (p.frente()) {
			case NORTE -> new double[] {0, -1};
			case SUL -> new double[] {0, 1};
			case LESTE -> new double[] {1, 0};
			case OESTE -> new double[] {-1, 0};
		};
	}

	private static Alvo doPredio(Predio p, String descricao, int px, int pz) {
		double x = (p.x0() + p.x1() + 1) / 2.0;
		double z = (p.z0() + p.z1() + 1) / 2.0;
		double[] f = frente(p);
		return new Alvo(x, p.piso() + 1, z, f[0], f[1], descricao, Math.hypot(x - px, z - pz));
	}

	/** Os lugares do TIPO a até 'raio' de (px, pz), do mais perto ao mais longe. */
	private static List<Alvo> alvos(Rodovias r, String tipo, int px, int pz, int raio) {
		List<Alvo> saida = new ArrayList<>();
		if (tipo.equals("estacao") || tipo.equals("parada")) {
			for (PlantaDaEstacao e : r.estacoesPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				boolean parada = e.estacao().tipo() == Estacoes.Tipo.PARADA;
				if (parada != tipo.equals("parada")) {
					continue;
				}
				for (Predio p : e.predios()) {
					if (parada ? p.tipo() == Predio.Tipo.PLATAFORMA : p.tipo() != Predio.Tipo.PLATAFORMA) {
						saida.add(doPredio(p, (parada ? "parada" : "estação") + " da vila " + e.estacao().vila().x() + "," + e.estacao().vila().z(), px, pz));
						break;
					}
				}
			}
		} else {
			for (PlantaDoTerminal t : r.terminaisPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				String da = " do terminal de " + t.terminal().metropole().x() + "," + t.terminal().metropole().z();
				switch (tipo) {
					case "galpao" -> t.predios().stream().filter(p -> p.tipo() == Predio.Tipo.ARMAZEM).forEach(p -> saida.add(doPredio(p, "armazém" + da, px, pz)));
					case "portico" -> {
						if (t.portico() != null) {
							saida.add(doPredio(t.portico(), "pórtico" + da, px, pz));
						}
					}
					case "conteineres" -> {
						for (PlantaDoTerminal.Pilha p : t.pilhas()) {
							double x = (p.x0() + p.x1() + 1) / 2.0;
							double z = (p.z0() + p.z1() + 1) / 2.0;
							double[] f = frente(p.lote());
							saida.add(new Alvo(x, p.base(), z, f[0], f[1], "pilha de " + p.cores().length + da, Math.hypot(x - px, z - pz)));
						}
					}
					default -> {
						Terminais.Terminal tt = t.terminal();
						int[] testa = tt.bloco((Terminais.TESTA_DE + Terminais.TESTA_ATE) / 2, (tt.testaDe() + tt.testaAte()) / 2);
						saida.add(new Alvo(testa[0] + 0.5, tt.altura() + 1, testa[1] + 0.5, -tt.ux(), -tt.uz(), "testa" + da,
								Math.hypot(testa[0] - px, testa[1] - pz)));
					}
				}
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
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
		mirar(ctx, jogador, rodovias, a.x(), a.y(), a.z(), a.dx(), a.dz(), vista);
		String texto = String.format(Locale.ROOT, "[dd] ferrovia (%s) %d: %s, em (%.1f, %.1f, %.1f), %.0f blocos daqui", tipo, indice, a.descricao(), a.x(),
				a.y(), a.z(), a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A câmera (o voo e o teleporte do jogador) a DIST blocos do alvo (x, y, z), ALT acima dele, na VISTA em volta da frente
	 * (dx, dz) dele: ao_longo (de trás), contra, lado, outro_lado, diagonal e cima. Também a dos trens (TrensNaFerrovia).
	 */
	static void mirar(CommandContext<CommandSourceStack> ctx, ServerPlayer jogador, Rodovias rodovias, double x, double y, double z, double dx,
			double dz, String vista) {
		double nx = -dz;
		double nz = dx;
		double[] para = switch (vista) {
			case "contra" -> new double[] {-dx, -dz};
			case "lado" -> new double[] {nx, nz};
			case "outro_lado" -> new double[] {-nx, -nz};
			case "diagonal" -> new double[] {(dx + nx) / Math.sqrt(2), (dz + nz) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {dx, dz};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double camX = x + para[0] * distancia;
		double camZ = z + para[1] * distancia;
		double camY = y + IntegerArgumentType.getInteger(ctx, "altura");
		camY = Math.max(camY, rodovias.greide().chaoEm((int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		double horizontal = Math.hypot(x - camX, z - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - y, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? (float) Math.toDegrees(Math.atan2(-dx, dz)) : (float) Math.toDegrees(Math.atan2(-(x - camX), z - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
	}

	static int carga(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int px = centro.getX();
		int pz = centro.getZ();
		long inicio = System.nanoTime();
		String custoAntes = rodovias.custo();
		List<Map<String, Object>> lugares = new ArrayList<>();
		int g = 0;
		int trens = 0;
		int maquinas = 0;
		int porticos = 0;
		int trensPostos = 0;
		int maquinasPostas = 0;
		int veiculos = 0;
		boolean conferem = true;
		Map<String, Integer> cenas = new TreeMap<>();
		Map<String, Integer> finsDasFilas = new TreeMap<>();
		int semGalpao = 0;
		int semFrente = 0;
		for (PlantaDoTerminal t : rodovias.terminaisPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Map<String, Object> lugar = new LinkedHashMap<>();
			lugar.put("metropole", List.of(t.terminal().metropole().x(), t.terminal().metropole().z()));
			lugar.put("rumo_do_patio", t.terminal().patio().rumo());
			lugar.put("lados", t.terminal().lados().size());
			lugar.put("cota", t.terminal().cota());
			lugar.put("galpoes", t.galpoes());
			lugar.put("trens", t.trens());
			lugar.put("maquinarios", t.maquinas());
			lugar.put("portico", t.portico() != null);
			lugar.put("maquinarios_soltos", t.maquinasSoltas());
			Map<String, Integer> tipos = new TreeMap<>();
			t.predios().forEach(p -> tipos.merge(p.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum));
			lugar.put("lotes", tipos);
			lugar.put("pilhas", t.pilhas().size());
			lugar.put("conteineres", t.pilhas().stream().mapToInt(p -> p.cores().length).sum());
			lugar.put("docas", t.docas().size());
			lugar.put("vias_livres", t.vias().size());
			lugar.put("ruas", t.ruas().size());
			lugar.put("rua_da_cidade", rodovias.acessoDoTerminal(t.terminal().metropole()) != null);
			lugar.put("altura", t.piso());
			// a terraplenagem (07/10/2026): por que cada fila parou, o nível do núcleo e quantas medidas do chão cru a planta fez
			List<String> fins = new ArrayList<>();
			for (int i = 0; i < t.terminal().lados().size(); i++) {
				String fim = t.fim(i).name().toLowerCase(Locale.ROOT);
				fins.add(fim);
				finsDasFilas.merge(fim, 1, Integer::sum);
			}
			lugar.put("fins_das_filas", fins);
			// a revisão de 07/10/2026: a frente (a testa e a rua J→K) só com a rua da cidade e fora do pontilhão; sem ela, as filas
			// recuam (o s do primeiro lote de cada lado; null se nenhum)
			lugar.put("frente", t.frente());
			List<Integer> inicios = new ArrayList<>();
			for (int i = 0; i < t.terminal().lados().size(); i++) {
				inicios.add(t.inicio(i) == Integer.MIN_VALUE ? null : t.inicio(i));
			}
			lugar.put("inicios_das_filas", inicios);
			semFrente += t.frente() ? 0 : 1;
			lugar.put("nivel_da_terraplenagem", t.nivel());
			lugar.put("medidas_do_chao", t.medidasDoChao());
			semGalpao += t.galpoes() == 0 ? 1 : 0;
			// o que o mod Carros pôs no lugar (M4A1b, parte 2): os trens e as máquinas, por cena (TrensNaFerrovia)
			TrensNaFerrovia.Contagem postos = TrensNaFerrovia.contagem(rodovias, t);
			lugar.put("postos", postos.json());
			lugares.add(lugar);
			g += t.galpoes();
			trens += t.trens();
			maquinas += t.maquinas();
			porticos += t.portico() != null ? 1 : 0;
			trensPostos += postos.trens();
			maquinasPostas += postos.maquinas();
			conferem &= postos.conferem();
			veiculos += postos.veiculos();
			postos.cenas().forEach((k, v) -> cenas.merge(k, v, Integer::sum));
		}
		List<Map<String, Object>> estacoes = new ArrayList<>();
		Map<String, Integer> porTipo = new TreeMap<>();
		for (PlantaDaEstacao e : rodovias.estacoesPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Map<String, Object> est = new LinkedHashMap<>();
			est.put("vila", List.of(e.estacao().vila().x(), e.estacao().vila().z()));
			est.put("tipo", e.estacao().tipo().name().toLowerCase(Locale.ROOT));
			Map<String, Integer> tipos = new TreeMap<>();
			e.predios().forEach(p -> tipos.merge(p.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum));
			est.put("lotes", tipos);
			est.put("ruas", e.ruas().size());
			est.put("altura", e.altura());
			estacoes.add(est);
			porTipo.merge(e.estacao().tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		Map<String, Object> totais = new LinkedHashMap<>();
		totais.put("terminais", lugares.size());
		totais.put("terminais_sem_galpao", semGalpao);
		totais.put("terminais_sem_frente", semFrente);
		totais.put("fins_das_filas", finsDasFilas);
		totais.put("galpoes", g);
		totais.put("trens", trens);
		totais.put("maquinarios", maquinas);
		totais.put("porticos", porticos);
		totais.put("trens_por_galpao", g == 0 ? 0 : Math.round(1000.0 * trens / g) / 1000.0);
		totais.put("maquinarios_por_galpao", g == 0 ? 0 : Math.round(1000.0 * maquinas / g) / 1000.0);
		totais.put("estacoes", porTipo);
		totais.put("trens_postos", trensPostos);
		totais.put("maquinas_postas", maquinasPostas);
		totais.put("veiculos_da_ferrovia", veiculos);
		totais.put("cenas", cenas);
		totais.put("postos_conferem_com_a_planta", conferem);
		json.put("totais", totais);
		json.put("terminais", lugares);
		json.put("estacoes", estacoes);
		json.put("custo_antes", custoAntes);
		json.put("custo_depois", rodovias.custo());
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("ferrovia_carga.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] ferrovia carga '%s' (raio %d): %d terminais, %d galpões, %d trens, %d maquinários (%d pórticos); "
				+ "postos %d trens e %d máquinas (%s), %d veículos; estações %s; %.1f s", nome, raio, lugares.size(), g, trens, maquinas, porticos,
				trensPostos, maquinasPostas, conferem ? "conferem" : "NÃO conferem", veiculos, porTipo, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
