package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.NoAeroporto;
import com.devilsden.carros.NoAeroporto.NoPatio;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Coisa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Cratera;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Superficie;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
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
 * A câmera e a contagem dos aeroportos (M4A1d), debaixo de {@code /dd aeroporto}:
 * <pre>
 * /dd aeroporto ir TIPO INDICE VISTA DIST ALT   a câmera a DIST blocos do lugar (o INDICE-ésimo mais perto do TIPO), ALT
 *                                               blocos acima do chão dele (H, o pavimento), olhando para ele
 * /dd aeroporto contar RAIO NOME                a contagem dos aeroportos a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                               saida/NOME/aeroporto_contagem.json: o sítio, as medidas, H e o desvio do chão
 *                                               cru até ele, os prédios, as crateras, a mobília, a superfície por tipo, os
 *                                               lugares de avião, os motivos dos candidatos recusados e o custo
 * </pre>
 * TIPO: pista (o meio da pista), cabeceira (os números), saida (a marca de espera), taxiway, patio, terminal, torre, hangar,
 * carga, bombeiros, tanques, estacionamento, portao, acesso (80 blocos fora da porta), cerca (o meio do fundo), cratera,
 * biruta, aproximacao (as luzes de aproximação), luz (de borda) e, desde o ajuste do M4A1 (07/10/2026), os veículos do pátio
 * (NoAeroporto, do mod Carros): equipamento (o primeiro veículo de cada grupo: a escada ou a fila), escada (o caminhão da
 * escada), escada_na_porta (a de frente para o eixo, com a plataforma na porta), fila (o primeiro da fila de bagagem), trator
 * e carreta. A contagem diz quantos veículos, por tipo e por cena. Desde as juntas em toda parte (07/10/2026): mastro (os
 * mastros de luz do pátio), mastro_inteiro (a coroa: as barras com as luminárias penduradas), mastro_toco (o toco com as
 * lascas), mastro_caido (o caído no chão, com a luminária caída na ponta), biruta_caida, aproximacao_quebrada e cerca_toco
 * (o poste partido da cerca, no trecho só com os tocos). Desde o M4A2e1 (08/10/2026): acidente (o meio do caminho do acidente de
 * avião da planta: o corredor, o sulco, a fuligem, o rombo da cerca, as luzes do caminho) e aviacao_geral (o lugar na frente de
 * cada hangarzinho). A contagem diz também o acidente de cada aeroporto e os lugares de avião por tipo.
 * VISTA, em volta do lugar, pela pista: ao_longo (de trás, ao longo da pista), contra (de frente), lado (do lado da cidade),
 * outro_lado, diagonal e cima. Procura nos aeroportos a até 4.000 blocos e, se não acha, a até 16.000. Como o ir da
 * ferrovia: o voo e o teleporte do jogador.
 */
final class IrNoAeroporto {
	/** Um lugar do aeroporto: a planta, o ponto, a altura, o que é e a distância até quem chamou. */
	private record Lugar(PlantaDoAeroporto planta, double x, double z, double y, String tipo, double distancia) {
	}

	private static final List<String> TIPOS = List.of("pista", "cabeceira", "saida", "taxiway", "patio", "terminal", "torre", "hangar", "carga",
			"bombeiros", "tanques", "estacionamento", "portao", "acesso", "cerca", "cratera", "biruta", "aproximacao", "luz", "equipamento", "escada",
			"escada_na_porta", "fila", "trator", "carreta", "mastro", "mastro_inteiro", "mastro_toco", "mastro_caido", "biruta_caida",
			"aproximacao_quebrada", "cerca_toco", "acidente", "aviacao_geral");

	private IrNoAeroporto() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aeroporto")
				.then(Commands.literal("ir")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 400))
														.then(Commands.argument("altura", IntegerArgumentType.integer(0, 300))
																.executes(IrNoAeroporto::ir)))))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNoAeroporto::contar))))));
	}

	/** Os lugares do TIPO nos aeroportos a até 'raio' de (px, pz), do mais perto ao mais longe. */
	private static List<Lugar> lugares(Rodovias rodovias, String tipo, int px, int pz, int raio) {
		List<Lugar> saida = new ArrayList<>();
		for (PlantaDoAeroporto p : rodovias.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			int h = p.altura();
			List<double[]> pontos = new ArrayList<>();
			switch (tipo) {
				case "pista" -> pontos.add(local(s, 0, 0, h));
				case "cabeceira" -> {
					pontos.add(local(s, -m.lp() / 2 + 52, 0, h));
					pontos.add(local(s, m.lp() / 2 - 52, 0, h));
				}
				case "saida" -> {
					for (int u : p.saidas()) {
						pontos.add(local(s, u, m.meia() + m.acostamento() + 15, h));
					}
				}
				case "taxiway" -> pontos.add(local(s, s.uT(), m.vTaxi(), h));
				case "patio" -> pontos.add(local(s, s.uT(), (m.vPatio0() + m.vTerminal0()) / 2, h));
				case "portao" -> pontos.add(local(s, s.uG(), m.vFrente(), h));
				case "cerca" -> pontos.add(local(s, 0, m.vFundo(), h));
				case "acesso" -> {
					double[] q = Povoados.pontoNaEstacao(p.acesso(), 80);
					pontos.add(new double[] {q[0], q[1], rodovias.greide().altura(p.acesso(), 80)});
				}
				case "cratera" -> {
					for (Cratera c : p.crateras()) {
						pontos.add(new double[] {c.x(), c.z(), h});
					}
				}
				case "terminal", "torre", "hangar", "carga", "bombeiros", "tanques", "estacionamento" -> {
					Tipo procurado = switch (tipo) {
						case "terminal" -> Tipo.TERMINAL;
						case "torre" -> Tipo.TORRE_DE_CONTROLE;
						case "hangar" -> Tipo.HANGAR;
						case "carga" -> Tipo.GALPAO;
						case "bombeiros" -> Tipo.BOMBEIROS;
						case "tanques" -> Tipo.TANQUES;
						default -> Tipo.ESTACIONAMENTO;
					};
					for (Predio q : p.predios()) {
						if (q.tipo() == procurado) {
							pontos.add(new double[] {(q.x0() + q.x1() + 1) / 2.0, (q.z0() + q.z1() + 1) / 2.0, h});
						}
					}
				}
				case "equipamento", "escada", "escada_na_porta", "fila", "trator", "carreta" -> {
					// os veículos do pátio (o ajuste do M4A1): o meio de cada um, na altura do chão dele
					java.util.Set<Integer> grupos = new java.util.HashSet<>();
					for (NoPatio v : NoAeroporto.doAeroporto(p)) {
						Carro c = v.carro();
						boolean serve = switch (tipo) {
							case "escada" -> c.tipo() == com.devilsden.carros.TipoDeCarro.ESCADA_DE_EMBARQUE;
							case "escada_na_porta" -> v.cena() == NoAeroporto.Cena.ESCADA_NA_PORTA;
							case "fila" -> v.cena() == NoAeroporto.Cena.FILA_DE_BAGAGEM && grupos.add(v.grupo());
							case "trator" -> c.tipo() == com.devilsden.carros.TipoDeCarro.TRATOR_DE_BAGAGEM;
							case "carreta" -> c.tipo() == com.devilsden.carros.TipoDeCarro.CARRETA_DE_BAGAGEM;
							default -> grupos.add(v.grupo());
						};
						if (serve) {
							pontos.add(new double[] {c.x(), c.z(), c.chao() - 1});
						}
					}
				}
				case "acidente" -> {
					// o meio do caminho do acidente (M4A2e1): dali se vê o corredor inteiro, do toque ao fim do campo de destroços
					for (PlantaDoAeroporto.Acidente a : p.acidentes()) {
						double meio = a.comprimento() / 2;
						pontos.add(new double[] {a.x() + a.dx() * meio, a.z() + a.dz() * meio, h});
					}
				}
				case "aviacao_geral" -> {
					for (PlantaDoAeroporto.Lugar l : p.lugaresDeAviao()) {
						if (l.onde() == PlantaDoAeroporto.Onde.AVIACAO_GERAL) {
							pontos.add(new double[] {l.x(), l.z(), h});
						}
					}
				}
				case "cerca_toco" -> {
					// o poste partido da cerca: pelo contorno (as juntas em toda parte, 07/10/2026)
					int[] c = s.cerca();
					for (int x = c[0]; x <= c[2]; x++) {
						for (int z = c[1]; z <= c[3]; z++) {
							boolean borda = x == c[0] || x == c[2] || z == c[1] || z == c[3];
							PlantaDoAeroporto.Cerca k = borda ? p.cerca(x, z) : null;
							if (k != null && k.toco()) {
								pontos.add(new double[] {x + 0.5, z + 0.5, h});
							}
						}
					}
				}
				default -> {
					for (Objeto o : p.objetos()) {
						boolean serve = switch (tipo) {
							case "biruta" -> o.coisa() == Coisa.BIRUTA;
							case "biruta_caida" -> o.coisa() == Coisa.BIRUTA && o.estado() == 3;
							case "aproximacao" -> o.coisa() == Coisa.APROXIMACAO;
							case "aproximacao_quebrada" -> o.coisa() == Coisa.APROXIMACAO && o.estado() == 1;
							case "mastro" -> o.coisa() == Coisa.MASTRO;
							case "mastro_inteiro" -> o.coisa() == Coisa.MASTRO && o.estado() == 0;
							case "mastro_toco" -> o.coisa() == Coisa.MASTRO && o.estado() == 1;
							case "mastro_caido" -> o.coisa() == Coisa.MASTRO && o.estado() == 2;
							default -> o.coisa() == Coisa.LUZ;
						};
						if (serve) {
							double y = o.fora() ? rodovias.greide().chaoEm(o.x(), o.z()) : h;
							pontos.add(new double[] {o.x() + 0.5, o.z() + 0.5, y});
						}
					}
				}
			}
			for (double[] q : pontos) {
				double d = Math.hypot(q[0] - px, q[1] - pz);
				if (d <= raio) {
					saida.add(new Lugar(p, q[0], q[1], q[2], tipo, d));
				}
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	/** O ponto (u, v) da planta no mundo, no meio do bloco: {x, z, y}. */
	private static double[] local(Sitio s, int u, int v, double y) {
		return new double[] {s.x(u, v) + 0.5, s.z(u, v) + 0.5, y};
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
		List<Lugar> achados = lugares(rodovias, tipo, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = lugares(rodovias, tipo, px, pz, 16000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") nos aeroportos a até 16000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Lugar l = achados.get(indice);
		Sitio s = l.planta().sitio();
		int[] du = s.noMundo(1, 0);
		int[] dv = s.noMundo(0, 1);
		double[] para = switch (vista) {
			case "contra" -> new double[] {du[0], du[1]};
			case "lado" -> new double[] {dv[0], dv[1]};
			case "outro_lado" -> new double[] {-dv[0], -dv[1]};
			case "diagonal" -> new double[] {(-du[0] + dv[0]) / Math.sqrt(2), (-du[1] + dv[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {-du[0], -du[1]};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoY = l.y() + 1;
		double camX = l.x() + para[0] * distancia;
		double camZ = l.z() + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		camY = Math.max(camY, rodovias.greide().chaoEm((int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		double horizontal = Math.hypot(l.x() - camX, l.z() - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? (float) Math.toDegrees(Math.atan2(-du[0], du[1]))
				: (float) Math.toDegrees(Math.atan2(-(l.x() - camX), l.z() - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] aeroporto (%s) %d: %s em (%d, %d), H %d, pista %d, números %02d/%02d; o lugar em (%.1f, %.1f, %.1f), %.0f blocos daqui",
				tipo, indice, s.classe(), s.cx(), s.cz(), l.planta().altura(), s.medidas().lp(), l.planta().numeros()[0], l.planta().numeros()[1], l.x(),
				l.y(), l.z(), l.distancia()) + (tipo.equals("acidente") ? descricao(l.planta()) : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** "; SAIDA_DE_PISTA (jato_medio): o caminho de 180 blocos, o corredor de 24, o fogo de raio 18": o acidente do aeroporto. */
	private static String descricao(PlantaDoAeroporto p) {
		StringBuilder texto = new StringBuilder();
		for (PlantaDoAeroporto.Acidente a : p.acidentes()) {
			texto.append(String.format(Locale.ROOT, "; %s (%s): o caminho de %.0f blocos, o corredor de %.0f, %s%s", a.tipo(), a.porte(), a.comprimento(),
					a.meiaLargura(), a.raioDoFogo() > 0 ? String.format(Locale.ROOT, "o fogo de raio %.0f", a.raioDoFogo()) : "sem fogo",
					a.cratera() >= 0 ? ", a partir da cratera " + a.cratera() : ""));
		}
		return texto.toString();
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		Rodovias rodovias = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int px = centro.getX();
		int pz = centro.getZ();
		long inicio = System.nanoTime();
		String custoAntes = rodovias.custo();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Integer> predios = new TreeMap<>();
		Map<String, Integer> objetos = new TreeMap<>();
		Map<String, Integer> doPatio = new TreeMap<>();
		Map<String, Integer> acidentes = new TreeMap<>();
		int crateras = 0;
		for (PlantaDoAeroporto p : rodovias.aeroportos().perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			Map<String, Object> a = new LinkedHashMap<>();
			a.put("classe", s.classe().name());
			a.put("centro", Map.of("x", s.cx(), "z", s.cz()));
			a.put("metropole", Map.of("x", s.metropole().x(), "z", s.metropole().z(), "raio", s.metropole().raio()));
			a.put("folga_ate_a_cidade", s.folga());
			a.put("rumo_da_cidade_ao_aeroporto", s.rumo());
			a.put("pista_em", s.emX() ? "x" : "z");
			a.put("candidatos_recusados", s.recusados());
			a.put("H", p.altura());
			a.put("estado", Math.round(p.estado() * 100) / 100.0);
			a.put("pista", Map.of("comprimento", m.lp(), "largura", 2 * m.meia() + 1, "numeros", String.format(Locale.ROOT, "%02d/%02d",
					p.numeros()[0], p.numeros()[1])));
			int[] t = p.taxiway();
			a.put("taxiway", Map.of("de", t[0], "ate", t[1], "inteira", t[2] == 1, "saidas", p.saidas().length));
			a.put("posicoes", p.posicoes().length);
			a.put("cerca", Map.of("comprimento", 2 * m.meiaU() + 1, "fundo", m.vFrente() - m.vFundo() + 1));
			a.put("acesso_blocos", Math.round(p.acesso().comprimento()));
			Map<String, Integer> deste = new TreeMap<>();
			for (Predio q : p.predios()) {
				deste.merge(q.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				predios.merge(q.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			a.put("predios", deste);
			a.put("explosoes", p.explosoes().size());
			Map<String, Integer> tiposDeCratera = new TreeMap<>();
			for (Cratera c : p.crateras()) {
				tiposDeCratera.merge(c.tipo() == 0 ? "fileira" : c.tipo() == 1 ? "avulsa" : "grande", 1, Integer::sum);
				crateras++;
			}
			a.put("crateras", tiposDeCratera);
			Map<String, Integer> mobilia = new TreeMap<>();
			for (Objeto o : p.objetos()) {
				String chave = o.coisa().name().toLowerCase(Locale.ROOT) + "_" + o.estado();
				mobilia.merge(chave, 1, Integer::sum);
				objetos.merge(chave, 1, Integer::sum);
			}
			a.put("mobilia", mobilia);
			// os veículos do pátio (o ajuste do M4A1: NoAeroporto), por tipo e por cena
			Map<String, Integer> veiculos = new TreeMap<>();
			for (NoPatio v : NoAeroporto.doAeroporto(p)) {
				veiculos.merge(v.carro().tipo().nome(), 1, Integer::sum);
				veiculos.merge("cena_" + v.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				veiculos.merge(v.carro().deRodas() ? "de_rodas" : "tombados", 1, Integer::sum);
				doPatio.merge(v.carro().tipo().nome(), 1, Integer::sum);
			}
			a.put("veiculos_do_patio", veiculos);
			a.put("lugares_de_aviao", p.lugaresDeAviao().size());
			// os aviões, a planta (M4A2e1): os lugares por tipo e o acidente
			Map<String, Integer> porOnde = new TreeMap<>();
			for (PlantaDoAeroporto.Lugar l : p.lugaresDeAviao()) {
				porOnde.merge(l.onde().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			a.put("lugares_de_aviao_por_tipo", porOnde);
			for (PlantaDoAeroporto.Acidente ac : p.acidentes()) {
				Map<String, Object> m2 = new LinkedHashMap<>();
				m2.put("tipo", ac.tipo().name().toLowerCase(Locale.ROOT));
				m2.put("porte", ac.porte());
				m2.put("toque", Map.of("x", Math.round(ac.x()), "z", Math.round(ac.z())));
				m2.put("comprimento", Math.round(ac.comprimento()));
				m2.put("meia_largura", ac.meiaLargura());
				m2.put("raio_do_fogo", Math.round(ac.raioDoFogo() * 10) / 10.0);
				m2.put("cratera", ac.cratera());
				a.put("acidente", m2);
				acidentes.merge(ac.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			// a superfície de cada coluna de dentro da cerca, pela conta
			Map<String, Integer> superficie = new TreeMap<>();
			int[] c = s.cerca();
			for (int x = c[0]; x <= c[2]; x++) {
				for (int z = c[1]; z <= c[3]; z++) {
					Superficie f = p.superficie(x, z);
					superficie.merge(f.base().name().toLowerCase(Locale.ROOT) + "_" + f.tinta().name().toLowerCase(Locale.ROOT)
							+ (f.rachado() ? "_rachado" : "") + (f.buraco() ? "_buraco" : "") + (f.fuligem() ? "_fuligem" : ""), 1, Integer::sum);
				}
			}
			a.put("superficie", superficie);
			// o chão cru do gerador até H, numa grade de 32 (o volume do aterro e do corte)
			List<Integer> desvios = new ArrayList<>();
			for (int x = c[0]; x <= c[2]; x += 32) {
				for (int z = c[1]; z <= c[3]; z += 32) {
					desvios.add(Math.abs(rodovias.greide().chaoEm(x, z) - p.altura()));
				}
			}
			Collections.sort(desvios);
			double media = desvios.stream().mapToInt(Integer::intValue).average().orElse(0);
			a.put("desvio_do_chao", Map.of("medidas", desvios.size(), "media", Math.round(media * 10) / 10.0, "p90",
					desvios.get(desvios.size() * 9 / 10), "p99", desvios.get(desvios.size() * 99 / 100), "maior", desvios.get(desvios.size() - 1)));
			lista.add(a);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("aeroportos", lista.size());
		json.put("predios", predios);
		json.put("crateras", crateras);
		json.put("mobilia", objetos);
		json.put("veiculos_do_patio", doPatio);
		json.put("acidentes", acidentes);
		json.put("lista", lista);
		json.put("motivos_dos_candidatos", Aeroportos.motivos());
		json.put("custo_antes", custoAntes);
		json.put("custo_depois", rodovias.custo());
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("aeroporto_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] aeroporto contar '%s' (raio %d): %d aeroportos; prédios %s; %d crateras; veículos do pátio %s; %.1f s",
				nome, raio, lista.size(), predios, crateras, doPatio, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
