package com.devilsden.atmosfera.client;

import com.devilsden.atmosfera.NeblinaDaManha;
import com.devilsden.atmosfera.ParticulasAtmosfera;
import com.devilsden.atmosfera.SonsAtmosfera;
import com.devilsden.atmosfera.TagsAtmosfera;
import com.devilsden.atmosfera.evento.TipoDeEvento;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

/**
 * O que o jogador vê e sente do clima, a cada tick, a partir do que o servidor contou (PacoteDoClima)
 * e de onde a câmera está:
 * - MANHÃ: a neblina densa da madrugada até o meio-dia (NeblinaDaManha), nos biomas do Devils Den;
 * - AREIA / POEIRA: durante a tempestade, no bioma dela e AO AR LIVRE: neblina curta da cor da
 *   areia ou da poeira, grãos voando com o vento e rajadas;
 * - CINZAS: durante a grande erupção, na região vulcânica e ao ar livre: a visão cai a quase nada
 *   ("bloqueará totalmente a visão", o dono) e chovem cinzas;
 * - TREMOR: no terremoto (qualquer lugar) e na grande erupção (na região vulcânica).
 * Cada intensidade vai de 0 a 1 e muda devagar (~1 s), para entrar e sair de casa sem pulo.
 * A neblina e a cor são aplicadas pelo NeblinaMixin; o tremor, pelo TremorMixin.
 */
public final class Ceu {
	/** Até onde se vê com cada efeito cheio, em blocos. */
	static final float VISAO_MANHA = 40.0F;
	static final float VISAO_POEIRA = 18.0F;
	static final float VISAO_AREIA = 9.0F;
	static final float VISAO_CINZAS = 2.5F;

	/** Ticks que faltam para cada evento acabar, contados no cliente. */
	private static final long[] FIM = new long[TipoDeEvento.values().length];
	private static long agoraNoCliente;

	static float manha;
	static float areia;
	static float poeira;
	static float cinzas;
	static float tremor;

	private Ceu() {
	}

	/** O servidor contou quanto falta para cada evento (PacoteDoClima). */
	static void recebido(long[] restantes, long agora) {
		for (int i = 0; i < FIM.length; i++) {
			FIM[i] = restantes[i] > 0 ? agora + restantes[i] : 0;
		}
	}

	static boolean ativo(TipoDeEvento tipo) {
		return FIM[tipo.ordinal()] > agoraNoCliente;
	}

	static void tick(Minecraft mc) {
		ClientLevel level = mc.level;
		LocalPlayer jogador = mc.player;
		if (level == null || jogador == null) {
			manha = areia = poeira = cinzas = tremor = 0;
			return;
		}
		agoraNoCliente = level.getGameTime();
		BlockPos olhos = BlockPos.containing(jogador.getEyePosition());
		Holder<Biome> bioma = level.getBiome(olhos);
		boolean aoArLivre = level.canSeeSky(olhos);

		float alvoManha = bioma.is(TagsAtmosfera.NEBLINA_DA_MANHA) ? (float) NeblinaDaManha.fator(level.getDayTime()) : 0;
		float alvoAreia = ativo(TipoDeEvento.TEMPESTADE_DE_AREIA) && bioma.is(TagsAtmosfera.TEMPESTADE_DE_AREIA) && aoArLivre ? 1 : 0;
		float alvoPoeira = ativo(TipoDeEvento.TEMPESTADE_DE_POEIRA) && bioma.is(TagsAtmosfera.TEMPESTADE_DE_POEIRA) && aoArLivre ? 1 : 0;
		boolean erupcaoAqui = ativo(TipoDeEvento.GRANDE_ERUPCAO) && bioma.is(TagsAtmosfera.GRANDE_ERUPCAO);
		float alvoCinzas = erupcaoAqui && aoArLivre ? 1 : 0;
		float alvoTremor = ativo(TipoDeEvento.TERREMOTO) ? 0.7F : 0;
		if (erupcaoAqui) {
			alvoTremor = 1;
		}

		manha = aproximar(manha, alvoManha, 0.02F);
		areia = aproximar(areia, alvoAreia, 0.06F);
		poeira = aproximar(poeira, alvoPoeira, 0.06F);
		cinzas = aproximar(cinzas, alvoCinzas, 0.06F);
		tremor = aproximar(tremor, alvoTremor, 0.08F);

		RandomSource sorte = level.getRandom();
		Vec3 centro = jogador.getEyePosition();
		particulas(level, sorte, centro);
		sons(mc, level, jogador, sorte);
	}

	private static float aproximar(float atual, float alvo, float passo) {
		return atual < alvo ? Math.min(alvo, atual + passo) : Math.max(alvo, atual - passo);
	}

	/** Grãos e cinzas num raio de 12 blocos em volta dos olhos: o vento sopra para o leste (+x). */
	private static void particulas(ClientLevel level, RandomSource sorte, Vec3 centro) {
		for (int i = 0; i < Math.round(45 * areia); i++) {
			level.addParticle(ParticulasAtmosfera.AREIA, centro.x - 14 + sorte.nextDouble() * 20, centro.y - 3 + sorte.nextDouble() * 8,
					centro.z - 12 + sorte.nextDouble() * 24, 0.7 + sorte.nextDouble() * 0.4, -0.02, 0.15 * (sorte.nextDouble() - 0.5));
		}
		for (int i = 0; i < Math.round(30 * poeira); i++) {
			level.addParticle(ParticulasAtmosfera.POEIRA, centro.x - 14 + sorte.nextDouble() * 20, centro.y - 3 + sorte.nextDouble() * 9,
					centro.z - 12 + sorte.nextDouble() * 24, 0.35 + sorte.nextDouble() * 0.25, 0.0, 0.1 * (sorte.nextDouble() - 0.5));
		}
		for (int i = 0; i < Math.round(60 * cinzas); i++) {
			level.addParticle(ParticulasAtmosfera.CINZA, centro.x - 12 + sorte.nextDouble() * 24, centro.y + sorte.nextDouble() * 10,
					centro.z - 12 + sorte.nextDouble() * 24, 0.05 * (sorte.nextDouble() - 0.5), -0.12, 0.05 * (sorte.nextDouble() - 0.5));
		}
	}

	/** Rajadas na tempestade (a cada ~3 s) e o ronco do tremor (a cada ~2 s), mais fortes quanto maior o efeito. */
	private static void sons(Minecraft mc, ClientLevel level, LocalPlayer jogador, RandomSource sorte) {
		float tempestade = Math.max(areia, poeira);
		if (tempestade > 0.2F && sorte.nextInt(60) == 0) {
			level.playLocalSound(jogador.getX(), jogador.getY(), jogador.getZ(), SonsAtmosfera.RAJADA.value(), SoundSource.WEATHER,
					0.6F + 0.6F * tempestade, 0.85F + sorte.nextFloat() * 0.3F, false);
		}
		if (tremor > 0.2F && sorte.nextInt(40) == 0) {
			level.playLocalSound(jogador.getX(), jogador.getY(), jogador.getZ(), SonsAtmosfera.TREMOR.value(), SoundSource.AMBIENT,
					0.8F + 0.6F * tremor, 0.8F + sorte.nextFloat() * 0.2F, false);
		}
	}

	// ------------------------------------------------------------------- lido pelos mixins
	/** Até onde se vê agora: o menor entre o que o jogo daria e cada efeito. */
	public static float visao(float doJogo) {
		float fim = doJogo;
		fim = Math.min(fim, Mth.lerp(manha, doJogo, VISAO_MANHA));
		fim = Math.min(fim, Mth.lerp(poeira, doJogo, VISAO_POEIRA));
		fim = Math.min(fim, Mth.lerp(areia, doJogo, VISAO_AREIA));
		fim = Math.min(fim, Mth.lerp(cinzas, doJogo, VISAO_CINZAS));
		return fim;
	}

	public static boolean algumEfeito() {
		return manha > 0.001F || areia > 0.001F || poeira > 0.001F || cinzas > 0.001F;
	}

	/** A cor da neblina: a do bioma, puxada para a areia, a poeira ou as cinzas conforme o efeito. */
	public static float[] cor(float r, float g, float b) {
		float[] cor = {r, g, b};
		misturar(cor, 0.80F, 0.80F, 0.78F, manha * 0.25F);
		misturar(cor, 0.55F, 0.55F, 0.52F, poeira * 0.85F);
		misturar(cor, 0.79F, 0.63F, 0.45F, areia * 0.9F);
		misturar(cor, 0.09F, 0.08F, 0.07F, cinzas * 0.95F);
		return cor;
	}

	private static void misturar(float[] cor, float r, float g, float b, float quanto) {
		cor[0] = Mth.lerp(quanto, cor[0], r);
		cor[1] = Mth.lerp(quanto, cor[1], g);
		cor[2] = Mth.lerp(quanto, cor[2], b);
	}

	/** O tremor da câmera agora, de 0 a 1. */
	public static float tremor() {
		return tremor;
	}
}
