package com.devilsden.carros.loot;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.DevilsDenCarros;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * O LOOT GUARDADO NA FICHA DO VEÍCULO (a L2 da Alpha jogável, o pacote 1, 20/11/2026): um {@link Guarda} por compartimento, com a tabela e
 * a semente (a chave LootTable e a LootTableSeed, como o jogo grava: o censo da L0 conta a ficha "com tabela" por elas), ou os itens
 * depois de aberto. Fica na etiqueta {@value #ETIQUETA} da ficha, que vai ao disco e NUNCA ao cliente (o getUpdateTag do CarroBlockEntity
 * não a escreve: nem o pacote do chunk nem a atualização levam os itens).
 * <p>
 * O formato de cada compartimento ("loot": {"v": 1, NOME: {...}}): "lugares" (a tela); antes de aberto, "LootTable" e "LootTableSeed" (sem
 * eles: o vazio); depois, "aberto" e os "Items" (o ContainerHelper do jogo).
 */
public final class LootDoVeiculo {
	/** A etiqueta da ficha (só no disco). */
	public static final String ETIQUETA = "loot";
	/** A versão do formato (a 1: o pacote 1 da L2). */
	public static final int VERSAO = 1;

	private final Map<String, Guarda> guardas = new LinkedHashMap<>();

	/** O de um compartimento: os lugares, a tabela e a semente (antes de aberto), os itens (depois) e quantos olham agora (não grava). */
	public static final class Guarda {
		private final String nome;
		private final int lugares;
		@Nullable
		private ResourceLocation tabela;
		private long semente;
		@Nullable
		private NonNullList<ItemStack> itens;
		private boolean aberto;
		/** Quantos jogadores estão com a tela aberta agora (o som de abrir no 1º, o de fechar no último). */
		int olhando;

		Guarda(String nome, int lugares, @Nullable ResourceLocation tabela, long semente) {
			this.nome = nome;
			this.lugares = CompartimentosDoVeiculo.tela(lugares);
			this.tabela = tabela;
			this.semente = semente;
		}

		public String nome() {
			return this.nome;
		}

		public int lugares() {
			return this.lugares;
		}

		/** A tabela que ainda vai sortear (null: aberto, ou vazio). */
		@Nullable
		public ResourceLocation tabela() {
			return this.tabela;
		}

		public long semente() {
			return this.semente;
		}

		/** Já foi aberto alguma vez? */
		public boolean aberto() {
			return this.aberto;
		}

		/** Os itens (os lugares da tela, com os vazios); antes de aberto, a lista vazia do tamanho. */
		public NonNullList<ItemStack> itens() {
			if (this.itens == null) {
				this.itens = NonNullList.withSize(this.lugares, ItemStack.EMPTY);
			}
			return this.itens;
		}

		/**
		 * Abre: se ainda há a tabela, sorteia (o jogo, como o baú: o contexto CHEST, a origem, o jogador com a sorte; o LootTable.fill espalha
		 * nos lugares pela semente) e a tabela sai. 'jogador' null: o quebrar.
		 */
		public void desembrulhar(ServerLevel level, Vec3 origem, @Nullable Player jogador) {
			NonNullList<ItemStack> lista = this.itens();
			this.aberto = true;
			if (this.tabela == null) {
				return;
			}
			ResourceLocation id = this.tabela;
			this.tabela = null;
			LootTable t = level.getServer().getLootData().getLootTable(id);
			if (t == LootTable.EMPTY) {
				// a tabela que falta vira o vazio sem erro no jogo (LootDataResolver): aqui, o aviso
				DevilsDenCarros.LOGGER.warn("[loot dos veículos] não há a tabela {} (o compartimento {})", id, this.nome);
				return;
			}
			if (jogador instanceof ServerPlayer sp) {
				CriteriaTriggers.GENERATE_LOOT.trigger(sp, id);
			}
			LootParams.Builder params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, origem);
			if (jogador != null) {
				params.withLuck(jogador.getLuck()).withParameter(LootContextParams.THIS_ENTITY, jogador);
			}
			SimpleContainer tela = new SimpleContainer(this.lugares);
			for (int i = 0; i < this.lugares; i++) {
				tela.setItem(i, lista.get(i));
			}
			t.fill(tela, params.create(LootContextParamSets.CHEST), this.semente);
			for (int i = 0; i < this.lugares; i++) {
				lista.set(i, tela.getItem(i));
			}
		}

		/**
		 * Esvazia os itens e a tabela (o clearContent da ficha: o Clearable.tryClear do /setblock replace no bloco do meio). Nos outros
		 * jeitos o comando derrama: o /setblock destroy quebra o bloco do meio, e o /fill sobre o veículo e o pedaço trocado derrubam o
		 * veículo inteiro (a CarroBlockEntity).
		 */
		void limpar() {
			this.tabela = null;
			if (this.itens != null) {
				this.itens.clear();
			}
		}

		CompoundTag salvar() {
			CompoundTag t = new CompoundTag();
			t.putByte("lugares", (byte) this.lugares);
			if (this.tabela != null) {
				t.putString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, this.tabela.toString());
				t.putLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG, this.semente);
			}
			if (this.aberto) {
				t.putBoolean("aberto", true);
				ContainerHelper.saveAllItems(t, this.itens());
			}
			return t;
		}

		static Guarda ler(String nome, CompoundTag t) {
			ResourceLocation tabela = t.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, Tag.TAG_STRING)
					? ResourceLocation.tryParse(t.getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG))
					: null;
			Guarda g = new Guarda(nome, t.getByte("lugares") & 0xFF, tabela, t.getLong(RandomizableContainerBlockEntity.LOOT_TABLE_SEED_TAG));
			g.aberto = t.getBoolean("aberto");
			if (t.contains("Items", Tag.TAG_LIST)) {
				ContainerHelper.loadAllItems(t, g.itens());
			}
			return g;
		}
	}

	/** O loot do plano (um guarda por compartimento: a tabela e a semente, ou o vazio). */
	public static LootDoVeiculo doPlano(List<PlanoDoLoot.Plano> planos) {
		LootDoVeiculo l = new LootDoVeiculo();
		for (PlanoDoLoot.Plano p : planos) {
			Compartimento k = p.compartimento();
			l.guardas.put(k.nome(), new Guarda(k.nome(), k.lugares(), p.tabela(), p.semente()));
		}
		return l;
	}

	/** O guarda do compartimento (o que não estava no plano, como o compartimento novo de um tipo, nasce vazio). */
	public Guarda guarda(Compartimento k) {
		return this.guardas.computeIfAbsent(k.nome(), n -> new Guarda(n, k.lugares(), null, 0L));
	}

	/** O guarda pelo nome, ou null. */
	@Nullable
	public Guarda guarda(String nome) {
		return this.guardas.get(nome);
	}

	public Collection<Guarda> guardas() {
		return this.guardas.values();
	}

	/** Algum compartimento ainda tem a tabela (o "com tabela" do censo)? */
	public boolean temTabela() {
		for (Guarda g : this.guardas.values()) {
			if (g.tabela != null) {
				return true;
			}
		}
		return false;
	}

	/** Derrama tudo no chão (o quebrar): o compartimento fechado sorteia antes, sem o jogador, como o baú do jogo. */
	public void derramar(ServerLevel level, BlockPos pos) {
		for (Guarda g : this.guardas.values()) {
			g.desembrulhar(level, Vec3.atCenterOf(pos), null);
			Containers.dropContents(level, pos, g.itens());
			g.itens().clear();
		}
	}

	/** Esvazia todos (o Clearable da ficha). */
	public void limpar() {
		for (Guarda g : this.guardas.values()) {
			g.limpar();
		}
	}

	/** Grava na ficha do disco (a etiqueta {@value #ETIQUETA}). */
	public void salvar(CompoundTag ficha) {
		CompoundTag l = new CompoundTag();
		l.putInt("v", VERSAO);
		for (Guarda g : this.guardas.values()) {
			l.put(g.nome, g.salvar());
		}
		ficha.put(ETIQUETA, l);
	}

	/** O loot da ficha do disco, ou null (a ficha de antes da L2, a do cliente, o tipo sem compartimento). */
	@Nullable
	public static LootDoVeiculo ler(CompoundTag ficha) {
		if (!ficha.contains(ETIQUETA, Tag.TAG_COMPOUND)) {
			return null;
		}
		CompoundTag l = ficha.getCompound(ETIQUETA);
		LootDoVeiculo loot = new LootDoVeiculo();
		for (String nome : l.getAllKeys()) {
			if (l.contains(nome, Tag.TAG_COMPOUND)) {
				loot.guardas.put(nome, Guarda.ler(nome, l.getCompound(nome)));
			}
		}
		return loot;
	}
}
