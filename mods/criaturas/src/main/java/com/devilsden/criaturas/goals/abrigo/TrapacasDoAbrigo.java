package com.devilsden.criaturas.goals.abrigo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * AS TRAPAÇAS QUE ELA DESFAZ CAVANDO (a V4, pacote 2; o plano da Alpha, 2.1 "A noite como jogo"; a lista, F):
 * <ul>
 * <li><b>o buraco e o túnel</b> (da N2): sem caminho até o alvo e sem brecha posta para roer (o tampão sem marca ou duro, o túnel de 1 de
 * altura onde a caixa dela não cabe), a ≤ 10 blocos dele: ela cava e sai na célula livre mais perto dele, ou no chão a ≤ 2 blocos dele,
 * com o som de terra antes ({@link LugaresDeSair#pertoDoAlvo}). O "sem brecha" é o {@code semPlanoEm} que o {@code RoerOAbrigo} arma, e o
 * sem plano PELO CALOR (passageiro: o calor fecha a brecha só enquanto queima) não o arma (22/11/2026; decidido pela causa, a mesma busca
 * com as fogueiras apagadas, na 7ª onda da revisão: {@code PlanoDaBrecha.motivoSemCalor});</li>
 * <li><b>as flechas do alto</b> (qualquer noite): ferida por um projétil do alvo que ela não alcança, ela se enterra e sai do outro lado
 * dele ({@link LugaresDeSair#doOutroLado}).</li>
 * </ul>
 * Uma espera de 10 s entre um enterrar e outro. Prioridade 2; uma vez por gatilho (o enterrar segue sozinho).
 */
public class TrapacasDoAbrigo extends Goal {
	/** A distância máxima para cavar até o alvo. */
	public static final double PERTO_PARA_CAVAR = 10.0;
	/** A espera entre um enterrar e outro (10 s). */
	public static final int ESPERA = 200;
	/** Quanto tempo sumida (o cavar e as flechas). */
	public static final int SUMIDA = 30;

	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	@Nullable
	private BlockPos destino;
	@Nullable
	private AvisosDoAbrigo.Tipo motivo;
	private long proximaOlhada;

	public TrapacasDoAbrigo(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (!(this.c.level() instanceof ServerLevel level) || !MetasDoAbrigo.cacando(this.c) || PonteDaEntidade.enterrando(this.c)) {
			return false;
		}
		long agora = level.getGameTime();
		if (agora < this.proximaOlhada || agora - this.estado.ultimaToca < ESPERA) {
			return false;
		}
		this.proximaOlhada = agora + 10;
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		if (alvo == null) {
			return false;
		}
		this.destino = null;
		this.motivo = null;
		if (this.feridaPorFlechaDoAlvo(alvo) && !MetasDoAbrigo.alcanca(this.c, alvo.blockPosition())) {
			// ferida pelo projétil dele, ela sente de onde veio: o atirador
			this.destino = LugaresDeSair.doOutroLado(level, this.c, alvo);
			this.motivo = AvisosDoAbrigo.Tipo.FLECHAS;
		} else if (PonteDaEntidade.noite(this.c) >= 2 && agora - this.estado.semPlanoEm <= 40) {
			// o cavar vai até onde ela ACHA que ele está (a revisão independente, 21/11/2026: não ao lugar de verdade)
			Vec3 ponto = MetasDoAbrigo.ondeEle(this.c);
			if (ponto != null && this.c.distanceToSqr(ponto) <= PERTO_PARA_CAVAR * PERTO_PARA_CAVAR
					&& !MetasDoAbrigo.alcanca(this.c, BlockPos.containing(ponto))) {
				this.destino = LugaresDeSair.pertoDoAlvo(level, this.c, ponto, alvo, true);
				this.motivo = AvisosDoAbrigo.Tipo.CAVAR;
			}
		}
		return this.destino != null;
	}

	/** Ferida agora há pouco (≤ 1 s) por um projétil do próprio alvo. */
	private boolean feridaPorFlechaDoAlvo(LivingEntity alvo) {
		DamageSource fonte = this.c.getLastDamageSource();
		return fonte != null && fonte.is(DamageTypeTags.IS_PROJECTILE) && fonte.getEntity() == alvo
				&& this.c.tickCount - this.c.getLastHurtByMobTimestamp() <= 20;
	}

	@Override
	public boolean canContinueToUse() {
		return false;
	}

	@Override
	public void start() {
		if (this.destino == null || this.motivo == null) {
			return;
		}
		if (!PonteDaEntidade.enterrarEVoltar(this.c, SUMIDA, this.destino)) {
			return;
		}
		this.estado.ultimaToca = this.c.level().getGameTime();
		if (this.motivo == AvisosDoAbrigo.Tipo.FLECHAS) {
			this.estado.flechas++;
		} else {
			this.estado.cavadas++;
		}
		AvisosDoAbrigo.avisar(this.c, this.motivo, this.destino, SUMIDA);
	}
}
