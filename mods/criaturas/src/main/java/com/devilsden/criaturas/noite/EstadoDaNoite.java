package com.devilsden.criaturas.noite;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Marcas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.Nullable;

/**
 * O ESTADO DA NOITE, salvo com o mundo ({@code data/devilsden_noite.dat}; o molde do {@code EstadoDoClima} da Atmosfera): a criatura da
 * noite de cada jogador. Ela mesma NUNCA vai para o disco (o {@code disableSaving()}): o que dura entre um carregar e outro mora aqui (o
 * plano da Alpha, 2.1 "A entidade" [crit-tec A1]).
 * <ul>
 * <li><b>O registro</b> (salvo), por jogador: a noite (o dia do relógio), a semente, as marcas, a volta mudada, o último alvo e o atordoado.
 * Se o jogador volta de noite (o chunk dela descarregou, ele foi longe e voltou), o diretor a RECRIA com a mesma semente: "a mesma criatura
 * na mesma noite". Noite nova, semente nova.</li>
 * <li><b>As ativas</b> (NÃO salvas): o jogador → o UUID da criatura viva dele. Ao carregar o mundo, a lista zera (as criaturas não voltaram
 * do disco).</li>
 * </ul>
 * O esqueleto é da V0; a V5 (a família V-d) o completa (o orçamento, a contagem das noites, a memória da V2).
 */
public class EstadoDaNoite extends SavedData {
	static final String NOME = "devilsden_noite";

	/** O que se guarda de cada jogador. */
	public static final class Registro {
		public long noite;
		public long semente;
		public byte marcas;
		public CompoundTag volta = Marcas.voltaVazia();
		@Nullable
		public BlockPos ultimoAlvo;
		/** Os tiques de atordoado que faltavam quando ela saiu do mundo (0: não estava). */
		public int atordoado;
		/** Quantas vezes ela foi posta nesta noite (a 1ª e as recriadas). */
		public int vezes;
	}

	private final Map<UUID, Registro> registros = new HashMap<>();
	private final Map<UUID, UUID> ativas = new HashMap<>();

	public static EstadoDaNoite de(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(EstadoDaNoite::carregar, EstadoDaNoite::new, NOME);
	}

	private static EstadoDaNoite carregar(CompoundTag dados) {
		EstadoDaNoite estado = new EstadoDaNoite();
		ListTag lista = dados.getList("jogadores", Tag.TAG_COMPOUND);
		for (int i = 0; i < lista.size(); i++) {
			CompoundTag t = lista.getCompound(i);
			if (!t.hasUUID("jogador")) {
				continue;
			}
			Registro r = new Registro();
			r.noite = t.getLong("noite");
			r.semente = t.getLong("semente");
			r.marcas = t.getByte("marcas");
			r.volta = t.contains("volta", Tag.TAG_COMPOUND) ? t.getCompound("volta") : Marcas.voltaVazia();
			r.ultimoAlvo = t.contains("ultimo_alvo", Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(t.getCompound("ultimo_alvo")) : null;
			r.atordoado = t.getInt("atordoado");
			r.vezes = t.getInt("vezes");
			estado.registros.put(t.getUUID("jogador"), r);
		}
		return estado;
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		ListTag lista = new ListTag();
		for (Map.Entry<UUID, Registro> e : this.registros.entrySet()) {
			Registro r = e.getValue();
			CompoundTag t = new CompoundTag();
			t.putUUID("jogador", e.getKey());
			t.putLong("noite", r.noite);
			t.putLong("semente", r.semente);
			t.putByte("marcas", r.marcas);
			t.put("volta", r.volta.copy());
			if (r.ultimoAlvo != null) {
				t.put("ultimo_alvo", NbtUtils.writeBlockPos(r.ultimoAlvo));
			}
			t.putInt("atordoado", r.atordoado);
			t.putInt("vezes", r.vezes);
			lista.add(t);
		}
		dados.put("jogadores", lista);
		return dados;
	}

	/** O registro do jogador nesta noite: o da mesma noite fica; noite nova, um registro novo com a semente nova. */
	public Registro registroDaNoite(UUID jogador, long noite, LongSupplier sementeNova) {
		Registro r = this.registros.get(jogador);
		if (r == null || r.noite != noite) {
			r = new Registro();
			r.noite = noite;
			r.semente = sementeNova.getAsLong();
			this.registros.put(jogador, r);
			this.setDirty();
		}
		return r;
	}

	@Nullable
	public Registro registro(UUID jogador) {
		return this.registros.get(jogador);
	}

	public boolean temAtiva(UUID jogador) {
		return this.ativas.containsKey(jogador);
	}

	public void ativar(UUID jogador, UUID criatura) {
		this.ativas.put(jogador, criatura);
		Registro r = this.registros.get(jogador);
		if (r != null) {
			r.vezes++;
			this.setDirty();
		}
	}

	/** O jogador → a criatura viva dele (só leitura). */
	public Map<UUID, UUID> ativas() {
		return Collections.unmodifiableMap(this.ativas);
	}

	/** A criatura ativa do jogador, se ainda está no mundo. */
	@Nullable
	public CriaturaDoVirus ativa(ServerLevel level, UUID jogador) {
		UUID id = this.ativas.get(jogador);
		Entity e = id == null ? null : level.getEntity(id);
		return e instanceof CriaturaDoVirus c && !c.isRemoved() ? c : null;
	}

	/**
	 * A cada segundo: a criatura que saiu do mundo (o chunk descarregou, o enterrar acabou, o /kill) sai da lista; a viva passa ao registro o
	 * que muda nela (as marcas, a volta, o último alvo, o atordoado).
	 */
	public void atualizar(ServerLevel level) {
		Iterator<Map.Entry<UUID, UUID>> it = this.ativas.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, UUID> e = it.next();
			Entity entidade = level.getEntity(e.getValue());
			if (!(entidade instanceof CriaturaDoVirus c) || c.isRemoved()) {
				it.remove();
				continue;
			}
			Registro r = this.registros.get(e.getKey());
			if (r == null) {
				continue;
			}
			r.marcas = c.marcas();
			r.volta = c.volta();
			LivingEntity alvo = c.getTarget();
			if (alvo != null) {
				r.ultimoAlvo = alvo.blockPosition();
			}
			r.atordoado = c.fase() == Fase.ATORDOADA ? c.tiquesDaFase() : 0;
			this.setDirty();
		}
	}

	/** Esquece as ativas (depois de recolher todas). */
	public void soltarTodas() {
		this.ativas.clear();
	}
}
