package com.devilsden.criaturas.novas.gargula;

import net.minecraft.world.entity.ai.control.FlyingMoveControl;

/**
 * O CONTROLE DO VOO DA GÁRGULA (04/12/2026): o {@code FlyingMoveControl} do jogo, menos quando ela voa pela velocidade direta (o planar, a
 * volta, o golpe no ar): aí o controle não mexe em nada e só mantém o {@code noGravity} (o do jogo, parado, o desliga a cada tique e a
 * gravidade puxaria o planar para baixo). Fora do voo direto, o do jogo: a {@code FlyingPathNavigation} quando há caminho, e a gravidade de
 * volta quando parado (nada flutuando).
 */
public class ControleDoVooDaGargula extends FlyingMoveControl {
	private final Gargula gargula;

	public ControleDoVooDaGargula(Gargula gargula) {
		super(gargula, 20, false);
		this.gargula = gargula;
	}

	@Override
	public void tick() {
		if (this.gargula.voandoDireto()) {
			this.gargula.setNoGravity(true);
			this.gargula.setZza(0.0F);
			this.gargula.setYya(0.0F);
			return;
		}
		super.tick();
	}
}
