package com.devilsden.criaturas.entidade;

import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.caca.Caca;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.goals.caca.MetasDaCaca;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.criaturas.percepcao.OuvidoDaCriatura;
import com.devilsden.criaturas.percepcao.RaiosDaEscuta;
import com.devilsden.criaturas.som.SonsDaCriatura;
import com.devilsden.nucleo.AtravessaPassagemAberta;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
public class CriaturaDoVirus extends Monster implements AtravessaPassagemAberta {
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
	/** (a V4) O modificador do golpe pela semente: de 3 a 6 sobre o dano 4 de partida (o {@code NumerosDaCaca}). */
	private static final UUID MODIFICADOR_DO_GOLPE = UUID.fromString("5f0c7a3e-1d2b-4c6a-9e8f-a1fa00000401");
	/** (a V4, a Q25) O golpe dela gasta a armadura × 3 (trocável numa linha). */
	public static final int GASTO_DA_ARMADURA = 3;
	/** (a V4) A volta da terra: a 12 a 24 blocos do alvo, fora da vista dele, até 12 tentativas. */
	public static final int VOLTA_PERTO = 12;
	public static final int VOLTA_LONGE = 24;
	static final int VOLTA_TENTATIVAS = 12;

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
	/** (a V4) No servidor: o tique do jogo da última saída de cada evento nosso, pelo código − 100 (−1: nunca). */
	private final long[] emitidoEm = {-1L, -1L, -1L, -1L, -1L, -1L, -1L, -1L, -1L};
	/** (a V4) A caça (a percepção, a memória, os degraus, a imunidade): criada na 1ª vez que se pede. */
	@Nullable
	private Caca caca;
	/** (a V4) A noite N e a noite pesada (as ordens do diretor, a V5; o abrigo lê). */
	private int noite;
	private boolean pesada;
	/** (a V4) Onde ela sai da terra na volta pedida pelo abrigo (null: perto do alvo, fora da vista). */
	@Nullable
	private BlockPos destinoDaVolta;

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
		// (a V4) o ouvido: a lista das criaturas carregadas, para a escuta do mundo (o OuvidoDoMundoMixin)
		OuvidoDaCriatura.iniciar();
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
	 * Aplica o genoma: a caixa (os dois lados); a navegação, o modificador da velocidade e o do golpe (o dano de 3 a 6 pela semente, a V4)
	 * (só no servidor). Chamado no {@link #setSemente}, no {@link #readAdditionalSaveData} e, no cliente, quando a semente chega.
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
			AttributeInstance golpe = this.getAttribute(Attributes.ATTACK_DAMAGE);
			if (golpe != null) {
				// (a V4) o golpe de 3 a 6 pela semente, sobre o dano de partida (a base fica a da V0)
				golpe.removeModifier(MODIFICADOR_DO_GOLPE);
				golpe.addTransientModifier(new AttributeModifier(MODIFICADOR_DO_GOLPE, "devilsden: o golpe da semente",
						this.caca().numeros().golpe() - DANO, AttributeModifier.Operation.ADDITION));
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
		Pose pose = f == Fase.EMERGINDO ? Pose.EMERGING : f == Fase.ENTERRANDO || f == Fase.SUMIDA ? Pose.DIGGING : Pose.STANDING;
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
	 * Pede o atordoado pela causa (a V4, os degraus; a {@code lista-v4p1.md}, A-01 a A-03): o FOGO e o calor (qualquer dano de fogo, sem
	 * esperar a barra: grita, foge de 1,5 a 3 s, se enterra e some de 45 a 120 s × 0,75 a cada vez na mesma noite, mínimo 20 s); o DANO
	 * GRANDE (explosão, ou ≥ 40 em ≤ 100 tiques: cai, se enterra e sai da terra perto do alvo, 15 a 30 s ao todo); o ACUMULADO (a barra zerou
	 * aos poucos: de 4 a 8 s caída e o levantar). Devolve se atordoou.
	 */
	public boolean pedirAtordoado(DamageSource causa) {
		RandomSource r = this.random;
		Caca c = this.caca();
		MaquinaDaCriatura.Degrau degrau = c.degrauDe(causa);
		if (degrau != MaquinaDaCriatura.Degrau.FOGO && c.noSusto()) {
			// (a J3) no susto, ela de pé no rosto dele: daqui só o fogo nela salva (o pedido, 5.3); a pancada fere (a vida tem o piso), não atordoa
			return false;
		}
		// o Fácil: o atordoado × 1,3 (a V5, o ContextoDaNoite; 1,0 sem o diretor)
		double facil = ContextoDaNoite.atordoado(this);
		// as queimas ANTES desta (o −25% conta as de antes; a marca do atordoar soma esta)
		int fogosAntes = c.fogosNaNoite();
		boolean foi;
		switch (degrau) {
			case FOGO -> {
				int base = (int) Math.round((Caca.FOGO_MIN + r.nextInt(Caca.FOGO_MAX - Caca.FOGO_MIN + 1)) * facil);
				foi = this.maquina.pedirFuga(Caca.FUGA_MIN + r.nextInt(Caca.FUGA_MAX - Caca.FUGA_MIN + 1),
						Caca.tiquesDoFogo(base, fogosAntes));
				if (foi) {
					this.emitir(EventosDaCriatura.GRITO);
				}
			}
			case GRANDE -> {
				int queda = Caca.GRANDE_QUEDA_MIN + r.nextInt(Caca.GRANDE_QUEDA_MAX - Caca.GRANDE_QUEDA_MIN + 1);
				int total = (int) Math.round((Caca.GRANDE_TOTAL_MIN + r.nextInt(Caca.GRANDE_TOTAL_MAX - Caca.GRANDE_TOTAL_MIN + 1)) * facil);
				foi = this.maquina.pedirAtordoadoGrande(queda, Caca.tiquesSumidaDoGrande(total, queda));
			}
			default -> {
				int duracao = (int) Math.round((MaquinaDaCriatura.ATORDOADO_MIN
						+ r.nextInt(MaquinaDaCriatura.ATORDOADO_MAX - MaquinaDaCriatura.ATORDOADO_MIN + 1)) * facil);
				foi = this.maquina.pedirAtordoado(duracao);
			}
		}
		if (!foi) {
			return false;
		}
		// a marca do atordoar (a V2): a crosta no fogo, o toco novo no grande
		c.marcarOAtordoar(Caca.causaDe(degrau));
		c.aoAtordoar();
		this.caca().pararANavegacao();
		this.sincronizarFase();
		DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[caca] atordoada (%s) por %s: semente %d, fase %s, %d tiques, volta %d",
				degrau, causa.getMsgId(), this.getSemente(), this.fase(), this.tiquesDaFase(), Marcas.voltas(this.volta())));
		return true;
	}

	/**
	 * (a V4, o abrigo) Se enterra e volta, sem atordoado: some por {@code tiquesSumida} e sai da terra em {@code destino} (null: perto do
	 * alvo, a 12 a 24 blocos, fora da vista dele). A saída de emergência, o túnel de 1 de altura, as flechas do alto. Só andando; devolve
	 * se começou.
	 */
	public boolean enterrarEVoltar(int tiquesSumida, @Nullable BlockPos destino) {
		if (this.level().isClientSide || !this.maquina.enterrarEVoltar(tiquesSumida)) {
			return false;
		}
		this.destinoDaVolta = destino != null ? destino.immutable() : null;
		this.caca().aoAtordoar();
		this.caca().pararANavegacao();
		this.sincronizarFase();
		return true;
	}

	/** O jogador viu a criatura (a linha de visão até 96 blocos, no cone do olhar): o "viu" do servidor (a V2 e a V5). */
	public boolean vistaPor(ServerPlayer jogador) {
		return Visao.viu(jogador, this);
	}

	// ---------------------------------------------------------------- a caça (a V4, pacote 1)

	/** A caça desta criatura (a percepção, a memória, os degraus, a imunidade). Faz sentido no servidor; criada na 1ª vez. */
	public Caca caca() {
		if (this.caca == null) {
			this.caca = new Caca(this);
		}
		return this.caca;
	}

	/** O jeito de caçar (o temperamento; provisório pela semente até a V2). */
	public JeitoDaCaca jeito() {
		return this.caca().numeros().jeito();
	}

	/** A silenciosa: sem som até menos de 8 blocos (a V6 lê). */
	public boolean silenciosa() {
		return this.jeito() == JeitoDaCaca.SILENCIOSA;
	}

	/** Ela ouviu um barulho (o {@code OuvidoDaCriatura}): a pista. */
	public void ouviu(Vec3 pos, RaiosDaEscuta.Tipo tipo, @Nullable Player quem, double raio, double distancia) {
		if (!this.level().isClientSide && !this.isRemoved() && !this.isNoAi()) {
			this.caca().ouviu(pos, tipo, quem, raio, distancia);
		}
	}

	/** (a V5) A pista da região: o ponto que o diretor escolheu a 12 a 24 blocos do jogador. Com a ordem PROCURAR, ela vai procurar lá. */
	public void darPista(BlockPos regiao) {
		if (!this.level().isClientSide) {
			this.caca().darPista(regiao);
		}
	}

	/** (a V5 escreve, o abrigo lê) A noite N: 1 na 1ª noite do jogador. */
	public int noite() {
		return this.noite;
	}

	public void setNoite(int noite) {
		this.noite = noite;
	}

	/** (a V5 escreve, o abrigo lê) A noite pesada (o roer 30% mais rápido). */
	public boolean pesada() {
		return this.pesada;
	}

	public void setPesada(boolean pesada) {
		this.pesada = pesada;
	}

	/** (os testes) Encurta a fase com tempo de agora (o GameTest não espera os 45 a 120 s do fogo). */
	public void encurtarFase(int tiques) {
		this.maquina.encurtar(tiques);
	}

	/** O degrau do atordoado em curso (NENHUM fora dele). */
	public MaquinaDaCriatura.Degrau degrau() {
		return this.maquina.degrau();
	}

	// ---------------------------------------------------------------- o tique

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide && !this.isRemoved()) {
			if (!this.isNoAi()) {
				this.caca().tique();
				this.tiqueDaEscalada();
			}
			if (!this.isRemoved()) {
				this.tiqueDaMaquina();
			}
		}
	}

	/** (a V4) A escalada: quando o gene escala e ela bate na parede, andando (a marca ESCALANDO; a física é a da aranha, ~2,35 blocos/s). */
	private void tiqueDaEscalada() {
		boolean escala = this.genoma().escalador() && this.horizontalCollision && this.fase().andando();
		if (Marcas.tem(this.marcas(), Marcas.ESCALANDO) != escala) {
			this.setMarcas(Marcas.com(this.marcas(), Marcas.ESCALANDO, escala));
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
				// a volta mudada (a V0 contava as voltas; a V4 escreve a história, a V2 desenha)
				this.caca().registrarVolta(this.maquina.degrau());
				// pelo emitir, como os outros nossos: o tique guardado no servidor (o GameTest do gancho confere; a 7ª onda da revisão, o item 8)
				this.emitir(EventosDaCriatura.LEVANTAR);
				this.sincronizarFase();
			}
			case VOLTOU -> {
				MaquinaDaCriatura.Degrau degrau = this.maquina.degrau();
				this.caca().aoVoltar(degrau);
				this.maquina.fecharAVolta();
				this.sincronizarFase();
				LivingEntity agora = this.getTarget();
				DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[caca] voltou (%s): semente %d, fase %s, alvo %s a %.1f blocos, volta %s",
						degrau, this.getSemente(), this.fase(), agora != null ? agora.getName().getString() : "nenhum",
						agora != null ? agora.distanceTo(this) : -1.0F, this.volta()));
			}
			case MUDOU -> this.sincronizarFase();
			case ENTERROU -> {
				// sumiu debaixo da terra: invisível, sem fogo, parada
				this.setInvisible(true);
				this.clearFire();
				this.caca().pararANavegacao();
				this.setDeltaMovement(Vec3.ZERO);
				this.sincronizarFase();
			}
			case REAPARECEU -> {
				this.reaparecer();
				this.sincronizarFase();
			}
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
		if (!this.level().isClientSide) {
			if (this.fase() == Fase.SUMIDA) {
				return false;
			}
			Caca.Classe classe = Caca.classe(fonte);
			if (this.caca().imune(classe) && !this.isInvulnerableTo(fonte)) {
				// (a V4) a imunidade pela mesma causa: o golpe "sem efeito" (sem dano, sem o tranco vermelho, sem recuo; o baque surdo da V6)
				this.caca().semEfeito();
				if (classe == Caca.Classe.FOGO) {
					this.clearFire();
				}
				return false;
			}
		}
		return super.hurt(fonte, quanto);
	}

	@Override
	protected void actuallyHurt(DamageSource fonte, float quanto) {
		super.actuallyHurt(fonte, quanto);
		if (!this.level().isClientSide) {
			this.caca().registrarDano(quanto);
			// (a V4) o fogo atordoa sem esperar a barra (a fraqueza); o resto, quando a barra chega ao piso
			if (fonte.is(DamageTypeTags.IS_FIRE) || this.getHealth() <= PISO_DA_VIDA) {
				this.pedirAtordoado(fonte);
			}
		}
	}

	@Override
	public boolean isInvulnerableTo(DamageSource fonte) {
		if (fonte.is(DamageTypes.GENERIC_KILL) || fonte.is(DamageTypes.FELL_OUT_OF_WORLD)) {
			return super.isInvulnerableTo(fonte);
		}
		if (this.fase() == Fase.EMERGINDO || this.fase() == Fase.SUMIDA) {
			// saindo da terra (o molde do Warden, Warden.java:126-156) e debaixo dela (a V4), nada a fere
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
		// o golpe da caçada de ensino da N1 (a V5: o dano de 2 a 3, de 2 a 3 golpes e a trava da vida, a AA-1a, o A-10; fora dela, o de sempre)
		float dano = ContextoDaNoite.golpe(this, alvo, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
		float recuo = (float) this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
		DamageSource fonte = this.damageSources().source(DanoDaCriatura.CHAVE, this);
		Player jogador = alvo instanceof Player p ? p : null;
		boolean noEscudo = jogador != null && jogador.isDamageSourceBlocked(fonte);
		int[] antes = jogador != null && !noEscudo ? desgasteDaArmadura(jogador) : null;
		boolean feriu = alvo.hurt(fonte, dano);
		if (feriu && antes != null) {
			// (a V4, a Q25) a armadura gasta × 3: o que o golpe do jogo gastou, mais 2 vezes isso
			gastarMais(jogador, antes, GASTO_DA_ARMADURA - 1);
		}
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

	/** O desgaste de cada peça de armadura do jogador (os 4 encaixes, dos pés à cabeça; −1 no que não gasta). */
	static int[] desgasteDaArmadura(Player jogador) {
		int[] d = new int[4];
		for (int i = 0; i < 4; i++) {
			ItemStack peca = jogador.getInventory().armor.get(i);
			d[i] = peca.isDamageableItem() ? peca.getDamageValue() : -1;
		}
		return d;
	}

	/** Gasta cada peça mais {@code vezes} × o que o golpe acabou de gastar (o encantamento da durabilidade vale, como no jogo). */
	static void gastarMais(Player jogador, int[] antes, int vezes) {
		for (int i = 0; i < 4; i++) {
			ItemStack peca = jogador.getInventory().armor.get(i);
			if (antes[i] < 0 || peca.isEmpty() || !peca.isDamageableItem()) {
				continue;
			}
			int gasto = peca.getDamageValue() - antes[i];
			if (gasto > 0 && vezes > 0) {
				EquipmentSlot encaixe = EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, i);
				peca.hurtAndBreak(gasto * vezes, jogador, j -> j.broadcastBreakEvent(encaixe));
			}
		}
	}

	/** (a V4) O golpe do BOTE desarma o escudo (o {@code Player.blockUsingShield} chama o {@code disableShield(true)}: 5 s). */
	@Override
	public boolean canDisableShield() {
		return this.caca != null && this.caca.emBote();
	}

	/** (a V4) A escalada da aranha quando o gene escala e ela bate na parede (a marca ESCALANDO, que o cliente também lê). */
	@Override
	public boolean onClimbable() {
		if (super.onClimbable()) {
			return true;
		}
		return this.genoma().escalador() && Marcas.tem(this.marcas(), Marcas.ESCALANDO);
	}

	/** (a V4) Sumida debaixo da terra: ninguém a acerta nem a empurra. */
	@Override
	public boolean isPickable() {
		return super.isPickable() && this.fase() != Fase.SUMIDA;
	}

	@Override
	public boolean isPushable() {
		return super.isPushable() && this.fase() != Fase.SUMIDA;
	}

	/**
	 * (a V4) A volta da terra: no destino pedido pelo abrigo, ou perto do alvo (a 12 a 24 blocos, fora da vista dele, em chunk que tica, no
	 * chão firme, na caixa livre; o escuro primeiro), ou onde estava. Visível de novo; no atordoado, a vida cheia e a volta mudada.
	 */
	private void reaparecer() {
		Vec3 lugar = null;
		if (this.destinoDaVolta != null) {
			lugar = Vec3.atBottomCenterOf(this.destinoDaVolta);
		} else if (this.level() instanceof ServerLevel s) {
			LivingEntity alvo = this.caca().alvoParaAVolta();
			if (alvo != null) {
				lugar = this.lugarDaVolta(s, alvo);
			}
		}
		if (lugar != null) {
			LivingEntity alvo = this.caca().alvoParaAVolta();
			float olhar = alvo != null ? (float) (Mth.atan2(alvo.getZ() - lugar.z, alvo.getX() - lugar.x) * Mth.RAD_TO_DEG) - 90.0F : this.getYRot();
			this.moveTo(lugar.x, lugar.y, lugar.z, olhar, 0.0F);
			this.setYHeadRot(olhar);
			this.setYBodyRot(olhar);
		}
		this.destinoDaVolta = null;
		this.setInvisible(false);
		MaquinaDaCriatura.Degrau degrau = this.maquina.degrau();
		if (degrau != MaquinaDaCriatura.Degrau.NENHUM) {
			this.setHealth(this.getMaxHealth());
			this.caca().registrarVolta(degrau);
		}
	}

	/**
	 * (a V4) O jogador pode ter o lugar da volta (os pés, + 0,6 e + 1,2) na TELA? O cone largo de 80° ({@code Visao.naTela}): ela nunca
	 * reaparece no campo de visão (o integrador, 21/11/2026; antes, os 60° do "viu de fato", que caem dentro da tela no FOV de 90 a 110).
	 */
	public static boolean pesNaTela(ServerPlayer jogador, Vec3 pes) {
		return Visao.naTela(jogador, pes.add(0.0, 0.6, 0.0)) || Visao.naTela(jogador, pes.add(0.0, 1.2, 0.0));
	}

	/** O lugar da volta perto do alvo: a 12 a 24 blocos, fora da tela dele ({@link #pesNaTela}), o escuro primeiro; null se nenhum serve. */
	@Nullable
	private Vec3 lugarDaVolta(ServerLevel s, LivingEntity alvo) {
		RandomSource r = this.random;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		Vec3 claro = null;
		int y0 = Mth.floor(alvo.getY());
		for (int i = 0; i < VOLTA_TENTATIVAS; i++) {
			double angulo = r.nextDouble() * Math.PI * 2.0;
			double d = VOLTA_PERTO + r.nextDouble() * (VOLTA_LONGE - VOLTA_PERTO);
			int x = Mth.floor(alvo.getX() + Math.cos(angulo) * d);
			int z = Mth.floor(alvo.getZ() + Math.sin(angulo) * d);
			p.set(x, y0, z);
			if (!s.isPositionEntityTicking(p)) {
				continue;
			}
			for (int dy = 6; dy >= -6; dy--) {
				p.set(x, y0 + dy, z);
				if (!this.cabeEm(s, p)) {
					continue;
				}
				Vec3 pes = Vec3.atBottomCenterOf(p);
				if (alvo instanceof ServerPlayer sp && pesNaTela(sp, pes)) {
					break;
				}
				if (s.getBrightness(LightLayer.BLOCK, p) <= 7) {
					return pes;
				}
				if (claro == null) {
					claro = pes;
				}
				break;
			}
		}
		return claro;
	}

	/** O lugar segura a criatura: o chão firme embaixo, a caixa livre e seca. */
	private boolean cabeEm(ServerLevel s, BlockPos p) {
		if (p.getY() <= s.getMinBuildHeight() || p.getY() >= s.getMaxBuildHeight() - 3) {
			return false;
		}
		BlockPos baixo = p.below();
		if (!s.getBlockState(baixo).isFaceSturdy(s, baixo, Direction.UP)) {
			return false;
		}
		AABB caixa = this.getDimensions(Pose.STANDING).makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		return s.noCollision(this, caixa) && !s.containsAnyLiquid(caixa);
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

	/** Manda um evento nosso aos clientes (o bote, o grito, o giro, o levantar); no servidor, guarda o tique do jogo em que saiu. */
	public void emitir(byte evento) {
		int i = evento - EventosDaCriatura.BOTE;
		if (!this.level().isClientSide && i >= 0 && i < this.emitidoEm.length) {
			this.emitidoEm[i] = this.level().getGameTime();
		}
		this.level().broadcastEntityEvent(this, evento);
	}

	/** O tique do jogo da última vez que o evento nosso saiu do servidor (−1: nunca). Os GameTests conferem o grito do sol. */
	public long emitidoEm(byte evento) {
		int i = evento - EventosDaCriatura.BOTE;
		return i >= 0 && i < this.emitidoEm.length ? this.emitidoEm[i] : -1L;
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
