package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * A BUSCA PELO SOM (a V4, pacote 1, a família V-e; o plano da Alpha, 2.1 "A noite como jogo", item 1; a {@code lista-v4p1.md}, M-03): na
 * fase PROCURA, ela vai à pista (o que ouviu, a região que o diretor apontou, o último ponto em que o viu) e procura em volta, em pontos a 4
 * a 10 blocos, de 3 a 6 s cada. Não para: só achar o jogador (a percepção a põe na CACA), o atordoado ou o amanhecer. A pista nova a manda
 * direto ao ponto novo. A paciente espera parada antes de começar.
 */
public final class MetaDaBusca extends Goal {
	public static final double EM_VOLTA_MIN = 4.0;
	public static final double EM_VOLTA_MAX = 10.0;
	public static final int PONTO_MIN = 60;
	public static final int PONTO_MAX = 120;

	private final CriaturaDoVirus c;
	private long trocaEm;
	private boolean chegouNaPista;

	public MetaDaBusca(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.c.caca().livre() && this.c.fase() == Fase.PROCURA;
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
		this.trocaEm = 0;
		this.chegouNaPista = false;
	}

	@Override
	public void stop() {
		this.c.caca().pararANavegacao();
	}

	@Override
	public void tick() {
		Caca caca = this.c.caca();
		long t = this.c.level().getGameTime();
		RandomSource r = this.c.getRandom();
		if (caca.esperando()) {
			this.c.caca().pararANavegacao();
			return;
		}
		Vec3 pista = caca.pista();
		double modificador = caca.modificador(caca.numeros().busca());
		if (caca.pegarPistaNova() && pista != null) {
			// a pista nova: direto ao ponto
			this.chegouNaPista = false;
			this.c.getNavigation().moveTo(pista.x, pista.y, pista.z, modificador);
			this.trocaEm = t + PONTO_MAX * 2;
			return;
		}
		if (pista == null) {
			// sem pista nenhuma: procura em volta de onde está
			pista = this.c.position();
			this.chegouNaPista = true;
		}
		boolean parada = this.c.getNavigation().isDone();
		if (!this.chegouNaPista && (parada || this.c.position().distanceToSqr(pista) < 4.0)) {
			this.chegouNaPista = true;
			this.trocaEm = t;
		}
		if (this.chegouNaPista) {
			if (parada || t >= this.trocaEm) {
				double angulo = r.nextDouble() * Math.PI * 2.0;
				double d = EM_VOLTA_MIN + r.nextDouble() * (EM_VOLTA_MAX - EM_VOLTA_MIN);
				this.c.getNavigation().moveTo(pista.x + Math.cos(angulo) * d, pista.y, pista.z + Math.sin(angulo) * d, modificador);
				this.trocaEm = t + PONTO_MIN + r.nextInt(PONTO_MAX - PONTO_MIN + 1);
			}
		} else if (t >= this.trocaEm) {
			this.c.getNavigation().moveTo(pista.x, pista.y, pista.z, modificador);
			this.trocaEm = t + PONTO_MAX;
		}
	}
}
