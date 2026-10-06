package com.devilsden.carros.bloco;

import com.devilsden.carros.BlocosCarros;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A ficha do carro, guardada no bloco do meio dele (o BlocoCarro): o tipo, onde fica o meio do carro em
 * relação ao bloco, o rumo, a inclinação e como ele está (a cor, a ferrugem, os vidros, as rodas, as
 * portas, se capotou). O cliente recebe a ficha com o chunk e desenha o carro (CarroRenderer).
 */
public class CarroBlockEntity extends BlockEntity {
	private TipoDeCarro tipo = TipoDeCarro.HATCH;
	private float dx = 0.5F;
	private float dy;
	private float dz = 0.5F;
	private float rumo;
	private float inclinacao;
	private int cor = 0xA8AAAC;
	private int ferrugem;
	private int vidro;
	private int rodas;
	private int portaAberta = -1;
	private int portaFaltando = -1;
	private float rolagem;
	private Postura.Apoio apoio = Postura.Apoio.CHAO;

	public CarroBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosCarros.TIPO_CARRO, pos, estado);
	}

	/** Copia a ficha do carro (na geração do mundo). */
	public void guardar(Carro c) {
		this.tipo = c.tipo();
		this.dx = (float) (c.x() - this.worldPosition.getX());
		this.dy = (float) (c.chao() - this.worldPosition.getY());
		this.dz = (float) (c.z() - this.worldPosition.getZ());
		this.rumo = c.rumo();
		this.inclinacao = c.inclinacao();
		this.cor = c.cor();
		this.ferrugem = c.ferrugem();
		this.vidro = c.vidro();
		this.rodas = c.rodas();
		this.portaAberta = c.portaAberta();
		this.portaFaltando = c.portaFaltando();
		this.rolagem = c.rolagem();
		this.apoio = c.apoio();
		this.setChanged();
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putString("tipo", this.tipo.nome());
		tag.putFloat("dx", this.dx);
		tag.putFloat("dy", this.dy);
		tag.putFloat("dz", this.dz);
		tag.putFloat("rumo", this.rumo);
		tag.putFloat("inclinacao", this.inclinacao);
		tag.putInt("cor", this.cor);
		tag.putByte("ferrugem", (byte) this.ferrugem);
		tag.putByte("vidro", (byte) this.vidro);
		tag.putByte("rodas", (byte) this.rodas);
		tag.putByte("porta_aberta", (byte) this.portaAberta);
		tag.putByte("porta_faltando", (byte) this.portaFaltando);
		tag.putFloat("rolagem", this.rolagem);
		tag.putByte("apoio", (byte) this.apoio.ordinal());
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		try {
			this.tipo = TipoDeCarro.valueOf(tag.getString("tipo").toUpperCase(java.util.Locale.ROOT));
		} catch (IllegalArgumentException e) {
			this.tipo = TipoDeCarro.HATCH;
		}
		this.dx = tag.getFloat("dx");
		this.dy = tag.getFloat("dy");
		this.dz = tag.getFloat("dz");
		this.rumo = tag.getFloat("rumo");
		this.inclinacao = tag.getFloat("inclinacao");
		this.cor = tag.getInt("cor");
		this.ferrugem = tag.getByte("ferrugem");
		this.vidro = tag.getByte("vidro");
		this.rodas = tag.getByte("rodas");
		this.portaAberta = tag.getByte("porta_aberta");
		this.portaFaltando = tag.getByte("porta_faltando");
		this.rolagem = tag.getFloat("rolagem");
		int a = tag.getByte("apoio");
		this.apoio = Postura.Apoio.values()[Math.max(0, Math.min(Postura.Apoio.values().length - 1, a))];
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveWithoutMetadata();
	}

	/** O carro inteiro de novo (para achar os blocos que ele ocupa). */
	public Carro carro() {
		return new Carro(this.tipo, this.worldPosition.getX() + this.dx, this.worldPosition.getZ() + this.dz, this.worldPosition.getY() + this.dy,
				this.rumo, this.inclinacao, this.rolagem, this.apoio, this.cor, this.ferrugem, this.vidro, this.rodas, this.portaAberta, this.portaFaltando, 0, 0);
	}

	public TipoDeCarro tipo() {
		return this.tipo;
	}

	public float dx() {
		return this.dx;
	}

	public float dy() {
		return this.dy;
	}

	public float dz() {
		return this.dz;
	}

	public float rumo() {
		return this.rumo;
	}

	public float inclinacao() {
		return this.inclinacao;
	}

	public int cor() {
		return this.cor;
	}

	public int ferrugem() {
		return this.ferrugem;
	}

	public int vidro() {
		return this.vidro;
	}

	/** 0 com os pneus, 1 só os aros, 2 sem as rodas. */
	public int rodas() {
		return this.rodas;
	}

	public int portaAberta() {
		return this.portaAberta;
	}

	public int portaFaltando() {
		return this.portaFaltando;
	}

	public float rolagem() {
		return this.rolagem;
	}

	public Postura.Apoio apoio() {
		return this.apoio;
	}

	/** De rodas para cima (a rolagem perto de 180). */
	public boolean capotado() {
		return Postura.Jeito.de(this.rolagem) == Postura.Jeito.CAPOTADO;
	}
}
