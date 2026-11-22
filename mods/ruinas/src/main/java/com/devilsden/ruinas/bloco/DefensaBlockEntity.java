package com.devilsden.ruinas.bloco;

import java.util.List;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.estrada.DesenhoDaDefensa;
import com.devilsden.ruinas.estrada.FichaDaDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A FICHA DA DEFENSA guardada no bloco dono (a frente B3 dos ajustes da Alpha, 22/11/2026; o molde do CancelaBlockEntity e do
 * FiosBlockEntity): o pedaço da linha que o cliente desenha (o DefensaRenderer) e de onde sai a forma de colisão do bloco (a corda, e não a
 * caixa de antes). Sai da geração (a Estrada, pelo Defensas.por); o cliente recebe a ficha com o chunk (o pacote e a etiqueta de
 * atualização). Sem a ficha (o bloco posto à mão, a vitrine, o estado de antes), nada se desenha aqui e a forma é a do estado.
 */
public class DefensaBlockEntity extends BlockEntity {
	private FichaDaDefensa ficha;
	private AABB caixa;
	private VoxelShape forma;
	/** As faces guardadas (o cliente) e a chave delas (a forma e os fins); os fins que faltaram e o tique da última conferida. */
	private List<DesenhoDaDefensa.Quad> quads;
	private int chave = -1;
	private boolean faltouA;
	private boolean faltouB;
	private long conferido = Long.MIN_VALUE;

	public DefensaBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosDaRua3R.TIPO_DEFENSA, pos, estado);
	}

	/** Guarda a ficha (na geração do mundo); fora da geração, manda para os clientes. */
	public void guardar(FichaDaDefensa f) {
		this.ficha = f;
		this.esquecer();
		this.setChanged();
		if (this.level != null && !this.level.isClientSide) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	/** A ficha, ou null. */
	public FichaDaDefensa ficha() {
		return this.ficha;
	}

	/** Hora de conferir os vizinhos (o "faltou" do cliente)? A cada 40 tiques do mundo. */
	public boolean conferirVizinhos(long tique) {
		if (this.conferido != Long.MIN_VALUE && tique >= this.conferido && tique - this.conferido < 40) {
			return false;
		}
		this.conferido = tique;
		return true;
	}

	/** Os vizinhos que faltaram na última conferida (a ponta que continuava vira o CORTE). */
	public void faltaram(boolean a, boolean b) {
		this.faltouA = a;
		this.faltouB = b;
	}

	/** As faces do desenho (a forma do estado, os fins com o que faltou), guardadas até mudar a chave; vazio sem a ficha. */
	public List<DesenhoDaDefensa.Quad> quads() {
		FichaDaDefensa f = this.ficha;
		if (f == null) {
			return List.of();
		}
		int forma = this.getBlockState().getValue(BlocosDaRua3R.FORMA_7);
		int a = this.faltouA ? FichaDaDefensa.CORTE : f.fimA();
		int b = this.faltouB ? FichaDaDefensa.CORTE : f.fimB();
		int k = (forma * 3 + a) * 3 + b;
		if (this.quads == null || k != this.chave) {
			this.quads = DesenhoDaDefensa.quads(f.comFins(a, b), forma);
			this.chave = k;
		}
		return this.quads;
	}

	/** A forma da colisão e do contorno (relativa ao bloco), da ficha, ou null sem ela. Guardada até a ficha mudar. */
	public VoxelShape forma(int formaDoEstado) {
		FichaDaDefensa f = this.ficha;
		if (f == null) {
			return null;
		}
		VoxelShape s = this.forma;
		if (s == null) {
			s = Shapes.empty();
			List<double[]> caixas = DesenhoDaDefensa.caixas(f, formaDoEstado);
			for (double[] c : caixas) {
				s = Shapes.or(s, Shapes.box(c[0], c[1], c[2], c[3], c[4], c[5]));
			}
			s = s.optimize();
			this.forma = s;
		}
		return s;
	}

	/** A caixa (no mundo) que cobre o desenho: para o frustum do renderizador (a lâmina passa do bloco). */
	public AABB caixaDeDesenho() {
		if (this.caixa == null) {
			BlockPos p = this.worldPosition;
			double[] c = this.ficha == null ? new double[] {0, 0, 0, 1, 1, 1}
					: DesenhoDaDefensa.alcance(DesenhoDaDefensa.quads(this.ficha, this.getBlockState().getValue(BlocosDaRua3R.FORMA_7)));
			this.caixa = new AABB(p.getX() + c[0], p.getY() + c[1], p.getZ() + c[2], p.getX() + c[3], p.getY() + c[4], p.getZ() + c[5]).inflate(0.1);
		}
		return this.caixa;
	}

	@Override
	public void setBlockState(BlockState estado) {
		super.setBlockState(estado);
		this.esquecer();
	}

	/** Esquece o que sai da ficha (a caixa, a forma, as faces). */
	private void esquecer() {
		this.caixa = null;
		this.forma = null;
		this.quads = null;
		this.chave = -1;
		this.conferido = Long.MIN_VALUE;
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		if (this.ficha != null) {
			tag.putIntArray("defensa", this.ficha.codificar());
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		this.ficha = tag.contains("defensa") ? FichaDaDefensa.decodificar(tag.getIntArray("defensa")) : null;
		this.esquecer();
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
