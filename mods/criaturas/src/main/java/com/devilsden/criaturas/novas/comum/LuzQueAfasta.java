package com.devilsden.criaturas.novas.comum;

import java.util.UUID;

import com.devilsden.criaturas.goals.caca.NumerosDaCaca;
import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * A LUZ QUE AFASTA o dragão deformado e a gárgula (04/12/2026; a especificação 08, quadro, item 6, e seções 2.5 e 3.7), pelas MESMAS regras dos
 * pesadelos (a {@link Percepcao} do mod): a luz de BLOCO ≥ {@link Percepcao#CLARO_DESDE} (8) nos olhos do alvo afasta sempre (a tocha posta,
 * a lanterna, a fogueira acesa, o lampião posto); a luz na mão afasta só no FACHO ({@link Percepcao#noFacho}: apontada para a criatura, a até
 * 8 blocos, no cone de ±35°, com a linha livre); a luz do céu não conta. Os pés na luz ≥ 8 freiam de 30 a 50% pelo UUID (o
 * {@link NumerosDaCaca#FREIO_MIN}/{@code MAX}). A luz NÃO afeta o anjo: só o olhar o para.
 */
public final class LuzQueAfasta {
	/** O sal do freio (o {@code SaisDasNovasTest} confere que nenhum sal repete). */
	public static final String SAL_DO_FREIO = "novas/freio";

	private LuzQueAfasta() {
	}

	// ---------------------------------------------------------------- a conta pura (o LuzQueAfastaTest)

	/** A luz afasta? A luz de bloco nos olhos do alvo ≥ 8, ou a criatura no facho dele. */
	public static boolean afasta(int luzDeBlocoNosOlhosDoAlvo, boolean noFacho) {
		return luzDeBlocoNosOlhosDoAlvo >= Percepcao.CLARO_DESDE || noFacho;
	}

	/** O lugar está na luz (a luz de bloco ≥ 8)? */
	public static boolean naLuz(int luzDeBloco) {
		return luzDeBloco >= Percepcao.CLARO_DESDE;
	}

	/** O freio do indivíduo (de 0,30 a 0,50 pelo UUID). */
	public static double freio(UUID u) {
		return NumerosDaCaca.FREIO_MIN + (NumerosDaCaca.FREIO_MAX - NumerosDaCaca.FREIO_MIN) * VariacaoDoNether.unidade(u, SAL_DO_FREIO);
	}

	/** A velocidade com os pés na luz: a de sempre vezes (1 − freio) na luz; fora, a de sempre. */
	public static double comFreio(double velocidade, int luzDeBlocoNosPes, double freio) {
		return naLuz(luzDeBlocoNosPes) ? velocidade * (1.0 - freio) : velocidade;
	}

	/**
	 * Um ponto a {@code distancia} da luz, para LONGE dela, na direção da luz à criatura (no plano; a altura é a da criatura). Com a criatura
	 * em cima da luz, para o norte.
	 */
	public static Vec3 longeDaLuz(Vec3 criatura, Vec3 luz, double distancia) {
		double dx = criatura.x - luz.x;
		double dz = criatura.z - luz.z;
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d < 1.0E-6) {
			dx = 0.0;
			dz = -1.0;
			d = 1.0;
		}
		return new Vec3(luz.x + dx / d * distancia, criatura.y, luz.z + dz / d * distancia);
	}

	// ---------------------------------------------------------------- no mundo

	/** A luz afasta a criatura deste alvo agora? (a luz posta nos olhos dele, ou o facho dele nela) */
	public static boolean afasta(Player alvo, Entity criatura) {
		return afasta(Percepcao.luzDeBlocoNosOlhos(alvo), Percepcao.noFacho(alvo, criatura));
	}

	/** A luz de bloco nos pés da criatura. */
	public static int luzNosPes(Entity criatura) {
		return criatura.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(criatura.position().add(0.0, 0.1, 0.0)));
	}
}
