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
import com.devilsden.carros.VagoesDoMetro;
import com.devilsden.carros.VagoesDoMetro.NoMetro;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Arrancado;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.PlantaDoMetro.TipoDeDesabamento;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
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
 * A câmera e a contagem do metrô (M4A1c), debaixo de {@code /dd metro}:
 * <pre>
 * /dd metro ir TIPO INDICE VISTA DIST ALT   a câmera a DIST blocos do lugar (o INDICE-ésimo mais perto do TIPO), ALT blocos
 *                                           acima da referência dele (o topo do lastro, o piso da plataforma, o chão do
 *                                           acesso), olhando para ele
 * /dd metro contar RAIO NOME                a contagem do metrô das metrópoles a até RAIO blocos, pela conta (sem gerar
 *                                           terreno), em saida/NOME/metro_contagem.json: as cidades com e sem metrô, as linhas
 *                                           (classe, km), as estações (por tipo), os acessos (os estados), o estrago, os blocos
 *                                           que o plano põe (por material), os trens parados (as cenas, os vagões, as portas) e
 *                                           o custo
 * </pre>
 * TIPO: estacao (o meio de uma estação), plataforma (a plataforma da rasa), ilha (a ilha da funda), mezanino (o da funda),
 * baldeacao (a ilha da funda, olhando a escada que desce da rasa), tunel (a vala da rasa), tubo (o tubo da funda), acesso (a
 * boca na avenida, vista da rua), praca (a escada da praça), escada (de dentro, do patamar de baixo), desabamento (o
 * cortado), monte, afundamento (o buraco na pista, de fora), arrancado (o trilho arrancado), so_lastro (o arrancado só com o
 * lastro numa rampa, subindo 2 px ou mais: o lastro contínuo, 08/10/2026), ponta_caida (a ponta da
 * estação que caiu) e fim (o para-choque no rabicho). Os trens parados (VagoesDoMetro, o mod Carros): vagao (um vagão, o meio
 * dele, a referência é o piso), vagao_tombado (o tombado de lado no desabamento), trem_do_metro (o meio de um trem, qualquer
 * cena), trem_na_estacao, trem_no_tunel, trem_descarrilado e trem_no_desabamento (o meio do trem da cena).
 * VISTA: ao_longo (de trás, ao longo da linha), contra (de frente), lado, outro_lado, diagonal e cima. Debaixo da terra, a
 * câmera fica dentro do vão (DIST pequeno: a estação tem 14 de largura). Procura nas metrópoles a até 3 km e, se não
 * acha, a até 9 km e a até 20 km (faz as plantas que faltam: segundos cada). Como o ir_carro: o voo e o teleporte do
 * jogador (no modo espectador, a câmera atravessa a terra).
 */
final class IrNoMetro {
	/** Um lugar do metrô: a linha, a fileira s, o lado (a partir do eixo), a altura de referência e a distância até quem chamou. */
	private record Lugar(PlantaDoMetro metro, Linha linha, double s, double lado, double y, String descricao, double distancia) {
	}

	private static final List<String> TIPOS = List.of("estacao", "plataforma", "ilha", "mezanino", "baldeacao", "tunel", "tubo", "acesso", "praca",
			"escada", "desabamento", "monte", "afundamento", "arrancado", "so_lastro", "ponta_caida", "fim", "vagao", "vagao_tombado", "trem_do_metro",
			"trem_na_estacao",
			"trem_no_tunel", "trem_descarrilado", "trem_no_desabamento");

	private IrNoMetro() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("metro")
				.then(Commands.literal("ir")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500))
										.then(Commands.argument("vista", StringArgumentType.word())
												.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 200))
														.then(Commands.argument("altura", IntegerArgumentType.integer(-40, 200))
																.executes(IrNoMetro::ir)))))))
				.then(Commands.literal("contar")
						.then(Commands.argument("raio", IntegerArgumentType.integer(64, 12000))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(IrNoMetro::contar))))));
	}

	/** As metrópoles com metrô a até 'raio' de (px, pz) (pelas células de metrópole: não gera terreno, mas faz as plantas). */
	private static List<PlantaDaMetropole> comMetro(Rodovias rodovias, int px, int pz, int raio) {
		List<PlantaDaMetropole> lista = new ArrayList<>();
		Povoados povoados = rodovias.povoados();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = povoados.metropoleDaCelula(cx, cz);
				if (m == null || !PlantaDoMetro.porteDoMetro(m) || m.distancia(px, pz) > raio + m.raio()) {
					continue;
				}
				PlantaDaMetropole p = rodovias.plantaDaMetropole(m);
				if (p.metro() != null) {
					lista.add(p);
				}
			}
		}
		return lista;
	}

	/** Os lugares do TIPO, do mais perto ao mais longe. */
	private static List<Lugar> lugares(Rodovias rodovias, String tipo, int px, int pz, int raio) {
		List<Lugar> saida = new ArrayList<>();
		for (PlantaDaMetropole p : comMetro(rodovias, px, pz, raio)) {
			PlantaDoMetro m = p.metro();
			List<Lugar> aqui = new ArrayList<>();
			switch (tipo) {
				case "estacao", "plataforma", "ilha", "mezanino", "baldeacao", "ponta_caida" -> {
					for (Estacao e : m.estacoes()) {
						Linha l = m.linhas().get(e.linha());
						boolean funda = l.classe() == Classe.FUNDA;
						boolean serve = switch (tipo) {
							case "plataforma" -> !funda;
							case "ilha" -> funda;
							case "mezanino" -> funda && !e.baldeacao();
							case "baldeacao" -> funda && e.baldeacao();
							case "ponta_caida" -> e.pontaCaida() != 0;
							default -> true;
						};
						if (!serve) {
							continue;
						}
						double y = tipo.equals("mezanino") ? Math.floor(e.cota()) + 10 : e.plataforma();
						double lado = tipo.equals("plataforma") ? 5.5 : 0;
						double s = tipo.equals("ponta_caida") ? e.s() + e.pontaCaida() * (PlantaDoMetro.MEIA_CAIXA - e.pontaComprimento() / 2.0)
								: tipo.equals("baldeacao") ? e.s() + 20 : e.s();
						aqui.add(new Lugar(m, l, s, lado, y, tipo + " " + (funda ? "funda" : "rasa") + (e.naPraca() ? " (praça)" : ""), 0));
					}
				}
				case "tunel", "tubo", "fim" -> {
					for (Linha l : m.linhas()) {
						if (tipo.equals("fim")) {
							aqui.add(new Lugar(m, l, l.ate(), 2, l.cotaEm(l.ate()), "o fim da linha " + l.numero(), 0));
							continue;
						}
						if ((l.classe() == Classe.RASA) != tipo.equals("tunel")) {
							continue;
						}
						// o meio do maior pedaço de túnel entre duas estações
						List<Estacao> es = m.estacoesDa(l.numero());
						for (int k = 0; k + 1 < es.size(); k++) {
							int s = (es.get(k).s() + es.get(k + 1).s()) / 2;
							aqui.add(new Lugar(m, l, s, l.classe() == Classe.RASA ? 0 : 4, l.cotaEm(s), tipo + " da linha " + l.numero(), 0));
						}
					}
				}
				case "acesso", "praca", "escada" -> {
					for (Acesso a : m.acessos()) {
						if (a.naPraca() != tipo.equals("praca") && !tipo.equals("escada")) {
							continue;
						}
						Linha l = m.linhas().get(a.linha());
						int u = tipo.equals("escada") ? 1 : a.degraus()[a.degraus().length - 1];
						double s = a.s0() + a.sentido() * u;
						double lado = a.lado() * (a.ladoDe() + 2);
						double y = tipo.equals("escada") ? a.piso() : a.topoDaEscada() + 1;
						aqui.add(new Lugar(m, l, s, lado, y, tipo + " (" + a.cobertura().name().toLowerCase(Locale.ROOT) + ", totem "
								+ a.totem().name().toLowerCase(Locale.ROOT) + (a.entulhado() ? ", entulhado" : "") + ")", 0));
					}
				}
				case "desabamento", "monte", "afundamento" -> {
					for (Desabamento d : m.desabamentos()) {
						TipoDeDesabamento t = tipo.equals("desabamento") ? TipoDeDesabamento.CORTADO
								: tipo.equals("monte") ? TipoDeDesabamento.MONTE : TipoDeDesabamento.AFUNDAMENTO;
						if (d.tipo() != t) {
							continue;
						}
						Linha l = m.linhas().get(d.linha());
						double y = t == TipoDeDesabamento.AFUNDAMENTO ? Math.floor(l.asfaltoEm(d.meio())) + 1 : l.cotaEm(d.meio());
						aqui.add(new Lugar(m, l, d.meio(), t == TipoDeDesabamento.AFUNDAMENTO ? d.lado() * 3.5 : 0, y, tipo + " de " + (d.s1() - d.s0() + 1)
								+ " blocos", 0));
					}
				}
				case "vagao", "vagao_tombado" -> {
					for (NoMetro v : VagoesDoMetro.daMetropole(m)) {
						if (tipo.equals("vagao_tombado") && !v.tombado()) {
							continue;
						}
						Linha l = m.linhas().get(v.linha());
						Carro c = v.carro();
						// o s do vagão é contínuo (a fileira r vai de r a r + 1); o do Lugar é o da fileira, e o mundo() soma o meio bloco
						aqui.add(new Lugar(m, l, v.s() - 0.5, ladoNaLinha(l, c), c.chao() + 1.25, String.format(Locale.ROOT, "vagão %d do trem %d (%s%s%s, %s)",
								v.indice(), v.trem(), v.cena().name().toLowerCase(Locale.ROOT), v.cabine() ? ", cabine" : "", v.tombado() ? ", tombado"
										: v.noTrilho() ? "" : ", fora do trilho", portas(c)), 0));
					}
				}
				case "trem_do_metro", "trem_na_estacao", "trem_no_tunel", "trem_descarrilado", "trem_no_desabamento" -> {
					Map<Integer, List<NoMetro>> trens = new TreeMap<>();
					for (NoMetro v : VagoesDoMetro.daMetropole(m)) {
						trens.computeIfAbsent(v.trem(), k -> new ArrayList<>()).add(v);
					}
					for (List<NoMetro> t : trens.values()) {
						NoMetro cabeca = t.get(0);
						if (!tipo.equals("trem_do_metro") && !tipo.equals("trem_" + cabeca.cena().name().toLowerCase(Locale.ROOT))) {
							continue;
						}
						Linha l = m.linhas().get(cabeca.linha());
						// o meio do trem (o s contínuo dos vagões, menos o meio bloco que o mundo() soma)
						double s = (t.get(0).s() + t.get(t.size() - 1).s()) / 2 - 0.5;
						aqui.add(new Lugar(m, l, s, cabeca.via(), cabeca.carro().chao() + 1.25, String.format(Locale.ROOT, "trem %d de %d vagões (%s)",
								cabeca.trem(), t.size(), cabeca.cena().name().toLowerCase(Locale.ROOT)), 0));
					}
				}
				case "arrancado", "so_lastro" -> {
					for (Arrancado a : m.arrancados()) {
						Linha l = m.linhas().get(a.linha());
						// so_lastro (o lastro contínuo, 08/10/2026): só o lastro, numa rampa (sobe 2 px ou mais: onde as camadas de antes
						// faziam o degrau a cada fileira)
						boolean serve = !tipo.equals("so_lastro") || a.soLastro() && Math.abs(l.bordaDepois(a.s1()) - l.bordaAntes(a.s0())) >= 2;
						if (serve && m.estacaoEm(l.numero(), (a.s0() + a.s1()) / 2) == null) {
							aqui.add(new Lugar(m, l, (a.s0() + a.s1()) / 2.0, 2, l.cotaEm((a.s0() + a.s1()) / 2), "arrancado" + (a.soLastro() ? " (só o lastro)"
									: " (os dormentes)"), 0));
						}
					}
				}
				default -> {
				}
			}
			for (Lugar g : aqui) {
				double[] xz = mundo(g.linha(), g.s(), g.lado());
				saida.add(new Lugar(g.metro(), g.linha(), g.s(), g.lado(), g.y(), g.descricao(), Math.hypot(xz[0] - px, xz[1] - pz)));
			}
		}
		saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return saida;
	}

	/** O lado do meio do vagão a partir do eixo da avenida (o eixo passa no meio do bloco). */
	private static double ladoNaLinha(Linha l, Carro c) {
		return l.norteSul() ? c.x() - l.eixo() - 0.5 : c.z() - l.eixo() - 0.5;
	}

	/** As portas do vagão, lado a lado: F fechada, M meio aberta, C caída, A aberta (a esquerda e a direita do vagão). */
	private static String portas(Carro c) {
		StringBuilder b = new StringBuilder();
		for (char lado : new char[] {'e', 'd'}) {
			b.append(lado).append(':');
			for (int i = 0; i < 3; i++) {
				b.append(VagoesDoMetro.porta(c, lado, i).name().charAt(0));
			}
			b.append(lado == 'e' ? " " : "");
		}
		return b.toString();
	}

	/** O ponto do mundo (x, z) da fileira s e do lado (o meio do bloco). */
	private static double[] mundo(Linha l, double s, double lado) {
		return l.norteSul() ? new double[] {l.eixo() + lado + 0.5, l.base() + s + 0.5} : new double[] {l.base() + s + 0.5, l.eixo() + lado + 0.5};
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
		List<Lugar> achados = lugares(rodovias, tipo, px, pz, 3000);
		if (achados.size() <= indice) {
			achados = lugares(rodovias, tipo, px, pz, 9000);
		}
		if (achados.size() <= indice) {
			// o afundamento é raro (~1 a cada 10 cidades com metrô): a busca larga faz as plantas que faltam (segundos cada)
			achados = lugares(rodovias, tipo, px, pz, 20000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " lugares (" + tipo + ") no metrô a até 20000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Lugar g = achados.get(indice);
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double[] alvo = mundo(g.linha(), g.s(), g.lado());
		// as direções da linha no mundo: ao longo (+s) e de lado (+l)
		double ax = g.linha().norteSul() ? 0 : 1;
		double az = g.linha().norteSul() ? 1 : 0;
		double lx = g.linha().norteSul() ? 1 : 0;
		double lz = g.linha().norteSul() ? 0 : 1;
		double[] para = switch (vista) {
			case "contra" -> new double[] {ax, az};
			case "lado" -> new double[] {lx, lz};
			case "outro_lado" -> new double[] {-lx, -lz};
			case "diagonal" -> new double[] {(-ax + lx) / Math.sqrt(2), (-az + lz) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {-ax, -az};
		};
		double camX = alvo[0] + para[0] * distancia;
		double camZ = alvo[1] + para[1] * distancia;
		double camY = g.y() + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(alvo[0] - camX, alvo[1] - camZ);
		float pitch = vista.equals("cima") ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - (g.y() + 1), Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? (float) Math.toDegrees(Math.atan2(-ax, az)) : (float) Math.toDegrees(Math.atan2(-(alvo[0] - camX), alvo[1] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] metrô (%s) %d: %s, linha %d (%s, cor %d), fileira %.1f, em (%.1f, %.2f, %.1f), %.0f blocos daqui",
				tipo, indice, g.descricao(), g.linha().numero(), g.linha().classe().name().toLowerCase(Locale.ROOT), g.linha().cor(), g.s(), alvo[0], g.y(), alvo[1],
				g.distancia());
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
		int px = centro.getX();
		int pz = centro.getZ();
		String custoAntes = rodovias.custo();
		long inicio = System.nanoTime();
		// as metrópoles da área: com e sem metrô (a planta de cada uma é feita aqui, se ainda não foi)
		int metropoles = 0;
		int grandes = 0;
		Povoados povoados = rodovias.povoados();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = povoados.metropoleDaCelula(cx, cz);
				if (m != null && m.distancia(px, pz) <= raio + m.raio()) {
					metropoles++;
					grandes += PlantaDoMetro.porteDoMetro(m) ? 1 : 0;
				}
			}
		}
		List<PlantaDaMetropole> cidades = comMetro(rodovias, px, pz, raio);
		long plantas = System.nanoTime();
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("metropoles", metropoles);
		json.put("metropoles_com_raio_do_metro", grandes);
		json.put("metropoles_com_metro", cidades.size());
		Map<String, Object> total = new TreeMap<>();
		List<Map<String, Object>> lista = new ArrayList<>();
		Map<String, Long> materiais = new TreeMap<>();
		long nanosDoPlano = 0;
		long nanosDosVagoes = 0;
		int chunks = 0;
		for (PlantaDaMetropole p : cidades) {
			PlantaDoMetro m = p.metro();
			Map<String, Object> c = new LinkedHashMap<>();
			c.put("centro", List.of(p.metropole().x(), p.metropole().z()));
			c.put("raio", p.metropole().raio());
			c.put("raio_sorteado", p.metropole().raioSorteado());
			c.put("estado", Math.round(m.estado() * 100) / 100.0);
			c.put("azulejo", m.azulejo());
			c.put("cobertura_de_metal", m.coberturaDeMetal());
			List<Map<String, Object>> linhas = new ArrayList<>();
			for (Linha l : m.linhas()) {
				Map<String, Object> li = new LinkedHashMap<>();
				li.put("numero", l.numero());
				li.put("eixo", (l.norteSul() ? "norte-sul" : "leste-oeste") + " k=" + l.k());
				li.put("classe", l.classe().name().toLowerCase(Locale.ROOT));
				li.put("cor", l.cor());
				li.put("comprimento", l.ate() - l.de() + 1);
				int fundo = 0;
				int raso = Integer.MAX_VALUE;
				for (int s = l.de(); s <= l.ate(); s++) {
					int abaixo = (int) Math.floor(l.asfaltoEm(s)) - Math.floorDiv(l.topoEm(s), 16);
					fundo = Math.max(fundo, abaixo);
					raso = Math.min(raso, abaixo);
				}
				li.put("abaixo_do_asfalto", List.of(raso, fundo));
				li.put("estacoes", m.estacoesDa(l.numero()).size());
				linhas.add(li);
				somar(total, "km_" + l.classe().name().toLowerCase(Locale.ROOT), (l.ate() - l.de() + 1) / 1000.0);
				somar(total, "linhas", 1);
			}
			c.put("linhas", linhas);
			Map<String, Integer> estacoes = new TreeMap<>();
			for (Estacao e : m.estacoes()) {
				String t = (m.linhas().get(e.linha()).classe() == Classe.RASA ? "rasa" : "funda") + (e.baldeacao() ? "_baldeacao" : e.naPraca() ? "_praca" : "");
				estacoes.merge(t, 1, Integer::sum);
				somar(total, "estacoes_" + t, 1);
				if (e.pontaCaida() != 0) {
					somar(total, "estacoes_com_ponta_caida", 1);
				}
			}
			c.put("estacoes", estacoes);
			Map<String, Integer> acessos = new TreeMap<>();
			for (Acesso a : m.acessos()) {
				acessos.merge(a.naPraca() ? "praca" : "avenida", 1, Integer::sum);
				acessos.merge("cobertura_" + a.cobertura().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				acessos.merge("totem_" + a.totem().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				acessos.merge("entulhado", a.entulhado() ? 1 : 0, Integer::sum);
				somar(total, "acessos", 1);
				somar(total, "degraus", a.degraus().length);
			}
			c.put("acessos", acessos);
			Map<String, Integer> estrago = new TreeMap<>();
			for (Desabamento d : m.desabamentos()) {
				estrago.merge(d.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				somar(total, "desabamento_" + d.tipo().name().toLowerCase(Locale.ROOT), 1);
			}
			estrago.put("arrancados", m.arrancados().size());
			c.put("estrago", estrago);
			// os trens parados (o mod Carros: VagoesDoMetro), a conta da cidade
			long tv = System.nanoTime();
			VagoesDoMetro.Conta vc = VagoesDoMetro.conta(m);
			nanosDosVagoes += System.nanoTime() - tv;
			Map<String, Object> trens = new TreeMap<>();
			trens.put("pedidos", vc.pedidos);
			trens.put("sem_lugar", vc.semLugar);
			trens.put("trocaram_de_cena", vc.trocas);
			trens.put("encurtados", vc.encurtados);
			Map<Integer, NoMetro> cabecas = new TreeMap<>();
			for (NoMetro v : vc.vagoes) {
				cabecas.putIfAbsent(v.trem(), v);
				somar(total, "vagoes_do_metro", 1);
				if (v.tombado()) {
					somar(total, "vagoes_tombados", 1);
				} else if (!v.noTrilho()) {
					somar(total, "vagoes_fora_do_trilho", 1);
				}
				for (char lado : new char[] {'e', 'd'}) {
					for (int i = 0; i < 3; i++) {
						somar(total, "portas_" + VagoesDoMetro.porta(v.carro(), lado, i).name().toLowerCase(Locale.ROOT), 1);
					}
				}
			}
			for (NoMetro v : cabecas.values()) {
				trens.merge(v.cena().name().toLowerCase(Locale.ROOT), 1, (a, b) -> (Integer) a + (Integer) b);
				somar(total, "trens_" + v.cena().name().toLowerCase(Locale.ROOT), 1);
			}
			trens.put("trens", cabecas.size());
			trens.put("vagoes", vc.vagoes.size());
			c.put("trens_parados", trens);
			somar(total, "trens_do_metro", cabecas.size());
			// o plano: os blocos que o chunk põe, por material
			Povoado cm = p.metropole();
			long t0 = System.nanoTime();
			for (int x = Math.floorDiv(cm.x() - cm.raio(), 16); x <= Math.floorDiv(cm.x() + cm.raio(), 16); x++) {
				for (int z = Math.floorDiv(cm.z() - cm.raio(), 16); z <= Math.floorDiv(cm.z() + cm.raio(), 16); z++) {
					if (!m.encosta(x * 16, z * 16, x * 16 + 15, z * 16 + 15)) {
						continue;
					}
					chunks++;
					for (Coluna col : PlanoDoMetro.doChunk(m, x * 16, z * 16).colunas()) {
						for (Faixa f : col.faixas()) {
							materiais.merge(f.material().name().toLowerCase(Locale.ROOT), (long) (f.y1() - f.y0() + 1), Long::sum);
						}
					}
				}
			}
			nanosDoPlano += System.nanoTime() - t0;
			lista.add(c);
		}
		json.put("total", total);
		json.put("plano", Map.of("chunks", chunks, "blocos_por_material", materiais, "ms_por_chunk",
				chunks == 0 ? 0 : Math.round(nanosDoPlano / 1e5 / chunks) / 10.0));
		json.put("vagoes_ms_por_cidade", cidades.isEmpty() ? 0 : Math.round(nanosDosVagoes / 1e5 / cidades.size()) / 10.0);
		json.put("cidades", lista);
		json.put("custo_antes", custoAntes);
		json.put("custo_depois", rodovias.custo());
		json.put("tempo_das_plantas_ms", (plantas - inicio) / 1_000_000);
		json.put("tempo_ms", (System.nanoTime() - inicio) / 1_000_000);
		try {
			Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("metro_contagem.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
					StandardCharsets.UTF_8);
		} catch (IOException e) {
			fonte.sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] metro contar '%s' (raio %d): %d metrópoles, %d com metrô; %s; %d chunks; plantas em %d ms; %.1f s",
				nome, raio, metropoles, cidades.size(), total, chunks, (plantas - inicio) / 1_000_000, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static void somar(Map<String, Object> total, String chave, double valor) {
		Object antes = total.get(chave);
		double v = (antes instanceof Number n ? n.doubleValue() : 0) + valor;
		total.put(chave, v == Math.rint(v) && !chave.startsWith("km_") ? (Object) (long) v : (Object) (Math.round(v * 100) / 100.0));
	}
}
