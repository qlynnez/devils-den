package com.devilsden.criaturas.entidade;

import com.devilsden.criaturas.noite.LugarDeNascer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A DISTÂNCIA DO OLHAR da criatura: o desenho a distância fixa no cliente e o "viu" do servidor, os dois com os mesmos 96 blocos (o pedido
 * da V0, 4.2; o plano da Alpha, 2.1 "A entidade" [crit-tec M1]).
 * <ul>
 * <li><b>O desenho:</b> o jogo desenha a entidade até a caixa × 64 × o {@code viewScale} ({@code Entity.java:1524-1532}), e o
 * {@code viewScale} muda com a distância de visão e com a "Distância das entidades" ({@code LevelRenderer.java:961}): a ~65 blocos no Mínimo,
 * a ~130 no Ultra. A criatura troca isso por 96 blocos fixos: o terror não muda com o degrau gráfico. O rastreio do servidor (6 chunks =
 * 96 blocos) é o mesmo.</li>
 * <li><b>O "viu":</b> o jogador viu o ponto se ele está a até 96 blocos do olho, no cone do olhar ({@link #COS_DO_CONE}: 60° para cada lado)
 * e sem bloco no caminho (a forma VISUAL: o vidro deixa ver). É o "ele a viu de fato": a memória do jogador (a V2, {@code vistaPor}), o
 * lugar da encenação que ele precisa ver (a V5) e o que a caça faz quando é vista (a presença, a que espreita, a paciente: a V4).</li>
 * <li><b>Fora da TELA</b> (desde 21/11/2026, a revisão independente): para tirar do mundo (o vulto que sai andando, o fim da saída, o
 * encerrar) e para o nascer da caçada fora da vista, a V5 usa o cone largo de 80° ({@code LugarDeNascer.naTela},
 * {@code ParametrosDaNoite.CONE_DA_TELA_GRAUS}): o campo de visão do jogo é vertical, e a borda da tela larga passa dos 60° (a 16:9 fica a
 * ~61° no FOV 90 e a ~69° no 110; a 21:9 passa dos 60° já no FOV ~73). Desde 21/11/2026 (o integrador), os lugares "fora da vista" da
 * caça também usam este cone, pela {@link #naTela}: o rondar ({@code MetaDeRondar.vistoPorAlguem}) e o reaparecer depois de enterrada
 * ({@code CriaturaDoVirus.pesNaTela}); e, no abrigo, a saída de emergência e as flechas do alto ({@code LugaresDeSair.visto}, pelo
 * {@code LugarDeNascer.naTela}). O desenho: ela nunca some nem aparece no campo de visão.</li>
 * </ul>
 */
public final class Visao {
	public static final double DISTANCIA = 96.0;
	public static final double DISTANCIA_QUADRADA = DISTANCIA * DISTANCIA;
	/**
	 * O cosseno do meio cone do olhar: 0,5 = 60° para cada lado do centro, o "viu de fato". Não é a borda da tela: com o campo de visão
	 * vertical do jogo, a borda da tela larga passa dos 60° (a 16:9 no FOV 90; o cone da tela, de 80°, é o {@code LugarDeNascer.naTela}).
	 */
	public static final double COS_DO_CONE = 0.5;

	private Visao() {
	}

	/** O cliente desenha a criatura a esta distância (ao quadrado) da câmera? Até 96 blocos, com qualquer {@code viewScale}. */
	public static boolean desenhaA(double distanciaQuadrada) {
		return distanciaQuadrada < DISTANCIA_QUADRADA;
	}

	/** O ponto está no cone do olhar (o olho, a direção do olhar normalizada, o ponto)? */
	public static boolean noCone(Vec3 olho, Vec3 olhar, Vec3 ponto) {
		Vec3 ate = ponto.subtract(olho);
		double d = ate.length();
		if (d < 1.0E-6) {
			return true;
		}
		return ate.dot(olhar) / d >= COS_DO_CONE;
	}

	/** O jogador viu o ponto: a até 96 blocos do olho, no cone do olhar e sem bloco no caminho. */
	public static boolean viu(ServerPlayer jogador, Vec3 ponto) {
		Vec3 olho = jogador.getEyePosition();
		if (olho.distanceToSqr(ponto) > DISTANCIA_QUADRADA || !noCone(olho, jogador.getViewVector(1.0F), ponto)) {
			return false;
		}
		return jogador.level().clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType()
				== HitResult.Type.MISS;
	}

	/**
	 * O jogador pode ter o ponto na TELA: a até 96 blocos do olho, no cone largo de 80° da V5 ({@code LugarDeNascer.naTela}) e sem bloco no
	 * caminho (a forma VISUAL). Para escolher um lugar FORA da vista (o rondar, o reaparecer): um lugar a 70° do olhar não serve, embora o
	 * "viu de fato" ({@link #viu}, 60°) não o conte.
	 */
	public static boolean naTela(ServerPlayer jogador, Vec3 ponto) {
		Vec3 olho = jogador.getEyePosition();
		if (olho.distanceToSqr(ponto) > DISTANCIA_QUADRADA || !LugarDeNascer.naTela(olho, jogador.getViewVector(1.0F), ponto)) {
			return false;
		}
		return jogador.level().clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType()
				== HitResult.Type.MISS;
	}

	/** O jogador viu a entidade: o olho dela ou o meio do corpo. */
	public static boolean viu(ServerPlayer jogador, Entity entidade) {
		return viu(jogador, entidade.getEyePosition()) || viu(jogador, entidade.position().add(0.0, entidade.getBbHeight() * 0.5, 0.0));
	}
}
