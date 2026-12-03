package com.devilsden.criaturas.percepcao;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A VISÃO DA CRIATURA PELA LUZ NO JOGADOR (a V4, pacote 1; o plano da Alpha, 2.1 "A noite como jogo", item 2; a crítica do terror, A3; a
 * {@code lista-v4p1.md}, P-01 a P-03). O "ver" do jogo ignora a luz ({@code LivingEntity.getVisibilityPercent}, {@code :838-866}: só o
 * agachar, a invisibilidade e as cabeças): aqui a luz decide o alcance. O dilema do jogador: com luz, seguro de perto e visto de longe; no
 * escuro, escondido se quieto.
 * <ul>
 * <li><b>A luz nos olhos</b> é a do jogo para os monstros ({@code LevelReader.getMaxLocalRawBrightness}: o maior entre a luz de bloco e a do
 * céu menos o escurecer da hora). A céu aberto à meia-noite dá 4 (a penumbra); debaixo de um teto, ≤ 3 (o escuro).</li>
 * <li><b>O alcance:</b> o escuro (≤ 3) 8 blocos, agachado 4; a penumbra (4 a 7) de 16 a 24, agachado × 0,75; o claro (≥ 8) de 48 a 64;
 * a luz na mão (um item cujo bloco emite ≥ 8: a tocha, a lanterna) também de 48 a 64; sempre a ≤ 3. Sem cone: ela não precisa estar
 * virada para o jogador.</li>
 * <li><b>A linha de visão</b> é a forma VISUAL (o vidro deixa ver), a mesma do "viu" da V0.</li>
 * <li><b>O facho</b> ({@link #noFacho}): a luz na mão afasta só no cone de ±35° do olhar do jogador e a ≤ 8 blocos.</li>
 * </ul>
 * Os números são PROPOSTA (o plano, a tabela "Os números PROPOSTOS"); a V5 os calibra pelo medido.
 */
public final class Percepcao {
	/** Até esta luz nos olhos, o escuro. */
	public static final int ESCURO_ATE = 3;
	/** Desta luz em diante, o claro. */
	public static final int CLARO_DESDE = 8;
	public static final double ESCURO = 8.0;
	public static final double ESCURO_AGACHADO = 4.0;
	/** A penumbra: de 16 (a luz 4) a 24 (a luz 7). */
	public static final double PENUMBRA_MIN = 16.0;
	public static final double PENUMBRA_MAX = 24.0;
	public static final double PENUMBRA_AGACHADO = 0.75;
	/** O claro: de 48 (a luz 8) a 64 (a luz 15). */
	public static final double CLARO_MIN = 48.0;
	public static final double CLARO_MAX = 64.0;
	/** Sempre vê a esta distância (com a linha de visão). */
	public static final double SEMPRE = 3.0;
	/**
	 * O FARO (a V5-p2, 20/11/2026, a proposta 2 da calibração): a até 3 blocos ela o percebe MESMO através da parede (o calor do corpo, o
	 * cheiro). Sem ele, a caixa fechada era binária: sabendo onde ele estava, rompida sempre; sem saber, nunca achada, nem a 2 blocos.
	 */
	public static final double FARO = 3.0;
	/** A luz na mão conta desta emissão em diante (a tocha das almas 10, a tocha 14, a lanterna 15; a tocha de redstone 7 não). */
	public static final int LUZ_NA_MAO_MIN = 8;
	/** O facho: o meio cone do olhar (35°) e o alcance (8 blocos). */
	public static final double FACHO_GRAUS = 35.0;
	public static final double FACHO_ALCANCE = 8.0;
	static final double COS_DO_FACHO = Math.cos(Math.toRadians(FACHO_GRAUS));

	private Percepcao() {
	}

	/**
	 * O alcance da visão dela, em blocos, para um jogador com a {@code luzNosOlhos}, a {@code luzNaMao} (a emissão do item; 0 sem luz) e
	 * agachado ou não. Conta pura.
	 */
	public static double alcance(int luzNosOlhos, int luzNaMao, boolean agachado) {
		double pelaMao = luzNaMao >= LUZ_NA_MAO_MIN ? claro(luzNaMao) : 0.0;
		double pelaLuz;
		if (luzNosOlhos >= CLARO_DESDE) {
			pelaLuz = claro(luzNosOlhos);
		} else if (luzNosOlhos > ESCURO_ATE) {
			pelaLuz = PENUMBRA_MIN + (PENUMBRA_MAX - PENUMBRA_MIN) * (luzNosOlhos - (ESCURO_ATE + 1)) / (double) (CLARO_DESDE - 1 - (ESCURO_ATE + 1));
			if (agachado) {
				pelaLuz *= PENUMBRA_AGACHADO;
			}
		} else {
			pelaLuz = agachado ? ESCURO_AGACHADO : ESCURO;
		}
		return Math.max(SEMPRE, Math.max(pelaLuz, pelaMao));
	}

	/** O alcance no claro: de 48 (a luz 8) a 64 (a luz 15). */
	static double claro(int luz) {
		int l = Math.max(CLARO_DESDE, Math.min(15, luz));
		return CLARO_MIN + (CLARO_MAX - CLARO_MIN) * (l - CLARO_DESDE) / (double) (15 - CLARO_DESDE);
	}

	/** A luz nos olhos do jogador (a do jogo para os monstros). */
	public static int luzNosOlhos(Level level, Entity jogador) {
		return level.getMaxLocalRawBrightness(BlockPos.containing(jogador.getEyePosition()));
	}

	/** A luz na mão: a maior emissão entre a mão principal e a secundária (o bloco do item; 0 se o item não é bloco que emite). */
	public static int luzNaMao(LivingEntity jogador) {
		return Math.max(emissao(jogador.getMainHandItem()), emissao(jogador.getOffhandItem()));
	}

	/** A emissão de luz do bloco do item (a tocha 14; a lanterna 15; o que não é bloco, 0). */
	public static int emissao(ItemStack item) {
		if (item.isEmpty()) {
			return 0;
		}
		return Block.byItem(item.getItem()).defaultBlockState().getLightEmission();
	}

	/** Tem luz na mão que conta (≥ {@link #LUZ_NA_MAO_MIN})? */
	public static boolean temLuzNaMao(LivingEntity jogador) {
		return luzNaMao(jogador) >= LUZ_NA_MAO_MIN;
	}

	/**
	 * O ESCURO DO SUSTO (a J3, 26/11/2026; o pedido do dono de 22/11/2026: "no escuro ou andando durante a noite sem iluminação nenhuma"; a D1
	 * (a) do escopo): a luz de BLOCO nos olhos até {@link #ESCURO_ATE} (3) e nada que acende nas duas mãos (a regra do facho, a emissão ≥
	 * {@link #LUZ_NA_MAO_MIN}: a tocha 14, a lanterna 15, a tocha das almas 10; a tocha de redstone, 7, não conta). O céu da noite e a lua não
	 * contam: a céu aberto à meia-noite, sem tocha, é o escuro (a luz do céu menos o escurecer dá 4, a penumbra da VISÃO dela, mas a de bloco
	 * é 0). A tocha posta a até 10 blocos protege (a luz 14 cai 1 por bloco: a 10, 4); a que a J4 apaga tem luz 0. Conta pura.
	 */
	public static boolean semLuz(int luzDeBlocoNosOlhos, int luzNaMao) {
		return luzDeBlocoNosOlhos <= ESCURO_ATE && luzNaMao < LUZ_NA_MAO_MIN;
	}

	/** A luz de BLOCO nos olhos do jogador (só a das fontes: a tocha, a fogueira, o fogo, a lava; o céu não entra). */
	public static int luzDeBlocoNosOlhos(Entity jogador) {
		return jogador.level().getBrightness(LightLayer.BLOCK, BlockPos.containing(jogador.getEyePosition()));
	}

	/** O jogador está sem iluminação nenhuma agora (o {@link #semLuz(int, int)} com a luz dele)? */
	public static boolean semLuz(LivingEntity jogador) {
		return semLuz(luzDeBlocoNosOlhos(jogador), luzNaMao(jogador));
	}

	/** O jogador é alvo: vivo, nem espectador nem criativo. */
	public static boolean alvoValido(Entity e) {
		return e instanceof Player p && p.isAlive() && !p.isSpectator() && !p.isCreative();
	}

	/** O alcance da visão dela para este jogador agora (a luz nos olhos, a luz na mão, o agachar). */
	public static double alcance(Player jogador) {
		return alcance(luzNosOlhos(jogador.level(), jogador), luzNaMao(jogador), jogador.isShiftKeyDown());
	}

	/**
	 * Ela percebe o jogador? A até 3 blocos, sempre (o {@link #FARO}, mesmo através da parede); além, dentro do alcance pela luz e com a linha
	 * de visão (a forma VISUAL), do olho dela ao olho ou ao meio do corpo dele.
	 */
	public static boolean ve(Entity criatura, Player jogador) {
		if (!alvoValido(jogador) || jogador.level() != criatura.level()) {
			return false;
		}
		Vec3 olho = criatura.getEyePosition();
		double perto = olho.distanceToSqr(jogador.getEyePosition());
		if (perto <= FARO * FARO) {
			// o faro: tão perto, a parede não esconde
			return true;
		}
		double alcance = alcance(jogador);
		if (perto > alcance * alcance) {
			return false;
		}
		return linhaLivre(criatura, olho, jogador.getEyePosition())
				|| linhaLivre(criatura, olho, jogador.position().add(0.0, jogador.getBbHeight() * 0.5, 0.0));
	}

	/**
	 * Ela vê o MOB (o Topo do Nether, etapa 4, a presa)? A mesma regra do jogador, pela luz nos olhos DELE e sem a luz na mão: a até 3 blocos
	 * o faro; além, dentro do alcance pela luz ({@link #alcance(int, int, boolean)}: 8 no escuro coberto, 16 a 24 na penumbra) e com a linha
	 * VISUAL do olho dela ao olho ou ao meio do corpo dele.
	 */
	public static boolean veMob(Entity criatura, Entity mob) {
		if (mob == null || !mob.isAlive() || mob.level() != criatura.level()) {
			return false;
		}
		Vec3 olho = criatura.getEyePosition();
		double perto = olho.distanceToSqr(mob.getEyePosition());
		if (perto <= FARO * FARO) {
			return true;
		}
		double alcance = alcance(luzNosOlhos(mob.level(), mob), 0, false);
		if (perto > alcance * alcance) {
			return false;
		}
		return linhaLivre(criatura, olho, mob.getEyePosition()) || linhaLivre(criatura, olho, mob.position().add(0.0, mob.getBbHeight() * 0.5, 0.0));
	}

	/** Nenhum bloco no caminho (a forma VISUAL: o vidro deixa ver). */
	public static boolean linhaLivre(Entity quem, Vec3 de, Vec3 ate) {
		return quem.level().clip(new ClipContext(de, ate, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, quem)).getType() == HitResult.Type.MISS;
	}

	/**
	 * A LINHA DO GOLPE (a revisão independente, 21/11/2026): nenhum bloco com colisão do olho dela ao olho ou ao meio do corpo dele (a forma
	 * COLLIDER: a parede, a porta fechada, o vidro e o painel de vidro contam; o vidro e o painel têm a forma VISUAL vazia,
	 * {@code AbstractGlassBlock.java:17-19}, {@code IronBarsBlock.java:63-65}). O golpe, o aviso e o bote pedem esta linha; o "ver" (o
	 * {@link #ve}) segue pela VISUAL e pelo faro: ela vê pela janela e sente através da parede, mas não golpeia nem dá o bote através delas.
	 */
	public static boolean linhaDoGolpe(Entity quem, Entity alvo) {
		Vec3 olho = quem.getEyePosition();
		return linhaSemColisao(quem, olho, alvo.getEyePosition())
				|| linhaSemColisao(quem, olho, alvo.position().add(0.0, alvo.getBbHeight() * 0.5, 0.0));
	}

	/** Nenhum bloco com colisão no caminho (a forma COLLIDER). */
	public static boolean linhaSemColisao(Entity quem, Vec3 de, Vec3 ate) {
		return quem.level().clip(new ClipContext(de, ate, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, quem)).getType() == HitResult.Type.MISS;
	}

	/** O cosseno do ângulo entre o olhar do jogador e o ponto (1: bem no meio do olhar; −1: nas costas), em 3D. */
	public static double cossenoDoOlhar(Entity jogador, Vec3 ponto) {
		Vec3 ate = ponto.subtract(jogador.getEyePosition());
		double d = ate.length();
		if (d < 1.0E-6) {
			return 1.0;
		}
		return ate.dot(jogador.getViewVector(1.0F)) / d;
	}

	/**
	 * O ângulo no chão (em graus, de 0 a 180) entre a frente do jogador (a cabeça) e a criatura: 0 de frente, 180 bem nas costas. O flanco
	 * lê este ângulo.
	 */
	public static double anguloNoChao(Entity jogador, Vec3 ponto) {
		double dx = ponto.x - jogador.getX();
		double dz = ponto.z - jogador.getZ();
		if (dx * dx + dz * dz < 1.0E-8) {
			return 0.0;
		}
		return anguloNoChao(dx, dz, jogador.getYHeadRot());
	}

	/** A conta do {@link #anguloNoChao(Entity, Vec3)}: o ângulo entre a direção (dx, dz) e o olhar de giro {@code giro} (o yaw do jogo). */
	public static double anguloNoChao(double dx, double dz, float giro) {
		double para = Math.toDegrees(Math.atan2(-dx, dz));
		double diferenca = (para - giro) % 360.0;
		if (diferenca >= 180.0) {
			diferenca -= 360.0;
		} else if (diferenca < -180.0) {
			diferenca += 360.0;
		}
		return Math.abs(diferenca);
	}

	/**
	 * A criatura está no FACHO do jogador? Ele segura a luz (≥ 8), ela está a ≤ 8 blocos do olho dele, no cone de ±35° do olhar e sem bloco
	 * no caminho. Fora do facho, a luz na mão não a afasta (o flanco).
	 */
	public static boolean noFacho(Player jogador, Entity criatura) {
		if (!alvoValido(jogador) || !temLuzNaMao(jogador)) {
			return false;
		}
		Vec3 meio = criatura.position().add(0.0, criatura.getBbHeight() * 0.5, 0.0);
		if (jogador.getEyePosition().distanceToSqr(meio) > FACHO_ALCANCE * FACHO_ALCANCE) {
			return false;
		}
		return cossenoDoOlhar(jogador, meio) >= COS_DO_FACHO && linhaLivre(jogador, jogador.getEyePosition(), meio);
	}
}
