package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.som.QuebraCalada;
import com.devilsden.criaturas.som.SonsDaCriatura;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * O ROER (a V4, pacote 2; a família V-f; o plano da Alpha, 2.1 "A noite como jogo" 3 e 9; a lista, D e E): quando a caçada não tem caminho
 * até onde ela ACHA que o alvo está ({@link MetasDoAbrigo#ondeEle}: o que ela percebe, o último ponto, a pista; nunca o lugar de verdade sem
 * sentido nenhum), ela vai à brecha que o {@link PlanoDaBrecha} achou e abre, um bloco por vez, só o que o JOGADOR pôs:
 * <ul>
 * <li><b>a N1</b> (o dono: a 1ª noite ensina): nada sai nem abre; ela arranha (o som do material) e bate na porta, uma vez a cada 1 a 1,5 s,
 * e troca de lugar a cada 15 a 30 s;</li>
 * <li><b>da N2</b>: a porta de madeira posta abre em 6 a 10 s (as batidas, depois o rangido) e fica aberta; o vidro posto quebra em 1 a 2 s;
 * o resto pela dureza ({@link TempoDeRoer}), com a rachadura (o {@code destroyBlockProgress}, visível dos dois lados) e o estalo molhado a 16
 * blocos a cada 1 s desde o 1º segundo; na noite pesada, 30% mais rápido;</li>
 * <li><b>a luz na brecha</b> (reescrita na revisão independente, 21/11/2026; o pedido V4: "a luz na mão ou o fogo NA BRECHA") a faz largar a
 * parede em só três casos: o fogo ou a fogueira acesa no cubo 3 × 3 × 3 em volta da célula; o alvo a ≤ 3 blocos dela com luz na mão; a luz
 * que APARECEU no cubo depois da 1ª rachadura (ou batida) do plano, a reação do jogador. O lugar fica evitado por 45 s, e o próximo plano vai
 * a outra parede. A luz PARADA (a que já estava lá: a tocha de dentro, as do kit) não para o roer; só a célula que a segura não se rói
 * ({@link TempoDeRoer#seguraLuz});</li>
 * <li><b>o pilar</b>: roída a base da coluna posta em que o alvo está, a coluna afunda um bloco (as marcas descem junto), e ela rói a base de
 * novo. A luz presa na coluna DESCE junto (a decisão do integrador, 21/11/2026: sem zona segura eterna, e ela nunca apaga nada): a tocha
 * de parede fica na mesma face, uma altura abaixo, e a luz em pé fica em cima do bloco novo do topo; sem lugar novo, ela fica no lugar de
 * antes, sem cair como item ({@link #afundarColuna}). A luz presa na BASE não impede o roer ({@link #doPilar}): ela fica no mesmo lugar,
 * presa no bloco que desce para a altura da base (sem apoio ali, desce junto).</li>
 * </ul>
 * Cada batida (a porta, o arranhar e o bater da N1) manda o evento BATER (107) e cada estalo do roer o ROER (106), que a V3 anima (o
 * contrato do {@code EventosDaCriatura}; 22/11/2026: antes só o {@code swing}, que o nosso modelo não mostra); o som segue pelo
 * {@link SonsDoAbrigo}.
 * <p>
 * A prioridade 2 (a combinada): interrompe a caçada parada na parede (as metas da caça usam 3 em diante). Ela OLHA (o {@link #canUse}) a cada
 * 20 tiques quando sabe do alvo e de um ponto e pisa no chão (ou está presa na parede); a olhada sem um deles, ou no ar (o pulo, a queda, a
 * subida livre), não gasta a vaga (21/11/2026: no 1º tique o ponto ainda não existe; e ela planeja no 1º momento em que pisa). A escaladora
 * presa na parede (o beiral) julga o alcançar pelo chão debaixo dela ({@code MetasDoAbrigo.presaNaParede}).
 */
public class RoerOAbrigo extends Goal {
	/** A distância máxima ao alvo para ela tentar a brecha (o alcance do abrigo). */
	public static final double ALCANCE = 32.0;
	/** Quanto tempo o lugar fica evitado depois da luz na brecha. */
	public static final int EVITAR_PELA_LUZ = 45 * 20;
	/** Quanto tempo o lugar fica evitado depois da troca de lugar da N1. */
	public static final int EVITAR_NA_N1 = 30 * 20;
	/** A luz na mão que conta (a da tocha é 14). */
	public static final int LUZ_NA_MAO = 8;
	/** O alvo a até 3 blocos da brecha, com a luz na mão. */
	public static final double PERTO_DA_BRECHA = 3.0;
	/** Onde ela acha que ele está andou mais que isto desde o plano (a pista nova, ele andou à vista): o plano velho larga. */
	public static final double MUDOU_DE_LUGAR = 8.0;

	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	@Nullable
	private PlanoDaBrecha.Plano plano;
	/** Onde ela achava que ele estava quando fez o plano. */
	@Nullable
	private Vec3 pontoDoPlano;
	/** As luzes no cubo das células do plano quando ela começou a abrir (a 1ª rachadura, a 1ª batida); null: ainda não começou. */
	@Nullable
	private Set<BlockPos> luzesNoComeco;
	private int indice;
	@Nullable
	private BlockPos celula;
	private int progresso;
	private int total;
	private int proximaBatida;
	private int semChegar;
	private int noLugar;
	private int trocaDaN1;
	private int rachadura = -1;
	private long proximoPlano;

	public RoerOAbrigo(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		// O DIAGNÓSTICO (21/11/2026, as quedas só no cliente: a criatura nunca planejou a brecha, e nenhuma linha dela saiu no log): cada saída
		// deixa o porquê no estado.motivo, que os GameTests mostram na falha; a do "no ar" e a de sem alvo ou sem ponto também vão ao log (a
		// cada 10 s por criatura, no máximo). A da caçada que alcança fica só no motivo: é o jogo de sempre, e o log não se enche.
		if (!MetasDoAbrigo.cacando(this.c)) {
			this.estado.motivo = "não caça (a fase " + this.c.fase() + ", livre " + this.c.caca().livre() + ")";
			return false;
		}
		if (PonteDaEntidade.enterrando(this.c)) {
			this.estado.motivo = "se enterrando (a fase " + this.c.fase() + ")";
			return false;
		}
		long agora = this.c.level().getGameTime();
		if (agora < this.proximoPlano) {
			return false;
		}
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		Vec3 ponto = MetasDoAbrigo.ondeEle(this.c);
		if (alvo == null || ponto == null) {
			// sem alvo ou sem ponto, a olhada NÃO gasta a vaga dos 20 tiques (o integrador, 21/11/2026 ~19:4x): no 1º tique dela a olhada vem
			// dentro do super.tick() da entidade, antes do caca().tique() que percebe, e o ponto ainda não existe; a próxima é no tique seguinte
			// das metas (a conta é barata: nenhuma busca)
			this.estado.motivo = alvo == null ? "sem alvo (o getTarget " + (this.c.getTarget() == null ? "nulo" : "fora: " + this.c.getTarget().getName().getString()) + ")"
					: "sem ponto (a fase " + this.c.fase() + ", visto " + this.c.caca().alvoVisto() + ")";
			this.diagnostico(agora, ponto != null ? ponto : this.c.position(), this.estado.motivo);
			return false;
		}
		if (MetasDoAbrigo.noAr(this.c)) {
			// no ar (o pulo, a queda, o sair da terra, a subida livre), a olhada também NÃO gasta a vaga (o integrador, 21/11/2026 22:2x): na
			// dúvida, alcança, e a próxima vem no tique seguinte das metas; ela planeja no 1º momento em que pisa (o telhado, a base). Antes, na
			// parede sem beiral, as olhadas a pegavam fora do chão a cada volta (sobe, chega ao alto, cai) e o plano vinha no tique ~120. Sem
			// busca: a conta é barata. A subida livre segue subindo (V4F-01)
			this.estado.motivo = "a caçada alcança: " + MetasDoAbrigo.noArPorque(this.c);
			this.diagnostico(agora, ponto, this.estado.motivo);
			return false;
		}
		this.proximoPlano = agora + 20;
		if (this.c.distanceToSqr(ponto) > ALCANCE * ALCANCE) {
			this.estado.motivo = String.format(Locale.ROOT, "longe: %.1f blocos de onde acha que ele está", Math.sqrt(this.c.distanceToSqr(ponto)));
			return false;
		}
		if (FugirDoCalor.calorAqui(this.c) != null) {
			this.estado.motivo = "no raio de uma fogueira acesa";
			this.diagnostico(agora, ponto, this.estado.motivo);
			return false;
		}
		String alcanca = MetasDoAbrigo.alcancaPorque(this.c, BlockPos.containing(ponto));
		if (alcanca != null) {
			this.estado.motivo = "a caçada alcança: " + alcanca;
			if (!this.c.onGround()) {
				this.diagnostico(agora, ponto, this.estado.motivo);
			}
			return false;
		}
		this.plano = PlanoDaBrecha.planejar(this.c, ponto, this.estado);
		this.pontoDoPlano = ponto;
		if (this.plano == null) {
			// o "sem plano" PELO CALOR é PASSAGEIRO (o calor fecha o caminho da brecha só enquanto queima; a brecha posta segue lá) e não arma o
			// cavar: a regra escrita do TrapacasDoAbrigo (o buraco e o túnel só sem caminho e SEM brecha posta para roer). O 22º expresso
			// (22/11/2026): a fogueira apagava, o cavar olhava antes do plano seguinte, e ela saía dentro do cômodo de terra posta. Decidido pela
			// CAUSA (a 7ª onda da revisão, o item 3): com alguma fogueira acesa na lista, a mesma busca com o calor desligado; se o plano sai, foi
			// o calor. Antes, pela distância (a fogueira a ≤ o raio + 2 dela ou do ponto): a que fecha a única porta longe dos dois armava o
			// cavar com a brecha posta lá, e a perto que não fecha nada segurava o cavar sem brecha nenhuma
			String semCalor = this.estado.avaliadorDaBrecha().fontes().fogueiras().isEmpty() ? null
					: PlanoDaBrecha.motivoSemCalor(this.c, ponto, this.estado);
			if (semCalor != null && semCalor.isEmpty()) {
				this.estado.motivo = this.estado.motivo + " (pelo calor: sem as fogueiras o plano sai; passageiro, o cavar não arma)";
				// o veredito mais novo achou a brecha posta: desfaz o "sem brecha" de outra causa de antes, como o plano achado (a 8ª onda da
				// revisão, 22/11/2026, o item 7: antes, o cavar armado nos 40 tiques anteriores ainda cavava para dentro com a brecha lá)
				this.estado.semPlanoEm = EstadoDoAbrigo.NUNCA;
			} else {
				if (semCalor != null) {
					this.estado.motivo = this.estado.motivo + " (sem as fogueiras também: " + semCalor + ")";
				}
				this.estado.semPlanoEm = agora;
			}
			this.diagnostico(agora, ponto, this.estado.motivo);
			return false;
		}
		this.estado.semPlanoEm = EstadoDoAbrigo.NUNCA;
		DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[abrigo] plano: ficar em %s, %d células (a 1ª %s %s), chega %b; a criatura %x",
				this.plano.ondeFicar().toShortString(), this.plano.celulas().size(), this.plano.celulas().get(0).toShortString(),
				TempoDeRoer.tipo((ServerLevel) this.c.level(), this.plano.celulas().get(0), this.c.level().getBlockState(this.plano.celulas().get(0)),
						doPilar((ServerLevel) this.c.level(), this.plano.celulas().get(0), ponto)),
				this.plano.chega(), this.c.getSemente()));
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		if (this.plano == null || !MetasDoAbrigo.cacando(this.c) || MetasDoAbrigo.alvo(this.c) == null || PonteDaEntidade.enterrando(this.c)) {
			return false;
		}
		Vec3 ponto = MetasDoAbrigo.ondeEle(this.c);
		return ponto != null && (this.pontoDoPlano == null || ponto.distanceToSqr(this.pontoDoPlano) <= MUDOU_DE_LUGAR * MUDOU_DE_LUGAR);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.estado.roendo = true;
		this.indice = 0;
		this.celula = null;
		this.semChegar = 0;
		this.noLugar = 0;
		this.luzesNoComeco = null;
		this.trocaDaN1 = (15 + this.c.getRandom().nextInt(16)) * 20;
		if (this.plano != null) {
			this.andarAte(this.plano.ondeFicar());
		}
	}

	@Override
	public void stop() {
		this.estado.roendo = false;
		this.limparRachadura();
		this.plano = null;
		this.pontoDoPlano = null;
		this.luzesNoComeco = null;
		this.celula = null;
		this.c.getNavigation().stop();
	}

	@Override
	public void tick() {
		if (!(this.c.level() instanceof ServerLevel level) || this.plano == null) {
			return;
		}
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		Vec3 ponto = MetasDoAbrigo.ondeEle(this.c);
		if (alvo == null || ponto == null) {
			this.plano = null;
			return;
		}
		if (this.celula == null && !this.proximaCelula(level, ponto)) {
			this.acabouOPlano(level, ponto);
			return;
		}
		BlockPos cel = this.celula;
		boolean aoLado = this.perto(cel);
		if (aoLado && this.luzNaBrecha(level, cel, alvo)) {
			// antes do tipo: a tocha que o jogador prendeu na célula rachada a faz largar (e não só passar à célula seguinte)
			this.c.getNavigation().stop();
			this.trocarDeParede(level, cel, EVITAR_PELA_LUZ);
			return;
		}
		BlockState s = level.getBlockState(cel);
		TempoDeRoer.Tipo tipo = TempoDeRoer.tipo(level, cel, s, doPilar(level, cel, ponto));
		if (tipo == null) {
			// a célula saiu (aberta, quebrada pelo jogador) ou mudou: a próxima
			this.limparRachadura();
			this.celula = null;
			this.indice++;
			return;
		}
		if (!aoLado) {
			this.semChegar++;
			if (this.semChegar % 20 == 1) {
				this.andarAte(this.plano.ondeFicar());
			} else if (this.c.getNavigation().isDone()) {
				BlockPos onde = this.plano.ondeFicar();
				this.c.getMoveControl().setWantedPosition(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 1.0);
			}
			if (this.semChegar > 200) {
				// não chegou em 10 s: um plano novo depois
				this.plano = null;
			}
			return;
		}
		this.c.getNavigation().stop();
		this.c.getLookControl().setLookAt(cel.getX() + 0.5, cel.getY() + 0.5, cel.getZ() + 0.5);
		if (this.luzesNoComeco == null) {
			// a 1ª rachadura (ou batida) do plano: a luz que já está em volta é a luz parada; a que aparecer depois é a reação dele
			this.luzesNoComeco = luzesEmVolta(level, this.plano.celulas());
		}
		if (PonteDaEntidade.noite(this.c) <= 1) {
			this.arranharNaN1(level, cel, s, tipo);
			return;
		}
		if (tipo == TempoDeRoer.Tipo.PORTA) {
			this.forcarAPorta(level, cel, s);
		} else {
			this.roer(level, cel, s, tipo, ponto);
		}
	}

	/** O diagnóstico de por que ela não rói (no log, a cada 10 s no máximo por criatura). */
	private void diagnostico(long agora, Vec3 ponto, String motivo) {
		if (agora - this.estado.ultimoMotivoNoLog >= 200) {
			this.estado.ultimoMotivoNoLog = agora;
			DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[abrigo] sem brecha: %s; a criatura %x em %s (no chão %b), a %.1f blocos de onde acha que ele está, a noite %d",
					motivo, this.c.getSemente(), this.c.blockPosition().toShortString(), this.c.onGround(), Math.sqrt(this.c.distanceToSqr(ponto)),
					PonteDaEntidade.noite(this.c)));
		}
	}

	/** A próxima célula do plano que ela ainda pode abrir (o tempo dela sorteado). */
	private boolean proximaCelula(ServerLevel level, Vec3 ponto) {
		while (this.plano != null && this.indice < this.plano.celulas().size()) {
			BlockPos cel = this.plano.celulas().get(this.indice);
			BlockState s = level.getBlockState(cel);
			TempoDeRoer.Tipo tipo = TempoDeRoer.tipo(level, cel, s, doPilar(level, cel, ponto));
			if (tipo != null) {
				float dureza = s.getDestroySpeed(level, cel);
				this.celula = cel;
				this.progresso = 0;
				this.proximaBatida = 0;
				this.total = TempoDeRoer.tiques(TempoDeRoer.minimo(tipo, dureza), TempoDeRoer.maximo(tipo, dureza),
						TempoDeRoer.sorteio(this.c.getSemente(), cel.asLong()), PonteDaEntidade.pesada(this.c));
				return true;
			}
			this.indice++;
		}
		return false;
	}

	/** As células do plano acabaram: se a caçada já tem caminho, larga (a caçada segue); senão, um plano novo. */
	private void acabouOPlano(ServerLevel level, Vec3 ponto) {
		if (MetasDoAbrigo.alcanca(this.c, BlockPos.containing(ponto))) {
			this.plano = null;
			return;
		}
		this.plano = PlanoDaBrecha.planejar(this.c, ponto, this.estado);
		this.pontoDoPlano = ponto;
		this.luzesNoComeco = null;
		this.indice = 0;
		this.celula = null;
		this.semChegar = 0;
		if (this.plano != null) {
			this.andarAte(this.plano.ondeFicar());
		}
	}

	/** A N1: arranha e bate, sem abrir nada; troca de lugar a cada 15 a 30 s. */
	private void arranharNaN1(ServerLevel level, BlockPos cel, BlockState s, TempoDeRoer.Tipo tipo) {
		this.noLugar++;
		if (--this.proximaBatida <= 0) {
			this.proximaBatida = 20 + this.c.getRandom().nextInt(11);
			// o BATER (107) aos clientes: a V3 anima o bater e o arranhar (o contrato do EventosDaCriatura; o swing do jogo não aparece no
			// nosso modelo, que não lê o attackTime)
			this.c.emitir(EventosDaCriatura.BATER);
			if (tipo == TempoDeRoer.Tipo.PORTA) {
				SonsDoAbrigo.tocador().bater(level, cel, s, this.c);
			} else {
				SonsDoAbrigo.tocador().arranhar(level, cel, s, this.c);
			}
			this.estado.batidas++;
			AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.BATIDA, cel, this.noLugar);
		}
		if (this.noLugar >= this.trocaDaN1) {
			this.trocarDeParede(level, cel, EVITAR_NA_N1);
		}
	}

	/**
	 * Da N2: a porta de madeira posta apanha e cede em 6 a 10 s. A FECHADA abre e fica aberta, com o rangido (a V4E-01). A folha que JÁ ESTÁ
	 * ABERTA e de través (o alçapão posto no chão do vão, a porta de lado, a porta entre batentes sem face firme: a cerca, a grade, o muro, a
	 * escada, a folha de árvore) é ROMPIDA: sai como o bloco roído, com o som de romper, e o vão fica livre (a 9ª onda, o laço; a decisão do
	 * integrador, 22/11/2026 ~09:15; a Q17: ela rói o que o jogador pôs, da 2ª noite). Assim cada folha cede no máximo duas vezes (abrir,
	 * romper) e nenhuma porta posta fica zona segura. Na 8ª onda, forçar a aberta a FECHAVA: a porta entre cercas abria pela metade de baixo,
	 * fechava pela de cima, e o plano seguinte abria de novo, sem fim.
	 */
	private void forcarAPorta(ServerLevel level, BlockPos cel, BlockState s) {
		this.progresso++;
		if (--this.proximaBatida <= 0) {
			this.proximaBatida = 20 + this.c.getRandom().nextInt(11);
			this.c.emitir(EventosDaCriatura.BATER);
			SonsDoAbrigo.tocador().bater(level, cel, s, this.c);
			this.estado.batidas++;
		}
		if (this.progresso < this.total) {
			return;
		}
		if (!TempoDeRoer.fechada(s)) {
			this.romperAFolha(level, cel, s);
		} else {
			if (s.getBlock() instanceof DoorBlock porta) {
				this.abrirAPorta(level, cel, s, porta);
			} else if (s.hasProperty(BlockStateProperties.OPEN)) {
				level.setBlock(cel, s.setValue(BlockStateProperties.OPEN, true), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
				level.gameEvent(this.c, GameEvent.BLOCK_OPEN, cel);
			}
			SonsDoAbrigo.tocador().rangido(level, cel, this.c);
		}
		this.estado.portas++;
		AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.PORTA, cel, this.progresso);
		this.celula = null;
		this.indice++;
	}

	/**
	 * A folha aberta de través ROMPIDA (a 9ª onda): sai como o bloco roído ({@link #quebrar}, o 2001; da silenciosa, calado a mais de 8 blocos),
	 * avisando os vizinhos (a outra metade da porta sai por tabela, sem o item: o do jogo cai só da metade de baixo), e as marcas do posto saem.
	 */
	private void romperAFolha(ServerLevel level, BlockPos cel, BlockState s) {
		this.quebrar(level, cel, s);
		this.tirar(level, new AABB(cel).inflate(3.0), () -> level.removeBlock(cel, false));
		MarcaDoPosto.desmarcar(level, cel);
		if (s.getBlock() instanceof DoorBlock) {
			MarcaDoPosto.desmarcar(level, s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? cel.above() : cel.below());
		}
	}

	/**
	 * Abre a porta de madeira (o {@code DoorBlock.setOpen} do jogo, {@code DoorBlock.java:206-212}). Da SILENCIOSA (a regra da V6: o som dela
	 * só a quem está a menos de 8 blocos; o pedido do integrador, 21/11/2026), a porta abre igual (o mesmo estado, a mesma outra metade e o
	 * mesmo evento de jogo), e o som de abrir vai pelo pacote direto do {@code SonsDaCriatura.tocarNoMundo}, o caminho do
	 * {@code TocadorDoAbrigo}; o {@code setOpen} do jogo o tocava a 16 blocos. O mesmo som, o mesmo tom (de 0,9 a 1,0) e a mesma categoria (os
	 * BLOCOS, {@code DoorBlock.java:236}; a 3ª onda, o D14) do {@code setOpen}.
	 */
	private void abrirAPorta(ServerLevel level, BlockPos cel, BlockState s, DoorBlock porta) {
		if (!this.c.silenciosa()) {
			porta.setOpen(this.c, level, s, cel, true);
			return;
		}
		if (!s.getValue(DoorBlock.OPEN)) {
			level.setBlock(cel, s.setValue(DoorBlock.OPEN, true), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
			SonsDaCriatura.tocarNoMundo(level, Vec3.atCenterOf(cel), porta.type().doorOpen(), SoundSource.BLOCKS, 1.0F,
					level.getRandom().nextFloat() * 0.1F + 0.9F, true);
			level.gameEvent(this.c, GameEvent.BLOCK_OPEN, cel);
		}
	}

	/**
	 * O bloco roído quebra: as partículas e o som do jogo juntos (o {@code levelEvent} 2001, que vai a quem está a até 64 blocos e soa a 16).
	 * Da SILENCIOSA (a regra da V6, o pedido do integrador, 21/11/2026), o evento vai pelo pacote direto só a quem está a menos de 8 blocos,
	 * e quem está de 8 a 64 vê as partículas do bloco, sem o som ({@code QuebraCalada.blocoQueQuebra}; as partículas até os 64 desde a 3ª
	 * onda, o D15): o bloco quebra igual, só o som muda.
	 */
	private void quebrar(ServerLevel level, BlockPos cel, BlockState s) {
		if (!this.c.silenciosa()) {
			level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, cel, Block.getId(s));
			return;
		}
		QuebraCalada.blocoQueQuebra(level, cel, s);
	}

	/**
	 * Tira o bloco roído (ou afunda o pilar) como o jogo tira, avisando os vizinhos: o que perde o apoio quebra por tabela (a outra metade da
	 * porta, a escada, a placa, o botão, a alavanca; a moldura e o quadro). Da SILENCIOSA (a 3ª onda da revisão independente, 21/11/2026, o
	 * FALTA do acréscimo da porta), na zona da {@code QuebraCalada}: o 2001 do que quebra por tabela só a menos de 8 blocos, e o pendurado sem
	 * apoio na {@code area} cai na hora, com o som só a menos de 8 (a área nula: sem a procura, a base do pilar, que a coluna enche de novo
	 * no mesmo tique; a 4ª onda). Da comum, igual ao jogo.
	 */
	private <T> T tirar(ServerLevel level, @Nullable AABB area, Supplier<T> acao) {
		return QuebraCalada.tirar(this.c.silenciosa(), level, area, acao);
	}

	/** Da N2: o vidro e o resto, pela dureza, com a rachadura e o estalo. */
	private void roer(ServerLevel level, BlockPos cel, BlockState s, TempoDeRoer.Tipo tipo, Vec3 ponto) {
		if (this.progresso == 0) {
			if (this.estado.primeiraRachadura < 0) {
				this.estado.primeiraRachadura = level.getGameTime();
			}
			this.estado.rachadasOnde.add(cel.immutable());
		}
		this.progresso++;
		if (this.progresso == 1 || this.progresso % 20 == 0) {
			// o ROER (106) aos clientes, no compasso do estalo: a V3 anima o roer, a V6 toca o som pelo SonsDoAbrigo (o evento não toca nada)
			this.c.emitir(EventosDaCriatura.ROER);
			if (tipo == TempoDeRoer.Tipo.VIDRO) {
				SonsDoAbrigo.tocador().arranhar(level, cel, s, this.c);
			} else {
				SonsDoAbrigo.tocador().roer(level, cel, s, this.c);
			}
		}
		int estagio = Math.min(9, this.progresso * 10 / Math.max(1, this.total));
		if (estagio != this.rachadura) {
			this.rachadura = estagio;
			level.destroyBlockProgress(this.c.getId(), cel, estagio);
		}
		if (this.progresso < this.total) {
			return;
		}
		this.limparRachadura();
		this.quebrar(level, cel, s);
		// o pilar: a luz presa na base sai antes, sem soltar item, e volta presa no bloco que desce para o lugar da base (o afundarColuna)
		boolean pilar = doPilar(level, cel, ponto);
		List<LuzPresa> daBase = pilar ? tirarSemSoltar(level, luzesPresas(level, List.of(cel))) : List.of();
		// no pilar, a base tirada sem a procura dos pendurados (a 4ª onda): a coluna desce para o lugar dela logo abaixo, no mesmo tique, e o
		// pendurado preso na base fica preso no bloco que desceu, como no jogo; a zona do afundar confere tudo depois
		this.tirar(level, pilar ? null : new AABB(cel).inflate(3.0), () -> level.removeBlock(cel, false));
		MarcaDoPosto.desmarcar(level, cel);
		if (tipo == TempoDeRoer.Tipo.VIDRO) {
			this.estado.vidros++;
			AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.VIDRO, cel, this.progresso);
		} else {
			this.estado.roidos++;
			this.estado.temposDeRoer.add(this.progresso);
			this.estado.roidosOnde.add(cel.immutable());
			AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.BRECHA, cel, this.progresso);
		}
		this.celula = null;
		// o pilar que afunda tira o topo da coluna: o que cai com ele (a moldura no lado do topo) fica na área da coluna inteira
		List<BlockPos> daColuna = pilar ? coluna(level, cel) : List.of();
		AABB ondeAfunda = daColuna.isEmpty() ? new AABB(cel).inflate(3.0)
				: new AABB(cel).minmax(new AABB(daColuna.get(daColuna.size() - 1))).inflate(3.0);
		if (pilar && this.tirar(level, ondeAfunda, () -> afundarColuna(level, cel, daBase))) {
			// o pilar: a coluna desceu um bloco; a base de novo (o mundo em volta mudou por ela: as luzes de agora são as paradas)
			AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.COLUNA_AFUNDOU, cel, 0);
			this.indice = 0;
			this.luzesNoComeco = null;
		} else {
			this.indice++;
		}
	}

	/**
	 * A célula é do PILAR QUE AFUNDA (a decisão do integrador, 21/11/2026): está na coluna debaixo de onde ela acha que ele está (a ≥ 1,9
	 * bloco abaixo) e tem bloco posto em cima, sem entidade de bloco (a coluna desce para o lugar dela). Nela, a luz presa não impede o roer
	 * ({@code TempoDeRoer.tipo(..., true)}): a luz fica presa no bloco que desce. O planejador da brecha também a enxerga assim.
	 */
	static boolean doPilar(ServerLevel level, BlockPos cel, Vec3 ponto) {
		if (!alvoNaColuna(cel, ponto)) {
			return false;
		}
		BlockPos acima = cel.above();
		BlockState s = level.getBlockState(acima);
		return !s.isAir() && !s.hasBlockEntity() && MarcaDoPosto.posto(level, acima, s);
	}

	/** Onde ela acha que ele está fica em cima da coluna desta célula (o pilar)? */
	static boolean alvoNaColuna(BlockPos cel, Vec3 ponto) {
		return ponto.y >= cel.getY() + 1.9 && Math.abs(ponto.x - (cel.getX() + 0.5)) < 0.8 && Math.abs(ponto.z - (cel.getZ() + 0.5)) < 0.8;
	}

	/** A coluna posta acima da base: só os blocos postos, sem entidade de bloco, contíguos, até 64. */
	static List<BlockPos> coluna(ServerLevel level, BlockPos base) {
		List<BlockPos> coluna = new ArrayList<>();
		BlockPos.MutableBlockPos p = base.mutable();
		for (int i = 0; i < 64; i++) {
			p.move(0, 1, 0);
			BlockState s = level.getBlockState(p);
			if (s.isAir() || s.hasBlockEntity() || !MarcaDoPosto.posto(level, p, s)) {
				break;
			}
			coluna.add(p.immutable());
		}
		return coluna;
	}

	/** Os bits do setBlock que não mexem nos vizinhos: só o cliente fica sabendo (sem a forma dos vizinhos e sem soltar item). */
	static final int SEM_VIZINHOS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

	/** Uma luz de fora da coluna presa num bloco dela: o lugar, o estado, os dados da entidade de bloco (a fogueira e a lenha) e a marca. */
	record LuzPresa(BlockPos onde, BlockState estado, @Nullable CompoundTag dados, boolean posta) {
	}

	/**
	 * O pilar: a coluna posta acima da base roída desce um bloco (as marcas descem junto: ela rói a base de novo). Devolve se algo desceu.
	 * <p>
	 * A LUZ DESCE JUNTO (a decisão do integrador, 21/11/2026, depois da revisão independente: o pilar com a luz no topo não pode ficar de pé,
	 * a Q12 (a), "sem zona segura eterna"; e apagar a luz também não, "ela nunca apaga nada"). A luz presa num bloco da coluna
	 * ({@link TempoDeRoer#presa}: a tocha de parede no lado, a luz em pé em cima do topo) sai antes, sem soltar item e sem avisar os
	 * vizinhos; a coluna desce; e a luz volta uma altura abaixo, de baixo para cima: a tocha de parede na mesma face do mesmo bloco, a luz em
	 * pé em cima do bloco novo do topo, com a marca e os dados da entidade de bloco. Se o lugar novo não a aceita (ocupado, ou sem apoio), ela
	 * volta ao lugar de antes sem avisar os vizinhos: sem o apoio, não cai como item. O jogador desce com a coluna (a física dele).
	 */
	static boolean afundarColuna(ServerLevel level, BlockPos base) {
		return afundarColuna(level, base, List.of());
	}

	/**
	 * O mesmo, com as luzes que estavam presas na BASE roída ({@code daBase}, já tiradas sem soltar item antes de a base sair): elas voltam
	 * primeiro, no MESMO lugar, presas no bloco que desceu para a altura da base, na mesma face; sem apoio ali, uma altura abaixo, como as do
	 * topo; sem lugar nenhum, no lugar de antes sem avisar os vizinhos (não caem como item). Devolve se algo desceu.
	 */
	static boolean afundarColuna(ServerLevel level, BlockPos base, List<LuzPresa> daBase) {
		List<BlockPos> coluna = coluna(level, base);
		List<LuzPresa> luzes = coluna.isEmpty() ? List.of() : tirarSemSoltar(level, luzesPresas(level, coluna));
		if (!coluna.isEmpty()) {
			for (BlockPos de : coluna) {
				BlockState s = level.getBlockState(de);
				level.setBlock(de.below(), s, Block.UPDATE_ALL);
				MarcaDoPosto.marcar(level, de.below(), s.getBlock());
				// o relógio da luz posta na coluna desce junto (a abóbora acesa; a J4, 26/11/2026)
				LuzesQueApagam.mover(level, de, de.below(), s);
			}
			BlockPos topo = coluna.get(coluna.size() - 1);
			level.removeBlock(topo, false);
			MarcaDoPosto.desmarcar(level, topo);
		}
		for (LuzPresa l : daBase) {
			porDeVolta(level, l, l.onde(), l.onde().below());
		}
		for (LuzPresa l : luzes) {
			porDeVolta(level, l, l.onde().below());
		}
		return !coluna.isEmpty();
	}

	/** Tira as luzes sem soltar item e sem avisar os vizinhos (sem a entidade de bloco antes: a fogueira não solta o que cozinha). */
	static List<LuzPresa> tirarSemSoltar(ServerLevel level, List<LuzPresa> luzes) {
		for (LuzPresa l : luzes) {
			if (l.dados() != null) {
				level.removeBlockEntity(l.onde());
			}
			level.setBlock(l.onde(), Blocks.AIR.defaultBlockState(), SEM_VIZINHOS);
		}
		return luzes;
	}

	/**
	 * Põe a luz de volta no 1º lugar livre (o ar) onde ela se segura, na ordem dada, com a marca e os dados da entidade de bloco; sem lugar,
	 * no lugar de antes, sem avisar os vizinhos (sem o apoio, ela não cai como item).
	 */
	static void porDeVolta(ServerLevel level, LuzPresa l, BlockPos... lugares) {
		BlockPos onde = null;
		for (BlockPos t : lugares) {
			if (level.getBlockState(t).isAir() && l.estado().canSurvive(level, t)) {
				onde = t;
				break;
			}
		}
		boolean apoiada = onde != null;
		if (onde == null) {
			onde = l.onde();
		}
		level.setBlock(onde, l.estado(), apoiada ? Block.UPDATE_ALL : SEM_VIZINHOS);
		BlockEntity be = l.dados() == null ? null : level.getBlockEntity(onde);
		if (be != null) {
			be.load(l.dados());
			be.setChanged();
		}
		if (l.posta() && !onde.equals(l.onde())) {
			MarcaDoPosto.desmarcar(level, l.onde());
			MarcaDoPosto.marcar(level, onde, l.estado().getBlock());
		}
		// o relógio da luz que queima vai junto, e o pulso se agenda no lugar novo (a J4, 26/11/2026: senão a luz que desceu ficava eterna)
		LuzesQueApagam.mover(level, l.onde(), onde, l.estado());
	}

	/**
	 * As luzes de fora dos blocos dados presas neles (a coluna; ou a base sozinha), de baixo para cima (a de cima vai para o lugar que a de
	 * baixo deixou).
	 */
	static List<LuzPresa> luzesPresas(ServerLevel level, List<BlockPos> coluna) {
		Set<BlockPos> naColuna = new HashSet<>(coluna);
		Set<BlockPos> vistas = new HashSet<>();
		List<LuzPresa> luzes = new ArrayList<>();
		for (BlockPos p : coluna) {
			for (Direction d : Direction.values()) {
				BlockPos v = p.relative(d);
				if (naColuna.contains(v) || vistas.contains(v)) {
					continue;
				}
				BlockState s = level.getBlockState(v);
				if ((s.getLightEmission() > 0 || s.is(BlockTags.FIRE)) && TempoDeRoer.presa(level, v, s, d.getOpposite())) {
					vistas.add(v);
					BlockEntity be = level.getBlockEntity(v);
					luzes.add(new LuzPresa(v.immutable(), s, be == null ? null : be.saveWithoutMetadata(), MarcaDoPosto.posto(level, v, s)));
				}
			}
		}
		luzes.sort(Comparator.comparingInt(l -> l.onde().getY()));
		return luzes;
	}

	/** Larga a parede: a rachadura some, o lugar fica evitado, e o próximo plano vai a outra. */
	private void trocarDeParede(ServerLevel level, BlockPos cel, int tiques) {
		this.limparRachadura();
		this.estado.evitar(cel, level.getGameTime() + tiques);
		this.estado.trocas++;
		AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.TROCA_DE_PAREDE, cel, this.noLugar);
		this.plano = null;
		this.luzesNoComeco = null;
	}

	/**
	 * A LUZ NA BRECHA (reescrita na revisão independente, 21/11/2026; o pedido V4: "a luz na mão ou o fogo NA BRECHA"; "a luz parada não para o
	 * roer"): o fogo ou a fogueira acesa no cubo 3 × 3 × 3 em volta da célula; a luz que apareceu no cubo depois que ela começou (a reação do
	 * jogador; a que já estava lá é a luz parada); o alvo a ≤ 3 blocos dela com luz na mão. O pilar com a luz presa não é caso de troca: a luz
	 * desce com a coluna ({@link #afundarColuna}, a decisão do integrador de 21/11/2026).
	 */
	boolean luzNaBrecha(ServerLevel level, BlockPos cel, LivingEntity alvo) {
		for (BlockPos p : BlockPos.betweenClosed(cel.offset(-1, -1, -1), cel.offset(1, 1, 1))) {
			if (p.equals(cel)) {
				continue;
			}
			BlockState s = level.getBlockState(p);
			if (s.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(s)) {
				return true;
			}
			if (this.luzesNoComeco != null && s.getLightEmission() > 0 && !this.luzesNoComeco.contains(p)) {
				return true;
			}
		}
		return luzNaMao(alvo) && alvo.getEyePosition().distanceToSqr(Vec3.atCenterOf(cel)) <= PERTO_DA_BRECHA * PERTO_DA_BRECHA;
	}

	/** As luzes no cubo 3 × 3 × 3 de cada célula do plano (a foto do começo: a luz parada). */
	static Set<BlockPos> luzesEmVolta(ServerLevel level, List<BlockPos> celulas) {
		Set<BlockPos> luzes = new HashSet<>();
		for (BlockPos cel : celulas) {
			for (BlockPos p : BlockPos.betweenClosed(cel.offset(-1, -1, -1), cel.offset(1, 1, 1))) {
				if (level.getBlockState(p).getLightEmission() > 0) {
					luzes.add(p.immutable());
				}
			}
		}
		return luzes;
	}

	/** A luz na mão (lida no servidor: o bloco do item e a luz dele, o plano 2.1 "As fraquezas"). */
	static boolean luzNaMao(LivingEntity quem) {
		for (InteractionHand mao : InteractionHand.values()) {
			ItemStack item = quem.getItemInHand(mao);
			if (!item.isEmpty() && Block.byItem(item.getItem()).defaultBlockState().getLightEmission() >= LUZ_NA_MAO) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Ela está ao lado da célula? Pela caixa do corpo (a largura vai de 0,63 a 0,89, o teto da caixa): a folga entre a caixa dela e a da célula até
	 * 0,9 bloco em cada eixo da horizontal, e a célula da altura dos pés (ou logo embaixo deles) até um bloco acima da cabeça.
	 */
	boolean perto(BlockPos cel) {
		AABB corpo = this.c.getBoundingBox();
		double fx = Math.max(0.0, Math.max(cel.getX() - corpo.maxX, corpo.minX - (cel.getX() + 1.0)));
		double fz = Math.max(0.0, Math.max(cel.getZ() - corpo.maxZ, corpo.minZ - (cel.getZ() + 1.0)));
		double dy = cel.getY() - this.c.getY();
		return fx <= 0.9 && fz <= 0.9 && dy >= -1.5 && dy <= this.c.getBbHeight() + 1.0;
	}

	/**
	 * Vai até o lugar de roer. O alcance 0: o {@code moveTo(x, y, z, velocidade)} do jogo usa o alcance 1 ({@code PathNavigation.java:163-164}),
	 * e a 1 bloco do lugar o caminho já "chega" no próprio nó dela: ela ficava parada a um passo da parede (a falha da fogueira no 8º expresso,
	 * 20/11/2026). Se o caminho acabou e ela ainda não está ao lado, o último passo vai direto pelo controle do corpo.
	 */
	private void andarAte(BlockPos onde) {
		Path caminho = this.c.getNavigation().createPath(onde, 0);
		if (caminho == null || !this.c.getNavigation().moveTo(caminho, 1.0)) {
			this.c.getMoveControl().setWantedPosition(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 1.0);
		}
	}

	private void limparRachadura() {
		if (this.celula != null && this.rachadura >= 0 && this.c.level() instanceof ServerLevel level) {
			level.destroyBlockProgress(this.c.getId(), this.celula, -1);
		}
		this.rachadura = -1;
	}
}
