package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Visao;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * RONDAR FORA DA VISTA, a ESPREITA (a V4, pacote 1, a família V-e; o plano da Alpha, 2.1 "A noite como jogo", item 10; a
 * {@code lista-v4p1.md}, M-04): ela anda entre pontos a até 16 blocos, fora da vista de todo jogador, de preferência no escuro (a luz de
 * bloco ≤ 7), e para nas poses de espera (3 a 8 s; a pose é da V3), olhando para o jogador que vigia. Quem chega a 6 blocos, ela caça (a
 * percepção, no {@link Caca}); o barulho a manda procurar.
 */
public final class MetaDeRondar extends Goal {
	public static final int PONTO_RAIO = 16;
	public static final int PONTO_ALTURA = 6;
	public static final int TENTATIVAS = 8;
	public static final int ESPERA_MIN = 60;
	public static final int ESPERA_MAX = 160;
	public static final int ESCURO_ATE = 7;

	private final CriaturaDoVirus c;
	private long esperaAte;
	private boolean andando;

	public MetaDeRondar(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.c.caca().livre() && this.c.fase() == Fase.ESPREITA;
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
		this.esperaAte = 0;
		this.andando = false;
	}

	@Override
	public void stop() {
		this.c.caca().pararANavegacao();
	}

	@Override
	public void tick() {
		long t = this.c.level().getGameTime();
		RandomSource r = this.c.getRandom();
		if (this.andando) {
			if (this.c.getNavigation().isDone()) {
				this.andando = false;
				this.esperaAte = t + ESPERA_MIN + r.nextInt(ESPERA_MAX - ESPERA_MIN + 1);
			}
			return;
		}
		Player vigiado = this.c.level().getNearestPlayer(this.c, 32.0);
		if (vigiado != null) {
			this.c.getLookControl().setLookAt(vigiado, 10.0F, 10.0F);
		}
		if (t < this.esperaAte) {
			return;
		}
		Vec3 ponto = this.pontoNoEscuro();
		if (ponto != null) {
			Caca caca = this.c.caca();
			this.c.getNavigation().moveTo(ponto.x, ponto.y, ponto.z, caca.modificador(caca.numeros().rondar()));
			this.andando = true;
		} else {
			this.esperaAte = t + ESPERA_MIN;
		}
	}

	/** Um ponto fora da vista de todo jogador; o escuro primeiro. */
	@Nullable
	private Vec3 pontoNoEscuro() {
		Vec3 claro = null;
		for (int i = 0; i < TENTATIVAS; i++) {
			Vec3 p = DefaultRandomPos.getPos(this.c, PONTO_RAIO, PONTO_ALTURA);
			if (p == null || vistoPorAlguem(this.c.level(), p)) {
				continue;
			}
			if (this.c.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(p)) <= ESCURO_ATE) {
				return p;
			}
			if (claro == null) {
				claro = p;
			}
		}
		return claro;
	}

	/**
	 * Algum jogador pode ter o ponto (os pés, + 0,6) na TELA? O cone largo de 80° ({@code Visao.naTela}), não os 60° do "viu de fato": ela
	 * nunca aparece no campo de visão (o integrador, 21/11/2026: com o FOV de 90 a 110 ou na tela 21:9, os 60° caem dentro da tela).
	 */
	public static boolean vistoPorAlguem(Level mundo, Vec3 p) {
		for (Player j : mundo.players()) {
			if (j instanceof ServerPlayer sp && Visao.naTela(sp, p.add(0.0, 0.6, 0.0))) {
				return true;
			}
		}
		return false;
	}
}
