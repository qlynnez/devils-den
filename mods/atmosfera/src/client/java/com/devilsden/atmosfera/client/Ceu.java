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
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

/**
 * O que o jogador vê e sente do clima, a cada tick, a partir do que o servidor contou (PacoteDoClima)
 * e de onde a câmera está:
 * - MANHÃ: a neblina densa da madrugada até o meio-dia (NeblinaDaManha), nos biomas do Devils Den;
 * - AREIA / POEIRA: durante a tempestade, no bioma dela: neblina curta da cor da areia ou da
 *   poeira e grãos voando com o vento (as rajadas são do motor do vento, que lê a tempestade daqui);
 * - CINZAS: durante a grande erupção, na região vulcânica: a visão cai a quase nada ("bloqueará
 *   totalmente a visão", o dono) e chovem cinzas;
 * - TREMOR: no terremoto (qualquer lugar) e na grande erupção (na região vulcânica);
 * - NUBLADO: nos raios secos, o céu e as nuvens escurecem e o dia fica mais escuro (CeuNubladoMixin).
 *
 * ⚑ DEBAIXO DE TETO (pedido do dono, 04/10/2026): "só dentro dos blocos onde ele está que ele deve
 * ter visão clara. Fora, deve continuar nublado". A neblina do jogo é medida pela distância até a
 * câmera; então, debaixo de teto, ela COMEÇA na distância até o céu aberto mais perto (procurada em
 * 16 direções na altura dos olhos, RAIO_LIMPO) e fecha logo depois. Dentro fica limpo; pela janela,
 * a tempestade continua. Longe de qualquer céu aberto (caverna), a tempestade não chega.
 * As partículas só nascem onde se vê o céu: de dentro, aparecem do lado de fora do vidro.
 *
 * Cada intensidade vai de 0 a 1 e muda devagar, para entrar e sair de casa sem pulo.
 * A neblina e a cor são aplicadas pelo NeblinaMixin; o tremor, pelo TremorMixin.
 */
public final class Ceu {
	/** Até onde se vê com cada efeito cheio, em blocos. */
	static final float VISAO_MANHA = 40.0F;
	static final float VISAO_POEIRA = 18.0F;
	static final float VISAO_AREIA = 9.0F;
	static final float VISAO_CINZAS = 2.5F;
	/** Até onde se procura céu aberto, debaixo de teto. Mais longe que isto, é como uma caverna. */
	static final int ALCANCE_DO_CEU = 24;

	/** Ticks que faltam para cada evento acabar, contados no cliente. */
	private static final long[] FIM = new long[TipoDeEvento.values().length];
	private static long agoraNoCliente;

	static float manha;
	static float areia;
	static float poeira;
	static float cinzas;
	static float tremor;
	static float nublado;
	/** Ao ar livre (vê o céu) ou debaixo de teto. */
	static boolean aoArLivre = true;
	/** Debaixo de teto: a distância até o céu aberto mais perto, suavizada (onde a neblina começa). */
	static float raioLimpo;
	private static float raioLimpoAlvo = Float.POSITIVE_INFINITY;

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
			manha = areia = poeira = cinzas = tremor = nublado = 0;
			return;
		}
		agoraNoCliente = level.getGameTime();
		Vec3 olhos = jogador.getEyePosition();
		BlockPos posOlhos = BlockPos.containing(olhos);
		Holder<Biome> bioma = level.getBiome(posOlhos);

		aoArLivre = level.canSeeSky(posOlhos);
		if (aoArLivre) {
			raioLimpo = 0;
			raioLimpoAlvo = 0;
		} else {
			if (agoraNoCliente % 10 == 0 || raioLimpoAlvo == 0) {
				raioLimpoAlvo = distanciaAteOCeu(level, olhos);
			}
			raioLimpo = Float.isInfinite(raioLimpoAlvo) ? raioLimpoAlvo : aproximar(raioLimpo, raioLimpoAlvo, 1.0F);
		}
		boolean semCeuPerto = !aoArLivre && Float.isInfinite(raioLimpoAlvo);

		float alvoManha = bioma.is(TagsAtmosfera.NEBLINA_DA_MANHA) && !semCeuPerto ? (float) NeblinaDaManha.fator(level.getDayTime()) : 0;
		float alvoAreia = ativo(TipoDeEvento.TEMPESTADE_DE_AREIA) && bioma.is(TagsAtmosfera.TEMPESTADE_DE_AREIA) && !semCeuPerto ? 1 : 0;
		float alvoPoeira = ativo(TipoDeEvento.TEMPESTADE_DE_POEIRA) && bioma.is(TagsAtmosfera.TEMPESTADE_DE_POEIRA) && !semCeuPerto ? 1 : 0;
		boolean erupcaoAqui = ativo(TipoDeEvento.GRANDE_ERUPCAO) && bioma.is(TagsAtmosfera.GRANDE_ERUPCAO);
		float alvoCinzas = erupcaoAqui && !semCeuPerto ? 1 : 0;
		float alvoTremor = ativo(TipoDeEvento.TERREMOTO) ? 0.7F : 0;
		if (erupcaoAqui) {
			alvoTremor = 1;
		}
		float alvoNublado = ativo(TipoDeEvento.RAIOS_SECOS) ? 1 : 0;

		manha = aproximar(manha, alvoManha, 0.02F);
		areia = aproximar(areia, alvoAreia, 0.06F);
		poeira = aproximar(poeira, alvoPoeira, 0.06F);
		cinzas = aproximar(cinzas, alvoCinzas, 0.06F);
		tremor = aproximar(tremor, alvoTremor, 0.08F);
		nublado = aproximar(nublado, alvoNublado, 0.01F);

		RandomSource sorte = level.getRandom();
		particulas(level, sorte, olhos);
		sons(level, jogador, sorte);
	}

	private static float aproximar(float atual, float alvo, float passo) {
		return atual < alvo ? Math.min(alvo, atual + passo) : Math.max(alvo, atual - passo);
	}

	/**
	 * Debaixo de teto: a menor distância, em 16 direções na altura dos olhos, até um ponto que vê o
	 * céu (a janela, a porta, o lado de fora do vidro). Infinito se não houver céu até ALCANCE_DO_CEU.
	 */
	static float distanciaAteOCeu(ClientLevel level, Vec3 olhos) {
		float menor = Float.POSITIVE_INFINITY;
		for (int i = 0; i < 16; i++) {
			double angulo = i * Math.PI / 8;
			double dx = Math.cos(angulo);
			double dz = Math.sin(angulo);
			for (int d = 1; d <= ALCANCE_DO_CEU && d < menor; d++) {
				if (level.canSeeSky(BlockPos.containing(olhos.x + dx * d, olhos.y, olhos.z + dz * d))) {
					menor = d;
					break;
				}
			}
		}
		return menor;
	}

	/** Grãos e cinzas num raio de 12 blocos em volta dos olhos, só onde se vê o céu: o vento sopra para o leste (+x). */
	private static void particulas(ClientLevel level, RandomSource sorte, Vec3 centro) {
		for (int i = 0; i < Math.round(45 * areia); i++) {
			soltar(level, ParticulasAtmosfera.AREIA, centro.x - 14 + sorte.nextDouble() * 20, centro.y - 3 + sorte.nextDouble() * 8,
					centro.z - 12 + sorte.nextDouble() * 24, 0.7 + sorte.nextDouble() * 0.4, -0.02, 0.15 * (sorte.nextDouble() - 0.5));
		}
		for (int i = 0; i < Math.round(30 * poeira); i++) {
			soltar(level, ParticulasAtmosfera.POEIRA, centro.x - 14 + sorte.nextDouble() * 20, centro.y - 3 + sorte.nextDouble() * 9,
					centro.z - 12 + sorte.nextDouble() * 24, 0.35 + sorte.nextDouble() * 0.25, 0.0, 0.1 * (sorte.nextDouble() - 0.5));
		}
		for (int i = 0; i < Math.round(60 * cinzas); i++) {
			soltar(level, ParticulasAtmosfera.CINZA, centro.x - 12 + sorte.nextDouble() * 24, centro.y + sorte.nextDouble() * 10,
					centro.z - 12 + sorte.nextDouble() * 24, 0.05 * (sorte.nextDouble() - 0.5), -0.12, 0.05 * (sorte.nextDouble() - 0.5));
		}
	}

	private static void soltar(ClientLevel level, ParticleOptions tipo, double x, double y, double z, double vx, double vy, double vz) {
		if (level.canSeeSky(BlockPos.containing(x, y, z))) {
			level.addParticle(tipo, x, y, z, vx, vy, vz);
		}
	}

	/**
	 * O ronco do tremor (a cada ~2 s). As rajadas da tempestade (os 3 arquivos de hoje, a cada ~3 s, na posição do jogador) passaram ao
	 * motor do vento (a S2 da Alpha, o pacote 2, 20/11/2026: o {@code MotorDoVento}): a tempestade sobe a taxa das rajadas novas (36,
	 * sem repetir as 12 últimas, com posição) e reforça a cama. O motor lê a tempestade daqui ({@link #tempestade()}).
	 */
	private static void sons(ClientLevel level, LocalPlayer jogador, RandomSource sorte) {
		if (tremor > 0.2F && sorte.nextInt(40) == 0) {
			level.playLocalSound(jogador.getX(), jogador.getY(), jogador.getZ(), SonsAtmosfera.TREMOR.value(), SoundSource.AMBIENT,
					0.8F + 0.6F * tremor, 0.8F + sorte.nextFloat() * 0.2F, false);
		}
	}

	// ------------------------------------------------------------------- lido pelos mixins
	/** Até onde se vê com os efeitos de agora: o menor entre o que o jogo daria e cada efeito. */
	static float visao(float doJogo) {
		float fim = doJogo;
		fim = Math.min(fim, Mth.lerp(manha, doJogo, VISAO_MANHA));
		fim = Math.min(fim, Mth.lerp(poeira, doJogo, VISAO_POEIRA));
		fim = Math.min(fim, Mth.lerp(areia, doJogo, VISAO_AREIA));
		fim = Math.min(fim, Mth.lerp(cinzas, doJogo, VISAO_CINZAS));
		return fim;
	}

	/**
	 * A neblina agora, {início, fim}, a partir da que o jogo daria. Ao ar livre, começa na câmera.
	 * Debaixo de teto, começa onde está o céu aberto mais perto: limpo dentro, tempestade fora.
	 */
	public static float[] neblina(float inicioDoJogo, float fimDoJogo) {
		float visao = visao(fimDoJogo);
		if (visao >= fimDoJogo) {
			return new float[] {inicioDoJogo, fimDoJogo};
		}
		if (aoArLivre || Float.isInfinite(raioLimpo)) {
			return new float[] {Math.min(inicioDoJogo, visao * 0.05F), visao};
		}
		float inicio = Math.min(raioLimpo, fimDoJogo);
		float fim = Math.min(fimDoJogo, raioLimpo + visao);
		return new float[] {inicio, Math.max(fim, inicio + 0.5F)};
	}

	public static boolean algumEfeito() {
		return manha > 0.001F || areia > 0.001F || poeira > 0.001F || cinzas > 0.001F || nublado > 0.001F;
	}

	/** A cor da neblina: a do bioma, puxada para a areia, a poeira, as cinzas ou o céu fechado. */
	public static float[] cor(float r, float g, float b) {
		float[] cor = {r, g, b};
		misturar(cor, 0.30F, 0.31F, 0.33F, nublado * 0.55F);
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

	/** O céu fechado dos raios secos agora, de 0 a 1. */
	public static float nublado() {
		return nublado;
	}

	/** A tempestade (de areia ou de poeira) no bioma do jogador agora, de 0 a 1, suavizada (lida pelo motor do vento). */
	public static float tempestade() {
		return Math.max(areia, poeira);
	}

	/** A tempestade de areia agora, de 0 a 1 (o motor do vento dá mais peso à rajada com areia). */
	public static float tempestadeDeAreia() {
		return areia;
	}
}
