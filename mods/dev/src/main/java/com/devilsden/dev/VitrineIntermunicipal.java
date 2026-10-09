package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeSet;
import java.util.function.BiFunction;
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
import com.devilsden.carros.Intermunicipais;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.PoseNosApoios;
import com.devilsden.carros.Postura;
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
 * A vitrine do INTERMUNICIPAL (M4A2b, 08/10/2026; o plano do M4A2, 8.3; proposta do agente), debaixo de {@code /dd aviao}:
 * <pre>
 * /dd aviao vitrine intermunicipal           limpa um pátio de concreto a sudeste de quem chamou (384 x 128 blocos, o ar limpo até 30
 *                                            de altura) e põe as 20 cenas das três famílias (o teco-teco, o bimotor, o turbo-hélice
 *                                            regional), todas de nariz para o norte
 * /dd aviao intermunicipal N VISTA DIST ALT  a câmera na cena N da última vitrine (as vistas da /dd aviao ir: lado, outro_lado, frente,
 *                                            tras, diagonal, diagonal_tras, cima, porta)
 * </pre>
 * As cenas (CENAS): os dois modelos do teco-teco (o triciclo e a bequilha, de nariz para cima) com as pinturas particulares, o nariz no
 * chão, o cavalo-de-pau da bequilha, o CAPOTADO e o PILONADO (o nariz enterrado num buraco de 2 blocos que a vitrine cava: a crítica do
 * M4A2, 10), o partido, o destroçado com a lona rasgada e o queimado; o bimotor inteiro com os tanques, com a perna quebrada, de
 * barriga, destroçado e queimado; o turbo-hélice curto com a escada embutida, o longo, o de nariz no chão, o partido, o destroçado e o
 * queimado. As poses são as dos 3 apoios com as GUARDAS (os cantos das caixas de todas as seções) e o centro de massa; no destroçado,
 * cada seção solta fica no ponto mais baixo do DESENHO dela e nenhuma encosta noutra. Cada seção vai no mundo pelo Estacionar.colocar
 * com o grupo (o meio do avião, a ordem e as células que são dela), em cada chunk que as células tocam, como no mundo de verdade. A
 * mensagem diz quantas seções, quantas células e quantas ficaram sem o bloco do meio (tem de ser 0). ⚠ Escreve no mundo de teste.
 */
final class VitrineIntermunicipal {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	static final int AR = 30;
	private static final int MARGEM = 8;
	/** O pátio: a largura e a funda (blocos). */
	static final int LARGURA = 384;
	static final int FUNDO = 128;
	/** O rumo dos aviões: o nariz para o norte (-z); com ele, o espaço do avião é o do mundo (x para leste). */
	private static final float RUMO = 180;
	private static final int COR_DA_CIDADE = 0x3F6E8C;
	private static final long SEMENTE = 0x7A1A_2026_1008L ^ 0xB0B0L;
	/** A profundidade do buraco do pilonado (blocos: o nariz enterrado). */
	static final int BURACO = 2;

	/** Uma cena: o nome, a família, o comprimento, e o quadro (x0, z0, a largura e a funda, no pátio). */
	record Spec(String nome, String familia, int n, int x0, int z0, int sx, int sz) {
		double cx(double origemX) {
			return origemX + this.x0 + this.sx / 2.0;
		}

		double cz(double origemZ) {
			return origemZ + this.z0 + this.sz / 2.0;
		}
	}

	static final Spec[] CENAS = {
		new Spec("teco-teco triciclo, inteiro (a pintura P1, a polaina, a porta aberta)", "teco_teco", 1, 0, 0, 32, 32),
		new Spec("teco-teco de bequilha, inteiro (o amarelo-teco, de nariz para cima)", "teco_teco", 2, 32, 0, 32, 32),
		new Spec("teco-teco de nariz no chão (D1: o trem do nariz quebrado, a hélice torta)", "teco_teco", 1, 64, 0, 32, 32),
		new Spec("teco-teco de bequilha no cavalo-de-pau (D1: a mola esquerda quebrada)", "teco_teco", 2, 96, 0, 32, 32),
		new Spec("teco-teco capotado (D2: de rodas para cima, o teto afundado)", "teco_teco", 1, 128, 0, 32, 32),
		new Spec("teco-teco pilonado (D2: o nariz enterrado, a cauda para o alto)", "teco_teco", 1, 160, 0, 32, 32),
		new Spec("teco-teco partido (D2: a cauda arrancada)", "teco_teco", 2, 192, 0, 32, 32),
		new Spec("teco-teco destroçado (D3: as seções espalhadas, a lona rasgada)", "teco_teco", 1, 224, 0, 32, 32),
		new Spec("teco-teco queimado (de barriga)", "teco_teco", 2, 256, 0, 32, 32),
		new Spec("bimotor inteiro (os tanques das pontas, a porta aberta)", "bimotor", 1, 0, 32, 32, 32),
		new Spec("bimotor com a perna esquerda quebrada (D1)", "bimotor", 1, 32, 32, 32, 32),
		new Spec("bimotor de barriga (D2: o trem recolhido, as hélices tortas)", "bimotor", 1, 64, 32, 32, 32),
		new Spec("bimotor destroçado (D3)", "bimotor", 1, 96, 32, 32, 32),
		new Spec("bimotor queimado (de barriga)", "bimotor", 1, 128, 32, 32, 32),
		new Spec("turbo-hélice curto (o ATR 42), inteiro, a escada embutida", "turboelice_regional", 1, 0, 64, 64, 64),
		new Spec("turbo-hélice longo (o ATR 72), inteiro, a hélice direita que falta", "turboelice_regional", 2, 64, 64, 64, 64),
		new Spec("turbo-hélice de nariz no chão (D1)", "turboelice_regional", 2, 128, 64, 64, 64),
		new Spec("turbo-hélice partido (D2: atrás da asa)", "turboelice_regional", 2, 192, 64, 64, 64),
		new Spec("turbo-hélice destroçado (D3)", "turboelice_regional", 2, 256, 64, 64, 64),
		new Spec("turbo-hélice queimado (de barriga)", "turboelice_regional", 2, 320, 64, 64, 64),
	};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima", "porta");

	/** A última vitrine: o pátio (y: o topo do concreto) e o meio e a porta de cada cena (o ir lê). */
	private record Vitrine(int y, double[][] meios, double[][] portas) {
	}

	private static volatile Vitrine ultima;

	private VitrineIntermunicipal() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aviao")
				.then(Commands.literal("vitrine").then(Commands.literal("intermunicipal").executes(VitrineIntermunicipal::vitrine)))
				.then(Commands.literal("intermunicipal").then(Commands.argument("n", IntegerArgumentType.integer(0, CENAS.length - 1))
						.then(Commands.argument("vista", StringArgumentType.word())
								.then(Commands.argument("dist", IntegerArgumentType.integer(0, 2000))
										.then(Commands.argument("alt", IntegerArgumentType.integer(-20, 400)).executes(VitrineIntermunicipal::ir))))))));
	}

	// ============================================================================================== a cena

	/** O que uma cena põe: as seções (com a ordem e o meio do grupo de cada uma), a porta, o chão (com o buraco) e o buraco. */
	static final class Cena {
		final List<Carro> secoes = new ArrayList<>();
		final List<Integer> ordens = new ArrayList<>();
		final List<double[]> centros = new ArrayList<>();
		double[] porta;
		PoseNosApoios.Chao chao;
		/** O buraco do pilonado (x0, z0, x1, z1 em blocos: as colunas de x0 a x1 - 1), ou null. */
		int[] buraco;
		String pose = "";

		void secao(Carro c, int ordem, double[] centro) {
			this.secoes.add(c);
			this.ordens.add(ordem);
			this.centros.add(centro);
		}
	}

	private static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int px = jogador.getBlockX();
		int py = jogador.getBlockY();
		int pz = jogador.getBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState ar = Blocks.AIR.defaultBlockState();
		int x0 = px + MARGEM;
		int z0 = pz + MARGEM;
		for (int x = x0 - 2; x <= x0 + LARGURA + 2; x++) {
			for (int z = z0 - 2; z <= z0 + FUNDO + 2; z++) {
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
			double cx = CENAS[k].cx(x0);
			double cz = CENAS[k].cz(z0);
			meios[k] = new double[] {cx, py, cz};
			long t0 = System.nanoTime();
			Cena c = cena(k, cx, py, cz);
			List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
			conta += System.nanoTime() - t0;
			portas[k] = c.porta;
			if (c.buraco != null) {
				// o buraco do pilonado: o concreto sai BURACO blocos e fica no fundo
				for (int x = c.buraco[0]; x < c.buraco[2]; x++) {
					for (int z = c.buraco[1]; z < c.buraco[3]; z++) {
						for (int d = 1; d <= BURACO; d++) {
							level.setBlock(pos.set(x, py - d, z), ar, FLAGS);
						}
						level.setBlock(pos.set(x, py - BURACO - 1, z), concreto, FLAGS);
					}
				}
			}
			for (int i = 0; i < c.secoes.size(); i++) {
				Carro s = c.secoes.get(i);
				Set<Long> minhas = donos.get(i);
				celulas += minhas.size();
				boolean meio = false;
				for (long q : minhas) {
					meio |= BlockPos.getX(q) == s.mestreX() && BlockPos.getZ(q) == s.mestreZ();
				}
				if (!meio) {
					semMeio++;
					DevilsDenDev.LOGGER.warn("[dd] vitrine do intermunicipal, cena {}: a seção {} ficou sem o bloco do meio", k, s.tipo().nome());
				}
				Estacionar.Grupo g = new Estacionar.Grupo(c.centros.get(i), c.ordens.get(i), minhas);
				Set<Long> chunks = new TreeSet<>();
				for (long q : minhas) {
					chunks.add(ChunkPos.asLong(BlockPos.getX(q) >> 4, BlockPos.getZ(q) >> 4));
				}
				for (long ch : chunks) {
					Estacionar.colocar(level, s, Mecanismo.REPOUSO, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16, pos, g);
				}
				secoes++;
			}
			DevilsDenDev.LOGGER.info("[dd] vitrine do intermunicipal, cena {} ({}): {}", k, CENAS[k].nome(), c.pose);
		}
		ultima = new Vitrine(py, meios, portas);
		DesenhoDoModelo.soltar();
		String texto = String.format(Locale.ROOT,
				"[dd] vitrine do intermunicipal: %d cenas, %d seções, %d células (cada uma de uma seção só), %d seções sem o bloco do meio; a conta"
						+ " em %.1f ms; o pátio de (%d, %d) a (%d, %d), y %d",
				CENAS.length, secoes, celulas, semMeio, conta / 1e6, x0, z0, x0 + LARGURA, z0 + FUNDO, py);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	// ============================================================================================== as cenas

	/** A cena k no pátio (o meio dela em cx, cz; o chão em y). */
	static Cena cena(int k, double cx, double y, double cz) {
		Spec s = CENAS[k];
		FamiliaDeAviao f = FamiliasDeAviao.porId(s.familia());
		int n = s.n();
		long semente = SEMENTE + k * 7919L;
		Cena c = new Cena();
		c.chao = (x, z) -> y;
		PoseNosApoios.Faixa parado = PoseNosApoios.Faixa.PARADO;
		List<String> rodas = Intermunicipais.apoiosDeRodas();
		// o trem quebrado no lugar do inteiro (a polaina sai junto: o Intermunicipais.coerente)
		String[] tremDoTeco = {"trem"};
		switch (k) {
			case 0 -> pousado(c, f, n, semente, 0, false, "P1", (p, a) -> p.secao().papel() == Papel.NARIZ ? mais(a, p, "carenagem_das_rodas").comPorta(0, -1) : a,
					rodas, List.of(), cx, cz, parado);
			case 1 -> pousado(c, f, n, semente, 0, false, "P11", (p, a) -> a, rodas, List.of(), cx, cz, parado);
			case 2 -> pousado(c, f, n, semente, 1, false, "P5", (p, a) -> p.secao().papel() == Papel.NARIZ
					? forma(troca(a, p, tremDoTeco, "trem_quebrado"), p, Amassado.Zona.FRENTE, "radome_rachado") : a,
					List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), cx, cz, parado);
			case 3 -> pousado(c, f, n, semente, 1, false, "P8", (p, a) -> p.secao().papel() == Papel.NARIZ ? troca(a, p, tremDoTeco, "trem_quebrado") : a,
					List.of("principal_d", "roda_nariz", "nacele_e"), List.of("principal_e"), cx, cz, new PoseNosApoios.Faixa(-15, 20, -35, 35));
			case 4 -> pousado(c, f, n, semente, 2, false, "P2", (p, a) -> p.secao().papel() == Papel.NARIZ
					? forma(forma(a, p, Amassado.Zona.TETO, "afundado"), p, Amassado.Zona.FRENTE, "radome_rachado") : a,
					List.of("topo_asa_e", "topo_asa_d", "topo_deriva"), List.of(), cx, cz, PoseNosApoios.Faixa.CAPOTADO);
			case 5 -> {
				c.chao = buraco(cx, y, cz);
				c.buraco = new int[] {(int) Math.floor(cx) - 2, (int) Math.floor(cz) - 4, (int) Math.floor(cx) + 2, (int) Math.floor(cz)};
				pousado(c, f, n, semente, 2, false, "P10", (p, a) -> p.secao().papel() == Papel.NARIZ
						? forma(troca(a, p, tremDoTeco, "trem_quebrado"), p, Amassado.Zona.FRENTE, "radome_rachado") : a,
						List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), cx, cz, PoseNosApoios.Faixa.PILONADO);
			}
			case 6 -> partido(c, f, n, semente, "P4", y, cx, cz);
			case 7 -> destrocado(c, f, n, semente, cx, y, cz, s);
			case 8 -> pousado(c, f, n, semente, 3, true, "P3", (p, a) -> {
				Montagem.Acabamento b = semTrem(a, p);
				return switch (p.secao().papel()) {
					case NARIZ -> forma(forma(b, p, Amassado.Zona.TETO, "sem_coroa"), p, Amassado.Zona.FRENTE, "radome_arrancado");
					case TONEL_ASA -> forma(b, p, Amassado.Zona.TETO, "sem_coroa");
					default -> b;
				};
			}, List.of("barriga_nariz", "nacele_e", "nacele_d"), List.of("roda_nariz", "principal_e", "principal_d", "bequilha"), cx, cz, parado);
			case 9 -> pousado(c, f, n, semente, 0, false, "P6", (p, a) -> switch (p.secao().papel()) {
				case NARIZ -> a.comPorta(0, -1);
				case TONEL_ASA -> mais(a, p, "tanques_de_ponta");
				default -> a;
			}, rodas, List.of(), cx, cz, parado);
			case 10 -> pousado(c, f, n, semente, 1, false, "P9", (p, a) -> switch (p.secao().papel()) {
				case TONEL_ASA -> troca(a, p, new String[] {"trem_e"}, "trem_quebrado_e");
				case MOTOR -> p.secao().lado() < 0 ? forma(a, p, Amassado.Zona.FRENTE, "bocal_amassado") : a;
				default -> a;
			}, List.of("roda_nariz", "principal_d", "nacele_e"), List.of("principal_e"), cx, cz, parado);
			case 11 -> pousado(c, f, n, semente, 2, false, "P12", (p, a) -> barriga(a, p), List.of("barriga_nariz", "nacele_e", "nacele_d"),
					List.of("roda_nariz", "principal_e", "principal_d"), cx, cz, parado);
			case 12 -> destrocado(c, f, n, semente, cx, y, cz, s);
			case 13 -> pousado(c, f, n, semente, 3, true, "P7", (p, a) -> barriga(a, p), List.of("barriga_nariz", "nacele_e", "nacele_d"),
					List.of("roda_nariz", "principal_e", "principal_d"), cx, cz, parado);
			case 14 -> pousado(c, f, n, semente, 0, false, null, (p, a) -> p.secao().papel() == Papel.CAUDA
					? new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), a.rodas(), a.amassado(), -1, 0,
							a.extrasMais() | p.tipo().bit("escada"), a.extrasMenos()) : a, rodas, List.of(), cx, cz, parado);
			case 15 -> pousado(c, f, n, semente, 0, false, null, (p, a) -> p.secao().papel() == Papel.MOTOR && p.secao().lado() > 0
					? a.comAmassado(0).comExtras(0, bits(p, "helice")) : a, rodas, List.of(), cx, cz, parado);
			case 16 -> pousado(c, f, n, semente, 1, false, null, (p, a) -> p.secao().papel() == Papel.NARIZ
					? forma(troca(a, p, new String[] {"trem"}, "trem_quebrado"), p, Amassado.Zona.FRENTE, "radome_rachado") : a,
					List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), cx, cz, parado);
			case 17 -> partido(c, f, n, semente, null, y, cx, cz);
			case 18 -> destrocado(c, f, n, semente, cx, y, cz, s);
			default -> pousado(c, f, n, semente, 3, true, null, (p, a) -> {
				Montagem.Acabamento b = barriga(a, p);
				return p.secao().papel() == Papel.TONEL || p.secao().papel() == Papel.TONEL_ASA || p.secao().papel() == Papel.NARIZ
						? forma(b, p, Amassado.Zona.TETO, "sem_coroa") : b;
			}, List.of("barriga_nariz", "sponson_e", "sponson_d"), List.of("roda_nariz", "principal_e", "principal_d"), cx, cz, parado);
		}
		return c;
	}

	/** O chão com o buraco do pilonado (o nariz enterrado: BURACO blocos, 4 de largura e 4 à frente do meio da cena). */
	static PoseNosApoios.Chao buraco(double cx, double y, double cz) {
		int bx = (int) Math.floor(cx);
		int bz = (int) Math.floor(cz);
		return (x, z) -> x >= bx - 2 && x < bx + 2 && z >= bz - 4 && z < bz ? y - BURACO : y;
	}

	/**
	 * O acabamento do intermunicipal (a pintura particular pelo nome, ou a do sorteio), com a cena por cima ('mexer') e coerente
	 * (Intermunicipais.comCena: a polaina sai com o trem, a hélice com o capô arrancado).
	 */
	private static Function<Montagem.Parte, Montagem.Acabamento> acabamento(FamiliaDeAviao f, int n, long semente, int grau, boolean fogo, String pintura,
			BiFunction<Montagem.Parte, Montagem.Acabamento, Montagem.Acabamento> mexer) {
		Function<Montagem.Parte, Montagem.Acabamento> base = Intermunicipais.acabamento(f, n, semente, grau, fogo, PinturasDeAviao.Classe.REGIONAL,
				COR_DA_CIDADE, SEMENTE, pintura == null ? null : Intermunicipais.particular(pintura));
		return Intermunicipais.comCena(base, mexer);
	}

	private static int bits(Montagem.Parte p, String... nomes) {
		int b = 0;
		for (String n : nomes) {
			b |= p.tipo().bit(n);
		}
		return b;
	}

	private static Montagem.Acabamento mais(Montagem.Acabamento a, Montagem.Parte p, String... nomes) {
		return a.comExtras(bits(p, nomes), 0);
	}

	/** Troca os acessórios 'menos' pelo 'mais' (o trem pelo trem quebrado). */
	private static Montagem.Acabamento troca(Montagem.Acabamento a, Montagem.Parte p, String[] menos, String mais) {
		return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), a.rodas(), a.amassado(), a.portaAberta(),
				a.portaFaltando(), (a.extrasMais() & ~bits(p, menos)) | bits(p, mais), a.extrasMenos() | bits(p, menos));
	}

	/** A forma pelo nome na zona da seção, por cima do amassado do acabamento (a que o papel não tem: fica como está). */
	private static Montagem.Acabamento forma(Montagem.Acabamento a, Montagem.Parte p, Amassado.Zona z, String nome) {
		return a.comAmassado(p.tipo().filtrar(Intermunicipais.com(a.amassado(), p.secao().papel(), z, nome)));
	}

	/**
	 * Sem o trem (o queimado, o de barriga): as rodas, o trem e a escada fora (a polaina sai pelo Intermunicipais.coerente); o trem
	 * quebrado do principal (os tocos) no lugar.
	 */
	private static Montagem.Acabamento semTrem(Montagem.Acabamento a, Montagem.Parte p) {
		int menos = bits(p, "trem", "trem_e", "trem_d", "trem_quebrado", "escada");
		int maisQ = bits(p, "trem_quebrado_e", "trem_quebrado_d");
		return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, a.amassado(), -1, -1, (a.extrasMais() & ~menos) | maisQ,
				a.extrasMenos() | menos);
	}

	/** O avião de barriga: sem o trem, as hélices tortas, a tampa do motor esquerdo aberta. */
	private static Montagem.Acabamento barriga(Montagem.Acabamento a, Montagem.Parte p) {
		Montagem.Acabamento b = semTrem(a, p);
		if (p.secao().papel() == Papel.MOTOR) {
			b = forma(b, p, Amassado.Zona.FRENTE, "bocal_amassado");
			if (p.secao().lado() < 0) {
				b = forma(b, p, Amassado.Zona.LADO_E, "carenagem_aberta");
			}
		}
		return b;
	}

	/** O avião inteiro (ou avariado) na pose dos 3 apoios, com as guardas e o centro de massa. */
	private static void pousado(Cena c, FamiliaDeAviao f, int n, long semente, int grau, boolean fogo, String pintura,
			BiFunction<Montagem.Parte, Montagem.Acabamento, Montagem.Acabamento> mexer, List<String> apoios, List<String> ausentes, double cx, double cz,
			PoseNosApoios.Faixa faixa) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(f, n, semente, grau, fogo, pintura, mexer);
		List<Montagem.Parte> partes = Montagem.partes(f, n, false, semente);
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, apoios, ausentes, null, PoseNosApoios.guardas(partes, ac), c.chao, cx, cz, RUMO, faixa);
		Montagem.Pose pose = r.pose();
		double[] centro = Montagem.centro(f, n, pose);
		for (Montagem.Parte p : partes) {
			c.secao(Montagem.carro(p, pose, ac.apply(p), semente), p.ordem(), centro);
		}
		double[] porta = f.porta(n);
		c.porta = pose.noMundo(porta[0], porta[1], porta[2]);
		c.pose = String.format(Locale.ROOT, "apoios %s, inclinação %.1f, rolagem %.1f, vão %.3f, folga %.3f", r.apoios(), pose.inclinacao(), pose.rolagem(),
				r.vao(), r.folgaDosOutros());
	}

	/**
	 * O PARTIDO: a frente (até a asa: a cabine e a asa dos pequenos, ou do nariz ao tonel da asa, as asas e os motores do turbo-hélice)
	 * na pose dela, rasgada atrás e o trem do nariz quebrado; a traseira (a cauda, com a deriva e os tonéis de trás) girada e afastada,
	 * de barriga, rasgada na frente (a pose pelos 3 pontos dela).
	 */
	private static void partido(Cena c, FamiliaDeAviao f, int n, long semente, String pintura, double y, double cx, double cz) {
		List<Montagem.Parte> partes = Montagem.partes(f, n, false, semente);
		boolean turbo = Intermunicipais.TURBOELICE.equals(f.id());
		double zQuebra;
		if (turbo) {
			double zAsa = 0;
			double zDepois = Double.MAX_VALUE;
			for (Montagem.Parte p : partes) {
				if (p.secao().papel() == Papel.TONEL_ASA) {
					zAsa = p.secao().z();
				}
			}
			for (Montagem.Parte p : partes) {
				if (p.secao().papel().daFuselagem() && p.secao().z() > zAsa) {
					zDepois = Math.min(zDepois, p.secao().z());
				}
			}
			zQuebra = (zAsa + zDepois) / 2;
		} else {
			zQuebra = Double.MAX_VALUE;
			for (Montagem.Parte p : partes) {
				if (p.secao().papel() == Papel.CAUDA) {
					zQuebra = p.secao().z() - 1;
				}
			}
		}
		final double zq = zQuebra;
		List<Montagem.Parte> frente = new ArrayList<>();
		List<Montagem.Parte> tras = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			Papel papel = p.secao().papel();
			boolean daTraseira = papel == Papel.CAUDA || papel == Papel.DERIVA || papel == Papel.PROFUNDOR || papel == Papel.TONEL && p.secao().z() > zq;
			(daTraseira ? tras : frente).add(p);
		}
		Montagem.Parte primeiraDeTras = null;
		for (Montagem.Parte p : tras) {
			if (p.secao().papel().daFuselagem() && (primeiraDeTras == null || p.secao().z() < primeiraDeTras.secao().z())) {
				primeiraDeTras = p;
			}
		}
		final Montagem.Parte quebra = primeiraDeTras;
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(f, n, semente, 2, false, pintura, (p, a) -> {
			Montagem.Acabamento b = a;
			switch (p.secao().papel()) {
				case NARIZ -> {
					b = troca(b, p, new String[] {"trem"}, "trem_quebrado");
					if (!turbo) {
						b = forma(b, p, Amassado.Zona.TRASEIRA, "ruptura");
					}
				}
				case TONEL_ASA -> b = turbo ? forma(b, p, Amassado.Zona.TRASEIRA, "ruptura") : b;
				default -> {
				}
			}
			if (p == quebra) {
				b = forma(b, p, Amassado.Zona.FRENTE, "ruptura");
			}
			return b.comExtras(0, bits(p, "cinta_tras", "cinta_frente", "escada"));
		});
		PoseNosApoios.Resultado ra = PoseNosApoios.resolver(f, n, List.of("radome", "principal_e", "principal_d"),
				List.of("roda_nariz", "bequilha", "barriga_cauda", "cone_cauda", "topo_deriva"), null, PoseNosApoios.guardas(frente, ac), c.chao, cx,
				cz - (turbo ? 6 : 1.5), RUMO + 5, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pa = ra.pose();
		double[] centroA = Montagem.centro(f, n, pa);
		for (Montagem.Parte p : frente) {
			c.secao(Montagem.carro(p, pa, ac.apply(p), semente), p.ordem(), centroA);
		}
		// a traseira: de barriga, nos dois cantos de baixo da ponta rasgada e na barriga da cauda
		FamiliaDeAviao.Apoio bc = f.apoio(n, "barriga_cauda");
		FamiliaDeAviao.Apoio cc = f.apoio(n, "cone_cauda");
		FamiliaDeAviao.Secao sq = quebra.secao();
		double zf = sq.z() - (turbo ? 30 : 26);
		// a altura dos cantos da ponta rasgada: a barriga do casco ali (no turbo-hélice, o eixo 30 menos o raio 23; com 30 - 21, o casco
		// de trás da ponta ficava 2 px dentro do chão)
		double yf = turbo ? 30 - 23 : (f.id().equals(Intermunicipais.TECO_TECO) ? 11.5 : 13.8);
		double[][] pontos = {{-5, yf, zf}, {5, yf, zf}, {bc.x(), bc.y(), bc.z()}};
		double[] corpo = {0, sq.y(), (zf + bc.z()) / 2};
		List<double[]> outros = new ArrayList<>(PoseNosApoios.guardas(tras, ac));
		outros.add(new double[] {cc.x(), cc.y(), cc.z()});
		// os cantos DESENHADOS da seção rasgada também guardam (as chapas da ruptura saem das caixas para baixo: no turbo-hélice, 2,6 px
		// abaixo da barriga, e a traseira de barriga as enterrava); a seção no espaço do avião, o rumo 180 sem giro (o px é 16 avos)
		Carro rasgada = Montagem.carro(quebra, new Montagem.Pose(0, 0, 0, 180, 0, 0), ac.apply(quebra), semente);
		for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(rasgada)) {
			outros.add(new double[] {k.p()[0] * 16, k.p()[1] * 16, k.p()[2] * 16});
		}
		PoseNosApoios.Resultado rb = PoseNosApoios.resolverPontos(List.of("quebra_e", "quebra_d", "barriga_cauda"), pontos, corpo, outros, c.chao,
				cx + (turbo ? 5 : 2.5), cz + (turbo ? 9 : 3.0), RUMO - 24, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pb = rb.pose();
		double[] centroB = pb.noMundo(0, sq.y(), (zf + cc.z()) / 2);
		for (Montagem.Parte p : tras) {
			c.secao(Montagem.carro(p, pb, ac.apply(p), semente), p.ordem(), centroB);
		}
		double[] porta = f.porta(n);
		c.porta = pa.noMundo(porta[0], porta[1], porta[2]);
		c.pose = String.format(Locale.ROOT, "a frente nos apoios %s (inclinação %.1f, rolagem %.1f), a traseira (inclinação %.1f, rolagem %.1f)", ra.apoios(),
				pa.inclinacao(), pa.rolagem(), pb.inclinacao(), pb.rolagem());
	}

	/** A distância mínima entre duas seções soltas do destroçado (blocos). */
	static final double AFASTADAS = 0.4;
	/** O quanto a seção solta fica abaixo do chão (blocos: 1/3 de px). */
	static final double ENTERRADA = 0.02;

	/**
	 * O DESTROÇADO: cada seção solta, no lugar dela do avião espalhado (o comprimento x1,4, a largura x1,2, mais o acaso), girada, rasgada
	 * nas juntas (as formas da destruição), sem o trem e sem as rodas, apoiada no ponto mais baixo do DESENHO dela; a que encosta numa já
	 * posta (CaixaAlta, a menos de AFASTADAS) ou sai do quadro da cena sorteia o lugar de novo, cada vez mais longe.
	 */
	private static void destrocado(Cena c, FamiliaDeAviao f, int n, long semente, double cx, double y, double cz, Spec s) {
		SplittableRandom q = new SplittableRandom(semente ^ 0x0DE5_7120L);
		SplittableRandom outraVez = new SplittableRandom(semente ^ 0x0DE5_7121L);
		boolean teco = Intermunicipais.TECO_TECO.equals(f.id());
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(f, n, semente, 3, false, teco ? "P2" : null, (p, a) -> a);
		List<CaixaAlta> postas = new ArrayList<>();
		for (Montagem.Parte p : Montagem.partes(f, n, false, semente)) {
			FamiliaDeAviao.Secao sec = p.secao();
			Papel papel = sec.papel();
			boolean casca = papel.daFuselagem() && !(papel == Papel.TONEL_ASA && !Intermunicipais.TURBOELICE.equals(f.id()));
			double wx = cx + sec.x() / 16.0 * 1.2 + (q.nextDouble() - 0.5) * 3;
			double wz = cz + sec.z() / 16.0 * 1.4 + (q.nextDouble() - 0.5) * 3;
			float rumo = (float) (RUMO + (q.nextDouble() - 0.5) * 80);
			float incl = (float) ((q.nextDouble() - 0.5) * 12);
			double u = q.nextDouble();
			float rol;
			if (casca) {
				rol = (float) (u < 0.55 ? (q.nextDouble() - 0.5) * 30 : u < 0.85 ? (q.nextBoolean() ? 1 : -1) * (80 + q.nextDouble() * 20) : 180 + (q.nextDouble() - 0.5) * 30);
			} else if (papel == Papel.DERIVA) {
				rol = (float) ((q.nextBoolean() ? 1 : -1) * (84 + q.nextDouble() * 8));
			} else if (papel == Papel.MOTOR) {
				rol = (float) (q.nextDouble() * 360 - 180);
			} else {
				rol = (float) ((q.nextDouble() - 0.5) * 16 + (u < 0.3 ? 180 : 0));
			}
			Montagem.Acabamento a = ac.apply(p);
			int amassado = 0;
			switch (papel) {
				case NARIZ -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TRASEIRA, "ruptura");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.FRENTE, q.nextBoolean() ? "radome_arrancado" : "cabine_estourada");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TETO, "afundado");
				}
				case TONEL, TONEL_ASA -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.FRENTE, "ruptura");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TRASEIRA, "ruptura");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TETO, teco || q.nextBoolean() ? "sem_coroa" : "afundado");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.LADO_E, q.nextBoolean() ? "mossa" : "raspado");
				}
				case CAUDA -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.FRENTE, "ruptura");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TRASEIRA, q.nextBoolean() ? "cone_arrancado" : "toque_de_cauda");
				}
				case DERIVA -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TETO, "topo_partido");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TRASEIRA, "leme_caido");
				}
				case ASA_EXT -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.LADO_D, "ruptura");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.LADO_E, q.nextBoolean() ? "ponta_arrancada" : "ponta_torta");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TRASEIRA, AmassadoDoAviao.flapPendurado(sec.lado()) == AmassadoDoAviao.FLAP_PENDURADO
							? "flap_pendurado" : "flap_pendurado_avesso");
				}
				case MOTOR -> {
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.LADO_E, "carenagem_faltando");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.FRENTE, "bocal_amassado");
					amassado = Intermunicipais.com(amassado, papel, Amassado.Zona.TETO, "pilone_torto");
				}
				default -> {
				}
			}
			int menos = bits(p, "cinta_frente", "cinta_tras", "trem", "trem_e", "trem_d", "trem_quebrado", "trem_quebrado_e", "trem_quebrado_d",
					"carenagem_das_rodas", "escada");
			// a hélice do motor solto: metade sem ela (o acessório "helice": o desenho e a caixa do disco saem juntos)
			if (papel == Papel.MOTOR && q.nextBoolean()) {
				menos |= bits(p, "helice");
			}
			a = Intermunicipais.coerente(p, new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(amassado),
					-1, -1, a.extrasMais() & ~menos, a.extrasMenos() | menos));
			Montagem.Pose so = new Montagem.Pose(0, 0, 0, rumo, incl, rol);
			FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(papel, sec.tipo(), 0, 0, 0, sec.rolagem(), sec.lado(), sec.viravel());
			Carro solta = Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), so, a, semente);
			double baixo = maisBaixoDoDesenho(solta);
			Carro posta = null;
			for (int vez = 0; vez < 80 && posta == null; vez++) {
				double raio = vez * 0.5;
				double ang = outraVez.nextDouble() * 2 * Math.PI;
				Carro tenta = solta.comLugar(Montagem.quantizar(wx + Math.cos(ang) * raio), Montagem.quantizar(wz + Math.sin(ang) * raio),
						Montagem.quantizar(y - baixo - ENTERRADA));
				CaixaAlta ca = CaixaAlta.de(tenta);
				if (!CaixaAlta.cruzam(List.of(ca), postas, AFASTADAS) && noQuadro(ca, cx, cz, s)) {
					posta = tenta;
					postas.add(ca);
				}
			}
			if (posta == null) {
				DevilsDenDev.LOGGER.warn("[dd] vitrine do intermunicipal, destroçado: a seção {} não achou lugar livre (fica de fora)", p.tipo().nome());
				continue;
			}
			c.secao(posta, p.ordem(), new double[] {posta.x(), posta.chao(), posta.z()});
		}
		c.porta = new double[] {cx, y + 3, cz};
		c.pose = "as seções soltas: " + c.secoes.size();
	}

	private static boolean noQuadro(CaixaAlta ca, double cx, double cz, Spec s) {
		for (double[] k : ca.caixa().cantos()) {
			if (Math.abs(k[0] - cx) > s.sx() / 2.0 - 1 || Math.abs(k[1] - cz) > s.sz() / 2.0 - 1) {
				return false;
			}
		}
		return true;
	}

	/** O ponto mais baixo do DESENHO do veículo (DesenhoDoModelo), em relação ao chão dele (blocos); sem o desenho, o das caixas. */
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

	/** Pegada.temMeio, para o teste (o pacote). */
	static boolean temMeio(Carro c) {
		return Pegada.temMeio(c);
	}

	// ================================================================================================= a câmera

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Vitrine v = ultima;
		if (v == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] rode antes a /dd aviao vitrine intermunicipal (o ir lê a última vitrine)"));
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
		double[] alvo = {v.meios()[n][0], v.y() + 2.0, v.meios()[n][2]};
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
		String texto = String.format(Locale.ROOT, "[dd] aviao intermunicipal %d (%s): %s, a %d blocos, %d acima do pátio", n, CENAS[n].nome(), vista, dist,
				alt);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
