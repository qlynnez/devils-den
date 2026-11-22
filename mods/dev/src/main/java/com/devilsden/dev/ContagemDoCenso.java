package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.loot.Vasculhar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * A CONTAGEM DE UM CHUNK do censo do loot (o {@code /dd loot censo} da L0; a revisão independente de 21/11/2026, o achado 2: o censo de
 * antes contava pelo {@code getBlockEntities()}, que só tem as fichas já criadas, e não via a ficha que a geração deixa PENDENTE no chunk
 * carregado sem tique, fora da distância de visão + 1). Agora:
 * <ul>
 * <li>os baús, os baús com armadilha e os barris do jogo saem da VARREDURA das seções (o estado do bloco): acha o baú com a ficha pendente
 * e até o baú sem ficha nenhuma;</li>
 * <li>os guardados e os veículos saem das posições de TODAS as fichas, criadas e pendentes ({@code getBlockEntitiesPos}), cada uma pelo
 * {@code getBlockEntity}: o CHECK do LevelChunk promove a pendente, como o salvar do chunk já faz.</li>
 * </ul>
 * O GameTestsL0.oCensoVeAFichaPendenteEOBauSemFicha prova os dois.
 */
public final class ContagemDoCenso {
	/**
	 * 0 baús, 1 com armadilha, 2 barris, 3 guardados com tabela, 4 sem, 5 veículos, 6 veículos com tabela, 7 vasculháveis (os BLOCOS da tag), 8
	 * as POSIÇÕES vasculhadas (as marcas do anexo do chunk: um grupo vasculhado das Ruínas marca todas as posições dele, a banca de jornal 12,
	 * a caçamba 6, a porta do contêiner 4, o guichê 2; os outros, 1). O bloco de um só que passa à forma aberta fica sem marca (a forma é a
	 * marca) e soma 0 depois de vasculhado: nas Ruínas (a caixa militar, o porta-objetos, a banca da feira seca, as 3 lixeiras cheias, que
	 * passam à vazia) para sempre, porque a forma aberta não é alvo; no móvel e no miúdo com o desenho aberto, só até o próximo clique nele,
	 * que grava a marca antes do "Já foi revirado." (o UsoDaMobilia.vasculhar e o BlocoMiudo.use) e passa a somar 1. O lugar posto à mão, 1;
	 * a esteira de raio-x, o único vasculhável de dois blocos, 2 (os pés pelo gancho da L0 e a cabeceira pelo BlocoMovelDuplo.setPlacedBy).
	 * As duas colunas contam blocos, não lugares.
	 */
	public static final int COLUNAS = 9;

	private ContagemDoCenso() {
	}

	/**
	 * Conta o chunk.
	 *
	 * @param baus      onde anotar cada baú e barril do jogo achado ("x,y,z,bloco,tabela"; a tabela vazia se não há ficha), ou null
	 * @param guardados por tipo de ficha, os com tabela e os sem, ou null
	 */
	public static long[] contar(LevelChunk chunk, @Nullable StringBuilder baus, @Nullable Map<String, int[]> guardados) {
		long[] c = new long[COLUNAS];
		TagKey<Block> vasculhaveis = Vasculhar.vasculhaveis();
		LevelChunkSection[] secoes = chunk.getSections();
		int x0 = chunk.getPos().getMinBlockX();
		int z0 = chunk.getPos().getMinBlockZ();
		for (int i = 0; i < secoes.length; i++) {
			LevelChunkSection secao = secoes[i];
			if (secao.hasOnlyAir()) {
				continue;
			}
			boolean temBau = secao.maybeHas(ContagemDoCenso::doJogo);
			boolean temVasculhavel = secao.maybeHas(s -> s.is(vasculhaveis));
			if (!temBau && !temVasculhavel) {
				continue;
			}
			int y0 = chunk.getSectionYFromSectionIndex(i) << 4;
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						BlockState estado = secao.getBlockState(x, y, z);
						if (temVasculhavel && estado.is(vasculhaveis)) {
							c[7]++;
						}
						if (temBau && doJogo(estado)) {
							c[estado.getBlock() instanceof BarrelBlock ? 2 : estado.is(Blocks.TRAPPED_CHEST) ? 1 : 0]++;
							if (baus != null) {
								BlockPos p = new BlockPos(x0 + x, y0 + y, z0 + z);
								BlockEntity be = chunk.getBlockEntity(p);
								String tabela = be == null ? "" : be.saveWithoutMetadata().getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG);
								baus.append(String.format(Locale.ROOT, "%d,%d,%d,%s,%s%n", p.getX(), p.getY(), p.getZ(),
										BuiltInRegistries.BLOCK.getKey(estado.getBlock()), tabela));
							}
						}
					}
				}
			}
		}
		// as fichas criadas e as pendentes (a cópia: promover a pendente muda os mapas do chunk)
		List<BlockPos> fichas = new ArrayList<>(chunk.getBlockEntitiesPos());
		for (BlockPos p : fichas) {
			BlockEntity be = chunk.getBlockEntity(p);
			if (be == null || doJogo(be.getBlockState())) {
				continue;
			}
			ResourceLocation tipo = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
			boolean comTabela = temTabela(be.saveWithoutMetadata());
			if (tipo != null && tipo.getNamespace().equals("devilsden_carros") && tipo.getPath().equals("carro")) {
				c[5]++;
				c[6] += comTabela ? 1 : 0;
			} else if (be instanceof RandomizableContainerBlockEntity || comTabela) {
				if (guardados != null) {
					guardados.computeIfAbsent(String.valueOf(tipo), k -> new int[2])[comTabela ? 0 : 1]++;
				}
				c[comTabela ? 3 : 4]++;
			}
		}
		// as POSIÇÕES marcadas (não os lugares: o grupo vasculhado marca todas as dele; a revisão de 21/11/2026, o N31)
		c[8] = Vasculhar.marcas(chunk).size();
		return c;
	}

	/** O baú, o baú com armadilha ou o barril do jogo. */
	static boolean doJogo(BlockState estado) {
		return estado.getBlock() instanceof ChestBlock || estado.getBlock() instanceof BarrelBlock;
	}

	/** A ficha guarda uma tabela de loot em qualquer profundidade (a etiqueta LootTable, como o jogo grava: o contrato com a L2)? */
	public static boolean temTabela(CompoundTag tag) {
		if (tag.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, Tag.TAG_STRING)) {
			return true;
		}
		for (String chave : tag.getAllKeys()) {
			Tag dentro = tag.get(chave);
			if (dentro instanceof CompoundTag c && temTabela(c)) {
				return true;
			}
			if (dentro instanceof ListTag lista && lista.getElementType() == Tag.TAG_COMPOUND) {
				for (int i = 0; i < lista.size(); i++) {
					if (temTabela(lista.getCompound(i))) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
