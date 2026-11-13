package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.BlocosDaLogistica;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDoComercio;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Bomba;
import com.devilsden.ruinas.bloco.Conteiner;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.Pallet;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.Relogio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Põe os prédios das vilas e das ruínas no mundo, chunk a chunk, depois das estradas. O prédio já vem
 * desenhado inteiro, com o estrago (Arquiteto, guardado em Rodovias.volume); aqui só se escolhe o
 * bloco de cada peça (pelo estilo e pelo bioma) e se escreve a parte que cai neste chunk. Assim a
 * coluna de um chunk concorda com a do vizinho, seja qual for gerado primeiro.
 *
 * Em cada coluna do lote:
 * - a FUNDAÇÃO enche do chão até o piso (no prédio, com a base do estilo; no quintal, com o aterro
 *   do bioma). Na encosta, fica à mostra, como um muro de arrimo;
 * - acima do piso sai o morro e a árvore (com o "derrubar" das estradas);
 * - o desenho, peça por peça.
 * Fora dos lotes, em volta das explosões, o entulho espalhado no chão firme.
 *
 * Desde o M3c2, também os estabelecimentos das vilas, os postos da beira da rodovia (PlantaDaRodovia)
 * e os soltos no meio do nada (PlantaDaRuina). O asfalto do estacionamento e do posto é o do bioma.
 * Desde o M3c3, o monte de entulho do prédio que desabou de um lado sai do lote e entra na calçada e
 * na rua (monteNaRua). Desde o M3d, os baús e os barris recebem a tabela de loot do tipo do prédio
 * (encher); uns 15% ficam vazios, já saqueados. Desde o ajuste do M4A1 (07/10/2026), os pallets (a forma de cada um pela
 * posição: Logistica.forma).
 */
public final class Construcao {
	/** A fração dos guardados que já foram saqueados (vazios). Proposta do agente. */
	static final double SAQUEADO = 0.15;

	private Construcao() {
	}

	/** Os blocos de cada estilo. */
	private record Materiais(BlockState parede, BlockState paredeGasta, BlockState pilar, BlockState piso, BlockState laje,
			BlockState telhado, BlockState base, BlockState faixa, Block escada) {
	}

	private static Materiais materiais(Estilo estilo) {
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState rachado = BlocosRuinas.CONCRETO_RACHADO.defaultBlockState();
		BlockState tabuas = BlocosTerra.TABUAS_MORTAS.defaultBlockState();
		return switch (estilo) {
			case REBOCO -> new Materiais(BlocosRuinas.REBOCO.defaultBlockState(), BlocosRuinas.REBOCO_RACHADO.defaultBlockState(), concreto,
					concreto, concreto, concreto, rachado, concreto, BlocosRuinas.ESCADA_DE_CONCRETO);
			case TIJOLO -> new Materiais(BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState(), BlocosRuinas.REBOCO_RACHADO.defaultBlockState(),
					concreto, tabuas, concreto, rachado, Blocks.COBBLESTONE.defaultBlockState(), concreto, BlocosRuinas.ESCADA_DE_TABUAS_MORTAS);
			case CONCRETO -> new Materiais(concreto, rachado, concreto, concreto, concreto, rachado, rachado, rachado,
					BlocosRuinas.ESCADA_DE_CONCRETO);
			case MADEIRA -> new Materiais(tabuas, tabuas, BlocosTerra.TRONCO_MORTO.defaultBlockState(), tabuas, tabuas, tabuas,
					Blocks.COBBLESTONE.defaultBlockState(), BlocosTerra.TRONCO_MORTO.defaultBlockState(), BlocosRuinas.ESCADA_DE_TABUAS_MORTAS);
		};
	}

	/**
	 * A esteira de restituição do terminal (a decoração parte 3, a frente 1R, 18/10/2026): a CURVA onde os vizinhos do anel fazem a quina
	 * (a frente pela quina: os vizinhos ao sul e a leste, o norte; a oeste e ao sul, o leste; ao norte e a oeste, o sul; a leste e ao norte, o
	 * oeste), a reta no rumo dela (para onde corre); o estado pela posição e pela semente do prédio: inteira 70%, a placa levantada 12%, o vão
	 * 10%, a mala esquecida 8%. ⚑ proposta do agente
	 */
	private static BlockState esteira(Volume v, int x, int y, int z, long semente) {
		boolean n = v.em(x, y, z - 1) == Peca.ESTEIRA_DE_RESTITUICAO;
		boolean s = v.em(x, y, z + 1) == Peca.ESTEIRA_DE_RESTITUICAO;
		boolean l = v.em(x + 1, y, z) == Peca.ESTEIRA_DE_RESTITUICAO;
		boolean o = v.em(x - 1, y, z) == Peca.ESTEIRA_DE_RESTITUICAO;
		boolean curva = (n || s) && (l || o);
		int rumo = !curva ? v.rumo(x, y, z) : s && l ? 0 : o && s ? 1 : n && o ? 2 : 3;
		double u = (Povoados.mistura(semente ^ x * 0x632BE59BD9B4E019L ^ z * 0x9E3779B97F4A7C15L ^ 0xE57E1L) >>> 11) * 0x1.0p-53;
		int estado = u < 0.70 ? 0 : u < 0.82 ? 1 : u < 0.92 ? 2 : 3;
		return virado(com.devilsden.ruinas.BlocosDaRua.ESTEIRA_DE_RESTITUICAO, rumo).setValue(com.devilsden.ruinas.BlocosDaRua.CURVA, curva)
				.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_4, estado);
	}

	/** O número pintado da parte 3 (Volume.numeros: o algarismo | amarelo << 4 | o estado << 5), de frente para o rumo dele. */
	private static BlockState numero(Volume.Marca n) {
		return virado(com.devilsden.ruinas.BlocosDaRua.NUMERO_NA_PAREDE, n.rumo()).setValue(com.devilsden.ruinas.BlocosDaRua.DIGITO, n.valor() & 15)
				.setValue(com.devilsden.ruinas.BlocosDaRua.AMARELO, (n.valor() >> 4 & 1) == 1)
				.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_3, Math.min(2, n.valor() >> 5 & 3));
	}

	/** Os prédios e o entulho deste chunk; diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Planta> plantas = rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15);
		if (plantas.isEmpty()) {
			return false;
		}
		Desgaste desgaste = rodovias.desgaste();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (!p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					continue;
				}
				Volume v = rodovias.volume(p, planta.explosoes());
				// ⛑ 06/10/2026 — o esqueleto no estilo madeira saiu de tronco e tábua (rodada m3c1): a estrutura
				// é sempre de concreto, seja qual for o estilo da vila
				Materiais m = materiais(p.tipo() == Predio.Tipo.ESQUELETO ? Estilo.CONCRETO : p.estilo());
				for (int x = Math.max(x0, p.x0()); x <= Math.min(x0 + 15, p.x1()); x++) {
					for (int z = Math.max(z0, p.z0()); z <= Math.min(z0 + 15, p.z1()); z++) {
						coluna(level, pos, x, z, p, v, m);
						fez = true;
					}
				}
			}
		}
		// as pilhas de contêineres dos pátios de carga do terminal (M4A1b): blocos em cima do piso do lote
		for (Planta planta : plantas) {
			if (planta instanceof PlantaDoTerminal terminal) {
				for (PlantaDoTerminal.Pilha pilha : terminal.pilhas()) {
					fez |= conteineres(level, pos, x0, z0, pilha);
				}
			}
		}
		for (Planta planta : plantas) {
			for (Explosao e : planta.explosoes()) {
				fez |= entulhoEspalhado(level, pos, x0, z0, e, plantas, desgaste);
			}
		}
		// o monte do prédio que desabou de um lado, fora dos lotes (M3c3)
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				Arquiteto.Desabamento dz = Arquiteto.desabamento(p);
				if (dz != null && dz.encosta(x0, z0, x0 + 15, z0 + 15)) {
					fez |= monteNaRua(level, pos, x0, z0, p, dz, plantas);
				}
			}
		}
		return fez;
	}

	/**
	 * O resto do monte de entulho do prédio que desabou de um lado (M3c3): fora dos lotes, na calçada e
	 * na rua, em cima do chão firme e perto do nível do pé do prédio (a laje da calçada vira a base do
	 * monte). A parte de dentro do lote é do Arquiteto (monteNoLote); as duas usam a mesma altura
	 * (Desabamento.monte), e o monte sai inteiro, gere-se primeiro o chunk que for.
	 */
	private static boolean monteNaRua(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Predio p, Arquiteto.Desabamento dz,
			List<Planta> plantas) {
		boolean emX = dz.lado() == 0 || dz.lado() == 2;
		int xa = Math.max(x0, (int) Math.floor(Math.min(dz.ax(), dz.bx()) - dz.raio()));
		int xb = Math.min(x0 + 15, (int) Math.ceil(Math.max(dz.ax(), dz.bx()) + dz.raio()));
		int za = Math.max(z0, (int) Math.floor(Math.min(dz.az(), dz.bz()) - dz.raio()));
		int zb = Math.min(z0 + 15, (int) Math.ceil(Math.max(dz.az(), dz.bz()) + dz.raio()));
		boolean fez = false;
		for (int x = xa; x <= xb; x++) {
			for (int z = za; z <= zb; z++) {
				double h = dz.monte(x + 0.5, z + 0.5);
				int n = (int) Math.floor(h);
				boolean meia = h - n >= 0.5;
				if (n == 0 && !meia || dentroDeAlgum(plantas, x, z)) {
					continue;
				}
				int chao = Estrada.chao(level, pos, x, z);
				if (Math.abs(chao + 1 - p.piso()) > 3) {
					continue;
				}
				BlockState embaixo = level.getBlockState(pos.set(x, chao, z));
				int base;
				if (embaixo.getBlock() instanceof SlabBlock) {
					base = chao;
				} else if (embaixo.isFaceSturdy(level, pos, Direction.UP) && level.getBlockState(pos.set(x, chao + 1, z)).canBeReplaced()) {
					base = chao + 1;
				} else {
					continue;
				}
				for (int k = 0; k < n; k++) {
					level.setBlock(pos.set(x, base + k, z), pedaco(dz, x, base + k, z, emX), 2);
				}
				if (meia) {
					level.setBlock(pos.set(x, base + n, z), BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
				}
				fez = true;
			}
		}
		return fez;
	}

	/** Um pedaço do monte: quase sempre entulho; às vezes concreto rachado ou uma viga caída ao longo da fachada. */
	private static BlockState pedaco(Arquiteto.Desabamento dz, int x, int y, int z, boolean emX) {
		long h = Povoados.mistura(dz.semente() ^ x * 0x632BE59BD9B4E019L ^ y * 0x9E3779B97F4A7C15L ^ z * 0xBF58476D1CE4E5B9L);
		double u = (h >>> 11) * 0x1.0p-53;
		if (u < 0.08) {
			return eixo(BlocosRuinas.VIGA_DE_METAL, emX ? Direction.Axis.X : Direction.Axis.Z);
		}
		return u < 0.3 ? BlocosRuinas.CONCRETO_RACHADO.defaultBlockState() : BlocosRuinas.ENTULHO.defaultBlockState();
	}

	/**
	 * As juntas do poste nos lotes (o pedido do dono de 07/10/2026: o braço se liga ao poste e a luminária ao braço): a
	 * regra única (JuntasDoPoste), pela vizinhança no desenho do prédio, nunca no mundo. O alto do poste com o braço (o
	 * CANO) vira o cotovelo; a cruz da igreja, a cruz; o fim da trave em cima do poste, o cotovelo; a ponta do braço onde
	 * pende a luminária, a ponta com a abraçadeira; a luminária debaixo do braço pende pelo pescoço, e a do alto do poste
	 * (a da praça) senta nele.
	 */
	static BlockState juntaDoPoste(Volume v, int lx, int ly, int lz, BlockState estado) {
		JuntasDoPoste.Grade g = JuntasDoPoste.doVolume(v);
		if (v.em(lx, ly, lz) == Peca.LUMINARIA) {
			Luminaria.Presa presa = JuntasDoPoste.debaixoDoBraco(g, lx, ly, lz) ? Luminaria.Presa.BRACO
					: JuntasDoPoste.emCimaDoPoste(g, lx, ly, lz) ? Luminaria.Presa.POSTE : Luminaria.Presa.TETO;
			return estado.setValue(Luminaria.PRESA, presa);
		}
		JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, lx, ly, lz);
		if (j.forma() == JuntasDoPoste.Forma.RETO) {
			return estado;
		}
		Direction para = switch (j.rumo() & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, para)
				.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[j.forma().ordinal()]);
	}

	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, Volume v, Materiais m) {
		int lx = x - p.x0();
		int lz = z - p.z0();
		int piso = p.piso();
		int chao = Estrada.chao(level, pos, x, z);
		Peca embaixo = v.em(lx, 0, lz);
		BlockState enchimento = embaixo == Peca.CHAO || embaixo == Peca.NADA ? Estrada.aterroDoBioma(level, pos.set(x, piso, z)).defaultBlockState()
				: m.base;
		for (int y = chao + 1; y < piso; y++) {
			level.setBlock(pos.set(x, y, z), enchimento, 2);
		}
		// o fosso da oficina (a ressalva 5 do dono, 16/10/2026): cavado no piso e no bloco de baixo, com o fundo e a beira de concreto
		fosso(level, pos, x, z, piso, v, lx, lz);
		Estrada.limparAcima(level, pos, x, piso + 1, z);
		BlockState chaoDoQuintal = Estrada.chaoDoBioma(level, pos.set(x, piso, z)).defaultBlockState();
		BlockState asfalto = null;
		for (int ly = 0; ly < v.altura; ly++) {
			Peca peca = v.em(lx, ly, lz);
			if (peca == Peca.NADA || peca == Peca.AR) {
				continue;
			}
			if (peca == Peca.ASFALTO && asfalto == null) {
				asfalto = Estrada.asfaltoDoBioma(level, pos.set(x, piso, z)).defaultBlockState();
			}
			BlockState estado = bloco(peca, v.rumo(lx, ly, lz), m, chaoDoQuintal, asfalto);
			if (Obras3R.minha(peca)) {
				// a 3R (31/10/2026): o andaime, o tapume, o coreto e o pneu-placa, o estado pela posição e pela semente do prédio
				estado = Obras3R.estado(v, lx, ly, lz, peca, v.rumo(lx, ly, lz), p, x, piso + ly, z);
			}
			if (Obras4R.minha(peca)) {
				// a 4R (06/11/2026): a teresa, a escada e a corda da torre, a porta giratória, a gaiola, a tabela, a cabine, a rampa, o letreiro do posto e o
				// heliponto; a forma, a parte e o estado pela marca da célula
				estado = Obras4R.estado(v, lx, ly, lz, peca, v.rumo(lx, ly, lz));
			}
			if (peca == Peca.CALCADA && p.tipo() == Predio.Tipo.PRACA) {
				// a praça da vila de pedra portuguesa (a calçada de cada lote, a 2R: 30% das vilas; o desenho da praça não muda)
				int pedra = com.devilsden.ruinas.estrada.CalcadaDosLotes.pedraDaPraca(p.semente());
				if (pedra >= 0) {
					estado = com.devilsden.ruinas.estrada.CalcadaDosLotes.bloco(estado, pedra, com.devilsden.ruinas.estrada.CalcadaDosLotes.desgastePorPosicao(p.semente(), x, z));
				}
			}
			if (peca == Peca.POSTE || peca == Peca.CANO || peca == Peca.LUMINARIA) {
				estado = juntaDoPoste(v, lx, ly, lz, estado);
			}
			if (peca == Peca.RELOGIO) {
				// o relógio parado: a hora pela semente do prédio (M4A1b)
				estado = estado.setValue(Relogio.HORA, (int) (Povoados.mistura(p.semente() ^ 0x7E_10_610L) & 3));
			}
			if (VidroNaConstrucao.vidro(peca)) {
				// o vidro (a frente 2G da atualização de variação, 17/10/2026): o estágio, o ponto e o material pela vizinhança no desenho e
				// pela semente do prédio (nada muda o desenho: o Volume, o HASH_DOS_DESENHOS e a decoração ficam)
				estado = BlocosRuinas.vidraca(VidroNaConstrucao.daPeca(v, lx, ly, lz, p.semente(), p.estado()));
			}
			if (ComercioNaConstrucao.doComercio(peca)) {
				// o banco, a oficina e a feira (16/10/2026): a parte pela vizinhança no desenho, a forma pela posição
				estado = ComercioNaConstrucao.estado(v, lx, ly, lz, peca, estado, p.semente(), x, z);
			}
			if (peca == Peca.ESTEIRA_DE_RESTITUICAO) {
				// a esteira de restituição (a parte 3, a frente 1R): a reta ou a curva pela vizinhança no desenho, o estado pela posição
				estado = esteira(v, lx, ly, lz, p.semente());
			}
			if (Logistica.pallet(peca)) {
				// o pallet (o ajuste do M4A1): a forma pela posição e pela semente do prédio; o do cais, em cima da laje
				Logistica.Forma f = Logistica.forma(peca, p.semente(), x, piso + ly, z);
				estado = estado.setValue(Pallet.FORMA, Pallet.Forma.values()[f.ordinal()]).setValue(Pallet.LAJE, peca == Peca.PALLET_NA_LAJE);
			}
			level.setBlock(pos.set(x, piso + ly, z), estado, 2);
			if (peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO) {
				encher(level, pos, p);
			}
		}
		// os números pintados da parte 3 (o portão e a ilha da esteira do terminal), na célula de ar colada na parede
		for (Volume.Marca n : v.numeros()) {
			if (n.x() == lx && n.z() == lz && level.getBlockState(pos.set(x, piso + n.y(), z)).isAir()) {
				level.setBlock(pos, numero(n), 2);
			}
		}
		// a 3R (31/10/2026): os cartazes colados (a lista à parte, na célula de ar colada na parede) e o X da fita na porta da delegacia
		for (Volume.Marca c : v.colados()) {
			if (c.x() == lx && c.z() == lz && level.getBlockState(pos.set(x, piso + c.y(), z)).isAir()) {
				level.setBlock(pos, Obras3R.cartaz(c), 2);
			}
		}
		if (p.tipo() == Predio.Tipo.DELEGACIA) {
			Obras3R.fitaNaPorta(level, pos, p, v, lx, lz, x, z);
		}
	}

	/**
	 * O loot do guardado (M3d): a tabela da categoria do prédio (Arquiteto.categoriaDoLoot), com a semente
	 * do lugar; o jogo sorteia os itens na primeira vez que alguém abre. Uns 15% ficam vazios (saqueados).
	 */
	private static void encher(WorldGenLevel level, BlockPos pos, Predio p) {
		String categoria = Arquiteto.categoriaDoLoot(p.tipo());
		if (categoria == null || saqueado(p, pos)) {
			return;
		}
		RandomizableContainerBlockEntity.setLootTable(level, RandomSource.create(semente(p, pos)), pos,
				new ResourceLocation(DevilsDenRuinas.MOD_ID, "chests/" + categoria));
	}

	/** O guardado do prédio neste lugar já foi saqueado (vazio)? Uns 15%, pelo sorteio do lugar. */
	public static boolean saqueado(Predio p, BlockPos pos) {
		return (Povoados.mistura(semente(p, pos) ^ 0x5A0_7EADL) >>> 11) * 0x1.0p-53 < SAQUEADO;
	}

	private static long semente(Predio p, BlockPos pos) {
		return Povoados.mistura(p.semente() ^ pos.asLong() * 0x9E3779B97F4A7C15L);
	}

	/** O bloco do jogo de cada peça (o rumo vale para as peças dos estabelecimentos: ver Peca). */
	private static BlockState bloco(Peca peca, int rumo, Materiais m, BlockState chaoDoQuintal, BlockState asfalto) {
		boolean correEmX = rumo % 2 == 1;
		Direction.Axis eixoDaFaixa = correEmX ? Direction.Axis.X : Direction.Axis.Z;
		return switch (peca) {
			case CHAO -> chaoDoQuintal;
			case PISO -> m.piso;
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z -> m.laje;
			case TELHADO -> m.telhado;
			case PAREDE -> m.parede;
			case PAREDE_GASTA -> m.paredeGasta;
			case BASE -> m.base;
			case PILAR -> m.pilar;
			case FAIXA -> m.faixa;
			case CALCADA -> BlocosRuinas.CALCADA.defaultBlockState();
			// a vidraça de partida (a frente 2G, 17/10/2026): o estágio e o ponto vêm do VidroNaConstrucao, na coluna
			case VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, VIDRO_FUME -> BlocosRuinas.vidraca(VidroNaConstrucao.dePartida(peca, rumo));
			case GRADE_X -> painel(BlocosRuinas.GRADE_ENFERRUJADA, true);
			case GRADE_Z -> painel(BlocosRuinas.GRADE_ENFERRUJADA, false);
			case VIGA_X -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.X);
			case VIGA_Y -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.Y);
			case VIGA_Z -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.Z);
			case VERGALHAO -> BlocosRuinas.VERGALHAO.defaultBlockState();
			case ESCADA_N -> escada(m.escada, Direction.NORTH);
			case ESCADA_L -> escada(m.escada, Direction.EAST);
			case ESCADA_S -> escada(m.escada, Direction.SOUTH);
			case ESCADA_O -> escada(m.escada, Direction.WEST);
			case TELHA -> BlocosRuinas.TELHA.defaultBlockState();
			case TELHA_N -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.NORTH);
			case TELHA_L -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.EAST);
			case TELHA_S -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.SOUTH);
			case TELHA_O -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.WEST);
			case TELHA_LAJE -> BlocosRuinas.LAJE_DE_TELHA.defaultBlockState();
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case ENTULHO_LAJE -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			case CHAPA -> BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState();
			case AR_CONDICIONADO -> BlocosRuinas.AR_CONDICIONADO.defaultBlockState();
			case CHAMINE -> BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState();
			case POSTE -> BlocosRuinas.POSTE.defaultBlockState();
			case LUMINARIA -> BlocosRuinas.LUMINARIA.defaultBlockState();
			case TRONCO -> BlocosTerra.TRONCO_MORTO.defaultBlockState();
			case PAINEL_VERMELHO -> BlocosRuinas.PAINEL_VERMELHO.defaultBlockState();
			case PAINEL_AZUL -> BlocosRuinas.PAINEL_AZUL.defaultBlockState();
			case PAINEL_VERDE -> BlocosRuinas.PAINEL_VERDE.defaultBlockState();
			case PAINEL_AMARELO -> BlocosRuinas.PAINEL_AMARELO.defaultBlockState();
			case PAINEL_BRANCO -> BlocosRuinas.PAINEL_BRANCO.defaultBlockState();
			case LETREIRO_HOSPITAL -> virado(BlocosRuinas.LETREIRO_HOSPITAL, rumo);
			case LETREIRO_FARMACIA -> virado(BlocosRuinas.LETREIRO_FARMACIA, rumo);
			case LETREIRO_POSTO -> virado(BlocosRuinas.LETREIRO_POSTO, rumo);
			case LETREIRO_MERCADO -> virado(BlocosRuinas.LETREIRO_MERCADO, rumo);
			case LETREIRO_DELEGACIA -> virado(BlocosRuinas.LETREIRO_DELEGACIA, rumo);
			case LETREIRO_ESCOLA -> virado(BlocosRuinas.LETREIRO_ESCOLA, rumo);
			case LETREIRO_BOMBEIROS -> virado(BlocosRuinas.LETREIRO_BOMBEIROS, rumo);
			case LETREIRO_LOJA -> virado(BlocosRuinas.LETREIRO_LOJA, rumo);
			case TOLDO_VERMELHO -> virado(BlocosRuinas.TOLDO_VERMELHO, rumo);
			case TOLDO_VERDE -> virado(BlocosRuinas.TOLDO_VERDE, rumo);
			case TOLDO_AZUL -> virado(BlocosRuinas.TOLDO_AZUL, rumo);
			case BOMBA_BAIXO -> virado(BlocosRuinas.BOMBA_DE_COMBUSTIVEL, rumo).setValue(Bomba.METADE, DoubleBlockHalf.LOWER);
			case BOMBA_CIMA -> virado(BlocosRuinas.BOMBA_DE_COMBUSTIVEL, rumo).setValue(Bomba.METADE, DoubleBlockHalf.UPPER);
			case BANDEIRA -> virado(BlocosRuinas.BANDEIRA, rumo);
			case PORTAO -> painel(BlocosRuinas.PORTA_DE_ACO, correEmX);
			case ALAMBRADO -> painel(BlocosRuinas.ALAMBRADO, correEmX);
			case QUADRA -> BlocosRuinas.QUADRA.defaultBlockState();
			case QUADRA_FAIXA -> BlocosRuinas.QUADRA_COM_FAIXA.defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixoDaFaixa);
			case ASFALTO -> asfalto != null ? asfalto : BlocosRuinas.ASFALTO_RACHADO.defaultBlockState();
			case VAGA -> BlocosRuinas.ASFALTO_COM_FAIXA.defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixoDaFaixa);
			case CANO -> eixo(BlocosRuinas.POSTE, eixoDaFaixa);
			case CONCRETO -> BlocosRuinas.CONCRETO.defaultBlockState();
			case PNEUS -> BlocosRuinas.PNEUS.defaultBlockState();
			case TAMBOR -> BlocosRuinas.TAMBOR.defaultBlockState();
			case BAU -> virado(Blocks.CHEST, rumo);
			case BARRIL -> Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
			case QUEIMADO -> com.devilsden.ruinas.BlocosDoAeroporto.CONCRETO_QUEIMADO.defaultBlockState();
			case BARRIL_DEITADO -> Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, switch (rumo & 3) {
				case 1 -> Direction.EAST;
				case 2 -> Direction.SOUTH;
				case 3 -> Direction.WEST;
				default -> Direction.NORTH;
			});
			case LAJE_DE_CONCRETO -> BlocosRuinas.LAJE_DE_CONCRETO.defaultBlockState();
			case CORRENTE -> Blocks.CHAIN.defaultBlockState();
			case LETREIRO_ESTACAO -> virado(BlocosRuinas.LETREIRO_ESTACAO, rumo);
			case RELOGIO -> virado(BlocosRuinas.RELOGIO, rumo);
			// o alto do poste partido dos lotes: o toco com as lascas para o rumo (as juntas do poste, 07/10/2026)
			case TOCO_DO_POSTE -> virado(BlocosRuinas.PECA_DO_POSTE, rumo).setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.TOCO);
			case PALLET_VAZIO, PALLET_PILHA, PALLET_CARGA, PALLET_NA_LAJE -> virado(BlocosDaLogistica.PALLET, rumo);
			// a pedra dos monumentos da rotatória (07/10/2026): os blocos de pedra do jogo, cinza como o concreto da cidade
			case PEDRA -> Blocks.STONE_BRICKS.defaultBlockState();
			case PEDRA_RACHADA -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
			case PEDRA_LISA -> Blocks.SMOOTH_STONE.defaultBlockState();
			case PEDRA_LAJE -> Blocks.STONE_BRICK_SLAB.defaultBlockState();
			case PEDRA_MURO -> Blocks.STONE_BRICK_WALL.defaultBlockState();
			// o presídio (M4A3): a concertina ao longo da muralha e o holofote apagado da guarita
			case CONCERTINA -> painel(BlocosDaPolicia.CONCERTINA, correEmX);
			case HOLOFOTE -> virado(BlocosDaPolicia.HOLOFOTE, rumo);
			// o comércio (16/10/2026): o estado de partida; a parte e a forma vêm do ComercioNaConstrucao (o FOSSO é ar: o fosso cava)
			case CAIXA_ELETRONICO -> virado(BlocosDoComercio.CAIXA_ELETRONICO, rumo);
			case PORTA_DO_COFRE -> virado(BlocosDoComercio.PORTA_DO_COFRE, rumo);
			case GAVETAS_DO_COFRE -> virado(BlocosDoComercio.GAVETAS_DO_COFRE, rumo);
			case ELEVADOR -> virado(BlocosDoComercio.COLUNA_DO_ELEVADOR, rumo);
			case PORTAO_AMASSADO -> painel(BlocosDoComercio.PORTA_DE_ACO_AMASSADA, correEmX);
			case BANCA, BANCA_TOMBADA, CAIXOTES -> virado(BlocosDoComercio.BANCA_DA_FEIRA, rumo);
			case LONA_AZUL, LONA_LARANJA, LONA_VERDE, LONA_AMARELA, LONA_VERMELHA -> virado(BlocosDoComercio.LONA_DA_FEIRA, rumo);
			case ESTEIRA_DE_RESTITUICAO -> virado(com.devilsden.ruinas.BlocosDaRua.ESTEIRA_DE_RESTITUICAO, rumo);
			// a 2R (30/10/2026): o poste de descida, as tábuas do furo e a sirene da torre
			case DESCIDA_CANO, DESCIDA_TAPETE, DESCIDA_SO_TAPETE, DESCIDA_GUARDA_CORPO, DESCIDA_FURO_ABERTO, DESCIDA_GUARDA_CORPO_TORTO, DESCIDA_TOPO,
					DESCIDA_DEITADO -> virado(com.devilsden.ruinas.BlocosDaRua2R.POSTE_DE_DESCIDA, rumo).setValue(com.devilsden.ruinas.BlocosDaRua2R.FORMA_8,
							peca.ordinal() - Peca.DESCIDA_CANO.ordinal());
			case TABUAS_NO_FURO -> com.devilsden.terra.BlocosTerra.TABUAS_MORTAS.defaultBlockState();
			case SIRENE_QUATRO, SIRENE_TRES, SIRENE_COGUMELO -> virado(com.devilsden.ruinas.BlocosDaRua2R.SIRENE_DE_ALERTA, rumo)
					.setValue(com.devilsden.ruinas.BlocosDaRua2R.FORMA_5, peca.ordinal() - Peca.SIRENE_QUATRO.ordinal()).setValue(com.devilsden.ruinas.BlocosDaRua.FERRUGEM, 2);
			default -> Blocks.AIR.defaultBlockState();
		};
	}

	/**
	 * O FOSSO da oficina (16/10/2026): na coluna do FOSSO (no y 0 do desenho), o piso e o bloco de baixo viram ar e o fundo, dois abaixo do
	 * piso, é de concreto; no DEGRAU da ponta, só o piso vira ar (o bloco de baixo é o degrau de concreto). A coluna colada no fosso fica
	 * com o bloco de baixo do piso de concreto (a parede do fosso nunca é a terra crua). O piso da coluna do fosso é posto pelo laço do
	 * desenho (o FOSSO desenha ar).
	 */
	private static void fosso(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int piso, Volume v, int lx, int lz) {
		Peca pc = v.em(lx, 0, lz);
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		if (pc == Peca.FOSSO) {
			level.setBlock(pos.set(x, piso - 1, z), Blocks.AIR.defaultBlockState(), 2);
			level.setBlock(pos.set(x, piso - 2, z), concreto, 2);
		} else if (pc == Peca.FOSSO_DEGRAU) {
			level.setBlock(pos.set(x, piso - 1, z), concreto, 2);
		} else if (pc.solida() && (v.em(lx + 1, 0, lz) == Peca.FOSSO || v.em(lx - 1, 0, lz) == Peca.FOSSO || v.em(lx, 0, lz + 1) == Peca.FOSSO
				|| v.em(lx, 0, lz - 1) == Peca.FOSSO)) {
			level.setBlock(pos.set(x, piso - 1, z), concreto, 2);
		}
	}

	/** Um painel (vidro, grade) ligado ao longo da parede: em X, de leste a oeste; em Z, de norte a sul. */
	private static BlockState painel(Block bloco, boolean emX) {
		BlockState estado = bloco.defaultBlockState();
		return emX ? estado.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
				: estado.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
	}

	/** O bloco com a frente (facing) para o rumo: 0 norte, 1 leste, 2 sul, 3 oeste. */
	private static BlockState virado(Block bloco, int rumo) {
		Direction para = switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return bloco.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, para);
	}

	private static BlockState eixo(Block bloco, Direction.Axis eixo) {
		return bloco.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo);
	}

	/** A escada que sobe para o lado 'para' (o degrau alto fica desse lado). */
	private static BlockState escada(Block bloco, Direction para) {
		return bloco.defaultBlockState().setValue(StairBlock.FACING, para);
	}

	/**
	 * Uma pilha de contêineres (M4A1b) nas colunas do chunk: cada contêiner de 2 de altura, de baixo para cima; a ponta da
	 * porta (fechada ou aberta) do lado 'portas', o resto a chapa ondulada. Para no primeiro bloco que não cabe (nada voando).
	 */
	private static boolean conteineres(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, PlantaDoTerminal.Pilha pilha) {
		if (pilha.x1() < x0 || pilha.x0() > x0 + 15 || pilha.z1() < z0 || pilha.z0() > z0 + 15) {
			return false;
		}
		Direction porta = switch (pilha.portas() & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		boolean fez = false;
		for (int x = Math.max(x0, pilha.x0()); x <= Math.min(x0 + 15, pilha.x1()); x++) {
			for (int z = Math.max(z0, pilha.z0()); z <= Math.min(z0 + 15, pilha.z1()); z++) {
				boolean naPonta = switch (porta) {
					case EAST -> x == pilha.x1();
					case WEST -> x == pilha.x0();
					case SOUTH -> z == pilha.z1();
					default -> z == pilha.z0();
				};
				coluna:
				for (int k = 0; k < pilha.cores().length; k++) {
					Conteiner.Parte parte = !naPonta ? Conteiner.Parte.LADO : pilha.abertas()[k] ? Conteiner.Parte.ABERTA : Conteiner.Parte.PORTA;
					BlockState estado = BlocosRuinas.CONTEINER.defaultBlockState().setValue(Conteiner.FACING, porta)
							.setValue(Conteiner.COR, Conteiner.Cor.values()[pilha.cores()[k] % Conteiner.Cor.values().length]).setValue(Conteiner.PARTE, parte);
					for (int dy = 0; dy < 2; dy++) {
						pos.set(x, pilha.base() + 2 * k + dy, z);
						BlockState atual = level.getBlockState(pos);
						if (!atual.canBeReplaced() && !atual.is(BlocosRuinas.ENTULHO) && !atual.is(BlocosRuinas.LAJE_DE_ENTULHO)) {
							break coluna;
						}
						level.setBlock(pos, estado, 2);
						fez = true;
					}
				}
			}
		}
		return fez;
	}

	/** O entulho que a explosão espalhou no chão em volta, fora dos lotes: mais perto, mais. */
	private static boolean entulhoEspalhado(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Explosao e, List<Planta> plantas,
			Desgaste desgaste) {
		double alcance = e.raio() * 1.7;
		int xa = Math.max(x0, (int) Math.floor(e.x() - alcance));
		int xb = Math.min(x0 + 15, (int) Math.ceil(e.x() + alcance));
		int za = Math.max(z0, (int) Math.floor(e.z() - alcance));
		int zb = Math.min(z0 + 15, (int) Math.ceil(e.z() + alcance));
		boolean fez = false;
		for (int x = xa; x <= xb; x++) {
			for (int z = za; z <= zb; z++) {
				double d = e.distancia(x, z);
				if (d >= alcance || dentroDeAlgum(plantas, x, z)) {
					continue;
				}
				double chance = 0.5 * Math.pow(1 - d / alcance, 2);
				double r = desgaste.dado(x * 0x632BE59BL + z, (int) e.y(), 78);
				if (r >= chance) {
					continue;
				}
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
				if (!level.getBlockState(pos.set(x, topo, z)).isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				level.setBlock(pos.set(x, topo + 1, z), (r < chance * 0.5 ? BlocosRuinas.ENTULHO : BlocosRuinas.LAJE_DE_ENTULHO).defaultBlockState(), 2);
				fez = true;
			}
		}
		return fez;
	}

	private static boolean dentroDeAlgum(List<Planta> plantas, int x, int z) {
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (p.contem(x, z)) {
					return true;
				}
			}
		}
		return false;
	}
}
