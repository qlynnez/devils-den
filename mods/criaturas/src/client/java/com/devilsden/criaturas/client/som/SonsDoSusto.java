package com.devilsden.criaturas.client.som;

import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.goals.caca.CenaDoSusto;
import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;
import com.devilsden.criaturas.som.SonsDaCriatura;
import com.devilsden.criaturas.som.VozDaCriatura;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * OS SONS DA CENA DO SUSTO, só no ouvido da vítima (a J3, 26/11/2026; o pedido da J3, item 10): "na cabeça" (na posição de quem ouve, que o
 * som segue a cada tique, sem atenuação), pela semente da cena ({@link CenaDoSusto}). O {@code client/SustoNaTela} chama:
 * <ul>
 * <li><b>a respiração</b> dela no aviso (o {@code voz.respiracao}, a camada perto: a voz do genoma dela, no tom dela e do subconjunto
 * dela);</li>
 * <li><b>o impacto</b> grave e <b>o chiado</b> no susto (o {@code susto.impacto} e o {@code susto.chiado}, feitos por código no lab: o ruído e
 * o baque), a variante e o tom da cena.</li>
 * </ul>
 * A voz dela no 108 (o grito ou o alarme) não é daqui: é do {@link TocadorDaCriatura}, com posição, e os outros jogadores a ouvem também. Com o
 * mod do dev (o jogo de teste), cada toque escreve a linha {@code [som] susto ...} no log (a prova da rodada).
 */
public final class SonsDoSusto {
	/** O volume da respiração no ouvido (perto, mas abaixo da voz da caça: é um sussurro), do impacto e do chiado. PROPOSTA. */
	static final float RESPIRACAO = 0.85F;
	static final float IMPACTO = 1.0F;
	static final float CHIADO = 0.7F;

	private SonsDoSusto() {
	}

	/** A respiração dela no ouvido (o aviso do susto); devolve o som tocado (o {@code FIM} o para), ou null. */
	@Nullable
	public static SoundInstance respiracao(CriaturaDoVirus c, CenaDoSusto x) {
		SoundEvent e = SonsDaCriatura.evento(Som.VOZ_RESPIRACAO, Camada.PERTO);
		if (e == null) {
			return null;
		}
		VozDaCriatura voz = VozDaCriatura.de(c.genoma());
		long vez = x.semente() & 0xFFFF;
		int entrada = voz.entradaDaVoz(Math.max(1, entradas(e)), vez, -1);
		return tocar(e, RESPIRACAO, voz.tomDaVez(vez), entrada, x.semente(), "a respiração no ouvido");
	}

	/** O impacto grave e o chiado do susto, a variante e o tom da cena. */
	public static void impactoEChiado(CenaDoSusto x) {
		SoundEvent impacto = SonsDaCriatura.evento(Som.SUSTO_IMPACTO, Camada.PERTO);
		SoundEvent chiado = SonsDaCriatura.evento(Som.SUSTO_CHIADO, Camada.PERTO);
		if (impacto != null) {
			tocar(impacto, IMPACTO, x.tomDoImpacto(), x.impacto(), x.semente(), "o impacto");
		}
		if (chiado != null) {
			tocar(chiado, CHIADO, x.tomDoChiado(), x.chiado(), x.semente() ^ 0x5A5AL, "o chiado");
		}
	}

	/** Para o som (o fim da cena). */
	public static void parar(@Nullable SoundInstance som) {
		if (som != null) {
			Minecraft.getInstance().getSoundManager().stop(som);
		}
	}

	private static SoundInstance tocar(SoundEvent e, float volume, float tom, int entrada, long semente, String rotulo) {
		NoOuvido som = new NoOuvido(e, volume, tom, entrada, semente);
		Minecraft.getInstance().getSoundManager().play(som);
		if (TocadorDaCriatura.LOG) {
			DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[som] susto: %s (%s), vol %.2f, tom %.2f, entrada %d, a semente da cena %d", rotulo,
					e.getLocation(), volume, tom, entrada, semente));
		}
		return som;
	}

	/** Quantas entradas o evento tem no {@code sounds.json} carregado (o peso total: todas têm o peso 1). */
	private static int entradas(SoundEvent e) {
		WeighedSoundEvents w = Minecraft.getInstance().getSoundManager().getSoundEvent(e.getLocation());
		return w == null ? 0 : w.getWeight();
	}

	/**
	 * Um som na cabeça de quem ouve: na posição da câmera, seguida a cada tique, sem atenuação, com a entrada escolhida (o sorteio do
	 * {@link SomDaCriatura}). Não o {@code relative} em (0, 0, 0): a legenda do jogo (o {@code SubtitleOverlay} do 1.20.1) usa o x, y, z cru e
	 * apontava a seta para a origem do mundo (a revisão independente, 28/11/2026); na posição dele, a seta some.
	 */
	static final class NoOuvido extends AbstractTickableSoundInstance {
		NoOuvido(SoundEvent evento, float volume, float tom, int entrada, long semente) {
			super(evento, SoundSource.HOSTILE, new SomDaCriatura.Escolha(entrada, semente));
			this.volume = volume;
			this.pitch = tom;
			this.relative = false;
			this.attenuation = SoundInstance.Attenuation.NONE;
			this.seguir();
		}

		private void seguir() {
			Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
			Vec3 p = camera.getPosition();
			this.x = p.x;
			this.y = p.y;
			this.z = p.z;
		}

		@Override
		public void tick() {
			this.seguir();
		}
	}
}
