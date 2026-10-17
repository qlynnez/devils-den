package com.devilsden.dev;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.Placa;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Os comandos do mobiliário das ruas (o ajuste do M4a), debaixo de {@code /dd}:
 * <pre>
 * /dd mobiliario RAIO NOME                   o mobiliário a até RAIO blocos, pela conta (sem gerar terreno), em
 *                                            saida/NOME/mobiliario.json: por tipo e por estado
 * /dd ir_rua TIPO INDICE VISTA DIST ALT      a câmera a DIST blocos da peça (a INDICE-ésima mais perto do TIPO),
 *                                            ALT blocos acima do pé dela, olhando para ela
 * /dd comparar_pare INDICE                   ao lado da INDICE-ésima PARE inteira mais perto, põe a outra PARE (a do
 *                                            mundo é a escrita, STOP, desde 07/10/2026; a outra, a sem palavra), com a
 *                                            mesma ferrugem, e leva a câmera para a frente das duas
 * /dd placas TIPO                            o mostruário da ferrugem: 6 placas do TIPO (ferrugem 1, 2, 3 e as mesmas
 *                                            furadas) 8 blocos à frente, e a câmera de frente para elas
 * </pre>
 * TIPO: semaforo (um poste), semaforo_caido, semaforo_torto (a cabeça torta ou o poste amassado),
 * semaforo_amassado, semaforo_estrutura (só a estrutura de ferro), semaforo_braco (com o braço sobre a rua),
 * cruzamento (o meio de um cruzamento com semáforo), faixa (a de pedestre), pare, pedestre, atencao,
 * atencao_rodovia, pare_rodovia, ponto_metropole (o abrigo), ponto_vila (a placa), bicicletario (o das vilas) e
 * bicicletario_torto (algum arco torto ou caído). Desde as juntas do poste (07/10/2026): semaforo_partida (o braço
 * com a ponta partida), semaforo_caido_toco (o caído partido no toco), ponto_estrutura (o abrigo só com os pilares e a
 * viga) e os postes de luz das rodovias, das ruas e das avenidas pelo estado (PostesDeLuz): poste_inteiro (o cotovelo,
 * o braço e a luminária pendurada; a frente é o lado da pista), poste_caido, poste_toco e poste_batido.
 * VISTA, em volta da peça: frente (na frente dela, olhando para ela: a placa e o semáforo olham para quem
 * chega; o abrigo, para a rua; a faixa, para fora do cruzamento), tras, esquerda, direita, diagonal (frente
 * e direita), diagonal_esquerda e cima (de cima, olhando para baixo).
 * O mobiliário só nasce no chunk gerado depois do mod: a conta acha também o que ainda não foi construído.
 * Procura a até 1.500 blocos e, se não achar o bastante, a até 4.000.
 */
final class ComandosRuas {
	/** Uma peça e a distância dela até quem chamou. */
	private record Achado(Objeto objeto, double distancia) {
	}

	private ComandosRuas() {
	}

	/** As peças a até 'raio' blocos de (px, pz), da mais perto à mais longe (sem repetir a mesma sinalização). */
	private static List<Achado> perto(Rodovias rodovias, int px, int pz, int raio) {
		List<Achado> achados = new ArrayList<>();
		Set<Sinalizacao> vistas = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		for (Sinalizacao s : rodovias.sinalizacoesPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			if (!vistas.add(s)) {
				continue;
			}
			for (Objeto o : s.objetos()) {
				double d = Math.hypot(o.x() + 0.5 - px, o.z() + 0.5 - pz);
				if (d <= raio) {
					achados.add(new Achado(o, d));
				}
			}
		}
		achados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return achados;
	}

	private static boolean passa(Objeto o, String filtro) {
		String e = o.estado();
		return switch (filtro) {
			case "semaforo" -> o.tipo() == Tipo.SEMAFORO;
			case "semaforo_caido" -> o.tipo() == Tipo.SEMAFORO && e.startsWith("caido");
			case "semaforo_torto" -> o.tipo() == Tipo.SEMAFORO && (e.startsWith("torto") || e.startsWith("amassado"));
			case "semaforo_amassado" -> o.tipo() == Tipo.SEMAFORO && e.startsWith("amassado");
			case "semaforo_estrutura" -> o.tipo() == Tipo.SEMAFORO && e.startsWith("estrutura");
			case "semaforo_braco" -> o.tipo() == Tipo.SEMAFORO && e.contains("braço") && (e.startsWith("apagado") || e.startsWith("torto"));
			case "cruzamento" -> o.tipo() == Tipo.CRUZAMENTO;
			case "faixa" -> o.tipo() == Tipo.FAIXA;
			case "pare" -> o.tipo() == Tipo.PARE;
			case "pedestre" -> o.tipo() == Tipo.PEDESTRE;
			case "atencao" -> o.tipo() == Tipo.ATENCAO;
			case "atencao_rodovia" -> o.tipo() == Tipo.ATENCAO && (e.contains("entrada") || e.contains("antes"));
			case "pare_rodovia" -> o.tipo() == Tipo.PARE && e.contains("rodovia");
			case "ponto_metropole" -> o.tipo() == Tipo.PONTO_METROPOLE;
			case "ponto_vila" -> o.tipo() == Tipo.PONTO_VILA;
			case "bicicletario" -> o.tipo() == Tipo.BICICLETARIO;
			case "bicicletario_torto" -> o.tipo() == Tipo.BICICLETARIO && !e.startsWith("inteiro");
			case "semaforo_partida" -> o.tipo() == Tipo.SEMAFORO && tem(o, Coisa.BRACO, JuntasDoPoste.Forma.PARTIDA);
			case "semaforo_caido_toco" -> o.tipo() == Tipo.SEMAFORO && tem(o, Coisa.POSTE_CAIDO, JuntasDoPoste.Forma.CAIDO_PARTIDO);
			case "ponto_estrutura" -> o.tipo() == Tipo.PONTO_METROPOLE && e.equals("estrutura");
			// a placa de dê a preferência das bocas da rotatória (07/10/2026)
			case "preferencia" -> o.tipo() == Tipo.PREFERENCIA;
			default -> false;
		};
	}

	/** A peça tem um bloco dessa coisa nessa forma das juntas do poste? */
	private static boolean tem(Objeto o, Coisa coisa, JuntasDoPoste.Forma forma) {
		for (Bloco b : o.blocos()) {
			if (b.coisa() == coisa && b.estado() == forma.ordinal()) {
				return true;
			}
		}
		return false;
	}

	/** O que a câmera procura: o pé, o rumo da frente, a altura do meio acima do pé, o texto e a distância até quem chamou. */
	private record Alvo(int x, int y, int z, int rumo, double meio, String texto, double distancia) {
	}

	/**
	 * O estado do poste de luz pedido (poste_inteiro, poste_caido, poste_toco, poste_batido; e os da rede da rodovia, 17/10/2026: poste_torto,
	 * poste_inclinado, poste_sem_cruzeta), ou null.
	 */
	private static PostesDeLuz.Estado estadoDoPoste(String filtro) {
		return switch (filtro) {
			case "poste_inteiro" -> PostesDeLuz.Estado.INTEIRO;
			case "poste_caido" -> PostesDeLuz.Estado.CAIDO;
			case "poste_toco" -> PostesDeLuz.Estado.TOCO;
			case "poste_batido" -> PostesDeLuz.Estado.BATIDO;
			case "poste_torto" -> PostesDeLuz.Estado.TORTO;
			case "poste_inclinado" -> PostesDeLuz.Estado.INCLINADO;
			case "poste_sem_cruzeta" -> PostesDeLuz.Estado.SEM_CRUZETA;
			default -> null;
		};
	}

	/**
	 * Os alvos a até 'raio' do TIPO, da mais perto à mais longe: as peças do mobiliário ou, para os postes de luz, os
	 * postes das rodovias, das ruas e das avenidas por perto (a conta do PostesDeLuz; o pé fica um acima do asfalto).
	 */
	private static List<Alvo> alvos(Rodovias rodovias, String filtro, int px, int pz, int raio) {
		List<Alvo> alvos = new ArrayList<>();
		PostesDeLuz.Estado estado = estadoDoPoste(filtro);
		if (estado != null) {
			Set<Long> vistos = new HashSet<>();
			for (Trecho t : rodovias.trechosPerto(px - raio, pz - raio, px + raio, pz + raio)) {
				if (!vistos.add(t.semente())) {
					continue;
				}
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, rodovias.desgaste())) {
					double d = Math.hypot(p.x() + 0.5 - px, p.z() + 0.5 - pz);
					if (p.estado() == estado && d <= raio) {
						int y = (int) Math.floor(rodovias.greide().altura(t, p.estacao())) + 1;
						String via = t.rua() ? t.via().name().toLowerCase(Locale.ROOT) : "rodovia";
						alvos.add(new Alvo(p.x(), y, p.z(), Sinalizacao.rumo(-p.foraX(), -p.foraZ()), estado == PostesDeLuz.Estado.INTEIRO ? 4.0 : 1.0,
								"poste de luz " + estado.name().toLowerCase(Locale.ROOT) + " (" + via + ", " + p.feitio().name().toLowerCase(Locale.ROOT) + ")", d));
					}
				}
			}
		} else {
			for (Achado a : perto(rodovias, px, pz, raio)) {
				Objeto o = a.objeto();
				if (passa(o, filtro)) {
					// o meio da peça: a cabeça do semáforo, a chapa da placa, o banco do abrigo, o chão da faixa
					double meio = switch (o.tipo()) {
						case SEMAFORO -> filtro.equals("semaforo_caido_toco") ? 0.5 : 3.0;
						case FAIXA, CRUZAMENTO -> 0.0;
						case PONTO_METROPOLE -> 1.5;
						case BICICLETARIO -> 0.5;
						default -> 2.0;
					};
					alvos.add(new Alvo(o.x(), o.y(), o.z(), o.rumo(), meio, o.tipo().name().toLowerCase(Locale.ROOT) + " " + o.estado() + ", "
							+ o.blocos().size() + " blocos", a.distancia()));
				}
			}
		}
		alvos.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return alvos;
	}

	static int irRua(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		String filtro = StringArgumentType.getString(ctx, "tipo");
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		List<Alvo> passam = new ArrayList<>();
		int alcance = 0;
		for (int busca : new int[] {1500, 4000}) {
			alcance = busca;
			passam = alvos(rodovias, filtro, px, pz, busca);
			if (passam.size() > indice) {
				break;
			}
		}
		if (passam.size() <= indice) {
			String falha = "[dd] só há " + passam.size() + " (" + filtro + ") a até " + alcance + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Alvo o = passam.get(indice);
		int[] f = Sinalizacao.passo(o.rumo());
		// a direita de quem olha na direção da frente
		double dx = -f[1];
		double dz = f[0];
		double[] para = switch (vista) {
			case "frente" -> new double[] {f[0], f[1]};
			case "tras" -> new double[] {-f[0], -f[1]};
			case "direita" -> new double[] {dx, dz};
			case "esquerda" -> new double[] {-dx, -dz};
			case "diagonal" -> new double[] {(f[0] + dx) / Math.sqrt(2), (f[1] + dz) / Math.sqrt(2)};
			case "diagonal_esquerda" -> new double[] {(f[0] - dx) / Math.sqrt(2), (f[1] - dz) / Math.sqrt(2)};
			default -> new double[] {0, 0};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		double alvoX = o.x() + 0.5;
		double alvoZ = o.z() + 0.5;
		double alvoY = o.y() + o.meio();
		double camX = alvoX + para[0] * distancia;
		double camZ = alvoZ + para[1] * distancia;
		double camY = o.y() + IntegerArgumentType.getInteger(ctx, "altura");
		camY = Math.max(camY, rodovias.greide().chaoEm((int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		double horizontal = Math.hypot(alvoX - camX, alvoZ - camZ);
		boolean deCima = vista.equals("cima");
		float pitch = deCima ? 90 : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = deCima ? 0 : (float) Math.toDegrees(Math.atan2(-(alvoX - camX), alvoZ - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] rua (%s) %d: %s em (%d, %d, %d), olhando para %s", filtro, indice, o.texto(), o.x(), o.y(),
				o.z(), new String[] {"norte", "leste", "sul", "oeste"}[o.rumo() & 3]);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A outra PARE ao lado da que está no mundo, para a foto: desde 07/10/2026 a do mundo é a escrita (STOP,
	 * Sinalizacao.PARE_COM_PALAVRA), e a outra é a sem palavra; com a mesma ferrugem e a mesma furada. Escreve
	 * no mundo de teste: a placa, e o concreto debaixo dela se o chão for a laje da calçada.
	 */
	static int compararPare(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		Rodovias rodovias = Rodovias.de(level);
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<Objeto> inteiras = new ArrayList<>();
		for (Achado a : perto(rodovias, jogador.getBlockX(), jogador.getBlockZ(), 1500)) {
			if (a.objeto().tipo() == Tipo.PARE && a.objeto().estado().startsWith("inteira")) {
				inteiras.add(a.objeto());
			}
		}
		if (inteiras.size() <= indice) {
			ctx.getSource().sendFailure(Component.literal("[dd] só há " + inteiras.size() + " PARE inteiras a até 1500 blocos"));
			return 0;
		}
		Objeto o = inteiras.get(indice);
		int[] f = Sinalizacao.passo(o.rumo());
		// a escrita fica AO LADO (1 bloco na perpendicular da frente: as duas olham para o mesmo lado e a câmera vê
		// as duas; ⛑ 06/10/2026, 2 blocos atrás da frente, uma escondia a outra), do lado mais alto (a calçada fica
		// acima do asfalto)
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int x = o.x() - f[1];
		int z = o.z() + f[0];
		if (level.getHeight(Heightmap.Types.WORLD_SURFACE, o.x() + f[1], o.z() - f[0]) > level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z)) {
			x = o.x() + f[1];
			z = o.z() - f[0];
		}
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		while (topo > o.y() - 3 && !level.getBlockState(pos.set(x, topo, z)).isFaceSturdy(level, pos, Direction.UP)
				&& !level.getBlockState(pos).is(BlocosRuinas.LAJE_DE_CALCADA)) {
			topo--;
		}
		if (level.getBlockState(pos.set(x, topo, z)).is(BlocosRuinas.LAJE_DE_CALCADA)) {
			level.setBlock(pos, BlocosRuinas.CONCRETO.defaultBlockState(), 3);
		}
		level.setBlock(pos.set(x, topo + 1, z), Blocks.AIR.defaultBlockState(), 3);
		// a mesma ferrugem e a mesma furada da do mundo (o bloco da placa inteira, um acima do pé)
		Sinalizacao.Bloco daPlaca = o.blocos().stream().filter(b -> b.coisa().placa() && b.estado() == Sinalizacao.PLACA_INTEIRA).findFirst()
				.orElse(null);
		Block outra = Sinalizacao.PARE_COM_PALAVRA ? BlocosRuinas.PLACA_PARE : BlocosRuinas.PLACA_PARE_ESCRITA;
		level.setBlock(pos.set(x, topo + 2, z), outra.defaultBlockState()
				.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue((o.rumo() + 2) & 3))
				.setValue(Placa.FERRUGEM, daPlaca == null ? 1 : Math.max(1, Math.min(3, daPlaca.ferrugem())))
				.setValue(Placa.FURADA, daPlaca != null && daPlaca.marca()), 3);
		// a câmera na frente das duas, olhando para o meio delas
		double meioX = (o.x() + x) / 2.0 + 0.5;
		double meioZ = (o.z() + z) / 2.0 + 0.5;
		double camX = meioX + f[0] * 6;
		double camZ = meioZ + f[1] * 6;
		double camY = o.y() + 1;
		float yaw = (float) Math.toDegrees(Math.atan2(-(meioX - camX), meioZ - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, camY, camZ, yaw, (float) Math.toDegrees(Math.atan2(camY + 1.62 - (o.y() + 2.5), 6)));
		String texto = String.format(Locale.ROOT, "[dd] PARE %s em (%d, %d, %d) e a %s em (%d, %d, %d), ferrugem %d%s",
				Sinalizacao.PARE_COM_PALAVRA ? "escrita" : "sem palavra", o.x(), o.y(), o.z(), Sinalizacao.PARE_COM_PALAVRA ? "sem palavra" : "escrita",
				x, topo + 1, z, daPlaca == null ? 1 : daPlaca.ferrugem(), daPlaca != null && daPlaca.marca() ? ", furada" : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * O mostruário da ferrugem das placas (pedido do dono de 07/10/2026): 6 placas do TIPO (pare,
	 * pare_escrita, pedestre, atencao, onibus) em fileira, 8 blocos na frente de quem chamou, de 2 em 2
	 * blocos, da esquerda para a direita: a ferrugem 1, 2 e 3 e, depois, as mesmas furadas. Ficam na altura
	 * de quem chamou, numa faixa de calçada (chamado do alto, o fundo é o céu, sem prédio na frente); a câmera
	 * fica de frente para elas. O desenho da mancha (2 por grau) é o que o blockstate sorteia pela posição.
	 * ⚠ Escreve no mundo de teste.
	 */
	static int placas(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String tipo = StringArgumentType.getString(ctx, "tipo");
		Block bloco = BuiltInRegistries.BLOCK.get(DevilsDenRuinas.id("placa_" + tipo));
		if (!(bloco instanceof Placa)) {
			ctx.getSource().sendFailure(Component.literal("[dd] tipo de placa desconhecido: " + tipo + " (pare, pare_escrita, pedestre, atencao, onibus)"));
			return 0;
		}
		Direction olhar = jogador.getDirection();
		int fx = olhar.getStepX();
		int fz = olhar.getStepZ();
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// à direita de quem olha para (fx, fz) fica (-fz, fx); a faixa de calçada vai de -6 a 6
		for (int lado = -6; lado <= 6; lado++) {
			for (int fundo = 7; fundo <= 9; fundo++) {
				level.setBlock(pos.set(px + fx * fundo - fz * lado, py - 1, pz + fz * fundo + fx * lado), BlocosRuinas.CALCADA.defaultBlockState(), 3);
			}
		}
		for (int i = 0; i < 6; i++) {
			int lado = (i - 3) * 2 + 1;
			int x = px + fx * 8 - fz * lado;
			int z = pz + fz * 8 + fx * lado;
			level.setBlock(pos.set(x, py, z), Blocks.AIR.defaultBlockState(), 3);
			level.setBlock(pos.set(x, py + 1, z), bloco.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, olhar.getOpposite())
					.setValue(Placa.FERRUGEM, 1 + i % 3).setValue(Placa.FURADA, i >= 3), 3);
		}
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		// os olhos (1,62 acima dos pés) quase na altura do meio da chapa (2,5 acima da calçada)
		jogador.teleportTo(level, px + 0.5, py + 0.4, pz + 0.5, olhar.toYRot(), -3.0F);
		String texto = String.format(Locale.ROOT, "[dd] mostruário da placa_%s em (%d, %d, %d): ferrugem 1, 2 e 3, e furada 1, 2 e 3", tipo,
				px + fx * 8, py, pz + fz * 8);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	static int mobiliario(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias rodovias = Rodovias.de(jogador.serverLevel());
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		Map<String, Integer> porTipo = new TreeMap<>();
		Map<String, Map<String, Integer>> porEstado = new TreeMap<>();
		int blocos = 0;
		List<Achado> achados = perto(rodovias, px, pz, raio);
		Set<Sinalizacao> vistas = new HashSet<>();
		int pintadas = 0;
		for (Sinalizacao s : rodovias.sinalizacoesPerto(px - raio, pz - raio, px + raio, pz + raio)) {
			if (vistas.add(s)) {
				for (Sinalizacao.Pintura p : s.pinturas()) {
					pintadas += Math.hypot(p.x() + 0.5 - px, p.z() + 0.5 - pz) <= raio ? 1 : 0;
				}
			}
		}
		for (Achado a : achados) {
			Objeto o = a.objeto();
			String tipo = o.tipo().name().toLowerCase(Locale.ROOT);
			porTipo.merge(tipo, 1, Integer::sum);
			porEstado.computeIfAbsent(tipo, k -> new TreeMap<>()).merge(o.estado(), 1, Integer::sum);
			blocos += o.blocos().size();
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", px, "z", pz));
		json.put("raio", raio);
		json.put("pecas", achados.size());
		json.put("blocos_planejados", blocos);
		json.put("colunas_pintadas", pintadas);
		json.put("pare_com_palavra", Sinalizacao.PARE_COM_PALAVRA);
		json.put("por_tipo", porTipo);
		json.put("por_estado", porEstado);
		try {
			Path pasta = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
			Files.createDirectories(pasta);
			Files.writeString(pasta.resolve("mobiliario.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] não deu para gravar: " + e));
			return 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] mobiliário '%s': %d peças a até %d blocos (%d colunas pintadas), por tipo %s", nome, achados.size(), raio,
				pintadas, porTipo);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
