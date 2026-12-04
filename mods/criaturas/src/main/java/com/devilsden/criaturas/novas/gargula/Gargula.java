package com.devilsden.criaturas.novas.gargula;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.criaturas.novas.comum.PedraDaEstatua;
import com.devilsden.criaturas.novas.comum.SonsDasNovas;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * A GÁRGULA (as criaturas novas, 04/12/2026; o pedido do dono: de dia, parada como estátua de pedra no alto dos prédios, parecendo decoração;
 * à noite acorda, desce planando e ataca; ao amanhecer volta ao poleiro e petrifica; a especificação 08, seções 1 e 3).
 * <p>
 * A BASE (o ramo {@code novo-base}) é o ESQUELETO: os atributos (com o {@code FLYING_SPEED}, que o {@code FlyingMoveControl} lê), o estado
 * sincronizado ({@link Estado}), o poleiro e o giro no NBT (a própria posição no 1º tique do servidor, quando o NBT não os tem: a geração não
 * usa o {@code finalizeSpawn}), a persistência, o Pacífico (fica de pedra), a pedra (sem IA pelo {@code isImmobile}, imune, sólida ao toque,
 * sem empurrão, o giro preso, sem dano de queda e sem impedir o sono; as correções B4 e B5), o desenho fixo de 128 blocos e as metas pelo
 * {@link MetasDaGargula} (vazias). O ACORDAR, o planar, o golpe, a volta e o petrificar pelo relógio ({@code EstadoDaEstatua}) são da frente
 * da gárgula ({@code novo-gargula}).
 * <p>
 * ⚑ O construtor e o salvar rodam na thread da geração (a estátua posta pelo {@code EstatuasNoChunk}): nada de mapa estático nem de evento
 * aqui (o risco 11.1).
 */
public class Gargula extends Monster implements CriaturaNova {
	/** Os estados (a especificação 08, 3.1). */
	public enum Estado {
		PEDRA, ACORDANDO, ACORDADA, VOLTANDO, PETRIFICANDO;

		/** Sem IA (a pedra e as duas transições). */
		public boolean imovel() {
			return this == PEDRA || this == ACORDANDO || this == PETRIFICANDO;
		}
	}

	private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(Gargula.class, EntityDataSerializers.INT);

	/** O poleiro de origem (null até o 1º tique do servidor) e o giro da estátua nele. */
	@Nullable
	protected BlockPos poleiro;
	protected float giroDoPoleiro;
	/** Os tiques no estado de agora (as transições de 30 tiques; não vai ao NBT). */
	protected int tiquesNoEstado;

	public Gargula(EntityType<? extends Gargula> tipo, Level level) {
		super(tipo, level);
		this.xpReward = GARGULA_XP;
		this.moveControl = new FlyingMoveControl(this, 20, false);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder criarAtributos() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, GARGULA_VIDA)
				.add(Attributes.ARMOR, GARGULA_ARMADURA)
				.add(Attributes.ATTACK_DAMAGE, GARGULA_DANO)
				.add(Attributes.MOVEMENT_SPEED, GARGULA_VELOCIDADE)
				.add(Attributes.FLYING_SPEED, GARGULA_VOO)
				.add(Attributes.FOLLOW_RANGE, GARGULA_SEGUIR)
				.add(Attributes.KNOCKBACK_RESISTANCE, GARGULA_RECUO);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanPassDoors(true);
		return nav;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(ESTADO, Estado.PEDRA.ordinal());
	}

	@Override
	protected void registerGoals() {
		MetasDaGargula.registrar(this);
	}

	public Estado estado() {
		int i = this.entityData.get(ESTADO);
		return i >= 0 && i < Estado.values().length ? Estado.values()[i] : Estado.PEDRA;
	}

	/** Troca o estado; na entrada da pedra (e do petrificar) a gravidade volta e o caminho para (a correção B4: nada flutuando). */
	public void setEstado(Estado e) {
		if (e != this.estado()) {
			this.tiquesNoEstado = 0;
		}
		this.entityData.set(ESTADO, e.ordinal());
		if (e == Estado.PEDRA || e == Estado.PETRIFICANDO) {
			this.setNoGravity(false);
			this.getNavigation().stop();
			this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
		}
	}

	public boolean dePedra() {
		return this.estado() == Estado.PEDRA;
	}

	@Nullable
	public BlockPos poleiro() {
		return this.poleiro;
	}

	public float giroDoPoleiro() {
		return this.giroDoPoleiro;
	}

	public int tiquesNoEstado() {
		return this.tiquesNoEstado;
	}

	@Override
	public void tick() {
		if (!this.level().isClientSide && this.poleiro == null) {
			// a estátua da geração (e o /summon): o poleiro é onde ela está no 1º tique
			this.poleiro = this.blockPosition();
			this.giroDoPoleiro = this.getYRot();
		}
		this.tiquesNoEstado++;
		super.tick();
		if (this.estado().imovel()) {
			// o giro preso no da estátua (a B4: o controle do corpo roda no tick, fora do isImmobile)
			float g = this.getYRot();
			this.setYBodyRot(g);
			this.setYHeadRot(g);
			this.yBodyRotO = g;
			this.yHeadRotO = g;
		}
	}

	// ---------------------------------------------------------------- a pedra

	@Override
	protected boolean isImmobile() {
		return this.estado().imovel() || super.isImmobile();
	}

	@Override
	public boolean isInvulnerableTo(DamageSource fonte) {
		return this.dePedra() && PedraDaEstatua.imune(fonte) || super.isInvulnerableTo(fonte);
	}

	@Override
	public boolean hurt(DamageSource fonte, float dano) {
		if (this.dePedra() && PedraDaEstatua.imune(fonte)) {
			PedraDaEstatua.faisca(this, fonte, SonsDasNovas.som("gargula.dor"));
			return false;
		}
		return super.hurt(fonte, dano);
	}

	@Override
	public boolean canBeCollidedWith() {
		return this.estado().imovel();
	}

	@Override
	public boolean isPushable() {
		return !this.estado().imovel() && super.isPushable();
	}

	@Override
	public void push(Entity outra) {
		if (!this.estado().imovel()) {
			super.push(outra);
		}
	}

	@Override
	public boolean isPreventingPlayerRest(Player jogador) {
		return !this.estado().imovel() && super.isPreventingPlayerRest(jogador);
	}

	@Override
	public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
		return false;
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double d2) {
		return false;
	}

	/** O desenho fixo de 128 blocos: a estátua parece decoração e não surge do nada. */
	@Override
	public boolean shouldRenderAtSqrDistance(double d2) {
		return d2 < DESENHO_FIXO * DESENHO_FIXO;
	}

	// ---------------------------------------------------------------- o salvar

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putString("Estado", this.estado().name());
		if (this.poleiro != null) {
			tag.putInt("PX", this.poleiro.getX());
			tag.putInt("PY", this.poleiro.getY());
			tag.putInt("PZ", this.poleiro.getZ());
			tag.putFloat("GiroDoPoleiro", this.giroDoPoleiro);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		for (Estado e : Estado.values()) {
			if (e.name().equals(tag.getString("Estado"))) {
				this.entityData.set(ESTADO, e.ordinal());
			}
		}
		if (tag.contains("PX")) {
			this.poleiro = new BlockPos(tag.getInt("PX"), tag.getInt("PY"), tag.getInt("PZ"));
			this.giroDoPoleiro = tag.getFloat("GiroDoPoleiro");
		}
	}

	// ---------------------------------------------------------------- os sons (os provisórios)

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return SonsDasNovas.som("gargula.dor");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SonsDasNovas.som("gargula.morte");
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloco) {
		if (!this.estado().imovel()) {
			super.playStepSound(pos, bloco);
		}
	}

	// ---------------------------------------------------------------- os comandos de teste

	@Override
	public String estadoDoComando() {
		return this.estado().name();
	}

	@Nullable
	@Override
	public BlockPos casa() {
		return this.poleiro;
	}

	@Override
	public void forcarAcordada(boolean acordada) {
		this.setEstado(acordada ? Estado.ACORDADA : Estado.PEDRA);
	}
}
