package com.devilsden.criaturas.goals.abrigo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * O ENTERRAR PROVISÓRIO (a V4, pacote 2; até o merge com o pacote 1, que põe o {@code enterrarEVoltar(int, BlockPos)} na entidade): a pose
 * DIGGING por 2 s (o molde do Warden), sumida (invisível e invulnerável) pelos tiques pedidos, com o som de terra no destino ANTES de ela
 * sair, e o {@code emergir()} lá (o sair da terra da V0: 2,46 s invulnerável). Sem destino, sai perto do alvo e fora da vista dele.
 * <p>
 * Prioridade 0 (a única fora do 1 e 2 combinados: ela é o próprio enterrar). NO MERGE, sai do {@code MetasDoAbrigo.registrar}.
 */
public class TocaProvisoria extends Goal {
	/** O cavar antes de sumir: 2 s (o enterrar da V0 tem 40 tiques). */
	public static final int CAVANDO = 40;

	private enum Etapa {
		CAVANDO, SUMIDA
	}

	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	private Etapa etapa = Etapa.CAVANDO;
	private int tiques;
	@Nullable
	private BlockPos destino;

	public TocaProvisoria(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return this.estado.toca != null;
	}

	@Override
	public boolean canContinueToUse() {
		return this.estado.toca != null;
	}

	@Override
	public boolean isInterruptable() {
		return false;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.etapa = Etapa.CAVANDO;
		this.tiques = 0;
		this.destino = null;
		this.estado.enterrandoAgora = true;
		this.c.getNavigation().stop();
		SonsDoAbrigo.tocador().cavar(this.c.level(), this.c.blockPosition());
	}

	@Override
	public void tick() {
		EstadoDoAbrigo.Toca toca = this.estado.toca;
		if (toca == null || !(this.c.level() instanceof ServerLevel level)) {
			return;
		}
		this.tiques++;
		if (this.etapa == Etapa.CAVANDO) {
			this.c.setPose(Pose.DIGGING);
			if (this.tiques < CAVANDO) {
				return;
			}
			this.etapa = Etapa.SUMIDA;
			this.tiques = 0;
			this.c.setInvisible(true);
			this.c.setInvulnerable(true);
			this.destino = toca.destino();
			if (this.destino == null) {
				LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
				if (alvo != null) {
					this.destino = LugaresDeSair.longeForaDaVista(level, this.c, alvo, 6, 12);
				}
			}
			if (this.destino != null) {
				// o som de terra antes de ela sair (o aviso ao jogador)
				SonsDoAbrigo.tocador().terra(level, this.destino);
			}
			return;
		}
		if (this.tiques < toca.tiquesSumida()) {
			return;
		}
		if (this.destino != null) {
			this.c.moveTo(this.destino.getX() + 0.5, this.destino.getY(), this.destino.getZ() + 0.5, this.c.getYRot(), 0.0F);
			this.c.setDeltaMovement(0.0, 0.0, 0.0);
		}
		this.voltar();
		this.c.emergir();
		AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.SAIU_DA_TERRA, this.c.blockPosition(), toca.tiquesSumida());
		this.estado.toca = null;
	}

	@Override
	public void stop() {
		this.voltar();
		this.estado.toca = null;
	}

	/** Visível, ferível e de pé de novo. */
	private void voltar() {
		this.c.setInvisible(false);
		this.c.setInvulnerable(false);
		if (this.c.getPose() == Pose.DIGGING) {
			this.c.setPose(Pose.STANDING);
		}
		this.estado.enterrandoAgora = false;
	}
}
