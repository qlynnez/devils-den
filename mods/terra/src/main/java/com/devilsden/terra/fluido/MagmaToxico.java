package com.devilsden.terra.fluido;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;

/**
 * O magma radioativo. Herda TODO o comportamento da lava do jogo — queima, põe fogo em volta, vira
 * pedra ou obsidiana com água, porque está na tag "lava" — e só troca a identidade e a cor.
 */
public abstract class MagmaToxico extends LavaFluid {
	private final Supplier<FlowingFluid> parada;
	private final Supplier<FlowingFluid> corrente;
	private final Supplier<Item> balde;
	private final Supplier<Block> bloco;

	protected MagmaToxico(Supplier<FlowingFluid> parada, Supplier<FlowingFluid> corrente, Supplier<Item> balde, Supplier<Block> bloco) {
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

	public static class Parada extends MagmaToxico {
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

	public static class Corrente extends MagmaToxico {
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
