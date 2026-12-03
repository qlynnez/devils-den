package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;

/**
 * AS METAS DA CAÇA (o encaixe da V0 com a V4, pacote 1; a família V-e; a {@code lista-v4p1.md}): a investida (a caça de perto: o facho, o
 * flanco, o aviso, o bote, o golpe), a busca pelo som, rondar fora da vista e a fuga do fogo, cada uma numa fase da máquina; a percepção, a
 * memória e as decisões moram no {@link Caca} (um por criatura).
 * <p>
 * ⚑ Isto roda DENTRO do construtor do {@code Mob} ({@code Mob.java:131-133}), ANTES dos campos da criatura e do genoma: as metas só leem a
 * criatura no {@code canUse}/{@code tick}, e pedem a navegação sempre pelo {@code getNavigation()} (o {@code aplicarGenoma()} troca o campo).
 * <p>
 * AS PRIORIDADES (o integrador, 20/11/2026 ~02:45): o abrigo (o pacote 2) usa 1 e 2 (a saída de emergência, o fugir do calor; o roer, a
 * porta, o arranhar), para interromper a caçada parada na parede; a caça usa ≥ 3: o boiar na água (só o pulo) em 3, e as metas da caça em 4
 * (as quatro são de fases diferentes, nunca disputam). O alvo é escrito pela percepção do {@link Caca}: nenhuma meta no {@code targetSelector}.
 * <p>
 * O SUSTO (a J3, 26/11/2026): a {@link MetaDoSusto} na prioridade 3, acima da investida (4) e abaixo do abrigo (1 e 2), na mesma do boiar (que
 * só usa o pulo, a flag JUMP: as duas nunca disputam). No escuro, ela toma o lugar do aviso, do bote e do golpe da investida.
 * <p>
 * A PRESA (o Topo do Nether, etapa 4, 02/12/2026): a {@link MetaDaPresa} na prioridade 3 ({@link #PRIORIDADE_PRESA}), com o MOVE e o LOOK:
 * tira o rondar e a busca (4). Ela e o susto nunca rodam juntos: a presa exige nenhum jogador percebido e o susto, o jogador; e a presa larga
 * sozinha no tique em que o jogador é percebido (o {@code WrappedGoal.canBeReplacedBy} só troca por prioridade ESTRITAMENTE menor).
 */
public final class MetasDaCaca {
	public static final int PRIORIDADE_BOIAR = 3;
	/** O susto que mata no escuro (a J3): acima da investida, abaixo do abrigo. */
	public static final int PRIORIDADE_SUSTO = 3;
	public static final int PRIORIDADE_CACA = 4;
	/** A caça à presa (a etapa 4 do topo do Nether): acima do rondar e da busca, na mesma do susto (os dois nunca juntos). */
	public static final int PRIORIDADE_PRESA = 3;

	private MetasDaCaca() {
	}

	/** As metas (o {@code goalSelector}) e os alvos (o {@code targetSelector}) da caça. */
	public static void registrar(CriaturaDoVirus criatura, GoalSelector metas, GoalSelector alvos) {
		metas.addGoal(PRIORIDADE_BOIAR, new FloatGoal(criatura));
		metas.addGoal(PRIORIDADE_SUSTO, new MetaDoSusto(criatura));
		metas.addGoal(PRIORIDADE_PRESA, new MetaDaPresa(criatura));
		metas.addGoal(PRIORIDADE_CACA, new MetaDaFuga(criatura));
		metas.addGoal(PRIORIDADE_CACA, new MetaDaInvestida(criatura));
		metas.addGoal(PRIORIDADE_CACA, new MetaDaBusca(criatura));
		metas.addGoal(PRIORIDADE_CACA, new MetaDeRondar(criatura));
	}
}
