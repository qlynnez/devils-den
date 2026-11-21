package com.devilsden.criaturas.navegacao;

import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;

/**
 * O ENCAIXE DA NAVEGAÇÃO (o contrato da V0 com a V4, pacote 2; a família V-n): a navegação nossa, com o avaliador que enxerga o calor e a luz
 * ({@link AvaliadorDaCriatura}: a fogueira acesa fecha o caminho a 4-6 blocos, a luz de bloco ≥ 8 custa), a do chão
 * ({@link NavegacaoDoChao}) ou a da aranha quando o gene escala ({@link NavegacaoQueEscala}, {@code Genoma.escalador()}).
 * <p>
 * É chamado DUAS vezes: no construtor do {@code Mob} (o {@code createNavigation}, antes do genoma: o genoma ainda é o da semente 0) e no
 * {@code aplicarGenoma()} (com o genoma de verdade, só no servidor). Os custos dos tipos do jogo ficam na criatura (o mapa do {@code Mob}):
 * a lava, o magma e o fogo do chão, fechados (ela não pisa); o perigo do vizinho do fogo ({@code DANGER_FIRE}, o raio 1 do jogo), zero (sem
 * raio: ela anda rente à lava); a passagem da brecha ({@code BREACH}), só no planejador do roer.
 */
public final class NavegacaoDaCriatura {
	/** O custo de base da passagem da brecha (o resto vem do tempo de roer, no avaliador). */
	public static final float CUSTO_DA_PASSAGEM = 0.5F;

	/** A navegação que tem o nosso avaliador. */
	public interface ComCalor {
		AvaliadorDaCriatura avaliador();
	}

	private NavegacaoDaCriatura() {
	}

	public static PathNavigation criar(CriaturaDoVirus criatura, Level level) {
		ajustarCustos(criatura);
		PathNavigation navegacao = criar(criatura, level, criatura.genoma().escalador());
		// o boiar (o FloatGoal do pacote 1 liga o setCanFloat na navegação do construtor; o aplicarGenoma troca a navegação: religa aqui)
		navegacao.setCanFloat(true);
		return navegacao;
	}

	/** A navegação para um gene dado (o GameTest pede a de quem escala sem depender do sorteio da V2). */
	public static PathNavigation criar(Mob mob, Level level, boolean escala) {
		return escala ? new NavegacaoQueEscala(mob, level) : new NavegacaoDoChao(mob, level);
	}

	/** Os custos dos tipos de nó do jogo para ela (o mapa do {@code Mob}). */
	public static void ajustarCustos(Mob mob) {
		mob.setPathfindingMalus(BlockPathTypes.LAVA, -1.0F);
		mob.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
		mob.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
		mob.setPathfindingMalus(BlockPathTypes.BREACH, CUSTO_DA_PASSAGEM);
	}

	/** O avaliador da navegação dela, ou null (outra navegação). */
	@Nullable
	public static AvaliadorDaCriatura avaliador(Mob mob) {
		return mob.getNavigation() instanceof ComCalor n ? n.avaliador() : null;
	}

	/**
	 * O CENTRO DO ALVO das fontes de calor (a revisão independente, 21/11/2026): UM só em todas as chamadas, o jogador quando ela tem alvo, e
	 * o alvo do caminho (ou da busca) só sem ele. Antes o tique da navegação passava o alvo do caminho, e a saída de emergência e o fugir do
	 * calor passavam o jogador: com os dois a mais de 4 blocos um do outro (a busca na pista, o flanco, o recuo), o centro trocava a cada
	 * chamada e a lista se refazia ~1 vez por tique, contra as 10 do {@code FontesDeCalor.REFAZ_A_CADA}.
	 */
	@Nullable
	public static BlockPos centroDoAlvo(Mob mob, @Nullable BlockPos doCaminho) {
		return mob.getTarget() != null ? mob.getTarget().blockPosition() : doCaminho;
	}

	/** As fontes de calor perto dela (vazias se a navegação não é a nossa). */
	@Nullable
	public static FontesDeCalor fontes(Mob mob) {
		AvaliadorDaCriatura a = avaliador(mob);
		if (a != null && mob.level() instanceof ServerLevel level) {
			a.fontes().atualizar(level, mob.blockPosition(), centroDoAlvo(mob, null));
		}
		return a == null ? null : a.fontes();
	}

	/** Refaz a lista das fontes de calor, se passou o tempo (o tique da navegação: {@code alvo} é o do caminho). */
	static void atualizarFontes(Mob mob, AvaliadorDaCriatura avaliador, @Nullable BlockPos alvo) {
		if (mob.level() instanceof ServerLevel level) {
			avaliador.fontes().atualizar(level, mob.blockPosition(), centroDoAlvo(mob, alvo));
		}
	}

	/** Uma busca de caminho medida: as fontes em dia antes dela, os nós e o tempo depois. */
	@Nullable
	static Path medir(Mob mob, AvaliadorDaCriatura avaliador, Set<BlockPos> alvos, Supplier<Path> busca) {
		if (mob.level() instanceof ServerLevel level && !alvos.isEmpty()) {
			BlockPos destino = alvos.iterator().next();
			avaliador.fontes().atualizar(level, mob.blockPosition(), centroDoAlvo(mob, destino));
			// o destino longe dela e do alvo: as fogueiras do cubo dele também, sem mudar o centro nem o relógio (a 2ª onda, 21/11/2026)
			avaliador.fontes().incluirDestino(level, destino);
		}
		int antes = avaliador.buscasFeitas();
		long t0 = System.nanoTime();
		Path caminho = busca.get();
		long dt = System.nanoTime() - t0;
		if (avaliador.buscasFeitas() != antes) {
			// só a busca que rodou (o caminho de antes que ainda servia, ou ela fora do chão, não conta)
			avaliador.medida().anotar(avaliador.visitados(), dt);
		}
		return caminho;
	}
}
