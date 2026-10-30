package com.devilsden.ruinas.bloco;

import java.util.List;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.estrada.FichaDosFios;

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
 * OS FIOS de um poste ou de uma torre (a atualização de variação, a frente 1E, 17/10/2026; o molde do CancelaBlockEntity): a lista dos
 * pedaços de fio (FichaDosFios.Fio, relativos ao bloco), guardada no alto do poste de pé (o isolador do metal, o meio da cruzeta da
 * madeira), no toco do poste derrubado (os fios no chão) e na ponta da torre de alta tensão (os cabos). Sai da geração (a Estrada.postes e
 * as ObrasDaEnergia); o cliente recebe com o chunk (o pacote e a etiqueta de atualização) e desenha (FiosRenderer). Sem a etiqueta, nenhum
 * fio.
 */
public class FiosBlockEntity extends BlockEntity {
	private List<FichaDosFios.Fio> fios = List.of();
	private AABB caixa;

	public FiosBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosDaEnergia.TIPO_FIOS, pos, estado);
	}

	/** Guarda os fios (relativos ao bloco); fora da geração, manda para os clientes. */
	public void guardar(List<FichaDosFios.Fio> relativos) {
		this.fios = List.copyOf(relativos);
		this.caixa = null;
		this.setChanged();
		if (this.level != null && !this.level.isClientSide) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	public List<FichaDosFios.Fio> fios() {
		return this.fios;
	}

	/** A caixa (no mundo) que cobre todos os fios: para o frustum do renderizador. */
	public AABB caixaDeDesenho() {
		if (this.caixa == null) {
			double x0 = 0;
			double y0 = 0;
			double z0 = 0;
			double x1 = 1;
			double y1 = 1;
			double z1 = 1;
			for (FichaDosFios.Fio f : this.fios) {
				x0 = Math.min(x0, Math.min(f.ax(), f.bx()));
				x1 = Math.max(x1, Math.max(f.ax(), f.bx()));
				// o enfeite no vão (a base 7: a pipa e a rabiola, o tênis) pende até 1,3 abaixo do fio
				double enfeite = f.enfeite() != FichaDosFios.Enfeite.NENHUM ? 1.3 : 0;
				y0 = Math.min(y0, Math.min(f.ay(), f.by()) - Math.abs(f.flecha()) - Math.abs(f.dy()) - enfeite);
				y1 = Math.max(y1, Math.max(f.ay(), f.by()) + Math.abs(f.dy()));
				z0 = Math.min(z0, Math.min(f.az(), f.bz()));
				z1 = Math.max(z1, Math.max(f.az(), f.bz()));
			}
			BlockPos p = this.worldPosition;
			this.caixa = new AABB(p.getX() + x0, p.getY() + y0, p.getZ() + z0, p.getX() + x1, p.getY() + y1, p.getZ() + z1);
		}
		return this.caixa;
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putIntArray("fios", FichaDosFios.codificar(this.fios));
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		this.fios = tag.contains("fios") ? FichaDosFios.decodificar(tag.getIntArray("fios")) : List.of();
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
