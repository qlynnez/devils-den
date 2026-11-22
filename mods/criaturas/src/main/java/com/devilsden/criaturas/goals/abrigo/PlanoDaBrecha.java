package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * O PLANO DA BRECHA (a V4, pacote 2; o plano da Alpha, 2.1 "A noite como jogo" 3): quando a caçada não tem caminho até o alvo, onde abrir. Um
 * 2º caminho, só dela, com o avaliador no MODO BRECHA ({@link AvaliadorDaCriatura}): o que o JOGADOR pôs e ela pode abrir vira passagem, com
 * o custo do tempo de roer (ela anda ~22 blocos para não roer um pedregulho: prefere a porta aberta, o vidro, a parede mais fina). A 1ª
 * passagem do caminho é a brecha: as células da coluna do corpo dela ali (de baixo para cima) e o lugar de onde ela rói (o nó antes).
 * <p>
 * O caminho que não chega (o pilar, o buraco tampado) também serve: o nó mais perto do alvo é a base do pilar, ou o tampão. Sem passagem
 * nenhuma, não há plano (o cavar e a saída de emergência cuidam).
 */
public final class PlanoDaBrecha {
	/** Uma brecha: onde ficar, as células a abrir (de baixo para cima), se o caminho da brecha chega ao alvo, e o alvo. */
	public record Plano(BlockPos ondeFicar, List<BlockPos> celulas, boolean chega, BlockPos alvo) {
	}

	/**
	 * A PROFUNDIDADE da busca da brecha: o dobro do teto de nós da navegação (o seguir × 16 × 2 = 1.536 nós; a 8ª onda da revisão, 22/11/2026,
	 * o item 1). A caçada a leva para trás da parede mais perto dele, e dali o caminho até a porta posta dá a volta no prédio: a busca anda
	 * por toda a elipse em volta dos dois (a soma das distâncias até o custo do desvio), ~1.000 nós no vão de 9 × 9 com a porta do outro lado.
	 * Com o teto do jogo (768), ela acabava antes (a rodada no cliente de 22/11/2026 07:20: "767 visitados", o plano nulo também sem as
	 * fogueiras), o sem plano armava o cavar, e ela cavava para dentro do prédio de porta posta. Só a busca da brecha (no máximo uma a cada
	 * 20 tiques, mais a sem o calor); a navegação segue com o teto do jogo. Um prédio maior com a porta do outro lado ainda passa do teto
	 * (o cavar cobre o caso). O mesmo dobro vale para o ANDADO: o {@code PathFinder} do jogo só põe na fila o nó com o caminho andado abaixo do
	 * alcance da busca (o seguir, 48: {@code PathFinder.java:89-91}), e o andado de cada nó é o do ÚLTIMO pai que o olhou, não o do melhor (o
	 * {@code walkedDistance} se reescreve antes do teste do custo): na busca que dá a volta no prédio, ele incha. Com ela atrás da parede do
	 * fundo, a 3 dele, a porta (BREACH, aberta) nunca entrava na fila: o nó da frente dela saía da fila com o custo 24,4 e o andado inchado
	 * acima de 47 (a sonda {@code aPortaPostaEAchadaDeCadaLado}, 22/11/2026 08:25: "(4, 0, 11) BREACH, fechado false, g 0.0"; dos outros 5
	 * lados o plano saía). O alcance da busca da brecha é o seguir × a profundidade (96), e a região dela, esse alcance + 8.
	 */
	static final float PROFUNDIDADE = 2.0F;

	private PlanoDaBrecha() {
	}

	/**
	 * O plano da brecha até onde ela acha que ele está ({@code ponto}: o {@link MetasDoAbrigo#ondeEle}), ou null (nenhuma passagem pelo que o
	 * jogador pôs). Só no servidor.
	 */
	@Nullable
	public static Plano planejar(CriaturaDoVirus c, Vec3 ponto, EstadoDoAbrigo estado) {
		if (!(c.level() instanceof ServerLevel level)) {
			return null;
		}
		AvaliadorDaCriatura avaliador = estado.avaliadorDaBrecha();
		long agora = level.getGameTime();
		avaliador.definirEvitada(p -> estado.evitado(p, agora));
		// o pilar debaixo de onde ela acha que ele está afunda mesmo com a luz presa na base (a decisão do integrador, 21/11/2026)
		avaliador.definirAbertura((lv, pos, s) -> TempoDeRoer.segundosParaAbrir(lv, pos, s, RoerOAbrigo.doPilar(lv, pos, ponto)));
		BlockPos onde = BlockPos.containing(ponto);
		avaliador.fontes().atualizar(level, c.blockPosition(), onde);
		// a fogueira perto de onde ele está, mesmo fora dos cubos (a 7ª onda, o item 4)
		avaliador.fontes().incluirDestino(level, onde);
		BlockPos alvoPos = chao(level, onde);
		float seguir = (float) c.getAttributeValue(Attributes.FOLLOW_RANGE) * PROFUNDIDADE;
		int k = (int) seguir + 8;
		BlockPos de = c.blockPosition();
		PathNavigationRegion regiao = new PathNavigationRegion(level, de.offset(-k, -k, -k), de.offset(k, k, k));
		long t0 = System.nanoTime();
		Path caminho = estado.planejador(c).findPath(regiao, c, Set.of(alvoPos), seguir, 1, PROFUNDIDADE);
		avaliador.medida().anotar(avaliador.visitados(), System.nanoTime() - t0);
		estado.motivo = caminho == null ? "o caminho da brecha nulo" : String.format(java.util.Locale.ROOT,
				"o caminho da brecha sem passagem (%d nós, chega %b, o fim em %s, %d visitados)", caminho.getNodeCount(), caminho.canReach(),
				caminho.getEndNode() == null ? "-" : caminho.getEndNode().asBlockPos().toShortString(), avaliador.visitados());
		if (caminho != null) {
			int largura = Mth.floor(c.getBbWidth() + 1.0F);
			int altura = Mth.floor(c.getBbHeight() + 1.0F);
			for (int i = 1; i < caminho.getNodeCount(); i++) {
				Node n = caminho.getNode(i);
				if (n.type != BlockPathTypes.BREACH && n.type != BlockPathTypes.TRAPDOOR) {
					continue;
				}
				List<BlockPos> celulas = celulas(level, n, largura, altura, ponto);
				if (!celulas.isEmpty()) {
					estado.motivo = "";
					return new Plano(caminho.getNode(i - 1).asBlockPos(), celulas, caminho.canReach(), alvoPos);
				}
			}
		}
		return planoDoTampao(level, c, ponto, estado);
	}

	/**
	 * O buraco tampado: onde ela acha que ele está fica embaixo dela (a ≤ 8 blocos na horizontal), e o 1º bloco acima da cabeça dele (até 6
	 * acima) é posto e ela pode abrir: o tampão. Ela rói de cima dele. O caminho não acha o tampão porque sobe nele como num degrau (o tampão é
	 * chão para ela).
	 */
	@Nullable
	static Plano planoDoTampao(ServerLevel level, CriaturaDoVirus c, Vec3 ponto, EstadoDoAbrigo estado) {
		if (MetasDoAbrigo.presaNaParede(c)) {
			// presa na parede (o beiral), a altura dela não é o "acima dele": o tampão a deixava pendurada a noite toda, sem cavar nem sair (a
			// 7ª onda da revisão, 22/11/2026, o item 2); sem plano, o cavar arma
			return null;
		}
		BlockPos t = BlockPos.containing(ponto);
		double dx = c.getX() - ponto.x;
		double dz = c.getZ() - ponto.z;
		if (c.getY() < t.getY() + 1.5 || dx * dx + dz * dz > 64.0) {
			return null;
		}
		for (int dy = 2; dy <= 6; dy++) {
			BlockPos p = t.above(dy);
			BlockState s = level.getBlockState(p);
			if (s.getCollisionShape(level, p).isEmpty() && !TempoDeRoer.portaDeMadeira(s)) {
				continue;
			}
			if (TempoDeRoer.tipo(level, p, s) == null) {
				return null;
			}
			estado.motivo = "";
			return new Plano(p.above(), List.of(p), false, t);
		}
		return null;
	}

	/**
	 * As células do corpo dela no nó que ela pode abrir, de baixo para cima: o corpo ocupa {@code largura} × {@code largura} colunas a partir do
	 * nó, para +x e +z (o molde do {@code WalkNodeEvaluator.getBlockPathTypes}), com a {@code largura} contada pela caixa
	 * ({@code Mth.floor(getBbWidth() + 1)}). A caixa fica sempre abaixo de 1 bloco (o teto {@code Genoma.LARGURA_MAXIMA}: 0,89 desde
	 * 22/11/2026, 0,99 desde 20/11/2026), e TODA criatura abre a brecha de 1 coluna (a decisão do integrador, 22/11/2026 ~06:00: vale o código;
	 * o "2 de largura da criatura larga" era texto de antes do teto, com a largura do genoma até 1,26).
	 */
	static List<BlockPos> celulas(ServerLevel level, Node n, int largura, int altura, Vec3 ponto) {
		List<BlockPos> celulas = new ArrayList<>(largura * largura * altura);
		for (int dy = 0; dy < altura; dy++) {
			for (int dx = 0; dx < largura; dx++) {
				for (int dz = 0; dz < largura; dz++) {
					BlockPos p = new BlockPos(n.x + dx, n.y + dy, n.z + dz);
					if (TempoDeRoer.tipo(level, p, level.getBlockState(p), RoerOAbrigo.doPilar(level, p, ponto)) != null) {
						celulas.add(p);
					}
				}
			}
		}
		return celulas;
	}

	/**
	 * O plano com as FOGUEIRAS APAGADAS (a 7ª onda da revisão, 22/11/2026, o item 3: o "sem plano" passageiro pela CAUSA, não pela distância
	 * da fogueira): a mesma busca do {@link #planejar} com o calor desligado no avaliador da brecha (as fogueiras da busca vazias e a luz que
	 * elas explicam, pela emissão de cada uma, sem custo: a 8ª onda, o item 6); o motivo de antes volta. Devolve "" se o plano sai assim (o
	 * nulo de agora é das fogueiras acesas), ou o motivo dessa busca. Só o {@code RoerOAbrigo} chama, com o plano nulo e alguma fogueira na lista: no máximo uma busca a mais a cada 20 tiques.
	 */
	static String motivoSemCalor(CriaturaDoVirus c, Vec3 ponto, EstadoDoAbrigo estado) {
		String motivo = estado.motivo;
		AvaliadorDaCriatura avaliador = estado.avaliadorDaBrecha();
		avaliador.definirSemCalor(true);
		try {
			return planejar(c, ponto, estado) != null ? "" : estado.motivo;
		} finally {
			avaliador.definirSemCalor(false);
			estado.motivo = motivo;
		}
	}

	/** O lugar do alvo no chão (o molde do {@code GroundPathNavigation.createPath}: o alvo no ar desce até o chão, no máximo 8 blocos). */
	static BlockPos chao(ServerLevel level, BlockPos alvo) {
		BlockPos p = alvo;
		for (int i = 0; i < 8 && p.getY() > level.getMinBuildHeight() && level.getBlockState(p.below()).isAir(); i++) {
			p = p.below();
		}
		return p;
	}
}
