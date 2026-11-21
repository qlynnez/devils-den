package com.devilsden.carros.bloco;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.Amassado;
import com.devilsden.carros.BlocosCarros;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.loot.LootDoVeiculo;
import com.devilsden.carros.loot.PlanoDoLoot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A ficha do carro, guardada no bloco do meio dele (o BlocoCarro): o tipo, onde fica o meio do carro em
 * relação ao bloco, o rumo, a inclinação e como ele está (a cor, a ferrugem, os vidros, as rodas, as
 * portas, a pose, os amassados, os acessórios). O cliente recebe a ficha com o chunk e desenha o carro
 * (CarroRenderer). A ficha antiga, sem os campos novos, fica com o carro inteiro e de uma cor só. Os trens e as máquinas
 * (M4A1b) guardam também as peças que se mexem (Mecanismo: os truques, a porta que corre, o garfo, a lança), na tag
 * "mecanismo"; sem ela, o repouso.
 * <p>
 * O LOOT (a L2 da Alpha jogável, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md): os compartimentos com a tabela e a
 * semente, ou os itens depois de abertos (LootDoVeiculo), na etiqueta "loot", que vai ao DISCO e nunca ao cliente: o getUpdateTag (o pacote
 * do chunk e a atualização) escreve só a ficha do desenho. O plano nasce onde a ficha nasce (o Estacionar: planejarLoot) ou, no veículo de
 * antes da L2, na primeira abertura; abrir o compartimento da tampa passa a ficha à porta aberta 2 (sinalDaTampa); quebrar derrama (o
 * BlocoCarro). O /setblock NO BLOCO DO MEIO, no modo replace (o padrão), esvazia sem derramar (Clearable, como o baú do jogo; o veículo
 * de antes da L2 também, desde 21/11/2026); o /setblock destroy quebra o bloco (o destroyBlock) e derrama, como o baú do jogo; num pedaço,
 * e no /fill sobre o veículo, o comando derruba o veículo inteiro (o ParteDoCarro.onRemove) e ele derrama: para limpar sem derramar,
 * esvaziar antes as fichas (o clearContent), como faz a vitrine do dev.
 */
public class CarroBlockEntity extends BlockEntity implements Clearable {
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
	private int cor2 = -1;
	private int amassado;
	private int extras;
	private Mecanismo mecanismo = Mecanismo.REPOUSO;
	/**
	 * O GRUPO da seção de avião (M4A2a; null nos outros): o meio do avião em relação ao bloco (a distância do desenho conta dele: o
	 * avião aparece inteiro de uma vez) e a ORDEM da seção no avião (o desempate do dono da célula disputada: Montagem.ganha). A tag
	 * opcional "grupo" ({gx, gy, gz, ordem}).
	 */
	private float[] grupo;
	private int ordem = -1;
	/** O loot dos compartimentos (a L2), ou null: a ficha de antes da L2, a do cliente, o tipo sem compartimento. */
	@Nullable
	private LootDoVeiculo loot;

	public CarroBlockEntity(BlockPos pos, BlockState estado) {
		super(BlocosCarros.TIPO_CARRO, pos, estado);
	}

	/** Copia a ficha do carro (na geração do mundo), com as peças no repouso. */
	public void guardar(Carro c) {
		this.guardar(c, Mecanismo.REPOUSO);
	}

	/** Copia a ficha do veículo e as peças que se mexem (os trens e as máquinas: M4A1b). */
	public void guardar(Carro c, Mecanismo m) {
		this.guardar(c, m, null, -1);
	}

	/**
	 * Copia a ficha da seção de avião (M4A2a): mais o meio do avião ('centro', no mundo; null: sem grupo) e a ordem da seção nele.
	 */
	public void guardar(Carro c, Mecanismo m, double[] centro, int ordemNoAviao) {
		this.grupo = centro == null ? null
				: new float[] {(float) (centro[0] - this.worldPosition.getX()), (float) (centro[1] - this.worldPosition.getY()),
					(float) (centro[2] - this.worldPosition.getZ())};
		this.ordem = ordemNoAviao;
		this.mecanismo = m == null ? Mecanismo.REPOUSO : m;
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
		this.cor2 = c.cor2();
		this.amassado = c.amassado();
		this.extras = c.extras();
		this.setChanged();
	}

	/** A ficha do disco: a do desenho e o loot (a etiqueta "loot", que o cliente nunca recebe). */
	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		this.salvarFicha(tag);
		if (this.loot != null) {
			this.loot.salvar(tag);
		}
	}

	/** A ficha do desenho (o que o cliente recebe): tudo menos o loot. */
	private void salvarFicha(CompoundTag tag) {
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
		tag.putInt("cor2", this.cor2);
		tag.putInt("amassado", this.amassado);
		tag.putInt("extras", this.extras);
		if (!this.mecanismo.repouso()) {
			CompoundTag m = new CompoundTag();
			m.putFloat("truque0", this.mecanismo.giroTruque0());
			m.putFloat("truque1", this.mecanismo.giroTruque1());
			m.putByte("soltos", (byte) this.mecanismo.soltos());
			m.putFloat("corrida", this.mecanismo.corrida());
			m.putFloat("garfo", this.mecanismo.garfo());
			m.putFloat("lanca", this.mecanismo.lanca());
			if (this.mecanismo.inclinaTruque0() != 0 || this.mecanismo.inclinaTruque1() != 0) {
				m.putFloat("inclina0", this.mecanismo.inclinaTruque0());
				m.putFloat("inclina1", this.mecanismo.inclinaTruque1());
			}
			// a base 9 (a frente 3C, 31/10/2026): só quando há (as fichas de antes saem com a tag de antes)
			Mecanismo.Base9 b9 = this.mecanismo.base9();
			if (!b9.equals(Mecanismo.Base9.NADA)) {
				CompoundTag n = new CompoundTag();
				n.putFloat("casa", b9.giroCasa());
				n.putFloat("lanca", b9.lanca());
				n.putFloat("braco", b9.braco());
				n.putFloat("cacamba", b9.cacamba());
				n.putFloat("articulacao", b9.articulacao());
				n.putFloat("torre", b9.torre());
				n.putFloat("basculada", b9.basculada());
				n.putByte("faltando", (byte) b9.faltando());
				// a extensão da escada (a frente 4C): só quando há (as fichas da 3C saem com a tag delas)
				if (b9.extensao() != 0) {
					n.putFloat("extensao", b9.extensao());
				}
				m.put("base9", n);
			}
			tag.put("mecanismo", m);
		}
		if (this.grupo != null) {
			CompoundTag g = new CompoundTag();
			g.putFloat("gx", this.grupo[0]);
			g.putFloat("gy", this.grupo[1]);
			g.putFloat("gz", this.grupo[2]);
			g.putInt("ordem", this.ordem);
			tag.put("grupo", g);
		}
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
		// sem a tag, o getInt dá 0, que é preto: a ficha antiga fica sem a cor 2
		this.cor2 = tag.contains("cor2") ? tag.getInt("cor2") : -1;
		this.amassado = tag.getInt("amassado");
		this.extras = tag.getInt("extras");
		if (tag.contains("mecanismo")) {
			CompoundTag m = tag.getCompound("mecanismo");
			this.mecanismo = new Mecanismo(m.getFloat("truque0"), m.getFloat("truque1"), m.getByte("soltos"), m.contains("corrida") ? m.getFloat("corrida") : 1,
					m.getFloat("garfo"), m.getFloat("lanca"), m.getFloat("inclina0"), m.getFloat("inclina1"), base9(m));
		} else {
			this.mecanismo = Mecanismo.REPOUSO;
		}
		if (tag.contains("grupo")) {
			CompoundTag g = tag.getCompound("grupo");
			this.grupo = new float[] {g.getFloat("gx"), g.getFloat("gy"), g.getFloat("gz")};
			this.ordem = g.getInt("ordem");
		} else {
			this.grupo = null;
			this.ordem = -1;
		}
		this.loot = LootDoVeiculo.ler(tag);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	/**
	 * O que vai ao cliente (o pacote do chunk: ClientboundLevelChunkPacketData.BlockEntityInfo.create; a atualização:
	 * ClientboundBlockEntityDataPacket.create): só a ficha do desenho. ⚑ A L2 (20/11/2026): antes era o saveWithoutMetadata, a ficha
	 * inteira; com o loot, os itens e as tabelas iriam junto.
	 */
	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = new CompoundTag();
		this.salvarFicha(tag);
		return tag;
	}

	// ------------------------------------------------------------------------------------ o loot (a L2)

	/** Planeja o loot dos compartimentos (a geração: as 4 linhas do Estacionar), pela semente do mundo e a posição desta ficha. */
	public void planejarLoot(long sementeDoMundo) {
		this.planejarLoot(sementeDoMundo, false);
	}

	/** O mesmo; 'cheio': todo compartimento com a tabela (a vitrine e os testes do dev). */
	public void planejarLoot(long sementeDoMundo, boolean cheio) {
		java.util.List<PlanoDoLoot.Plano> planos = PlanoDoLoot.planejar(this.carro(), sementeDoMundo, this.worldPosition.asLong(), cheio);
		this.loot = planos.isEmpty() ? null : LootDoVeiculo.doPlano(planos);
		this.setChanged();
	}

	/** O loot da ficha, ou null (sem plano). */
	@Nullable
	public LootDoVeiculo loot() {
		return this.loot;
	}

	/** O loot, planejado agora se ainda não há (o veículo de antes da L2: a mesma conta da geração, a mesma resposta). */
	public LootDoVeiculo lootPlanejado(long sementeDoMundo) {
		if (this.loot == null) {
			this.planejarLoot(sementeDoMundo);
		}
		if (this.loot == null) {
			this.loot = new LootDoVeiculo();
		}
		return this.loot;
	}

	/**
	 * O SINAL do "já vasculhado": a ficha passa à porta aberta 2 (o desenho mostra a tampa aberta; a colisão não muda: a Pegada não lê a
	 * porta), se o tipo tem a tampa, nenhuma porta estava aberta (a cena da geração fica) e a traseira não está amassada pesada (a regra do
	 * Amassado.coerente: a traseira pesada fecha a tampa). O cliente recebe a ficha nova (o sendBlockUpdated).
	 */
	public void sinalDaTampa() {
		if (this.portaAberta != -1 || (this.tipo.portas & TipoDeCarro.TAMPA) == 0 || Amassado.pesado(this.amassado, Amassado.Zona.TRASEIRA)) {
			return;
		}
		this.portaAberta = 2;
		this.setChanged();
		if (this.level != null) {
			BlockState estado = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, estado, estado, Block.UPDATE_CLIENTS);
		}
	}

	/** Derrama o que o veículo tem (o quebrar: o BlocoCarro.onRemove), o fechado sorteando antes; o veículo sem plano planeja antes. */
	public void derramar(ServerLevel level) {
		this.lootPlanejado(level.getSeed()).derramar(level, this.worldPosition);
	}

	/**
	 * Esvazia sem derramar (o Clearable.tryClear do /setblock e do /fill, no bloco do meio). ⛑ 21/11/2026 (a revisão independente): a ficha
	 * sem plano (o veículo de antes da L2) fica com o loot VAZIO; antes ficava sem nada, e o derramar planejava e soltava o sorteio.
	 */
	@Override
	public void clearContent() {
		if (this.loot == null) {
			this.loot = new LootDoVeiculo();
		} else {
			this.loot.limpar();
		}
		this.setChanged();
	}

	/**
	 * O carro inteiro de novo (para achar os blocos que ele ocupa: os amassados e os acessórios entram, porque mudam
	 * o volume, e o pedaço do carro tem de achar a mesma Pegada).
	 */
	public Carro carro() {
		return new Carro(this.tipo, this.worldPosition.getX() + this.dx, this.worldPosition.getZ() + this.dz, this.worldPosition.getY() + this.dy,
				this.rumo, this.inclinacao, this.rolagem, this.apoio, this.cor, this.cor2, this.ferrugem, this.vidro, this.rodas, this.portaAberta,
				this.portaFaltando, this.amassado, this.extras, 0, 0);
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

	/** A segunda cor, ou -1. */
	public int cor2() {
		return this.cor2;
	}

	/** A forma de cada zona e o bit do encostado (Amassado). */
	public int amassado() {
		return this.amassado;
	}

	/** Os acessórios (um bit por grupo extra_* do modelo). */
	public int extras() {
		return this.extras;
	}

	/** As peças que se mexem (os truques, a porta que corre, o garfo, a lança: M4A1b). */
	/** A base 9 guardada (a frente 3C), ou nada. */
	private static Mecanismo.Base9 base9(CompoundTag m) {
		if (!m.contains("base9")) {
			return Mecanismo.Base9.NADA;
		}
		CompoundTag n = m.getCompound("base9");
		return new Mecanismo.Base9(n.getFloat("casa"), n.getFloat("lanca"), n.getFloat("braco"), n.getFloat("cacamba"), n.getFloat("articulacao"),
				n.getFloat("torre"), n.getFloat("basculada"), n.getByte("faltando"), n.getFloat("extensao"));
	}

	public Mecanismo mecanismo() {
		return this.mecanismo;
	}

	/** O meio do avião em relação ao bloco (a seção de avião: M4A2a), ou null. */
	public float[] grupo() {
		return this.grupo == null ? null : this.grupo.clone();
	}

	/** A ordem da seção no avião (-1: sem grupo). */
	public int ordem() {
		return this.ordem;
	}

	/** De rodas para cima (a rolagem perto de 180). */
	public boolean capotado() {
		return Postura.Jeito.de(this.rolagem) == Postura.Jeito.CAPOTADO;
	}
}
