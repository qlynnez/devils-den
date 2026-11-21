package com.devilsden.atmosfera.client.vento;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;

import com.devilsden.atmosfera.DevilsDenAtmosfera;
import com.devilsden.atmosfera.TagsAtmosfera;
import com.devilsden.atmosfera.client.Ceu;
import com.devilsden.atmosfera.vento.CamaDoVento;
import com.devilsden.atmosfera.vento.CamaDoVento.Tocando;
import com.devilsden.atmosfera.vento.CatalogoDoVento;
import com.devilsden.atmosfera.vento.CatalogoDoVento.Laco;
import com.devilsden.atmosfera.vento.CatalogoDoVento.Rajada;
import com.devilsden.atmosfera.vento.ClimaDoVento;
import com.devilsden.atmosfera.vento.Exposicao;
import com.devilsden.atmosfera.vento.HoraDoVento;
import com.devilsden.atmosfera.vento.MusicaDaNoite;
import com.devilsden.atmosfera.vento.QuedaDoVento;
import com.devilsden.atmosfera.vento.Rajadas;
import com.devilsden.atmosfera.vento.RelogioDoVento;
import com.devilsden.atmosfera.vento.RuidoSuave;
import com.devilsden.nucleo.Medo;
import com.devilsden.nucleo.client.MedoNoCliente;
import com.devilsden.nucleo.som.AtenuacaoDoJogo;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O MOTOR DO VENTO que não se repete (a S2 da Alpha jogável, o pacote 2, 20/11/2026; o pedido 3 do dono: "o barulho do vento não ser
 * repetitivo"). Roda no fim de cada tique do cliente e toca as 4 camadas que o pacote 1 gerou ({@code sounds/vento/}, o manifesto):
 * <ul>
 * <li><b>a cama</b> (fora) e a sua <b>gêmea</b> (dentro, abafada), começando no MESMO tique, misturadas pela exposição com a potência
 * igual ({@link Exposicao}); o próximo segmento entra 80 tiques do arquivo antes do fim do atual ({@link CamaDoVento});</li>
 * <li><b>o assobio:</b> os 3 laços de 31, 37 e 43 s juntos, cada um com o tom (0,8 a 1,3) e o volume (0 a 0,4) mexidos por ruído suave
 * ({@link RuidoSuave}): a modulação é obrigatória;</li>
 * <li><b>as rajadas</b> por Poisson, com posição: contra o vento, ou na abertura quando o jogador está dentro ({@link Rajadas}).</li>
 * </ul>
 * E o que muda tudo: a altura e a tempestade (o volume da cama, {@link ClimaDoVento}), o bioma (a paleta), a noite (o tom, mais grave,
 * {@link HoraDoVento}) e a queda pelo {@code Medo} do diretor da noite, o presságio e o chamado do crepúsculo ({@link QuedaDoVento}).
 * <p>
 * <b>A pausa:</b> o relógio do motor é o tempo real só com o jogo rodando ({@link RelogioDoVento}); com o jogo pausado, o motor não faz
 * nada (nenhum {@code play}). <b>Os canais:</b> a cama e a gêmea são {@code stream} (2, e 4 nos 4 s do cruzamento); o assobio e as
 * rajadas são estáticos. <b>O silêncio</b> (fora da tag {@code vento}, na caverna, no presságio) por 5 s desliga tudo e solta os canais;
 * a volta começa um segmento novo (a entrada de 4 s do arquivo).
 * <p>
 * A música do jogo à noite sai pelo {@link #musica} (o {@code MusicaDaNoiteMixin}); o estado e os testes no jogo pelo comando
 * {@code ddc som} ({@link ComandoDoVento}). Como funciona: {@code docs/design/estudos/alpha-jogavel/docs-novos/23-o-som.md}, a seção 1.8.
 */
public final class MotorDoVento {
	private static final Logger LOG = DevilsDenAtmosfera.LOGGER;
	static final ResourceLocation MANIFESTO = DevilsDenAtmosfera.id("sounds/vento/manifesto.json");

	static final int MEDIR_EXPOSICAO_A_CADA = 10;
	static final int MEDIR_ALTURA_A_CADA = 20;
	static final int VIGIA_A_CADA = 20;
	/** A constante de tempo da exposição e do nível geral (~1 s) e a do volume da cama (~2 s), em tiques. */
	static final double SUAVE_EXPOSICAO = 20.0;
	static final double SUAVE_VOLUME = 40.0;
	/** A presença no bioma do vento entra e sai em 3 s. */
	static final double PRESENCA_TIQUES = 60.0;
	/** O silêncio que desliga tudo (e solta os canais). */
	static final double SILENCIO_PARA_DESLIGAR = 100.0;
	static final float AUDIVEL = 0.01F;
	static final float ASSOBIO_VOLUME = 0.4F;
	static final float ASSOBIO_TOM_MIN = 0.8F;
	static final float ASSOBIO_TOM_MAX = 1.3F;
	/** De onde o vento vem: o oeste (ele sopra para o leste, +x, como as partículas do {@code Ceu}). */
	static final double CONTRA_O_VENTO = Math.PI;
	static final double CONE_DO_VENTO = Math.toRadians(75.0);
	/** A distância até a parede que conta como chão em volta, para a altura. */
	static final int RAIO_DO_CHAO = 16;
	/** A música vazia da noite: a que corta a do jogo e a que só não deixa começar outra (a Q28). */
	static final Music NOITE_CORTADA = new Music(Holder.direct(SoundEvents.EMPTY), 12000, 24000, true);
	static final Music NOITE_SEM_NOVA = new Music(Holder.direct(SoundEvents.EMPTY), 12000, 24000, false);

	private static volatile CatalogoDoVento catalogo;
	private static String erroDoCatalogo;

	private static final RelogioDoVento RELOGIO = new RelogioDoVento();
	private static Random sorte = new Random();
	private static CamaDoVento cama;
	private static QuedaDoVento queda;
	private static Rajadas rajadas;
	private static SomDoVento[] assobio = new SomDoVento[0];
	private static RuidoSuave[] tomDoAssobio = new RuidoSuave[0];
	private static RuidoSuave[] volumeDoAssobio = new RuidoSuave[0];
	private static double[] assobioDesde = new double[0];
	private static double proximaRajada = -1;
	private static double proximaRetomada;
	private static ClientLevel mundo;
	private static boolean ligado;
	private static double silencio;
	private static long passo;

	static float e = 1F;
	static float a = 1F;
	private static float alvoE = 1F;
	private static float alvoA = 1F;
	static float presenca;
	static float volumeDaCama = 0.5F;
	static float tomDeFora = 1F;
	static float ganho = 1F;
	static float medo;
	static float alturaReforco;
	static double alturaAcimaDoChao;
	static boolean aoArLivre = true;
	static int abertas = Exposicao.DIRECOES;
	static float distanciaDaAbertura;
	static int tetoAcima;
	private static Vec3 abertura;
	static String bioma = "";
	static boolean noVento;
	static boolean deserto;
	static MusicaDaNoite.Estado estadoDaMusica = MusicaDaNoite.Estado.DO_JOGO;

	private static float medoDeTeste;
	private static double segurarTeste;
	static boolean registro;
	static int semCanal;
	static int perdidos;
	static int rajadasTocadas;
	private static double avisouSemCanal = -1e9;

	private MotorDoVento() {
	}

	// ------------------------------------------------------------------------------------------- o manifesto

	/** Lê o manifesto (no começo e a cada recarga de recursos: o {@link CatalogoNoCliente}). Sem ele, o vento fica mudo e o log diz. */
	static void recarregar(ResourceManager recursos) {
		try (Reader leitor = recursos.getResourceOrThrow(MANIFESTO).openAsReader()) {
			CatalogoDoVento c = CatalogoDoVento.ler(leitor);
			catalogo = c;
			erroDoCatalogo = null;
			LOG.info("[vento] o manifesto: {} segmentos da cama, {} laços do assobio, {} rajadas", c.cama().size(), c.assobio().size(),
					c.rajadas().size());
		} catch (Exception ex) {
			catalogo = null;
			erroDoCatalogo = ex.toString();
			LOG.error("[vento] o manifesto do vento não carregou ({}): o vento fica mudo", MANIFESTO, ex);
		}
	}

	// ------------------------------------------------------------------------------------------- o tique

	/** O fim de cada tique do cliente (o {@code ClientTickEvents.END_CLIENT_TICK}). */
	public static void tique(Minecraft mc) {
		long agora = Util.getNanos();
		ClientLevel level = mc.level;
		LocalPlayer jogador = mc.player;
		if (level == null || jogador == null) {
			desligar(mc, "fora do mundo");
			mundo = null;
			RELOGIO.zerar();
			return;
		}
		if (level != mundo) {
			desligar(mc, "o mundo novo");
			mundo = level;
			RELOGIO.zerar();
			novaSessao();
		}
		boolean pausado = mc.isPaused();
		double dt = RELOGIO.avancar(agora, pausado);
		if (pausado || dt <= 0) {
			return;
		}
		CatalogoDoVento cat = catalogo;
		if (cat == null) {
			return;
		}
		if (mudo(mc)) {
			desligar(mc, "o volume do ambiente (ou o geral) em 0");
			return;
		}
		passo++;
		medir(level, jogador);
		suavizar(dt, cat);
		medo = Math.max(MedoNoCliente.nivel(), medoDeTeste(dt));
		long hora = level.getDayTime();
		queda.avancar(dt, medo, hora);
		ganho = queda.ganho();
		tomDeFora = HoraDoVento.tomDeFora(hora);
		float geral = presenca * a * ganho;
		if (geral < AUDIVEL) {
			silencio += dt;
			if (ligado && silencio >= SILENCIO_PARA_DESLIGAR) {
				desligar(mc, "o silêncio (fora do vento, no fundo ou no presságio)");
			}
		} else {
			silencio = 0;
		}
		if (!ligado) {
			if (geral < AUDIVEL) {
				return;
			}
			ligar();
		}
		cama(mc, cat, dt, geral);
		assobio(mc, cat, geral);
		rajadas(mc, level, jogador, cat, geral);
	}

	private static boolean mudo(Minecraft mc) {
		return mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0F || mc.options.getSoundSourceVolume(SoundSource.AMBIENT) <= 0F;
	}

	private static void novaSessao() {
		sorte = new Random(Util.getNanos() ^ 0x5851F42D4C957F2DL);
		cama = null;
		queda = new QuedaDoVento(new Random(sorte.nextLong()));
		rajadas = new Rajadas(new Random(sorte.nextLong()));
		proximaRajada = -1;
		proximaRetomada = 0;
		e = 1F;
		a = 1F;
		alvoE = 1F;
		alvoA = 1F;
		presenca = 0F;
		silencio = 0;
		passo = 0;
	}

	private static void ligar() {
		ligado = true;
		silencio = 0;
		if (registro) {
			LOG.info("[vento] o motor ligou (bioma {}, e={}, a={})", bioma, f2(e), f2(a));
		}
	}

	/** Para todos os sons do motor e solta os canais. */
	static void desligar(Minecraft mc, String porque) {
		if (!ligado && assobio.length == 0 && (cama == null || cama.tocando().isEmpty())) {
			return;
		}
		SoundManager sm = mc.getSoundManager();
		if (cama != null) {
			cama.parar();
			for (Tocando t : cama.acabados()) {
				pararSons(sm, t);
			}
		}
		for (int i = 0; i < assobio.length; i++) {
			if (assobio[i] != null) {
				assobio[i].parar();
				sm.stop(assobio[i]);
				assobio[i] = null;
			}
		}
		proximaRajada = -1;
		if (ligado && registro) {
			LOG.info("[vento] o motor desligou: {}", porque);
		}
		ligado = false;
	}

	// ------------------------------------------------------------------------------------------- o que se mede no mundo

	private static void medir(ClientLevel level, LocalPlayer jogador) {
		Vec3 olhos = jogador.getEyePosition();
		Holder<Biome> b = level.getBiome(BlockPos.containing(olhos));
		noVento = b.is(TagsAtmosfera.VENTO);
		deserto = b.is(TagsAtmosfera.TEMPESTADE_DE_AREIA);
		bioma = b.unwrapKey().map(k -> k.location().toString()).orElse("");
		if (passo % MEDIR_EXPOSICAO_A_CADA == 1) {
			medirExposicao(level, jogador, olhos);
		}
		if (passo % MEDIR_ALTURA_A_CADA == 1) {
			medirAltura(level, olhos);
		}
	}

	/**
	 * A exposição: ao ar livre, se nada acima dos olhos barra o movimento (o mapa de alturas: o teto e o vidro contam); debaixo de teto,
	 * os {@link Exposicao#DIRECOES} raios na altura dos olhos até {@link Exposicao#ALCANCE} blocos: a direção é aberta quando o 1º ponto
	 * com céu se alcança sem bater em nada (o {@code clip} pela colisão).
	 */
	private static void medirExposicao(ClientLevel level, LocalPlayer jogador, Vec3 olhos) {
		int yOlhos = Mth.floor(olhos.y);
		int topo = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(olhos.x), Mth.floor(olhos.z));
		if (yOlhos >= topo) {
			aoArLivre = true;
			abertas = Exposicao.DIRECOES;
			distanciaDaAbertura = 0F;
			tetoAcima = 0;
			abertura = null;
			alvoE = 1F;
			alvoA = 1F;
			return;
		}
		aoArLivre = false;
		int n = 0;
		float menor = Float.POSITIVE_INFINITY;
		Vec3 melhor = null;
		for (int i = 0; i < Exposicao.DIRECOES; i++) {
			double angulo = i * 2.0 * Math.PI / Exposicao.DIRECOES;
			double dx = Math.cos(angulo);
			double dz = Math.sin(angulo);
			for (int d = 1; d <= Exposicao.ALCANCE; d++) {
				double x = olhos.x + dx * d;
				double z = olhos.z + dz * d;
				if (yOlhos >= level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z))) {
					Vec3 ponto = new Vec3(x, olhos.y, z);
					HitResult bateu = level.clip(new ClipContext(olhos, ponto, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, jogador));
					if (bateu.getType() == HitResult.Type.MISS) {
						n++;
						if (d < menor) {
							menor = d;
							melhor = ponto;
						}
					}
					break;
				}
			}
		}
		abertas = n;
		distanciaDaAbertura = menor;
		tetoAcima = topo - yOlhos;
		abertura = melhor;
		alvoE = Exposicao.exposicao(false, n, menor);
		alvoA = Exposicao.nivel(false, n, menor, tetoAcima);
	}

	/** A altura acima do chão em volta: o menor de 8 pontos a 16 blocos (a rua entre os prédios, o pé do morro). */
	private static void medirAltura(ClientLevel level, Vec3 olhos) {
		int chao = Integer.MAX_VALUE;
		for (int i = 0; i < 8; i++) {
			double angulo = i * Math.PI / 4.0;
			int h = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(olhos.x + Math.cos(angulo) * RAIO_DO_CHAO),
					Mth.floor(olhos.z + Math.sin(angulo) * RAIO_DO_CHAO));
			if (h > level.getMinBuildHeight()) {
				chao = Math.min(chao, h);
			}
		}
		alturaAcimaDoChao = chao == Integer.MAX_VALUE ? 0.0 : olhos.y - chao;
		alturaReforco = ClimaDoVento.reforcoDaAltura(alturaAcimaDoChao);
	}

	private static void suavizar(double dt, CatalogoDoVento cat) {
		double k = 1.0 - Math.exp(-dt / SUAVE_EXPOSICAO);
		e += (float) ((alvoE - e) * k);
		a += (float) ((alvoA - a) * k);
		presenca = Mth.clamp(presenca + (float) ((noVento ? 1.0 : -1.0) * dt / PRESENCA_TIQUES), 0F, 1F);
		float alvoV = ClimaDoVento.volumeDaCama(cat.volumeDeHoje(), alturaReforco, Ceu.tempestade());
		volumeDaCama += (float) ((alvoV - volumeDaCama) * (1.0 - Math.exp(-dt / SUAVE_VOLUME)));
	}

	// ------------------------------------------------------------------------------------------- a cama e a gêmea

	private static void cama(Minecraft mc, CatalogoDoVento cat, double dt, float geral) {
		SoundManager sm = mc.getSoundManager();
		if (cama == null) {
			cama = new CamaDoVento(cat.cruzamentoTiques(), new Random(sorte.nextLong()));
		}
		Map<String, Double> pesos = cat.pesos(bioma, Ceu.tempestade() >= ClimaDoVento.TEMPESTADE_NO_SORTEIO);
		Tocando novo = cama.avancar(dt, tomDeFora, cat.cama(), pesos);
		for (Tocando t : cama.acabados()) {
			pararSons(sm, t);
		}
		float v = volumeDaCama * geral;
		float fora = Exposicao.cama(e);
		float dentro = Exposicao.gemea(e);
		if (novo != null) {
			tocarSegmento(sm, novo, v * fora, v * dentro);
		}
		for (Tocando t : cama.tocando()) {
			float tom = t.tomDoPar() * tomDeFora;
			if (t.som instanceof SomDoVento s) {
				s.ajustar(v * fora, tom);
			}
			if (t.somDaGemea instanceof SomDoVento g) {
				g.ajustar(v * dentro, tom);
			}
		}
		if (passo % VIGIA_A_CADA == 0) {
			vigiarCama(sm, cat);
		}
	}

	private static void tocarSegmento(SoundManager sm, Tocando t, float volumeFora, float volumeDentro) {
		float tom = t.tomDoPar() * tomDeFora;
		SomDoVento s = new SomDoVento(som(t.segmento().evento()), false);
		SomDoVento g = new SomDoVento(som(t.segmento().eventoDaGemea()), false);
		s.ajustar(volumeFora, tom);
		g.ajustar(volumeDentro, tom);
		sm.play(s);
		sm.play(g);
		t.som = s;
		t.somDaGemea = g;
		if (!sm.isActive(s) || !sm.isActive(g)) {
			semCanal(t.segmento().id() + " (streaming)");
		}
		if (registro) {
			LOG.info("[vento] cama {} ({}, {}) {} tiques, tom {}x{}; e={} a={} V={}; Medo {} queda {} dB ({}); noite {}; bioma {}",
					t.segmento().id(), t.segmento().timbre(), t.segmento().forca(), t.segmento().tiques(), f3(t.tomDoPar()), f3(tomDeFora),
					f2(e), f2(a), f2(volumeDaCama), f2(medo), f1(queda.queda()), queda.fonte(), f2(HoraDoVento.noite(mundo.getDayTime())), bioma);
		}
	}

	/** O segmento que devia tocar e não toca (o recarregar dos recursos, o canal que faltou): recomeça com um segmento novo. */
	private static void vigiarCama(SoundManager sm, CatalogoDoVento cat) {
		Tocando atual = cama.atual();
		if (atual == null || !(atual.som instanceof SomDoVento s) || RELOGIO.tiques() < proximaRetomada) {
			return;
		}
		if (atual.cabeca() > 10 && atual.falta() > cat.cruzamentoTiques() + 10 && !sm.isActive(s)) {
			perdidos++;
			LOG.warn("[vento] o segmento {} parou de tocar antes da hora: um segmento novo entra", atual.segmento().id());
			cama.parar();
			for (Tocando t : cama.acabados()) {
				pararSons(sm, t);
			}
			proximaRetomada = RELOGIO.tiques() + 200;
		}
	}

	private static void pararSons(SoundManager sm, Tocando t) {
		if (t.som instanceof SomDoVento s) {
			s.parar();
			sm.stop(s);
		}
		if (t.somDaGemea instanceof SomDoVento g) {
			g.parar();
			sm.stop(g);
		}
	}

	// ------------------------------------------------------------------------------------------- o assobio

	private static void assobio(Minecraft mc, CatalogoDoVento cat, float geral) {
		List<Laco> lacos = cat.assobio();
		if (assobio.length != lacos.size()) {
			desligarAssobio(mc.getSoundManager());
			assobio = new SomDoVento[lacos.size()];
			tomDoAssobio = new RuidoSuave[lacos.size()];
			volumeDoAssobio = new RuidoSuave[lacos.size()];
			assobioDesde = new double[lacos.size()];
		}
		SoundManager sm = mc.getSoundManager();
		double agora = RELOGIO.tiques();
		for (int i = 0; i < lacos.size(); i++) {
			if (tomDoAssobio[i] == null) {
				tomDoAssobio[i] = new RuidoSuave(sorte.nextLong(), 20.0 * (8.0 + 12.0 * sorte.nextDouble()));
				volumeDoAssobio[i] = new RuidoSuave(sorte.nextLong(), 20.0 * (8.0 + 7.0 * sorte.nextDouble()));
			}
			float tom = ASSOBIO_TOM_MIN + (ASSOBIO_TOM_MAX - ASSOBIO_TOM_MIN) * (float) tomDoAssobio[i].valor(agora);
			float volume = ASSOBIO_VOLUME * (float) volumeDoAssobio[i].valor(agora) * geral;
			SomDoVento s = assobio[i];
			if (s == null) {
				s = new SomDoVento(som(lacos.get(i).evento()), true);
				s.ajustar(volume, tom);
				sm.play(s);
				assobio[i] = s;
				assobioDesde[i] = agora;
				if (!sm.isActive(s)) {
					semCanal(lacos.get(i).id() + " (estático)");
				}
				continue;
			}
			s.ajustar(volume, tom);
			if (passo % VIGIA_A_CADA == 0 && agora - assobioDesde[i] > 40 && !sm.isActive(s)) {
				perdidos++;
				assobio[i] = null;
			}
		}
	}

	private static void desligarAssobio(SoundManager sm) {
		for (int i = 0; i < assobio.length; i++) {
			if (assobio[i] != null) {
				assobio[i].parar();
				sm.stop(assobio[i]);
			}
		}
	}

	// ------------------------------------------------------------------------------------------- as rajadas

	private static void rajadas(Minecraft mc, ClientLevel level, LocalPlayer jogador, CatalogoDoVento cat, float geral) {
		double agora = RELOGIO.tiques();
		float tempestade = Ceu.tempestade();
		Tocando atual = cama.atual();
		double taxa = Rajadas.porMinuto(atual == null ? null : atual.segmento().forca(), alturaReforco, tempestade);
		if (proximaRajada < 0) {
			proximaRajada = agora + rajadas.intervalo(taxa);
			return;
		}
		if (agora < proximaRajada) {
			return;
		}
		proximaRajada = agora + rajadas.intervalo(taxa);
		if (ganho < 0.05F || presenca < 0.5F || geral < 0.02F) {
			return;
		}
		boolean areia = Ceu.tempestadeDeAreia() > 0.5F;
		Rajada r = rajadas.sortear(cat.rajadas(), x -> Rajadas.pesoDoTipo(x.tipo(), areia, deserto));
		Vec3 olhos = jogador.getEyePosition();
		Vec3 onde = ondeDaRajada(olhos, tempestade);
		float forca = (0.4F + 0.6F * sorte.nextFloat()) * (1F + 0.3F * tempestade);
		float volume = Math.min(1F, forca) * presenca * a * ganho * (aoArLivre ? 1F : 0.5F + 0.5F * e);
		float tom = 0.85F + 0.3F * sorte.nextFloat();
		// o nível desenhado é o do jogo puro; com o Sound Physics no jogo (a lei dele sobe até 6 dB), o volume tocado desce para o mesmo
		// nível (a conta do núcleo, a revisão independente de 21/11/2026). A distância é a do ouvinte do OpenAL: a câmera.
		double distancia = onde.distanceTo(mc.gameRenderer.getMainCamera().getPosition());
		float tocado = Rajadas.volumeDaRajada(volume, distancia);
		if (tocado <= 0F) {
			return;
		}
		SimpleSoundInstance s = new SimpleSoundInstance(som(r.evento()), SoundSource.AMBIENT, tocado, tom, SoundInstance.createUnseededRandom(),
				false, 0, SoundInstance.Attenuation.LINEAR, onde.x, onde.y, onde.z, false);
		mc.getSoundManager().play(s);
		rajadasTocadas++;
		if (registro) {
			LOG.info("[vento] rajada {} ({}) a {} blocos, volume {} (tocado {}{}), tom {}; {}; taxa {}/min", r.id(), r.tipo(), f1(distancia),
					f2(volume), f2(tocado), AtenuacaoDoJogo.comSoundPhysics() ? ", o Sound Physics" : "", f2(tom),
					!aoArLivre && abertura != null && e < 0.5F ? "na abertura" : aoArLivre ? "ao ar livre" : "lá fora (o jogador debaixo de teto)",
					f1(taxa));
		}
	}

	/** Dentro (com abertura), na abertura mais perto, 2 a 6 blocos para fora; fora, a 8 a 20 blocos contra o vento (80%) ou em volta. */
	private static Vec3 ondeDaRajada(Vec3 olhos, float tempestade) {
		if (!aoArLivre && e < 0.5F && abertura != null) {
			Vec3 dir = new Vec3(abertura.x - olhos.x, 0.0, abertura.z - olhos.z);
			dir = dir.lengthSqr() < 1e-6 ? new Vec3(-1.0, 0.0, 0.0) : dir.normalize();
			return abertura.add(dir.scale(2.0 + 4.0 * sorte.nextDouble())).add(0.0, 2.0 * sorte.nextDouble(), 0.0);
		}
		double perto = tempestade > 0.3F ? tempestade : 0.0;
		double min = Mth.lerp(perto, 8.0, 3.0);
		double max = Mth.lerp(perto, 20.0, 10.0);
		double distancia = min + (max - min) * sorte.nextDouble();
		double angulo = sorte.nextDouble() < 0.8 ? CONTRA_O_VENTO + (sorte.nextDouble() * 2.0 - 1.0) * CONE_DO_VENTO
				: sorte.nextDouble() * 2.0 * Math.PI;
		return olhos.add(Math.cos(angulo) * distancia, 4.0 * sorte.nextDouble(), Math.sin(angulo) * distancia);
	}

	// ------------------------------------------------------------------------------------------- a música da noite (a Q28)

	/**
	 * A música do jogo à noite sai (o {@code MusicaDaNoiteMixin}, no {@code Minecraft.getSituationalMusic}): só no mundo de cima e só no
	 * lugar da música do jogo (a do bioma, a de sempre, a do criativo); o menu, os créditos, o fim e a de baixo d'água ficam.
	 */
	public static Music musica(Minecraft mc, Music original) {
		if (mc.player == null || mc.level == null || original == null || mc.level.dimension() != Level.OVERWORLD) {
			return original;
		}
		if (original == Musics.MENU || original == Musics.CREDITS || original == Musics.UNDER_WATER || original == Musics.END
				|| original == Musics.END_BOSS) {
			return original;
		}
		if (mc.screen != null && mc.screen.getBackgroundMusic() != null) {
			return original;
		}
		MusicaDaNoite.Estado estado = MusicaDaNoite.estado(mc.level.getDayTime());
		if (estado != estadoDaMusica && registro) {
			LOG.info("[vento] a música: {} (o relógio {})", estado, HoraDoVento.relogio(mc.level.getDayTime()));
		}
		estadoDaMusica = estado;
		return switch (estado) {
			case CORTADA -> NOITE_CORTADA;
			case SEM_NOVA -> NOITE_SEM_NOVA;
			default -> original;
		};
	}

	// ------------------------------------------------------------------------------------------- o Medo de teste e o comando

	private static float medoDeTeste(double dt) {
		if (segurarTeste > 0) {
			segurarTeste -= dt;
			return medoDeTeste;
		}
		if (medoDeTeste > 0F) {
			medoDeTeste = (float) (medoDeTeste * Math.pow(0.5, dt / Medo.MEIA_VIDA_TIQUES));
			if (medoDeTeste < Medo.PISO) {
				medoDeTeste = 0F;
			}
		}
		return medoDeTeste;
	}

	/**
	 * Um Medo DE TESTE só do motor ({@code ddc som teste medo}): segura {@code segundos} e cai como o do núcleo. O {@code MedoNoCliente}
	 * não muda (o contrato da R-A1: quem escreve é só o diretor da V5); o motor usa o maior dos dois.
	 */
	static void testeDeMedo(float nivel, int segundos) {
		medoDeTeste = Medo.limitar(nivel);
		segurarTeste = Math.max(0, segundos) * 20.0;
		LOG.info("[vento] o Medo de teste: {} por {} s", f2(medoDeTeste), segundos);
	}

	static boolean alternarRegistro(Boolean liga) {
		registro = liga == null ? !registro : liga;
		LOG.info("[vento] o registro: {}", registro ? "ligado" : "desligado");
		return registro;
	}

	/** O estado do motor, em linhas (o {@code ddc som}). */
	static List<String> estado(Minecraft mc) {
		List<String> l = new ArrayList<>();
		CatalogoDoVento cat = catalogo;
		if (cat == null) {
			l.add("[vento] SEM o manifesto: " + (erroDoCatalogo == null ? "ainda não carregou" : erroDoCatalogo));
			return l;
		}
		l.add(String.format(Locale.ROOT, "[vento] ligado=%s; bioma %s (na tag vento: %s); presença %.2f; o relógio do motor %.0f tiques",
				ligado ? "sim" : "não", bioma, noVento ? "sim" : "não", presenca, RELOGIO.tiques()));
		Tocando atual = cama == null ? null : cama.atual();
		if (atual != null) {
			l.add(String.format(Locale.ROOT, "[vento] cama %s (%s, %s) cabeça %.0f/%d, tom %.3fx%.3f; tocando %d; sorteios %d; os últimos %s",
					atual.segmento().id(), atual.segmento().timbre(), atual.segmento().forca(), atual.cabeca(), atual.segmento().tiques(),
					atual.tomDoPar(), tomDeFora, cama.tocando().size(), cama.sorteios(), cama.ultimos()));
		} else {
			l.add("[vento] cama: nada tocando");
		}
		l.add(String.format(Locale.ROOT,
				"[vento] e=%.2f a=%.2f (ao ar livre %s; abertas %d/%d; a abertura a %.0f blocos; teto %d); V=%.2f (a altura %.1f blocos, reforço %.2f; a tempestade %.2f)",
				e, a, aoArLivre ? "sim" : "não", abertas, Exposicao.DIRECOES, distanciaDaAbertura, tetoAcima, volumeDaCama, alturaAcimaDoChao,
				alturaReforco, Ceu.tempestade()));
		if (queda != null) {
			l.add(String.format(Locale.ROOT, "[vento] Medo %.2f (o do núcleo %.2f, o de teste %.2f); queda %.1f dB (alvo %.1f, %s), ganho %.2f; noite %.2f, tom de fora %.3f",
					medo, MedoNoCliente.nivel(), medoDeTeste, queda.queda(), queda.alvo(), queda.fonte(), ganho,
					mc.level == null ? 0F : HoraDoVento.noite(mc.level.getDayTime()), tomDeFora));
		}
		StringBuilder sb = new StringBuilder("[vento] assobio:");
		for (SomDoVento s : assobio) {
			sb.append(s == null ? " -" : String.format(Locale.ROOT, " tom %.2f vol %.2f;", s.tomAgora(), s.volumeAgora()));
		}
		sb.append(String.format(Locale.ROOT, " rajadas tocadas %d (a próxima em %.1f s)", rajadasTocadas,
				proximaRajada < 0 ? -1.0 : (proximaRajada - RELOGIO.tiques()) / 20.0));
		l.add(sb.toString());
		l.add(String.format(Locale.ROOT, "[vento] os canais: %s; sem canal %d; perdidos %d; a música %s; o Sound Physics %s",
				mc.getSoundManager().getDebugString(), semCanal, perdidos, estadoDaMusica, AtenuacaoDoJogo.comSoundPhysics()
						? String.format(Locale.ROOT, "no jogo (o fator %.2f: as rajadas descontam a lei dele)", AtenuacaoDoJogo.fatorDoSoundPhysics())
						: "fora"));
		return l;
	}

	// ------------------------------------------------------------------------------------------- miúdos

	private static ResourceLocation som(String evento) {
		return new ResourceLocation(DevilsDenAtmosfera.MOD_ID, evento);
	}

	private static void semCanal(String qual) {
		semCanal++;
		if (RELOGIO.tiques() - avisouSemCanal > 1200) {
			avisouSemCanal = RELOGIO.tiques();
			LOG.warn("[vento] sem canal de som para {} (o som fica mudo; a F3 mostra os canais)", qual);
		}
	}

	private static String f1(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}

	private static String f2(double v) {
		return String.format(Locale.ROOT, "%.2f", v);
	}

	private static String f3(double v) {
		return String.format(Locale.ROOT, "%.3f", v);
	}
}
