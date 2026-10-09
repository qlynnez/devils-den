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
import com.devilsden.carros.FamiliasInternacionais;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Montagem;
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
 * A vitrine do INTERNACIONAL (M4A2d, 08/10/2026: a família jato_largo, o widebody bimotor; o plano do M4A2, 8.3; proposta do agente),
 * debaixo de {@code /dd aviao}:
 * <pre>
 * /dd aviao vitrine internacional             limpa um pátio de concreto a sudeste de quem chamou (4 x 2 cenas de 100 x 84 blocos, o
 *                                             ar limpo até 30 de altura) e põe as 8 cenas, todos com o nariz para o norte
 * /dd aviao ir internacional N VISTA DIST ALT a câmera na cena N da última vitrine internacional
 * </pre>
 * As cenas (a VitrineDosAvioes não serve: os quadros de 60 x 72 não cabem a asa de 60 m, e o partido dela é do raio do jato médio):
 * 0 DOIS CURTOS lado a lado nas posições de 48 m do pátio internacional (a asa de 47,6 m: a regra da vizinha, o dono na P2), a
 * ferrugem pouca e a média; 1 o MÉDIO inteiro (a asa de 60,3 m com a aleta), a porta 1E aberta, a ferrugem média; 2 o LONGO inteiro
 * SEM a aleta, a ferrugem muita; 3 os 12 ESQUEMAS internacionais (IN1 a IN12: a deriva de pé e um tonel no chão de cada, a ferrugem
 * pouca), da esquerda para a direita e de cima para baixo; 4 o médio de NARIZ NO CHÃO (o trem do nariz quebrado); 5 o longo PARTIDO
 * EM 2 (o destroço); 6 o curto DESTROÇADO (as seções espalhadas, sem se cruzar; o destroço); 7 o médio QUEIMADO (a cor desbotada pelo
 * calor e a fuligem; de barriga, sem o trem). As poses de 4, 5 e 7 são as dos 3 apoios com as guardas (PoseNosApoios). Cada seção vai
 * no mundo pelo Estacionar.colocar com o grupo (o meio do avião, a ordem e as células dela: Montagem.donos), como no mundo de verdade.
 * VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras, cima e porta (a porta 1E, de 3/4 da frente). ⚠ Escreve no mundo
 * de teste.
 */
final class VitrineInternacional {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final int COLUNAS = 4;
	static final int SX = 100;
	static final int SZ = 84;
	private static final int MARGEM = 8;
	static final int AR = 30;
	/** O rumo dos aviões: o nariz para o norte (-z); o espaço do avião é o do mundo (x para leste). */
	private static final float RUMO = 180;
	private static final int COR_DA_CIDADE = 0x3F6E8C;
	private static final long SEMENTE = 0x7A1A_2026_1008L ^ 0xD;
	/** A casca e o eixo do jato largo (px: lab/veiculos/_jato_largo.py, R e Y_EIXO): o partido apoia a metade de trás na casca. */
	private static final double CASCA = 45;
	private static final double EIXO = 88;
	static final String[] CENAS = {"dois curtos lado a lado nas posições de 48 m", "médio inteiro, a porta 1E aberta, a ferrugem média",
			"longo inteiro sem a aleta, a ferrugem muita", "os 12 esquemas internacionais (a deriva e um tonel de cada)",
			"médio de nariz no chão", "longo partido em 2 (o destroço)", "curto destroçado (as seções espalhadas)", "médio queimado"};
	/** A ferrugem de cada cena (0: a do sorteio pelo grau de destruição). */
	static final int[] FERRUGEM_DAS_CENAS = {1, 2, 3, 1, 0, PinturasDeAviao.DESTROCO, 0, PinturasDeAviao.QUEIMADO};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima", "porta");

	private record Vitrine(int y, double[][] meios, double[][] portas) {
	}

	private static volatile Vitrine ultima;

	private VitrineInternacional() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// os literais "internacional" ao lado dos argumentos da VitrineDosAvioes (o Brigadier tenta o literal primeiro)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao")
				.then(Commands.literal("vitrine").then(Commands.literal("internacional").executes(VitrineInternacional::vitrine)))
				.then(Commands.literal("ir").then(Commands.literal("internacional").then(Commands.argument("n", IntegerArgumentType.integer(0, CENAS.length - 1))
						.then(Commands.argument("vista", StringArgumentType.word())
								.then(Commands.argument("dist", IntegerArgumentType.integer(0, 2000))
										.then(Commands.argument("alt", IntegerArgumentType.integer(-20, 400)).executes(VitrineInternacional::ir)))))))));
	}

	static FamiliaDeAviao familia() {
		return FamiliasDeAviao.porId(FamiliasInternacionais.JATO_LARGO);
	}

	// ============================================================================================== a vitrine

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		FamiliaDeAviao f = familia();
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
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
			VitrineDosAvioes.Cena c = cena(k, f, cx, py, cz);
			List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
			conta += System.nanoTime() - t0;
			portas[k] = c.porta;
			for (int i = 0; i < c.secoes.size(); i++) {
				Carro s = c.secoes.get(i);
				Set<Long> minhas = donos.get(i);
				celulas += minhas.size();
				boolean meio = false;
				Set<Long> chunks = new TreeSet<>();
				for (long q : minhas) {
					meio |= BlockPos.getX(q) == s.mestreX() && BlockPos.getZ(q) == s.mestreZ();
					chunks.add(ChunkPos.asLong(BlockPos.getX(q) >> 4, BlockPos.getZ(q) >> 4));
				}
				if (!meio) {
					semMeio++;
					DevilsDenDev.LOGGER.warn("[dd] vitrine internacional, cena {}: a seção {} ficou sem o bloco do meio", k, s.tipo().nome());
				}
				Estacionar.Grupo g = new Estacionar.Grupo(c.centros.get(i), c.ordens.get(i), minhas);
				for (long ch : chunks) {
					Estacionar.colocar(level, s, Mecanismo.REPOUSO, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16, pos, g);
				}
				secoes++;
			}
		}
		ultima = new Vitrine(py, meios, portas);
		DesenhoDoModelo.soltar();
		String texto = String.format(Locale.ROOT,
				"[dd] vitrine internacional (jato_largo): %d cenas, %d seções, %d células (cada uma de uma seção só), %d seções sem o bloco do meio; a"
						+ " conta em %.1f ms; o pátio de (%d, %d) a (%d, %d), y %d",
				CENAS.length, secoes, celulas, semMeio, conta / 1e6, x0, z0, x0 + COLUNAS * SX, z0 + 2 * SZ, py);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	// ================================================================================================= as cenas

	static VitrineDosAvioes.Cena cena(int k, FamiliaDeAviao f, double cx, double y, double cz) {
		PoseNosApoios.Chao chao = (x, z) -> y;
		VitrineDosAvioes.Cena c = new VitrineDosAvioes.Cena();
		switch (k) {
			case 0 -> {
				// as duas posições vizinhas do pátio internacional (48 m de meio a meio)
				inteiro(c, f, 3, false, new Montagem.Pose(cx - 24, y, cz, RUMO, 0, 0), SEMENTE + 10, false, 1);
				inteiro(c, f, 3, false, new Montagem.Pose(cx + 24, y, cz, RUMO, 0, 0), SEMENTE + 11, false, 2);
			}
			case 1 -> inteiro(c, f, 4, true, new Montagem.Pose(cx, y, cz, RUMO, 0, 0), SEMENTE + 1, true, FERRUGEM_DAS_CENAS[1]);
			case 2 -> inteiro(c, f, 5, false, new Montagem.Pose(cx, y, cz, RUMO, 0, 0), SEMENTE + 2, false, FERRUGEM_DAS_CENAS[2]);
			case 3 -> esquemas(c, cx, y, cz);
			case 4 -> narizNoChao(c, f, 4, chao, cx, cz);
			case 5 -> partido(c, f, 5, chao, cx, cz);
			case 6 -> destrocado(c, f, 3, cx, y, cz);
			default -> queimado(c, f, 4, chao, cx, cz);
		}
		return c;
	}

	/** O acabamento do avião: o esquema internacional pela semente, desbotado uma vez; a ferrugem ('fixa', ou a do grau) e o vidro. */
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

	private static void inteiro(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, boolean aleta, Montagem.Pose pose, long semente, boolean portaAberta,
			int ferrugem) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 0, ferrugem);
		double[] centro = Montagem.centro(f, n, pose);
		for (Montagem.Parte p : Montagem.partes(f, n, aleta, semente)) {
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
	 * Uma seção sozinha (a deriva de pé, o tonel deitado) em (x, z), reta, apoiada no ponto mais baixo do desenho dela (a barra do bordo
	 * de ataque da deriva, inclinada pela flecha, passa da raiz) e ENTERRADA abaixo do chão 'y'.
	 */
	private static Carro sozinha(TipoDeCarro t, Papel papel, double x, double y, double z, Montagem.Acabamento a, long semente) {
		FamiliaDeAviao.Secao s = new FamiliaDeAviao.Secao(papel, t, 0, 0, 0, 0, 0, false);
		Carro c = Montagem.carro(new Montagem.Parte(s, t, 0, false, 0), new Montagem.Pose(x, 0, z, RUMO, 0, 0), a, semente);
		return c.comLugar(c.x(), c.z(), Montagem.quantizar(y - maisBaixoDoDesenho(c) - VitrineDosAvioes.ENTERRADA));
	}

	/**
	 * Os 12 esquemas internacionais (IN1 a IN12; PinturasDeAviao.internacionais), 6 por fileira: a deriva de pé (a pintura 2 da cauda do
	 * esquema) e, à frente dela, um tonel deitado na barriga (a do casco), com a ferrugem pouca. As cores desbotadas como no mundo (o
	 * Pinturas.tom, pela semente).
	 */
	private static void esquemas(VitrineDosAvioes.Cena c, double cx, double y, double cz) {
		List<PinturasDeAviao.Esquema> lista = PinturasDeAviao.internacionais();
		for (int i = 0; i < lista.size(); i++) {
			PinturasDeAviao.Esquema e = lista.get(i);
			int[] cores = PinturasDeAviao.cores(e, new SplittableRandom(SEMENTE + 100 + i));
			double x = cx + (i % 6 - 2.5) * 15;
			double z = cz + (i / 6 == 0 ? -20 : 18);
			PinturasDeAviao.Pintura casco = PinturasDeAviao.daSecao(e, cores, Papel.TONEL);
			PinturasDeAviao.Pintura deriva = PinturasDeAviao.daSecao(e, cores, Papel.DERIVA);
			Carro tonel = sozinha(TipoDeCarro.AVIAO_JL_TONEL_A, Papel.TONEL, x, y, z - 9,
					Montagem.Acabamento.simples(casco.cor(), casco.cor2(), casco.variante(), 1, 0), SEMENTE + i);
			Carro fin = sozinha(TipoDeCarro.AVIAO_JL_DERIVA, Papel.DERIVA, x, y, z + 4,
					Montagem.Acabamento.simples(deriva.cor(), deriva.cor2(), deriva.variante(), 1, 0), SEMENTE + 50 + i);
			c.secao(tonel, 0, new double[] {tonel.x(), tonel.chao(), tonel.z()});
			c.secao(fin, 0, new double[] {fin.x(), fin.chao(), fin.z()});
		}
		c.porta = new double[] {cx, y + 3, cz};
	}

	private static int bits(TipoDeCarro t, String... nomes) {
		int b = 0;
		for (String n : nomes) {
			b |= t.bit(n);
		}
		return b;
	}

	/** A forma pelo nome na zona da seção (o tonel virado troca a frente e a traseira, e os lados). */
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

	private static void grupo(VitrineDosAvioes.Cena c, List<Montagem.Parte> partes, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> mexer,
			long semente, double[] centro) {
		for (Montagem.Parte p : partes) {
			c.secao(Montagem.carro(p, pose, mexer.apply(p), semente), p.ordem(), centro);
		}
	}

	/** O médio de nariz no chão: o trem do nariz quebrado, a pose pelo radome e pelos truques, com as guardas. */
	private static void narizNoChao(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
		long semente = SEMENTE + 4;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 1, 0);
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
		grupo(c, partes, pose, mexer, semente, Montagem.centro(f, n, pose));
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine internacional, nariz no chão: apoios {}, inclinação {}", r.apoios(), pose.inclinacao());
	}

	/**
	 * O longo partido em 2, atrás da asa: a frente deitada na nacele esquerda (a perna esquerda e a do nariz quebradas), a traseira de
	 * barriga, girada e afastada (a pose pelos 3 pontos dela: os dois de baixo da casca na ponta rasgada e a barriga da cauda). As pontas
	 * da quebra rasgadas e sem a cinta; as duas metades com as guardas. O mesmo do partido da VitrineDosAvioes, com a casca do jato largo.
	 */
	private static void partido(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
		long semente = SEMENTE + 5;
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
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
			boolean daTraseira = papel == Papel.CAUDA || papel == Papel.DERIVA || papel == Papel.PROFUNDOR || (papel == Papel.TONEL && p.secao().z() > zQuebra);
			(daTraseira ? tras : frente).add(p);
		}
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
		grupo(c, frente, pa, mexerA, semente, Montagem.centro(f, n, pa));
		Function<Montagem.Parte, Montagem.Acabamento> mexerB = p -> {
			Montagem.Acabamento a = ac.apply(p);
			if (p == depois) {
				a = a.comAmassado(com(0, p, Amassado.Zona.FRENTE, "ruptura"));
			}
			return a;
		};
		double zf = depois.secao().z() - 50;
		FamiliaDeAviao.Apoio bc = f.apoio(n, "barriga_cauda");
		FamiliaDeAviao.Apoio cc = f.apoio(n, "cone_cauda");
		double[][] pontos = {{-20, EIXO - Math.sqrt(CASCA * CASCA - 20 * 20), zf}, {16, EIXO - Math.sqrt(CASCA * CASCA - 16 * 16), zf},
			{bc.x(), bc.y(), bc.z()}};
		double[] corpo = {0, EIXO, (zf + bc.z()) / 2};
		List<double[]> outros = new ArrayList<>(PoseNosApoios.guardas(tras, mexerB));
		outros.add(new double[] {cc.x(), cc.y(), cc.z()});
		PoseNosApoios.Resultado rb = PoseNosApoios.resolverPontos(List.of("quebra_e", "quebra_d", "barriga_cauda"), pontos, corpo, outros, chao, cx + 6,
				cz + 7, RUMO - 11, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pb = rb.pose();
		grupo(c, tras, pb, mexerB, semente, pb.noMundo(0, EIXO, (zf + cc.z()) / 2));
		double[] porta = f.porta(n);
		c.porta = pa.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine internacional, partido: a frente {} (inclinação {}, rolagem {}), a traseira (inclinação {}, rolagem {})",
				ra.apoios(), pa.inclinacao(), pa.rolagem(), pb.inclinacao(), pb.rolagem());
	}

	/** A distância mínima entre duas seções soltas do destroçado (blocos, entre os retângulos no chão). */
	static final double AFASTADAS = 0.4;

	/**
	 * O curto destroçado: cada seção solta no lugar dela do avião espalhado (o comprimento x1,3, a largura x1,15, mais o acaso), girada,
	 * apoiada no ponto mais baixo do DESENHO dela e rasgada nas juntas; sem as cintas, sem o trem e sem as rodas. Duas seções nunca se
	 * cruzam: a que encosta numa já posta (CaixaAlta, a menos de AFASTADAS) ou sai do quadro sorteia o lugar de novo, cada vez mais longe.
	 */
	private static void destrocado(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, double cx, double y, double cz) {
		long semente = SEMENTE + 6;
		SplittableRandom q = new SplittableRandom(semente ^ 0x0DE5_7120L);
		SplittableRandom outraVez = new SplittableRandom(semente ^ 0x0DE5_7121L);
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(semente, 3, 0);
		List<CaixaAlta> postas = new ArrayList<>();
		for (Montagem.Parte p : Montagem.partes(f, n, true, semente)) {
			FamiliaDeAviao.Secao s = p.secao();
			Papel papel = s.papel();
			boolean fuselagem = papel.daFuselagem();
			double wx = cx + s.x() / 16.0 * 1.15 + (q.nextDouble() - 0.5) * 5;
			double wz = cz + (s.z() - f.centro(n)[2]) / 16.0 * 1.2 + (q.nextDouble() - 0.5) * 4;
			float rumo = (float) (RUMO + (q.nextDouble() - 0.5) * (fuselagem ? 60 : 80));
			float incl = (float) ((q.nextDouble() - 0.5) * 12);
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
			int menos = bits(p.tipo(), "cinta_frente", "cinta_tras", "trem", "trem_e", "trem_d", "trem_quebrado", "trem_quebrado_e", "trem_quebrado_d",
					"ponta_curva_cima", "ponta_curva_baixo");
			Montagem.Acabamento a = ac.apply(p).comAmassado(p.tipo().filtrar(amassado)).comExtras(0, menos).comRodas(2);
			FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(papel, s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
			Carro solta = Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), new Montagem.Pose(0, 0, 0, rumo, incl, rol), a,
					semente);
			double baixo = maisBaixoDoDesenho(solta);
			Carro posta = null;
			for (int vez = 0; vez < 60 && posta == null; vez++) {
				double raio = vez * 0.5;
				double ang = outraVez.nextDouble() * 2 * Math.PI;
				Carro tenta = solta.comLugar(Montagem.quantizar(wx + Math.cos(ang) * raio), Montagem.quantizar(wz + Math.sin(ang) * raio),
						Montagem.quantizar(y - baixo - VitrineDosAvioes.ENTERRADA));
				CaixaAlta ca = CaixaAlta.de(tenta);
				if (!CaixaAlta.cruzam(List.of(ca), postas, AFASTADAS) && noQuadro(ca, cx, cz)) {
					posta = tenta;
					postas.add(ca);
				}
			}
			if (posta == null) {
				DevilsDenDev.LOGGER.warn("[dd] vitrine internacional, destroçado: a seção {} não achou lugar livre (fica de fora)", p.tipo().nome());
				continue;
			}
			c.secao(posta, p.ordem(), new double[] {posta.x(), posta.chao(), posta.z()});
		}
		c.porta = new double[] {cx, y + 3, cz};
	}

	private static boolean noQuadro(CaixaAlta ca, double cx, double cz) {
		for (double[] k : ca.caixa().cantos()) {
			if (Math.abs(k[0] - cx) > SX / 2.0 - 1 || Math.abs(k[1] - cz) > SZ / 2.0 - 1) {
				return false;
			}
		}
		return true;
	}

	/** O ponto mais baixo do desenho do veículo em relação ao chão dele (blocos); sem o desenho, o das caixas. */
	private static double maisBaixoDoDesenho(Carro c) {
		double baixo = Double.MAX_VALUE;
		for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(c)) {
			baixo = Math.min(baixo, k.p()[1] - c.chao());
		}
		if (baixo != Double.MAX_VALUE) {
			return baixo;
		}
		Postura.Matriz m = Postura.matriz(c);
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				baixo = Math.min(baixo, m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5])[1]);
			}
		}
		return baixo;
	}

	/**
	 * O médio queimado: a cor do esquema desbotada pelo calor e a ferrugem QUEIMADO (a fuligem da camada 5), sem o vidro, a coroa
	 * queimada nos tonéis, sem o trem (os tocos e as pernas dobradas do principal), de barriga nas naceles e na barriga do nariz, com as
	 * guardas e o centro de massa.
	 */
	private static void queimado(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz) {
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
		grupo(c, partes, pose, mexer, semente, Montagem.centro(f, n, pose));
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine internacional, queimado: apoios {}, inclinação {}, rolagem {}", r.apoios(), pose.inclinacao(), pose.rolagem());
	}

	// ================================================================================================= a câmera

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Vitrine v = ultima;
		if (v == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] rode antes a /dd aviao vitrine internacional"));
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
		double[] alvo = {v.meios()[n][0], v.y() + 4.5, v.meios()[n][2]};
		double[] d = switch (vista) {
			case "lado" -> new double[] {-1, 0};
			case "outro_lado" -> new double[] {1, 0};
			case "frente" -> new double[] {0, -1};
			case "tras" -> new double[] {0, 1};
			case "diagonal_tras" -> new double[] {-Math.sqrt(0.5), Math.sqrt(0.5)};
			case "cima" -> new double[] {0, 0.001};
			case "porta" -> new double[] {-0.8, -0.6};
			default -> new double[] {-Math.sqrt(0.5), -Math.sqrt(0.5)};
		};
		if ("porta".equals(vista) && v.portas()[n] != null) {
			alvo = v.portas()[n].clone();
		}
		double camX = alvo[0] + d[0] * dist;
		double camZ = alvo[2] + d[1] * dist;
		double camY = v.y() + alt;
		float yaw = (float) Math.toDegrees(Math.atan2(-(alvo[0] - camX), alvo[2] - camZ));
		double horizontal = Math.hypot(alvo[0] - camX, alvo[2] - camZ);
		float pitch = "cima".equals(vista) ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvo[1], Math.max(0.01, horizontal)));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] aviao ir internacional %d (%s): %s, a %d blocos, %d acima do pátio", n, CENAS[n], vista, dist, alt);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
