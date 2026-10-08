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
import com.devilsden.carros.FamiliasNacionais;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Montagem;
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
 * A vitrine do NACIONAL (M4A2c, 08/10/2026; o plano do M4A2, 8.3: "/dd aviao vitrine nacional"; proposta do agente), debaixo de
 * {@code /dd aviao vitrine}:
 * <pre>
 * /dd aviao vitrine nacional                   limpa um pátio de concreto a sudeste de quem chamou (4 x 2 cenas de 60 x 72 blocos, o ar
 *                                              limpo até 30 de altura) e põe as 8 cenas do jato regional, o nariz para o norte
 * /dd aviao vitrine nacional ir N VISTA DIST ALT   a câmera na cena N da última vitrine nacional (as vistas da vitrine dos aviões)
 * </pre>
 * Cada cena tem UM DOS 8 ESQUEMAS NACIONAIS (a cena k, o NA(k+1): FamiliasNacionais.esquemas; sem letra, número nem emblema), para o
 * dono ver as 8 pinturas e os 2 modelos: 0 o curto (a classe E175) inteiro, sem a ponta curva, a ferrugem POUCA, a porta fechada; 1 o
 * longo (E190) inteiro com a porta 1E aberta e a ESCADA EMBUTIDA, a ferrugem MÉDIA; 2 o longo com a porta 1E aberta SEM a escada (a
 * outra metade das portas abertas) e o escorregador murcho, a ferrugem MUITA; 3 o curto AMASSADO (o radome rachado, a mossa e o
 * raspado nos tonéis, o flap pendurado da asa direita, a carenagem aberta do motor esquerdo); 4 o curto de NARIZ NO CHÃO (o trem do
 * nariz quebrado: a pose pelos 3 apoios, com as guardas); 5 o longo PARTIDO EM 2 (atrás da asa; o destroço); 6 o curto DESTROÇADO
 * (cada seção solta, sem se cruzar, apoiada no desenho dela; o destroço); 7 o longo QUEIMADO (a cor desbotada pelo calor e a
 * fuligem; de barriga). A conta das cenas é a da vitrine dos aviões (VitrineDosAvioes, a do jato_medio), com a geometria desta família
 * (o eixo e a casca pela ficha: FamiliaDeAviao.centro e o apoio "barriga_nariz").
 * ⚠ Escreve no mundo de teste.
 */
final class VitrineNacional {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final int COLUNAS = 4;
	private static final int MARGEM = 8;
	/** O rumo dos aviões da vitrine: o nariz para o norte (-z); com ele, o espaço do avião é o do mundo (x para leste). */
	private static final float RUMO = 180;
	/** A semente das cenas (fixa: a vitrine sai igual toda vez). */
	private static final long SEMENTE = 0x7A1A_2026_C008L;
	static final String[] CENAS = {"curto inteiro, sem a ponta curva, a ferrugem pouca (NA1)", "longo com a porta 1E aberta e a escada embutida, a ferrugem média (NA2)",
		"longo com a porta 1E aberta sem a escada, o escorregador murcho, a ferrugem muita (NA3)", "curto amassado (NA4)", "curto de nariz no chão (NA5)",
		"longo partido em 2, o destroço (NA6)", "curto destroçado, as seções espalhadas (NA7)", "longo queimado (NA8)"};
	/** A ferrugem de cada cena (0: a do sorteio pelo grau de destruição; PinturasDeAviao.ferrugem). */
	static final int[] FERRUGEM_DAS_CENAS = {1, 2, 3, 0, 0, PinturasDeAviao.DESTROCO, 0, PinturasDeAviao.QUEIMADO};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima", "porta", "par");

	/** A última vitrine: o pátio (y: o topo do concreto), o meio e a porta 1E de cada cena (o ir lê). */
	private record Vitrine(int y, double[][] meios, double[][] portas) {
	}

	private static volatile Vitrine ultima;

	private VitrineNacional() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// o literal "nacional" debaixo do "vitrine": o Brigadier escolhe o literal antes do argumento FAMILIA da vitrine dos aviões
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao").then(Commands.literal("vitrine").then(Commands.literal("nacional")
				.executes(VitrineNacional::vitrine)
				.then(Commands.literal("ir").then(Commands.argument("n", IntegerArgumentType.integer(0, CENAS.length - 1))
						.then(Commands.argument("vista", StringArgumentType.word())
								.then(Commands.argument("dist", IntegerArgumentType.integer(0, 2000))
										.then(Commands.argument("alt", IntegerArgumentType.integer(-20, 400)).executes(VitrineNacional::ir))))))))));
	}

	// ============================================================================================== a vitrine

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		FamiliaDeAviao f = FamiliasNacionais.jatoRegional();
		if (f == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] não há a família " + FamiliasNacionais.JATO_REGIONAL));
			return 0;
		}
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState ar = Blocks.AIR.defaultBlockState();
		int x0 = px + MARGEM;
		int z0 = pz + MARGEM;
		for (int x = x0 - 2; x <= x0 + COLUNAS * VitrineDosAvioes.SX + 2; x++) {
			for (int z = z0 - 2; z <= z0 + 2 * VitrineDosAvioes.SZ + 2; z++) {
				level.setBlock(pos.set(x, py - 1, z), concreto, FLAGS);
				for (int y = 0; y <= VitrineDosAvioes.AR; y++) {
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
			double cx = x0 + (k % COLUNAS) * VitrineDosAvioes.SX + VitrineDosAvioes.SX / 2.0;
			double cz = z0 + (k / COLUNAS) * VitrineDosAvioes.SZ + VitrineDosAvioes.SZ / 2.0;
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
				if (!colunaDoMeio(s, minhas)) {
					semMeio++;
					DevilsDenDev.LOGGER.warn("[dd] vitrine nacional, cena {}: a seção {} ficou sem o bloco do meio", k, s.tipo().nome());
				}
				Estacionar.Grupo g = new Estacionar.Grupo(c.centros.get(i), c.ordens.get(i), minhas);
				for (long ch : chunks(minhas)) {
					Estacionar.colocar(level, s, Mecanismo.REPOUSO, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16, pos, g);
				}
				secoes++;
			}
		}
		ultima = new Vitrine(py, meios, portas);
		DesenhoDoModelo.soltar();
		String texto = String.format(Locale.ROOT,
				"[dd] vitrine nacional (%s): %d cenas, %d seções, %d células (cada uma de uma seção só), %d seções sem o bloco do meio; a conta"
						+ " em %.1f ms; o pátio de (%d, %d) a (%d, %d), y %d",
				f.id(), CENAS.length, secoes, celulas, semMeio, conta / 1e6, x0, z0, x0 + COLUNAS * VitrineDosAvioes.SX, z0 + 2 * VitrineDosAvioes.SZ, py);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static boolean colunaDoMeio(Carro c, Set<Long> minhas) {
		for (long k : minhas) {
			if (BlockPos.getX(k) == c.mestreX() && BlockPos.getZ(k) == c.mestreZ()) {
				return true;
			}
		}
		return false;
	}

	private static Set<Long> chunks(Set<Long> minhas) {
		Set<Long> saida = new TreeSet<>();
		for (long k : minhas) {
			saida.add(ChunkPos.asLong(BlockPos.getX(k) >> 4, BlockPos.getZ(k) >> 4));
		}
		return saida;
	}

	// ================================================================================================= as cenas

	static VitrineDosAvioes.Cena cena(int k, FamiliaDeAviao f, double cx, double y, double cz) {
		int curto = FamiliasNacionais.CURTO;
		int longo = FamiliasNacionais.LONGO;
		PinturasDeAviao.Esquema e = FamiliasNacionais.esquemas().get(k);
		PoseNosApoios.Chao chao = (x, z) -> y;
		VitrineDosAvioes.Cena c = new VitrineDosAvioes.Cena();
		Montagem.Pose reto = new Montagem.Pose(cx, y, cz, RUMO, 0, 0);
		switch (k) {
			case 0 -> inteiro(c, f, curto, false, reto, e, SEMENTE + 1, FERRUGEM_DAS_CENAS[0], p -> null);
			case 1 -> inteiro(c, f, longo, true, reto, e, SEMENTE + 2, FERRUGEM_DAS_CENAS[1],
					p -> p.secao().papel() == Papel.NARIZ ? new int[] {0, bits(p.tipo(), FamiliasNacionais.ACESSORIO_DA_ESCADA)} : null);
			case 2 -> inteiro(c, f, longo, true, reto, e, SEMENTE + 3, FERRUGEM_DAS_CENAS[2],
					p -> p.secao().papel() == Papel.NARIZ ? new int[] {0, bits(p.tipo(), "escorregador")} : null);
			case 3 -> amassado(c, f, curto, reto, e);
			case 4 -> narizNoChao(c, f, curto, chao, cx, cz, e);
			case 5 -> partido(c, f, longo, chao, cx, cz, e);
			case 6 -> destrocado(c, f, curto, cx, y, cz, e);
			default -> queimado(c, f, longo, chao, cx, cz, e);
		}
		return c;
	}

	/**
	 * O acabamento do avião com o esquema 'e' (as cores desbotadas uma vez; a ferrugem e o vidro pelo grau de destruição, a ferrugem da
	 * cena se 'fixa' > 0; no QUEIMADO, a cor e a cor 2 desbotadas pelo calor).
	 */
	private static Function<Montagem.Parte, Montagem.Acabamento> acabamento(PinturasDeAviao.Esquema e, long semente, int grau, int fixa) {
		SplittableRandom q = new SplittableRandom(semente);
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

	/**
	 * O avião inteiro (D0): 'porta' dá, por parte, {a porta aberta, os acessórios a mais} (null: nada). A porta 1E do nariz fica para a
	 * câmera (a vista "porta").
	 */
	private static void inteiro(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, boolean pontaCurva, Montagem.Pose pose, PinturasDeAviao.Esquema e,
			long semente, int ferrugem, Function<Montagem.Parte, int[]> porta) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 0, ferrugem);
		double[] centro = Montagem.centro(f, n, pose);
		for (Montagem.Parte p : Montagem.partes(f, n, pontaCurva, semente)) {
			Montagem.Acabamento a = ac.apply(p);
			int[] abre = porta.apply(p);
			if (abre != null) {
				a = a.comPorta(abre[0], -1).comExtras(abre[1], 0);
			}
			c.secao(Montagem.carro(p, pose, a, semente), p.ordem(), centro);
		}
		double[] po = f.porta(n);
		c.porta = pose.noMundo(po[0], po[1], po[2]);
	}

	private static int bits(TipoDeCarro t, String... nomes) {
		int b = 0;
		for (String n : nomes) {
			b |= t.bit(n);
		}
		return b;
	}

	/** A forma pelo nome na zona da seção (o tonel virado troca a frente e a traseira, e os lados), somada ao amassado 'a'. */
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

	/**
	 * O curto AMASSADO (de rodas; os amassados do avião parado, nunca em todos: a escolha da cena): o radome rachado, a mossa no lado
	 * esquerdo do tonel da frente e o raspado no de trás, o flap pendurado da asa direita (o "avesso": AmassadoDoAviao.flapPendurado), a
	 * carenagem aberta do motor esquerdo; a ferrugem do sorteio.
	 */
	private static void amassado(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, Montagem.Pose pose, PinturasDeAviao.Esquema e) {
		long semente = SEMENTE + 4;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 0, 0);
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		Function<Montagem.Parte, Montagem.Acabamento> mexer = p -> {
			Montagem.Acabamento a = ac.apply(p);
			int amassado = 0;
			switch (p.secao().papel()) {
				case NARIZ -> amassado = com(amassado, p, Amassado.Zona.FRENTE, "radome_rachado");
				case TONEL -> amassado = com(amassado, p, Amassado.Zona.LADO_E, p.secao().z() < 0 ? "mossa" : "raspado");
				case ASA_EXT -> amassado = p.secao().lado() > 0 ? Amassado.com(0, Amassado.Zona.TRASEIRA, AmassadoDoAviao.flapPendurado(1)) : 0;
				case MOTOR -> amassado = p.secao().lado() < 0 ? com(amassado, p, Amassado.Zona.LADO_E, "carenagem_aberta") : 0;
				default -> {
				}
			}
			return a.comAmassado(p.tipo().filtrar(amassado));
		};
		grupo(c, partes, pose, mexer, semente, Montagem.centro(f, n, pose));
		double[] po = f.porta(n);
		c.porta = pose.noMundo(po[0], po[1], po[2]);
	}

	/** O curto de nariz no chão: o trem do nariz quebrado, a pose pelo radome e pelas rodas principais, com as guardas. */
	private static void narizNoChao(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz,
			PinturasDeAviao.Esquema e) {
		long semente = SEMENTE + 5;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 1, 0);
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
		double[] po = f.porta(n);
		c.porta = pose.noMundo(po[0], po[1], po[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine nacional, nariz no chão: apoios {}, inclinação {}, rolagem {}", r.apoios(), pose.inclinacao(), pose.rolagem());
	}

	/**
	 * O longo partido em 2, atrás da asa: a frente deitada na nacele esquerda (a perna esquerda e a do nariz quebradas), a traseira de
	 * barriga, girada e afastada (os 3 pontos dela: os dois lados de baixo da ponta rasgada, pela casca da família, e a barriga da cauda).
	 */
	private static void partido(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz, PinturasDeAviao.Esquema e) {
		long semente = SEMENTE + 6;
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		int asa = -1;
		for (int i = 0; i < partes.size(); i++) {
			if (partes.get(i).secao().papel() == Papel.TONEL_ASA) {
				asa = i;
			}
		}
		Montagem.Parte depois = partes.get(asa + 1);
		double zQuebra = (partes.get(asa).secao().z() + depois.secao().z()) / 2;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 2, FERRUGEM_DAS_CENAS[5]);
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
		// a geometria da família: o eixo (a altura do meio do avião) e a casca (o eixo menos a barriga do nariz)
		double eixo = f.centro(n)[1];
		double casca = eixo - f.apoio(n, "barriga_nariz").y();
		double zf = depois.secao().z() - depois.tipo().comprimento / 2.0;
		FamiliaDeAviao.Apoio bc = f.apoio(n, "barriga_cauda");
		FamiliaDeAviao.Apoio cc = f.apoio(n, "cone_cauda");
		double xa = -0.45 * casca;
		double xb = 0.3 * casca;
		double[][] pontos = {{xa, eixo - Math.sqrt(casca * casca - xa * xa), zf}, {xb, eixo - Math.sqrt(casca * casca - xb * xb), zf}, {bc.x(), bc.y(), bc.z()}};
		double[] corpo = {0, eixo, (zf + bc.z()) / 2};
		List<double[]> outros = new ArrayList<>(PoseNosApoios.guardas(tras, mexerB));
		outros.add(new double[] {cc.x(), cc.y(), cc.z()});
		PoseNosApoios.Resultado rb = PoseNosApoios.resolverPontos(List.of("quebra_e", "quebra_d", "barriga_cauda"), pontos, corpo, outros, chao, cx + 3.0,
				cz + 4.5, RUMO - 11, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pb = rb.pose();
		grupo(c, tras, pb, mexerB, semente, pb.noMundo(0, eixo, (zf + cc.z()) / 2));
		double[] po = f.porta(n);
		c.porta = pa.noMundo(po[0], po[1], po[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine nacional, partido: a frente nos apoios {} (inclinação {}, rolagem {}), a traseira (inclinação {}, rolagem {})",
				ra.apoios(), pa.inclinacao(), pa.rolagem(), pb.inclinacao(), pb.rolagem());
	}

	/**
	 * O curto destroçado: cada seção solta no lugar dela do avião espalhado (o comprimento x1,3, a largura x1,15, mais o acaso), girada,
	 * apoiada no ponto mais baixo do DESENHO dela (VitrineDosAvioes.ENTERRADA abaixo do chão), rasgada nas juntas; sem as cintas, sem o
	 * trem, sem as rodas; nenhuma cruza outra (a CaixaAlta, a menos de VitrineDosAvioes.AFASTADAS) nem sai do quadro.
	 */
	private static void destrocado(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, double cx, double y, double cz, PinturasDeAviao.Esquema e) {
		long semente = SEMENTE + 7;
		SplittableRandom q = new SplittableRandom(semente ^ 0x0DE5_7120L);
		SplittableRandom outraVez = new SplittableRandom(semente ^ 0x0DE5_7121L);
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 3, 0);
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
				case ASA_INT, ASA_EXT -> {
					// a asa do jato regional é uma peça só por lado (o papel ASA_EXT): a raiz arrancada na fuselagem e a ponta
					amassado = com(amassado, p, Amassado.Zona.LADO_D, "ruptura");
					amassado = com(amassado, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "ponta_arrancada" : "ponta_torta");
					amassado = com(amassado, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? (s.lado() > 0 ? "flap_pendurado_avesso" : "flap_pendurado") : "flap_faltando");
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
			Montagem.Pose so = new Montagem.Pose(0, 0, 0, rumo, incl, rol);
			FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(papel, s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
			Carro solta = Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), so, a, semente);
			double baixo = maisBaixoDoDesenho(solta);
			Carro posta = null;
			for (int vez = 0; vez < 60 && posta == null; vez++) {
				double raio = vez * 0.5;
				double ang = outraVez.nextDouble() * 2 * Math.PI;
				Carro tenta = solta.comLugar(Montagem.quantizar(wx + Math.cos(ang) * raio), Montagem.quantizar(wz + Math.sin(ang) * raio),
						Montagem.quantizar(y - baixo - VitrineDosAvioes.ENTERRADA));
				CaixaAlta ca = CaixaAlta.de(tenta);
				if (!CaixaAlta.cruzam(List.of(ca), postas, VitrineDosAvioes.AFASTADAS) && noQuadro(ca, cx, cz)) {
					posta = tenta;
					postas.add(ca);
				}
			}
			if (posta == null) {
				DevilsDenDev.LOGGER.warn("[dd] vitrine nacional, destroçado: a seção {} não achou lugar livre (fica de fora)", p.tipo().nome());
				continue;
			}
			c.secao(posta, p.ordem(), new double[] {posta.x(), posta.chao(), posta.z()});
		}
		c.porta = new double[] {cx, y + 3, cz};
	}

	private static boolean noQuadro(CaixaAlta ca, double cx, double cz) {
		for (double[] k : ca.caixa().cantos()) {
			if (Math.abs(k[0] - cx) > VitrineDosAvioes.SX / 2.0 - 1 || Math.abs(k[1] - cz) > VitrineDosAvioes.SZ / 2.0 - 1) {
				return false;
			}
		}
		return true;
	}

	/** O ponto mais baixo do DESENHO do veículo em relação ao chão dele (blocos); sem o desenho, o das caixas. */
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

	/** O longo queimado: a cor desbotada pelo calor e a fuligem (a ferrugem QUEIMADO), sem o vidro, a coroa queimada, de barriga. */
	private static void queimado(VitrineDosAvioes.Cena c, FamiliaDeAviao f, int n, PoseNosApoios.Chao chao, double cx, double cz, PinturasDeAviao.Esquema e) {
		long semente = SEMENTE + 8;
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(e, semente, 3, FERRUGEM_DAS_CENAS[7]);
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
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
				null, PoseNosApoios.guardas(partes, mexer), chao, cx, cz, RUMO - 3, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pose = r.pose();
		grupo(c, partes, pose, mexer, semente, Montagem.centro(f, n, pose));
		double[] po = f.porta(n);
		c.porta = pose.noMundo(po[0], po[1], po[2]);
		DevilsDenDev.LOGGER.info("[dd] vitrine nacional, queimado: apoios {}, inclinação {}, rolagem {}", r.apoios(), pose.inclinacao(), pose.rolagem());
	}

	// ================================================================================================= a câmera

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Vitrine v = ultima;
		if (v == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] rode antes a /dd aviao vitrine nacional (o ir lê a última)"));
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
		double[] alvo = {v.meios()[n][0], v.y() + 3.0, v.meios()[n][2]};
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
				alvo = new double[] {(v.meios()[n][0] + v.meios()[m][0]) / 2, v.y() + 3.0, (v.meios()[n][2] + v.meios()[m][2]) / 2};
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
		String texto = String.format(Locale.ROOT, "[dd] aviao vitrine nacional ir %d (%s): %s, a %d blocos, %d acima do pátio", n, CENAS[n], vista, dist, alt);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
