package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.energia.LinhasDeTransmissao;
import com.devilsden.ruinas.energia.LinhasDoMundo;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.RedeDaRodovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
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
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da REDE ELÉTRICA (a atualização de variação, a frente 1E, 17/10/2026; os comandos reservados no plano da variação,
 * §9.5):
 * <pre>
 * /dd energia ir subestacao|torre|vao|poste|linha INDICE VISTA DIST ALT   a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima
 * /dd energia contar RAIO                                               a contagem pela conta (as cidades, as subestações e as formas, as linhas,
 *                                                                       as torres, os km de cada regime da rodovia, os postes), no log
 * </pre>
 * CENA: subestacao (as das cidades: o meio da cerca, de frente para o portão; a mensagem diz a cidade e a forma), torre (o meio da torre, olhando
 * ao longo da linha; o estado), vao (o meio de um vão entre duas torres de pé; o estado), poste (os postes da rede de pé ou derrubados, pela
 * conta: o alto deles; o feitio, o estado, o regime) e linha (a torre do meio de cada linha, para a vista de longe). VISTA: lado, outro_lado,
 * frente, tras, diagonal, diagonal_tras e cima (as do /dd industria). Procura a até 4.000 blocos e, se não acha, a até 12.000.
 * <p>
 * O INDICE escolhe também a família (as centenas; o resto é o índice dentro dela, do mais perto ao mais longe): na subestacao, 0 qualquer, 100
 * a da metrópole, 200 a da vila; na torre, 0 qualquer, 100 a que não está inteira; no poste, 0 qualquer, 100 o de metal de pé com fio, 200 o de
 * madeira de pé com fio, 300 o de madeira sem fio (a MADEIRA_SEM_FIO), 400 o da sequência derrubada, 500 o caído com o fio ao chão (o vizinho
 * de pé desenha o fio até ele) e 600 o de pé com um fio partido pendurado no vão da frente (a revisão da 1E, 17/10/2026). O poste só sai se o
 * mundo o tem (fora do pedaço que virou rua na metrópole, da passagem de nível e do que a rede apaga). Os estados do poste (o torto, o
 * inclinado, o sem cruzeta, o caído, o batido) também saem pelo /dd ir_rua (poste_torto, poste_inclinado, poste_sem_cruzeta...).
 */
final class IrNaEnergia {
	private static final List<String> CENAS = List.of("subestacao", "torre", "vao", "poste", "linha");
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");

	private record Achado(double[] ponto, float rumo, String texto, double distancia) {
	}

	private IrNaEnergia() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(Commands.argument("indice", IntegerArgumentType.integer(0, 999))
					.then(Commands.argument("vista", StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
							.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, cena)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("energia").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000)).executes(IrNaEnergia::contar)))));
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho. */
	private static int[] caixa(Trecho t) {
		int[] c = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (int i = 0; i < t.xs().length; i++) {
			c[0] = Math.min(c[0], (int) Math.floor(t.xs()[i]));
			c[1] = Math.min(c[1], (int) Math.floor(t.zs()[i]));
			c[2] = Math.max(c[2], (int) Math.ceil(t.xs()[i]));
			c[3] = Math.max(c[3], (int) Math.ceil(t.zs()[i]));
		}
		return c;
	}

	/** O vizinho de pé (que segura fio e que o mundo tem) do poste p no mesmo pedaço, no sentido, ou null. */
	private static PostesDeLuz.Poste vizinhoDePe(Rodovias r, Trecho t, List<RedeDaRodovia.Pedaco> pedacos, RedeDaRodovia.Pedaco pd, PostesDeLuz.Poste p,
			int sentido) {
		long kN = p.k() + sentido * (p.feitio() == PostesDeLuz.Feitio.MADEIRA ? 2 : 1);
		PostesDeLuz.Poste n = PostesDeLuz.daEstacao(t, r.desgaste(), pedacos, kN);
		return n != null && pd.tem(n.estacao()) && n.seguraFio() && !RedeDaRodovia.apagaNoMundo(r, n) ? n : null;
	}

	/** O poste caído p recebe o fio ao chão de um vizinho de pé (o vão dos dois não é SEM_FIO: FichaDosFios)? */
	private static boolean fioAoChao(Rodovias r, Trecho t, List<RedeDaRodovia.Pedaco> pedacos, RedeDaRodovia.Pedaco pd, PostesDeLuz.Poste p) {
		for (int sentido : new int[] {-1, 1}) {
			PostesDeLuz.Poste n = vizinhoDePe(r, t, pedacos, pd, p, sentido);
			if (n != null && FichaDosFios.vao(t, r.desgaste(), pd, Math.min(p.k(), n.k())) != FichaDosFios.Vao.SEM_FIO) {
				return true;
			}
		}
		return false;
	}

	/** O vão do poste de pé p para o vizinho de pé da frente tem um fio PARTIDO pendurado (FichaDosFios)? */
	private static boolean fioPartido(Rodovias r, Trecho t, List<RedeDaRodovia.Pedaco> pedacos, RedeDaRodovia.Pedaco pd, PostesDeLuz.Poste p) {
		PostesDeLuz.Poste n = vizinhoDePe(r, t, pedacos, pd, p, 1);
		return n != null && FichaDosFios.vao(t, r.desgaste(), pd, Math.min(p.k(), n.k())) == FichaDosFios.Vao.PARTIDO;
	}

	/** As rodovias a até 'raio' (sem as ruas e os trilhos). */
	private static List<Trecho> rodovias(Rodovias r, int px, int pz, int raio) {
		List<Trecho> lista = new ArrayList<>();
		for (Trecho t : r.povoados().trechosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
			if (!t.rua() && !t.ferrovia()) {
				lista.add(t);
			}
		}
		return lista;
	}

	private static List<Achado> achar(Rodovias r, String cena, int familia, int px, int pz, int raio) {
		List<Achado> saida = new ArrayList<>();
		LinhasDoMundo linhas = LinhasDoMundo.de(r);
		switch (cena) {
			case "subestacao" -> {
				for (SubestacoesDasCidades.Sitio s : SubestacoesDoMundo.de(r).conta().sitiosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
					boolean metropole = s.cidade().tipo() == Povoados.Tipo.METROPOLE;
					if (familia == 1 && !metropole || familia == 2 && metropole) {
						continue;
					}
					int[] q = s.retangulo();
					double[] d = Povoados.direcaoNaEstacao(s.trecho(), s.estacao());
					// de frente para o portão: do meio da cerca para a rodovia
					float rumo = Trens.rumo(d[1] * s.lado(), -d[0] * s.lado());
					saida.add(new Achado(new double[] {(q[0] + q[2] + 1) / 2.0, s.colocada().y0() + 1, (q[1] + q[3] + 1) / 2.0}, rumo,
							String.format(Locale.ROOT, "a subestação da %s (%d, %d): %s, estado %.2f", s.cidade().tipo().name().toLowerCase(Locale.ROOT),
									s.cidade().x(), s.cidade().z(), s.desenho().descricao(), s.estado()), 0));
				}
			}
			case "torre", "vao", "linha" -> {
				for (Trecho t : rodovias(r, px, pz, raio)) {
					LinhasDeTransmissao.Linha l = linhas.linha(t);
					if (l == null) {
						continue;
					}
					for (int i = 0; i < l.torres().size(); i++) {
						LinhasDeTransmissao.Torre a = l.torres().get(i);
						double[] d = Povoados.direcaoNaEstacao(t, a.estacao());
						float aoLongo = Trens.rumo(d[0], d[1]);
						if (cena.equals("torre") && (familia == 0 || a.estado() != LinhasDeTransmissao.EstadoDaTorre.INTEIRA)) {
							saida.add(new Achado(new double[] {a.x() + 0.5, a.y0() + a.altura() / 2.0, a.z() + 0.5}, aoLongo, String.format(Locale.ROOT,
									"a torre %d de %d da linha (%s, %d m), altura %d", i + 1, l.torres().size(), a.estado().name().toLowerCase(Locale.ROOT),
									Math.round(LinhasDeTransmissao.comprimento(l)), a.altura()), 0));
						} else if (cena.equals("linha") && i == l.torres().size() / 2) {
							saida.add(new Achado(new double[] {a.x() + 0.5, a.y0() + a.altura() / 2.0, a.z() + 0.5}, aoLongo, String.format(Locale.ROOT,
									"a linha de %d torres e %d m (a torre do meio)", l.torres().size(), Math.round(LinhasDeTransmissao.comprimento(l))), 0));
						} else if (cena.equals("vao") && i + 1 < l.torres().size() && !a.fimDaSequencia() && a.dePe() && l.torres().get(i + 1).dePe()) {
							LinhasDeTransmissao.Torre b = l.torres().get(i + 1);
							saida.add(new Achado(new double[] {(a.x() + b.x()) / 2.0 + 0.5, (a.y0() + b.y0()) / 2.0 + a.altura() - 12, (a.z() + b.z()) / 2.0 + 0.5},
									aoLongo, String.format(Locale.ROOT, "o vão %d da linha (%s)", i + 1,
											linhas.conta().vao(t, Math.min(a.indice(), b.indice())).name().toLowerCase(Locale.ROOT)), 0));
						}
					}
				}
			}
			default -> {
				for (Trecho t : rodovias(r, px, pz, Math.min(raio, 3000))) {
					List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, r.desgaste());
					// só os postes que o mundo tem (a revisão da 1E, 17/10/2026): fora do pedaço que virou rua na metrópole, da passagem de
					// nível e do que a rede apaga no mundo (o bloqueio militar, o alcance de um sítio)
					int[] cx = caixa(t);
					double[] dePe = r.faixaConstruida(t, cx[0], cx[1], cx[2], cx[3]);
					com.devilsden.ruinas.estrada.PassagensDaRodovia ferrovia = r.ferroviaNoChao().passagens(t);
					for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
						RedeDaRodovia.Pedaco pd = RedeDaRodovia.em(pedacos, p.estacao());
						boolean derrubado = pd.derrubado(p.estacao());
						if (!p.seguraFio() && !derrubado && p.estado() == PostesDeLuz.Estado.SUMIDO) {
							continue;
						}
						if (dePe != null && (p.estacao() < dePe[0] || p.estacao() > dePe[1]) || ferrovia.apagaPoste(p) || RedeDaRodovia.apagaNoMundo(r, p)) {
							continue;
						}
						boolean serve = switch (familia) {
							case 1 -> p.seguraFio() && p.feitio() == PostesDeLuz.Feitio.METAL && pd.comFio();
							case 2 -> p.seguraFio() && p.feitio() == PostesDeLuz.Feitio.MADEIRA && pd.comFio();
							case 3 -> p.feitio() == PostesDeLuz.Feitio.MADEIRA && pd.regime() == RedeDaRodovia.Regime.MADEIRA_SEM_FIO
									&& p.estado() == PostesDeLuz.Estado.INTEIRO;
							case 4 -> derrubado;
							case 5 -> p.estado() == PostesDeLuz.Estado.CAIDO && !derrubado && pd.comFio() && fioAoChao(r, t, pedacos, pd, p);
							case 6 -> p.seguraFio() && pd.comFio() && fioPartido(r, t, pedacos, pd, p);
							default -> true;
						};
						if (!serve) {
							continue;
						}
						int y = (int) Math.floor(r.greide().altura(t, p.estacao())) + 1;
						saida.add(new Achado(new double[] {p.x() + 0.5, y + p.toco() / 2.0, p.z() + 0.5}, Trens.rumo(p.dirX(), p.dirZ()),
								String.format(Locale.ROOT, "o poste %s %s (%s, %d fios%s)", p.feitio().name().toLowerCase(Locale.ROOT),
										p.estado().name().toLowerCase(Locale.ROOT), pd.regime().name().toLowerCase(Locale.ROOT), pd.fios(),
										derrubado ? ", na sequência derrubada" : ""), 0));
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
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice") % 100;
		int familia = IntegerArgumentType.getInteger(ctx, "indice") / 100;
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Achado> achados = achar(r, cena, familia, px, pz, 4000);
		if (achados.size() <= indice) {
			achados = achar(r, cena, familia, px, pz, 12000);
		}
		if (achados.size() <= indice) {
			String falha = "[dd] só há " + achados.size() + " (" + cena + ") na rede a até 12000 blocos";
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
		double alvoY = a.ponto()[1];
		double camX = a.ponto()[0] + para[0] * distancia;
		double camZ = a.ponto()[2] + para[1] * distancia;
		double camY = alvoY + IntegerArgumentType.getInteger(ctx, "altura");
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] energia (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos daqui", cena, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Rodovias r = Rodovias.de(fonte.getLevel());
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		SubestacoesDasCidades conta = SubestacoesDoMundo.de(r).conta();
		Map<String, Integer> cidades = new TreeMap<>();
		Map<String, Integer> formas = new TreeMap<>();
		for (Povoado c : r.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() != Povoados.Tipo.METROPOLE && c.tipo() != Povoados.Tipo.VILA || c.distancia(centro.getX(), centro.getZ()) > raio) {
				continue;
			}
			String tipo = c.tipo().name().toLowerCase(Locale.ROOT);
			cidades.merge(tipo, 1, Integer::sum);
			if (conta.tem(c)) {
				cidades.merge(tipo + "_sorteadas", 1, Integer::sum);
				SubestacoesDasCidades.Sitio s = conta.sitio(c);
				if (s != null) {
					cidades.merge(tipo + "_com_subestacao", 1, Integer::sum);
					formas.merge(s.forma(), 1, Integer::sum);
				}
			}
		}
		Map<String, Double> km = new TreeMap<>();
		Map<String, Integer> torres = new TreeMap<>();
		Map<String, Integer> postes = new TreeMap<>();
		int linhas = 0;
		double kmDeLinha = 0;
		LinhasDoMundo mundo = LinhasDoMundo.de(r);
		for (Trecho t : rodovias(r, centro.getX(), centro.getZ(), raio)) {
			for (RedeDaRodovia.Pedaco p : RedeDaRodovia.pedacos(t, r.desgaste())) {
				km.merge(p.regime().name().toLowerCase(Locale.ROOT), (p.s1() - p.s0()) / 1000, Double::sum);
			}
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
				postes.merge(p.feitio().name().toLowerCase(Locale.ROOT) + "_" + p.estado().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
			LinhasDeTransmissao.Linha l = mundo.linha(t);
			if (l != null) {
				linhas++;
				kmDeLinha += LinhasDeTransmissao.comprimento(l) / 1000;
				for (LinhasDeTransmissao.Torre a : l.torres()) {
					torres.merge(a.estado().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				}
			}
		}
		String texto = String.format(Locale.ROOT, "[dd] energia contar (raio %d): as cidades %s; as formas %s; os km de rodovia por regime %s; %d linhas, %.1f km;"
				+ " as torres %s; os postes %s; os motivos das subestações: %s; %.1f s", raio, cidades, formas, km, linhas, kmDeLinha, torres, postes,
				SubestacoesDasCidades.motivos(), (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
