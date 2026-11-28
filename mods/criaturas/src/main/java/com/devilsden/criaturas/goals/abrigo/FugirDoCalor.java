package com.devilsden.criaturas.goals.abrigo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * FUGIR DO CALOR (a V4, pacote 2; o plano da Alpha, 2.1 "As fraquezas": "a fogueira acesa e alimentada afasta num raio de 4 a 6 blocos
 * enquanto queima"): dentro do raio de uma fogueira acesa (o jogador a acendeu perto dela, ou ela entrou antes de a fogueira pegar), ela sai,
 * para longe da fogueira, e o caminho dela não volta ao raio enquanto a fogueira queima (o {@code AvaliadorDaCriatura}). Prioridade 1.
 */
public class FugirDoCalor extends Goal {
	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	@Nullable
	private BlockPos fogueira;
	private long proximaOlhada;

	public FugirDoCalor(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	/** A fogueira acesa em cujo raio ela está, ou null. */
	@Nullable
	public static BlockPos calorAqui(CriaturaDoVirus c) {
		FontesDeCalor fontes = NavegacaoDaCriatura.fontes(c);
		return fontes == null ? null : fontes.dentro(c.blockPosition(), CustosDoCaminho.raioDaFogueira(c.getSemente()));
	}

	@Override
	public boolean canUse() {
		long agora = this.c.level().getGameTime();
		// a encenada (o vulto, a revelação: a Q50 b, a J4) não foge no meio do olhar: o diretor a move, e ela recua do calor antes de ir
		if (agora < this.proximaOlhada || PonteDaEntidade.enterrando(this.c) || this.c.fase().parada() || !this.c.caca().livre()) {
			return false;
		}
		this.proximaOlhada = agora + 10;
		this.fogueira = calorAqui(this.c);
		return this.fogueira != null;
	}

	@Override
	public void start() {
		if (this.fogueira == null) {
			return;
		}
		int raio = CustosDoCaminho.raioDaFogueira(this.c.getSemente());
		Vec3 longe = null;
		for (int i = 0; i < 6 && longe == null; i++) {
			Vec3 p = DefaultRandomPos.getPosAway(this.c, raio + 6, 4, Vec3.atCenterOf(this.fogueira));
			if (p != null && p.distanceToSqr(Vec3.atCenterOf(this.fogueira)) > (raio + 1.0) * (raio + 1.0)) {
				longe = p;
			}
		}
		if (longe == null) {
			// para longe em linha reta
			Vec3 dela = this.c.position();
			Vec3 fora = dela.subtract(Vec3.atCenterOf(this.fogueira)).multiply(1.0, 0.0, 1.0);
			fora = fora.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : fora.normalize();
			longe = Vec3.atCenterOf(this.fogueira).add(fora.scale(raio + 3.0));
		}
		this.c.getNavigation().moveTo(longe.x, longe.y, longe.z, 1.2);
		this.estado.fugas++;
		AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.FUGIU_DO_CALOR, this.fogueira, 0);
	}

	@Override
	public boolean canContinueToUse() {
		return !this.c.getNavigation().isDone() && calorAqui(this.c) != null && this.c.caca().livre();
	}

	@Override
	public void stop() {
		this.fogueira = null;
	}
}
