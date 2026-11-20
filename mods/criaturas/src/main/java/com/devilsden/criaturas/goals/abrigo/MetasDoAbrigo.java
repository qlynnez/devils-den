package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

/**
 * O ENCAIXE DAS METAS DO ABRIGO (o contrato da V0 com a V4, pacote 2; a família V-f): o roer pela dureza (a marca do posto), as portas e o
 * vidro por noite, a fogueira, as trapaças (o pilar, o buraco, o túnel de 1 de altura, as flechas do alto) e a saída de emergência. Como
 * funciona: o doc 21 (a seção da V4, pacote 2) e a lista {@code docs/design/estudos/alpha-jogavel/lista-v4-abrigo.md}.
 * <p>
 * O {@code CriaturaDoVirus.registerGoals()} chama o {@link #registrar} uma vez, DENTRO do construtor do {@code Mob}, depois do
 * {@code MetasDaCaca.registrar}: as metas daqui não leem o genoma nem a máquina no construtor, e pedem sempre o {@code getNavigation()} (o
 * {@code aplicarGenoma} troca o campo). As prioridades (as combinadas com o pacote 1, 20/11/2026): 1 fugir do calor e a saída de emergência, 2 o
 * roer e as trapaças; o boiar do pacote 1 na 3 e as metas da caça na 4. O enterrar é da entidade ({@code enterrarEVoltar}, a fase SUMIDA).
 */
public final class MetasDoAbrigo {
	public static final int PRIORIDADE_DO_CALOR = 1;
	public static final int PRIORIDADE_DO_ROER = 2;

	private MetasDoAbrigo() {
	}

	/** As metas do abrigo (o {@code goalSelector}). */
	public static void registrar(CriaturaDoVirus criatura, GoalSelector metas) {
		EstadoDoAbrigo estado = estado(criatura);
		metas.addGoal(PRIORIDADE_DO_CALOR, new FugirDoCalor(criatura, estado));
		metas.addGoal(PRIORIDADE_DO_CALOR, new SaidaDeEmergencia(criatura, estado));
		metas.addGoal(PRIORIDADE_DO_ROER, new RoerOAbrigo(criatura, estado));
		metas.addGoal(PRIORIDADE_DO_ROER, new TrapacasDoAbrigo(criatura, estado));
	}

	/**
	 * O que o abrigo registra no {@code onInitialize} do mod: o anexo da marca do posto (antes do 1º chunk lido do disco) e o apagar ao
	 * quebrar; o anexo do estado; e, só com o mod de teste (o devilsden_dev, que nunca vai ao pack), o {@code /dd criatura abrigo}.
	 */
	public static void iniciar() {
		MarcaDoPosto.iniciar();
		if (EstadoDoAbrigo.TIPO == null || Fogueiras.Etiquetas.LENHA == null) {
			throw new IllegalStateException("o abrigo não carregou");
		}
		if (FabricLoader.getInstance().isModLoaded("devilsden_dev")) {
			CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosDoAbrigo.registrar(dispatcher, registryAccess));
		}
	}

	/** O estado do abrigo da criatura (criado na 1ª vez). */
	public static EstadoDoAbrigo estado(CriaturaDoVirus criatura) {
		return criatura.getAttachedOrCreate(EstadoDoAbrigo.TIPO, EstadoDoAbrigo::new);
	}

	/**
	 * Ela está caçando ou procurando (o abrigo só age na caçada), e livre (o diretor não a está encenando: o vulto e a revelação param as metas
	 * da caça e as do abrigo, {@code Caca.livre()})?
	 */
	static boolean cacando(CriaturaDoVirus c) {
		Fase f = c.fase();
		return (f == Fase.CACA || f == Fase.PROCURA) && c.caca().livre();
	}

	/**
	 * A caçada tem caminho até o alvo? O caminho de agora serve se chega e termina a ≤ 2,5 blocos dele (nenhuma busca nova); senão, uma busca
	 * (a do jogo, com o avaliador nosso).
	 */
	static boolean alcanca(CriaturaDoVirus c, LivingEntity alvo) {
		if (!c.onGround() && !c.isInWaterOrBubble()) {
			// no ar (o pulo, a queda, o sair da terra) o jogo não busca caminho: na dúvida, alcança (nada de roer nem cavar por engano)
			return true;
		}
		Path atual = c.getNavigation().getPath();
		if (atual != null && !atual.isDone() && atual.canReach() && atual.getTarget().closerThan(alvo.blockPosition(), 2.5)) {
			return true;
		}
		Path caminho = c.getNavigation().createPath(alvo, 0);
		return caminho != null && caminho.canReach();
	}

	/** O alvo vivo dela (o jogador no criativo ou espectador não conta), ou null. */
	@Nullable
	static LivingEntity alvo(CriaturaDoVirus c) {
		LivingEntity alvo = c.getTarget();
		if (alvo == null || !alvo.isAlive() || alvo.isRemoved() || alvo.level() != c.level()) {
			return null;
		}
		if (alvo instanceof Player jogador && (jogador.isCreative() || jogador.isSpectator())) {
			return null;
		}
		return alvo;
	}
}
