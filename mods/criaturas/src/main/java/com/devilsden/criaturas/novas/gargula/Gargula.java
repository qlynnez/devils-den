package com.devilsden.criaturas.novas.gargula;

import static com.devilsden.criaturas.novas.comum.ParametrosDasNovas.*;

import com.devilsden.criaturas.novas.comum.CriaturaNova;
import com.devilsden.criaturas.novas.comum.EstadoDaEstatua;
import com.devilsden.criaturas.novas.comum.LuzQueAfasta;
import com.devilsden.criaturas.novas.comum.PedraDaEstatua;
import com.devilsden.criaturas.novas.comum.SonsDasNovas;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.devilsden.terra.NoiteDoNether;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * A GÁRGULA (as criaturas novas, 04/12/2026; o pedido do dono: de dia, parada como estátua de pedra no alto dos prédios, parecendo decoração;
 * à noite acorda, desce planando e ataca; ao amanhecer volta ao poleiro e petrifica; a especificação 08, seções 1 e 3).
 * <p>
 * A BASE (o ramo {@code novo-base}) é o ESQUELETO: os atributos (com o {@code FLYING_SPEED}, que o {@code FlyingMoveControl} lê), o estado
 * sincronizado ({@link Estado}), o poleiro e o giro no NBT (a própria posição no 1º tique do servidor, quando o NBT não os tem: a geração não
 * usa o {@code finalizeSpawn}), a persistência, o Pacífico (fica de pedra), a pedra (sem IA pelo {@code isImmobile}, imune, sólida ao toque,
 * sem empurrão, o giro preso, sem dano de queda e sem impedir o sono; as correções B4 e B5), o desenho fixo de 128 blocos e as metas pelo
 * {@link MetasDaGargula}. A FRENTE ({@code novo-gargula}) pôs a máquina de estados no {@link #tick} do servidor (a seção "O comportamento"):
 * o acordar pelo relógio ({@code EstadoDaEstatua}), o alvo, o planar (a {@link ContaDoPlanar}), o golpe, a luz que afasta, a volta ao
 * poleiro, a vigia e o petrificar; os números no {@link ParametrosDaGargula}.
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
		this.moveControl = new ControleDoVooDaGargula(this);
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
			this.voandoDireto = false;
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
		if (!this.level().isClientSide && !this.isNoAi() && this.isAlive()) {
			this.maquina();
		}
		this.tiquesNoEstado++;
		if (this.pedraParada()) {
			// a pedra parada no servidor (a seção 10: 40 estátuas de dia): só o tique inteiro 1 vez em 20 (o fogo, o vazio, a física); nos
			// outros, nada: o tickCount o nível já conta, e o apoio é conferido a cada tique (sem ele, o tique inteiro: ela cai, nada flutua)
			return;
		}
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


	// ---------------------------------------------------------------- o comportamento (a frente da gárgula, 04/12/2026)

	/** O gancho dos GameTests: o mundo dos testes não é do tipo do ermo, e a bolha do início não existe nele. Nulo no jogo. */
	public static volatile Boolean bolhaDosTestes;

	private static final int SUBIR = 0, IR = 1, DESCER = 2;

	/** Voa pela velocidade direta agora (o controle do voo não mexe; o {@code noGravity} fica ligado)? */
	private boolean voandoDireto;
	private int semAlvo;
	private int tentando;
	private int ultimoGolpe = -GOLPE_A_CADA_TIQUES;
	private int descansoAte;
	private int esperaAte;
	@Nullable
	private Vec3 destinoDoRecuo;
	/** A volta (ou a vigia): o destino (o poleiro, a borda firme, a escura; nulo: o chão), a fase, a altura a mais, os tiques. */
	private boolean voltaIniciada;
	private boolean pousada;
	@Nullable
	private BlockPos destinoDaVolta;
	private int fase;
	private double aMais;
	private int tiquesNaVolta;

	private static final int GOLPE_A_CADA_TIQUES = ParametrosDaGargula.GOLPE_A_CADA;

	/** A pedra parada no servidor, com o apoio embaixo, fora do tique inteiro (1 em 20)? */
	private boolean pedraParada() {
		if (this.level().isClientSide || this.estado() != Estado.PEDRA || this.tiquesNoEstado < 3 || !this.onGround()
				|| Math.floorMod(this.tickCount + this.getUUID().hashCode(), 20) == 0 || this.isOnFire() || this.hurtTime > 0) {
			return false;
		}
		BlockPos baixo = BlockPos.containing(this.getX(), this.getY() - 0.05, this.getZ());
		return !this.level().getBlockState(baixo).getCollisionShape(this.level(), baixo).isEmpty();
	}

	public boolean voandoDireto() {
		return this.voandoDireto;
	}

	public GoalSelector metas() {
		return this.goalSelector;
	}

	/** Pousada no destino da volta (o poleiro, ou a borda que o substitui)? */
	public boolean pousada() {
		return this.pousada;
	}

	/** A janela da noite dela está aberta aqui (o relógio, a bolha, o Pacífico)? */
	public boolean janelaAberta() {
		Boolean bolha = bolhaDosTestes;
		if (bolha == null) {
			return EstadoDaEstatua.acordada(this);
		}
		return EstadoDaEstatua.acordada(this.getUUID().hashCode(), NoiteDoNether.relogioDe(this.level()), bolha,
				this.level().getDifficulty() == Difficulty.PEACEFUL);
	}

	private void maquina() {
		Estado e = this.estado();
		switch (e) {
			case PEDRA -> {
				// o relógio a cada 10 tiques (escalonado pelo UUID): o acordar atrasa no máximo meio segundo
				if ((this.tickCount + this.getUUID().hashCode()) % 10 == 0 && this.janelaAberta()) {
					this.setEstado(Estado.ACORDANDO);
					this.playSound(SonsDasNovas.som("gargula.acordar"), 1.0F, 1.0F);
				}
			}
			case ACORDANDO -> {
				if (this.tiquesNoEstado >= TRANSICAO) {
					this.setEstado(Estado.ACORDADA);
					this.semAlvo = 0;
					// acorda no poleiro: pousada nele, vigiando
					this.voltaIniciada = true;
					this.pousada = true;
					this.destinoDaVolta = this.poleiro;
				}
			}
			case ACORDADA -> {
				if (!this.janelaAberta()) {
					this.pousarEPetrificar();
				} else if (EstadoDaEstatua.horaDeVoltar(this.getUUID().hashCode(), NoiteDoNether.relogioDe(this.level()))) {
					this.iniciarVolta(true);
				} else {
					this.cacar();
				}
			}
			case VOLTANDO -> {
				if (!this.janelaAberta()) {
					if (this.pousada) {
						this.segurarNoPouso();
						if (this.onGround()) {
							this.petrificar();
						}
					} else {
						this.pousarEPetrificar();
					}
				} else {
					this.voltar();
				}
			}
			case PETRIFICANDO -> {
				this.voandoDireto = false;
				this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
				if (this.tiquesNoEstado >= TRANSICAO) {
					this.setEstado(Estado.PEDRA);
				}
			}
		}
	}

	private void petrificar() {
		this.voandoDireto = false;
		this.setTarget(null);
		this.setEstado(Estado.PETRIFICANDO);
		this.playSound(SonsDasNovas.som("gargula.petrificar"), 1.0F, 1.0F);
	}

	/** A janela acabou fora do pouso: a gravidade de volta, cai a prumo e petrifica só com os pés no chão (3.6: nada flutuando). */
	private void pousarEPetrificar() {
		this.voandoDireto = false;
		this.setTarget(null);
		this.getNavigation().stop();
		this.setNoGravity(false);
		this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
		if (this.onGround()) {
			this.petrificar();
		}
	}

	// ---------------------------------------------------------------- a caça

	private boolean entidadesRodando(BlockPos p) {
		return this.level() instanceof ServerLevel sl && sl.isPositionEntityTicking(p);
	}

	/** Quantas outras gárgulas caçam este jogador agora. */
	private int cacando(Player p) {
		return this.level().getEntitiesOfClass(Gargula.class, p.getBoundingBox().inflate(64.0), g -> g != this && g.getTarget() == p).size();
	}

	private static double noPlano(Vec3 a, Vec3 b) {
		return Math.hypot(a.x - b.x, a.z - b.z);
	}

	/**
	 * O olho DEBRUÇADO: o olho dela 0,6 bloco para o lado do jogador (ela se inclina sobre a beirada). Do meio do bloco do poleiro, a linha para
	 * um jogador perto do pé do prédio passaria pelo próprio bloco em que ela pisa (a 40 de altura, a 8 do pé, a linha corta o topo do bloco a
	 * 0,28 do meio): a estátua da beirada não veria ninguém lá embaixo.
	 */
	private Vec3 debrucada(Player p) {
		Vec3 olho = this.getEyePosition();
		double dx = p.getX() - this.getX(), dz = p.getZ() - this.getZ();
		double d = Math.hypot(dx, dz);
		return d < 1.0E-3 ? olho : olho.add(dx / d * 0.6, 0.0, dz / d * 0.6);
	}

	@Nullable
	private Player procurar() {
		Player melhor = null;
		double menor = Double.MAX_VALUE;
		for (Player p : this.level().players()) {
			if (!Percepcao.alvoValido(p)) {
				continue;
			}
			double d = noPlano(this.position(), p.position());
			if (d > ParametrosDaGargula.ALVO_NO_PLANO || d >= menor) {
				continue;
			}
			if (!Percepcao.linhaLivre(this, this.debrucada(p), p.getEyePosition()) || LuzQueAfasta.afasta(p, this)
					|| !this.entidadesRodando(p.blockPosition()) || this.cacando(p) >= ParametrosDaGargula.POR_JOGADOR) {
				continue;
			}
			melhor = p;
			menor = d;
		}
		return melhor;
	}

	private void largar() {
		this.setTarget(null);
		this.tentando = 0;
		this.destinoDoRecuo = null;
		this.descansoAte = this.tickCount + ParametrosDaGargula.DESCANSO;
	}

	private double comFreio(double v) {
		return LuzQueAfasta.comFreio(v, LuzQueAfasta.luzNosPes(this), LuzQueAfasta.freio(this.getUUID()));
	}

	/** Voa pela velocidade direta neste tique, virada para onde vai. */
	private void voar(Vec3 v) {
		this.voandoDireto = true;
		this.getNavigation().stop();
		this.setNoGravity(true);
		this.setDeltaMovement(v);
		if (v.x * v.x + v.z * v.z > 0.0025) {
			float y = ContaDoPlanar.yaw(v.x, v.z);
			this.setYRot(y);
			this.setYBodyRot(y);
		}
		if (this.tickCount % 30 == 0) {
			this.playSound(SonsDasNovas.som("gargula.asa"), 0.6F, 1.0F);
		}
	}

	private void cacar() {
		LivingEntity alvo = this.getTarget();
		if (alvo != null && (!Percepcao.alvoValido(alvo) || noPlano(this.position(), alvo.position()) > ParametrosDaGargula.ALVO_NO_PLANO * 1.5)) {
			this.largar();
			alvo = null;
		}
		if (alvo == null && this.tickCount % ParametrosDaGargula.PROCURA_A_CADA == 0 && this.tickCount >= this.descansoAte) {
			Player p = this.procurar();
			if (p != null) {
				this.setTarget(p);
				this.tentando = 0;
				this.voltaIniciada = false;
				this.pousada = false;
				alvo = p;
			}
		}
		if (!(alvo instanceof Player p)) {
			// sem alvo: volta ao poleiro e vigia; com 60 s, a volta de verdade
			this.semAlvo++;
			if (this.semAlvo >= ParametrosDaGargula.SEM_ALVO) {
				this.iniciarVolta(true);
			} else {
				if (!this.voltaIniciada) {
					this.iniciarVolta(false);
				}
				this.voltar();
			}
			return;
		}
		this.semAlvo = 0;
		this.tentando++;
		if (this.tentando > ParametrosDaGargula.SEM_ALCANCAR) {
			this.largar();
			return;
		}
		// a B9: o alvo num chunk sem as entidades rodando
		if (!this.entidadesRodando(p.blockPosition())) {
			this.largar();
			this.iniciarVolta(true);
			return;
		}
		// a luz (3.7): o recuo e a espera
		if (this.tickCount < this.esperaAte) {
			if (this.destinoDoRecuo != null && this.position().distanceTo(this.destinoDoRecuo) > 0.5) {
				Vec3 d = this.destinoDoRecuo.subtract(this.position());
				this.voar(d.scale(Math.min(1.0, ParametrosDaGargula.PLANAR / d.length())));
			} else {
				this.voar(Vec3.ZERO);
			}
			this.getLookControl().setLookAt(p, 30.0F, 30.0F);
			return;
		}
		if (LuzQueAfasta.afasta(p, this)) {
			double r = ParametrosDaGargula.recuo(this.getUUID());
			Vec3 longe = LuzQueAfasta.longeDaLuz(this.position(), p.position(), noPlano(this.position(), p.position()) + r);
			this.destinoDoRecuo = new Vec3(longe.x, Math.max(this.getY(), p.getY() + 3.0) + 1.0, longe.z);
			this.esperaAte = this.tickCount + ParametrosDaGargula.espera(this.getUUID());
			return;
		}
		// o golpe ou o planar
		double hd = noPlano(this.position(), p.position());
		double dy = this.getY() - p.getY();
		if (hd <= ParametrosDaGargula.GOLPE_NO_PLANO && Math.abs(dy) <= ParametrosDaGargula.GOLPE_NA_ALTURA) {
			Vec3 junto = p.position().add(0.0, 0.4, 0.0).subtract(this.position());
			this.voar(hd > 1.2 ? junto.scale(0.08) : new Vec3(0.0, junto.y * 0.08, 0.0));
			this.getLookControl().setLookAt(p, 30.0F, 30.0F);
			if (this.tickCount - this.ultimoGolpe >= GOLPE_A_CADA_TIQUES && Percepcao.linhaDoGolpe(this, p)) {
				this.ultimoGolpe = this.tickCount;
				this.swing(InteractionHand.MAIN_HAND);
				if (this.doHurtTarget(p)) {
					this.tentando = 0;
					this.playSound(SonsDasNovas.som("gargula.golpe"), 1.0F, 1.0F);
				}
			}
			return;
		}
		// o ponto do ataque: perto dele, do lado dela, na altura do peito
		double fx = (this.getX() - p.getX()) / Math.max(hd, 1.0E-3);
		double fz = (this.getZ() - p.getZ()) / Math.max(hd, 1.0E-3);
		Vec3 ponto = new Vec3(p.getX() + fx * 1.2, p.getY() + 0.4, p.getZ() + fz * 1.2);
		if (!this.entidadesRodando(BlockPos.containing(ponto))) {
			this.largar();
			this.iniciarVolta(true);
			return;
		}
		if (!ContaDoPlanar.emEspiral(this.position(), ponto)
				&& !Percepcao.linhaSemColisao(this, this.position().add(0.0, 0.8, 0.0), ponto.add(0.0, 0.4, 0.0))) {
			// sem a linha livre: a navegação do voo
			this.voandoDireto = false;
			if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
				this.getNavigation().moveTo(p, 1.0);
			}
			return;
		}
		Vec3 v = ContaDoPlanar.passo(this.position(), ponto, this.comFreio(ParametrosDaGargula.PLANAR),
				ParametrosDaGargula.raioDaEspiral(this.getUUID()), ParametrosDaGargula.horario(this.getUUID()));
		if (this.horizontalCollision) {
			v = v.add(0.0, ParametrosDaGargula.SUBIDA, 0.0);
		}
		this.voar(v);
	}

	// ---------------------------------------------------------------- a volta, o pouso e a vigia

	private boolean firme(BlockPos p) {
		Level l = this.level();
		BlockPos baixo = p.below();
		return l.getBlockState(baixo).isFaceSturdy(l, baixo, Direction.UP) && l.getBlockState(p).getCollisionShape(l, p).isEmpty()
				&& l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty();
	}

	private boolean escuro(BlockPos p) {
		return !LuzQueAfasta.naLuz(this.level().getBrightness(LightLayer.BLOCK, p));
	}

	/** A borda mais perto do poleiro, a até {@code raio}: firme (e escura, se pedido). */
	@Nullable
	private BlockPos borda(BlockPos centro, int raio, boolean escura) {
		BlockPos melhor = null;
		double menor = Double.MAX_VALUE;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int dy = -raio; dy <= raio; dy++) {
			for (int dx = -raio; dx <= raio; dx++) {
				for (int dz = -raio; dz <= raio; dz++) {
					double d = dx * dx + dy * dy + dz * dz;
					if (d >= menor || d > raio * raio) {
						continue;
					}
					m.set(centro.getX() + dx, centro.getY() + dy, centro.getZ() + dz);
					if (this.firme(m) && (!escura || this.escuro(m))) {
						melhor = m.immutable();
						menor = d;
					}
				}
			}
		}
		return melhor;
	}

	/** O destino da volta: o poleiro; sumido, a borda firme a até 6; aceso, a borda escura a até 8; sem nenhuma, nulo (o chão). */
	@Nullable
	BlockPos destinoDaVolta() {
		BlockPos p = this.poleiro;
		if (p == null) {
			return null;
		}
		if (!this.firme(p)) {
			return this.borda(p, ParametrosDaGargula.BORDA_FIRME, false);
		}
		if (!this.escuro(p)) {
			return this.borda(p, ParametrosDaGargula.BORDA_ESCURA, true);
		}
		return p;
	}

	private void iniciarVolta(boolean deVerdade) {
		if (deVerdade) {
			this.setEstado(Estado.VOLTANDO);
			this.setTarget(null);
		}
		BlockPos d = this.destinoDaVolta();
		// já pousada no mesmo destino (a vigia no poleiro): fica
		boolean fica = this.voltaIniciada && this.pousada && d != null && d.equals(this.destinoDaVolta);
		this.voltaIniciada = true;
		this.destinoDaVolta = d;
		if (fica) {
			return;
		}
		this.pousada = false;
		this.fase = SUBIR;
		this.aMais = 0.0;
		this.tiquesNaVolta = 0;
	}

	private void segurarNoPouso() {
		this.voandoDireto = false;
		this.setNoGravity(false);
		this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
		if (this.destinoDaVolta != null && this.destinoDaVolta.equals(this.poleiro)) {
			this.setYRot(this.giroDoPoleiro);
			this.setYBodyRot(this.giroDoPoleiro);
		}
	}

	private void chegar(Vec3 centro) {
		this.setPos(centro.x, this.destinoDaVolta.getY(), centro.z);
		this.setDeltaMovement(Vec3.ZERO);
		this.voandoDireto = false;
		this.setNoGravity(false);
		this.getNavigation().stop();
		this.pousada = true;
		this.segurarNoPouso();
	}

	/** A volta (3.5): sobe reto, vai em linha reta acima do destino, desce no bloco; com 40 s, a navegação do voo. Pousada, vigia. */
	private void voltar() {
		if (this.pousada) {
			this.segurarNoPouso();
			// a vigia: a cabeça segue o jogador perto
			Player perto = this.level().getNearestPlayer(this, 16.0);
			if (perto != null && Percepcao.alvoValido(perto)) {
				this.getLookControl().setLookAt(perto, 20.0F, 20.0F);
			}
			return;
		}
		this.tiquesNaVolta++;
		BlockPos d = this.destinoDaVolta;
		if (d == null) {
			// nenhuma borda: pousa no chão onde está
			this.voandoDireto = false;
			this.setNoGravity(false);
			this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
			if (this.onGround()) {
				this.pousada = true;
			}
			return;
		}
		Vec3 centro = new Vec3(d.getX() + 0.5, d.getY(), d.getZ() + 0.5);
		double h = noPlano(this.position(), centro);
		if (this.fase != DESCER && this.tiquesNaVolta > ParametrosDaGargula.VOLTA_PELA_NAVEGACAO) {
			if (h < 0.6 && this.getY() >= d.getY() - 0.1 && this.getY() < d.getY() + 4.0) {
				this.getNavigation().stop();
				this.fase = DESCER;
			} else {
				this.voandoDireto = false;
				if (this.tickCount % 20 == 0 || this.getNavigation().isDone()) {
					this.getNavigation().moveTo(centro.x, d.getY() + 1.0, centro.z, 1.0);
				}
				return;
			}
		}
		double topo = d.getY() + ParametrosDaGargula.ACIMA_DO_POLEIRO + this.aMais;
		Vec3 v;
		switch (this.fase) {
			case SUBIR -> {
				v = new Vec3(0.0, ParametrosDaGargula.SUBIDA, 0.0);
				if (this.getY() >= topo || h < 0.3 && this.getY() >= d.getY()) {
					this.fase = h < 0.3 ? DESCER : IR;
				}
			}
			case IR -> {
				if (this.horizontalCollision) {
					this.aMais = Math.min(this.aMais + ParametrosDaGargula.SOBE_NA_BATIDA, ParametrosDaGargula.SOBE_NO_MAXIMO);
					this.fase = SUBIR;
					v = new Vec3(0.0, ParametrosDaGargula.SUBIDA, 0.0);
				} else if (h < 0.3) {
					this.fase = DESCER;
					v = Vec3.ZERO;
				} else {
					double s = Math.min(this.comFreio(ParametrosDaGargula.PLANAR), h);
					double vy = Math.max(-0.1, Math.min(0.1, topo - this.getY()));
					v = new Vec3((centro.x - this.getX()) / h * s, vy, (centro.z - this.getZ()) / h * s);
				}
			}
			default -> {
				v = new Vec3((centro.x - this.getX()) * 0.5, -ParametrosDaGargula.DESCIDA_NO_POLEIRO, (centro.z - this.getZ()) * 0.5);
				if (this.getY() <= d.getY() + 0.05 || this.onGround() && this.getY() < d.getY() + 0.6) {
					this.chegar(centro);
					return;
				}
			}
		}
		this.voar(v);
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
		this.voltaIniciada = false;
		this.pousada = false;
		this.setTarget(null);
	}
}
