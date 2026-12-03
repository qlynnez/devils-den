package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.EnumSet;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.NoiteDoNether.Estado;
import com.devilsden.terra.NoiteDoNether.Info;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A META DA NOITE DO WITHER SKELETON E DO GHAST (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 3.4 e 3.7). Os dois são de
 * {@code GoalSelector}: a meta entra na prioridade 0 (a {@code WrappedGoal.canBeReplacedBy}, l. 16-17, deixa a de número menor tirar a de
 * número maior: o passeio, o "rondar" e a luta de perto da prioridade 4 esperam), instalada pelo diretor no {@code ENTITY_LOAD} de todo mob
 * marcado.
 * <ul>
 * <li><b>o wither</b> (MOVE e JUMP): anda ao {@code destino} que o condutor ({@link FugaDoNether}) escreve (o abrigo, o longe do pesadelo, o
 * céu aberto da saída); chegou, para. Larga a vez quando a luta é permitida (o jogador que o feriu, o acuado);</li>
 * <li><b>o ghast</b> (MOVE), no SUBINDO: a cada 3 s, um ponto de 24 a 40 acima do chão e 32 mais longe do jogador mais perto, pelo
 * {@code MoveControl} (o caminho da {@code RandomFloatAroundGoal}, {@code Ghast} l. 331).</li>
 * </ul>
 */
public final class MetaDoAbrigoDoNether extends Goal {
	private final Mob mob;
	private final boolean ghast;
	private BlockPos indo;
	private long proximo;

	public MetaDoAbrigoDoNether(Mob mob) {
		this.mob = mob;
		this.ghast = mob instanceof Ghast;
		this.setFlags(this.ghast ? EnumSet.of(Goal.Flag.MOVE) : EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		if (!RegrasDoNether.ativo(this.mob.level())) {
			return false;
		}
		Info i = NoiteDoNether.infoSeHouver(this.mob);
		if (i == null) {
			return false;
		}
		if (this.ghast) {
			return i.estado == Estado.SUBINDO && !this.lutaPermitida();
		}
		return i.destino != null && i.estado != Estado.DIA && i.estado != Estado.SUBINDO && !this.lutaPermitida();
	}

	private boolean lutaPermitida() {
		LivingEntity alvo = this.mob.getTarget();
		return alvo != null && alvo.isAlive() && NoiteDoNether.alvoPermitido(this.mob, alvo);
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
		this.indo = null;
		this.proximo = 0;
	}

	@Override
	public void stop() {
		if (!this.ghast) {
			this.mob.getNavigation().stop();
		}
	}

	@Override
	public void tick() {
		long t = this.mob.level().getGameTime();
		if (this.ghast) {
			if (t >= this.proximo) {
				this.proximo = t + GHAST_A_CADA;
				this.subir();
			}
			return;
		}
		Info i = NoiteDoNether.infoSeHouver(this.mob);
		if (i == null || i.destino == null) {
			return;
		}
		if (NoiteDoNether.pertoDoLugar(this.mob, i.destino)) {
			this.mob.getNavigation().stop();
			return;
		}
		if (!i.destino.equals(this.indo) || (this.mob.getNavigation().isDone() && t >= this.proximo)) {
			this.indo = i.destino;
			this.proximo = t + SEGUNDO;
			this.mob.getNavigation().moveTo(i.destino.getX() + 0.5, i.destino.getY(), i.destino.getZ() + 0.5, i.velocidadeAgora);
		}
	}

	/**
	 * O ghast: sobe e se afasta do jogador mais perto. A revisão de 03/12/2026 (o roteiro do pânico: na metrópole o ghast subiu 8,5 blocos e
	 * ficou parado no ar 900 tiques, no SUBINDO): o {@code GhastMoveControl} (l. 204-231) anda em linha reta e, se a caixa dele bate em algo no
	 * caminho, passa a WAIT e para. Agora o ponto só vale se a linha reta estiver livre (a mesma conta do jogo, {@link #livre}); senão, os
	 * desvios de 45 em 45 graus, depois a subida reta, e por fim subidas menores. O chão é o mais alto da linha (a cada 4 blocos), não só o
	 * das duas pontas.
	 */
	private void subir() {
		Player j = this.mob.level().getNearestPlayer(this.mob, -1.0);
		double dx;
		double dz;
		if (j != null) {
			dx = this.mob.getX() - j.getX();
			dz = this.mob.getZ() - j.getZ();
		} else {
			dx = this.mob.getRandom().nextDouble() - 0.5;
			dz = this.mob.getRandom().nextDouble() - 0.5;
		}
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d < 1.0E-3) {
			dx = 1.0;
			dz = 0.0;
			d = 1.0;
		}
		double ang = Math.atan2(dz / d, dx / d);
		int subida = GHAST_SUBIDA_MIN + Math.floorMod(this.mob.getUUID().hashCode(), GHAST_SUBIDA_MAX - GHAST_SUBIDA_MIN + 1);
		int teto = this.mob.level().getMaxBuildHeight() - 8;
		double[] desvios = {0.0, Math.PI / 4, -Math.PI / 4, Math.PI / 2, -Math.PI / 2, 3 * Math.PI / 4, -3 * Math.PI / 4};
		for (double dv : desvios) {
			double x = this.mob.getX() + Math.cos(ang + dv) * GHAST_LONGE;
			double z = this.mob.getZ() + Math.sin(ang + dv) * GHAST_LONGE;
			double y = Math.min(teto, this.chaoDaLinha(x, z) + subida);
			if (this.livre(x, y, z)) {
				this.mob.getMoveControl().setWantedPosition(x, y, z, 1.0);
				return;
			}
		}
		// a subida reta, de cima para baixo
		int chao = this.chaoDaLinha(this.mob.getX(), this.mob.getZ());
		for (double y = Math.min(teto, chao + subida); y > this.mob.getY() + 2.0; y -= 4.0) {
			if (this.livre(this.mob.getX(), y, this.mob.getZ())) {
				this.mob.getMoveControl().setWantedPosition(this.mob.getX(), y, this.mob.getZ(), 1.0);
				return;
			}
		}
		// nada livre (debaixo de um teto): o 1º ponto, como antes
		double x = this.mob.getX() + Math.cos(ang) * GHAST_LONGE;
		double z = this.mob.getZ() + Math.sin(ang) * GHAST_LONGE;
		this.mob.getMoveControl().setWantedPosition(x, Math.min(teto, this.chaoDaLinha(x, z) + subida), z, 1.0);
	}

	/** O chão mais alto (o MOTION_BLOCKING) na linha do ghast até (x, z), a cada 4 blocos. */
	private int chaoDaLinha(double x, double z) {
		double dx = x - this.mob.getX();
		double dz = z - this.mob.getZ();
		int passos = Math.max(1, Mth.ceil(Math.sqrt(dx * dx + dz * dz) / 4.0));
		int chao = this.mob.level().getMinBuildHeight();
		for (int k = 0; k <= passos; k++) {
			double f = (double) k / passos;
			chao = Math.max(chao, this.mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.mob.getX() + dx * f),
					Mth.floor(this.mob.getZ() + dz * f)));
		}
		return chao;
	}

	/** A linha reta até o ponto está livre para a caixa do ghast (a conta do {@code GhastMoveControl.canReach}, l. 220-231)? */
	boolean livre(double x, double y, double z) {
		Vec3 v = new Vec3(x - this.mob.getX(), y - this.mob.getY(), z - this.mob.getZ());
		int n = Mth.ceil(v.length());
		Vec3 u = v.normalize();
		AABB caixa = this.mob.getBoundingBox();
		for (int k = 1; k < n; k++) {
			caixa = caixa.move(u);
			if (!this.mob.level().noCollision(this.mob, caixa)) {
				return false;
			}
		}
		return true;
	}
}
