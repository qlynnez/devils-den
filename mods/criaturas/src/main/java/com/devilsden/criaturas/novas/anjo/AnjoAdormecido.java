package com.devilsden.criaturas.novas.anjo;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.criaturas.novas.comum.EstadoDaEstatua;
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
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * O ANJO ADORMECIDO (as criaturas novas, 04/12/2026; o pedido do dono: estátuas de anjo nas praças e igrejas; de dia nunca se mexem; à noite
 * andam SÓ quando nenhum jogador está olhando, e congelam na hora em que alguém olha; ao chegar perto atacam; a luz não os afasta; design
 * original, sem nome, fala ou visual de obra existente; a especificação 08, seções 1 e 4).
 * <p>
 * A BASE (o ramo {@code novo-base}) é o ESQUELETO: os atributos, o estado sincronizado ({@link Estado}) e o {@code CONGELADO} sincronizado (o
 * booleano que o cliente lê para prender a pose), a origem no NBT (a própria posição no 1º tique do servidor), a persistência, o Pacífico, a
 * pedra (sem IA pelo {@code isImmobile} no dormente e no congelado; imune, sólida e sem empurrão no dormente; o giro preso), a regra A6 da
 * crítica (fora da janela da noite, o anjo ainda acordado conta como dormente para o dano, a IA e o sono: {@link #comoPedra}), o desenho
 * fixo de 128 blocos e as metas pelo {@link MetasDoAnjo} (vazias). O olhar ({@code OlharSobreOAnjo}), o andar, o golpe e as trocas de pose
 * são da frente do anjo ({@code novo-anjo}). O rastreio manda a posição a cada tique (a correção A5: o {@code trackedUpdateRate(1)}).
 * <p>
 * ⚑ O construtor e o salvar rodam na thread da geração: nada de mapa estático nem de evento aqui (o risco 11.1).
 */
public class AnjoAdormecido extends Monster implements CriaturaNova {
	/** Os estados (a especificação 08, 4.1). */
	public enum Estado { DORMENTE, ACORDADO }

	private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(AnjoAdormecido.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> CONGELADO = SynchedEntityData.defineId(AnjoAdormecido.class,
			EntityDataSerializers.BOOLEAN);

	/** A origem (null até o 1º tique do servidor) e o giro da estátua nela. */
	@Nullable
	protected BlockPos origem;
	protected float giroDaOrigem;
	/** O giro preso no congelar (o corpo, a cabeça); null fora dele. */
	@Nullable
	private float[] giroPreso;
	/** O tique do último olhar (a memória de 6 tiques); o da última conta da troca de pose (no máximo 1 a cada 10 tiques, a A6). */
	private long ultimoOlhado = Long.MIN_VALUE / 2;
	private long ultimaTroca = Long.MIN_VALUE / 2;
	/** Só as fotos ({@code /dd novas acordar|petrificar}): o estado forçado segura as trocas pela hora; null no jogo de verdade. */
	@Nullable
	private Boolean forcado;

	public AnjoAdormecido(EntityType<? extends AnjoAdormecido> tipo, Level level) {
		super(tipo, level);
		this.xpReward = ANJO_XP;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder criarAtributos() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, ANJO_VIDA)
				.add(Attributes.ARMOR, ANJO_ARMADURA)
				.add(Attributes.ATTACK_DAMAGE, ANJO_DANO)
				.add(Attributes.MOVEMENT_SPEED, ANJO_VELOCIDADE)
				.add(Attributes.FOLLOW_RANGE, ANJO_SEGUIR)
				.add(Attributes.KNOCKBACK_RESISTANCE, ANJO_RECUO);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(ESTADO, Estado.DORMENTE.ordinal());
		this.entityData.define(CONGELADO, false);
	}

	@Override
	protected void registerGoals() {
		MetasDoAnjo.registrar(this);
	}

	public Estado estado() {
		int i = this.entityData.get(ESTADO);
		return i >= 0 && i < Estado.values().length ? Estado.values()[i] : Estado.DORMENTE;
	}

	public void setEstado(Estado e) {
		this.entityData.set(ESTADO, e.ordinal());
		if (e == Estado.DORMENTE) {
			this.getNavigation().stop();
			this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
		}
	}

	@Override
	public boolean congelado() {
		return this.entityData.get(CONGELADO);
	}

	public void setCongelado(boolean c) {
		this.entityData.set(CONGELADO, c);
	}

	@Nullable
	public BlockPos origem() {
		return this.origem;
	}

	public float giroDaOrigem() {
		return this.giroDaOrigem;
	}

	/**
	 * O anjo conta como pedra (o dano, a IA, o empurrão, o sono)? O DORMENTE; e, no servidor, o ainda ACORDADO fora da janela da noite (a A6:
	 * só a pose do cliente espera ninguém olhar para trocar, e ele não apanha nem anda de dia).
	 */
	public boolean comoPedra() {
		return this.estado() == Estado.DORMENTE || !this.level().isClientSide && !EstadoDaEstatua.acordada(this);
	}

	GoalSelector goalSelector() {
		return this.goalSelector;
	}

	@Override
	public void tick() {
		if (!this.level().isClientSide) {
			if (this.origem == null) {
				this.origem = this.blockPosition();
				this.giroDaOrigem = this.getYRot();
			}
			this.passoDoServidor();
		}
		boolean pedra = this.comoPedra();
		boolean preso = !pedra && this.congelado();
		if (preso && this.giroPreso == null) {
			this.giroPreso = new float[] {this.yBodyRot, this.yHeadRot};
		} else if (!preso) {
			this.giroPreso = null;
		}
		super.tick();
		if (pedra) {
			// o giro preso no da estátua (a B4)
			float g = this.getYRot();
			this.setYBodyRot(g);
			this.setYHeadRot(g);
			this.yBodyRotO = g;
			this.yHeadRotO = g;
		} else if (this.giroPreso != null) {
			this.setYBodyRot(this.giroPreso[0]);
			this.setYHeadRot(this.giroPreso[1]);
			this.yBodyRotO = this.giroPreso[0];
			this.yHeadRotO = this.giroPreso[1];
		}
	}

	/**
	 * O TIQUE DO SERVIDOR (a frente do anjo; a especificação 08, 4.2 a 4.4), antes do {@code super.tick()} (o {@code aiStep} deste tique já
	 * vê o congelado):
	 * <ol>
	 * <li>a troca de pose pela hora (dormente ↔ acordado, o mesmo relógio da gárgula): conferida no máximo 1 vez a cada 10 tiques, até
	 * acontecer, e SÓ num tique em que ninguém olha. O anjo nunca muda de pose na frente de ninguém; fora da janela, o ainda acordado
	 * conta como pedra (o {@link #comoPedra}, a A6);</li>
	 * <li>o alvo, a cada 20 tiques (fora das metas: o congelado fica sem IA);</li>
	 * <li>o olhar: acordado, com alvo ou com alguém a até 16 (os braços do cliente), a conta do {@link OlharSobreOAnjo} a cada tique; olhado
	 * ou com a memória de 6 tiques, CONGELADO; no tique em que congela, a navegação para e o andar zera.</li>
	 * </ol>
	 */
	private void passoDoServidor() {
		long t = this.level().getGameTime();
		boolean hora = EstadoDaEstatua.acordada(this);
		boolean acordado = this.estado() == Estado.ACORDADO;
		if (this.forcado == null && hora != acordado && t - this.ultimaTroca >= ParametrosDoAnjo.TROCA_A_CADA) {
			this.ultimaTroca = t;
			if (!OlharSobreOAnjo.olhado(this)) {
				this.setEstado(hora ? Estado.ACORDADO : Estado.DORMENTE);
				acordado = hora;
			}
		}
		if (!acordado || this.comoPedra()) {
			this.setTarget(null);
			// o acordado fora da janela (esperando ninguém olhar para voltar ao sono) fica com a pose presa no cliente
			this.setCongelado(acordado);
			return;
		}
		if ((t + (this.getId() & 15)) % ParametrosDoAnjo.ALVO_A_CADA == 0 || this.getTarget() != null && !this.getTarget().isAlive()) {
			MetasDoAnjo.reverAlvo(this);
		}
		boolean contar = this.getTarget() != null || OlharSobreOAnjo.alguemPerto(this, ParametrosDoAnjo.BRACOS_LONGE);
		boolean congelado = false;
		if (contar) {
			long t0 = System.nanoTime();
			if (OlharSobreOAnjo.olhado(this)) {
				this.ultimoOlhado = t;
			}
			OrcamentoDoOlhar.somar(t, System.nanoTime() - t0);
			congelado = OlharSobreOAnjo.congelado(t, this.ultimoOlhado);
		}
		if (congelado && !this.congelado()) {
			this.getNavigation().stop();
			this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
			this.xxa = 0.0F;
			this.zza = 0.0F;
			this.setSpeed(0.0F);
		}
		this.setCongelado(congelado);
	}

	// ---------------------------------------------------------------- a pedra e o congelado

	@Override
	protected boolean isImmobile() {
		return this.comoPedra() || this.congelado() || super.isImmobile();
	}

	@Override
	public boolean isInvulnerableTo(DamageSource fonte) {
		return this.comoPedra() && PedraDaEstatua.imune(fonte) || super.isInvulnerableTo(fonte);
	}

	@Override
	public boolean hurt(DamageSource fonte, float dano) {
		if (this.comoPedra() && PedraDaEstatua.imune(fonte)) {
			PedraDaEstatua.faisca(this, fonte, SonsDasNovas.som("anjo.dor"));
			return false;
		}
		return super.hurt(fonte, dano);
	}

	@Override
	public boolean canBeCollidedWith() {
		return this.estado() == Estado.DORMENTE;
	}

	@Override
	public boolean isPushable() {
		return !this.comoPedra() && !this.congelado() && super.isPushable();
	}

	@Override
	public void push(Entity outra) {
		if (!this.comoPedra() && !this.congelado()) {
			super.push(outra);
		}
	}

	@Override
	public boolean isPreventingPlayerRest(Player jogador) {
		return !this.comoPedra() && super.isPreventingPlayerRest(jogador);
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double d2) {
		return false;
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double d2) {
		return d2 < DESENHO_FIXO * DESENHO_FIXO;
	}

	// ---------------------------------------------------------------- o salvar

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putString("Estado", this.estado().name());
		if (this.origem != null) {
			tag.putInt("OX", this.origem.getX());
			tag.putInt("OY", this.origem.getY());
			tag.putInt("OZ", this.origem.getZ());
			tag.putFloat("GiroDaOrigem", this.giroDaOrigem);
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
		if (tag.contains("OX")) {
			this.origem = new BlockPos(tag.getInt("OX"), tag.getInt("OY"), tag.getInt("OZ"));
			this.giroDaOrigem = tag.getFloat("GiroDaOrigem");
		}
	}

	// ---------------------------------------------------------------- os sons (os provisórios; o anjo não tem voz)

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return SonsDasNovas.som("anjo.dor");
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SonsDasNovas.som("anjo.morte");
	}

	/** O passo de pedra (o provisório), só andando: o anjo olhado está congelado e não anda (o jogador só o ouve de costas). */
	@Override
	protected void playStepSound(BlockPos pos, BlockState bloco) {
		if (!this.congelado() && !this.comoPedra()) {
			this.playSound(SonsDasNovas.som("anjo.passo"), 0.6F, 0.7F + this.getRandom().nextFloat() * 0.15F);
		}
	}

	@Override
	protected float nextStep() {
		return this.moveDist + (float) ParametrosDoAnjo.PASSO_A_CADA;
	}

	// ---------------------------------------------------------------- os comandos de teste

	@Override
	public String estadoDoComando() {
		return this.estado().name() + (this.congelado() ? "/CONGELADO" : "");
	}

	@Nullable
	@Override
	public BlockPos casa() {
		return this.origem;
	}

	@Override
	public void forcarAcordada(boolean acordada) {
		this.forcado = acordada;
		this.setEstado(acordada ? Estado.ACORDADO : Estado.DORMENTE);
	}
}
