package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.dragao.ParametrosDoDragao.*;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * O CÍRCULO E A SUBIDA (a especificação 08, 2.2 e 2.3; o molde do {@code PhantomCircleAroundAnchorGoal}).
 * <ul>
 * <li>Na SUBIDA, o ponto é a âncora (+20 a +32 sobre o alvo, ou longe da luz); a 3 blocos dela (ou na altura dela) volta ao CÍRCULO.</li>
 * <li>No CÍRCULO, a âncora se refaz a cada 3 a 6 s: o centro é o ponto da fuga da luz, ou o alvo, ou o lugar de nascer; a altura é a da
 * {@link AlturaDoCeu} (o telhado mais alto das 9 amostras + 20 a 32, até o y do alvo, ou do lugar de nascer, + 72). O raio (18 a 36) e o
 * sentido saem do UUID; o ponto avança 15° quando o dragão chega a 2 blocos dele.</li>
 * </ul>
 */
final class MetaDoCirculo extends Goal {
	private final DragaoDeformado dragao;

	MetaDoCirculo(DragaoDeformado dragao) {
		this.dragao = dragao;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return this.dragao.fase() != DragaoDeformado.Fase.MERGULHO;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.dragao.proximaAncora = 0;
		this.dragao.pontoDoVoo = null;
	}

	@Override
	public void tick() {
		DragaoDeformado d = this.dragao;
		if (d.fase() == DragaoDeformado.Fase.SUBIDA) {
			BlockPos a = d.ancora();
			if (a == null) {
				d.setFase(DragaoDeformado.Fase.CIRCULO);
				return;
			}
			Vec3 p = Vec3.atCenterOf(a);
			d.pontoDoVoo = p;
			if (d.position().distanceTo(p) < SUBIDA_CHEGOU || d.getY() >= a.getY() - 1.0) {
				d.setFase(DragaoDeformado.Fase.CIRCULO);
				d.proximaAncora = 0;
			}
			return;
		}
		if (--d.proximaAncora <= 0) {
			this.novaAncora();
			d.proximaAncora = ANCORA_MIN + d.getRandom().nextInt(ANCORA_MAX - ANCORA_MIN + 1);
			this.proximoPonto(false);
		}
		if (d.pontoDoVoo == null || d.position().distanceToSqr(d.pontoDoVoo) < CHEGOU * CHEGOU) {
			this.proximoPonto(true);
		}
	}

	/** O centro e a altura do círculo agora. */
	private void novaAncora() {
		DragaoDeformado d = this.dragao;
		double cx;
		double cz;
		int yRef;
		LivingEntity alvo = d.getTarget();
		if (d.fugindoDaLuz() && d.pontoDaFuga != null) {
			cx = d.pontoDaFuga.x;
			cz = d.pontoDaFuga.z;
			yRef = alvo != null ? alvo.getBlockY() : d.getBlockY();
		} else if (MetaDoAlvoDoDragao.serve(d, alvo)) {
			cx = alvo.getX();
			cz = alvo.getZ();
			yRef = alvo.getBlockY();
		} else {
			BlockPos o = d.origem() != null ? d.origem() : d.blockPosition();
			cx = o.getX() + 0.5;
			cz = o.getZ() + 0.5;
			yRef = o.getY();
		}
		int y = AlturaDoCeu.altura(d.level(), cx, cz, d.raio(), d.sobreOTelhado(), yRef);
		d.setAncora(BlockPos.containing(cx, y, cz));
	}

	/** O ponto do círculo: avança 15° no sentido do indivíduo (ou, no começo, parte de onde o dragão está). */
	private void proximoPonto(boolean avancar) {
		DragaoDeformado d = this.dragao;
		BlockPos a = d.ancora();
		if (a == null) {
			return;
		}
		if (d.pontoDoVoo == null) {
			d.anguloDoCirculo = (float) Math.toDegrees(Mth.atan2(d.getZ() - (a.getZ() + 0.5), d.getX() - (a.getX() + 0.5)));
		}
		if (avancar) {
			d.anguloDoCirculo = Mth.wrapDegrees(d.anguloDoCirculo + d.sentido() * PASSO_DO_CIRCULO);
		}
		double r = d.raio();
		double rad = Math.toRadians(d.anguloDoCirculo);
		d.pontoDoVoo = new Vec3(a.getX() + 0.5 + r * Math.cos(rad), a.getY() + 0.5, a.getZ() + 0.5 + r * Math.sin(rad));
	}
}
