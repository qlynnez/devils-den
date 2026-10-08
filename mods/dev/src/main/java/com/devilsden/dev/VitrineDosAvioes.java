package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeSet;
import java.util.function.Function;

import com.devilsden.carros.Amassado;
import com.devilsden.carros.AmassadoDoAviao;
import com.devilsden.carros.CaixaAlta;
import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.FamiliaDeAviao;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.carros.FamiliasDeAviao;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.NoAeroporto;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.PoseNosApoios;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.ruinas.BlocosRuinas;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A vitrine dos aviões (M4A2a, 08/10/2026: a fatia vertical; o plano do M4A2, 8.3; proposta do agente), debaixo de {@code /dd aviao}:
 * <pre>
 * /dd aviao vitrine FAMILIA         limpa um pátio de concreto a sudeste de quem chamou (4 x 2 cenas de 60 x 72 blocos, o ar limpo até
 *                                   30 blocos de altura) e põe as 8 cenas da família (jato_medio), todos com o nariz para o norte
 * /dd aviao ir N VISTA DIST ALT     a câmera na cena N da última vitrine, a DIST blocos do meio dela e ALT blocos acima do pátio
 * </pre>
 * As cenas: 0 o curto inteiro (D0) sem a ponta curva, a ferrugem POUCA; 1 o médio inteiro com a ponta curva, a ferrugem MÉDIA, com o
 * caminhão da escada na porta 1E (a lança pelo NoAeroporto.lancaPara da soleira; a porta aberta); 2 o mesmo médio (a mesma pintura e
 * os mesmos tonéis) com a ferrugem MUITA (a comparação dos graus do parado com a cena 1: "ir 1 par"; ⛑ 08/10/2026, o desgaste refeito:
 * era o casco em degraus, que saiu quando o dono escolheu as placas); 3 o longo inteiro com a ponta curva (a ferrugem do sorteio); 4 o
 * médio de NARIZ NO CHÃO (o trem do nariz quebrado: a pose pelos 3 apoios no radome e nas rodas principais, PoseNosApoios); 5 o médio
 * PARTIDO EM 2 (atrás da asa: a frente deitada na nacele esquerda, com a perna esquerda quebrada, e a traseira de barriga, girada e
 * afastada; a ruptura nas duas pontas e sem a cinta na quebra; a ferrugem do DESTROÇO); 6 o médio DESTROÇADO (cada seção solta,
 * espalhada sem se cruzar, apoiada no ponto mais baixo do desenho dela, rasgada nas juntas, sem o trem; o DESTROÇO); 7 o médio
 * QUEIMADO (a pintura desbotada pelo calor, PinturasDeAviao.queimada, com a fuligem por cima, a ferrugem QUEIMADO; sem o vidro, a coroa
 * queimada, de barriga nas naceles e na barriga de trás, sem o trem do nariz). As poses de 4, 5 e 7 são as dos 3 apoios com as GUARDAS
 * (os cantos das caixas de todas as seções) e o centro de massa: nada do desenho entra no chão (o VitrineDosAvioesTest confere o
 * desenho dos .bbmodel).
 * VISTA: lado (o lado esquerdo do avião, a oeste), outro_lado, frente (do nariz), tras, diagonal (3/4 da frente, do lado esquerdo),
 * diagonal_tras, cima (ALT de altura), porta (a porta 1E, de 3/4 da frente) e par (o meio entre a cena N e a N+1, de 3/4 da frente: a
 * ferrugem média e a muita lado a lado é "ir 1 par"). Cada seção vai no mundo pelo Estacionar.colocar com o grupo (o meio do avião, a ordem e as
 * células que são dela: Montagem.donos), em cada chunk que as células tocam, como no mundo de verdade. A mensagem diz quantas seções,
 * quantas células, quantas seções ficaram sem o bloco do meio (tem de ser 0) e o tempo da conta.
 * ⚠ Escreve no mundo de teste.
 */
final class VitrineDosAvioes {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final int COLUNAS = 4;
	static final int SX = 60;
	static final int SZ = 72;
	private static final int MARGEM = 8;
	static final int AR = 30;
	/** O rumo dos aviões da vitrine: o nariz para o norte (-z); com ele, o espaço do avião é o do mundo (x para leste). */
	private static final float RUMO = 180;
	/** A cor 2 da companhia local (a do ônibus da cidade: uma qualquer, para a vitrine). */
	private static final int COR_DA_CIDADE = 0x3F6E8C;
	/** A semente das cenas (fixa: a vitrine sai igual toda vez). */
	private static final long SEMENTE = 0x7A1A_2026_1008L;
	static final String[] CENAS = {"curto inteiro, sem a ponta curva, a ferrugem pouca", "médio inteiro, com a escada na porta 1E, a ferrugem média",
			"médio inteiro, a ferrugem muita (a comparação da cena 1)", "longo inteiro", "médio de nariz no chão (o trem do nariz quebrado)",
			"médio partido em 2 (o destroço)", "médio destroçado (as seções espalhadas)", "médio queimado"};
	/** A ferrugem de cada cena (0: a do sorteio pelo grau de destruição; PinturasDeAviao.ferrugem). */
	static final int[] FERRUGEM_DAS_CENAS = {1, 2, 3, 0, 0, PinturasDeAviao.DESTROCO, 0, PinturasDeAviao.QUEIMADO};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima", "porta", "par");

	/** A última vitrine: a família, o pátio (y: o topo do concreto), o meio e a porta 1E de cada cena (o ir lê). */
	private record Vitrine(String familia, int y, double[][] meios, double[][] portas) {
	}

	private static volatile Vitrine ultima;

	private VitrineDosAvioes() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao")
				.then(Commands.literal("vitrine").then(Commands.argument("familia", StringArgumentType.word()).executes(VitrineDosAvioes::vitrine)))
				.then(Commands.literal("ir").then(Commands.argument("n", IntegerArgumentType.integer(0, CENAS.length - 1))
						.then(Commands.argument("vista", StringArgumentType.word())
								.then(Commands.argument("dist", IntegerArgumentType.integer(0, 2000))
										.then(Commands.argument("alt", IntegerArgumentType.integer(-20, 400)).executes(VitrineDosAvioes::ir))))))));
	}

	// ============================================================================================== a vitrine

	/** O que uma cena põe: as seções (com a ordem e o meio do grupo de cada uma), os outros veículos e a porta 1E (o VitrineDosAvioesTest lê). */
	static final class Cena {
		final List<Carro> secoes = new ArrayList<>();
		final List<Integer> ordens = new ArrayList<>();
		final List<double[]> centros = new ArrayList<>();
		final List<Carro> veiculos = new ArrayList<>();
		final List<Mecanismo> mecanismos = new ArrayList<>();
		double[] porta;

		void secao(Carro c, int ordem, double[] centro) {
			this.secoes.add(c);
			this.ordens.add(ordem);
			this.centros.add(centro);
		}
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		String id = StringArgumentType.getString(ctx, "familia");
		FamiliaDeAviao f = FamiliasDeAviao.porId(id);
		if (f == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] não há a família de avião '" + id + "'"));
			return 0;
		}
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
		// o pátio: o concreto em py - 1 e o ar limpo em cima
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState ar = Blocks.AIR.defaultBlockState();
		int x0 = px + MARGEM;
		int z0 = pz + MARGEM;
		for (int x = x0 - 2; x <= x0 + COLUNAS * SX + 2; x++) {
			for (int z = z0 - 2; z <= z0 + 2 * SZ + 2; z++) {
				level.setBlock(pos.set(x, py - 1, z), concreto, FLAGS);
				for (int y = 0; y <= AR; y++) {
					if (!level.getBlockState(pos.set(x, py + y, z)).isAir()) {
						level.setBlock(pos, ar, FLAGS);
					}
				}
			}
		}
		double[][] meios = new double[CENAS.length][];
		double[][] portas = new double[CENAS.length][];
		int secoes = 0;
		int celulas = 0;
		int semMeio = 0;
		long conta = 0;
		for (int k = 0; k < CENAS.length; k++) {
			double cx = x0 + (k % COLUNAS) * SX + SX / 2.0;
			double cz = z0 + (k / COLUNAS) * SZ + SZ / 2.0;
			meios[k] = new double[] {cx, py, cz};
			long t0 = System.nanoTime();
			Cena c = cena(k, f, cx, py, cz);
			List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
			conta += System.nanoTime() - t0;
			portas[k] = c.porta;
			for (int i = 0; i < c.secoes.size(); i++) {
				Carro s = c.secoes.get(i);
				Set<Long> minhas = donos.get(i);
				celulas += minhas.size();
				if (!colunaDoMeio(s, minhas)) {
					semMeio++;
					DevilsDenDev.LOGGER.warn("[dd] vitrine dos aviões, cena {}: a seção {} ficou sem o bloco do meio", k, s.tipo().nome());
				}
				Estacionar.Grupo g = new Estacionar.Grupo(c.centros.get(i), c.ordens.get(i), minhas);
				for (long ch : chunks(minhas, s)) {
					Estacionar.colocar(level, s, Mecanismo.REPOUSO, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16, pos, g);
				}
				secoes++;
			}
			for (int i = 0; i < c.veiculos.size(); i++) {
				Carro v = c.veiculos.get(i);
				for (long ch : chunks(null, v)) {
					Estacionar.colocar(level, v, c.mecanismos.get(i), ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16, pos, null);
				}
			}
		}
		ultima = new Vitrine(f.id(), py, meios, portas);
		// os modelos que o destroçado leu (o desenho das seções soltas): soltos depois de usar
		DesenhoDoModelo.soltar();
		String texto = String.format(Locale.ROOT,
				"[dd] vitrine dos aviões (%s): %d cenas, %d seções, %d células (cada uma de uma seção só), %d seções sem o bloco do meio; a conta"
						+ " (as partes, a pose, os donos) em %.1f ms; o pátio de (%d, %d) a (%d, %d), y %d",
				f.id(), CENAS.length, secoes, celulas, semMeio, conta / 1e6, x0, z0, x0 + COLUNAS * SX, z0 + 2 * SZ, py);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A coluna do meio do veículo tem uma célula que é dele (o bloco do meio entra)? */
	private static boolean colunaDoMeio(Carro c, Set<Long> minhas) {
		for (long k : minhas) {
			if (BlockPos.getX(k) == c.mestreX() && BlockPos.getZ(k) == c.mestreZ()) {
				return true;
			}
		}
		return false;
	}

	/** Os chunks que as células tocam ('minhas', ou todas as do veículo). */
	private static Set<Long> chunks(Set<Long> minhas, Carro c) {
		Set<Long> saida = new TreeSet<>();
		if (minhas != null) {
			for (long k : minhas) {
				saida.add(ChunkPos.asLong(BlockPos.getX(k) >> 4, BlockPos.getZ(k) >> 4));
			}
		} else {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				saida.add(ChunkPos.asLong(cel.x() >> 4, cel.z() >> 4));
			}
		}
		return saida;
	}

	// ================================================================================================= as cenas

	static Cena cena(int k, FamiliaDeAviao f, double cx, double y, double cz) {
		List<Integer> comp = f.comprimentos();
		int curto = comp.get(0);
		int medio = comp.get(comp.size() / 2);
		int longo = comp.get(comp.size() - 1);
		PoseNosApoios.Chao chao = (x, z) -> y;
		Cena c = new Cena();
		switch (k) {
			case 0 -> inteiro(c, f, curto, false, new Montagem.Pose(cx, y, cz, RUMO, 0, 0), SEMENTE + 1, false, FERRUGEM_DAS_CENAS[0]);
			case 1 -> {
				Montagem.Pose pose = new Montagem.Pose(cx, y, cz, RUMO, 0, 0);
				inteiro(c, f, medio, true, pose, SEMENTE + 2, true, FERRUGEM_DAS_CENAS[1]);
				escada(c, f, medio, pose);
			}
			case 2 -> inteiro(c, f, medio, true, new Montagem.Pose(cx, y, cz, RUMO, 0, 0), SEMENTE + 2, false, FERRUGEM_DAS_CENAS[2]);
			case 3 -> inteiro(c, f, longo, true, new Montagem.Pose(cx, y, cz, RUMO, 0, 0), SEMENTE + 3, false, FERRUGEM_DAS_CENAS[3]);
			case 4 -> narizNoChao(c, f, medio, chao, cx, cz);
			case 5 -> partido(c, f, medio, chao, cx, cz);
			case 6 -> destrocado(c, f, medio, cx, y, cz);
			default -> queimado(c, f, medio, chao, cx, cz);
		}
		return c;
	}

	/** O acabamento do avião (o esquema pela semente, desbotado uma vez; a ferrugem e o vidro pelo grau de destruição). */
	private static Function<Montagem.Parte, Montagem.Acabamento> acabamento(long semente, int grau) {
		return acabamento(semente, grau, 0);
	}

	/**
	 * O mesmo, com a ferrugem da cena ('fixa': a do grau de destruição se 0; o sorteio gasta o número dela do mesmo jeito, e o vidro
	 * que vem depois não muda). No QUEIMADO, a cor e a cor 2 desbotadas pelo calor (PinturasDeAviao.queimada).
	 */
	private static Function<Montagem.Parte, Montagem.Acabamento> acabamento(long semente, int grau, int fixa) {
		SplittableRandom q = new SplittableRandom(semente);
		PinturasDeAviao.Esquema e = PinturasDeAviao.escolher(PinturasDeAviao.Classe.INTERNACIONAL, semente, COR_DA_CIDADE, q);
		int[] cores = PinturasDeAviao.cores(e, q);
		int sorteada = PinturasDeAviao.ferrugem(grau, false, q);
		int ferrugem = fixa > 0 ? fixa : sorteada;
		int vidro = PinturasDeAviao.vidro(grau, q);
		return p -> {
			PinturasDeAviao.Pintura t = PinturasDeAviao.daSecao(e, cores, p.secao().papel());
			if (ferrugem == PinturasDeAviao.QUEIMADO) {
				return Montagem.Acabamento.simples(PinturasDeAviao.queimada(t.cor()), t.cor2() < 0 ? -1 : PinturasDeAviao.queimada(t.cor2()), t.variante(),
						ferrugem, vidro);
			}
			return Montagem.Acabamento.simples(t.cor(), t.cor2(), t.variante(), ferrugem, vidro);
		};
	}

	/** O avião inteiro (D0) na pose: a porta 1E aberta ('portaAberta'), a ferrugem da cena ('ferrugem': 0, a do sorteio). */
	private static void inteiro(Cena c, FamiliaDeAviao f, int n, boolean pontaCurva, Montagem.Pose pose, long semente, boolean portaAberta,
			int ferrugem) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 0, ferrugem);
		double[] centro = Montagem.centro(f, n, pose);
		for (Montagem.Parte p : Montagem.partes(f, n, pontaCurva, semente)) {
			Montagem.Acabamento a = ac.apply(p);
			if (portaAberta && p.secao().papel() == Papel.NARIZ) {
				a = a.comPorta(0, -1);
			}
			c.secao(Montagem.carro(p, pose, a, semente), p.ordem(), centro);
		}
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
	}

	/**
	 * O caminhão da escada na porta 1E: de frente para o eixo, do lado esquerdo do avião, a plataforma na soleira (a lança pelo
	 * NoAeroporto.lancaPara da altura da soleira; o mesmo jeito do NoAeroporto.escada).
	 */
	private static void escada(Cena c, FamiliaDeAviao f, int n, Montagem.Pose pose) {
		double[] porta = f.porta(n);
		float lanca = (float) NoAeroporto.lancaPara(porta[1] / 16.0);
		double[] soleira = pose.noMundo(porta[0], porta[1], porta[2]);
		// o caminhão olha para a direita do avião (o +x do espaço do avião: o leste, no rumo da vitrine)
		double[] dir = {Math.cos(Math.toRadians(RUMO - 180)), Math.sin(Math.toRadians(RUMO - 180))};
		double recuo = NoAeroporto.frenteDaPlataforma(lanca) + 0.1;
		float rumo = (float) ((Math.toDegrees(Math.atan2(-dir[0], dir[1])) + 360) % 360);
		int extras = TipoDeCarro.ESCADA_DE_EMBARQUE.bit("giroflex");
		for (double dz : new double[] {0, 0.25, -0.25, 0.5, -0.5}) {
			Carro v = new Carro(TipoDeCarro.ESCADA_DE_EMBARQUE, soleira[0] - dir[0] * recuo, soleira[2] - dir[1] * recuo + dz, pose.y(), rumo, 0, 0,
					Postura.Apoio.CHAO, 0xB8973C, -1, 1, 1, 0, -1, -1, 0, extras, 0, SEMENTE ^ 0xE5CADAL);
			if (Pegada.temMeio(v)) {
				c.veiculos.add(v);
				c.mecanismos.add(new Mecanismo(0, 0, 0, 1, 0, lanca));
				return;
			}
		}
	}

	/** O avião de 'n' tonéis, as partes com o acabamento e os acessórios trocados ('mexer': a parte e o acabamento dela). */
	private static void grupo(Cena c, List<Montagem.Parte> partes, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> mexer, long semente,
			double[] centro) {
		for (Montagem.Parte p : partes) {
			Montagem.Acabamento a = mexer.apply(p);
			c.secao(Montagem.carro(p, pose, a, semente), p.ordem(), centro);
		}
	}

	/** Os bits dos acessórios pelo nome (os que o tipo não tem: 0). */
	private static int bits(TipoDeCarro t, String... nomes) {
		int b = 0;
		for (String n : nomes) {
			b |= t.bit(n);
		}
		return b;
	}

	/** A forma pelo nome na zona da seção (a zona no espaço da seção: o tonel virado troca a frente e a traseira, e os lados). */
	private static int com(int a, Montagem.Parte p, Amassado.Zona z, String forma) {
		Amassado.Zona local = z;
		if (p.virada()) {
			local = switch (z) {
				case FRENTE -> Amassado.Zona.TRASEIRA;
				case TRASEIRA -> Amassado.Zona.FRENTE;
				case LADO_E -> Amassado.Zona.LADO_D;
				case LADO_D -> Amassado.Zona.LADO_E;
				default -> z;
			};
		}
		int i = AmassadoDoAviao.indice(p.secao().papel(), local, forma);
		return i <= 0 ? a : Amassado.com(a, local, i);
	}

	/**
	 * O médio de nariz no chão: o trem do nariz quebrado, a pose pelo radome e pelas rodas principais, com as GUARDAS (os cantos das
	 * caixas de todas as seções, o trem quebrado com a caixa dele: PoseNosApoios.guardas). O que encosta primeiro troca de lugar
	 * com o radome: no curto e no médio, a boca das naceles; no longo, as rodas do trem quebrado. ⛑ 08/10/2026, a revisão do M4A2a:
	 * sem as guardas, a boca das naceles entrava 0,31 m no chão e as rodas quebradas 0,42 m.
	 */
	private static void narizNoChao(Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
		long semente = SEMENTE + 4;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 1);
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		Function<Montagem.Parte, Montagem.Acabamento> mexer = p -> {
			Montagem.Acabamento a = ac.apply(p);
			if (p.secao().papel() == Papel.NARIZ) {
				a = a.comExtras(bits(p.tipo(), "trem_quebrado"), bits(p.tipo(), "trem"));
				a = a.comAmassado(com(0, p, Amassado.Zona.FRENTE, "radome_rachado"));
			}
			return a;
		};
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
				PoseNosApoios.guardas(partes, mexer), chao, cx, cz, RUMO, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pose = r.pose();
		double[] centro = Montagem.centro(f, n, pose);
		grupo(c, partes, pose, mexer, semente, centro);
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine, nariz no chão: apoios {}, inclinação {}, rolagem {}, folga dos outros {}", r.apoios(),
				pose.inclinacao(), pose.rolagem(), r.folgaDosOutros());
	}

	/**
	 * O médio partido em 2, atrás da asa: a frente deitada na nacele esquerda (a perna esquerda e a do nariz quebradas), a traseira
	 * de barriga, girada e afastada (a pose pelos 3 pontos dela: PoseNosApoios.resolverPontos). As pontas da quebra rasgadas
	 * (a ruptura) e sem a cinta. As duas metades com as guardas (os cantos das caixas das seções de cada uma): o que encosta antes
	 * dos 3 pontos troca de lugar com um deles (a revisão do M4A2a).
	 */
	private static void partido(Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
		long semente = SEMENTE + 5;
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		// a quebra: entre o tonel da asa e a primeira seção da fuselagem atrás dele
		int asa = -1;
		for (int i = 0; i < partes.size(); i++) {
			if (partes.get(i).secao().papel() == Papel.TONEL_ASA) {
				asa = i;
			}
		}
		Montagem.Parte depois = partes.get(asa + 1);
		double zQuebra = (partes.get(asa).secao().z() + depois.secao().z()) / 2;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 2, FERRUGEM_DAS_CENAS[5]);
		List<Montagem.Parte> frente = new ArrayList<>();
		List<Montagem.Parte> tras = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			Papel papel = p.secao().papel();
			boolean daTraseira = papel == Papel.CAUDA || papel == Papel.DERIVA || papel == Papel.PROFUNDOR
					|| (papel == Papel.TONEL && p.secao().z() > zQuebra);
			(daTraseira ? tras : frente).add(p);
		}
		// a frente: na roda principal direita, na nacele esquerda e na barriga do nariz
		// sem a perna esquerda e a do nariz (quebradas) e sem os apoios da metade de trás
		Function<Montagem.Parte, Montagem.Acabamento> mexerA = p -> {
			Montagem.Acabamento a = ac.apply(p);
			switch (p.secao().papel()) {
				case NARIZ -> a = a.comExtras(bits(p.tipo(), "trem_quebrado"), bits(p.tipo(), "trem"));
				case TONEL_ASA -> {
					a = a.comExtras(bits(p.tipo(), "trem_quebrado_e"), bits(p.tipo(), "trem_e", "cinta_tras"));
					a = a.comAmassado(com(0, p, Amassado.Zona.TRASEIRA, "ruptura"));
				}
				case MOTOR -> a = p.secao().lado() < 0 ? a.comAmassado(com(0, p, Amassado.Zona.LADO_E, "carenagem_aberta")) : a;
				default -> {
				}
			}
			return a;
		};
		PoseNosApoios.Resultado ra = PoseNosApoios.resolver(f, n, List.of("barriga_nariz", "nacele_e", "principal_d"),
				List.of("roda_nariz", "principal_e", "barriga_cauda", "cone_cauda"), null, PoseNosApoios.guardas(frente, mexerA), chao, cx, cz,
				RUMO + 4, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pa = ra.pose();
		double[] centroA = Montagem.centro(f, n, pa);
		grupo(c, frente, pa, mexerA, semente, centroA);
		// a traseira: de barriga, nos dois lados de baixo da ponta rasgada e na barriga da cauda
		Function<Montagem.Parte, Montagem.Acabamento> mexerB = p -> {
			Montagem.Acabamento a = ac.apply(p);
			if (p == depois) {
				a = a.comAmassado(com(0, p, Amassado.Zona.FRENTE, "ruptura"));
			}
			return a;
		};
		double zf = depois.secao().z() - 45;
		FamiliaDeAviao.Apoio bc = f.apoio(n, "barriga_cauda");
		FamiliaDeAviao.Apoio cc = f.apoio(n, "cone_cauda");
		double[][] pontos = {{-14, 62 - Math.sqrt(32 * 32 - 14 * 14), zf}, {10, 62 - Math.sqrt(32 * 32 - 10 * 10), zf}, {bc.x(), bc.y(), bc.z()}};
		double[] corpo = {0, 62, (zf + bc.z()) / 2};
		List<double[]> outros = new ArrayList<>(PoseNosApoios.guardas(tras, mexerB));
		outros.add(new double[] {cc.x(), cc.y(), cc.z()});
		double[] o = {cx + 3.5, cz + 5.0};
		PoseNosApoios.Resultado rb = PoseNosApoios.resolverPontos(List.of("quebra_e", "quebra_d", "barriga_cauda"), pontos, corpo, outros, chao, o[0],
				o[1], RUMO - 11, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pb = rb.pose();
		double[] centroB = pb.noMundo(0, 62, (zf + cc.z()) / 2);
		grupo(c, tras, pb, mexerB, semente, centroB);
		double[] porta = f.porta(n);
		c.porta = pa.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine, partido: a frente nos apoios {} (inclinação {}, rolagem {}), a traseira (inclinação {}, rolagem {})",
				ra.apoios(), pa.inclinacao(), pa.rolagem(), pb.inclinacao(), pb.rolagem());
	}

	/**
	 * O médio destroçado: cada seção solta, no lugar dela do avião espalhado (o comprimento x1,3, a largura x1,15, mais o acaso), girada
	 * (a fuselagem de rodas, de lado ou virada; a asa às vezes de cabeça para baixo), apoiada no ponto mais baixo do DESENHO dela (o
	 * contorno do opaco de cada face dos .bbmodel: DesenhoDoModelo; ENTERRADA abaixo do chão) e
	 * rasgada nas juntas (as formas que preparam a destruição: AmassadoDoAviao). Sem as cintas, sem o trem (nem o quebrado: ele é
	 * do avião de pé, e na seção girada ficava no ar ou dentro do chão), sem as rodas. Duas seções nunca se cruzam: a que encosta
	 * (CaixaAlta, a menos de AFASTADAS) numa já posta, ou sai do quadro da cena, sorteia o lugar de novo, cada vez mais longe do dela.
	 * ⛑ 08/10/2026, a revisão do M4A2a: as seções soltas entravam umas nas outras (a deriva no profundor 0,93 m, a asa de dentro no
	 * motor 0,92 m).
	 */
	private static void destrocado(Cena c, FamiliaDeAviao f, int n, double cx, double y, double cz) {
		long semente = SEMENTE + 6;
		SplittableRandom q = new SplittableRandom(semente ^ 0x0DE5_7120L);
		SplittableRandom outraVez = new SplittableRandom(semente ^ 0x0DE5_7121L);
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 3);
		List<CaixaAlta> postas = new ArrayList<>();
		for (Montagem.Parte p : Montagem.partes(f, n, true, semente)) {
			FamiliaDeAviao.Secao s = p.secao();
			Papel papel = s.papel();
			boolean fuselagem = papel.daFuselagem();
			double wx = cx + s.x() / 16.0 * 1.15 + (q.nextDouble() - 0.5) * 5;
			double wz = cz + s.z() / 16.0 * 1.3 + (q.nextDouble() - 0.5) * 4;
			float rumo = (float) (RUMO + (q.nextDouble() - 0.5) * (fuselagem ? 70 : 80));
			float incl = (float) ((q.nextDouble() - 0.5) * 14);
			double u = q.nextDouble();
			float rol;
			if (fuselagem) {
				rol = (float) (u < 0.55 ? (q.nextDouble() - 0.5) * 30 : u < 0.85 ? (q.nextBoolean() ? 1 : -1) * (80 + q.nextDouble() * 20) : 180 + (q.nextDouble() - 0.5) * 30);
			} else if (papel == Papel.DERIVA) {
				rol = (float) ((q.nextBoolean() ? 1 : -1) * (84 + q.nextDouble() * 8));
			} else if (papel == Papel.MOTOR) {
				rol = (float) (q.nextDouble() * 360 - 180);
			} else {
				rol = (float) ((q.nextDouble() - 0.5) * 16 + (u < 0.25 ? 180 : 0));
			}
			Montagem.Acabamento a = ac.apply(p);
			int amassado = 0;
			switch (papel) {
				case NARIZ -> {
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.FRENTE, q.nextBoolean() ? "radome_arrancado" : "cabine_estourada");
					amassado = com(amassado, p, Amassado.Zona.TETO, "afundado");
				}
				case TONEL, TONEL_ASA -> {
					amassado = com(amassado, p, Amassado.Zona.FRENTE, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.TETO, q.nextBoolean() ? "afundado" : "sem_coroa");
					amassado = com(amassado, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "mossa" : "raspado");
				}
				case CAUDA -> {
					amassado = com(amassado, p, Amassado.Zona.FRENTE, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? "cone_arrancado" : "toque_de_cauda");
				}
				case DERIVA -> {
					amassado = com(amassado, p, Amassado.Zona.TETO, "topo_partido");
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, "leme_caido");
				}
				case ASA_INT -> {
					amassado = com(amassado, p, Amassado.Zona.LADO_D, "raiz_rasgada");
					amassado = com(amassado, p, Amassado.Zona.LADO_E, "ruptura");
					// o flap pendurado do lado direito é o "avesso" (a peça é a esquerda girada: AmassadoDoAviao.flapPendurado)
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? (s.lado() > 0 ? "flap_pendurado_avesso" : "flap_pendurado") : "flap_faltando");
				}
				case ASA_EXT -> {
					amassado = com(amassado, p, Amassado.Zona.LADO_D, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "ponta_arrancada" : "ponta_torta");
					amassado = com(amassado, p, Amassado.Zona.FRENTE, "bordo_amassado");
				}
				case PROFUNDOR -> {
					amassado = com(amassado, p, Amassado.Zona.LADO_D, "raiz_rasgada");
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, "flap_faltando");
				}
				case MOTOR -> {
					amassado = com(amassado, p, Amassado.Zona.LADO_E, "carenagem_faltando");
					amassado = com(amassado, p, Amassado.Zona.FRENTE, "bocal_amassado");
					amassado = com(amassado, p, Amassado.Zona.TETO, "pilone_torto");
				}
			}
			int menos = bits(p.tipo(), "cinta_frente", "cinta_tras", "trem", "trem_e", "trem_d", "trem_quebrado", "trem_quebrado_e", "trem_quebrado_d");
			if (papel == Papel.ASA_EXT && q.nextBoolean()) {
				menos |= bits(p.tipo(), "ponta_curva_cima", "ponta_curva_baixo");
			}
			a = a.comAmassado(p.tipo().filtrar(amassado)).comExtras(0, menos).comRodas(2);
			// a seção sozinha: a pose dela em volta do meio dela, depois o chão no canto mais baixo das caixas
			Montagem.Pose so = new Montagem.Pose(0, 0, 0, rumo, incl, rol);
			FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(papel, s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
			Carro solta = Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), so, a, semente);
			double baixo = maisBaixoDoDesenho(solta);
			Carro posta = null;
			for (int vez = 0; vez < 60 && posta == null; vez++) {
				// a primeira vez no lugar planejado; depois, sorteado em volta dele, até 0,5 bloco mais longe a cada vez
				double raio = vez * 0.5;
				double ang = outraVez.nextDouble() * 2 * Math.PI;
				Carro tenta = solta.comLugar(Montagem.quantizar(wx + Math.cos(ang) * raio), Montagem.quantizar(wz + Math.sin(ang) * raio),
						Montagem.quantizar(y - baixo - ENTERRADA));
				CaixaAlta ca = CaixaAlta.de(tenta);
				if (!CaixaAlta.cruzam(List.of(ca), postas, AFASTADAS) && noQuadro(ca, cx, cz)) {
					posta = tenta;
					postas.add(ca);
				}
			}
			if (posta == null) {
				DevilsDenDev.LOGGER.warn("[dd] vitrine, destroçado: a seção {} não achou lugar livre (fica de fora)", p.tipo().nome());
				continue;
			}
			c.secao(posta, p.ordem(), new double[] {posta.x(), posta.chao(), posta.z()});
		}
		c.porta = new double[] {cx, y + 3, cz};
	}

	/** A distância mínima entre duas seções soltas do destroçado (blocos, entre os retângulos delas no chão). */
	static final double AFASTADAS = 0.4;

	/** O retângulo da seção cabe no quadro da cena (com 1 bloco de margem)? */
	private static boolean noQuadro(CaixaAlta ca, double cx, double cz) {
		for (double[] k : ca.caixa().cantos()) {
			if (Math.abs(k[0] - cx) > SX / 2.0 - 1 || Math.abs(k[1] - cz) > SZ / 2.0 - 1) {
				return false;
			}
		}
		return true;
	}

	/** O quanto a seção solta do destroçado fica abaixo do chão (blocos: 1/3 de px, assentada). */
	static final double ENTERRADA = 0.02;

	/**
	 * O ponto mais baixo do DESENHO do veículo (o contorno do opaco de cada face dos .bbmodel: DesenhoDoModelo), em relação ao chão
	 * dele (blocos); sem o desenho, o das caixas. ⛑ 08/10/2026, a revisão do M4A2a: apoiada pelas caixas da colisão, a seção solta
	 * afundava as barras do bordo, as carenagens e as chapas da ruptura (fora das caixas) ou ficava no ar (as caixas das peças planas
	 * são mais grossas que o desenho: a crítica, 5).
	 */
	private static double maisBaixoDoDesenho(Carro c) {
		double baixo = Double.MAX_VALUE;
		for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
			baixo = Math.min(baixo, k.p()[1] - c.chao());
		}
		return baixo == Double.MAX_VALUE ? maisBaixo(c) : baixo;
	}

	/** O canto mais baixo das caixas do veículo, em relação ao chão dele (blocos). */
	private static double maisBaixo(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double baixo = Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				baixo = Math.min(baixo, w[1]);
			}
		}
		return baixo;
	}

	/**
	 * O médio queimado: a pintura do esquema desbotada pelo calor (PinturasDeAviao.queimada) e a ferrugem QUEIMADO (a camada 5, a
	 * fuligem com a regra dela, tingida, sem laranja: ⛑ 08/10/2026, o desgaste refeito e a revisão; antes, a cor era a fuligem e a
	 * ferrugem 3 punha manchas laranja por cima, e depois a camada 4 do destroço tingida de preto saía uma camuflagem cinza), sem o vidro, a coroa queimada nos tonéis, sem o trem (o do nariz arrancado; do principal, os tocos e as pernas
	 * dobradas), de barriga: pedido nas naceles e na barriga do nariz, com as guardas (os cantos das caixas de todas as seções:
	 * PoseNosApoios.guardas) e o centro de massa (a revisão do M4A2a). No médio, o centro de massa fica atrás das naceles: o avião tomba
	 * para trás até a barriga de trás encostar (o nariz ~6 graus para cima); no curto e no longo, fica sobre as naceles, quase reto.
	 */
	private static void queimado(Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
		long semente = SEMENTE + 7;
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 3, FERRUGEM_DAS_CENAS[7]);
		Function<Montagem.Parte, Montagem.Acabamento> mexer = p -> {
			Montagem.Acabamento q = ac.apply(p);
			Montagem.Acabamento a = new Montagem.Acabamento(q.cor(), q.cor2(), q.variante(), q.ferrugem(), 2, 0, 0, -1, -1, 0, 0);
			int amassado = 0;
			Papel papel = p.secao().papel();
			if (papel == Papel.TONEL || papel == Papel.TONEL_ASA || papel == Papel.NARIZ) {
				amassado = com(amassado, p, Amassado.Zona.TETO, "sem_coroa");
			}
			if (papel == Papel.ASA_INT || papel == Papel.ASA_EXT) {
				amassado = com(amassado, p, Amassado.Zona.TRASEIRA, "flap_faltando");
			}
			int menos = bits(p.tipo(), "trem", "trem_e", "trem_d", "trem_quebrado");
			int mais = bits(p.tipo(), "trem_quebrado_e", "trem_quebrado_d");
			return a.comAmassado(p.tipo().filtrar(amassado)).comExtras(mais, menos).comRodas(2);
		};
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, List.of("nacele_e", "nacele_d", "barriga_nariz"),
				List.of("roda_nariz", "principal_e", "principal_d"), null, PoseNosApoios.guardas(partes, mexer), chao, cx, cz, RUMO - 3,
				PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pose = r.pose();
		double[] centro = Montagem.centro(f, n, pose);
		grupo(c, partes, pose, mexer, semente, centro);
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine, queimado: apoios {}, inclinação {}, rolagem {}", r.apoios(), pose.inclinacao(), pose.rolagem());
	}

	// ================================================================================================= a câmera

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Vitrine v = ultima;
		if (v == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] rode antes a /dd aviao vitrine FAMILIA (o ir lê a última vitrine)"));
			return 0;
		}
		int n = IntegerArgumentType.getInteger(ctx, "n");
		String vista = StringArgumentType.getString(ctx, "vista");
		int dist = IntegerArgumentType.getInteger(ctx, "dist");
		int alt = IntegerArgumentType.getInteger(ctx, "alt");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		double[] alvo = {v.meios()[n][0], v.y() + 3.5, v.meios()[n][2]};
		double dx;
		double dz;
		switch (vista) {
			case "lado" -> {
				dx = -1;
				dz = 0;
			}
			case "outro_lado" -> {
				dx = 1;
				dz = 0;
			}
			case "frente" -> {
				dx = 0;
				dz = -1;
			}
			case "tras" -> {
				dx = 0;
				dz = 1;
			}
			case "diagonal_tras" -> {
				dx = -Math.sqrt(0.5);
				dz = Math.sqrt(0.5);
			}
			case "cima" -> {
				dx = 0;
				dz = 0.001;
			}
			case "porta" -> {
				double[] p = v.portas()[n] != null ? v.portas()[n] : alvo;
				alvo = new double[] {p[0], p[1], p[2]};
				dx = -0.8;
				dz = -0.6;
			}
			case "par" -> {
				int m = n % COLUNAS < COLUNAS - 1 ? n + 1 : n;
				alvo = new double[] {(v.meios()[n][0] + v.meios()[m][0]) / 2, v.y() + 3.5, (v.meios()[n][2] + v.meios()[m][2]) / 2};
				dx = -0.42;
				dz = -0.91;
			}
			default -> {
				dx = -Math.sqrt(0.5);
				dz = -Math.sqrt(0.5);
			}
		}
		double camX = alvo[0] + dx * dist;
		double camZ = alvo[2] + dz * dist;
		double camY = v.y() + alt;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvo[0] - camX), alvo[2] - camZ));
		double horizontal = Math.hypot(alvo[0] - camX, alvo[2] - camZ);
		float pitch = "cima".equals(vista) ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvo[1], Math.max(0.01, horizontal)));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] aviao ir %d (%s): %s, a %d blocos, %d acima do pátio", n, CENAS[n], vista, dist, alt);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
