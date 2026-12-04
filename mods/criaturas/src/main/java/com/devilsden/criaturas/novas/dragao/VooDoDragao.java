package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.dragao.ParametrosDoDragao.*;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/**
 * O CONTROLE DO VOO DO DRAGÃO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 2.2). A conta do
 * {@code PhantomMoveControl} do jogo, com os nossos números: o giro de 4°/tique no cruzeiro e de 8° no mergulho; a velocidade que se
 * aproxima de 0,6 no cruzeiro e de 1,4 no mergulho; o vetor puxado 0,2 por tique para o desejado (o atrito de 0,91 é o do
 * {@code FlyingMob}). O ponto vem do {@link DragaoDeformado#pontoDoVoo()}, que as metas escrevem.
 * <p>
 * A diferença do phantom: no {@code horizontalCollision} ele SOBE 4 blocos antes de seguir, em vez da meia-volta (no meio dos prédios, a
 * meia-volta o prendia entre duas torres). No mergulho, bater na parede termina o mergulho (a meta) e a subida começa.
 * <p>
 * O {@code xRot} segue a convenção do jogo (positivo: o nariz para baixo); o desenho o lê para inclinar o corpo.
 */
public class VooDoDragao extends MoveControl {
	private final DragaoDeformado dragao;
	private float velocidade = VEL_MINIMA;
	/** Subindo depois de bater na parede até este y (NaN: não). */
	private double subirAte = Double.NaN;

	public VooDoDragao(DragaoDeformado dragao) {
		super(dragao);
		this.dragao = dragao;
	}

	public float velocidade() {
		return this.velocidade;
	}

	public boolean subindoNaParede() {
		return !Double.isNaN(this.subirAte);
	}

	/** O ponto enquanto sobe na parede: reto para cima, um pouco à frente (o pitch máximo leva o resto). Conta pura. */
	public static Vec3 pontoNaParede(Vec3 posicao, float yRot, double subirAte) {
		double rad = Math.toRadians(yRot);
		return new Vec3(posicao.x - Math.sin(rad) * 0.5, subirAte + 1.0, posicao.z + Math.cos(rad) * 0.5);
	}

	/** O y até onde sobe ao bater na parede (a 2.2: 4 blocos). Conta pura. */
	public static double subidaDaParede(double y) {
		return y + SUBIDA_NA_PAREDE;
	}

	/** O pitch para cima (graus, positivo: subindo), preso a ±{@link ParametrosDoDragao#PITCH_MAX}. Conta pura. */
	public static float pitchParaCima(double dy, double horizontal) {
		float p = (float) Math.toDegrees(Math.atan2(dy, horizontal));
		return Mth.clamp(p, -PITCH_MAX, PITCH_MAX);
	}

	@Override
	public void tick() {
		boolean mergulho = this.dragao.fase() == DragaoDeformado.Fase.MERGULHO;
		if (this.dragao.horizontalCollision) {
			this.velocidade = VEL_MINIMA;
			if (!mergulho && Double.isNaN(this.subirAte)) {
				this.subirAte = subidaDaParede(this.dragao.getY());
			}
		}
		if (mergulho) {
			this.subirAte = Double.NaN;
		}
		Vec3 alvo = this.dragao.pontoDoVoo();
		if (!Double.isNaN(this.subirAte)) {
			if (this.dragao.getY() >= this.subirAte - 0.5) {
				this.subirAte = Double.NaN;
			} else {
				alvo = pontoNaParede(this.dragao.position(), this.dragao.getYRot(), this.subirAte);
			}
		}
		if (alvo == null) {
			// sem ponto: plana parado, freando
			Vec3 v = this.dragao.getDeltaMovement();
			this.dragao.setDeltaMovement(v.scale(1.0 - LERP));
			return;
		}
		double dx = alvo.x - this.dragao.getX();
		double dy = alvo.y - this.dragao.getY();
		double dz = alvo.z - this.dragao.getZ();
		double g = Math.sqrt(dx * dx + dz * dz);
		float giro = mergulho ? GIRO_MERGULHO : GIRO_CRUZEIRO;
		float alvoVel = mergulho ? VEL_MERGULHO : VEL_CRUZEIRO;
		float antes = this.dragao.getYRot();
		if (g > 1.0E-5) {
			float l = Mth.wrapDegrees(antes + 90.0F);
			float m = Mth.wrapDegrees((float) Math.toDegrees(Mth.atan2(dz, dx)));
			this.dragao.setYRot(Mth.approachDegrees(l, m, giro) - 90.0F);
			this.dragao.yBodyRot = this.dragao.getYRot();
		}
		if (Mth.degreesDifferenceAbs(antes, this.dragao.getYRot()) < 3.0F || g < 2.0) {
			this.velocidade = Mth.approach(this.velocidade, alvoVel, (mergulho ? 0.06F : 0.02F) * Math.max(1.0F, alvoVel / this.velocidade));
		} else {
			this.velocidade = Mth.approach(this.velocidade, alvoVel * 0.5F, 0.025F);
		}
		float pitch = pitchParaCima(dy, g);
		this.dragao.setXRot(-pitch);
		double rad = Math.toRadians(this.dragao.getYRot());
		double cosP = Math.cos(Math.toRadians(pitch));
		double sinP = Math.sin(Math.toRadians(pitch));
		Vec3 desejado = new Vec3(-Math.sin(rad) * this.velocidade * cosP, this.velocidade * sinP, Math.cos(rad) * this.velocidade * cosP);
		Vec3 v = this.dragao.getDeltaMovement();
		this.dragao.setDeltaMovement(v.add(desejado.subtract(v).scale(LERP)));
	}
}
