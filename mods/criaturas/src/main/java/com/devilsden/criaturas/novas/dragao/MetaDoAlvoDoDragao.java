package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.dragao.ParametrosDoDragao.*;

import java.util.EnumSet;

import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

/**
 * O ALVO DO DRAGÃO (a especificação 08, 2.1): o jogador em sobrevivência mais perto a até 64 blocos NO PLANO (a altura não conta: ele voa
 * a 20 a 40 sobre o chão), revisto a cada 20 tiques; perde o alvo a 96 no plano, ou quando o jogador deixa de ser alvo (morto, criativo,
 * espectador: a {@link Percepcao#alvoValido}). Só o jogador: os pesadelos e os mobs do Nether nunca são alvo (a seção 5).
 */
final class MetaDoAlvoDoDragao extends Goal {
	private final DragaoDeformado dragao;
	private int proxima;

	MetaDoAlvoDoDragao(DragaoDeformado dragao) {
		this.dragao = dragao;
		this.setFlags(EnumSet.of(Goal.Flag.TARGET));
	}

	static double planoAoQuadrado(LivingEntity a, LivingEntity b) {
		double dx = a.getX() - b.getX();
		double dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz;
	}

	/** O alvo de agora ainda serve (vivo, em sobrevivência, a até 96 no plano, no mesmo mundo)? */
	static boolean serve(DragaoDeformado d, @Nullable LivingEntity alvo) {
		return alvo instanceof Player && Percepcao.alvoValido(alvo) && alvo.level() == d.level()
				&& planoAoQuadrado(d, alvo) <= ALVO_PERDE * ALVO_PERDE;
	}

	@Nullable
	private Player maisPerto() {
		Player melhor = null;
		double d2 = ALVO_PLANO * ALVO_PLANO;
		for (Player p : this.dragao.level().players()) {
			if (!Percepcao.alvoValido(p)) {
				continue;
			}
			double x = planoAoQuadrado(this.dragao, p);
			if (x <= d2) {
				d2 = x;
				melhor = p;
			}
		}
		return melhor;
	}

	@Override
	public boolean canUse() {
		if (this.proxima-- > 0) {
			return false;
		}
		this.proxima = ALVO_REVISAO;
		Player p = this.maisPerto();
		if (p == null) {
			return false;
		}
		this.dragao.setTarget(p);
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		return serve(this.dragao, this.dragao.getTarget());
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (this.proxima-- > 0) {
			return;
		}
		this.proxima = ALVO_REVISAO;
		Player p = this.maisPerto();
		if (p != null && p != this.dragao.getTarget() && this.dragao.fase() != DragaoDeformado.Fase.MERGULHO) {
			this.dragao.setTarget(p);
		}
	}

	@Override
	public void stop() {
		this.dragao.setTarget(null);
	}
}
