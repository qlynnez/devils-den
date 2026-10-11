package com.devilsden.terra;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Espinhos de rocha no leito seco (pedido do dono: "como placas tectônicas colidindo e levantando o
 * terreno para cima"). Um grupo de 1 a 3 PLACAS finas e inclinadas saindo do chão: cada uma é uma
 * lâmina larga num sentido e fina no outro, que sobe tombando para um lado e afina até a ponta.
 *
 * Tudo cabe a até 14 blocos da origem: dentro do limite que uma feature pode mexer. Por isso ele passa para os chunks vizinhos, e o
 * que encosta no TERRENO RESERVADO (o chão aplainado das metrópoles: TerrenoReservado) não nasce, inteiro (11/10/2026).
 */
public class EspinhoDeRocha extends Feature<NoneFeatureConfiguration> {
	/** O mais longe da origem que uma placa chega (blocos: a base a 3, o tombo até 0,7 × 10 e a meia largura mais 1). */
	public static final int ALCANCE = 14;

	public EspinhoDeRocha(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		BlockPos origem = ctx.origin();
		RandomSource sorte = ctx.random();
		// o grupo inteiro longe do terreno reservado (até ALCANCE da origem), senão nenhuma placa (TerrenoReservado)
		if (TerrenoReservado.reservado(level, origem.getX() - ALCANCE, origem.getZ() - ALCANCE, origem.getX() + ALCANCE, origem.getZ() + ALCANCE)) {
			return false;
		}
		// Todas as placas do grupo tombam mais ou menos para o mesmo lado: a mesma "colisão".
		float rumo = sorte.nextFloat() * Mth.TWO_PI;
		int placas = 1 + sorte.nextInt(3);
		for (int p = 0; p < placas; p++) {
			BlockPos base = origem.offset(sorte.nextInt(7) - 3, 0, sorte.nextInt(7) - 3);
			this.placa(level, sorte, base, rumo + (sorte.nextFloat() - 0.5F) * 0.6F);
		}
		return true;
	}

	private void placa(WorldGenLevel level, RandomSource sorte, BlockPos base, float rumo) {
		int altura = 5 + sorte.nextInt(6);
		float tombo = 0.25F + sorte.nextFloat() * 0.45F;
		float largura = 2.0F + sorte.nextFloat() * 1.5F;
		float espessura = 0.7F + sorte.nextFloat() * 0.6F;
		float cx = Mth.cos(rumo);
		float cz = Mth.sin(rumo);
		for (int y = -3; y <= altura; y++) {
			float t = Math.max(0, y) / (float) altura;
			float fator = (float) Math.pow(1.0F - t, 0.8F);
			float meiaLargura = largura * fator;
			float meiaEspessura = Math.max(0.5F, espessura * fator);
			float ox = cx * tombo * Math.max(0, y);
			float oz = cz * tombo * Math.max(0, y);
			int alcance = (int) Math.ceil(Math.max(meiaLargura, meiaEspessura)) + 1;
			for (int dx = -alcance; dx <= alcance; dx++) {
				for (int dz = -alcance; dz <= alcance; dz++) {
					float rx = dx - ox;
					float rz = dz - oz;
					// eixo "a" = no rumo do tombo (espessura); eixo "b" = de lado (largura)
					float a = rx * cx + rz * cz;
					float b = -rx * cz + rz * cx;
					if ((a * a) / (meiaEspessura * meiaEspessura) + (b * b) / (meiaLargura * meiaLargura) <= 1.0F) {
						level.setBlock(base.offset(dx, y, dz), rocha(sorte, y), 2);
					}
				}
			}
		}
	}

	private static BlockState rocha(RandomSource sorte, int y) {
		float r = sorte.nextFloat();
		if (y <= 0 && r < 0.35F) {
			return Blocks.PACKED_MUD.defaultBlockState();
		}
		return r < 0.55F ? BlocosTerra.ROCHA_DESTRUIDA.defaultBlockState() : r < 0.85F ? Blocks.STONE.defaultBlockState() : Blocks.TUFF.defaultBlockState();
	}
}
