package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.estrada.EscritorDaPassagem;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.Mobiliario;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A vitrine das juntas do poste (o pedido do dono de 07/10/2026, antes do M4A2: o braço se liga ao poste, e a cabeça do
 * semáforo e a luminária ao braço), debaixo de {@code /dd}:
 * <pre>
 * /dd postes N     põe as peças numa fileira na frente de quem chamou e leva a câmera para a peça N (de 3/4)
 * </pre>
 * As peças (de 0 a 15, da esquerda para a direita, a cada 6 blocos, 10 blocos à frente, numa faixa de calçada com o ar
 * limpo em cima): o poste de luz inteiro, caído, o toco e o batido meio e forte (as peças do PostesDeLuz, como a Estrada
 * escreve); o semáforo com o braço da avenida (a segunda cabeça na abraçadeira e a da ponta), o torto com a ponta partida
 * (a cabeça no chão), só a estrutura (a abraçadeira vazia), o caído partido no toco, o caído arrancado e o sumido (o toco);
 * o abrigo só com a estrutura (os pilares e a viga); e os dos lotes: a luminária da praça no alto do poste, a cruz da
 * igreja, o poste do estacionamento e o poste partido dos lotes (o alto rasgado, com as lascas: o TOCO_DO_POSTE do
 * desenho, desde a revisão de 07/10/2026). As do semáforo e do abrigo passam pela regra do plano (Sinalizacao.ligar) e pelo
 * escritor (Mobiliario.estado). As formas e os desenhos que o blockstate sorteia pela posição variam de peça para peça.
 * Desde as juntas em toda parte (07/10/2026), de 16 a 24, os postes que não são da rua, pelas peças dos escritores (os da
 * rotatória são os da rua, de 0 a 4: Rotatoria.poste usa o PostesDeLuz.pecas): o mastro do aeroporto com a coroa de uma
 * barra e a de duas (uma luminária caída, a abraçadeira vazia), o toco do mastro, o mastro caído com a luminária caída na
 * ponta e a biruta caída (PlantaDoAeroporto.pecas, mais baixos que no aeroporto, para caber na vitrine), a luz de aproximação
 * quebrada, o poste partido da cerca do aeroporto, o totem do metrô caído (o pé arrancado, o cano no chão e o painel) e o
 * mastro da passagem de nível sem o topo (o toco; EscritorDaPassagem.estado).
 * ⚠ Escreve no mundo de teste.
 */
final class VitrineDosPostes {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final String[] NOMES = {"poste de luz inteiro", "poste de luz caído (no toco)", "poste de luz toco", "poste de luz batido (meia)",
			"poste de luz batido (forte)", "semáforo com o braço da avenida", "semáforo torto com a ponta partida", "semáforo só a estrutura",
			"semáforo caído partido no toco", "semáforo caído arrancado", "semáforo sumido (o toco)", "abrigo só a estrutura",
			"luminária da praça no poste", "cruz da igreja", "poste do estacionamento", "poste partido do lote",
			"mastro do aeroporto (a coroa de uma barra)", "mastro do aeroporto (a coroa de duas barras, uma luminária caída)", "mastro do aeroporto toco",
			"mastro do aeroporto caído (a luminária caída na ponta)", "biruta caída", "luz de aproximação quebrada", "poste partido da cerca do aeroporto",
			"totem do metrô caído", "mastro da passagem de nível sem o topo",
			// a rede da rodovia (a atualização de variação, a frente 1E, 17/10/2026)
			"poste de metal da rede inteiro (o isolador)", "poste de metal da rede torto", "poste de madeira inteiro (a cruzeta)",
			"poste de madeira sem a cruzeta", "poste de madeira toco", "poste de madeira caído (no toco)", "poste de madeira inclinado (meia)",
			"poste de madeira batido (forte)"};
	private static final int ESPACO = 6;
	private static final int FRENTE = 10;

	private VitrineDosPostes() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("postes")
				.then(Commands.argument("n", IntegerArgumentType.integer(0, NOMES.length - 1)).executes(VitrineDosPostes::vitrine))));
	}

	/** Uma peça no quadro da vitrine: a (para a direita de quem olha), y, f (para a frente) e o bloco. */
	private record Posto(int a, int y, int f, BlockState estado) {
	}

	/** O quadro: a frente (fx, fz) e a direita (-fz, fx) de quem chamou. */
	private record Quadro(int px, int py, int pz, int fx, int fz) {
		int x(int a, int f) {
			return this.px + this.fx * f - this.fz * a;
		}

		int z(int a, int f) {
			return this.pz + this.fz * f + this.fx * a;
		}

		/** O rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste) de um passo (da, df) no quadro. */
		int rumo(int da, int df) {
			return Sinalizacao.rumo(this.fx * df - this.fz * da, this.fz * df + this.fx * da);
		}
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		Direction olhar = jogador.getDirection();
		Quadro q = new Quadro(jogador.getBlockX(), jogador.getBlockY(), jogador.getBlockZ(), olhar.getStepX(), olhar.getStepZ());
		int largura = NOMES.length * ESPACO;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// a faixa de calçada e o ar limpo em cima (de 8 blocos de altura)
		for (int a = -4; a <= largura; a++) {
			for (int f = FRENTE - 4; f <= FRENTE + 6; f++) {
				level.setBlock(pos.set(q.x(a, f), q.py() - 1, q.z(a, f)), BlocosRuinas.CALCADA.defaultBlockState(), FLAGS);
				for (int y = 0; y < 9; y++) {
					level.setBlock(pos.set(q.x(a, f), q.py() + y, q.z(a, f)), Blocks.AIR.defaultBlockState(), FLAGS);
				}
			}
		}
		for (int i = 0; i < NOMES.length; i++) {
			for (Posto p : pecas(q, i)) {
				int a = i * ESPACO + p.a();
				level.setBlock(pos.set(q.x(a, FRENTE + p.f()), q.py() + p.y(), q.z(a, FRENTE + p.f())), p.estado(), FLAGS);
			}
		}
		// a câmera: de 3/4, da frente e da esquerda, 7 blocos para trás e 5 acima do pé da peça N
		int a = n * ESPACO;
		double alvoX = q.x(a, FRENTE) + 0.5;
		double alvoZ = q.z(a, FRENTE) + 0.5;
		double camX = q.x(a - 5, FRENTE - 6) + 0.5;
		double camZ = q.z(a - 5, FRENTE - 6) + 0.5;
		double camY = q.py() + 4;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvoX - camX), alvoZ - camZ));
		float pitch = (float) Math.toDegrees(Math.atan2(camY + 1.62 - (q.py() + 3), Math.hypot(alvoX - camX, alvoZ - camZ)));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] vitrine das juntas do poste (%d peças); a câmera na %d: %s, em (%d, %d, %d)", NOMES.length, n,
				NOMES[n], q.x(a, FRENTE), q.py(), q.z(a, FRENTE));
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** As peças da vitrine i, no quadro (o pé em a 0, f 0, y 0). */
	private static List<Posto> pecas(Quadro q, int i) {
		List<Posto> pecas = new ArrayList<>();
		switch (i) {
			case 0, 1, 2, 3, 4 -> {
				// o poste de luz: a direção da estrada é a frente; o lado de fora, a direita (o braço vai para a esquerda)
				PostesDeLuz.Estado estado = switch (i) {
					case 0 -> PostesDeLuz.Estado.INTEIRO;
					case 1 -> PostesDeLuz.Estado.CAIDO;
					case 2 -> PostesDeLuz.Estado.TOCO;
					default -> PostesDeLuz.Estado.BATIDO;
				};
				int toco = switch (estado) {
					case INTEIRO -> 6;
					case TOCO -> 2;
					case BATIDO -> 1;
					default -> 1;
				};
				PostesDeLuz.Poste p = new PostesDeLuz.Poste(0, 0, 1, 0, 0, q.fx(), q.fz(), estado, toco, i == 4);
				for (PostesDeLuz.Peca c : PostesDeLuz.pecas(p)) {
					// as peças vêm em x, z do mundo: volta para o quadro
					int a = -q.fz() * c.dx() + q.fx() * c.dz();
					int f = q.fx() * c.dx() + q.fz() * c.dz();
					pecas.add(new Posto(a, c.dy(), f, Estrada.estadoDaPeca(c, p.forte())));
				}
			}
			case 5, 6, 7 -> {
				// o semáforo com o braço para a esquerda (sobre a rua), a 5 de altura; a cabeça sentada no poste em y 2
				int esquerda = q.rumo(-1, 0);
				List<Bloco> bl = new ArrayList<>();
				for (int y = 0; y <= 5; y++) {
					bl.add(y == 2 ? no(q, 0, y, 0, Coisa.SEMAFORO, q.rumo(0, -1), i == 7 ? Sinalizacao.CABECA_CARCACA : Sinalizacao.CABECA_INTEIRA, false)
							: no(q, 0, y, 0, Coisa.POSTE, 0, 0, false));
				}
				int ponta = 4;
				boolean partida = i == 6;
				int ultimo = partida ? ponta - 1 : ponta;
				for (int k = 1; k <= ultimo; k++) {
					int forma = k < ultimo ? 0 : partida ? JuntasDoPoste.Forma.PARTIDA.ordinal() : JuntasDoPoste.Forma.PONTA.ordinal();
					bl.add(no(q, -k, 5, 0, Coisa.BRACO, esquerda, forma, false));
				}
				if (i == 5) {
					bl.add(no(q, -2, 4, 0, Coisa.SEMAFORO, q.rumo(0, -1), Sinalizacao.CABECA_INTEIRA, true));
					bl.add(no(q, -ponta, 4, 0, Coisa.SEMAFORO, q.rumo(0, -1), Sinalizacao.CABECA_INTEIRA, true));
				} else if (i == 6) {
					// a ponta se foi, e a cabeça dela está no chão, embaixo
					bl.add(no(q, -ponta, 0, 0, Coisa.SEMAFORO, q.rumo(0, -1), Sinalizacao.CABECA_CAIDA, false));
				}
				escrever(q, pecas, Sinalizacao.ligar(bl));
			}
			case 8, 9 -> {
				// caiu para a frente: o toco (ou nada) e o poste no chão com a cabeça na ponta
				List<Bloco> bl = new ArrayList<>();
				int frente = q.rumo(0, 1);
				if (i == 8) {
					bl.add(no(q, 0, 0, 0, Coisa.POSTE, frente, JuntasDoPoste.Forma.TOCO.ordinal(), false));
				}
				for (int k = 1; k <= 4; k++) {
					int pe = k > 1 ? 0 : i == 8 ? JuntasDoPoste.Forma.CAIDO_PARTIDO.ordinal() : JuntasDoPoste.Forma.CAIDO_ARRANCADO.ordinal();
					bl.add(no(q, 0, 0, k, Coisa.POSTE_CAIDO, frente, pe, false));
				}
				bl.add(no(q, 0, 0, 5, Coisa.SEMAFORO, q.rumo(1, 0), Sinalizacao.CABECA_CAIDA, false));
				escrever(q, pecas, Sinalizacao.ligar(bl));
			}
			case 10 -> escrever(q, pecas, List.of(no(q, 0, 0, 0, Coisa.POSTE, q.rumo(1, 0), JuntasDoPoste.Forma.TOCO.ordinal(), false)));
			case 11 -> {
				// o abrigo só com a estrutura: os pilares das pontas e a viga entre eles (4 blocos, a 3 de altura)
				List<Bloco> bl = new ArrayList<>();
				int eixo = q.rumo(1, 0);
				for (int y = 0; y <= 3; y++) {
					bl.add(no(q, 0, y, 0, Coisa.POSTE, 0, 0, false));
					bl.add(no(q, 3, y, 0, Coisa.POSTE, 0, 0, false));
				}
				bl.add(no(q, 1, 3, 0, Coisa.BRACO, eixo, 0, false));
				bl.add(no(q, 2, 3, 0, Coisa.BRACO, eixo, 0, false));
				escrever(q, pecas, Sinalizacao.ligar(bl));
			}
			case 12 -> {
				for (int y = 0; y < 5; y++) {
					pecas.add(new Posto(0, y, 0, BlocosRuinas.POSTE.defaultBlockState()));
				}
				pecas.add(new Posto(0, 5, 0, BlocosRuinas.LUMINARIA.defaultBlockState().setValue(Luminaria.PRESA, Luminaria.Presa.POSTE)));
			}
			case 13 -> {
				for (int y = 0; y < 4; y++) {
					pecas.add(new Posto(0, y, 0, y == 2 ? peca(JuntasDoPoste.Forma.CRUZ, q.rumo(1, 0)) : BlocosRuinas.POSTE.defaultBlockState()));
				}
				Direction.Axis eixo = Math.abs(q.fz()) == 1 ? Direction.Axis.X : Direction.Axis.Z;
				pecas.add(new Posto(-1, 2, 0, BlocosRuinas.POSTE.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, eixo)));
				pecas.add(new Posto(1, 2, 0, BlocosRuinas.POSTE.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, eixo)));
			}
			case 14 -> {
				// o poste do estacionamento: 5 de poste, o braço de 1 para a frente com a luminária
				for (int y = 0; y < 4; y++) {
					pecas.add(new Posto(0, y, 0, BlocosRuinas.POSTE.defaultBlockState()));
				}
				pecas.add(new Posto(0, 4, 0, peca(JuntasDoPoste.Forma.COTOVELO, q.rumo(0, 1))));
				pecas.add(new Posto(0, 4, 1, peca(JuntasDoPoste.Forma.PONTA, q.rumo(0, 1))));
				pecas.add(new Posto(0, 3, 1, BlocosRuinas.LUMINARIA.defaultBlockState().setValue(Luminaria.PRESA, Luminaria.Presa.BRACO)));
			}
			case 15 -> {
				// o poste partido dos lotes (o estacionamento, o parque, a praça, a plataforma): 2 de cano e o alto rasgado,
				// as lascas para a frente (o lado do braço que se foi), como a Construcao escreve o TOCO_DO_POSTE
				pecas.add(new Posto(0, 0, 0, BlocosRuinas.POSTE.defaultBlockState()));
				pecas.add(new Posto(0, 1, 0, BlocosRuinas.POSTE.defaultBlockState()));
				pecas.add(new Posto(0, 2, 0, peca(JuntasDoPoste.Forma.TOCO, q.rumo(0, 1))));
			}
			case 16, 17, 18, 19, 20, 21 -> {
				// os postes do aeroporto, pelas peças da planta (como o ChaoDoAeroporto escreve), mais baixos para a vitrine: a barra
				// de cima da coroa de través (o rumo 1 da planta é o eixo X: da direita de quem olha), o caído para a frente
				int atraves = q.rumo(1, 0);
				int frente = q.rumo(0, 1);
				PlantaDoAeroporto.Objeto o = switch (i) {
					case 16 -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.MASTRO, 0, 0, 8, 0, atraves, false, 0, 0);
					case 17 -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.MASTRO, 0, 0, 8, 0, atraves, false, 0, 1 | 2 << 2);
					case 18 -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.MASTRO, 0, 0, 2, 1, frente, false, 0, 0);
					case 19 -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.MASTRO, 0, 0, 5, 2, frente, false, 5, 0);
					case 20 -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.BIRUTA, 0, 0, 5, 3, frente, false, 4, 0);
					default -> new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.APROXIMACAO, 0, 0, 3, 1, frente, false, 0, 0);
				};
				for (PostesDeLuz.Peca c : PlantaDoAeroporto.pecas(o, i == 21 ? 2 : o.altura())) {
					int a = -q.fz() * c.dx() + q.fx() * c.dz();
					int f = q.fx() * c.dx() + q.fz() * c.dz();
					pecas.add(new Posto(a, c.dy(), f, Estrada.estadoDaPeca(c, false)));
				}
			}
			case 22 -> pecas.add(new Posto(0, 0, 0, peca(JuntasDoPoste.Forma.TOCO, q.rumo(1, 0))));
			case 23 -> {
				// o totem do metrô caído para a frente: o pé arrancado (a chapa encostada onde ele ficava), o cano no chão e o painel
				pecas.add(new Posto(0, 0, 1, peca(JuntasDoPoste.Forma.CAIDO_ARRANCADO, q.rumo(0, 1))));
				Direction.Axis eixo = Math.abs(q.fz()) == 1 ? Direction.Axis.Z : Direction.Axis.X;
				pecas.add(new Posto(0, 0, 2, BlocosRuinas.POSTE_CAIDO.defaultBlockState().setValue(PosteCaido.EIXO, eixo)));
				pecas.add(new Posto(0, 0, 3, BlocosRuinas.PAINEL_AZUL.defaultBlockState()));
			}
			case 24 -> {
				// o mastro da passagem de nível sem o topo: 2 de cano, o alto partido com as lascas para a frente (o topo caiu ali)
				pecas.add(new Posto(0, 0, 0, BlocosRuinas.POSTE.defaultBlockState()));
				pecas.add(new Posto(0, 1, 0, EscritorDaPassagem.estado(new SinalizacaoDaPassagem.Bloco(0, 1, 0, SinalizacaoDaPassagem.Coisa.POSTE, 1,
						q.rumo(0, 1), false))));
			}
			case 25, 26, 27, 28, 29, 30, 31, 32 -> {
				// a rede da rodovia: o de metal com o isolador e o torto; o de madeira de 7 (a cruzeta de través da estrada) nos estados
				boolean metal = i <= 26;
				PostesDeLuz.Estado estado = switch (i) {
					case 25, 27 -> PostesDeLuz.Estado.INTEIRO;
					case 26 -> PostesDeLuz.Estado.TORTO;
					case 28 -> PostesDeLuz.Estado.SEM_CRUZETA;
					case 29 -> PostesDeLuz.Estado.TOCO;
					case 30 -> PostesDeLuz.Estado.CAIDO;
					case 31 -> PostesDeLuz.Estado.INCLINADO;
					default -> PostesDeLuz.Estado.BATIDO;
				};
				int toco = switch (i) {
					case 25 -> 6;
					case 26 -> 2;
					case 27, 28 -> 7;
					case 29 -> 2;
					case 31 -> 5;
					default -> 1;
				};
				PostesDeLuz.Feitio feitio = metal ? PostesDeLuz.Feitio.METAL : PostesDeLuz.Feitio.MADEIRA;
				PostesDeLuz.Poste p = new PostesDeLuz.Poste(0, 0, 1, 0, 0, q.fx(), q.fz(), estado, toco, i == 32, feitio);
				for (PostesDeLuz.Peca c : PostesDeLuz.pecas(p)) {
					int a = -q.fz() * c.dx() + q.fx() * c.dz();
					int f = q.fx() * c.dx() + q.fz() * c.dz();
					pecas.add(new Posto(a, c.dy(), f, Estrada.estadoDaPeca(c, p.forte(), feitio)));
				}
				if (i == 25) {
					pecas.add(new Posto(0, 6, 0, com.devilsden.ruinas.BlocosDaEnergia.ISOLADOR_DO_POSTE.defaultBlockState().setValue(
							net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, com.devilsden.ruinas.industria.ObrasDaIndustria.direcao(
									Sinalizacao.rumo(p.foraX(), p.foraZ())))));
				}
			}
			default -> {
			}
		}
		return pecas;
	}

	/** O bloco do plano em (a, y, f) do quadro, com os x e z do MUNDO (relativos ao pé): a regra das juntas lê os rumos do mundo. */
	private static Bloco no(Quadro q, int a, int y, int f, Coisa coisa, int rumo, int estado, boolean marca) {
		return new Bloco(-q.fz() * a + q.fx() * f, y, q.fx() * a + q.fz() * f, coisa, rumo, estado, marca);
	}

	/** O bloco da peça do poste na forma, virada para o rumo do mundo. */
	private static BlockState peca(JuntasDoPoste.Forma forma, int rumo) {
		Direction d = switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d)
				.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[forma.ordinal()]);
	}

	/**
	 * Os blocos do plano (x e z do mundo, relativos ao pé; volta para o quadro), escritos como o Mobiliario escreve. A peça
	 * deitada fica no chão da vitrine (y 0).
	 */
	private static void escrever(Quadro q, List<Posto> pecas, List<Bloco> blocos) {
		for (Bloco b : blocos) {
			int a = -q.fz() * b.x() + q.fx() * b.z();
			int f = q.fx() * b.x() + q.fz() * b.z();
			pecas.add(new Posto(a, b.y() == Sinalizacao.NO_CHAO ? 0 : b.y(), f, Mobiliario.estado(b)));
		}
	}
}
