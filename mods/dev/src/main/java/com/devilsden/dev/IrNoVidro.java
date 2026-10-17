package com.devilsden.dev;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.ruinas.bloco.VidroQuebravel;
import com.devilsden.ruinas.bloco.VidroQuebravel.Estagio;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuebraDoVidro;
import com.devilsden.ruinas.cidade.VidroNaConstrucao;
import com.devilsden.ruinas.cidade.VidroNaConstrucao.Vidro;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A câmera, a contagem e o golpe do vidro (a atualização de variação, a frente 2G, 17/10/2026), com os comandos reservados no plano da
 * variação (§9.5):
 * <pre>
 * /dd vidro ir ESTAGIO INDICE VISTA DIST ALT [TIPO]   a câmera a DIST blocos do INDICE-ésimo vidro mais perto no ESTAGIO (inteiro, trincado,
 *                                                     furado, metade, estilhacado), ALT acima dele, pela conta (o VidroNaConstrucao nos
 *                                                     desenhos dos prédios; o mesmo do mundo); TIPO (opcional): o tipo do prédio (casa,
 *                                                     sobrado, loja, torre, edificio...), fume (só o vidro fumê) ou abrigo (o vidro do
 *                                                     ponto de ônibus da metrópole)
 * /dd vidro contar RAIO                               os vidros dos prédios a até RAIO: por material e estágio, a forma mais comum (o
 *                                                     estágio e o ponto) e as fachadas com 6 ou mais quebrados toda numa forma (chat e log)
 * /dd vidro golpe X Y Z | mira                        um golpe na vidraça do bloco (ou na que a câmera mira): o ponto pela mira de quem
 *                                                     manda, o sorteio pelo lugar (a mesma foto em todo mundo novo); o antes e o depois no log
 * </pre>
 * VISTA (a de /dd coleta ir): frente (de fora do prédio, olhando o vidro), tras (de dentro), lado, outro_lado, diagonal, diagonal_tras e
 * cima. Procura nos prédios a até 600 blocos.
 */
public final class IrNoVidro {
	private static final int ALCANCE = 600;

	private IrNoVidro() {
	}

	/** Os comandos. */
	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("vidro")
				.then(Commands.literal("ir").then(Commands.argument("estagio", StringArgumentType.word())
						.then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista", StringArgumentType.word())
								.then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600))
										.then(Commands.argument("altura", IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, null))
												.then(Commands.argument("tipo", StringArgumentType.word())
														.executes(c -> ir(c, StringArgumentType.getString(c, "tipo"))))))))))
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000)).executes(IrNoVidro::contar)))
				.then(Commands.literal("golpe")
						.then(Commands.literal("mira").executes(c -> golpe(c, null)))
						.then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(c -> golpe(c, BlockPosArgument.getLoadedBlockPos(c, "pos")))))));
	}

	/** Um vidro do mundo pela conta: onde, a frente (o rumo para fora: 0 norte, 1 leste, 2 sul, 3 oeste), o vidro e o prédio (ou null). */
	record Achado(int x, int y, int z, int rumo, Vidro vidro, Predio predio) {
		double distancia(double px, double pz) {
			return Math.hypot(this.x + 0.5 - px, this.z + 0.5 - pz);
		}
	}

	/** Os vidros dos prédios a até 'raio' de (px, pz), prédio a prédio (o filtro: o tipo do prédio, ou null). */
	static List<Achado> vidros(Rodovias r, int px, int pz, int raio, Predio.Tipo tipo) {
		List<Achado> l = new ArrayList<>();
		Set<Long> vistos = new HashSet<>();
		for (Planta pl : r.plantasPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			for (Predio p : pl.predios()) {
				if (tipo != null && p.tipo() != tipo || !vistos.add(p.semente()) || distancia(p, px, pz) > raio) {
					continue;
				}
				daPlanta(r, pl, p, l);
			}
		}
		return l;
	}

	static void daPlanta(Rodovias r, Planta pl, Predio p, List<Achado> l) {
		Volume v = r.volume(p, pl.explosoes());
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Vidro vd = VidroNaConstrucao.daPeca(v, x, y, z, p.semente(), p.estado());
					if (vd == null) {
						continue;
					}
					// a frente: o lado de fora (a metade do prédio de que o vidro está mais perto)
					int rumo = vd.emX() ? (2 * z < v.profundidade - 1 ? 0 : 2) : (2 * x < v.largura - 1 ? 3 : 1);
					l.add(new Achado(p.x0() + x, p.piso() + y, p.z0() + z, rumo, vd, p));
				}
			}
		}
	}

	/** Os vidros dos abrigos dos pontos de ônibus das cidades a até 'raio' (o rumo: a rua, a frente do abrigo). */
	static List<Achado> abrigos(Rodovias r, int px, int pz, int raio) {
		List<Achado> l = new ArrayList<>();
		for (Povoado c : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 2)) {
			if (c.tipo() != Povoados.Tipo.METROPOLE && c.tipo() != Povoados.Tipo.VILA || c.distancia(px, pz) > raio + c.raio()) {
				continue;
			}
			for (Sinalizacao.Objeto o : r.sinalizacao(c).objetos()) {
				if (o.tipo() != Sinalizacao.Tipo.PONTO_METROPOLE || Math.hypot(o.x() - px, o.z() - pz) > raio) {
					continue;
				}
				for (Sinalizacao.Bloco b : o.blocos()) {
					if (b.coisa() == Sinalizacao.Coisa.VIDRO_SUJO || b.coisa() == Sinalizacao.Coisa.VIDRO_QUEBRADO) {
						// o eixo do vidro do abrigo é o do Mobiliario.estado (o rumo dá o eixo: ímpar corre ao longo do x)
						boolean emX = (b.rumo() & 1) == 1;
						Vidro vd = VidroNaConstrucao.doAbrigo(b.coisa() == Sinalizacao.Coisa.VIDRO_QUEBRADO, emX, b.x(), b.y(), b.z());
						l.add(new Achado(b.x(), b.y(), b.z(), o.rumo() & 3, vd, null));
					}
				}
			}
		}
		return l;
	}

	private static double distancia(Predio p, int px, int pz) {
		double dx = Math.max(0, Math.max(p.x0() - px, px - p.x1()));
		double dz = Math.max(0, Math.max(p.z0() - pz, pz - p.z1()));
		return Math.hypot(dx, dz);
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String tipo) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Estagio estagio = estagio(StringArgumentType.getString(ctx, "estagio"));
		if (estagio == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] o estágio: inteiro, trincado, furado, metade ou estilhacado"));
			return 0;
		}
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		boolean soFume = "fume".equals(tipo);
		List<Achado> l;
		if ("abrigo".equals(tipo)) {
			l = abrigos(r, px, pz, ALCANCE);
		} else {
			Predio.Tipo t = null;
			if (tipo != null && !soFume) {
				try {
					t = Predio.Tipo.valueOf(tipo.toUpperCase(Locale.ROOT));
				} catch (IllegalArgumentException e) {
					ctx.getSource().sendFailure(Component.literal("[dd] o tipo: o do prédio (casa, loja, torre...), fume ou abrigo"));
					return 0;
				}
			}
			l = vidros(r, px, pz, ALCANCE, t);
		}
		l.removeIf(a -> a.vidro().estagio() != estagio || soFume && !a.vidro().fume());
		l.sort(Comparator.comparingDouble(a -> a.distancia(px + 0.5, pz + 0.5)));
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		if (indice >= l.size()) {
			String falha = String.format(Locale.ROOT, "[dd] só há %d vidros %s%s a até %d blocos", l.size(), nome(estagio),
					tipo == null ? "" : " (" + tipo + ")", ALCANCE);
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Achado a = l.get(indice);
		float yaw = new float[] {180, 270, 0, 90}[a.rumo()];
		String texto = String.format(Locale.ROOT, "o vidro %s%s, o ponto %d, em (%d, %d, %d), %s", nome(a.vidro().estagio()),
				a.vidro().fume() ? " fumê" : "", a.vidro().ponto(), a.x(), a.y(), a.z(), a.predio() == null ? "no abrigo do ponto de ônibus"
						: String.format(Locale.ROOT, "no prédio %s de estado %.2f", a.predio().tipo().name().toLowerCase(Locale.ROOT), a.predio().estado()));
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x() + 0.5, a.y(), a.z() + 0.5}, yaw, texto,
				"vidro " + nome(estagio) + " " + indice + (tipo == null ? "" : " " + tipo));
	}

	private static Estagio estagio(String nome) {
		for (Estagio e : Estagio.values()) {
			if (e.getSerializedName().equals(nome)) {
				return e;
			}
		}
		return null;
	}

	private static String nome(Estagio e) {
		return e.getSerializedName();
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		List<Achado> l = vidros(r, centro.getX(), centro.getZ(), raio, null);
		Map<String, Integer> porEstagio = new TreeMap<>();
		Map<String, Integer> formas = new HashMap<>();
		Map<String, List<Vidro>> fachadas = new HashMap<>();
		int quebrados = 0;
		for (Achado a : l) {
			Vidro v = a.vidro();
			porEstagio.merge((v.fume() ? "fume " : "comum ") + nome(v.estagio()), 1, Integer::sum);
			if (v.estagio() == Estagio.INTEIRO) {
				continue;
			}
			quebrados++;
			formas.merge(nome(v.estagio()) + "@" + v.ponto(), 1, Integer::sum);
			fachadas.computeIfAbsent(a.predio().semente() + (v.emX() ? " z" + a.z() : " x" + a.x()), k -> new ArrayList<>()).add(v);
		}
		int maisComum = formas.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		int comSeis = 0;
		int todaNumaForma = 0;
		for (List<Vidro> f : fachadas.values()) {
			if (f.size() >= 6) {
				comSeis++;
				Set<String> s = new HashSet<>();
				f.forEach(v -> s.add(nome(v.estagio()) + "@" + v.ponto()));
				todaNumaForma += s.size() == 1 ? 1 : 0;
			}
		}
		List<Achado> abrigos = abrigos(r, centro.getX(), centro.getZ(), raio);
		Map<String, Integer> doAbrigo = new TreeMap<>();
		abrigos.forEach(a -> doAbrigo.merge(nome(a.vidro().estagio()), 1, Integer::sum));
		String texto = String.format(Locale.ROOT, "[dd] vidro contar (raio %d): %d vidros, %d não inteiros; %s; a forma mais comum %.1f%% dos não inteiros "
				+ "(teto 40%%); %d fachadas com 6 ou mais quebrados, %d toda numa forma; os abrigos: %s; %.1f s", raio, l.size(), quebrados, porEstagio,
				100.0 * maisComum / Math.max(1, quebrados), comSeis, todaNumaForma, doAbrigo, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int golpe(CommandContext<CommandSourceStack> ctx, BlockPos dado) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel mundo = jogador.serverLevel();
		BlockPos pos = dado;
		HitResult mira = jogador.pick(dado == null ? 24.0 : 64.0, 1.0F, false);
		if (pos == null) {
			if (!(mira instanceof BlockHitResult b) || b.getType() != HitResult.Type.BLOCK) {
				ctx.getSource().sendFailure(Component.literal("[dd] a câmera não mira nenhum bloco"));
				return 0;
			}
			pos = b.getBlockPos();
		}
		BlockState antes = mundo.getBlockState(pos);
		if (!(antes.getBlock() instanceof VidroQuebravel)) {
			String falha = "[dd] o bloco em " + pos.toShortString() + " não é uma vidraça: " + antes;
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		boolean emX = antes.getValue(VidroQuebravel.EIXO) == Direction.Axis.X;
		double[] uv = {8, 8};
		if (mira instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK && b.getBlockPos().equals(pos)) {
			Vec3 h = b.getLocation();
			uv = QuebraDoVidro.noModelo(h.x, h.y, h.z, pos.getX(), pos.getY(), pos.getZ(), emX);
		}
		Estagio de = antes.getValue(VidroQuebravel.ESTAGIO);
		BlockState depois = VidroQuebravel.golpear(mundo, pos, antes, uv[0], uv[1], false, QuebraDoVidro.dadoDoLugar(pos.asLong(), de, 0));
		String agora = depois.getBlock() instanceof VidroQuebravel ? nome(depois.getValue(VidroQuebravel.ESTAGIO)) + ", o ponto "
				+ depois.getValue(VidroQuebravel.PONTO) : "o vão (o vidro sumiu)";
		String texto = String.format(Locale.ROOT, "[dd] vidro golpe em (%d, %d, %d), o acerto (%.1f, %.1f) px: %s -> %s", pos.getX(), pos.getY(), pos.getZ(),
				uv[0], uv[1], nome(de), agora);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
