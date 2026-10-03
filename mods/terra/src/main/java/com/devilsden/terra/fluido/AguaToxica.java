package com.devilsden.terra.fluido;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

/**
 * Uma água do ermo (contaminada ou radioativa). Herda TODO o comportamento da água do jogo — corre,
 * dá para nadar, apaga fogo, afoga, vira obsidiana com lava, porque está na tag "water" — e só troca
 * a identidade: qual é o fluido, qual o bloco, qual o balde.
 *
 * Diferenças de propósito em relação à água comum:
 * - NÃO vira fonte infinita (duas fontes não criam uma terceira): água ruim não se cultiva;
 * - não enche frasco (GarrafaNaoPotavelMixin): "não potável", pedido do dono.
 */
public abstract class AguaToxica extends WaterFluid {
	private final Supplier<FlowingFluid> parada;
	private final Supplier<FlowingFluid> corrente;
	private final Supplier<Item> balde;
	private final Supplier<Block> bloco;

	protected AguaToxica(Supplier<FlowingFluid> parada, Supplier<FlowingFluid> corrente, Supplier<Item> balde, Supplier<Block> bloco) {
		this.parada = parada;
		this.corrente = corrente;
		this.balde = balde;
		this.bloco = bloco;
	}

	@Override
	public Fluid getFlowing() {
		return this.corrente.get();
	}

	@Override
	public Fluid getSource() {
		return this.parada.get();
	}

	@Override
	public Item getBucket() {
		return this.balde.get();
	}

	@Override
	public BlockState createLegacyBlock(FluidState fluidState) {
		return this.bloco.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
	}

	@Override
	public boolean isSame(Fluid fluid) {
		return fluid == this.parada.get() || fluid == this.corrente.get();
	}

	@Override
	protected boolean canConvertToSource(Level level) {
		return false;
	}

	/** A água parada (a "fonte"). */
	public static class Parada extends AguaToxica {
		public Parada(Supplier<FlowingFluid> parada, Supplier<FlowingFluid> corrente, Supplier<Item> balde, Supplier<Block> bloco) {
			super(parada, corrente, balde, bloco);
		}

		@Override
		public int getAmount(FluidState fluidState) {
			return 8;
		}

		@Override
		public boolean isSource(FluidState fluidState) {
			return true;
		}
	}

	/** A água correndo (com nível de 1 a 8). */
	public static class Corrente extends AguaToxica {
		public Corrente(Supplier<FlowingFluid> parada, Supplier<FlowingFluid> corrente, Supplier<Item> balde, Supplier<Block> bloco) {
			super(parada, corrente, balde, bloco);
		}

		@Override
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		@Override
		public int getAmount(FluidState fluidState) {
			return fluidState.getValue(LEVEL);
		}

		@Override
		public boolean isSource(FluidState fluidState) {
			return false;
		}
	}
}
