package com.devilsden.terra;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * O FILTRO DOS LAGOS NA RESERVA DA ROTA NOVA (a B4, 28/11/2026): o último passo do lugar de cada lago (os de lava do jogo, o da superfície,
 * o subterrâneo e a fonte, e os nossos, o magma radioativo, os contaminados e os do vulcão: o lab/gera_terra.py), {@code
 * devilsden_terra:fora_da_reserva}. O lago nasce só se a CAIXA INTEIRA dele, [x0, x1] × [z0, z1] em volta do ponto, não encostar em
 * nenhuma reserva da TerrenoReservado.RESERVAS_DA_ROTA_NOVA (a megalópole da 8.4a, os sítios da 9.1): nunca meio lago, e o mesmo mundo em
 * qualquer ordem dos chunks. A caixa do lago do jogo é de 0 a 15 em x e em z a partir do ponto (o LakeFeature do 1.20.1 escreve de
 * origem até origem + 15).
 * <p>
 * O filtro não gasta o sorteio (um PlacementFilter só diz sim ou não ao ponto), e com a lista vazia diz sempre sim: o mundo de hoje fica
 * igual (a prova: o ANTES e o DEPOIS da B4, no doc 06).
 */
public final class ForaDaReserva extends PlacementFilter {
	public static final Codec<ForaDaReserva> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.fieldOf("x0").forGetter(f -> f.x0),
			Codec.INT.fieldOf("z0").forGetter(f -> f.z0),
			Codec.INT.fieldOf("x1").forGetter(f -> f.x1),
			Codec.INT.fieldOf("z1").forGetter(f -> f.z1)).apply(i, ForaDaReserva::new));
	public static final PlacementModifierType<ForaDaReserva> TIPO = () -> CODEC;

	private final int x0;
	private final int z0;
	private final int x1;
	private final int z1;

	public ForaDaReserva(int x0, int z0, int x1, int z1) {
		this.x0 = x0;
		this.z0 = z0;
		this.x1 = x1;
		this.z1 = z1;
	}

	/** A caixa do lugar 'pos' em blocos: {x0, z0, x1, z1}, inclusive. */
	public int[] caixa(BlockPos pos) {
		return new int[] {pos.getX() + this.x0, pos.getZ() + this.z0, pos.getX() + this.x1, pos.getZ() + this.z1};
	}

	@Override
	protected boolean shouldPlace(PlacementContext contexto, RandomSource sorte, BlockPos pos) {
		int[] c = this.caixa(pos);
		return !TerrenoReservado.reservadoNaRotaNova(contexto.getLevel(), c[0], c[1], c[2], c[3]);
	}

	@Override
	public PlacementModifierType<?> type() {
		return TIPO;
	}
}
