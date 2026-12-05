package com.devilsden.criaturas.novas.dragao;

import static com.devilsden.criaturas.novas.dragao.ParametrosDoDragao.*;

import com.devilsden.criaturas.novas.comum.LuzQueAfasta;
import com.devilsden.criaturas.novas.comum.SonsDasNovas;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A ESTRATÉGIA (a especificação 08, 2.4, item 1; o molde do {@code PhantomAttackStrategyGoal}): com o alvo, no círculo, a cada 6 a 12 s
 * (sorteados; o 1º turno em 1 a 3 s) ela decide o mergulho. Ele começa só com TUDO valendo ({@link ContaDoMergulho#podeMergulhar}): o alvo
 * a céu aberto (o mapa {@code MOTION_BLOCKING} da coluna dele até a altura dos olhos), a linha COLLIDER livre do dragão ao meio do corpo
 * dele e a luz que não afasta (a {@link LuzQueAfasta}: a luz de bloco ≥ 8 nos olhos, ou o dragão no facho). Senão a âncora vai para cima do
 * alvo e ele espera o próximo turno. Fugindo da luz (10 a 20 s depois de um mergulho cortado), não mergulha.
 */
final class MetaDaEstrategia extends Goal {
	private final DragaoDeformado dragao;
	private int turno;

	MetaDaEstrategia(DragaoDeformado dragao) {
		this.dragao = dragao;
	}

	@Override
	public boolean canUse() {
		return MetaDoAlvoDoDragao.serve(this.dragao, this.dragao.getTarget());
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.turno = PRIMEIRO_TURNO_MIN + this.dragao.getRandom().nextInt(PRIMEIRO_TURNO_MAX - PRIMEIRO_TURNO_MIN + 1);
		if (this.dragao.fase() != DragaoDeformado.Fase.SUBIDA) {
			this.dragao.setFase(DragaoDeformado.Fase.CIRCULO);
		}
		this.dragao.proximaAncora = 0;
	}

	@Override
	public void stop() {
		// sem alvo: o círculo volta ao lugar de nascer
		this.dragao.proximaAncora = 0;
	}

	@Override
	public void tick() {
		if (this.dragao.fase() != DragaoDeformado.Fase.CIRCULO || this.dragao.fugindoDaLuz()) {
			return;
		}
		if (--this.turno > 0) {
			return;
		}
		this.turno = TURNO_MIN + this.dragao.getRandom().nextInt(TURNO_MAX - TURNO_MIN + 1);
		if (!(this.dragao.getTarget() instanceof Player alvo)) {
			return;
		}
		int topo = this.dragao.level().getHeight(Heightmap.Types.MOTION_BLOCKING, alvo.getBlockX(), alvo.getBlockZ());
		boolean ceu = ContaDoMergulho.aCeuAberto(topo, alvo.getEyeY());
		boolean linha = Percepcao.linhaSemColisao(this.dragao, this.dragao.getEyePosition(), alvo.position().add(0.0, alvo.getBbHeight() * 0.5, 0.0));
		boolean luz = LuzQueAfasta.afasta(alvo, this.dragao);
		if (ContaDoMergulho.podeMergulhar(true, ceu, linha, luz)) {
			this.dragao.setFase(DragaoDeformado.Fase.MERGULHO);
			this.dragao.setGolpe(this.dragao.golpeForcado != null ? this.dragao.golpeForcado
					: this.dragao.getRandom().nextDouble() < CHANCE_DA_MORDIDA ? DragaoDeformado.Golpe.MORDIDA : DragaoDeformado.Golpe.ARRANHAO);
			this.dragao.mergulhos++;
			if (!this.dragao.isSilent()) {
				this.dragao.playSound(SonsDasNovas.som("dragao.mergulho"), 4.0F, 0.9F + this.dragao.getRandom().nextFloat() * 0.15F);
			}
		} else {
			// a âncora vai para cima do alvo agora, e ele espera o próximo turno
			this.dragao.proximaAncora = 0;
		}
	}
}
