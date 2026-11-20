package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * A FUGA DO FOGO (a V4, pacote 1, a família V-e; o pedido do dono: "A fraqueza dela vai ser o fogo, calor e a luz do sol",
 * {@code docs/design/03-alpha-jogavel.md:41-42}; a {@code lista-v4p1.md}, A-03): na fase FUGINDO, ela corre para longe de quem a queimou
 * (ou de onde estava), um pouco acima da velocidade da caça, até a máquina a mandar se enterrar (30 a 60 tiques). O grito é do
 * {@code CriaturaDoVirus} (o evento 101, o som da V6).
 */
public final class MetaDaFuga extends Goal {
	public static final int LONGE = 16;
	public static final double PANICO = 1.1;

	private final CriaturaDoVirus c;

	public MetaDaFuga(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.c.caca().livre() && this.c.fase() == Fase.FUGINDO;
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
		this.fugir();
	}

	@Override
	public void stop() {
		this.c.caca().pararANavegacao();
	}

	@Override
	public void tick() {
		if (this.c.getNavigation().isDone()) {
			this.fugir();
		}
	}

	private void fugir() {
		LivingEntity quem = this.c.getLastHurtByMob() != null ? this.c.getLastHurtByMob() : this.c.getTarget();
		Vec3 de = quem != null ? quem.position() : this.c.position().add(this.c.getLookAngle());
		Vec3 longe = DefaultRandomPos.getPosAway(this.c, LONGE, 7, de);
		if (longe != null) {
			Caca caca = this.c.caca();
			this.c.getNavigation().moveTo(longe.x, longe.y, longe.z, caca.modificador(caca.numeros().caca() * PANICO));
		}
	}
}
