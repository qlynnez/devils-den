package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.criaturas.novas.comum.SonsDasNovas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * O DRAGÃO DEFORMADO (as criaturas novas, 04/12/2026; o pedido do dono: "um monstro voador novo, um pouco mais raro que os ghasts", voando
 * alto sobre as cidades, mergulha para morder e arranhar e sobe de novo, SEM fogo; a especificação 08, seções 1 e 2). O molde é o
 * {@code Phantom}, sem herdar dele.
 * <p>
 * A BASE (o ramo {@code novo-base}) é o ESQUELETO: os atributos, a fase sincronizada ({@link Fase}), a âncora no NBT ({@code AX/AY/AZ}, como o
 * phantom), o Pacífico (some, como o ghast), o despawn só a mais de 128 (nunca pelo sorteio do jogo: a correção A3), o corpo que segue o giro
 * (o molde do {@code PhantomBodyRotationControl}: a correção B6), os sons provisórios e as metas pelo {@link MetasDoDragao} (vazias). A frente
 * do dragão ({@code novo-dragao}) escreve o corpo: o voo, o círculo, a altura, o mergulho, a mordida, o arranhão, a subida e a luz.
 * <p>
 * ⚑ O construtor não toca em mapa estático nem em evento (o risco 11.1 da especificação).
 */
public class DragaoDeformado extends FlyingMob implements Enemy, CriaturaNova {
	/** As fases do voo (a especificação 08, 2.1). */
	public enum Fase { CIRCULO, MERGULHO, SUBIDA }

	private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(DragaoDeformado.class, EntityDataSerializers.INT);

	/** A âncora: o centro do círculo (no NBT AX/AY/AZ, como o phantom). */
	@Nullable
	protected BlockPos ancora;

	public DragaoDeformado(EntityType<? extends DragaoDeformado> tipo, Level level) {
		super(tipo, level);
		this.xpReward = DRAGAO_XP;
	}

	public static AttributeSupplier.Builder criarAtributos() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, DRAGAO_VIDA)
				.add(Attributes.ARMOR, DRAGAO_ARMADURA)
				.add(Attributes.ATTACK_DAMAGE, DRAGAO_MORDIDA)
				.add(Attributes.FOLLOW_RANGE, DRAGAO_SEGUIR)
				.add(Attributes.KNOCKBACK_RESISTANCE, DRAGAO_RECUO);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(FASE, Fase.CIRCULO.ordinal());
	}

	@Override
	protected void registerGoals() {
		MetasDoDragao.registrar(this);
	}

	public Fase fase() {
		int i = this.entityData.get(FASE);
		return i >= 0 && i < Fase.values().length ? Fase.values()[i] : Fase.CIRCULO;
	}

	public void setFase(Fase f) {
		this.entityData.set(FASE, f.ordinal());
	}

	@Nullable
	public BlockPos ancora() {
		return this.ancora;
	}

	public void setAncora(@Nullable BlockPos p) {
		this.ancora = p;
	}

	// ---------------------------------------------------------------- o salvar

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (this.ancora != null) {
			tag.putInt("AX", this.ancora.getX());
			tag.putInt("AY", this.ancora.getY());
			tag.putInt("AZ", this.ancora.getZ());
		}
		tag.putString("Fase", this.fase().name());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("AX")) {
			this.ancora = new BlockPos(tag.getInt("AX"), tag.getInt("AY"), tag.getInt("AZ"));
		}
		for (Fase f : Fase.values()) {
			if (f.name().equals(tag.getString("Fase"))) {
				this.setFase(f);
			}
		}
	}

	// ---------------------------------------------------------------- o despawn (some como o ghast, só a mais de 128)

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return true;
	}

	/** Só a mais de 128 em 3D (o {@code d2} é a distância ao quadrado): o sorteio de 1 em 800 a mais de 32 nunca o tira à vista (a A3). */
	@Override
	public boolean removeWhenFarAway(double d2) {
		return d2 > DRAGAO_SOME_ALEM * DRAGAO_SOME_ALEM;
	}

	// ---------------------------------------------------------------- o corpo (o molde do PhantomBodyRotationControl, a B6)

	@Override
	protected BodyRotationControl createBodyControl() {
		return new CorpoQueSegueOGiro(this);
	}

	/** O corpo segue o giro do voo: a cabeça não fica torta. */
	static final class CorpoQueSegueOGiro extends BodyRotationControl {
		private final Mob mob;

		CorpoQueSegueOGiro(Mob mob) {
			super(mob);
			this.mob = mob;
		}

		@Override
		public void clientTick() {
			this.mob.yHeadRot = this.mob.yBodyRot;
			this.mob.yBodyRot = this.mob.getYRot();
		}
	}

	// ---------------------------------------------------------------- os sons (os provisórios: o SonsDasNovas)

	@Override
	public SoundSource getSoundSource() {
		return SoundSource.HOSTILE;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SonsDasNovas.som("dragao.ambiente");
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return SonsDasNovas.som("dragao.dor");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SonsDasNovas.som("dragao.morte");
	}

	// ---------------------------------------------------------------- os comandos de teste

	@Override
	public String estadoDoComando() {
		return this.fase().name();
	}

	@Nullable
	@Override
	public BlockPos casa() {
		return this.ancora;
	}
}
