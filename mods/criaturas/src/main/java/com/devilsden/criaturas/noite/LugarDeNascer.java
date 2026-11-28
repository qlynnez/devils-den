package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.Locale;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O LUGAR DE NASCER (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.4 e 4.6; o tronco da V0, que o diretor tinha dentro): as buscas no mundo,
 * SÓ em chunk que tica (o {@code isPositionEntityTicking} antes de ler qualquer bloco: ler bloco de chunk não carregado o carrega no fio
 * principal), uma coluna por tentativa, espalhadas pelos tiques ({@link DiretorDaNoite#LUGARES_POR_TIQUE} por tique).
 * <ul>
 * <li><b>a caçada</b> ({@link #daCacada}): a 24 a 64 blocos, fora da TELA de todos (o cone largo, {@link #naTela}), a ≥ 24 de todo jogador
 * e do ponto de nascer do mundo, na luz de bloco 0; a nota prefere o chão mole (ela sai da terra) e o escuro de uma estrutura (coberto).
 * Nunca a menos de 16;</li>
 * <li><b>a encenação</b> ({@link #daEncenacao}: o vulto e a revelação): no cone do jogador e À VISTA dele (a cabeça dela), a 24 a 64 (a
 * revelação, 32 a 48), a ≥ 24 de todos; a nota pelo lugar onde se lê: o céu atrás (ela acima da linha do olho, com nada atrás), o
 * crepúsculo, PERTO DO FOGO (o {@code NOTA_PERTO_DO_FOGO}, +1 desde a medida de 28/11/2026: a Q50 (b) do dono, a J4, 26/11/2026; de 21/11 a 26/11, a luz ≥ 8 e o fogo a impediam), a borda da luz (1
 * a 6), o chão mole. Nunca DENTRO do fogo ({@link #serve});</li>
 * <li><b>a saída</b> ({@link #saida}): para longe do jogador, fora da TELA dele e para o escuro, com caminho;</li>
 * <li><b>o contexto do jogador</b> ({@link #contexto}): o interior e a largura do corredor, o alto, o buraco fechado.</li>
 * </ul>
 */
public final class LugarDeNascer {
	/**
	 * A caixa maior: rastejando, a da V2 vai até 0,89 × 1,75, a largura máxima e a altura rastejando máxima do genoma (o integrador,
	 * 20/11/2026 ~03:45; antes, 0,99 × 1,375; a largura 0,89 desde 22/11/2026, a do vão de 1 bloco). O lugar tem de caber nela; depois de
	 * escolhida a semente, a caixa da própria criatura se confere de novo no {@code DiretorDaNoite.criar}.
	 */
	static final EntityDimensions CAIXA_MAIOR = EntityDimensions.scalable(Genoma.LARGURA_MAXIMA, Genoma.ALTURA_MAXIMA_RASTEJANDO);
	/** Perto da altura do jogador primeiro: de +8 a −8 (o metrô, o prédio, a caverna); depois o chão de cima. */
	static final int FAIXA_DA_ALTURA = 8;

	/** Um lugar achado: os pés, a nota e o porquê; {@code fogo}, perto do fogo (o bônus da Q50 b; a medida da fração). */
	public record Achado(BlockPos pos, int nota, boolean chaoMole, boolean ceuAtras, boolean coberto, String porque, boolean fogo) {
		/** O de antes da medida do fogo (o {@code TesteDoDiretor} e quem mais o cria com os 6 campos): longe do fogo. */
		public Achado(BlockPos pos, int nota, boolean chaoMole, boolean ceuAtras, boolean coberto, String porque) {
			this(pos, nota, chaoMole, ceuAtras, coberto, porque, false);
		}
	}

	private LugarDeNascer() {
	}

	/** Uma tentativa do lugar da caçada (e da espreitadora); null se a coluna não serve. */
	@Nullable
	static Achado daCacada(ServerLevel level, ServerPlayer jogador, RandomSource r) {
		return daCacada(level, jogador, r, NASCER_PERTO, NASCER_LONGE);
	}

	/** A tentativa da caçada na faixa de {@code perto} a {@code longe} (o ensino, de 24 a 32: a 7ª onda, o A-11b). */
	@Nullable
	static Achado daCacada(ServerLevel level, ServerPlayer jogador, RandomSource r, int perto, int longe) {
		double angulo = r.nextDouble() * Math.PI * 2.0;
		double d = perto + r.nextDouble() * (longe - perto);
		int x = Mth.floor(jogador.getX() + Math.cos(angulo) * d);
		int z = Mth.floor(jogador.getZ() + Math.sin(angulo) * d);
		BlockPos p = acharChao(level, x, Mth.floor(jogador.getY()), z, true);
		if (p == null || !foraDaVistaDeTodos(level, p)) {
			return null;
		}
		boolean mole = chaoMole(level, p);
		boolean coberto = !level.canSeeSky(p.above());
		int nota = (mole ? 2 : 0) + (coberto ? 1 : 0);
		return new Achado(p, nota, mole, false, coberto, String.format(Locale.ROOT, "a %.1f blocos%s%s", Math.sqrt(jogador.distanceToSqr(
				Vec3.atBottomCenterOf(p))), mole ? ", o chão mole" : "", coberto ? ", o escuro coberto" : ""), false);
	}

	/**
	 * A tentativa do lugar do ensino: a da caçada, e o chão leva até ele ({@link #chaoAte}); sem {@code comAAltura} (a volta: depois da
	 * metade da busca sem lugar), só a queda; com {@code semLinha} (depois de uma busca inteira sem lugar: o poço, a 10ª onda), sem a linha.
	 */
	@Nullable
	static Achado doEnsino(ServerLevel level, ServerPlayer jogador, RandomSource r, int perto, int longe, boolean comAAltura, boolean semLinha) {
		Achado a = daCacada(level, jogador, r, perto, longe);
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		return a != null && (semLinha || chaoAte(a.pos(), jogador.position(), comAAltura, (x, y, z) -> !level.isPositionEntityTicking(p.set(x, y, z)) ? -1
				: level.getBlockState(p).getCollisionShape(level, p).isEmpty() ? 0 : 1)) ? a : null;
	}

	/** O que a linha do chão lê de um bloco: 1 com colisão, 0 sem, -1 fora de chunk que tica (a conta pura: o JUnit a alcança). */
	@FunctionalInterface
	public interface Chao {
		int em(int x, int y, int z);
	}

	/**
	 * O CHÃO LEVA ATÉ ELE (o A-11d, a AA-1b, 22/11/2026: o ensino nasceu do outro lado de uma ravina de ~38 blocos, caiu nela indo direto
	 * para o jogador parado e ficou no fundo até o teto, sabendo onde ele estava). Na linha reta do lugar até os pés dele, coluna a coluna e
	 * só em chunk que tica, o chão de cada coluna mais perto do da anterior (até {@link ParametrosDaNoite#ENSINO_QUEDA_MAX} abaixo e, sem chão
	 * ali, até {@link ParametrosDaNoite#ENSINO_DEGRAU_DA_LINHA} acima; com 2 blocos livres): o chão que cai mais que isso recusa; a parede
	 * não recusa (a linha segue na altura de antes: ela escala ou contorna); e, com {@code comAAltura}, a linha tem de chegar à altura dele
	 * (o lugar no fundo de um buraco não serve; sem ela, o ensino nasce na rua para quem está num telhado).
	 */
	public static boolean chaoAte(BlockPos lugar, Vec3 ele, boolean comAAltura, Chao mundo) {
		double x0 = lugar.getX() + 0.5;
		double z0 = lugar.getZ() + 0.5;
		double dx = ele.x - x0;
		double dz = ele.z - z0;
		int passos = Mth.ceil(Math.sqrt(dx * dx + dz * dz));
		int y = lugar.getY();
		for (int s = 1; s <= passos; s++) {
			int x = Mth.floor(x0 + dx * s / passos);
			int z = Mth.floor(z0 + dz * s / passos);
			if (mundo.em(x, y, z) < 0) {
				return false;
			}
			// o chão mais PERTO: de y descendo até y-5 e, só sem chão ali, de y+1 a y+4; com os 2 blocos livres da altura dela (o teto do
			// cômodo não vira chão; a 10ª onda, o achado 3: antes, o mais alto, e a linha subia um andar por coluna nos prédios)
			int chao = Integer.MIN_VALUE;
			for (int d = 0; d <= ENSINO_QUEDA_MAX + ENSINO_DEGRAU_DA_LINHA && chao == Integer.MIN_VALUE; d++) {
				int h = d <= ENSINO_QUEDA_MAX ? y - d : y + d - ENSINO_QUEDA_MAX;
				if (mundo.em(x, h - 1, z) > 0 && mundo.em(x, h, z) == 0 && mundo.em(x, h + 1, z) == 0) {
					chao = h;
				}
			}
			if (chao != Integer.MIN_VALUE) {
				y = chao;
			} else if (mundo.em(x, y, z) == 0) {
				// o ar de y até 6 abaixo: o chão caiu mais de 5 (a ravina, o buraco); senão, a parede, e a linha segue na altura de antes
				return false;
			}
		}
		return !comAAltura || Math.abs(y - Mth.floor(ele.y)) <= ENSINO_QUEDA_MAX;
	}

	/**
	 * Uma tentativa do lugar da encenação (o vulto, a revelação): no cone do jogador (±45° do olhar), à vista dele, de {@code perto} a
	 * {@code longe}; null se não serve.
	 */
	@Nullable
	static Achado daEncenacao(ServerLevel level, ServerPlayer jogador, RandomSource r, int perto, int longe, boolean crepusculo) {
		return daEncenacao(level, jogador, r, perto, longe, crepusculo, CONE_DA_ENCENACAO, true);
	}

	/**
	 * A tentativa com o meio cone do sorteio {@code graus} em volta do olhar (180: em toda a volta) e, com {@code noOlhar} falso, só a
	 * linha livre (o lugar GUARDADO fora do olhar, que dispara quando ele vira para lá: a 7ª onda, o A-11a).
	 */
	@Nullable
	static Achado daEncenacao(ServerLevel level, ServerPlayer jogador, RandomSource r, int perto, int longe, boolean crepusculo,
			double graus, boolean noOlhar) {
		float yaw = jogador.getYHeadRot() + (float) ((r.nextDouble() - 0.5) * 2.0 * graus);
		double d = perto + r.nextDouble() * (longe - perto);
		int x = Mth.floor(jogador.getX() - Mth.sin(yaw * Mth.DEG_TO_RAD) * d);
		int z = Mth.floor(jogador.getZ() + Mth.cos(yaw * Mth.DEG_TO_RAD) * d);
		BlockPos p = acharChao(level, x, Mth.floor(jogador.getY()), z, false);
		if (p == null) {
			return null;
		}
		return avaliarEncenacao(level, jogador, p, perto, crepusculo, noOlhar);
	}

	/**
	 * O lugar achado serve à encenação (o {@code TesteDoDiretor.lugarDaEncenacao} o confere no GameTest)? À vista do jogador, longe do ponto de
	 * nascer e de todo jogador, nunca DENTRO do fogo (nem da tocha, da lanterna ou da chama baixa); perto do fogo, +2 (a Q50 b); a nota pelo
	 * lugar onde se lê. Null se não serve.
	 */
	@Nullable
	static Achado avaliarEncenacao(ServerLevel level, ServerPlayer jogador, BlockPos p, int perto, boolean crepusculo) {
		return avaliarEncenacao(level, jogador, p, perto, crepusculo, true);
	}

	/** A conferência com o "à vista" (no olhar e na linha livre) ou, com {@code noOlhar} falso, só com a linha livre (o lugar guardado). */
	@Nullable
	static Achado avaliarEncenacao(ServerLevel level, ServerPlayer jogador, BlockPos p, int perto, boolean crepusculo, boolean noOlhar) {
		Vec3 pes = Vec3.atBottomCenterOf(p);
		Vec3 cabeca = pes.add(0.0, 1.0, 0.0);
		Vec3 olho = jogador.getEyePosition();
		boolean ve = noOlhar ? Visao.viu(jogador, cabeca) : olho.distanceToSqr(cabeca) <= Visao.DISTANCIA_QUADRADA && level.clip(
				new ClipContext(olho, cabeca, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType() == HitResult.Type.MISS;
		if (!ve || level.getSharedSpawnPos().closerToCenterThan(pes, LONGE_DO_PONTO_DE_NASCER)) {
			return null;
		}
		double min = (double) perto * perto;
		for (ServerPlayer outro : level.players()) {
			if (!outro.isSpectator() && outro.distanceToSqr(pes) < min) {
				return null;
			}
		}
		// nunca DENTRO do fogo (a J4): o diretor passa pelo serve antes (a busca e o guardado), mas os ganchos dos GameTests (o TesteDoDiretor e
		// o TesteDaEncenacao) chamam direto, sem o serve
		if (fogoNaCaixa(level, CAIXA_MAIOR.makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5))) {
			return null;
		}
		// a Q50 (b) do dono (22/11/2026; a J4): a luz e o fogo não impedem; perto do fogo, ela se lê na luz dele (+2)
		int luz = level.getBrightness(LightLayer.BLOCK, p);
		boolean mole = chaoMole(level, p);
		boolean ceu = ceuAtras(level, jogador, cabeca);
		boolean fogo = pertoDoFogo(level, p, luz);
		boolean borda = luz >= 1 && luz <= 6;
		int nota = (ceu ? 3 : 0) + (crepusculo && ceu ? 2 : 0) + (fogo ? NOTA_PERTO_DO_FOGO : 0) + (borda ? 1 : 0) + (mole ? 1 : 0);
		StringBuilder porque = new StringBuilder(String.format(Locale.ROOT, "a %.1f blocos, à vista", Math.sqrt(jogador.distanceToSqr(pes))));
		if (ceu) {
			porque.append(crepusculo ? ", contra o céu do crepúsculo" : ", contra o céu");
		}
		if (fogo) {
			porque.append(", perto do fogo");
		}
		if (borda) {
			porque.append(", na borda da luz");
		}
		if (mole) {
			porque.append(", no chão mole");
		}
		return new Achado(p, nota, mole, ceu, !level.canSeeSky(p.above()), porque.toString(), fogo);
	}

	/** O chão na coluna (x, z): perto da altura {@code y0} primeiro (±8), depois o chão de cima; só em chunk que tica. */
	@Nullable
	static BlockPos acharChao(ServerLevel level, int x, int y0, int z, boolean luzZero) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y0, z);
		if (!level.isPositionEntityTicking(p)) {
			return null;
		}
		for (int dy = FAIXA_DA_ALTURA; dy >= -FAIXA_DA_ALTURA; dy--) {
			p.set(x, y0 + dy, z);
			if (serve(level, p, luzZero)) {
				return p.immutable();
			}
		}
		int topo = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		p.set(x, topo, z);
		return serve(level, p, luzZero) ? p.immutable() : null;
	}

	/**
	 * O lugar segura a criatura: o chão firme embaixo, a caixa livre e seca, sem fogo dentro ({@link #ehFogo}: a tag do fogo, a fogueira
	 * acesa, a tocha, a lanterna e a chama baixa) e, para a caçada, a luz de bloco 0. O fogo e a tocha não colidem: sem a conferência, a
	 * encenação perto do fogo (a Q50 b) podia sair DENTRO deles, e o fogo a atordoaria no meio da cena (a J4; a tocha, pela revisão: a lore
	 * diz "muito sensível a calor e à luz").
	 */
	static boolean serve(ServerLevel level, BlockPos p, boolean luzZero) {
		if (p.getY() <= level.getMinBuildHeight() || p.getY() >= level.getMaxBuildHeight() - 2) {
			return false;
		}
		BlockPos baixo = p.below();
		if (!level.getBlockState(baixo).isFaceSturdy(level, baixo, Direction.UP)) {
			return false;
		}
		if (luzZero && level.getBrightness(LightLayer.BLOCK, p) != 0) {
			return false;
		}
		AABB caixa = CAIXA_MAIOR.makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		return level.noCollision(caixa) && !level.containsAnyLiquid(caixa) && !fogoNaCaixa(level, caixa);
	}

	/** Um fogo ({@link #ehFogo}: a tag do fogo, a fogueira acesa, a tocha, a lanterna e a chama baixa) dentro da caixa. */
	static boolean fogoNaCaixa(ServerLevel level, AABB caixa) {
		for (BlockPos q : BlockPos.betweenClosed(Mth.floor(caixa.minX), Mth.floor(caixa.minY), Mth.floor(caixa.minZ), Mth.floor(caixa.maxX - 1.0E-7),
				Mth.floor(caixa.maxY - 1.0E-7), Mth.floor(caixa.maxZ - 1.0E-7))) {
			if (ehFogo(level.getBlockState(q))) {
				return true;
			}
		}
		return false;
	}

	/** Fora da vista e longe: a ≥ 24 de todo jogador, a ≥ 24 do ponto de nascer do mundo e fora da TELA de todos (o cone largo). */
	static boolean foraDaVistaDeTodos(ServerLevel level, BlockPos p) {
		Vec3 pes = Vec3.atBottomCenterOf(p);
		if (level.getSharedSpawnPos().closerToCenterThan(pes, LONGE_DO_PONTO_DE_NASCER)) {
			return false;
		}
		double min = (double) NASCER_PERTO * NASCER_PERTO;
		for (ServerPlayer outro : level.players()) {
			if (outro.isSpectator()) {
				continue;
			}
			if (outro.distanceToSqr(pes) < min || naTelaDe(outro, pes.add(0.0, 0.6, 0.0)) || naTelaDe(outro, pes.add(0.0, 1.2, 0.0))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O ponto está no cone da TELA ({@link ParametrosDaNoite#CONE_DA_TELA_GRAUS}: 80° para cada lado do olhar)? Conta pura (o olho, a direção
	 * do olhar normalizada, o ponto). As decisões de tirar do mundo e o nascer fora da vista usam este cone, não os 60° da {@code Visao}: o
	 * campo de visão do jogo é vertical, e a borda da tela larga passa dos 60° acima do FOV ~81 (a revisão independente, 21/11/2026).
	 */
	public static boolean naTela(Vec3 olho, Vec3 olhar, Vec3 ponto) {
		Vec3 ate = ponto.subtract(olho);
		double d = ate.length();
		if (d < 1.0E-6) {
			return true;
		}
		return ate.dot(olhar) / d >= COS_DO_CONE_DA_TELA;
	}

	/** O jogador pode ter o ponto na tela: a até 96 blocos do olho (a {@code Visao}), no cone largo e sem bloco no caminho. */
	static boolean naTelaDe(ServerPlayer jogador, Vec3 ponto) {
		Vec3 olho = jogador.getEyePosition();
		if (olho.distanceToSqr(ponto) > Visao.DISTANCIA_QUADRADA || !naTela(olho, jogador.getViewVector(1.0F), ponto)) {
			return false;
		}
		return jogador.level().clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType()
				== HitResult.Type.MISS;
	}

	/** O jogador pode ter a entidade na tela: o olho dela ou o meio do corpo (o par da {@code Visao.viu}, no cone largo). */
	static boolean naTelaDe(ServerPlayer jogador, Entity entidade) {
		return naTelaDe(jogador, entidade.getEyePosition()) || naTelaDe(jogador, entidade.position().add(0.0, entidade.getBbHeight() * 0.5, 0.0));
	}

	/** O chão mole embaixo (o que a pá cava: a terra, a areia, o cascalho, a cinza): ela sai da terra e se enterra ali. */
	static boolean chaoMole(ServerLevel level, BlockPos pes) {
		return level.getBlockState(pes.below()).is(BlockTags.MINEABLE_WITH_SHOVEL);
	}

	/**
	 * O céu atrás: ela na altura do olho ou acima, e nada na linha do olho por 32 blocos atrás dela. ⚑ O {@code ClipContext} do 1.20.1 pede a
	 * entidade (o contexto de colisão chama o {@code isDescending} dela): a nula derrubou o servidor na rodada 1 da V5 (20/11/2026).
	 */
	static boolean ceuAtras(ServerLevel level, ServerPlayer jogador, Vec3 cabeca) {
		Vec3 olho = jogador.getEyePosition();
		if (cabeca.y < olho.y - 1.0) {
			return false;
		}
		Vec3 u = cabeca.subtract(olho).normalize();
		Vec3 de = cabeca.add(u);
		Vec3 ate = cabeca.add(u.scale(32.0));
		if (!level.isPositionEntityTicking(BlockPos.containing(ate))) {
			return false;
		}
		return level.clip(new ClipContext(de, ate, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType() == HitResult.Type.MISS;
	}

	/**
	 * PERTO DO FOGO (a Q50 (b), a J4, 26/11/2026; o "+2" de antes de 21/11, o {@code 66dda177^}): um fogo a ≤ {@link ParametrosDaNoite#FOGO_PERTO}
	 * blocos (a caixa de 9 × 4 × 9 em volta dos pés: −1 a +2 na altura) cuja luz chega a eles (a luz de bloco nos pés > 0; PROPOSTA: o fogo
	 * atrás da parede não a ilumina). O fogo: a tag do fogo (o do jogo, o das almas, o verde do vulcão), a fogueira acesa e, a D8 (1), a tocha
	 * e a lanterna acesas (a chama baixa junto); a abóbora acesa não.
	 */
	public static boolean pertoDoFogo(ServerLevel level, BlockPos p) {
		return pertoDoFogo(level, p, level.getBrightness(LightLayer.BLOCK, p));
	}

	static boolean pertoDoFogo(ServerLevel level, BlockPos p, int luz) {
		if (luz <= 0) {
			return false;
		}
		for (BlockPos q : BlockPos.betweenClosed(p.offset(-FOGO_PERTO, -1, -FOGO_PERTO), p.offset(FOGO_PERTO, 2, FOGO_PERTO))) {
			if (level.isLoaded(q) && ehFogo(level.getBlockState(q))) {
				return true;
			}
		}
		return false;
	}

	/** O bloco é fogo para a encenação: a tag do fogo, a fogueira acesa, a tocha e a lanterna acesas. */
	public static boolean ehFogo(BlockState s) {
		return s.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(s) || LuzesQueApagam.chamaAcesa(s.getBlock());
	}

	// ---------------------------------------------------------------- a medida do fogo (a J4): os contadores do /dd, zerados quando o servidor
	// para (o mundo do singleplayer que fecha) ou pelo /dd criatura abrigo encenacoes zerar. A fração de verdade sai do GameTest
	// aFracaoDasEncenacoesPertoDoFogo (as tochas em anel e a regra do diretor), não daqui
	private static int encenacoes;
	private static int encenacoesNoFogo;

	/** Conta uma encenação que começou (a {@code Encenacao}), perto do fogo ou não. */
	static void contarEncenacao(boolean fogo) {
		encenacoes++;
		if (fogo) {
			encenacoesNoFogo++;
		}
	}

	/** Zera os contadores (o servidor parou; o {@code /dd criatura abrigo encenacoes zerar}). */
	public static void zerarMedida() {
		encenacoes = 0;
		encenacoesNoFogo = 0;
	}

	/** As encenações contadas desde que o servidor subiu (o mundo abriu) ou desde o último zerar (o {@code /dd criatura abrigo encenacoes}). */
	public static int encenacoes() {
		return encenacoes;
	}

	/** Quantas delas foram perto do fogo: se a fração passar de ~1 em 3, o {@link ParametrosDaNoite#NOTA_PERTO_DO_FOGO} vira 1. */
	public static int encenacoesNoFogo() {
		return encenacoesNoFogo;
	}

	/** O destino da saída: para longe do jogador, fora da vista dele e para o escuro, com caminho. Null se nenhum serve. */
	@Nullable
	static BlockPos saida(ServerLevel level, CriaturaDoVirus c, ServerPlayer jogador, RandomSource r) {
		Vec3 fora = c.position().subtract(jogador.position()).multiply(1.0, 0.0, 1.0);
		if (fora.lengthSqr() < 1.0E-6) {
			fora = new Vec3(1.0, 0.0, 0.0);
		}
		double base = Math.atan2(fora.z, fora.x);
		double longe = c.distanceTo(jogador);
		BlockPos melhor = null;
		int notaMelhor = -1;
		for (int i = 0; i < 10; i++) {
			double a = base + (r.nextDouble() - 0.5) * (Math.PI * 2.0 / 3.0);
			double d = 8.0 + r.nextDouble() * 8.0;
			int x = Mth.floor(c.getX() + Math.cos(a) * d);
			int z = Mth.floor(c.getZ() + Math.sin(a) * d);
			BlockPos p = acharChao(level, x, c.getBlockY(), z, false);
			if (p == null) {
				continue;
			}
			int nota = 0;
			if (!naTelaDe(jogador, Vec3.atBottomCenterOf(p).add(0.0, 1.0, 0.0))) {
				nota += 4;
			}
			nota += (15 - level.getBrightness(LightLayer.BLOCK, p)) / 5;
			if (jogador.distanceToSqr(Vec3.atBottomCenterOf(p)) > longe * longe) {
				nota += 1;
			}
			// a sonda sem efeito colateral (o 11º expresso): o createPath do jogo deixaria na navegação o alvo e, na da aranha, o destino do
			// último lugar sondado, que ela seguiria sem caminho (e o enterrar, sem saída, não o apaga)
			if (nota <= notaMelhor || MetasDoAbrigo.sondar(c.getNavigation(), p, 1) == null) {
				continue;
			}
			melhor = p;
			notaMelhor = nota;
		}
		return melhor;
	}

	/**
	 * O contexto do jogador para a seleção (o interior e o corredor, o alto, o buraco fechado), com o degrau da noite (o peso do crescer) e a
	 * noite do calendário dele (o filtro da silenciosa).
	 */
	static SelecaoPeloContexto.Contexto contexto(ServerLevel level, ServerPlayer jogador, int degrau, int noite) {
		BlockPos p = jogador.blockPosition();
		boolean interior = !level.canSeeSky(p.above());
		double corredor = interior ? largura(level, p) : 99.0;
		boolean noAlto = noAlto(level, jogador);
		boolean buraco = interior && corredor <= 3.0 && fechado(level, p);
		return new SelecaoPeloContexto.Contexto(interior, corredor, noAlto, buraco, degrau, noite);
	}

	/** A largura livre em volta dos pés (o menor dos dois eixos, até 8 para cada lado). */
	static double largura(ServerLevel level, BlockPos p) {
		int x = 1 + livres(level, p, Direction.EAST) + livres(level, p, Direction.WEST);
		int z = 1 + livres(level, p, Direction.SOUTH) + livres(level, p, Direction.NORTH);
		return Math.min(x, z);
	}

	static int livres(ServerLevel level, BlockPos p, Direction d) {
		int n = 0;
		BlockPos.MutableBlockPos q = p.mutable();
		for (int i = 1; i <= 8; i++) {
			q.setWithOffset(p, d.getStepX() * i, 0, d.getStepZ() * i);
			if (!level.isPositionEntityTicking(q) || !level.getBlockState(q).getCollisionShape(level, q).isEmpty()
					|| !level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()) {
				break;
			}
			n++;
		}
		return n;
	}

	/** O jogador no alto: os pés ≥ 4 blocos acima do chão em 6 das 8 colunas a 4 blocos dele (o pilar, o telhado). */
	static boolean noAlto(ServerLevel level, ServerPlayer jogador) {
		if (!jogador.onGround()) {
			return false;
		}
		int pes = jogador.getBlockY();
		int baixos = 0;
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4.0;
			int x = Mth.floor(jogador.getX() + Math.cos(a) * 4.0);
			int z = Mth.floor(jogador.getZ() + Math.sin(a) * 4.0);
			if (!level.isPositionEntityTicking(new BlockPos(x, pes, z))) {
				continue;
			}
			if (pes - level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) >= NO_ALTO) {
				baixos++;
			}
		}
		return baixos >= 6;
	}

	/** O buraco fechado: as 4 direções fechadas a ≤ 2 blocos nos pés e o teto a ≤ 3. */
	static boolean fechado(ServerLevel level, BlockPos p) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (livres(level, p, d) > 2) {
				return false;
			}
		}
		for (int i = 2; i <= 3; i++) {
			BlockPos q = p.above(i);
			if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) {
				return true;
			}
		}
		return false;
	}
}
