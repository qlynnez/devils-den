package com.devilsden.criaturas.novas.anjo;

import java.util.EnumSet;

import com.devilsden.criaturas.novas.comum.SonsDasNovas;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

/**
 * AS METAS DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seções 4.2 e 4.5; a frente {@code novo-anjo}).
 * <ul>
 * <li>o ALVO ({@link #reverAlvo}): o jogador em sobrevivência mais perto, a até 40 no plano, revisto a cada 20 tiques; ele não precisa ver
 * o jogador (o anjo "sente"); perde o alvo a 64. Roda no {@code tick} da entidade, FORA das metas do jogo: o anjo congelado fica sem IA (o
 * {@code isImmobile}), e o alvo tem de existir para a conta do olhar rodar;</li>
 * <li>a {@link MetaDoAnjo} (2): anda até o alvo (a navegação do chão, sem abrir porta) e golpeia a até 1,6, a cada 25 tiques, com a linha
 * COLLIDER livre. Só roda descongelado (o jogo não chama as metas do {@code isImmobile}): olhado de frente, ele não anda nem golpeia.</li>
 * </ul>
 * A luz não entra em nada daqui: só o olhar o para.
 */
public final class MetasDoAnjo {
	private MetasDoAnjo() {
	}

	public static void registrar(AnjoAdormecido anjo) {
		anjo.goalSelector().addGoal(2, new MetaDoAnjo(anjo));
	}

	/** O relatório do {@code /dd novas olhar} (o orçamento e o relógio do olhar). */
	public static String relatorioDoOlhar() {
		return OrcamentoDoOlhar.relatorio();
	}

	// ---------------------------------------------------------------- o alvo

	/** A distância no plano ao quadrado. */
	static double plano2(LivingEntity a, LivingEntity b) {
		double dx = a.getX() - b.getX();
		double dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz;
	}

	/** Revê o alvo: segura o que vale a até 64; senão, o jogador em sobrevivência mais perto a até 40 no plano (ou nenhum). */
	public static void reverAlvo(AnjoAdormecido anjo) {
		LivingEntity atual = anjo.getTarget();
		if (atual != null && (!Percepcao.alvoValido(atual) || atual.level() != anjo.level()
				|| plano2(anjo, atual) > ParametrosDoAnjo.PERDE * ParametrosDoAnjo.PERDE)) {
			atual = null;
		}
		if (atual == null) {
			atual = maisPerto(anjo);
		}
		anjo.setTarget(atual);
	}

	@Nullable
	static Player maisPerto(AnjoAdormecido anjo) {
		Player melhor = null;
		double d = ParametrosDoAnjo.ALVO_ATE * ParametrosDoAnjo.ALVO_ATE;
		for (Player p : anjo.level().players()) {
			if (!Percepcao.alvoValido(p)) {
				continue;
			}
			double q = plano2(anjo, p);
			if (q <= d && Math.abs(p.getY() - anjo.getY()) <= ParametrosDoAnjo.PERDE) {
				d = q;
				melhor = p;
			}
		}
		return melhor;
	}

	// ---------------------------------------------------------------- o andar e o golpe

	/** O andar e o golpe (só descongelado: o jogo não roda as metas do anjo imóvel). */
	static final class MetaDoAnjo extends Goal {
		private final AnjoAdormecido anjo;
		private int caminho;
		private int espera;

		MetaDoAnjo(AnjoAdormecido anjo) {
			this.anjo = anjo;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity alvo = this.anjo.getTarget();
			return alvo != null && alvo.isAlive() && this.anjo.estado() == AnjoAdormecido.Estado.ACORDADO && !this.anjo.comoPedra()
					&& !this.anjo.congelado();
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
			this.caminho = 0;
		}

		@Override
		public void stop() {
			this.anjo.getNavigation().stop();
		}

		@Override
		public void tick() {
			LivingEntity alvo = this.anjo.getTarget();
			if (alvo == null) {
				return;
			}
			this.anjo.getLookControl().setLookAt(alvo, 30.0F, 30.0F);
			double d2 = plano2(this.anjo, alvo);
			double golpe = ParametrosDoAnjo.GOLPE_ATE;
			if (d2 > (golpe * 0.8) * (golpe * 0.8)) {
				if (--this.caminho <= 0) {
					this.caminho = ParametrosDoAnjo.CAMINHO_A_CADA;
					this.anjo.getNavigation().moveTo(alvo, 1.0);
				}
			} else {
				this.anjo.getNavigation().stop();
			}
			if (this.espera > 0) {
				this.espera--;
			}
			if (this.espera <= 0 && d2 <= golpe * golpe && Math.abs(alvo.getY() - this.anjo.getY()) < 2.5
					&& Percepcao.linhaDoGolpe(this.anjo, alvo)) {
				this.espera = ParametrosDoAnjo.GOLPE_A_CADA;
				this.anjo.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
				if (this.anjo.doHurtTarget(alvo)) {
					this.anjo.level().playSound(null, this.anjo.getX(), this.anjo.getY(), this.anjo.getZ(), SonsDasNovas.som("anjo.golpe"),
							SoundSource.HOSTILE, 1.0F, 0.8F + this.anjo.getRandom().nextFloat() * 0.2F);
				}
			}
		}
	}
}
