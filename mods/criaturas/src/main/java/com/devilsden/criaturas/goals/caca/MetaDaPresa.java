package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * A CAÇA À PRESA (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 6.2; o dono: "os pesadelos atacam qualquer
 * criatura do Nether"): a presa que o {@link Caca} escolheu ({@link Presa}), na prioridade 3 ({@link MetasDaCaca#PRIORIDADE_PRESA}), com o
 * MOVE e o LOOK: tira o rondar e a busca (4). Vai à presa na velocidade da caça (freada na luz de bloco ≥ 8) e golpeia pelo mesmo caminho
 * do jogador: a linha do golpe, o alcance de 2,2, o intervalo de 20 a 30 tiques, o {@code doHurtTarget} (o tipo de dano
 * {@code devilsden_criaturas:criatura}). Sem o aviso nem o bote (PROPOSTA; a pergunta 13). O {@code getTarget()} NÃO muda: a mente da noite
 * vê a vaga como estava. O {@code canContinueToUse} relê a presa a cada tique (a correção dos críticos): ela larga no tique em que o jogador
 * é percebido.
 */
public final class MetaDaPresa extends Goal {
	private final CriaturaDoVirus c;
	private long proximoGolpe;
	private long proximoCaminho;

	public MetaDaPresa(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.c.caca().livre() && this.c.caca().presaVale();
	}

	@Override
	public boolean canContinueToUse() {
		return this.canUse();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.proximoCaminho = 0;
	}

	@Override
	public void stop() {
		this.c.caca().pararANavegacao();
	}

	@Override
	public void tick() {
		Mob p = this.c.caca().presa();
		if (p == null) {
			return;
		}
		long t = this.c.level().getGameTime();
		this.c.getLookControl().setLookAt(p, 30.0F, 30.0F);
		if (t >= this.proximoCaminho || this.c.getNavigation().isDone()) {
			this.proximoCaminho = t + 10;
			this.c.getNavigation().moveTo(p, this.c.caca().modificadorDaCaca());
		}
		double dist = this.c.distanceTo(p);
		if (dist <= MetaDaInvestida.ALCANCE_DO_GOLPE && t >= this.proximoGolpe && Percepcao.linhaDoGolpe(this.c, p)
				&& !this.c.caca().noRaioDaFogueira(this.c.position())) {
			this.c.swing(InteractionHand.MAIN_HAND);
			this.c.doHurtTarget(p);
			this.proximoGolpe = t + MetaDaInvestida.GOLPE_MIN + this.c.getRandom().nextInt(MetaDaInvestida.GOLPE_MAX - MetaDaInvestida.GOLPE_MIN + 1);
		}
	}
}
