package com.devilsden.terra.fluido;

import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * O bloco de um líquido que faz mal: quem estiver dentro recebe os efeitos, a cada meio segundo.
 *
 * ⚠ PROVISÓRIO (03/10/2026): os efeitos são os do próprio jogo (enjoo, fome, veneno, fraqueza,
 * murchar), no lugar da radiação e das doenças que ainda não existem. Quando o mod de Radiação
 * (marco M5) chegar, a radiação destes líquidos passa a ser medida por ele.
 */
public class LiquidoNocivo extends LiquidBlock {
	private final Consumer<LivingEntity> efeito;

	public LiquidoNocivo(FlowingFluid fluido, Properties propriedades, Consumer<LivingEntity> efeito) {
		super(fluido, propriedades);
		this.efeito = efeito;
	}

	@Override
	public void entityInside(BlockState estado, Level level, BlockPos pos, Entity entidade) {
		super.entityInside(estado, level, pos, entidade);
		if (!level.isClientSide && entidade instanceof LivingEntity vivo && level.getGameTime() % 10 == 0) {
			this.efeito.accept(vivo);
		}
	}
}
