package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.dragao.ParametrosDoDragao.*;

import java.util.EnumSet;

import com.devilsden.criaturas.novas.comum.LuzQueAfasta;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * O MERGULHO (a especificação 08, 2.4, itens 2 e 3, e 2.5; o molde do {@code PhantomSweepAttackGoal}): o ponto do voo é o meio do corpo do
 * alvo; a cada tique, a {@link ContaDoMergulho#fim}: a LUZ primeiro (o alvo entrou na luz de bloco ≥ 8, ou o dragão entrou no facho dele:
 * corta, e a âncora seguinte vai de 16 a 24 blocos para LONGE da luz por 10 a 20 s), depois o golpe (a caixa inflada 0,4 toca a do alvo: a
 * mordida ou o arranhão pelo {@code doHurtTarget}), a parede, o acerto ({@code hurtTime > 0}) e os 6 s. Em todo fim vem a SUBIDA: a âncora
 * a +20 a +32 sobre o alvo, na velocidade do cruzeiro (a {@link MetaDoCirculo} leva até lá e volta ao círculo).
 */
final class MetaDoMergulho extends Goal {
	private final DragaoDeformado dragao;
	private int tiques;

	MetaDoMergulho(DragaoDeformado dragao) {
		this.dragao = dragao;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return this.dragao.fase() == DragaoDeformado.Fase.MERGULHO && MetaDoAlvoDoDragao.serve(this.dragao, this.dragao.getTarget());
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
		this.tiques = 0;
	}

	@Override
	public void stop() {
		if (this.dragao.fase() == DragaoDeformado.Fase.MERGULHO) {
			// o alvo sumiu no meio do mergulho: sobe sobre onde está
			this.dragao.setFase(DragaoDeformado.Fase.SUBIDA);
			this.dragao.setAncora(this.dragao.blockPosition().above(SUBIDA_MIN));
		}
	}

	private int entre(int a, int b) {
		return a + this.dragao.getRandom().nextInt(b - a + 1);
	}

	@Override
	public void tick() {
		if (!(this.dragao.getTarget() instanceof Player alvo)) {
			return;
		}
		this.tiques++;
		this.dragao.pontoDoVoo = new Vec3(alvo.getX(), alvo.getY(0.5), alvo.getZ());
		boolean luz = LuzQueAfasta.afasta(alvo, this.dragao);
		boolean tocou = this.dragao.getBoundingBox().inflate(GOLPE_INFLA).intersects(alvo.getBoundingBox());
		ContaDoMergulho.Fim fim = ContaDoMergulho.fim(luz, tocou, this.dragao.horizontalCollision, this.dragao.hurtTime, this.tiques);
		if (fim == ContaDoMergulho.Fim.SEGUE) {
			return;
		}
		this.dragao.ultimoFim = fim;
		int sobe = entre(SUBIDA_MIN, SUBIDA_MAX);
		BlockPos ancora = alvo.blockPosition().above(sobe);
		if (fim == ContaDoMergulho.Fim.LUZ) {
			this.dragao.cortesPelaLuz++;
			this.dragao.fugaAte = this.dragao.level().getGameTime() + entre(FUGA_DA_LUZ_MIN, FUGA_DA_LUZ_MAX);
			double longe = LONGE_DA_LUZ_MIN + this.dragao.getRandom().nextDouble() * (LONGE_DA_LUZ_MAX - LONGE_DA_LUZ_MIN);
			Vec3 p = LuzQueAfasta.longeDaLuz(this.dragao.position(), alvo.position(), longe);
			this.dragao.pontoDaFuga = p;
			ancora = BlockPos.containing(p.x, alvo.getY() + sobe, p.z);
		} else if (fim == ContaDoMergulho.Fim.GOLPE) {
			this.dragao.golpear(alvo);
		}
		this.dragao.setFase(DragaoDeformado.Fase.SUBIDA);
		this.dragao.setAncora(ancora);
	}
}
