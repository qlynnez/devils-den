package com.devilsden.criaturas.goals.abrigo;

import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.mixin.AlvoDaAranhaAcessor;
import com.devilsden.criaturas.mixin.EstadoDoCaminhoAcessor;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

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
		// as luzes que apagam (a J4, 26/11/2026): os blocos novos, a condição do loot, o anexo do relógio e o tirar ao quebrar
		LuzesQueApagam.iniciar();
		if (EstadoDoAbrigo.TIPO == null || Fogueiras.Etiquetas.LENHA == null || LuzesQueApagam.TIPO == null) {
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
	 * A caçada tem caminho até o lugar? O caminho de agora serve se chega e termina a ≤ 2,5 blocos dele (nenhuma busca nova); senão, uma busca
	 * (a do jogo, com o avaliador nosso) pela {@link #sondar}, que não deixa nada na navegação. O lugar é onde ela ACHA que ele está
	 * ({@link #ondeEle}); nas flechas do alto, o do atirador (ferida, ela sente de onde veio). No ar (o pulo, a queda, o sair da terra, a subida
	 * livre da que escala), na dúvida, alcança; a escaladora PRESA na parede ({@link #presaNaParede}) não conta como no ar: o alcançar se julga
	 * pelo chão debaixo dela ({@link #sondarDoChao}; o integrador, 21/11/2026 ~19:4x).
	 */
	static boolean alcanca(CriaturaDoVirus c, BlockPos lugar) {
		return alcancaPorque(c, lugar) != null;
	}

	/**
	 * Por que a caçada alcança o lugar, ou null se não alcança (o mesmo do {@link #alcanca}, com o porquê: o diagnóstico do abrigo, as quedas
	 * só no cliente de 21/11/2026, em que a criatura nunca chegou a planejar a brecha).
	 */
	@Nullable
	static String alcancaPorque(CriaturaDoVirus c, BlockPos lugar) {
		if (noAr(c)) {
			// no ar (o pulo, a queda, o sair da terra, a subida livre) o jogo não busca caminho: na dúvida, alcança (nada de roer nem cavar por
			// engano)
			return noArPorque(c);
		}
		boolean presa = presaNaParede(c);
		Path atual = c.getNavigation().getPath();
		if (atual != null && !atual.isDone() && atual.canReach() && atual.getTarget().closerThan(lugar, 2.5)) {
			return "o caminho de agora chega a ≤ 2,5 blocos (" + atual.getTarget().toShortString() + ")";
		}
		if (presa && !c.isInWaterOrBubble()) {
			// presa na parede (o beiral, o teto): a mesma busca, do chão debaixo dela (no ar, a do jogo devolve null antes de buscar)
			Path doChao = sondarDoChao(c, lugar);
			return doChao != null && doChao.canReach() ? "presa na parede, o caminho do chão debaixo dela chega (" + doChao.getNodeCount() + " nós)"
					: null;
		}
		// o createPath(BlockPos) e o createPath(Entity) do chão e da aranha buscam o mesmo bloco (GroundPathNavigation.java:74-77)
		Path caminho = sondar(c.getNavigation(), lugar, 0);
		return caminho != null && caminho.canReach() ? "o caminho chega (" + caminho.getNodeCount() + " nós)" : null;
	}

	/**
	 * NO AR: fora do chão e da água, e não presa na parede ({@link #presaNaParede}): o pulo, a queda, o sair da terra, a subida livre da que
	 * escala. O jogo não busca caminho daí (o {@code createPath} devolve null antes de buscar), e a caçada, na dúvida, alcança. A olhada do
	 * {@code RoerOAbrigo.canUse} no ar não gasta a vaga dos 20 tiques (o integrador, 21/11/2026 22:2x): ela planeja no 1º momento em que pisa.
	 */
	static boolean noAr(CriaturaDoVirus c) {
		return !c.onGround() && !c.isInWaterOrBubble() && !presaNaParede(c);
	}

	/** O porquê do "no ar" (o diagnóstico): escalando (a subida livre) ou não. */
	static String noArPorque(CriaturaDoVirus c) {
		return c.onClimbable() ? "no ar, escalando (na dúvida, alcança)" : "no ar (na dúvida, alcança)";
	}

	/**
	 * A ESCALADORA PRESA NA PAREDE (o integrador, 21/11/2026 ~19:4x; as quedas só no cliente e o {@code GameTestsV4Corrida}): o gene de
	 * escalar, a escalada de agora (a marca ESCALANDO: ela bate na parede, andando), fora do chão, e a cabeça batendo em cima (o
	 * {@code verticalCollision} do último passo: o beiral, o teto; ela não sobe mais). Debaixo do beiral de um abrigo fechado ela fica assim para
	 * sempre, e o "no ar: na dúvida, alcança" a deixava sem roer (os prédios do Devils Den têm beiral; ela cerca e rompe o abrigo). A subida
	 * livre (o pilar, a parede sem beiral) segue no ar, como antes: a que escala sobe (V4F-01), e no alto, no chão, a conta é a de sempre.
	 */
	static boolean presaNaParede(CriaturaDoVirus c) {
		return !c.onGround() && c.verticalCollision && c.genoma().escalador() && Marcas.tem(c.marcas(), Marcas.ESCALANDO);
	}

	/**
	 * A SONDA DO CHÃO DEBAIXO DELA (a escaladora presa na parede): a mesma busca do {@code createPath(lugar, 0)} da navegação dela, feita direto
	 * no {@code PathFinder}, porque fora do chão a do jogo devolve null antes de buscar (o {@code canUpdatePath}, {@code PathNavigation.java:140}).
	 * O mesmo: o alvo ajustado como o do chão ({@link #comoNoChao}), a região do seguir + 8 em volta dela, o teto de nós do seguir × 16, o
	 * avaliador dela com as fontes de calor em dia e o cubo do destino (o {@code NavegacaoDaCriatura.medir}), a busca medida. A busca começa no
	 * chão debaixo de quem está fora dele ({@code WalkNodeEvaluator.getStart}, :66-78). Nenhum campo da navegação é tocado.
	 */
	@Nullable
	static Path sondarDoChao(CriaturaDoVirus c, BlockPos lugar) {
		AvaliadorDaCriatura avaliador = NavegacaoDaCriatura.avaliador(c);
		if (!(c.level() instanceof ServerLevel level) || avaliador == null) {
			return null;
		}
		BlockPos alvo = comoNoChao(level, lugar);
		avaliador.fontes().atualizar(level, c.blockPosition(), NavegacaoDaCriatura.centroDoAlvo(c, alvo));
		avaliador.fontes().incluirDestino(level, alvo);
		float seguir = (float) c.getAttributeValue(Attributes.FOLLOW_RANGE);
		int k = (int) (seguir + 8.0F);
		BlockPos de = c.blockPosition();
		PathNavigationRegion regiao = new PathNavigationRegion(level, de.offset(-k, -k, -k), de.offset(k, k, k));
		long t0 = System.nanoTime();
		Path caminho = new PathFinder(avaliador, Mth.floor(seguir * 16.0)).findPath(regiao, c, Set.of(alvo), seguir, 0, 1.0F);
		avaliador.medida().anotar(avaliador.visitados(), System.nanoTime() - t0);
		return caminho;
	}

	/**
	 * O alvo de uma busca no chão como o {@code GroundPathNavigation.createPath(BlockPos, int)} o ajusta (:42-72): o ar desce ao chão, o sólido
	 * sobe ao 1º livre (o {@code isSolid()} deprecado é o mesmo que o jogo usa ali).
	 */
	@SuppressWarnings("deprecation")
	static BlockPos comoNoChao(Level level, BlockPos pos) {
		BlockPos p = pos;
		if (level.getBlockState(p).isAir()) {
			BlockPos b = p.below();
			while (b.getY() > level.getMinBuildHeight() && level.getBlockState(b).isAir()) {
				b = b.below();
			}
			if (b.getY() > level.getMinBuildHeight()) {
				return b.above();
			}
			while (b.getY() < level.getMaxBuildHeight() && level.getBlockState(b).isAir()) {
				b = b.above();
			}
			p = b;
		}
		if (!level.getBlockState(p).isSolid()) {
			return p;
		}
		BlockPos b = p.above();
		while (b.getY() < level.getMaxBuildHeight() && level.getBlockState(b).isSolid()) {
			b = b.above();
		}
		return b;
	}

	/**
	 * ONDE ELA ACHA QUE ELE ESTÁ (a revisão independente, 21/11/2026; a regra da caça, lista-v4p1: "a criatura só sabe o que percebe"): na
	 * CACA com o alvo percebido agora (a vista, o faro), o lugar dele; na CACA sem perceber (a memória), o último ponto conhecido; na PROCURA,
	 * a pista (o som, o diretor, o último visto). O abrigo, o cavar e a saída de emergência agem sobre este ponto, nunca sobre o
	 * {@code getTarget()}: a perda não tira o alvo (o {@code Caca.perceber} só muda a fase), e quem se trancava a até 32 blocos era achado e
	 * roído sem vista, som nem faro. Null: sem alvo, ou ela não sabe de lugar nenhum.
	 */
	@Nullable
	public static Vec3 ondeEle(CriaturaDoVirus c) {
		LivingEntity alvo = alvo(c);
		if (alvo == null) {
			return null;
		}
		if (c.fase() == Fase.CACA) {
			return c.caca().alvoVisto() ? alvo.position() : c.caca().ultimaPosicao();
		}
		return c.caca().pista();
	}

	/**
	 * A SONDA SEM EFEITO COLATERAL (21/11/2026, depois do 11º expresso): a busca do caminho até o alvo, que devolve o caminho e deixa a
	 * navegação como estava. O {@code createPath} do jogo muda a navegação mesmo sem andar: na da aranha, guarda o bloco do alvo como destino
	 * ({@code WallClimberNavigation.java:18-28}), que o tick dela segue sem caminho, por cima do bote da caça (o 6º e o 11º expressos); em
	 * todas, troca o alvo do caminho e o alcance e zera o relógio de travado ({@code PathNavigation.java:154-158}): o {@code createPath}
	 * seguinte devolvia o caminho VELHO a quem pedia o alvo (:144), e o {@code recomputePath} de um bloco mudado perto do caminho refazia o
	 * caminho de agora até o alvo da sonda, o lugar de verdade do jogador. A sonda guarda tudo isso antes da busca e repõe depois.
	 */
	@Nullable
	public static Path sondar(PathNavigation navegacao, LivingEntity alvo) {
		return sondar(navegacao, () -> navegacao.createPath(alvo, 0));
	}

	/**
	 * A sonda até um bloco, com o alcance dado (o {@code createPath(BlockPos, int)} do jogo, sem deixar nada na navegação). A V5 a usa na
	 * saída da encenação ({@code LugarDeNascer.saida}: até 10 lugares sondados antes de escolher um).
	 */
	@Nullable
	public static Path sondar(PathNavigation navegacao, BlockPos alvo, int alcance) {
		return sondar(navegacao, () -> navegacao.createPath(alvo, alcance));
	}

	@Nullable
	private static Path sondar(PathNavigation navegacao, Supplier<Path> busca) {
		EstadoDoCaminhoAcessor estado = (EstadoDoCaminhoAcessor) navegacao;
		BlockPos alvoAntes = navegacao.getTargetPos();
		int alcanceAntes = estado.devilsden$getReachRange();
		Vec3i noAntes = estado.devilsden$getTimeoutCachedNode();
		long relogioAntes = estado.devilsden$getTimeoutTimer();
		double limiteAntes = estado.devilsden$getTimeoutLimit();
		boolean travadaAntes = estado.devilsden$getIsStuck();
		AlvoDaAranhaAcessor aranha = navegacao instanceof WallClimberNavigation w ? (AlvoDaAranhaAcessor) w : null;
		BlockPos destinoAntes = aranha != null ? aranha.devilsden$getPathToPosition() : null;
		try {
			return busca.get();
		} finally {
			estado.devilsden$setTargetPos(alvoAntes);
			estado.devilsden$setReachRange(alcanceAntes);
			estado.devilsden$setTimeoutCachedNode(noAntes);
			estado.devilsden$setTimeoutTimer(relogioAntes);
			estado.devilsden$setTimeoutLimit(limiteAntes);
			estado.devilsden$setIsStuck(travadaAntes);
			if (aranha != null) {
				aranha.devilsden$setPathToPosition(destinoAntes);
			}
		}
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
