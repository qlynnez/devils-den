package com.devilsden.criaturas.novas.anjo;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.noite.LugarDeNascer;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O OLHAR SOBRE O ANJO (as criaturas novas, 04/12/2026; o pedido do dono: "à noite andam SÓ quando nenhum jogador está olhando para eles;
 * olhou, congelam na hora"; a especificação 08, seção 4.3, com a correção A4 da crítica). A conta pura (testada sem o jogo, o
 * {@code OlharSobreOAnjoTest}) mais a leitura do mundo.
 * <p>
 * O anjo está OLHADO se algum jogador do mesmo mundo que não seja espectador cumprir os 4 pontos:
 * <ol>
 * <li>está a até {@link ParametrosDoAnjo#OLHAR_ATE} (128: o rastreio e o desenho);</li>
 * <li>não está cego (o {@code BLINDNESS}, ou o {@code DARKNESS} no auge);</li>
 * <li>tem algum dos 3 pontos do anjo (os olhos, o peito e os pés + 0,2) no cone da TELA ({@link LugarDeNascer#naTela}: os 80° para cada
 * lado), pelo olhar de AGORA ou pelo olhar PREVISTO 2 tiques à frente. A previsão vem da variação que esta classe guarda de cada jogador (o
 * último {@code yRot}/{@code xRot}, atualizado 1 vez por tique do servidor), nunca do {@code yRotO} (que não anda no jogador de teste: a
 * A4);</li>
 * <li>a linha VISUAL do olho dele até esse ponto está livre (o vidro deixa ver; a parede, a porta e a folha tapam). O 1º ponto visível
 * encerra a conta.</li>
 * </ol>
 * O raio só sai com o ponto no cone, e conta no {@link OrcamentoDoOlhar} (64 por tique no mundo): esgotado, o anjo CONTA COMO OLHADO (na
 * dúvida, congela). A luz não entra na conta.
 */
public final class OlharSobreOAnjo {
	/** Quem olha, já lido do mundo (a conta pura não toca no jogo). */
	public record Olhador(Vec3 olho, Vec3 olhar, Vec3 olharPrevisto, boolean cego, boolean espectador) {
	}

	/** O raio do olho até o ponto está livre (a forma VISUAL)? */
	@FunctionalInterface
	public interface Raio {
		boolean livre(Vec3 olho, Vec3 ponto);
	}

	/** O último olhar de cada jogador: yRot, xRot, a variação por tique (dY, dX) e o tique (como float: o resto do gameTime). */
	private static final Map<Player, double[]> ULTIMO = new WeakHashMap<>();

	private OlharSobreOAnjo() {
	}

	// ---------------------------------------------------------------- a conta pura

	/** O vetor do olhar pelo giro (a conta do {@code Entity.calculateViewVector} do jogo). */
	public static Vec3 vetor(float xRot, float yRot) {
		float f = xRot * (float) (Math.PI / 180.0);
		float g = -yRot * (float) (Math.PI / 180.0);
		float h = Mth.cos(g);
		float i = Mth.sin(g);
		float j = Mth.cos(f);
		float k = Mth.sin(f);
		return new Vec3(i * j, -k, h * j);
	}

	/** O olhar previsto {@code tiques} à frente pela variação do último tique (o {@code xRot} preso em ±90°). */
	public static Vec3 previsto(float xRot, float yRot, float dX, float dY, int tiques) {
		return vetor(Mth.clamp(xRot + dX * tiques, -90.0F, 90.0F), yRot + dY * tiques);
	}

	/** O ponto está na tela deste olhar (o cone de 80° para cada lado)? */
	public static boolean naTela(Vec3 olho, Vec3 olhar, Vec3 ponto) {
		return LugarDeNascer.naTela(olho, olhar, ponto);
	}

	/**
	 * A CONTA: algum olhador vê algum dos pontos? Os de longe ({@link ParametrosDoAnjo#OLHAR_ATE}), os cegos e os espectadores não contam; o
	 * ponto fora do cone (o de agora e o previsto) não gasta raio; o orçamento esgotado conta como olhado.
	 */
	public static boolean olhado(List<Olhador> olhadores, Vec3[] pontos, Raio raio, OrcamentoDoOlhar.Tique orcamento) {
		double ate2 = ParametrosDoAnjo.OLHAR_ATE * ParametrosDoAnjo.OLHAR_ATE;
		for (Olhador o : olhadores) {
			if (o.espectador() || o.cego()) {
				continue;
			}
			for (Vec3 p : pontos) {
				if (o.olho().distanceToSqr(p) > ate2) {
					continue;
				}
				if (!naTela(o.olho(), o.olhar(), p) && !naTela(o.olho(), o.olharPrevisto(), p)) {
					continue;
				}
				if (!orcamento.gastar()) {
					// na dúvida, congela
					return true;
				}
				if (raio.livre(o.olho(), p)) {
					return true;
				}
			}
		}
		return false;
	}

	/** A memória do olhar: congelado se foi olhado neste tique ou há até {@link ParametrosDoAnjo#MEMORIA} tiques. */
	public static boolean congelado(long agora, long ultimoOlhado) {
		return agora - ultimoOlhado <= ParametrosDoAnjo.MEMORIA;
	}

	/** O DARKNESS no auge conta como cego (o fator do efeito acima disto). */
	static final float ESCURIDAO_CEGA = 0.9F;

	// ---------------------------------------------------------------- no mundo

	/** Os 3 pontos do corpo do anjo: os olhos, o peito e os pés + 0,2. */
	public static Vec3[] pontos(Entity anjo) {
		return new Vec3[] {anjo.getEyePosition(), anjo.position().add(0.0, anjo.getBbHeight() * 0.55, 0.0),
				anjo.position().add(0.0, ParametrosDoAnjo.PES, 0.0)};
	}

	/** O jogador lido como olhador, com a previsão (a variação guardada aqui, 1 vez por tique). */
	public static Olhador olhador(Player p, long gameTime) {
		float y = p.getYRot();
		float x = p.getXRot();
		double[] u = ULTIMO.get(p);
		float dY = 0.0F;
		float dX = 0.0F;
		if (u == null) {
			u = new double[] {y, x, 0.0, 0.0, gameTime};
			ULTIMO.put(p, u);
		} else if ((long) u[4] != gameTime) {
			long passou = gameTime - (long) u[4];
			if (passou > 0 && passou <= 5) {
				u[2] = Mth.wrapDegrees(y - (float) u[0]) / passou;
				u[3] = (x - (float) u[1]) / passou;
			} else {
				u[2] = 0.0;
				u[3] = 0.0;
			}
			u[0] = y;
			u[1] = x;
			u[4] = gameTime;
		}
		dY = (float) u[2];
		dX = (float) u[3];
		return new Olhador(p.getEyePosition(), p.getViewVector(1.0F), previsto(x, y, dX, dY, ParametrosDoAnjo.PREVISAO), cego(p),
				p.isSpectator());
	}

	/** Cego: o {@code BLINDNESS}, ou o {@code DARKNESS} no auge. */
	static boolean cego(Player p) {
		if (p.hasEffect(MobEffects.BLINDNESS)) {
			return true;
		}
		MobEffectInstance e = p.getEffect(MobEffects.DARKNESS);
		return e != null && e.getFactorData().map(f -> f.getFactor(p, 1.0F)).orElse(0.0F) >= ESCURIDAO_CEGA;
	}

	/** O anjo está olhado agora (os jogadores do mundo dele; o raio VISUAL; o orçamento do tique)? */
	public static boolean olhado(Entity anjo) {
		List<? extends Player> jogadores = anjo.level().players();
		if (jogadores.isEmpty()) {
			return false;
		}
		long t = anjo.level().getGameTime();
		java.util.ArrayList<Olhador> os = new java.util.ArrayList<>(jogadores.size());
		double ate2 = (ParametrosDoAnjo.OLHAR_ATE + 4.0) * (ParametrosDoAnjo.OLHAR_ATE + 4.0);
		for (Player p : jogadores) {
			if (!p.isSpectator() && p.distanceToSqr(anjo) <= ate2) {
				os.add(olhador(p, t));
			}
		}
		if (os.isEmpty()) {
			return false;
		}
		return olhado(os, pontos(anjo), (olho, ponto) -> anjo.level().clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL,
				ClipContext.Fluid.NONE, anjo)).getType() == HitResult.Type.MISS, OrcamentoDoOlhar.doTique(t));
	}

	/** Algum jogador que não seja espectador está a até {@code raio} do anjo? */
	public static boolean alguemPerto(Entity anjo, double raio) {
		for (Player p : anjo.level().players()) {
			if (!p.isSpectator() && p.distanceToSqr(anjo) <= raio * raio) {
				return true;
			}
		}
		return false;
	}
}
