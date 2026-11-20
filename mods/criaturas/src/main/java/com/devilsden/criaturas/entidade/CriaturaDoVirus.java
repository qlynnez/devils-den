package com.devilsden.criaturas.entidade;

import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.caca.MetasDaCaca;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.criaturas.som.SonsDaCriatura;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;

/**
 * A CRIATURA DO VÍRUS NOTURNO (a Alpha jogável, 19/11/2026; o pedido do dono, {@code docs/design/03-alpha-jogavel.md:34-42}; o plano da
 * Alpha, 2.1 "A entidade"): "aparece apenas à noite", "não pode ser facilmente eliminada [...] só deixá-la meio atordoada ali por algum
 * tempo, mas depois, logo em seguida, ela volta a te perseguir".
 * <p>
 * O TRONCO da V0 (a família V-e; a V4 a herda no pacote 1):
 * <ul>
 * <li><b>Nunca vai para o disco</b> (o {@code disableSaving()}): o tipo não serializa, e o chunk que descarrega não a grava. A "mesma
 * criatura na mesma noite" mora no {@code EstadoDaNoite} do diretor, que a recria.</li>
 * <li><b>O genoma depois do construtor:</b> o {@code Mob} cria a navegação e as metas no construtor ({@code Mob.java:119-134}), antes de
 * qualquer semente. A semente é escrita ANTES do {@code addFreshEntity} ({@link #setSemente(long)}, que chama o {@link #aplicarGenoma()});
 * no cliente, o genoma se aplica quando a semente chega ({@link #onSyncedDataUpdated}). Sem semente dada, ela sai do UUID (o
 * {@code /summon}).</li>
 * <li><b>Não morre:</b> a vida tem o piso {@link #PISO_DA_VIDA} no {@link #setHealth}; a pancada que leva ao piso pede o atordoado (o
 * {@link #actuallyHurt}); atordoada, a IA para (o {@link #isImmobile}); depois de 4 a 8 s ela levanta (1 s) e volta, com a vida cheia. Só o
 * {@code /kill} e o vazio a tiram do mundo (o {@link #hurt}).</li>
 * <li><b>Não some sozinha:</b> nem longe ({@link #removeWhenFarAway}), nem no Pacífico na hora ({@link #shouldDespawnInPeaceful}): no
 * Pacífico ela se enterra. Quem a tira do mundo é o diretor (a noite acabou) ou o enterrar.</li>
 * <li><b>O desenho a 96 blocos fixos</b> ({@link #shouldRenderAtSqrDistance}, sem o {@code viewScale}) e a caixa de recorte inflada pelo
 * alcance do genoma ({@link #getBoundingBoxForCulling}, o molde do {@code Sniffer.java:441-443}).</li>
 * <li><b>Os encaixes:</b> as metas ({@code MetasDaCaca}, {@code MetasDoAbrigo}), a navegação ({@code NavegacaoDaCriatura}) e o som
 * ({@code SonsDaCriatura}), vazios na V0.</li>
 * </ul>
 * A entidade não depende do mundo Devils Den (o GameTest roda no mundo plano): quem depende é o diretor.
 */
public class CriaturaDoVirus extends Monster {
	/** A ficha do tipo (o {@code CriaturaDoVirusFichaTest} a confere sem o jogo; o GameTest confere o tipo de verdade). */
	public static final boolean SALVA_NO_DISCO = false;
	public static final int RASTREIO_CHUNKS = 6;

	/** Os atributos de partida (PROPOSTA; o plano da Alpha, 2.1): a vida é a barra do atordoamento. */
	public static final double VIDA = 40.0;
	public static final double DANO = 4.0;
	public static final double VELOCIDADE = 0.34;
	public static final double SEGUIR = 48.0;
	/** A resistência ao recuo, de 0,8 a 1,0 (o Warden tem 1,0, {@code Warden.java:78}). */
	public static final double RECUO = 0.9;
	/** O degrau sem pulo: sobe o entulho de 1 bloco andando. */
	public static final float DEGRAU = 1.0F;
	/** A vida nunca fica abaixo disto (qualquer vida 0 mata, {@code LivingEntity.java:415-416}). */
	public static final float PISO_DA_VIDA = 1.0F;

	private static final EntityDataAccessor<Long> SEMENTE = SynchedEntityData.defineId(CriaturaDoVirus.class, EntityDataSerializers.LONG);
	private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(CriaturaDoVirus.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Byte> MARCAS = SynchedEntityData.defineId(CriaturaDoVirus.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<CompoundTag> VOLTA = SynchedEntityData.defineId(CriaturaDoVirus.class,
			EntityDataSerializers.COMPOUND_TAG);

	/** O modificador da velocidade pelo genoma (um só: o novo troca o velho). */
	private static final UUID MODIFICADOR_DA_VELOCIDADE = UUID.fromString("5f0c7a3e-1d2b-4c6a-9e8f-a1fa00000001");

	/** O tipo {@code devilsden_criaturas:criatura}: MONSTER, sem disco, o rastreio de 6 chunks. */
	public static final EntityType<CriaturaDoVirus> TIPO = construirTipo();

	private final MaquinaDaCriatura maquina = new MaquinaDaCriatura();
	@Nullable
	private Genoma genoma;
	/** O jogador de quem ela é a criatura da noite (o diretor), ou null (o {@code /dd criatura}). */
	@Nullable
	private UUID dono;
	private byte ultimoEvento;
	private int tiqueDoUltimoEvento = -1;

	public CriaturaDoVirus(EntityType<? extends CriaturaDoVirus> tipo, Level level) {
		super(tipo, level);
		this.setMaxUpStep(DEGRAU);
		this.xpReward = 0;
		this.setCanPickUpLoot(false);
		if (!level.isClientSide) {
			// a semente padrão (o /summon, o GameTest): o diretor e o /dd criatura trocam antes do addFreshEntity
			this.setSemente(Genomas.sementeDoUuid(this.getUUID()));
		}
	}

	private static EntityType<CriaturaDoVirus> construirTipo() {
		FabricEntityTypeBuilder.Mob<CriaturaDoVirus> b = FabricEntityTypeBuilder.<CriaturaDoVirus>createMob()
				.spawnGroup(MobCategory.MONSTER)
				.entityFactory(CriaturaDoVirus::new)
				.dimensions(EntityDimensions.scalable(Genoma.LARGURA, Genoma.ALTURA_RASTEJANDO))
				.trackRangeChunks(RASTREIO_CHUNKS)
				.defaultAttributes(CriaturaDoVirus::criarAtributos);
		if (!SALVA_NO_DISCO) {
			b = b.disableSaving();
		}
		return b.build();
	}

	/** Registra o tipo (o {@code onInitialize} do mod). O {@code SpawnPlacements} não entra: só o diretor e os comandos a põem. */
	public static void registrar() {
		Registry.register(BuiltInRegistries.ENTITY_TYPE, DevilsDenCriaturas.id("criatura"), TIPO);
	}

	public static AttributeSupplier.Builder criarAtributos() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, VIDA)
				.add(Attributes.ATTACK_DAMAGE, DANO)
				.add(Attributes.MOVEMENT_SPEED, VELOCIDADE)
				.add(Attributes.FOLLOW_RANGE, SEGUIR)
				.add(Attributes.KNOCKBACK_RESISTANCE, RECUO);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SEMENTE, 0L);
		this.entityData.define(FASE, Fase.ESPREITA.ordinal());
		this.entityData.define(MARCAS, (byte) 0);
		this.entityData.define(VOLTA, Marcas.voltaVazia());
	}

	// ---------------------------------------------------------------- os encaixes (vazios na V0)

	@Override
	protected void registerGoals() {
		MetasDaCaca.registrar(this, this.goalSelector, this.targetSelector);
		MetasDoAbrigo.registrar(this, this.goalSelector);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return NavegacaoDaCriatura.criar(this, level);
	}

	// ---------------------------------------------------------------- o genoma

	public long getSemente() {
		return this.entityData.get(SEMENTE);
	}

	/** A semente (o diretor a escolhe ANTES do {@code addFreshEntity}); aplica o genoma na hora. */
	public void setSemente(long semente) {
		this.entityData.set(SEMENTE, semente);
		this.aplicarGenoma();
	}

	/** O genoma da semente de agora. */
	public Genoma genoma() {
		Genoma g = this.genoma;
		if (g == null || g.semente() != this.getSemente()) {
			g = Genomas.sortear(this.getSemente());
			this.genoma = g;
		}
		return g;
	}

	/**
	 * Aplica o genoma: a caixa (os dois lados); a navegação e o modificador da velocidade (só no servidor). Chamado no {@link #setSemente},
	 * no {@link #readAdditionalSaveData} e, no cliente, quando a semente chega.
	 */
	public void aplicarGenoma() {
		this.genoma = Genomas.sortear(this.getSemente());
		this.refreshDimensions();
		if (!this.level().isClientSide) {
			this.navigation = NavegacaoDaCriatura.criar(this, this.level());
			AttributeInstance velocidade = this.getAttribute(Attributes.MOVEMENT_SPEED);
			if (velocidade != null) {
				velocidade.removeModifier(MODIFICADOR_DA_VELOCIDADE);
				velocidade.addTransientModifier(new AttributeModifier(MODIFICADOR_DA_VELOCIDADE, "devilsden: a velocidade do genoma",
						this.genoma.velocidade() - 1.0, AttributeModifier.Operation.MULTIPLY_BASE));
			}
		}
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> dado) {
		super.onSyncedDataUpdated(dado);
		if (SEMENTE.equals(dado)) {
			if (this.level().isClientSide) {
				this.aplicarGenoma();
			}
		} else if (MARCAS.equals(dado)) {
			this.refreshDimensions();
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		Genoma g = this.genoma();
		return EntityDimensions.scalable(g.largura(), g.altura(Marcas.tem(this.marcas(), Marcas.DE_PE)));
	}

	// ---------------------------------------------------------------- a fase, as marcas, a volta

	/** A fase de agora (sincronizada: vale nos dois lados). */
	public Fase fase() {
		return Fase.de(this.entityData.get(FASE));
	}

	/** Os tiques que faltam na fase com tempo (só no servidor; 0 no cliente). */
	public int tiquesDaFase() {
		return this.maquina.tiques();
	}

	public byte marcas() {
		return this.entityData.get(MARCAS);
	}

	public void setMarcas(byte marcas) {
		this.entityData.set(MARCAS, marcas);
	}

	/** De pé (a caixa de 2,2) ou rastejando (a de 1,25). */
	public void setDePe(boolean dePe) {
		this.setMarcas(Marcas.com(this.marcas(), Marcas.DE_PE, dePe));
	}

	/** A volta mudada (o que cada atordoamento deixou; o formato da V2). Uma cópia. */
	public CompoundTag volta() {
		return this.entityData.get(VOLTA).copy();
	}

	public void setVolta(CompoundTag volta) {
		this.entityData.set(VOLTA, volta.copy());
	}

	@Nullable
	public UUID dono() {
		return this.dono;
	}

	public void setDono(@Nullable UUID dono) {
		this.dono = dono;
	}

	/** Recria a criatura da noite com o que o diretor guardou (as marcas e a volta da mesma noite). */
	public void recriar(byte marcas, CompoundTag volta) {
		this.setMarcas(Marcas.com(marcas, Marcas.ATORDOADA, false));
		this.setVolta(volta);
	}

	/** Copia a fase da máquina para o dado sincronizado, a marca do atordoado e a pose (o sair da terra e o enterrar, o molde do Warden). */
	private void sincronizarFase() {
		Fase f = this.maquina.fase();
		this.entityData.set(FASE, f.ordinal());
		this.setMarcas(Marcas.com(this.marcas(), Marcas.ATORDOADA, f == Fase.ATORDOADA));
		Pose pose = f == Fase.EMERGINDO ? Pose.EMERGING : f == Fase.ENTERRANDO ? Pose.DIGGING : Pose.STANDING;
		if (this.getPose() != pose) {
			this.setPose(pose);
		}
	}

	// ---------------------------------------------------------------- a API do diretor

	/** Uma ordem do diretor (RONDAR, CACAR, PROCURAR, RECOLHER, ENTERRAR). O RECOLHER a tira do mundo na hora. */
	public void ordenar(Ordem ordem) {
		if (this.level().isClientSide || this.isRemoved()) {
			return;
		}
		if (this.maquina.ordenar(ordem)) {
			this.discard();
			return;
		}
		this.sincronizarFase();
	}

	/** Sair da terra (o diretor, ao pôr): invulnerável e parada por 2,46 s. */
	public void emergir() {
		this.maquina.emergir();
		this.sincronizarFase();
	}

	/** Põe a fase direto (o {@code /dd criatura invocar}); nas fases com tempo, o tempo de partida. */
	public void definirFase(Fase fase) {
		this.maquina.definir(fase, 0);
		this.sincronizarFase();
	}

	/**
	 * Pede o atordoado (a barra zerou). A V4 põe os degraus pela causa (o dano grande, o fogo, o sol) e a imunidade; na V0, o do dano
	 * acumulado: de 4 a 8 s.
	 */
	public boolean pedirAtordoado(DamageSource causa) {
		int duracao = MaquinaDaCriatura.ATORDOADO_MIN + this.random.nextInt(MaquinaDaCriatura.ATORDOADO_MAX - MaquinaDaCriatura.ATORDOADO_MIN + 1);
		if (!this.maquina.pedirAtordoado(duracao)) {
			return false;
		}
		this.getNavigation().stop();
		this.sincronizarFase();
		return true;
	}

	/** O jogador viu a criatura (a linha de visão até 96 blocos, no cone do olhar): o "viu" do servidor (a V2 e a V5). */
	public boolean vistaPor(ServerPlayer jogador) {
		return Visao.viu(jogador, this);
	}

	// ---------------------------------------------------------------- o tique

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide && !this.isRemoved()) {
			this.tiqueDaMaquina();
		}
	}

	private void tiqueDaMaquina() {
		if (this.isNoAi()) {
			// a vitrine: parada, como foi posta
			return;
		}
		if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.maquina.fase() != Fase.ENTERRANDO) {
			// no Pacífico ela não some na hora (o shouldDespawnInPeaceful falso): se enterra
			this.ordenar(Ordem.ENTERRAR);
		}
		LivingEntity alvo = this.getTarget();
		switch (this.maquina.tique(alvo != null && alvo.isAlive())) {
			case LEVANTOU -> {
				this.setHealth(this.getMaxHealth());
				this.setVolta(Marcas.maisUmaVolta(this.entityData.get(VOLTA)));
				this.level().broadcastEntityEvent(this, EventosDaCriatura.LEVANTAR);
				this.sincronizarFase();
			}
			case MUDOU, VOLTOU -> this.sincronizarFase();
			case SUMIR -> this.discard();
			default -> {
			}
		}
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.fase().parada();
	}

	// ---------------------------------------------------------------- o "não morre"

	@Override
	public void setHealth(float vida) {
		super.setHealth(Math.max(vida, PISO_DA_VIDA));
	}

	@Override
	public boolean hurt(DamageSource fonte, float quanto) {
		if (fonte.is(DamageTypes.GENERIC_KILL) || fonte.is(DamageTypes.FELL_OUT_OF_WORLD)) {
			// o /kill e o vazio: o único jeito de tirá-la do mundo, sem morte, sem loot, sem XP
			if (!this.level().isClientSide && !this.isRemoved()) {
				this.remove(RemovalReason.KILLED);
			}
			return true;
		}
		return super.hurt(fonte, quanto);
	}

	@Override
	protected void actuallyHurt(DamageSource fonte, float quanto) {
		super.actuallyHurt(fonte, quanto);
		if (!this.level().isClientSide && this.getHealth() <= PISO_DA_VIDA) {
			this.pedirAtordoado(fonte);
		}
	}

	@Override
	public boolean isInvulnerableTo(DamageSource fonte) {
		if (fonte.is(DamageTypes.GENERIC_KILL) || fonte.is(DamageTypes.FELL_OUT_OF_WORLD)) {
			return super.isInvulnerableTo(fonte);
		}
		if (this.fase() == Fase.EMERGINDO) {
			// saindo da terra, nada a fere (o molde do Warden, Warden.java:126-156)
			return true;
		}
		if (fonte.is(DamageTypeTags.IS_FALL) || fonte.is(DamageTypes.IN_WALL) || fonte.is(DamageTypes.CACTUS)
				|| fonte.is(DamageTypes.SWEET_BERRY_BUSH) || fonte.is(DamageTypes.THORNS)) {
			// imune a queda, sufocar e espinho
			return true;
		}
		return super.isInvulnerableTo(fonte);
	}

	@Override
	public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
		return false;
	}

	/** O golpe dela usa o tipo de dano nosso (a mensagem de morte própria); o resto é o do {@code Mob.doHurtTarget}. */
	@Override
	public boolean doHurtTarget(Entity alvo) {
		float dano = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
		float recuo = (float) this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
		boolean feriu = alvo.hurt(this.damageSources().source(DanoDaCriatura.CHAVE, this), dano);
		if (feriu) {
			if (recuo > 0.0F && alvo instanceof LivingEntity vivo) {
				vivo.knockback(recuo * 0.5F, Mth.sin(this.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(this.getYRot() * Mth.DEG_TO_RAD));
				this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
			}
			this.doEnchantDamageEffects(this, alvo);
			this.setLastHurtMob(alvo);
		}
		return feriu;
	}

	@Override
	public int getExperienceReward() {
		return 0;
	}

	// ---------------------------------------------------------------- não some sozinha, não monta, sem coleira

	@Override
	public boolean removeWhenFarAway(double distanciaQuadrada) {
		return false;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	protected boolean canRide(Entity veiculo) {
		return false;
	}

	@Override
	public boolean canBeLeashed(Player jogador) {
		return false;
	}

	// ---------------------------------------------------------------- o desenho a 96 blocos

	@Override
	public boolean shouldRenderAtSqrDistance(double distanciaQuadrada) {
		return Visao.desenhaA(distanciaQuadrada);
	}

	@Override
	public AABB getBoundingBoxForCulling() {
		return super.getBoundingBoxForCulling().inflate(this.genoma().alcance());
	}

	// ---------------------------------------------------------------- os eventos e o som

	@Override
	public void handleEntityEvent(byte evento) {
		if (EventosDaCriatura.nosso(evento)) {
			this.ultimoEvento = evento;
			this.tiqueDoUltimoEvento = this.tickCount;
			SonsDaCriatura.evento(this, evento);
			return;
		}
		super.handleEntityEvent(evento);
	}

	/** Manda um evento nosso aos clientes (o bote, o grito, o giro, o levantar). */
	public void emitir(byte evento) {
		this.level().broadcastEntityEvent(this, evento);
	}

	/** O último evento nosso que chegou ao cliente (a V3 anima por ele) e o tique em que chegou (-1: nenhum). */
	public byte ultimoEvento() {
		return this.ultimoEvento;
	}

	public int tiqueDoUltimoEvento() {
		return this.tiqueDoUltimoEvento;
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return SonsDaCriatura.ambiente(this);
	}

	@Nullable
	@Override
	protected SoundEvent getHurtSound(DamageSource fonte) {
		return SonsDaCriatura.ferida(this, fonte);
	}

	@Nullable
	@Override
	protected SoundEvent getDeathSound() {
		return null;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState chao) {
		SonsDaCriatura.passo(this, pos, chao);
	}

	// ---------------------------------------------------------------- o NBT (só o /summon e o /data: ela nunca vai para o disco)

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		NbtDaCriatura.gravar(tag, this.getSemente(), this.maquina.fase(), this.maquina.tiques(), this.marcas(), this.entityData.get(VOLTA),
				this.dono);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		NbtDaCriatura.Lido lido = NbtDaCriatura.ler(tag);
		if (lido.semente() != null) {
			this.setSemente(lido.semente());
		}
		if (lido.marcas() != null) {
			this.setMarcas(lido.marcas());
		}
		if (lido.volta() != null) {
			this.setVolta(lido.volta());
		}
		if (lido.fase() != null) {
			this.maquina.definir(lido.fase(), lido.tiques());
			this.sincronizarFase();
		}
		if (lido.dono() != null) {
			this.dono = lido.dono();
		}
	}
}
