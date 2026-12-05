package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O DRAGÃO DEFORMADO (as criaturas novas, 04/12/2026; o pedido do dono: "um monstro voador novo, um pouco mais raro que os ghasts", voando
 * alto sobre as cidades, mergulha para morder e arranhar e sobe de novo, SEM fogo; a especificação 08, seções 1 e 2). O molde é o
 * {@code Phantom}, sem herdar dele.
 * <p>
 * A BASE (o ramo {@code novo-base}) deu o ESQUELETO: os atributos, a fase sincronizada ({@link Fase}), a âncora no NBT ({@code AX/AY/AZ},
 * como o phantom), o Pacífico (some, como o ghast), o despawn só a mais de 128 (nunca pelo sorteio do jogo: a correção A3), o corpo que segue
 * o giro (a B6) e os sons provisórios. A FRENTE ({@code novo-dragao}) escreveu o corpo:
 * <ul>
 * <li>o voo ({@link VooDoDragao}: a conta do phantom com os nossos números; sobe 4 na parede) e o olhar vazio (o do phantom);</li>
 * <li>as 4 metas ({@link MetasDoDragao}): o alvo (o jogador em sobrevivência a até 64 no plano, perdido a 96), a estratégia (o turno de 6 a
 * 12 s; o mergulho só a céu aberto, com a linha livre e fora da luz), o mergulho (a mordida 60% ou o arranhão 40%; corta na luz ou no
 * facho) e o círculo (o raio de 18 a 36 e o sentido pelo UUID, a altura da {@link AlturaDoCeu}, a subida);</li>
 * <li>o GOLPE sincronizado (a boca abre na mordida, as garras vão à frente no arranhão) e o lugar de nascer no NBT ({@code OX/OY/OZ}: o
 * centro do círculo sem alvo);</li>
 * <li>a batida das asas no cliente (o som {@code dragao.asa} na descida da asa, pela MESMA conta do desenho: a {@link AparenciaDoDragao}).</li>
 * </ul>
 * Sem fogo e sem projétil, em lugar nenhum ([[sem-fogo-nem-lava]]). Só caça o jogador: os pesadelos e os mobs do Nether não são alvo.
 * <p>
 * ⚑ O construtor não toca em mapa estático nem em evento (o risco 11.1 da especificação).
 */
public class DragaoDeformado extends FlyingMob implements Enemy, CriaturaNova {
	/** As fases do voo (a especificação 08, 2.1). */
	public enum Fase { CIRCULO, MERGULHO, SUBIDA }

	/** O golpe do mergulho (sorteado por mergulho). */
	public enum Golpe { MORDIDA, ARRANHAO }

	private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(DragaoDeformado.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> GOLPE = SynchedEntityData.defineId(DragaoDeformado.class, EntityDataSerializers.INT);

	/** A âncora: o centro do círculo (no NBT AX/AY/AZ, como o phantom). */
	@Nullable
	protected BlockPos ancora;
	/** O lugar de nascer (no NBT OX/OY/OZ): o centro do círculo sem alvo. */
	@Nullable
	protected BlockPos origem;
	/** O ponto para onde o voo puxa agora (as metas escrevem; o {@link VooDoDragao} lê). */
	@Nullable
	Vec3 pontoDoVoo;
	/** Fugindo da luz até este tique do jogo, para este ponto (a 2.5; não se salva). */
	long fugaAte = Long.MIN_VALUE;
	@Nullable
	Vec3 pontoDaFuga;
	/** O ângulo do ponto do círculo (graus) e o tique da próxima âncora. */
	float anguloDoCirculo;
	int proximaAncora;

	// as contagens (só para os GameTests e o /dd novas estado; não se salvam)
	public int mergulhos;
	public int golpes;
	public int cortesPelaLuz;
	@Nullable
	public ContaDoMergulho.Fim ultimoFim;
	/** Só para os GameTests: o golpe de todo mergulho (null: o sorteio de 60% / 40%). Não se salva. */
	@Nullable
	public Golpe golpeForcado;

	public DragaoDeformado(EntityType<? extends DragaoDeformado> tipo, Level level) {
		super(tipo, level);
		this.xpReward = DRAGAO_XP;
		this.moveControl = new VooDoDragao(this);
		this.lookControl = new OlharVazio(this);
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
		this.entityData.define(GOLPE, Golpe.MORDIDA.ordinal());
	}

	@Override
	protected void registerGoals() {
		MetasDoDragao.registrar(this);
	}

	/** As metas do movimento (o {@code goalSelector} é protegido no {@code Mob}). */
	GoalSelector metas() {
		return this.goalSelector;
	}

	/** As metas do alvo. */
	GoalSelector metasDoAlvo() {
		return this.targetSelector;
	}

	public Fase fase() {
		int i = this.entityData.get(FASE);
		return i >= 0 && i < Fase.values().length ? Fase.values()[i] : Fase.CIRCULO;
	}

	public void setFase(Fase f) {
		this.entityData.set(FASE, f.ordinal());
	}

	public Golpe golpe() {
		int i = this.entityData.get(GOLPE);
		return i >= 0 && i < Golpe.values().length ? Golpe.values()[i] : Golpe.MORDIDA;
	}

	void setGolpe(Golpe g) {
		this.entityData.set(GOLPE, g.ordinal());
	}

	@Nullable
	public BlockPos ancora() {
		return this.ancora;
	}

	public void setAncora(@Nullable BlockPos p) {
		this.ancora = p;
	}

	@Nullable
	public BlockPos origem() {
		return this.origem;
	}

	@Nullable
	public Vec3 pontoDoVoo() {
		return this.pontoDoVoo;
	}

	/** O ponto da fuga da luz (null antes do 1º corte). */
	@Nullable
	public Vec3 pontoDaFuga() {
		return this.pontoDaFuga;
	}

	/** O tique do jogo em que a fuga da luz acaba. */
	public long fimDaFuga() {
		return this.fugaAte;
	}

	public boolean fugindoDaLuz() {
		return this.level().getGameTime() < this.fugaAte;
	}

	// ---------------------------------------------------------------- os números do indivíduo (pelo UUID; os sais na AparenciaDoDragao)

	/** O raio do círculo, de 18 a 36. */
	public double raio() {
		return VariacaoDoNether.faixa(this.getUUID(), AparenciaDoDragao.SAL_RAIO, (float) ParametrosDoDragao.RAIO_MIN,
				(float) ParametrosDoDragao.RAIO_MAX);
	}

	/** O sentido do círculo: +1 ou −1. */
	public float sentido() {
		return VariacaoDoNether.chance(this.getUUID(), AparenciaDoDragao.SAL_SENTIDO, 0.5) ? 1.0F : -1.0F;
	}

	/** Acima do telhado mais alto, de 20 a 32. */
	public int sobreOTelhado() {
		return ParametrosDoDragao.SOBRE_O_TELHADO_MIN + VariacaoDoNether.indice(this.getUUID(), AparenciaDoDragao.SAL_SOBRE,
				ParametrosDoDragao.SOBRE_O_TELHADO_MAX - ParametrosDoDragao.SOBRE_O_TELHADO_MIN + 1);
	}

	// ---------------------------------------------------------------- o golpe

	/** A mordida (6) ou o arranhão (4), pelo {@code doHurtTarget} com o dano do golpe. */
	boolean golpear(Entity alvo) {
		AttributeInstance dano = this.getAttribute(Attributes.ATTACK_DAMAGE);
		double antes = dano.getBaseValue();
		dano.setBaseValue(this.golpe() == Golpe.MORDIDA ? DRAGAO_MORDIDA : DRAGAO_ARRANHAO);
		boolean ok;
		try {
			ok = this.doHurtTarget(alvo);
		} finally {
			dano.setBaseValue(antes);
		}
		if (ok) {
			this.golpes++;
			if (!this.isSilent()) {
				this.playSound(SonsDasNovas.som("dragao.mordida"), 1.6F, 0.85F + this.random.nextFloat() * 0.2F);
			}
		}
		return ok;
	}

	// ---------------------------------------------------------------- o tique

	@Override
	protected void customServerAiStep() {
		if (this.origem == null) {
			this.origem = this.blockPosition();
		}
		super.customServerAiStep();
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide && !this.isSilent()) {
			// a batida das asas: o som na descida da asa, pela mesma conta do desenho
			AparenciaDoDragao a = AparenciaDoDragao.de(this.getUUID());
			if (a.desceAAsa(this.tickCount, this.fase())) {
				this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SonsDasNovas.som("dragao.asa"), this.getSoundSource(),
						1.2F + this.random.nextFloat() * 0.2F, 0.75F + this.random.nextFloat() * 0.1F, false);
			}
		}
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
		if (this.origem != null) {
			tag.putInt("OX", this.origem.getX());
			tag.putInt("OY", this.origem.getY());
			tag.putInt("OZ", this.origem.getZ());
		}
		tag.putString("Fase", this.fase().name());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("AX")) {
			this.ancora = new BlockPos(tag.getInt("AX"), tag.getInt("AY"), tag.getInt("AZ"));
		}
		if (tag.contains("OX")) {
			this.origem = new BlockPos(tag.getInt("OX"), tag.getInt("OY"), tag.getInt("OZ"));
		}
		for (Fase f : Fase.values()) {
			if (f.name().equals(tag.getString("Fase"))) {
				// o mergulho não sobrevive ao salvar (o alvo não se salva): vira SUBIDA (a subida leva à âncora e volta ao círculo)
				this.setFase(f == Fase.MERGULHO ? Fase.SUBIDA : f);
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

	// ---------------------------------------------------------------- o corpo (o molde do PhantomBodyRotationControl, a B6) e o olhar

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

	/** O olhar vazio (o {@code PhantomLookControl}): quem gira é o voo. */
	static final class OlharVazio extends LookControl {
		OlharVazio(Mob mob) {
			super(mob);
		}

		@Override
		public void tick() {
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

	@Override
	protected float getSoundVolume() {
		return 2.0F;
	}

	// ---------------------------------------------------------------- os comandos de teste

	@Override
	public String estadoDoComando() {
		return this.fase().name() + (this.fugindoDaLuz() ? "+FUGA_DA_LUZ" : "");
	}

	@Nullable
	@Override
	public BlockPos casa() {
		return this.ancora;
	}
}
