package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.estrada.FichaDaCancela;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A ficha da cancela (FichaDaCancela), guardada no pé dela (o bloco cancela, M4A1a): a lança, o pedaço no chão e o
 * mastro deitado. Sai da sinalização da passagem na geração (EscritorDaPassagem); o cliente recebe a ficha com o
 * chunk (o pacote e a etiqueta de atualização, como o CarroBlockEntity) e desenha (CancelaRenderer). A ficha sem
 * as etiquetas (o bloco recém-posto) fica com a lança abaixada (FichaDaCancela.PADRAO).
 */
public class CancelaBlockEntity extends BlockEntity {
	private FichaDaCancela ficha = FichaDaCancela.PADRAO;
	private AABB caixa;

	public CancelaBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosRuinas.TIPO_CANCELA, pos, estado);
	}

	/** Guarda a ficha (na geração do mundo, ou quando o jogador põe o pé); fora da geração, manda para os clientes. */
	public void guardar(FichaDaCancela f) {
		this.ficha = f;
		this.caixa = null;
		this.setChanged();
		if (this.level != null && !this.level.isClientSide) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	public FichaDaCancela ficha() {
		return this.ficha;
	}

	/** A caixa (no mundo) que cobre tudo o que o desenho põe em volta do pé: para o frustum do renderizador. */
	public AABB caixaDeDesenho() {
		if (this.caixa == null) {
			double a = this.ficha.alcance();
			double x = this.worldPosition.getX() + 0.5;
			double y = this.worldPosition.getY();
			double z = this.worldPosition.getZ() + 0.5;
			this.caixa = new AABB(x - a, y - 1, z - a, x + a, y + 7, z + a);
		}
		return this.caixa;
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		EtiquetasDaCancela.gravar(this.ficha, tag);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		this.ficha = EtiquetasDaCancela.ler(tag);
		this.caixa = null;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveWithoutMetadata();
	}
}
