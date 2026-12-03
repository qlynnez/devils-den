package com.devilsden.terra;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * As vitórias do mundo (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 5.2): um {@code SavedData} ({@value #NOME}) no
 * overworld com cada entrada no portal aceso (o jogador, o tique, o dia, o portal), na ordem. A vitória é por jogador e vale a cada entrada
 * (as decisões 9 e PROPOSTA ao dono). Hoje é só a prova das medidas (o /dd portal estado e o GameTest): o jogador não vê a contagem.
 */
public final class VitoriasDoMundo extends SavedData {
	public static final String NOME = "devilsden_vitorias";

	/** Uma vitória: quem, quando (o gameTime e o dia), onde (o bloco do portal) e a ordem no mundo (1 a primeira). */
	public record Vitoria(UUID jogador, String nome, long tique, long dia, BlockPos portal, int ordem) {
	}

	private final List<Vitoria> vitorias = new ArrayList<>();

	public VitoriasDoMundo() {
	}

	public List<Vitoria> todas() {
		return Collections.unmodifiableList(this.vitorias);
	}

	/** Quantas vezes este jogador venceu neste mundo. */
	public int doJogador(UUID jogador) {
		int n = 0;
		for (Vitoria v : this.vitorias) {
			if (v.jogador().equals(jogador)) {
				n++;
			}
		}
		return n;
	}

	public Vitoria registrar(UUID jogador, String nome, long tique, long dia, BlockPos portal) {
		Vitoria v = new Vitoria(jogador, nome, tique, dia, portal.immutable(), this.vitorias.size() + 1);
		this.vitorias.add(v);
		this.setDirty();
		return v;
	}

	public static VitoriasDoMundo carregar(CompoundTag tag) {
		VitoriasDoMundo m = new VitoriasDoMundo();
		ListTag lista = tag.getList("vitorias", Tag.TAG_COMPOUND);
		for (int i = 0; i < lista.size(); i++) {
			CompoundTag t = lista.getCompound(i);
			m.vitorias.add(new Vitoria(t.getUUID("jogador"), t.getString("nome"), t.getLong("tique"), t.getLong("dia"),
					BlockPos.of(t.getLong("portal")), i + 1));
		}
		return m;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag lista = new ListTag();
		for (Vitoria v : this.vitorias) {
			CompoundTag t = new CompoundTag();
			t.putUUID("jogador", v.jogador());
			t.putString("nome", v.nome());
			t.putLong("tique", v.tique());
			t.putLong("dia", v.dia());
			t.putLong("portal", v.portal().asLong());
			lista.add(t);
		}
		tag.put("vitorias", lista);
		return tag;
	}

	/** O registro do mundo (no overworld do servidor). */
	public static VitoriasDoMundo de(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(VitoriasDoMundo::carregar, VitoriasDoMundo::new, NOME);
	}
}
