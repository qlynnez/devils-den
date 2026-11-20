package com.devilsden.dev.client;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import com.devilsden.dev.DevilsDenDev;
import com.devilsden.dev.roteiro.Rumo;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * O JOGADOR DE TESTE (a E1 da Alpha, 19/11/2026; a crítica do processo, 2.3): {@code /dd teste jogador fugir|bater|parado [RAIO] [NOME]}
 * e {@code /dd teste jogador desligar}. A cada tique, acha a entidade hostil mais perto (a interface {@code Enemy} do jogo: genérico, não
 * conhece a criatura) até RAIO blocos e:
 * <ul>
 * <li><b>fugir</b>: corre para longe dela (a direção mais perto do "para longe" que esteja livre), pula o obstáculo de 1 bloco, e bate nela
 * quando ela está ao alcance com o golpe carregado;</li>
 * <li><b>bater</b>: vai até ela (correndo de longe) e bate com o golpe carregado;</li>
 * <li><b>parado</b>: não se mexe nem bate (a linha de base da V5).</li>
 * </ul>
 * É a ENTRADA do jogador, no cliente, como as teclas e o clique: o movimento, a corrida, o pulo e o golpe passam pelas regras do jogo e
 * pelo servidor como os de uma pessoa (a {@link EntradaDoRoteiro}; o golpe pelo {@code MultiPlayerGameMode.attack}, o mesmo do clique).
 * O comando é do SERVIDOR do jogo de um jogador (o roteiro manda pelo {@code comando dd teste jogador fugir}) e é registrado pelo
 * cliente (o {@link GanchosDaE1}): o servidor dedicado não tem jogador para mover. Enquanto um passo de movimento do roteiro roda, o jogador de teste só escreve.
 * <p>
 * A saída, em {@code saida/NOME/} (NOME {@code jogador_de_teste} sem dizer): o {@code jogador.csv}, uma linha por tique, e o
 * {@code jogador_resumo.txt} no desligar (e no fim do roteiro, e ao fechar o jogo). Se o jogador morre, conta a morte e renasce sozinho
 * depois de 2 s. O formato está no doc 05.
 */
public final class JogadorDeTeste {
	/** O que o jogador de teste faz. */
	public enum Modo {
		FUGIR, BATER, PARADO
	}

	private record Pedido(Modo modo, int raio, String nome) {
	}

	static final int RAIO_PADRAO = 32;
	static final String NOME_PADRAO = "jogador_de_teste";
	/** O alcance do golpe no modo sobrevivência: 3 blocos dos olhos até a caixa da entidade (o {@code GameRenderer.pick} do jogo). */
	static final double ALCANCE = 3.0;
	/** Correr no bater quando a hostil está mais longe que isto. */
	private static final double CORRER_DE_LONGE = 4.0;
	/** Os tiques morto antes de renascer. */
	private static final int RENASCER_EM = 40;
	private static final String CABECALHO = "tique,modo,acao,x,y,z,vida,alvo,alvo_tipo,alvo_x,alvo_y,alvo_z,distancia,golpes";

	/** O pedido do comando: escrito na linha do servidor, lido na do cliente (o mesmo processo, no jogo de um jogador). */
	private static final AtomicReference<Pedido> PEDIDO = new AtomicReference<>();

	private static Modo modo;
	private static int raio = RAIO_PADRAO;
	private static String nome;
	private static Path pasta;
	private static BufferedWriter csv;
	private static long tique;
	private static int golpes;
	private static int mortes;
	private static int tiquesComAlvo;
	private static int tiquesFugindo;
	private static int mortoHa;
	private static boolean estavaMorto;
	private static double distanciaInicial;
	private static double distanciaFinal;
	private static double distanciaMin;
	private static double distanciaMax;
	private static double distanciaSoma;
	private static int distancias;
	private static float vidaMin;
	private static final Set<String> MODOS = new LinkedHashSet<>();
	/** A fuga: a direção de antes (a teima do Rumo.escolherFuga), os tiques seguidos fugindo, de onde contar o preso, e quantas vezes preso. */
	private static float yawDaFuga = Float.NaN;
	private static int fugaSeguida;
	private static Vec3 fugaDe;
	private static int presos;
	/** Preso: menos de 1 bloco em tantos tiques de fuga. */
	private static final int PRESO_EM = 20;
	/** As casas em linha que a fuga olha em cada direção (o canto: com 2, ela oscilava entre as diagonais; os ensaios de 19 e 20/11/2026). */
	private static final int CASAS_DA_FUGA = 4;

	private JogadorDeTeste() {
	}

	/** O {@code /dd teste jogador}: registrado pelo cliente no servidor do jogo de um jogador. */
	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("teste")
						.then(Commands.literal("jogador")
								.then(modo("fugir", Modo.FUGIR))
								.then(modo("bater", Modo.BATER))
								.then(modo("parado", Modo.PARADO))
								.then(Commands.literal("desligar").executes(ctx -> pedir(ctx.getSource(), null, RAIO_PADRAO, null))))));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> modo(String palavra, Modo m) {
		return Commands.literal(palavra)
				.executes(ctx -> pedir(ctx.getSource(), m, RAIO_PADRAO, NOME_PADRAO))
				.then(Commands.argument("raio", IntegerArgumentType.integer(4, 128))
						.executes(ctx -> pedir(ctx.getSource(), m, IntegerArgumentType.getInteger(ctx, "raio"), NOME_PADRAO))
						.then(Commands.argument("nome", StringArgumentType.word())
								.executes(ctx -> pedir(ctx.getSource(), m, IntegerArgumentType.getInteger(ctx, "raio"),
										StringArgumentType.getString(ctx, "nome")))));
	}

	private static int pedir(CommandSourceStack fonte, Modo m, int r, String n) {
		if (n != null && !n.matches("[A-Za-z0-9_-]{1,64}")) {
			fonte.sendFailure(Component.literal("[jogador de teste] o nome vira a pasta saida/NOME: letras, números, _ e -"));
			return 0;
		}
		PEDIDO.set(new Pedido(m, r, n));
		String texto = m == null ? "[jogador de teste] desligando"
				: "[jogador de teste] " + m.name().toLowerCase(Locale.ROOT) + " (raio " + r + "; o CSV em saida/" + n + "/jogador.csv)";
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A cada tique do cliente, no começo (antes do {@code aiStep} do jogador, depois do movimento do roteiro). */
	public static void tick(Minecraft mc) {
		Pedido p = PEDIDO.getAndSet(null);
		if (p != null) {
			aplicar(mc, p);
		}
		if (modo == null) {
			return;
		}
		LocalPlayer jogador = mc.player;
		if (jogador == null || mc.level == null || mc.gameMode == null) {
			return;
		}
		tique++;
		if (jogador.isDeadOrDying() || mc.screen instanceof DeathScreen) {
			if (!estavaMorto) {
				estavaMorto = true;
				mortes++;
				mortoHa = 0;
				registrar("morreu no tique " + tique);
			}
			if (++mortoHa >= RENASCER_EM) {
				jogador.respawn();
				mc.setScreen(null);
				mortoHa = 0;
			}
			escrever(jogador, "morto", null);
			return;
		}
		estavaMorto = false;
		Entity alvo = hostilMaisPerto(mc.level, jogador, raio);
		boolean roteiroMovendo = ExecutorRoteiro.movendo();
		String acao;
		if (alvo == null) {
			acao = "sem_alvo";
			yawDaFuga = Float.NaN;
			fugaSeguida = 0;
		} else {
			tiquesComAlvo++;
			boolean aoAlcance = alvo.getBoundingBox().distanceToSqr(jogador.getEyePosition()) <= ALCANCE * ALCANCE
					&& jogador.hasLineOfSight(alvo);
			boolean carregado = jogador.getAttackStrengthScale(0.5F) >= 1.0F;
			acao = switch (modo) {
				case PARADO -> "parado";
				case FUGIR -> {
					if (roteiroMovendo) {
						yield "fugindo";
					}
					if (aoAlcance && carregado) {
						bater(mc, jogador, alvo);
						yield "batendo";
					}
					fugir(mc, jogador, alvo);
					tiquesFugindo++;
					yield "fugindo";
				}
				case BATER -> {
					if (roteiroMovendo) {
						yield "indo";
					}
					olharPara(jogador, alvo);
					if (aoAlcance) {
						if (carregado) {
							bater(mc, jogador, alvo);
							yield "batendo";
						}
						yield "carregando";
					}
					double[] d = Rumo.adiante(jogador.getYRot());
					boolean pular = jogador.onGround() && (jogador.horizontalCollision || degrau(mc.level, jogador, d));
					EntradaDoRoteiro.pedir(mc, 1, 0, pular, jogador.distanceTo(alvo) > CORRER_DE_LONGE);
					yield "indo";
				}
			};
		}
		escrever(jogador, acao, alvo);
	}

	/** Fecha o CSV com o resumo e solta o teclado (o desligar, o fim do roteiro, o fechar do jogo). */
	public static void fechar(Minecraft mc) {
		boolean ligado = modo != null;
		modo = null;
		if (csv != null) {
			try {
				csv.close();
				Files.writeString(pasta.resolve("jogador_resumo.txt"), resumo(), StandardCharsets.UTF_8);
				registrar("desligado; o resumo em " + pasta.resolve("jogador_resumo.txt") + " (" + tique + " tiques, " + golpes + " golpes, "
						+ mortes + " mortes)");
			} catch (IOException e) {
				DevilsDenDev.LOGGER.warn("[jogador de teste] não deu para fechar o CSV", e);
			}
			csv = null;
		}
		if (ligado && !ExecutorRoteiro.movendo()) {
			EntradaDoRoteiro.soltar(mc);
		}
	}

	private static void aplicar(Minecraft mc, Pedido p) {
		if (p.modo() == null) {
			fechar(mc);
			return;
		}
		if (csv == null || !p.nome().equals(nome)) {
			fechar(mc);
			abrir(mc, p.nome());
		}
		modo = p.modo();
		raio = p.raio();
		yawDaFuga = Float.NaN;
		fugaSeguida = 0;
		MODOS.add(modo.name().toLowerCase(Locale.ROOT));
		if (modo == Modo.PARADO && !ExecutorRoteiro.movendo()) {
			EntradaDoRoteiro.soltar(mc);
		}
		registrar(modo.name().toLowerCase(Locale.ROOT) + " (raio " + raio + "; o CSV em " + pasta.resolve("jogador.csv") + ")");
	}

	private static void abrir(Minecraft mc, String n) {
		nome = n;
		pasta = mc.gameDirectory.toPath().resolve("saida").resolve(n);
		tique = 0;
		golpes = 0;
		mortes = 0;
		tiquesComAlvo = 0;
		tiquesFugindo = 0;
		estavaMorto = false;
		distanciaInicial = -1;
		distanciaFinal = -1;
		distanciaMin = Double.MAX_VALUE;
		distanciaMax = 0;
		distanciaSoma = 0;
		distancias = 0;
		vidaMin = Float.MAX_VALUE;
		presos = 0;
		MODOS.clear();
		try {
			Files.createDirectories(pasta);
			csv = Files.newBufferedWriter(pasta.resolve("jogador.csv"), StandardCharsets.UTF_8);
			csv.write(CABECALHO);
			csv.newLine();
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[jogador de teste] não deu para abrir o CSV em {}", pasta, e);
			csv = null;
		}
	}

	/** A hostil viva mais perto até {@code r} blocos: qualquer {@code Enemy} do jogo ou dos mods (genérico). */
	static Entity hostilMaisPerto(ClientLevel nivel, LocalPlayer jogador, int r) {
		Entity melhor = null;
		double melhorD = (double) r * r;
		for (Entity e : nivel.entitiesForRendering()) {
			if (e instanceof Enemy && e instanceof LivingEntity vivo && vivo.isAlive() && !e.isSpectator()) {
				double d = e.distanceToSqr(jogador);
				if (d <= melhorD) {
					melhorD = d;
					melhor = e;
				}
			}
		}
		return melhor;
	}

	private static void fugir(Minecraft mc, LocalPlayer jogador, Entity alvo) {
		// preso: andou menos de 1 bloco nos últimos 20 tiques de fuga (o canto, a parede alta); a direção de antes fica proibida
		boolean preso = false;
		if (fugaSeguida >= PRESO_EM && fugaDe != null && jogador.position().distanceTo(fugaDe) < 1.0) {
			preso = true;
		}
		if (fugaSeguida % PRESO_EM == 0 || preso) {
			fugaDe = jogador.position();
		}
		float[] yaws = Rumo.fuga(alvo.getX() - jogador.getX(), alvo.getZ() - jogador.getZ());
		float escolhido = Rumo.escolherFuga(yaws, yawDaFuga, preso, y -> casasLivres(mc.level, jogador, y, CASAS_DA_FUGA), CASAS_DA_FUGA);
		if (preso) {
			presos++;
			fugaSeguida = 0;
		}
		fugaSeguida++;
		yawDaFuga = escolhido;
		jogador.setYRot(escolhido);
		jogador.setXRot(0);
		double[] d = Rumo.adiante(escolhido);
		boolean pular = jogador.onGround() && (jogador.horizontalCollision || degrau(mc.level, jogador, d));
		EntradaDoRoteiro.pedir(mc, 1, 0, pular, true);
	}

	private static void bater(Minecraft mc, LocalPlayer jogador, Entity alvo) {
		olharPara(jogador, alvo);
		mc.gameMode.attack(jogador, alvo);
		jogador.swing(InteractionHand.MAIN_HAND);
		golpes++;
	}

	private static void olharPara(LocalPlayer jogador, Entity alvo) {
		Vec3 olho = jogador.getEyePosition();
		Vec3 centro = alvo.getBoundingBox().getCenter();
		jogador.setYRot(Rumo.yawPara(centro.x - olho.x, centro.z - olho.z));
		jogador.setXRot(Rumo.pitchPara(centro.x - olho.x, centro.y - olho.y, centro.z - olho.z));
	}

	/**
	 * As casas livres em linha na direção do yaw, de 0 a {@code max}: cada uma passável (o pé e a cabeça livres com o chão até 3 abaixo e
	 * sem líquido, ou um degrau de 1 bloco com dois livres em cima); a primeira que não passa encerra a conta.
	 */
	static int casasLivres(Level nivel, LocalPlayer jogador, float yaw, int max) {
		double[] d = Rumo.adiante(yaw);
		for (int casa = 1; casa <= max; casa++) {
			BlockPos pe = BlockPos.containing(jogador.getX() + d[0] * casa, jogador.getY() + 0.1, jogador.getZ() + d[1] * casa);
			if (!passavel(nivel, pe)) {
				return casa - 1;
			}
		}
		return max;
	}

	/** O obstáculo de 1 bloco logo à frente (a 0,9 bloco), com dois livres em cima: pular. */
	static boolean degrau(Level nivel, LocalPlayer jogador, double[] adiante) {
		BlockPos pe = BlockPos.containing(jogador.getX() + adiante[0] * 0.9, jogador.getY() + 0.1, jogador.getZ() + adiante[1] * 0.9);
		return !vazio(nivel, pe) && vazio(nivel, pe.above()) && vazio(nivel, pe.above(2));
	}

	private static boolean passavel(Level nivel, BlockPos pe) {
		if (vazio(nivel, pe) && vazio(nivel, pe.above())) {
			boolean chao = false;
			for (int i = 1; i <= 3 && !chao; i++) {
				chao = !vazio(nivel, pe.below(i));
			}
			return chao && nivel.getFluidState(pe).isEmpty() && nivel.getFluidState(pe.below()).isEmpty();
		}
		// o degrau de 1 bloco: o pé bate, e em cima dele há dois livres
		return !vazio(nivel, pe) && vazio(nivel, pe.above()) && vazio(nivel, pe.above(2)) && nivel.getFluidState(pe.above()).isEmpty();
	}

	private static boolean vazio(Level nivel, BlockPos pos) {
		return nivel.getBlockState(pos).getCollisionShape(nivel, pos).isEmpty();
	}

	private static void escrever(LocalPlayer jogador, String acao, Entity alvo) {
		if (csv == null) {
			return;
		}
		double dist = alvo == null ? -1 : jogador.distanceTo(alvo);
		float vida = jogador.getHealth();
		vidaMin = Math.min(vidaMin, vida);
		if (dist >= 0) {
			if (distanciaInicial < 0) {
				distanciaInicial = dist;
			}
			distanciaFinal = dist;
			distanciaMin = Math.min(distanciaMin, dist);
			distanciaMax = Math.max(distanciaMax, dist);
			distanciaSoma += dist;
			distancias++;
		}
		String linha = String.format(Locale.ROOT, "%d,%s,%s,%.2f,%.2f,%.2f,%.1f,%s,%s,%s,%s,%s,%s,%d", tique, modo == null ? "" : modo.name()
				.toLowerCase(Locale.ROOT), acao, jogador.getX(), jogador.getY(), jogador.getZ(), vida,
				alvo == null ? "" : String.valueOf(alvo.getId()), alvo == null ? "" : EntityType.getKey(alvo.getType()).toString(),
				alvo == null ? "" : f(alvo.getX()), alvo == null ? "" : f(alvo.getY()), alvo == null ? "" : f(alvo.getZ()),
				alvo == null ? "" : f(dist), golpes);
		try {
			csv.write(linha);
			csv.newLine();
			if (tique % 20 == 0) {
				csv.flush();
			}
		} catch (IOException e) {
			DevilsDenDev.LOGGER.warn("[jogador de teste] não deu para escrever o CSV", e);
		}
	}

	private static String resumo() {
		StringBuilder sb = new StringBuilder();
		sb.append("nome=").append(nome).append('\n');
		sb.append("modos=").append(String.join(", ", MODOS)).append('\n');
		sb.append("tiques=").append(tique).append('\n');
		sb.append("segundos=").append(f(tique / 20.0)).append('\n');
		sb.append("tiques_com_alvo=").append(tiquesComAlvo).append('\n');
		sb.append("tiques_fugindo=").append(tiquesFugindo).append('\n');
		sb.append("fuga_presa=").append(presos).append('\n');
		sb.append("golpes=").append(golpes).append('\n');
		sb.append("distancia_inicial=").append(distancias == 0 ? "" : f(distanciaInicial)).append('\n');
		sb.append("distancia_final=").append(distancias == 0 ? "" : f(distanciaFinal)).append('\n');
		sb.append("distancia_min=").append(distancias == 0 ? "" : f(distanciaMin)).append('\n');
		sb.append("distancia_media=").append(distancias == 0 ? "" : f(distanciaSoma / distancias)).append('\n');
		sb.append("distancia_max=").append(distancias == 0 ? "" : f(distanciaMax)).append('\n');
		sb.append("vida_min=").append(vidaMin == Float.MAX_VALUE ? "" : f(vidaMin)).append('\n');
		sb.append("mortes=").append(mortes).append('\n');
		return sb.toString();
	}

	private static String f(double v) {
		return String.format(Locale.ROOT, "%.2f", v);
	}

	private static void registrar(String mensagem) {
		DevilsDenDev.LOGGER.info("[jogador de teste] {}", mensagem);
	}
}
